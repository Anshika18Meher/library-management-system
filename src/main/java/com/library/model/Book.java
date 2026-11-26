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
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    // Constructor used when restoring from file (availableCopies may differ from totalCopies)
    public Book(String bookId, String title, String author, String isbn, int totalCopies, int availableCopies) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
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
        if (availableCopies > 0) availableCopies--;
    }

    public void incrementAvailable() {
        if (availableCopies < totalCopies) availableCopies++;
    }

    public void addCopies(int count) {
        totalCopies += count;
        availableCopies += count;
    }

    @Override
    public String toString() {
        return bookId + " - " + title;
    }
}
