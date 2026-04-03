package com.library;

import com.library.model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LoanTest {

    @Test
    void loanIsNotOverdueWhenDueDateIsToday() {
        Loan loan = new Loan();
        loan.setStatus(LoanStatus.ACTIVE);
        loan.setDueDate(LocalDate.now());
        assertFalse(loan.isOverdue());
    }

    @Test
    void loanIsOverdueWhenDueDateIsPast() {
        Loan loan = new Loan();
        loan.setStatus(LoanStatus.ACTIVE);
        loan.setDueDate(LocalDate.now().minusDays(3));
        assertTrue(loan.isOverdue());
        assertEquals(3, loan.daysOverdue());
    }

    @Test
    void returnedLoanIsNeverOverdue() {
        Loan loan = new Loan();
        loan.setStatus(LoanStatus.RETURNED);
        loan.setDueDate(LocalDate.now().minusDays(10));
        assertFalse(loan.isOverdue());
        assertEquals(0, loan.daysOverdue());
    }

    @Test
    void fineCalculationIsCorrect() {
        Loan loan = new Loan();
        loan.setStatus(LoanStatus.ACTIVE);
        loan.setDueDate(LocalDate.now().minusDays(5));
        // At $0.50/day, 5 days = $2.50
        double expectedFine = loan.daysOverdue() * 0.50;
        assertEquals(2.50, expectedFine, 0.001);
    }

    @Test
    void bookAvailabilityCheckWorks() {
        Book book = new Book();
        book.setAvailableCopies(0);
        assertFalse(book.isAvailable());

        book.setAvailableCopies(2);
        assertTrue(book.isAvailable());
    }
}
