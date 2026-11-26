package com.library.gui;

import com.library.data.DataStore;
import com.library.model.Book;
import com.library.model.Member;
import com.library.model.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Main application window for the Library Management System.
 * Provides a dashboard plus tabs to manage members, books, and
 * issue/return transactions with automatic late-fee calculation.
 */
public class MainFrame extends JFrame {

    private static final String DATA_FILE = "library_data.txt";

    private List<Member> members = new ArrayList<>();
    private List<Book> books = new ArrayList<>();
    private List<Transaction> transactions = new ArrayList<>();

    private int memberCounter = 1;
    private int bookCounter = 1;
    private int transactionCounter = 1;

    // Table models
    private DefaultTableModel memberTableModel;
    private DefaultTableModel bookTableModel;
    private DefaultTableModel transactionTableModel;
    private DefaultTableModel overdueTableModel;

    // Dashboard labels
    private JLabel lblTotalMembers;
    private JLabel lblTotalBooks;
    private JLabel lblBooksIssued;
    private JLabel lblOverdueCount;
    private JLabel lblOutstandingFines;

    public MainFrame() {
        super("Library Management System");
        loadData();
        initUI();
        refreshAll();
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                saveData();
                dispose();
                System.exit(0);
            }
        });
        setSize(1000, 650);
        setLocationRelativeTo(null);
    }

    // ---------- Data load/save ----------

    private void loadData() {
        try {
            DataStore.LoadedData data = DataStore.load(DATA_FILE);
            members = data.members;
            books = data.books;
            transactions = data.transactions;
            memberCounter = extractMaxSuffix(members.stream().map(Member::getMemberId).toArray(String[]::new)) + 1;
            bookCounter = extractMaxSuffix(books.stream().map(Book::getBookId).toArray(String[]::new)) + 1;
            transactionCounter = extractMaxSuffix(transactions.stream().map(Transaction::getTransactionId).toArray(String[]::new)) + 1;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not load saved data (starting fresh): " + ex.getMessage(),
                    "Load Warning", JOptionPane.WARNING_MESSAGE);
        }
    }

    private int extractMaxSuffix(String[] ids) {
        int max = 0;
        for (String id : ids) {
            try {
                String digits = id.replaceAll("[^0-9]", "");
                if (!digits.isEmpty()) {
                    max = Math.max(max, Integer.parseInt(digits));
                }
            } catch (Exception ignored) { }
        }
        return max;
    }

    private void saveData() {
        try {
            DataStore.save(DATA_FILE, members, books, transactions);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to save data: " + ex.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- UI setup ----------

    private void initUI() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", buildDashboardPanel());
        tabs.addTab("Members", buildMembersPanel());
        tabs.addTab("Books", buildBooksPanel());
        tabs.addTab("Issue / Return", buildIssueReturnPanel());
        tabs.addTab("Transactions", buildTransactionsPanel());

        JPanel root = new JPanel(new BorderLayout());
        root.add(tabs, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveNowBtn = new JButton("Save Now");
        saveNowBtn.addActionListener(e -> {
            saveData();
            JOptionPane.showMessageDialog(this, "Data saved to " + DATA_FILE);
        });
        bottomBar.add(saveNowBtn);
        root.add(bottomBar, BorderLayout.SOUTH);

        setContentPane(root);
    }

    // ---------- Dashboard ----------

    private JPanel buildDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel statsPanel = new JPanel(new GridLayout(1, 5, 10, 10));
        lblTotalMembers = createStatCard(statsPanel, "Total Members");
        lblTotalBooks = createStatCard(statsPanel, "Total Books");
        lblBooksIssued = createStatCard(statsPanel, "Books Issued");
        lblOverdueCount = createStatCard(statsPanel, "Overdue Items");
        lblOutstandingFines = createStatCard(statsPanel, "Outstanding Fines");

        panel.add(statsPanel, BorderLayout.NORTH);

        overdueTableModel = new DefaultTableModel(
                new Object[]{"Txn ID", "Member", "Book", "Due Date", "Days Late", "Fine"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable overdueTable = new JTable(overdueTableModel);
        JPanel overduePanel = new JPanel(new BorderLayout());
        overduePanel.setBorder(BorderFactory.createTitledBorder("Currently Overdue"));
        overduePanel.add(new JScrollPane(overdueTable), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh Dashboard");
        refreshBtn.addActionListener(e -> refreshAll());
        JPanel refreshWrap = new JPanel(new FlowLayout(FlowLayout.LEFT));
        refreshWrap.add(refreshBtn);

        JPanel center = new JPanel(new BorderLayout());
        center.add(refreshWrap, BorderLayout.NORTH);
        center.add(overduePanel, BorderLayout.CENTER);

        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private JLabel createStatCard(JPanel parent, String title) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel valueLbl = new JLabel("0");
        valueLbl.setFont(valueLbl.getFont().deriveFont(Font.BOLD, 22f));
        valueLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(Box.createVerticalStrut(8));
        card.add(titleLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(valueLbl);
        card.add(Box.createVerticalStrut(8));
        parent.add(card);
        return valueLbl;
    }

    // ---------- Members tab ----------

    private JPanel buildMembersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        memberTableModel = new DefaultTableModel(
                new Object[]{"ID", "Name", "Email", "Phone", "Joined"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(memberTableModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Add Member"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(15);
        JTextField emailField = new JTextField(15);
        JTextField phoneField = new JTextField(15);

        addFormRow(form, gbc, 0, "Name:", nameField);
        addFormRow(form, gbc, 1, "Email:", emailField);
        addFormRow(form, gbc, 2, "Phone:", phoneField);

        JButton addBtn = new JButton("Add Member");
        addBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name is required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String id = String.format("M%03d", memberCounter++);
            Member m = new Member(id, name, emailField.getText().trim(), phoneField.getText().trim(), LocalDate.now());
            members.add(m);
            nameField.setText("");
            emailField.setText("");
            phoneField.setText("");
            saveData();
            refreshAll();
        });

        JButton removeBtn = new JButton("Remove Selected");
        removeBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a member to remove.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String id = (String) memberTableModel.getValueAt(row, 0);
            members.removeIf(m -> m.getMemberId().equals(id));
            saveData();
            refreshAll();
        });

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1;
        form.add(addBtn, gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        form.add(removeBtn, gbc);

        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    // ---------- Books tab ----------

    private JPanel buildBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        bookTableModel = new DefaultTableModel(
                new Object[]{"ID", "Title", "Author", "ISBN", "Total", "Available"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(bookTableModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Add Book"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField titleField = new JTextField(15);
        JTextField authorField = new JTextField(15);
        JTextField isbnField = new JTextField(15);
        JSpinner copiesSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));

        addFormRow(form, gbc, 0, "Title:", titleField);
        addFormRow(form, gbc, 1, "Author:", authorField);
        addFormRow(form, gbc, 2, "ISBN:", isbnField);
        addFormRow(form, gbc, 3, "Copies:", copiesSpinner);

        JButton addBtn = new JButton("Add Book");
        addBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Title is required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String id = String.format("B%03d", bookCounter++);
            int copies = (Integer) copiesSpinner.getValue();
            Book b = new Book(id, title, authorField.getText().trim(), isbnField.getText().trim(), copies);
            books.add(b);
            titleField.setText("");
            authorField.setText("");
            isbnField.setText("");
            copiesSpinner.setValue(1);
            saveData();
            refreshAll();
        });

        JButton removeBtn = new JButton("Remove Selected");
        removeBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a book to remove.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String id = (String) bookTableModel.getValueAt(row, 0);
            books.removeIf(b -> b.getBookId().equals(id));
            saveData();
            refreshAll();
        });

        gbc.gridx = 0; gbc.gridy = 4;
        form.add(addBtn, gbc);
        gbc.gridx = 1; gbc.gridy = 4;
        form.add(removeBtn, gbc);

        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    // ---------- Issue / Return tab ----------

    private JPanel buildIssueReturnPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ISSUE
        JPanel issuePanel = new JPanel(new GridBagLayout());
        issuePanel.setBorder(BorderFactory.createTitledBorder("Issue a Book"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<Member> memberCombo = new JComboBox<>();
        JComboBox<Book> bookCombo = new JComboBox<>();
        addFormRow(issuePanel, gbc, 0, "Member:", memberCombo);
        addFormRow(issuePanel, gbc, 1, "Book:", bookCombo);

        JButton issueBtn = new JButton("Issue Book");
        issueBtn.addActionListener(e -> {
            Member m = (Member) memberCombo.getSelectedItem();
            Book b = (Book) bookCombo.getSelectedItem();
            if (m == null || b == null) {
                JOptionPane.showMessageDialog(this, "Add at least one member and one available book first.",
                        "Not Available", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!b.isAvailable()) {
                JOptionPane.showMessageDialog(this, "No available copies of this book.",
                        "Unavailable", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String txnId = String.format("T%03d", transactionCounter++);
            Transaction t = new Transaction(txnId, m.getMemberId(), b.getBookId(), LocalDate.now());
            transactions.add(t);
            b.decrementAvailable();
            saveData();
            refreshAll();
            JOptionPane.showMessageDialog(this, "Issued. Due date: " + t.getDueDate());
        });

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        issuePanel.add(issueBtn, gbc);

        // RETURN
        JPanel returnPanel = new JPanel(new GridBagLayout());
        returnPanel.setBorder(BorderFactory.createTitledBorder("Return a Book"));
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(6, 6, 6, 6);
        gbc2.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<Transaction> openTxnCombo = new JComboBox<>();
        addFormRow(returnPanel, gbc2, 0, "Open Loan:", openTxnCombo);

        JLabel fineInfoLbl = new JLabel(" ");
        gbc2.gridx = 0; gbc2.gridy = 1; gbc2.gridwidth = 2;
        returnPanel.add(fineInfoLbl, gbc2);

        JButton returnBtn = new JButton("Return Book");
        returnBtn.addActionListener(e -> {
            Transaction t = (Transaction) openTxnCombo.getSelectedItem();
            if (t == null) {
                JOptionPane.showMessageDialog(this, "No open loans to return.", "Not Available", JOptionPane.WARNING_MESSAGE);
                return;
            }
            LocalDate today = LocalDate.now();
            t.markReturned(today);
            double fine = t.calculateFine(today);
            books.stream().filter(b -> b.getBookId().equals(t.getBookId())).findFirst()
                    .ifPresent(Book::incrementAvailable);
            saveData();
            refreshAll();
            String msg = fine > 0
                    ? String.format("Returned. Late fee due: %.2f (%d day(s) late).", fine, t.daysOverdue(today))
                    : "Returned on time. No fine.";
            JOptionPane.showMessageDialog(this, msg);
        });

        gbc2.gridx = 0; gbc2.gridy = 2; gbc2.gridwidth = 2;
        returnPanel.add(returnBtn, gbc2);

        // Update combos whenever tabs are shown - simplest approach: refresh on selection change too
        memberCombo.addPopupMenuListener(new PopupRefreshListener(() -> populateMemberCombo(memberCombo)));
        bookCombo.addPopupMenuListener(new PopupRefreshListener(() -> populateBookCombo(bookCombo)));
        openTxnCombo.addPopupMenuListener(new PopupRefreshListener(() -> populateOpenTxnCombo(openTxnCombo)));

        panel.add(issuePanel);
        panel.add(returnPanel);

        // store references for refreshAll to update
        this.memberComboRef = memberCombo;
        this.bookComboRef = bookCombo;
        this.openTxnComboRef = openTxnCombo;

        return panel;
    }

    // Combo box references kept so refreshAll() can repopulate them
    private JComboBox<Member> memberComboRef;
    private JComboBox<Book> bookComboRef;
    private JComboBox<Transaction> openTxnComboRef;

    private void populateMemberCombo(JComboBox<Member> combo) {
        Object selected = combo.getSelectedItem();
        combo.removeAllItems();
        for (Member m : members) combo.addItem(m);
        if (selected != null) combo.setSelectedItem(selected);
    }

    private void populateBookCombo(JComboBox<Book> combo) {
        Object selected = combo.getSelectedItem();
        combo.removeAllItems();
        for (Book b : books) if (b.isAvailable()) combo.addItem(b);
        if (selected != null) combo.setSelectedItem(selected);
    }

    private void populateOpenTxnCombo(JComboBox<Transaction> combo) {
        Object selected = combo.getSelectedItem();
        combo.removeAllItems();
        for (Transaction t : transactions) if (!t.isReturned()) combo.addItem(t);
        if (selected != null) combo.setSelectedItem(selected);
    }

    /** Small helper: refresh a combo's contents right before its dropdown opens. */
    private static class PopupRefreshListener implements javax.swing.event.PopupMenuListener {
        private final Runnable refreshAction;
        PopupRefreshListener(Runnable refreshAction) { this.refreshAction = refreshAction; }
        @Override
        public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) { refreshAction.run(); }
        @Override
        public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) { }
        @Override
        public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) { }
    }

    // ---------- Transactions tab ----------

    private JPanel buildTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        transactionTableModel = new DefaultTableModel(
                new Object[]{"Txn ID", "Member", "Book", "Issue Date", "Due Date", "Return Date", "Fine", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(transactionTableModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshAll());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(refreshBtn);
        panel.add(top, BorderLayout.NORTH);

        return panel;
    }

    // ---------- Shared helpers ----------

    private void addFormRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        form.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.gridy = row;
        form.add(field, gbc);
    }

    private String memberName(String memberId) {
        return members.stream().filter(m -> m.getMemberId().equals(memberId))
                .map(Member::getName).findFirst().orElse(memberId);
    }

    private String bookTitle(String bookId) {
        return books.stream().filter(b -> b.getBookId().equals(bookId))
                .map(Book::getTitle).findFirst().orElse(bookId);
    }

    /** Refreshes every table, combo box, and dashboard stat from the current in-memory data. */
    private void refreshAll() {
        LocalDate today = LocalDate.now();
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;

        // Members table
        memberTableModel.setRowCount(0);
        for (Member m : members) {
            memberTableModel.addRow(new Object[]{
                    m.getMemberId(), m.getName(), m.getEmail(), m.getPhone(), m.getJoinDate().format(fmt)
            });
        }

        // Books table
        bookTableModel.setRowCount(0);
        for (Book b : books) {
            bookTableModel.addRow(new Object[]{
                    b.getBookId(), b.getTitle(), b.getAuthor(), b.getIsbn(), b.getTotalCopies(), b.getAvailableCopies()
            });
        }

        // Transactions table
        transactionTableModel.setRowCount(0);
        int issuedCount = 0;
        for (Transaction t : transactions) {
            if (!t.isReturned()) issuedCount++;
            double fine = t.calculateFine(today);
            String status = t.isReturned() ? "Returned" : (t.isCurrentlyOverdue(today) ? "Overdue" : "Issued");
            transactionTableModel.addRow(new Object[]{
                    t.getTransactionId(),
                    memberName(t.getMemberId()),
                    bookTitle(t.getBookId()),
                    t.getIssueDate().format(fmt),
                    t.getDueDate().format(fmt),
                    t.getReturnDate() == null ? "-" : t.getReturnDate().format(fmt),
                    String.format("%.2f", fine),
                    status
            });
        }

        // Overdue table + outstanding fines
        overdueTableModel.setRowCount(0);
        double outstandingFines = 0;
        int overdueCount = 0;
        for (Transaction t : transactions) {
            if (t.isCurrentlyOverdue(today)) {
                overdueCount++;
                double fine = t.calculateFine(today);
                outstandingFines += fine;
                overdueTableModel.addRow(new Object[]{
                        t.getTransactionId(),
                        memberName(t.getMemberId()),
                        bookTitle(t.getBookId()),
                        t.getDueDate().format(fmt),
                        t.daysOverdue(today),
                        String.format("%.2f", fine)
                });
            }
        }

        // Dashboard stats
        lblTotalMembers.setText(String.valueOf(members.size()));
        lblTotalBooks.setText(String.valueOf(books.size()));
        lblBooksIssued.setText(String.valueOf(issuedCount));
        lblOverdueCount.setText(String.valueOf(overdueCount));
        lblOutstandingFines.setText(String.format("%.2f", outstandingFines));

        // Combos
        if (memberComboRef != null) populateMemberCombo(memberComboRef);
        if (bookComboRef != null) populateBookCombo(bookComboRef);
        if (openTxnComboRef != null) populateOpenTxnCombo(openTxnComboRef);
    }
}
