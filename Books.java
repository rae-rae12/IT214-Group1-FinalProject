import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Books extends JFrame {
    private JTextField txtISBN, txtTitle, txtAuthor, txtPublisher, txtQuantity, txtSearch;
    private JComboBox<String> cmbCategory;
    private JTable table;
    private DefaultTableModel model;
    private int selectedID = -1;

    public Books() {
        setTitle("Books Management");
        setSize(1050, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel heading = new JLabel("BOOKS MANAGEMENT");
        heading.setFont(new Font("Arial", Font.BOLD, 25));

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Book Information"));

        txtISBN = new JTextField();
        txtTitle = new JTextField();
        txtAuthor = new JTextField();
        txtPublisher = new JTextField();
        txtQuantity = new JTextField();
        cmbCategory = new JComboBox<>(new String[] {
            "Information Technology", "Science", "Mathematics",
            "English", "History", "Literature", "Other"
        });

        form.add(new JLabel("ISBN:")); form.add(txtISBN);
        form.add(new JLabel("Book Title:")); form.add(txtTitle);
        form.add(new JLabel("Author:")); form.add(txtAuthor);
        form.add(new JLabel("Category:")); form.add(cmbCategory);
        form.add(new JLabel("Publisher:")); form.add(txtPublisher);
        form.add(new JLabel("Quantity:")); form.add(txtQuantity);

        JButton btnAdd = new JButton("Add Book");
        JButton btnEdit = new JButton("Edit Book");
        JButton btnDelete = new JButton("Delete Book");
        JButton btnClear = new JButton("Clear");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(btnAdd); buttons.add(btnEdit); buttons.add(btnDelete); buttons.add(btnClear);

        txtSearch = new JTextField();
        JButton btnSearch = new JButton("Search");
        JButton btnRefresh = new JButton("Refresh");
        JPanel searchButtons = new JPanel();
        searchButtons.add(btnSearch); searchButtons.add(btnRefresh);
        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.add(new JLabel("Search Book:"), BorderLayout.WEST);
        searchPanel.add(txtSearch, BorderLayout.CENTER);
        searchPanel.add(searchButtons, BorderLayout.EAST);

        model = new DefaultTableModel(new String[] {
            "ID", "ISBN", "Book Title", "Author", "Category",
            "Publisher", "Quantity", "Available"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.add(searchPanel, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        content.add(heading, BorderLayout.NORTH);
        content.add(top, BorderLayout.CENTER);
        content.add(center, BorderLayout.SOUTH);
        add(content);

        btnAdd.addActionListener(e -> addBook());
        btnEdit.addActionListener(e -> editBook());
        btnDelete.addActionListener(e -> deleteBook());
        btnSearch.addActionListener(e -> searchBooks());
        txtSearch.addActionListener(e -> searchBooks());
        btnRefresh.addActionListener(e -> { txtSearch.setText(""); loadBooks(""); });
        btnClear.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.convertRowIndexToModel(table.getSelectedRow());
                selectedID = Integer.parseInt(model.getValueAt(row, 0).toString());
                txtISBN.setText(cell(row, 1));
                txtTitle.setText(cell(row, 2));
                txtAuthor.setText(cell(row, 3));
                cmbCategory.setSelectedItem(model.getValueAt(row, 4));
                txtPublisher.setText(cell(row, 5));
                txtQuantity.setText(cell(row, 6));
            }
        });

        loadBooks("");
    }

    // Uses the exact same MySQL connection method as LibraryMain.java.
    private Connection connect() throws SQLException {
        return DBConnection.getConnection();
    }

    private String cell(int row, int column) {
        Object value = model.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void addBook() {
        if (!validateFields()) return;
        String sql = "INSERT INTO books (isbn, title, author, category, publisher, quantity, available_quantity) "
           + "VALUES (?, ?, ?, ?, ?, ?, ?)";
           
        try (Connection con = connect(); PreparedStatement pst = con.prepareStatement(sql)) {
            int qty = Integer.parseInt(txtQuantity.getText().trim());
            pst.setString(1, txtISBN.getText().trim());
            pst.setString(2, txtTitle.getText().trim());
            pst.setString(3, txtAuthor.getText().trim());
            pst.setString(4, cmbCategory.getSelectedItem().toString());
            pst.setString(5, txtPublisher.getText().trim());
            pst.setInt(6, qty);
            pst.setInt(7, qty);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Book added successfully!");
            clearFields();
            loadBooks("");
        } catch (SQLException ex) {
            showError("Add Error", ex);
        }
    }

    private void editBook() {
        if (selectedID == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book first.");
            return;
        }
        if (!validateFields()) return;
        String sql = "UPDATE books SET isbn=?, title=?, author=?, category=?, publisher=?, "
                   + "quantity=?, available_quantity=available_quantity + (? - quantity) WHERE book_id=?";
        try (Connection con = connect(); PreparedStatement pst = con.prepareStatement(sql)) {
            int qty = Integer.parseInt(txtQuantity.getText().trim());
            pst.setString(1, txtISBN.getText().trim());
            pst.setString(2, txtTitle.getText().trim());
            pst.setString(3, txtAuthor.getText().trim());
            pst.setString(4, cmbCategory.getSelectedItem().toString());
            pst.setString(5, txtPublisher.getText().trim());
            pst.setInt(6, qty);
            pst.setInt(7, qty);
            pst.setInt(8, selectedID);
            int count = pst.executeUpdate();
            JOptionPane.showMessageDialog(this, count > 0 ? "Book updated successfully!" : "Book record not found.");
            clearFields();
            loadBooks("");
        } catch (SQLException ex) {
            showError("Edit Error", ex);
        }
    }

    private void deleteBook() {
        if (selectedID == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this book?",
                "Delete Confirmation", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM books WHERE book_id=?";
        try (Connection con = connect(); PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, selectedID);
            int count = pst.executeUpdate();
            JOptionPane.showMessageDialog(this, count > 0 ? "Book deleted successfully!" : "Book record not found.");
            clearFields();
            loadBooks("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Delete Error: The book may have existing borrowing records.\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchBooks() { loadBooks(txtSearch.getText().trim()); }

    private void loadBooks(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT book_id, isbn, title, author, category, publisher, quantity, available_quantity "
                   + "FROM books WHERE isbn LIKE ? OR title LIKE ? OR author LIKE ? ORDER BY book_id DESC";
        try (Connection con = connect(); PreparedStatement pst = con.prepareStatement(sql)) {
            String key = "%" + keyword + "%";
            pst.setString(1, key);
            pst.setString(2, key);
            pst.setString(3, key);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[] {
                        rs.getInt("book_id"), rs.getString("isbn"), rs.getString("title"),
                        rs.getString("author"), rs.getString("category"), rs.getString("publisher"),
                        rs.getInt("quantity"), rs.getInt("available_quantity")
                    });
                }
            }
        } catch (SQLException ex) {
            showError("Load Error", ex);
        }
    }

    private boolean validateFields() {
        if (txtISBN.getText().trim().isEmpty() || txtTitle.getText().trim().isEmpty()
                || txtAuthor.getText().trim().isEmpty() || txtQuantity.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in ISBN, Book Title, Author, and Quantity.");
            return false;
        }
        try {
            if (Integer.parseInt(txtQuantity.getText().trim()) < 0) {
                JOptionPane.showMessageDialog(this, "Quantity cannot be negative.");
                return false;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a valid whole number.");
            return false;
        }
        return true;
    }

    private void clearFields() {
        txtISBN.setText("");
        txtTitle.setText("");
        txtAuthor.setText("");
        txtPublisher.setText("");
        txtQuantity.setText("");
        cmbCategory.setSelectedIndex(0);
        selectedID = -1;
        table.clearSelection();
    }

    private void showError(String title, SQLException ex) {
        JOptionPane.showMessageDialog(this, title + ": " + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }

    // Optional standalone test. LibraryMain.java remains the application's main class.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Books().setVisible(true));
    }
}
