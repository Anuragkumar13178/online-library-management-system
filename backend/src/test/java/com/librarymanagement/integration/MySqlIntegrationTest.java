package com.librarymanagement.integration;

import com.librarymanagement.entity.*;
import com.librarymanagement.repository.*;
import com.librarymanagement.service.FineService;
import com.librarymanagement.service.LibraryService;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.sql.DriverManager;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/** Uses MySQL 8.4 so migration and row-lock behavior is tested on the production database engine. */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK, properties = {
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.flyway.enabled=true",
        "spring.flyway.baseline-on-migrate=true",
        "spring.flyway.baseline-version=1",
        "app.jwt.secret=test-only-secret-with-at-least-32-characters-long",
        "app.reminders.cron=0 0 0 1 1 *"
})
class MySqlIntegrationTest {
    private static final String MYSQL_PASSWORD = UUID.randomUUID().toString();

    @Container
    private static final MySQLContainer MYSQL = new MySQLContainer(DockerImageName.parse("mysql:8.4"))
            .withDatabaseName("library_test")
            .withUsername("library")
            .withPassword(MYSQL_PASSWORD);

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.datasource.driver-class-name", MYSQL::getDriverClassName);
    }

    @Autowired Flyway flyway;
    @Autowired JdbcTemplate jdbc;
    @Autowired LibraryService library;
    @Autowired FineService fineService;
    @Autowired UserRepository users;
    @Autowired BookRepository books;
    @Autowired LoanRepository loans;
    @Autowired FineRepository fines;
    @Autowired AuditLogRepository auditLogs;
    @Autowired SearchHistoryRepository searchHistory;
    @Autowired LibraryNotificationRepository notifications;
    @Autowired NotificationPreferenceRepository preferences;

    @BeforeEach
    void clearBusinessData() {
        fines.deleteAll();
        auditLogs.deleteAll();
        searchHistory.deleteAll();
        notifications.deleteAll();
        preferences.deleteAll();
        loans.deleteAll();
        books.deleteAll();
        users.deleteAll();
    }

    @Test
    void freshDatabaseRunsAllMigrationsAndHibernateValidatesTheSchema() {
        assertNotNull(flyway.info().current());
        assertEquals("3", flyway.info().current().getVersion().getVersion());
        assertEquals(1, jdbc.queryForObject("select count(*) from information_schema.columns " +
                "where table_schema=database() and table_name='users' and column_name='token_version'", Integer.class));
    }

    @Test
    void existingSchemaBaselinePreservesRowsAndAppliesLaterMigrations() throws Exception {
        String baselineUrl = MYSQL.getJdbcUrl().replace("library_test", "library_baseline");
        try (var connection = DriverManager.getConnection(MYSQL.getJdbcUrl(), "root", MYSQL_PASSWORD);
             var statement = connection.createStatement()) {
            statement.executeUpdate("create database library_baseline");
            statement.execute("GRANT CREATE, ALTER, INDEX, REFERENCES, SELECT, INSERT, UPDATE " +
                    "ON library_baseline.* TO 'library'@'%'");
        }
        Flyway.configure().dataSource(baselineUrl, "root", MYSQL_PASSWORD)
                .locations("classpath:db/migration").target("1").load().migrate();

        try (var connection = DriverManager.getConnection(baselineUrl, "root", MYSQL_PASSWORD);
             var statement = connection.createStatement()) {
            statement.executeUpdate("insert into users (name,email,membership_id,password_hash,role,account_status,created_at,updated_at) " +
                    "values ('Legacy Member','legacy-baseline@example.test','LEGACY-001','test-hash','MEMBER','ACTIVE',current_timestamp,current_timestamp)");
            statement.executeUpdate("drop table flyway_schema_history");
        }

        Flyway upgraded = Flyway.configure().dataSource(baselineUrl, MYSQL.getUsername(), MYSQL.getPassword())
                .locations("classpath:db/migration").baselineOnMigrate(true).baselineVersion("1").load();
        upgraded.migrate();

        assertEquals("3", upgraded.info().current().getVersion().getVersion());
        try (var connection = DriverManager.getConnection(baselineUrl, MYSQL.getUsername(), MYSQL.getPassword());
             var statement = connection.createStatement();
             var rows = statement.executeQuery("select email,token_version from users where email='legacy-baseline@example.test'")) {
            assertTrue(rows.next());
            assertEquals("legacy-baseline@example.test", rows.getString("email"));
            assertEquals(0, rows.getInt("token_version"));
        }
    }

    @Test
    void mysqlEnforcesUniqueAndForeignKeyConstraints() {
        member("constraints@example.test");
        Book original = book("Constraint title", 1);
        Book duplicate = book("Different title", 1);
        duplicate.setIsbn(original.getIsbn());
        assertThrows(org.springframework.dao.DataIntegrityViolationException.class, () -> books.saveAndFlush(duplicate));

        assertThrows(org.springframework.dao.DataAccessException.class, () -> jdbc.update(
                "insert into transactions (book_id,member_id,borrow_date,due_date,status,created_at) values (999999,999999,current_date,current_date,'BORROWED',current_timestamp)"));

        User duplicateEmail = new User();
        duplicateEmail.setName("Second Reader");
        duplicateEmail.setEmail("constraints@example.test");
        duplicateEmail.setPasswordHash("test-hash");
        assertThrows(org.springframework.dao.DataIntegrityViolationException.class, () -> users.saveAndFlush(duplicateEmail));
    }

    @Test
    void concurrentLastCopyBorrowsAllowOnlyOneMember() throws Exception {
        User first = member("mysql-first@example.test");
        User second = member("mysql-second@example.test");
        Book lastCopy = book("MySQL last copy", 1);

        List<Boolean> outcomes = concurrently(
                () -> borrowSucceeds(first, lastCopy),
                () -> borrowSucceeds(second, lastCopy));

        assertEquals(1, outcomes.stream().filter(Boolean::booleanValue).count());
        assertEquals(0, books.findById(lastCopy.getId()).orElseThrow().getAvailableCopies());
        assertEquals(1, loans.countByStatus(LoanStatus.BORROWED));
    }

    @Test
    void concurrentReturnsRestoreInventoryExactlyOnce() throws Exception {
        User member = member("mysql-return@example.test");
        Book copy = book("MySQL return race", 1);
        Loan loan = library.borrow(member.getEmail(), copy.getId());

        List<Boolean> outcomes = concurrently(
                () -> returnSucceeds(member, loan.getId()),
                () -> returnSucceeds(member, loan.getId()));

        assertEquals(1, outcomes.stream().filter(Boolean::booleanValue).count());
        assertEquals(1, books.findById(copy.getId()).orElseThrow().getAvailableCopies());
        assertEquals(0, loans.countByMemberIdAndStatus(member.getId(), LoanStatus.BORROWED));
    }

    @Test
    void concurrentFinePaymentsCannotOverpayAndDuplicateAssessmentIsIdempotent() throws Exception {
        User member = member("mysql-fine@example.test");
        Book copy = book("MySQL fine test", 1);
        Loan loan = library.borrow(member.getEmail(), copy.getId());
        loan.setDueDate(LocalDate.now().minusDays(3));
        loans.saveAndFlush(loan);

        fineService.assess(loan, LocalDate.now());
        fineService.assess(loan, LocalDate.now());
        Fine fine = fines.findByLoanId(loan.getId()).orElseThrow();

        List<Boolean> outcomes = concurrently(
                () -> paymentSucceeds(fine.getId()),
                () -> paymentSucceeds(fine.getId()));

        assertEquals(1, outcomes.stream().filter(Boolean::booleanValue).count());
        Fine updated = fines.findById(fine.getId()).orElseThrow();
        assertEquals(1, fines.count());
        assertEquals(new BigDecimal("2.00"), updated.getAmountPaid());
        assertEquals(new BigDecimal("1.00"), updated.getOutstandingAmount());
    }

    private User member(String email) {
        User user = new User();
        user.setName("Integration Reader");
        user.setEmail(email);
        user.setPasswordHash("test-hash");
        user.setRole(Role.MEMBER);
        return users.saveAndFlush(user);
    }

    private Book book(String title, int quantity) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor("Integration Author");
        book.setIsbn("MYSQL-" + UUID.randomUUID().toString().replace("-", ""));
        book.initializeQuantity(quantity);
        return books.saveAndFlush(book);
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
            fineService.pay(fineId, new BigDecimal("2.00"), "test", "127.0.0.1", false);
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
            return List.of(a.get(30, TimeUnit.SECONDS), b.get(30, TimeUnit.SECONDS));
        } finally {
            pool.shutdownNow();
        }
    }
}
