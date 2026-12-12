import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Books extends JFrame {

    private JTextField txtISBN, txtTitle, txtAuthor;
    private JTextField txtPublisher, txtQuantity, txtSearch;
    private JComboBox<String> cmbCategory;
    private JTable table;
    private DefaultTableModel model;

    private int selectedID = -1;

    private final String URL =
            "jdbc:mysql://localhost:3306/school_library_db";
    private final String USER = "root";
    private final String PASSWORD = "";

    public Books() {

        setTitle("Books Management");
        setSize(1050, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("BOOKS MANAGEMENT");
        heading.setFont(new Font("Arial", Font.BOLD, 25));

        main.add(heading, BorderLayout.NORTH);

        // BOOK INFORMATION FORM
        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Book Information"));

        txtISBN = new JTextField();
        txtTitle = new JTextField();
        txtAuthor = new JTextField();
        txtPublisher = new JTextField();
        txtQuantity = new JTextField();

        cmbCategory = new JComboBox<>(new String[]{
            "Information Technology",
            "Science",
            "Mathematics",
            "English",
            "History",
            "Literature",
            "Other"
        });

        form.add(new JLabel("ISBN:"));
        form.add(txtISBN);

        form.add(new JLabel("Book Title:"));
        form.add(txtTitle);

        form.add(new JLabel("Author:"));
        form.add(txtAuthor);

        form.add(new JLabel("Category:"));
        form.add(cmbCategory);

        form.add(new JLabel("Publisher:"));
        form.add(txtPublisher);

        form.add(new JLabel("Quantity:"));
        form.add(txtQuantity);

        // BUTTONS
        JButton btnAdd = new JButton("Add Book");
        JButton btnEdit = new JButton("Edit Book");
        JButton btnDelete = new JButton("Delete Book");
        JButton btnClear = new JButton("Clear");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));

        buttons.add(btnAdd);
        buttons.add(btnEdit);
        buttons.add(btnDelete);
        buttons.add(btnClear);

        // SEARCH PANEL
        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));

        txtSearch = new JTextField();
        JButton btnSearch = new JButton("Search");
        JButton btnRefresh = new JButton("Refresh");

        JPanel searchButtons = new JPanel();
        searchButtons.add(btnSearch);
        searchButtons.add(btnRefresh);

        searchPanel.add(new JLabel("Search Book:"), BorderLayout.WEST);
        searchPanel.add(txtSearch, BorderLayout.CENTER);
        searchPanel.add(searchButtons, BorderLayout.EAST);

        // BOOK TABLE
        model = new DefaultTableModel(
            new String[]{
                "ID", "ISBN", "Book Title", "Author",
                "Category", "Publisher", "Quantity",
                "Available"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(form, BorderLayout.CENTER);
        topPanel.add(buttons, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scroll, BorderLayout.CENTER);

        main.add(topPanel, BorderLayout.NORTH);
        main.add(centerPanel, BorderLayout.CENTER);

        add(main);

        // ADD FUNCTION
        btnAdd.addActionListener(e -> addBook());

        // EDIT FUNCTION
        btnEdit.addActionListener(e -> editBook());

        // DELETE FUNCTION
        btnDelete.addActionListener(e -> deleteBook());

        // SEARCH FUNCTION
        btnSearch.addActionListener(e -> searchBooks());

        txtSearch.addActionListener(e -> searchBooks());

        // REFRESH FUNCTION
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadBooks("");
        });

        // CLEAR FUNCTION
        btnClear.addActionListener(e -> clearFields());

        // SELECT TABLE ROW
        table.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && table.getSelectedRow() != -1) {

                int row = table.getSelectedRow();

                selectedID = Integer.parseInt(
                    model.getValueAt(row, 0).toString()
                );

                txtISBN.setText(model.getValueAt(row, 1).toString());
                txtTitle.setText(model.getValueAt(row, 2).toString());
                txtAuthor.setText(model.getValueAt(row, 3).toString());
                cmbCategory.setSelectedItem(model.getValueAt(row, 4));
                txtPublisher.setText(model.getValueAt(row, 5).toString());
                txtQuantity.setText(model.getValueAt(row, 6).toString());
            }
        });

        loadBooks("");
    }

    // DATABASE CONNECTION
    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // ADD BOOK
    private void addBook() {

        if (!validateFields()) return;

        String sql = "INSERT INTO books "
                + "(isbn, book_title, author, category, publisher, "
                + "quantity, available_quantity) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = connect();
             PreparedStatement pst = con.prepareStatement(sql)) {

            int quantity = Integer.parseInt(txtQuantity.getText().trim());

            pst.setString(1, txtISBN.getText().trim());
            pst.setString(2, txtTitle.getText().trim());
            pst.setString(3, txtAuthor.getText().trim());
            pst.setString(4, cmbCategory.getSelectedItem().toString());
            pst.setString(5, txtPublisher.getText().trim());
            pst.setInt(6, quantity);
            pst.setInt(7, quantity);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Book added successfully!");

            clearFields();
            loadBooks("");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Add Error: " + e.getMessage());
        }
    }

    // EDIT BOOK
    private void editBook() {

        if (selectedID == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a book first.");
            return;
        }

        if (!validateFields()) return;

        String sql = "UPDATE books SET isbn=?, book_title=?, "
                + "author=?, category=?, publisher=?, "
                + "quantity=?, available_quantity = "
                + "available_quantity + (? - quantity) "
                + "WHERE book_id=?";

        try (Connection con = connect();
             PreparedStatement pst = con.prepareStatement(sql)) {

            int quantity = Integer.parseInt(txtQuantity.getText().trim());

            pst.setString(1, txtISBN.getText().trim());
            pst.setString(2, txtTitle.getText().trim());
            pst.setString(3, txtAuthor.getText().trim());
            pst.setString(4, cmbCategory.getSelectedItem().toString());
            pst.setString(5, txtPublisher.getText().trim());
            pst.setInt(6, quantity);
            pst.setInt(7, quantity);
            pst.setInt(8, selectedID);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Book updated successfully!");

            clearFields();
            loadBooks("");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Edit Error: " + e.getMessage());
        }
    }

    // DELETE BOOK
    private void deleteBook() {

        if (selectedID == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a book first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this book?",
                "Delete Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            String sql = "DELETE FROM books WHERE book_id=?";

            try (Connection con = connect();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, selectedID);
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this,
                        "Book deleted successfully!");

                clearFields();
                loadBooks("");

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                        "Delete Error: Book may have existing borrowing records. "
                        + e.getMessage());
            }
        }
    }

    // SEARCH BOOK
    private void searchBooks() {
        loadBooks(txtSearch.getText().trim());
    }

    // DISPLAY BOOKS
    private void loadBooks(String keyword) {

        model.setRowCount(0);

        String sql = "SELECT * FROM books WHERE "
                + "isbn LIKE ? OR book_title LIKE ? "
                + "OR author LIKE ? ORDER BY book_id DESC";

        try (Connection con = connect();
             PreparedStatement pst = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            pst.setString(1, search);
            pst.setString(2, search);
            pst.setString(3, search);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("book_id"),
                    rs.getString("isbn"),
                    rs.getString("book_title"),
                    rs.getString("author"),
                    rs.getString("category"),
                    rs.getString("publisher"),
                    rs.getInt("quantity"),
                    rs.getInt("available_quantity")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Load Error: " + e.getMessage());
        }
    }

    // VALIDATION
    private boolean validateFields() {

        if (txtISBN.getText().trim().isEmpty()
                || txtTitle.getText().trim().isEmpty()
                || txtAuthor.getText().trim().isEmpty()
                || txtQuantity.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please fill in all required fields.");

            return false;
        }

        try {
            int quantity = Integer.parseInt(txtQuantity.getText().trim());

            if (quantity < 0) {
                JOptionPane.showMessageDialog(this,
                        "Quantity cannot be negative.");
                return false;
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Quantity must be a valid number.");
            return false;
        }

        return true;
    }

    // CLEAR FIELDS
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

    // MAIN METHOD
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Books().setVisible(true);
        });
    }
}
