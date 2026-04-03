package com.library.controller;

import com.library.model.*;
import com.library.service.LoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    // ─── Dashboard ────────────────────────────────────────────────────────────

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {
        return ResponseEntity.ok(loanService.getDashboard());
    }

    // ─── Loans ────────────────────────────────────────────────────────────────

    @PostMapping("/borrow/{memberId}/{bookId}")
    public ResponseEntity<Loan> borrow(@PathVariable Long memberId,
                                       @PathVariable Long bookId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(loanService.borrowBook(memberId, bookId));
    }

    @PostMapping("/return/{loanId}")
    public ResponseEntity<Loan> returnBook(@PathVariable Long loanId) {
        return ResponseEntity.ok(loanService.returnBook(loanId));
    }

    @PostMapping("/loans/{loanId}/pay-fine")
    public ResponseEntity<Loan> payFine(@PathVariable Long loanId) {
        return ResponseEntity.ok(loanService.payFine(loanId));
    }

    @GetMapping("/loans/overdue")
    public ResponseEntity<List<Loan>> getOverdue() {
        return ResponseEntity.ok(loanService.getOverdueLoans());
    }

    @PostMapping("/loans/sync-overdue")
    public ResponseEntity<Map<String, Object>> syncOverdue() {
        int count = loanService.markOverdueLoans();
        return ResponseEntity.ok(Map.of("marked_overdue", count));
    }

    // ─── Waitlist ─────────────────────────────────────────────────────────────

    @GetMapping("/waitlist/{bookId}")
    public ResponseEntity<List<Waitlist>> getWaitlist(@PathVariable Long bookId) {
        return ResponseEntity.ok(loanService.getWaitlistForBook(bookId));
    }

    @PostMapping("/waitlist/{bookId}/join/{memberId}")
    public ResponseEntity<Waitlist> joinWaitlist(@PathVariable Long bookId,
                                                  @PathVariable Long memberId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(loanService.joinWaitlist(bookId, memberId));
    }

    @DeleteMapping("/waitlist/{bookId}/leave/{memberId}")
    public ResponseEntity<Void> leaveWaitlist(@PathVariable Long bookId,
                                               @PathVariable Long memberId) {
        loanService.leaveWaitlist(bookId, memberId);
        return ResponseEntity.noContent().build();
    }
}
