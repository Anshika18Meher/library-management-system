package com.library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Represents a single borrow/return transaction linking a Member to a Book.
 * Handles due-date and late-fee calculation using java.time.
 */
public class Transaction {

    public static final int LOAN_PERIOD_DAYS = 14;
    public static final double FINE_PER_DAY = 5.0; // currency units per day late

    private String transactionId;
    private String memberId;
    private String bookId;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate; // null if not yet returned

    public Transaction(String transactionId, String memberId, String bookId, LocalDate issueDate) {
        this.transactionId = transactionId;
        this.memberId = memberId;
        this.bookId = bookId;
        this.issueDate = issueDate;
        this.dueDate = issueDate.plusDays(LOAN_PERIOD_DAYS);
        this.returnDate = null;
    }

    // Full constructor used when restoring from file
    public Transaction(String transactionId, String memberId, String bookId,
                        LocalDate issueDate, LocalDate dueDate, LocalDate returnDate) {
        this.transactionId = transactionId;
        this.memberId = memberId;
        this.bookId = bookId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public String getTransactionId() { return transactionId; }
    public String getMemberId() { return memberId; }
    public String getBookId() { return bookId; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }

    public boolean isReturned() {
        return returnDate != null;
    }

    /** Marks this transaction as returned on the given date. */
    public void markReturned(LocalDate returnDate) {
        if (returnDate == null) {
            throw new IllegalArgumentException("A return date is required.");
        }
        if (this.returnDate != null) {
            throw new IllegalStateException("This loan was already returned on " + this.returnDate + ".");
        }
        if (returnDate.isBefore(issueDate)) {
            throw new IllegalArgumentException("Return date " + returnDate + " is before the issue date " + issueDate + ".");
        }
        this.returnDate = returnDate;
    }

    /**
     * Days overdue as of the given "asOf" date (or the actual return date if already returned).
     * Returns 0 if not late.
     */
    public long daysOverdue(LocalDate asOf) {
        LocalDate compareDate = (returnDate != null) ? returnDate : asOf;
        long diff = ChronoUnit.DAYS.between(dueDate, compareDate);
        return Math.max(diff, 0);
    }

    /**
     * Calculates the fine as of the given date (or final fine if already returned).
     */
    public double calculateFine(LocalDate asOf) {
        return daysOverdue(asOf) * FINE_PER_DAY;
    }

    public boolean isCurrentlyOverdue(LocalDate today) {
        return !isReturned() && today.isAfter(dueDate);
    }

    @Override
    public String toString() {
        return transactionId + " (" + bookId + " -> " + memberId + ")";
    }
}
