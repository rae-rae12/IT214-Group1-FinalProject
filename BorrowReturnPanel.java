
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class BorrowReturnPanel extends JPanel {

    private JTable borrowingTable;
    private JTable returnsTable;
    private JTable overdueTable;

    private DefaultTableModel borrowingModel;
    private DefaultTableModel returnsModel;
    private DefaultTableModel overdueModel;

    private JTextField borrowerIdField;
    private JTextField bookIdField;
    private JTextField borrowDateField;
    private JTextField dueDateField;

    private JTextField returnBorrowingIdField;
    private JTextField remarksField;

    private JTabbedPane tabs;

    public BorrowReturnPanel(CardLayout layout, JPanel main) {
    

        setLayout(new BorderLayout());

        JLabel title = new JLabel(
                "Borrowing, Returns & Overdue Records",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(15, 5, 15, 5));

        JButton backButton = new JButton("Back to Dashboard");
        backButton.addActionListener(e ->
                layout.show(main, "DASHBOARD")
        );

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(backButton, BorderLayout.WEST);
        topPanel.add(title, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        tabs = new JTabbedPane();

        tabs.addTab("Borrowing", createBorrowingPanel());
        tabs.addTab("Returns", createReturnsPanel());
        tabs.addTab("Overdue Records", createOverduePanel());

        add(tabs, BorderLayout.CENTER);

        refreshAllTables();
    }

    public void showTab(int index) {
        if (index >= 0 && index < tabs.getTabCount()) {
            tabs.setSelectedIndex(index);
        }
    }

    // ================= BORROWING =================

    private JPanel createBorrowingPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));

        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        borrowerIdField = new JTextField();
        bookIdField = new JTextField();
        borrowDateField = new JTextField(LocalDate.now().toString());
        dueDateField = new JTextField();

        form.add(new JLabel("Borrower ID:"));
        form.add(borrowerIdField);

        form.add(new JLabel("Book ID:"));
        form.add(bookIdField);

        form.add(new JLabel("Borrow Date (YYYY-MM-DD):"));
        form.add(borrowDateField);

        form.add(new JLabel("Due Date (YYYY-MM-DD):"));
        form.add(dueDateField);

        JButton borrowButton = new JButton("Borrow Book");
        JButton refreshButton = new JButton("Refresh Records");

        form.add(borrowButton);
        form.add(refreshButton);

        borrowingModel = new DefaultTableModel(
                new String[]{
                    "Borrowing ID",
                    "Borrower",
                    "Book",
                    "Borrow Date",
                    "Due Date",
                    "Status"
                }, 0
        );

        borrowingTable = new JTable(borrowingModel);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(borrowingTable), BorderLayout.CENTER);

        borrowButton.addActionListener(e -> borrowBook());
        refreshButton.addActionListener(e -> loadBorrowingRecords());

        return panel;
    }

    private void borrowBook() {

        try {
            int borrowerId = Integer.parseInt(borrowerIdField.getText().trim());
            int bookId = Integer.parseInt(bookIdField.getText().trim());

            Date borrowDate = Date.valueOf(borrowDateField.getText().trim());
            Date dueDate = Date.valueOf(dueDateField.getText().trim());

            if (dueDate.before(borrowDate)) {
                throw new IllegalArgumentException(
                        "Due date cannot be earlier than borrow date."
                );
            }

            try (Connection conn = DBConnection.getConnection()) {

                conn.setAutoCommit(false);

                try {
                    String checkSql =
                            "SELECT available_quantity FROM books WHERE book_id = ? FOR UPDATE";

                    try (PreparedStatement check = conn.prepareStatement(checkSql)) {
                        check.setInt(1, bookId);

                        try (ResultSet rs = check.executeQuery()) {
                            if (!rs.next()) {
                                throw new IllegalArgumentException("Book ID not found.");
                            }

                            if (rs.getInt("available_quantity") <= 0) {
                                throw new IllegalArgumentException("This book is not available.");
                            }
                        }
                    }

                    String borrowerSql =
                            "SELECT borrower_id FROM borrowers WHERE borrower_id = ?";

                    try (PreparedStatement check = conn.prepareStatement(borrowerSql)) {
                        check.setInt(1, borrowerId);

                        try (ResultSet rs = check.executeQuery()) {
                            if (!rs.next()) {
                                throw new IllegalArgumentException("Borrower ID not found.");
                            }
                        }
                    }

                    String insertSql =
                            "INSERT INTO borrowing "
                            + "(borrower_id, book_id, borrow_date, due_date, status) "
                            + "VALUES (?, ?, ?, ?, 'Borrowed')";

                    try (PreparedStatement pst = conn.prepareStatement(insertSql)) {
                        pst.setInt(1, borrowerId);
                        pst.setInt(2, bookId);
                        pst.setDate(3, borrowDate);
                        pst.setDate(4, dueDate);
                        pst.executeUpdate();
                    }

                    String updateSql =
                            "UPDATE books SET available_quantity = available_quantity - 1 "
                            + "WHERE book_id = ?";

                    try (PreparedStatement pst = conn.prepareStatement(updateSql)) {
                        pst.setInt(1, bookId);
                        pst.executeUpdate();
                    }

                    conn.commit();

                    JOptionPane.showMessageDialog(this, "Book borrowed successfully!");

                    borrowerIdField.setText("");
                    bookIdField.setText("");
                    borrowDateField.setText(LocalDate.now().toString());
                    dueDateField.setText("");

                    refreshAllTables();

                } catch (SQLException | IllegalArgumentException ex) {
                    conn.rollback();
                    throw ex;
                }
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Borrower ID and Book ID must be numbers.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Database error: " + ex.getMessage());
        }
    }

    private void loadBorrowingRecords() {

        borrowingModel.setRowCount(0);

        String sql =
                "SELECT b.borrowing_id, br.full_name, bk.title, "
                + "b.borrow_date, b.due_date, b.status "
                + "FROM borrowing b "
                + "JOIN borrowers br ON b.borrower_id = br.borrower_id "
                + "JOIN books bk ON b.book_id = bk.book_id "
                + "ORDER BY b.borrowing_id DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                borrowingModel.addRow(new Object[]{
                    rs.getInt("borrowing_id"),
                    rs.getString("full_name"),
                    rs.getString("title"),
                    rs.getDate("borrow_date"),
                    rs.getDate("due_date"),
                    rs.getString("status")
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load borrowing records: " + ex.getMessage());
        }
    }

    // ================= RETURNS ==================

    private JPanel createReturnsPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));

        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        returnBorrowingIdField = new JTextField();
        remarksField = new JTextField();

        form.add(new JLabel("Borrowing ID:"));
        form.add(returnBorrowingIdField);

        form.add(new JLabel("Remarks:"));
        form.add(remarksField);

        JButton returnButton = new JButton("Return Book");
        JButton refreshButton = new JButton("Refresh Records");

        form.add(returnButton);
        form.add(refreshButton);

        returnsModel = new DefaultTableModel(
                new String[]{
                    "Return ID",
                    "Borrowing ID",
                    "Return Date",
                    "Remarks"
                }, 0
        );

        returnsTable = new JTable(returnsModel);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(returnsTable), BorderLayout.CENTER);

        returnButton.addActionListener(e -> returnBook());
        refreshButton.addActionListener(e -> loadReturnsRecords());

        return panel;
    }

    private void returnBook() {

        try {
            int borrowingId =
                    Integer.parseInt(returnBorrowingIdField.getText().trim());

            String remarks = remarksField.getText().trim();

            try (Connection conn = DBConnection.getConnection()) {

                conn.setAutoCommit(false);

                try {
                    int bookId;

                    String checkSql =
                            "SELECT book_id, status FROM borrowing "
                            + "WHERE borrowing_id = ? FOR UPDATE";

                    try (PreparedStatement check = conn.prepareStatement(checkSql)) {
                        check.setInt(1, borrowingId);

                        try (ResultSet rs = check.executeQuery()) {
                            if (!rs.next()) {
                                throw new IllegalArgumentException(
                                        "Borrowing record not found.");
                            }

                            if ("Returned".equalsIgnoreCase(rs.getString("status"))) {
                                throw new IllegalArgumentException(
                                        "This book has already been returned.");
                            }

                            bookId = rs.getInt("book_id");
                        }
                    }

                    String insertSql =
                            "INSERT INTO returns "
                            + "(borrowing_id, return_date, remarks) "
                            + "VALUES (?, CURDATE(), ?)";

                    try (PreparedStatement pst = conn.prepareStatement(insertSql)) {
                        pst.setInt(1, borrowingId);
                        pst.setString(2, remarks);
                        pst.executeUpdate();
                    }

                    String updateBorrowing =
                            "UPDATE borrowing SET status = 'Returned' "
                            + "WHERE borrowing_id = ?";

                    try (PreparedStatement pst = conn.prepareStatement(updateBorrowing)) {
                        pst.setInt(1, borrowingId);
                        pst.executeUpdate();
                    }

                    String updateBook =
                            "UPDATE books SET available_quantity = available_quantity + 1 "
                            + "WHERE book_id = ?";

                    try (PreparedStatement pst = conn.prepareStatement(updateBook)) {
                        pst.setInt(1, bookId);
                        pst.executeUpdate();
                    }

                    conn.commit();

                    JOptionPane.showMessageDialog(this, "Book returned successfully!");

                    returnBorrowingIdField.setText("");
                    remarksField.setText("");

                    refreshAllTables();

                } catch (SQLException | IllegalArgumentException ex) {
                    conn.rollback();
                    throw ex;
                }
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Borrowing ID must be a number.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Return error: " + ex.getMessage());
        }
    }

    private void loadReturnsRecords() {

        returnsModel.setRowCount(0);

        String sql =
                "SELECT r.return_id, r.borrowing_id, r.return_date, r.remarks "
                + "FROM returns r "
                + "ORDER BY r.return_id DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                returnsModel.addRow(new Object[]{
                    rs.getInt("return_id"),
                    rs.getInt("borrowing_id"),
                    rs.getDate("return_date"),
                    rs.getString("remarks")
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load return records: " + ex.getMessage());
        }
    }

    // ================= OVERDUE RECORDS =================

    private JPanel createOverduePanel() {

        JPanel panel = new JPanel(new BorderLayout());

        overdueModel = new DefaultTableModel(
                new String[]{
                    "Overdue ID",
                    "Borrowing ID",
                    "Borrower",
                    "Book",
                    "Due Date",
                    "Overdue Days",
                    "Penalty Amount"
                }, 0
        );

        overdueTable = new JTable(overdueModel);

        JButton refreshButton = new JButton("Refresh Overdue Records");
        refreshButton.addActionListener(e -> loadOverdueRecords());

        panel.add(refreshButton, BorderLayout.NORTH);
        panel.add(new JScrollPane(overdueTable), BorderLayout.CENTER);

        return panel;
    }

    private void loadOverdueRecords() {

        overdueModel.setRowCount(0);

        String sql =
                "SELECT o.overdue_id, o.borrowing_id, "
                + "br.full_name, bk.title, b.due_date, "
                + "o.overdue_days, o.penalty_amount "
                + "FROM overdue_records o "
                + "JOIN borrowing b ON o.borrowing_id = b.borrowing_id "
                + "JOIN borrowers br ON b.borrower_id = br.borrower_id "
                + "JOIN books bk ON b.book_id = bk.book_id "
                + "ORDER BY o.overdue_days DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                overdueModel.addRow(new Object[]{
                    rs.getInt("overdue_id"),
                    rs.getInt("borrowing_id"),
                    rs.getString("full_name"),
                    rs.getString("title"),
                    rs.getDate("due_date"),
                    rs.getInt("overdue_days"),
                    rs.getBigDecimal("penalty_amount")
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load overdue records: " + ex.getMessage());
        }
    }

    // ================= REFRESH ALL =================

    private void refreshAllTables() {
        loadBorrowingRecords();
        loadReturnsRecords();
        loadOverdueRecords();
    }
}
