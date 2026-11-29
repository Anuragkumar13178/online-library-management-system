package com.librarymanagement.service;

import com.librarymanagement.entity.Book;
import com.librarymanagement.entity.LoanStatus;
import com.librarymanagement.entity.Role;
import com.librarymanagement.entity.User;
import com.librarymanagement.repository.BookRepository;
import com.librarymanagement.repository.FineRepository;
import com.librarymanagement.repository.LibraryNotificationRepository;
import com.librarymanagement.repository.LoanRepository;
import com.librarymanagement.repository.NotificationPreferenceRepository;
import com.librarymanagement.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK, properties = {
        "spring.datasource.url=jdbc:h2:mem:library-concurrency;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "app.jwt.secret=test-only-secret-with-at-least-32-characters-long",
        "app.borrowing.limit=1"
})
class LibraryConcurrencyIntegrationTest {
    @Autowired LibraryService library;
    @Autowired FineService fineService;
    @Autowired UserRepository users;
    @Autowired BookRepository books;
    @Autowired LoanRepository loans;
    @Autowired FineRepository fines;
    @Autowired NotificationPreferenceRepository preferences;
    @Autowired LibraryNotificationRepository notifications;

    @BeforeEach
    void clearDatabase() {
        fines.deleteAll();
        notifications.deleteAll();
        preferences.deleteAll();
        loans.deleteAll();
        books.deleteAll();
        users.deleteAll();
    }

    @Test
    void twoMembersCannotBorrowTheSameLastCopyConcurrently() throws Exception {
        User first = member("first@example.edu");
        User second = member("second@example.edu");
        Book book = book("One copy", 1);

        List<Boolean> results = concurrently(
                () -> borrowSucceeds(first, book),
                () -> borrowSucceeds(second, book));

        assertEquals(1, results.stream().filter(Boolean::booleanValue).count());
        assertEquals(0, books.findById(book.getId()).orElseThrow().getAvailableCopies());
        assertEquals(1, loans.countByStatus(LoanStatus.BORROWED));
    }

    @Test
    void oneMemberCannotExceedBorrowingLimitWithParallelRequests() throws Exception {
        User member = member("limit@example.edu");
        Book firstBook = book("First title", 1);
        Book secondBook = book("Second title", 1);

        List<Boolean> results = concurrently(
                () -> borrowSucceeds(member, firstBook),
                () -> borrowSucceeds(member, secondBook));

        assertEquals(1, results.stream().filter(Boolean::booleanValue).count());
        assertEquals(1, loans.countByMemberIdAndStatus(member.getId(), LoanStatus.BORROWED));
    }

    @Test
    void concurrentReturnsRestoreInventoryOnlyOnce() throws Exception {
        User member = member("return@example.edu");
        Book book = book("Return race", 1);
        var loan = library.borrow(member.getEmail(), book.getId());

        List<Boolean> results = concurrently(
                () -> returnSucceeds(member, loan.getId()),
                () -> returnSucceeds(member, loan.getId()));

        assertEquals(1, results.stream().filter(Boolean::booleanValue).count());
        assertEquals(1, books.findById(book.getId()).orElseThrow().getAvailableCopies());
        assertEquals(0, loans.countByMemberIdAndStatus(member.getId(), LoanStatus.BORROWED));
    }

    @Test
    void repeatedAssessmentCreatesOneFineAndConcurrentPaymentsCannotOverpay() throws Exception {
        User member = member("fine@example.edu");
        Book book = book("Fine test", 1);
        var loan = library.borrow(member.getEmail(), book.getId());
        loan.setDueDate(java.time.LocalDate.now().minusDays(3));
        loans.saveAndFlush(loan);

        fineService.assess(loan, java.time.LocalDate.now());
        fineService.assess(loan, java.time.LocalDate.now());
        var fine = fines.findByLoanId(loan.getId()).orElseThrow();

        List<Boolean> results = concurrently(
                () -> paymentSucceeds(fine.getId()),
                () -> paymentSucceeds(fine.getId()));

        assertEquals(1, results.stream().filter(Boolean::booleanValue).count());
        var updated = fines.findById(fine.getId()).orElseThrow();
        assertEquals(1, fines.count());
        assertEquals(new java.math.BigDecimal("2.00"), updated.getAmountPaid());
        assertEquals(new java.math.BigDecimal("1.00"), updated.getOutstandingAmount());
    }

    private boolean borrowSucceeds(User member, Book book) {
        try {
            library.borrow(member.getEmail(), book.getId());
            return true;
        } catch (IllegalArgumentException | IllegalStateException expectedRejection) {
            return false;
        }
    }

    private boolean returnSucceeds(User member, Long loanId) {
        try {
            library.returnLoan(member.getEmail(), loanId);
            return true;
        } catch (IllegalArgumentException expectedRejection) {
            return false;
        }
    }

    private boolean paymentSucceeds(Long fineId) {
        try {
            fineService.pay(fineId, new java.math.BigDecimal("2.00"), "test", "127.0.0.1", false);
            return true;
        } catch (IllegalArgumentException expectedRejection) {
            return false;
        }
    }

    private List<Boolean> concurrently(Callable<Boolean> first, Callable<Boolean> second) throws Exception {
        var pool = Executors.newFixedThreadPool(2);
        var start = new CountDownLatch(1);
        try {
            var a = pool.submit(() -> { start.await(); return first.call(); });
            var b = pool.submit(() -> { start.await(); return second.call(); });
            start.countDown();
            return List.of(a.get(15, TimeUnit.SECONDS), b.get(15, TimeUnit.SECONDS));
        } finally {
            pool.shutdownNow();
        }
    }

    private User member(String email) {
        User user = new User();
        user.setName("Test Reader");
        user.setEmail(email);
        user.setPasswordHash("test-hash");
        user.setRole(Role.MEMBER);
        return users.saveAndFlush(user);
    }

    private Book book(String title, int quantity) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor("Test Author");
        book.setIsbn("TEST-" + title.replace(' ', '-'));
        book.initializeQuantity(quantity);
        return books.saveAndFlush(book);
    }
}

