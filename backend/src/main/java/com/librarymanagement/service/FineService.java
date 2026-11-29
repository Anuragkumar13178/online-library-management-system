package com.librarymanagement.service;

import com.librarymanagement.entity.*;
import com.librarymanagement.repository.FineRepository;
import com.librarymanagement.repository.LoanRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class FineService {
    private final FineRepository fines;
    private final LoanRepository loans;
    private final BigDecimal perDay;
    private final int graceDays;
    private final LibraryService library;
    private final AuditService audit;

    public FineService(FineRepository fines, LoanRepository loans,
                       @Value("${app.fines.per-day}") BigDecimal perDay,
                       @Value("${app.fines.grace-days}") int graceDays,
                       LibraryService library, AuditService audit) {
        this.fines = fines;
        this.loans = loans;
        this.perDay = perDay;
        this.graceDays = graceDays;
        this.library = library;
        this.audit = audit;
    }

    public BigDecimal calculate(LocalDate due, LocalDate through) {
        long chargeableDays = Math.max(0, ChronoUnit.DAYS.between(due.plusDays(graceDays), through));
        return perDay.multiply(BigDecimal.valueOf(chargeableDays)).setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public void assess(Loan requestedLoan, LocalDate today) {
        // Serialize assessments for this loan. The unique loan_id constraint is the final safeguard.
        Loan loan = loans.lockById(requestedLoan.getId())
                .orElseThrow(() -> new NoSuchElementException("Transaction not found."));
        BigDecimal amount = calculate(loan.getDueDate(), today);
        if (amount.signum() == 0) return;

        Fine fine = fines.lockByLoanId(loan.getId()).orElse(null);
        boolean created = fine == null;
        if (created) {
            fine = new Fine();
            fine.setLoan(loan);
            fine.setMember(loan.getMember());
            audit.record("SYSTEM", "FINE_CREATED", "FINE", loan.getId(),
                    "Overdue fine assessed for loan.", null);
        }
        if (fine.getStatus() != FineStatus.WAIVED) {
            fine.assess(amount, today);
            fines.save(fine);
            if (created) {
                library.createNotification(loan.getMember(), "Overdue fine assessed",
                        "A fine has been recorded for \"" + loan.getBook().getTitle() + "\" (loan #"
                                + loan.getId() + "). Amount: " + amount.toPlainString() + ".", "FINE");
            }
        }
    }

    @Transactional
    public Fine pay(Long id, BigDecimal amount, String actor, String ip, boolean waive) {
        Fine fine = fines.lockById(id)
                .orElseThrow(() -> new NoSuchElementException("Fine not found."));
        if (waive) fine.waive();
        else fine.pay(amount);
        Fine saved = fines.save(fine);
        audit.record(actor, waive ? "FINE_WAIVED" : "FINE_PAYMENT", "FINE", id,
                waive ? "Fine waived by librarian." : "Fine payment recorded: " + amount.toPlainString(), ip);
        return saved;
    }

    public Map<String, Object> view(Fine fine) {
        return Map.ofEntries(
                Map.entry("id", fine.getId()),
                Map.entry("loanId", fine.getLoan().getId()),
                Map.entry("bookTitle", fine.getLoan().getBook().getTitle()),
                Map.entry("member", Map.of("id", fine.getMember().getId(), "name", fine.getMember().getName(),
                        "email", fine.getMember().getEmail())),
                Map.entry("amount", fine.getAmount()),
                Map.entry("amountPaid", fine.getAmountPaid()),
                Map.entry("outstandingAmount", fine.getOutstandingAmount()),
                Map.entry("status", fine.getStatus().name()),
                Map.entry("dueDate", fine.getLoan().getDueDate()),
                Map.entry("returnDate", fine.getLoan().getReturnDate() == null ? "" : fine.getLoan().getReturnDate()),
                Map.entry("assessedThrough", fine.getAssessedThrough()));
    }

    public List<Map<String, Object>> mine(Long member) {
        return fines.findByMemberIdOrderByUpdatedAtDesc(member).stream().map(this::view).toList();
    }

    @Transactional
    public void assessOverdue() {
        LocalDate today = LocalDate.now();
        loans.overdue(today.minusDays(graceDays)).forEach(loan -> assess(loan, today));
    }
}

