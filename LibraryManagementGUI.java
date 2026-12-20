package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import model.Book;
import service.LibraryService;

public class LibraryManagementGUI extends JFrame {
    private JTextField txtId;
    private JTextField txtTitle;
    private JTextField txtAuthor;
    private JTextField txtCategory;

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnSearch;
    private JButton btnIssue;
    private JButton btnReturn;
    private JButton btnClear;

    private JTable bookTable;
    private DefaultTableModel tableModel;
    private LibraryService libraryService;

    public LibraryManagementGUI() {
        libraryService = new LibraryService();

        setTitle("Library Management System");
        setSize(1050, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel heading = new JLabel(
                "LIBRARY MANAGEMENT SYSTEM", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        mainPanel.add(heading, BorderLayout.NORTH);

        // Book information form
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 15));
        formPanel.setBorder(
                BorderFactory.createTitledBorder("Book Information"));

        formPanel.add(new JLabel("Book ID:"));
        txtId = new JTextField();
        formPanel.add(txtId);

        formPanel.add(new JLabel("Book Title:"));
        txtTitle = new JTextField();
        formPanel.add(txtTitle);

        formPanel.add(new JLabel("Author:"));
        txtAuthor = new JTextField();
        formPanel.add(txtAuthor);

        formPanel.add(new JLabel("Category:"));
        txtCategory = new JTextField();
        formPanel.add(txtCategory);

        // Table
        String[] columns = {
                "Book ID", "Title", "Author", "Category", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bookTable = new JTable(tableModel);
        bookTable.setRowHeight(24);

        JScrollPane scrollPane = new JScrollPane(bookTable);
        scrollPane.setBorder(
                BorderFactory.createTitledBorder("Book Records"));

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 12, 12));
        centerPanel.add(formPanel);
        centerPanel.add(scrollPane);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(2, 4, 8, 8));

        btnAdd = new JButton("Add Book");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnSearch = new JButton("Search");
        btnIssue = new JButton("Issue Book");
        btnReturn = new JButton("Return Book");
        btnClear = new JButton("Clear");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnIssue);
        buttonPanel.add(btnReturn);
        buttonPanel.add(btnClear);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);

        // Button actions
        btnAdd.addActionListener(e -> addBook());
        btnUpdate.addActionListener(e -> updateBook());
        btnDelete.addActionListener(e -> deleteBook());
        btnSearch.addActionListener(e -> searchBook());
        btnIssue.addActionListener(e -> issueBook());
        btnReturn.addActionListener(e -> returnBook());
        btnClear.addActionListener(e -> clearFields());

        // When a table row is selected, show its data in the form
        bookTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedBook();
            }
        });

        setVisible(true);
    }

    private boolean validateFields() {
        String id = txtId.getText().trim();
        String title = txtTitle.getText().trim();
        String author = txtAuthor.getText().trim();
        String category = txtCategory.getText().trim();

        if (id.isEmpty() || title.isEmpty()
                || author.isEmpty() || category.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Please fill in all fields.");
            return false;
        }
        return true;
    }

    private void addBook() {
        if (!validateFields()) {
            return;
        }

        Book book = new Book(
                txtId.getText().trim(),
                txtTitle.getText().trim(),
                txtAuthor.getText().trim(),
                txtCategory.getText().trim(),
                "Available"
        );

        if (libraryService.addBook(book)) {
            refreshTable();
            JOptionPane.showMessageDialog(
                    this, "Book added successfully!");
            clearFields();
        } else {
            JOptionPane.showMessageDialog(
                    this, "This Book ID already exists!");
        }
    }

    private void searchBook() {
        String id = txtId.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Please enter a Book ID.");
            return;
        }

        Book book = libraryService.searchBook(id);

        if (book == null) {
            JOptionPane.showMessageDialog(this, "Book not found!");
        } else {
            showBookInFields(book);
            JOptionPane.showMessageDialog(this, "Book found!");
        }
    }

    private void updateBook() {
        if (!validateFields()) {
            return;
        }

        boolean updated = libraryService.updateBook(
                txtId.getText().trim(),
                txtTitle.getText().trim(),
                txtAuthor.getText().trim(),
                txtCategory.getText().trim()
        );

        if (updated) {
            refreshTable();
            JOptionPane.showMessageDialog(
                    this, "Book updated successfully!");
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "Book not found!");
        }
    }

    private void deleteBook() {
        String id = txtId.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Please enter a Book ID.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this book?",
                "Delete Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            if (libraryService.deleteBook(id)) {
                refreshTable();
                JOptionPane.showMessageDialog(
                        this, "Book deleted successfully!");
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Book not found!");
            }
        }
    }

    private void issueBook() {
        changeStatus("Issued");
    }

    private void returnBook() {
        changeStatus("Available");
    }

    private void changeStatus(String status) {
        String id = txtId.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Please enter a Book ID.");
            return;
        }

        if (libraryService.changeBookStatus(id, status)) {
            refreshTable();
            Book book = libraryService.searchBook(id);
            showBookInFields(book);
            JOptionPane.showMessageDialog(
                    this, "Book status changed to " + status + ".");
        } else {
            JOptionPane.showMessageDialog(this, "Book not found!");
        }
    }

    private void showBookInFields(Book book) {
        txtId.setText(book.getBookId());
        txtTitle.setText(book.getTitle());
        txtAuthor.setText(book.getAuthor());
        txtCategory.setText(book.getCategory());
    }

    private void clearFields() {
        txtId.setText("");
        txtTitle.setText("");
        txtAuthor.setText("");
        txtCategory.setText("");
        bookTable.clearSelection();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);

        for (Book book : libraryService.getAllBooks()) {
            Object[] row = {
                    book.getBookId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getCategory(),
                    book.getStatus()
            };
            tableModel.addRow(row);
        }
    }

    private void loadSelectedBook() {
        int selectedRow = bookTable.getSelectedRow();

        if (selectedRow >= 0) {
            txtId.setText(
                    tableModel.getValueAt(selectedRow, 0).toString());
            txtTitle.setText(
                    tableModel.getValueAt(selectedRow, 1).toString());
            txtAuthor.setText(
                    tableModel.getValueAt(selectedRow, 2).toString());
            txtCategory.setText(
                    tableModel.getValueAt(selectedRow, 3).toString());
        }
    }
}
