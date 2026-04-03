package com.library.service;

import com.library.exception.*;
import com.library.model.*;
import com.library.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final WaitlistRepository waitlistRepository;

    @Value("${library.loan.duration-days:14}")
    private int loanDurationDays;

    @Value("${library.fine.per-day:0.50}")
    private double finePerDay;

    @Value("${library.max-loans-per-member:5}")
    private int maxLoansPerMember;

    // ─── Borrow ──────────────────────────────────────────────────────────────

    @Transactional
    public Loan borrowBook(Long memberId, Long bookId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + memberId));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));

        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new LibraryException("Member account is " + member.getStatus() + ". Cannot borrow books.");
        }

        if (member.totalUnpaidFines() > 0) {
            throw new LibraryException(
                String.format("Member has unpaid fines of $%.2f. Please clear fines before borrowing.", member.totalUnpaidFines())
            );
        }

        long activeLoans = loanRepository.countActiveByMember(memberId);
        if (activeLoans >= maxLoansPerMember) {
            throw new LibraryException("Member has reached the maximum loan limit of " + maxLoansPerMember);
        }

        // Check if member already has this book
        loanRepository.findByMemberIdAndBookIdAndStatus(memberId, bookId, LoanStatus.ACTIVE)
                .ifPresent(l -> { throw new LibraryException("Member already has this book borrowed"); });

        if (!book.isAvailable()) {
            throw new LibraryException("No copies available. Consider joining the waitlist: POST /waitlist/" + bookId + "/join/" + memberId);
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        Loan loan = Loan.builder()
                .book(book)
                .member(member)
                .borrowedAt(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(loanDurationDays))
                .status(LoanStatus.ACTIVE)
                .build();

        return loanRepository.save(loan);
    }

    // ─── Return ──────────────────────────────────────────────────────────────

    @Transactional
    public Loan returnBook(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found: " + loanId));

        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new LibraryException("This book has already been returned");
        }

        loan.setReturnedAt(LocalDate.now());
        loan.setStatus(LoanStatus.RETURNED);

        // Calculate fine if overdue
        if (loan.isOverdue()) {
            double fine = loan.daysOverdue() * finePerDay;
            loan.setFine(fine);
            loan.setFinePaid(false);
        }

        // Return copy to book
        Book book = loan.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        loanRepository.save(loan);

        // Notify next person on waitlist (simulate)
        promoteFromWaitlist(book);

        return loan;
    }

    // ─── Fines ───────────────────────────────────────────────────────────────

    @Transactional
    public Loan payFine(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found: " + loanId));

        if (loan.getFine() == null || loan.getFine() == 0) {
            throw new LibraryException("No fine associated with this loan");
        }
        if (loan.isFinePaid()) {
            throw new LibraryException("Fine already paid");
        }

        loan.setFinePaid(true);
        return loanRepository.save(loan);
    }

    // ─── Overdue sync ─────────────────────────────────────────────────────────

    @Transactional
    public int markOverdueLoans() {
        List<Loan> overdue = loanRepository.findOverdueLoans(LocalDate.now());
        overdue.forEach(l -> l.setStatus(LoanStatus.OVERDUE));
        loanRepository.saveAll(overdue);
        return overdue.size();
    }

    // ─── Waitlist ─────────────────────────────────────────────────────────────

    @Transactional
    public Waitlist joinWaitlist(Long bookId, Long memberId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + memberId));

        if (book.isAvailable()) {
            throw new LibraryException("Book is available — borrow it directly instead of joining the waitlist");
        }
        if (waitlistRepository.existsByBookIdAndMemberId(bookId, memberId)) {
            throw new LibraryException("Member is already on the waitlist for this book");
        }

        int nextPosition = waitlistRepository.findMaxPositionForBook(bookId) + 1;

        Waitlist entry = Waitlist.builder()
                .book(book)
                .member(member)
                .queuePosition(nextPosition)
                .joinedAt(LocalDateTime.now())
                .build();

        return waitlistRepository.save(entry);
    }

    @Transactional
    public void leaveWaitlist(Long bookId, Long memberId) {
        Waitlist entry = waitlistRepository.findByBookIdAndMemberId(bookId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Waitlist entry not found"));
        waitlistRepository.delete(entry);
        reorderWaitlist(bookId);
    }

    public List<Waitlist> getWaitlistForBook(Long bookId) {
        return waitlistRepository.findByBookIdOrderByQueuePositionAsc(bookId);
    }

    private void promoteFromWaitlist(Book book) {
        List<Waitlist> queue = waitlistRepository.findByBookIdOrderByQueuePositionAsc(book.getId());
        if (!queue.isEmpty()) {
            Waitlist first = queue.get(0);
            // In a real app: send email to first.getMember().getEmail()
            System.out.printf("[WAITLIST] Notifying %s — '%s' is now available%n",
                    first.getMember().getName(), book.getTitle());
            waitlistRepository.delete(first);
            reorderWaitlist(book.getId());
        }
    }

    private void reorderWaitlist(Long bookId) {
        List<Waitlist> queue = waitlistRepository.findByBookIdOrderByQueuePositionAsc(bookId);
        for (int i = 0; i < queue.size(); i++) {
            queue.get(i).setQueuePosition(i + 1);
        }
        waitlistRepository.saveAll(queue);
    }

    // ─── Queries ─────────────────────────────────────────────────────────────

    public List<Loan> getLoansByMember(Long memberId) {
        return loanRepository.findByMemberId(memberId);
    }

    public List<Loan> getOverdueLoans() {
        return loanRepository.findOverdueLoans(LocalDate.now());
    }

    public Map<String, Object> getDashboard() {
        long totalLoans    = loanRepository.count();
        long activeLoans   = loanRepository.findByStatus(LoanStatus.ACTIVE).size();
        long overdueLoans  = loanRepository.findOverdueLoans(LocalDate.now()).size();
        long totalBooks    = bookRepository.count();
        long totalMembers  = memberRepository.count();

        return Map.of(
            "total_books",    totalBooks,
            "total_members",  totalMembers,
            "total_loans",    totalLoans,
            "active_loans",   activeLoans,
            "overdue_loans",  overdueLoans
        );
    }
}
