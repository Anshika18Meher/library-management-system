package com.library.data;

import com.library.model.Book;
import com.library.model.Member;
import com.library.model.Transaction;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles saving and loading all library data to/from a local file so that
 * data persists between application runs. Uses a simple, hand-written
 * pipe-delimited text format (no external libraries required).
 *
 * File layout (each record on its own line, fields separated by '|'):
 *   MEMBER|id|name|email|phone|joinDate
 *   BOOK|id|title|author|isbn|totalCopies|availableCopies
 *   TRANSACTION|id|memberId|bookId|issueDate|dueDate|returnDate(or "-")
 *
 * Any literal '|' typed by the user is replaced with a space before saving
 * so the format is never ambiguous when reloading.
 */
public class DataStore {

    private static final String MEMBER_TAG = "MEMBER";
    private static final String BOOK_TAG = "BOOK";
    private static final String TRANSACTION_TAG = "TRANSACTION";
    private static final String DELIM = "\\|";

    /** Simple container for everything loaded from disk. */
    public static class LoadedData {
        public List<Member> members = new ArrayList<>();
        public List<Book> books = new ArrayList<>();
        public List<Transaction> transactions = new ArrayList<>();
        /** Human-readable notes about lines that could not be read (line number + reason). */
        public List<String> skipped = new ArrayList<>();
    }

    private static String clean(String value) {
        if (value == null) return "";
        return value.replace("|", " ").replace("\n", " ").replace("\r", " ");
    }

    public static void save(String filePath, List<Member> members, List<Book> books,
                             List<Transaction> transactions) throws IOException {
        StringBuilder sb = new StringBuilder();

        for (Member m : members) {
            sb.append(MEMBER_TAG).append("|")
              .append(clean(m.getMemberId())).append("|")
              .append(clean(m.getName())).append("|")
              .append(clean(m.getEmail())).append("|")
              .append(clean(m.getPhone())).append("|")
              .append(m.getJoinDate().toString())
              .append(System.lineSeparator());
        }

        for (Book b : books) {
            sb.append(BOOK_TAG).append("|")
              .append(clean(b.getBookId())).append("|")
              .append(clean(b.getTitle())).append("|")
              .append(clean(b.getAuthor())).append("|")
              .append(clean(b.getIsbn())).append("|")
              .append(b.getTotalCopies()).append("|")
              .append(b.getAvailableCopies())
              .append(System.lineSeparator());
        }

        for (Transaction t : transactions) {
            sb.append(TRANSACTION_TAG).append("|")
              .append(clean(t.getTransactionId())).append("|")
              .append(clean(t.getMemberId())).append("|")
              .append(clean(t.getBookId())).append("|")
              .append(t.getIssueDate().toString()).append("|")
              .append(t.getDueDate().toString()).append("|")
              .append(t.getReturnDate() == null ? "-" : t.getReturnDate().toString())
              .append(System.lineSeparator());
        }

        // Write to a temporary file first, then swap it in, so a crash mid-write can never
        // leave a half-written data file behind.
        Path target = Paths.get(filePath);
        Path temp = Paths.get(filePath + ".tmp");
        Files.write(temp, sb.toString().getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        try {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** Copies the data file to "<file>.bak" (if it exists), so a damaged file is never lost. */
    public static void backup(String filePath) throws IOException {
        Path source = Paths.get(filePath);
        if (Files.exists(source)) {
            Files.copy(source, Paths.get(filePath + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** Fails a record that does not have the expected number of fields. */
    private static void requireFields(String[] parts, int expected, String line) {
        if (parts.length != expected) {
            throw new IllegalArgumentException("expected " + expected + " fields, found " + parts.length);
        }
    }

    public static LoadedData load(String filePath) throws IOException {
        LoadedData data = new LoadedData();
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            return data; // empty on first run
        }

        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            int lineNumber = i + 1;
            if (line == null || line.trim().isEmpty()) continue;
            String[] parts = line.split(DELIM, -1);
            if (parts.length == 0) continue;

            try {
                switch (parts[0]) {
                    case MEMBER_TAG:
                        // MEMBER|id|name|email|phone|joinDate
                        requireFields(parts, 6, line);
                        data.members.add(new Member(
                                parts[1], parts[2], parts[3], parts[4],
                                LocalDate.parse(parts[5])
                        ));
                        break;
                    case BOOK_TAG:
                        // BOOK|id|title|author|isbn|totalCopies|availableCopies
                        requireFields(parts, 7, line);
                        data.books.add(new Book(
                                parts[1], parts[2], parts[3], parts[4],
                                Integer.parseInt(parts[5]), Integer.parseInt(parts[6])
                        ));
                        break;
                    case TRANSACTION_TAG:
                        // TRANSACTION|id|memberId|bookId|issueDate|dueDate|returnDate
                        requireFields(parts, 7, line);
                        LocalDate returnDate = parts[6].equals("-") ? null : LocalDate.parse(parts[6]);
                        data.transactions.add(new Transaction(
                                parts[1], parts[2], parts[3],
                                LocalDate.parse(parts[4]), LocalDate.parse(parts[5]), returnDate
                        ));
                        break;
                    default:
                        // unknown line, skip
                        break;
                }
            } catch (IllegalArgumentException | DateTimeParseException ex) {
                // Skip malformed lines rather than crashing the whole load, but tell the caller
                data.skipped.add("line " + lineNumber + ": " + ex.getMessage());
            } catch (ArrayIndexOutOfBoundsException ex) {
                data.skipped.add("line " + lineNumber + ": not enough fields");
            }
        }
        return data;
    }
}
