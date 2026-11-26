package com.library.model;

/**
 * Represents a book in the library's inventory.
 */
public class Book {
    private String bookId;
    private String title;
    private String author;
    private String isbn;
    private int totalCopies;
    private int availableCopies;

    public Book(String bookId, String title, String author, String isbn, int totalCopies) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        validateCounts(totalCopies, totalCopies);
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    // Constructor used when restoring from file (availableCopies may differ from totalCopies)
    public Book(String bookId, String title, String author, String isbn, int totalCopies, int availableCopies) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        validateCounts(totalCopies, availableCopies);
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    /** Rejects impossible copy counts so a corrupt file fails on load instead of at runtime. */
    private static void validateCounts(int totalCopies, int availableCopies) {
        if (totalCopies < 0) {
            throw new IllegalArgumentException("totalCopies must not be negative: " + totalCopies);
        }
        if (availableCopies < 0 || availableCopies > totalCopies) {
            throw new IllegalArgumentException(
                    "availableCopies must be between 0 and totalCopies: " + availableCopies + " / " + totalCopies);
        }
    }

    public String getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }

    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public void decrementAvailable() {
        if (availableCopies <= 0) {
            throw new IllegalStateException("No copies of '" + title + "' are available to issue.");
        }
        availableCopies--;
    }

    public void incrementAvailable() {
        if (availableCopies >= totalCopies) {
            throw new IllegalStateException("All copies of '" + title + "' are already in the library.");
        }
        availableCopies++;
    }

    public void addCopies(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Cannot add a negative number of copies: " + count);
        }
        totalCopies += count;
        availableCopies += count;
    }

    /** Makes the count match reality: total minus the number of open loans. */
    public void syncAvailable(int openLoans) {
        int expected = totalCopies - Math.max(openLoans, 0);
        availableCopies = Math.max(0, Math.min(totalCopies, expected));
    }

    @Override
    public String toString() {
        return bookId + " - " + title;
    }
}
