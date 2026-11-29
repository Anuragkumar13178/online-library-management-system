package com.librarymanagement.service;

import com.librarymanagement.entity.Book;
import com.librarymanagement.entity.LoanStatus;
import com.librarymanagement.entity.Loan;
import com.librarymanagement.entity.Role;
import com.librarymanagement.entity.User;
import com.librarymanagement.repository.BookRepository;
import com.librarymanagement.repository.FineRepository;
import com.librarymanagement.repository.LibraryNotificationRepository;
import com.librarymanagement.repository.LoanRepository;
import com.librarymanagement.repository.NotificationPreferenceRepository;
import com.librarymanagement.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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
@AutoConfigureMockMvc
class LibraryConcurrencyIntegrationTest {
    @Autowired LibraryService library;
    @Autowired FineService fineService;
    @Autowired UserRepository users;
    @Autowired BookRepository books;
    @Autowired LoanRepository loans;
    @Autowired FineRepository fines;
    @Autowired NotificationPreferenceRepository preferences;
    @Autowired LibraryNotificationRepository notifications;
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired PasswordEncoder passwordEncoder;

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

    @Test
    void registrationLoginAndRoleRulesWorkThroughHttpEndpoints() throws Exception {
        String memberToken = registerAndLogin("api-member@example.test", "member-long-password");
        mvc.perform(get("/api/transactions/my").header("Authorization", bearer(memberToken)))
                .andExpect(status().isOk());
        mvc.perform(get("/api/audit-logs").header("Authorization", bearer(memberToken)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/transactions"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/transactions/borrow").header("Authorization", bearer(memberToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"bookId\":999999}"))
                .andExpect(status().isNotFound());

        User librarian = new User();
        librarian.setName("Test Librarian");
        librarian.setEmail("api-librarian@example.test");
        librarian.setPasswordHash(passwordEncoder.encode("librarian-long-password"));
        librarian.setRole(Role.LIBRARIAN);
        users.saveAndFlush(librarian);
        String librarianToken = login("api-librarian@example.test", "librarian-long-password");
        mvc.perform(get("/api/audit-logs").header("Authorization", bearer(librarianToken)))
                .andExpect(status().isOk());
        mvc.perform(post("/api/transactions/borrow").header("Authorization", bearer(librarianToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"bookId\":999999}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void duplicateAndInvalidRegistrationReturnSafeClientErrors() throws Exception {
        String payload = "{\"name\":\"Reader\",\"email\":\"duplicate@example.test\",\"password\":\"long-test-password\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email address is already registered."));
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Reader\",\"email\":\"not-an-email\",\"password\":\"long-test-password\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("{broken"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.trace").doesNotExist());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"duplicate@example.test\",\"password\":\"incorrect-password\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void passwordChangeAndLogoutInvalidateExistingTokens() throws Exception {
        String oldPassword = "initial-test-password";
        String oldToken = registerAndLogin("revoke@example.test", oldPassword);
        mvc.perform(put("/api/profile/password").header("Authorization", bearer(oldToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"initial-test-password\",\"newPassword\":\"replacement-test-password\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/transactions/my").header("Authorization", bearer(oldToken)))
                .andExpect(status().isForbidden());

        String newToken = login("revoke@example.test", "replacement-test-password");
        mvc.perform(post("/api/auth/logout").header("Authorization", bearer(newToken)))
                .andExpect(status().isOk());
        mvc.perform(get("/api/transactions/my").header("Authorization", bearer(newToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    void apiRejectsNegativeBookQuantitiesInvalidPaymentsAndBadPagination() throws Exception {
        User librarian = new User();
        librarian.setName("Validation Librarian");
        librarian.setEmail("validation-admin@example.test");
        librarian.setPasswordHash(passwordEncoder.encode("validation-long-password"));
        librarian.setRole(Role.LIBRARIAN);
        users.saveAndFlush(librarian);
        String token = login(librarian.getEmail(), "validation-long-password");

        mvc.perform(post("/api/books").header("Authorization", bearer(token)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Bad\",\"author\":\"Author\",\"isbn\":\"BAD-1\",\"quantity\":-1}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/fines/999999/payment").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"amount\":0}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/audit-logs?page=not-a-number").header("Authorization", bearer(token)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnerCannotReturnAnotherMembersLoan() throws Exception {
        User owner = member("owner@example.test");
        User other = member("other@example.test");
        String otherToken = login(other.getEmail(), "test-password");
        Book book = book("Private loan", 1);
        Loan loan = library.borrow(owner.getEmail(), book.getId());

        mvc.perform(put("/api/transactions/{id}/return", loan.getId()).header("Authorization", bearer(otherToken)))
                .andExpect(status().isForbidden());
        assertEquals(LoanStatus.BORROWED, loans.findById(loan.getId()).orElseThrow().getStatus());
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
        user.setPasswordHash(passwordEncoder.encode("test-password"));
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

    private String registerAndLogin(String email, String password) throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(java.util.Map.of("name", "API Reader", "email", email, "password", password))))
                .andExpect(status().isCreated());
        return login(email, password);
    }

    private String login(String email, String password) throws Exception {
        String response = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(java.util.Map.of("email", email, "password", password))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("token").asText();
    }

    private String bearer(String token) { return "Bearer " + token; }
}
