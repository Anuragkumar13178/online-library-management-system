package com.librarymanagement.controller;

import com.librarymanagement.dto.ApiDtos.BorrowInput;
import com.librarymanagement.entity.*;
import com.librarymanagement.repository.LoanRepository;
import com.librarymanagement.service.LibraryService;
import com.librarymanagement.service.AuditService;
import com.librarymanagement.service.FineService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final LoanRepository loans;
    private final LibraryService service;
    private final AuditService audit;
    private final FineService fines;

    public TransactionController(LoanRepository l, LibraryService s, AuditService a, FineService f) {
        loans = l;
        service = s;
        audit = a;
        fines = f;
    }

    @PostMapping("/borrow")
    @PreAuthorize("hasRole('MEMBER')")
    public Map<String, Object> borrow(@Valid @RequestBody BorrowInput in, Authentication a, jakarta.servlet.http.HttpServletRequest req) {
        Loan loan=service.borrow(a.getName(), in.bookId());
        audit.record(a.getName(),"BOOK_BORROWED","LOAN",loan.getId(),"Book borrowed.",req.getRemoteAddr());
        return service.loanView(loan);
    }

    @PutMapping("/{id}/return")
    @PreAuthorize("hasAnyRole('MEMBER','LIBRARIAN')")
    @Transactional
    public Map<String, Object> returnBook(@PathVariable Long id, Authentication a, jakarta.servlet.http.HttpServletRequest req) {
        Loan loan=service.returnLoan(a.getName(), id);
        fines.assess(loan,loan.getReturnDate());
        audit.record(a.getName(),"BOOK_RETURNED","LOAN",loan.getId(),"Book returned.",req.getRemoteAddr());
        return service.loanView(loan);
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('MEMBER','LIBRARIAN')")
    public List<Map<String, Object>> mine(Authentication a) {
        User u = service.user(a.getName());
        return loans.findByMemberIdOrderByBorrowDateDesc(u.getId())
                .stream()
                .map(service::loanView)
                .toList();
    }

    @GetMapping
    @PreAuthorize("hasRole('LIBRARIAN')")
    public List<Map<String, Object>> all() {
        return loans.findAllByOrderByBorrowDateDesc()
                .stream()
                .map(service::loanView)
                .toList();
    }
}

