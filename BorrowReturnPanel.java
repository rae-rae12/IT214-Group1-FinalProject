import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.border.*;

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

    
    private final Color darkBlue = new Color(20, 40, 75);
    private final Color lightBlue = new Color(240, 245, 250);
    private final Color blue = new Color(37, 99, 180);
    private final Color green = new Color(35, 145, 100);
    private final Color red = new Color(210, 70, 70);
    private final Color gray = new Color(105, 115, 130);
    private final Color textColor = new Color(45, 55, 75);

    public BorrowReturnPanel(CardLayout layout, JPanel main) {

        setLayout(new BorderLayout(15, 15));
        setBackground(lightBlue);
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

      

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(lightBlue);
        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(5, 5, 15, 5));

        JLabel title = new JLabel(
                "Borrowing, Returns & Overdue Records");

        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(darkBlue);

        JButton backButton = createRoundedButton(
                "Back to Dashboard", darkBlue, new Color(40, 65, 110));

        backButton.setPreferredSize(new Dimension(210, 48));

        backButton.addActionListener(e -> layout.show(main, "DASHBOARD"));

        headerPanel.add(title, BorderLayout.CENTER);
        headerPanel.add(backButton, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

       

        tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 14));
        tabs.setForeground(darkBlue);
        tabs.setBackground(Color.WHITE);

        tabs.addTab("Borrowing", createBorrowingPanel());
        tabs.addTab("Returns", createReturnsPanel());
        tabs.addTab("Overdue Records", createOverduePanel());

        add(tabs, BorderLayout.CENTER);

        refreshAllTables();
    }

  

    private JButton createRoundedButton(
            String text, Color normal, Color hover) {

        JButton button = new JButton(text) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(
                        getModel().isRollover() ? hover : normal);

                g2.fillRoundRect(
                        0, 0, getWidth(), getHeight(), 22, 22);

                g2.dispose();

                super.paintComponent(g);
            }
        };

        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setBorder(
                BorderFactory.createEmptyBorder(10, 20, 10, 20));

        return button;
    }

  

    private JLabel createSectionTitle(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 19));
        label.setForeground(darkBlue);
        label.setBorder(
                BorderFactory.createEmptyBorder(5, 5, 12, 5));

        return label;
    }



    private void styleTable(JTable table) {

        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(32);
        table.setForeground(textColor);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(210, 225, 245));
        table.setSelectionForeground(darkBlue);
        table.setGridColor(new Color(220, 228, 238));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));

        table.getTableHeader().setBackground(darkBlue);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(
                new Dimension(0, 38));

        table.setFillsViewportHeight(true);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();

        renderer.setBorder(
                BorderFactory.createEmptyBorder(5, 10, 5, 10));

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i)
                    .setCellRenderer(renderer);
        }
    }



    private JPanel createFormPanel(int rows) {

        JPanel form = new JPanel(new GridLayout(rows, 2, 15, 12));

        form.setBackground(Color.WHITE);
        form.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(
                                new Color(220, 228, 238), 1, true),
                        BorderFactory.createEmptyBorder(
                                20, 20, 20, 20)));

        return form;
    }

    private void styleField(JTextField field) {

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(180, 35));

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(
                                new Color(205, 215, 230), 1, true),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    }


    private JPanel createBorrowingPanel() {

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(lightBlue);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 5, 5, 5));

        JPanel form = createFormPanel(5);

        borrowerIdField = new JTextField();
        bookIdField = new JTextField();
        borrowDateField = new JTextField(LocalDate.now().toString());
        dueDateField = new JTextField();

        styleField(borrowerIdField);
        styleField(bookIdField);
        styleField(borrowDateField);
        styleField(dueDateField);

        form.add(new JLabel("Borrower ID:"));
        form.add(borrowerIdField);

        form.add(new JLabel("Book ID:"));
        form.add(bookIdField);

        form.add(new JLabel("Borrow Date (YYYY-MM-DD):"));
        form.add(borrowDateField);

        form.add(new JLabel("Due Date (YYYY-MM-DD):"));
        form.add(dueDateField);

        JButton borrowButton = createRoundedButton(
                "Borrow Book", green, new Color(45, 170, 120));

        JButton refreshButton = createRoundedButton(
                "Refresh Records", blue, new Color(55, 120, 205));

        form.add(borrowButton);
        form.add(refreshButton);

        borrowingModel = new DefaultTableModel(
                new String[] {
                        "Borrowing ID",
                        "Borrower",
                        "Book",
                        "Borrow Date",
                        "Due Date",
                        "Status"
                }, 0);

        borrowingTable = new JTable(borrowingModel);
        styleTable(borrowingTable);

        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setBackground(lightBlue);

        tablePanel.add(
                createSectionTitle("Borrowing Records"),
                BorderLayout.NORTH);

        tablePanel.add(
                new JScrollPane(borrowingTable),
                BorderLayout.CENTER);

        panel.add(form, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);

        borrowButton.addActionListener(e -> borrowBook());
        refreshButton.addActionListener(e -> loadBorrowingRecords());

        return panel;
    }

    private void borrowBook() {

        try {
            int borrowerId = Integer.parseInt(
                    borrowerIdField.getText().trim());

            int bookId = Integer.parseInt(
                    bookIdField.getText().trim());

            Date borrowDate = Date.valueOf(
                    borrowDateField.getText().trim());

            Date dueDate = Date.valueOf(
                    dueDateField.getText().trim());

            if (dueDate.before(borrowDate)) {
                throw new IllegalArgumentException(
                        "Due date cannot be earlier than borrow date.");
            }

            try (Connection conn = DBConnection.getConnection()) {

                conn.setAutoCommit(false);

                try {
                    String checkSql = "SELECT available_quantity FROM books WHERE book_id = ? FOR UPDATE";

                    try (PreparedStatement check = conn.prepareStatement(checkSql)) {

                        check.setInt(1, bookId);

                        try (ResultSet rs = check.executeQuery()) {

                            if (!rs.next()) {
                                throw new IllegalArgumentException(
                                        "Book ID not found.");
                            }

                            if (rs.getInt("available_quantity") <= 0) {
                                throw new IllegalArgumentException(
                                        "This book is not available.");
                            }
                        }
                    }

                    String borrowerSql = "SELECT borrower_id FROM borrowers WHERE borrower_id = ?";

                    try (PreparedStatement check = conn.prepareStatement(borrowerSql)) {

                        check.setInt(1, borrowerId);

                        try (ResultSet rs = check.executeQuery()) {

                            if (!rs.next()) {
                                throw new IllegalArgumentException(
                                        "Borrower ID not found.");
                            }
                        }
                    }

                    String insertSql = "INSERT INTO borrowing "
                            + "(borrower_id, book_id, borrow_date, due_date, status) "
                            + "VALUES (?, ?, ?, ?, 'Borrowed')";

                    try (PreparedStatement pst = conn.prepareStatement(insertSql)) {

                        pst.setInt(1, borrowerId);
                        pst.setInt(2, bookId);
                        pst.setDate(3, borrowDate);
                        pst.setDate(4, dueDate);
                        pst.executeUpdate();
                    }

                    String updateSql = "UPDATE books SET available_quantity = available_quantity - 1 "
                            + "WHERE book_id = ?";

                    try (PreparedStatement pst = conn.prepareStatement(updateSql)) {

                        pst.setInt(1, bookId);
                        pst.executeUpdate();
                    }

                    conn.commit();

                    JOptionPane.showMessageDialog(
                            this, "Book borrowed successfully!");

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

            JOptionPane.showMessageDialog(
                    this, "Borrower ID and Book ID must be numbers.");

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(this, ex.getMessage());

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this, "Database error: " + ex.getMessage());
        }
    }

    private void loadBorrowingRecords() {

        borrowingModel.setRowCount(0);

        String sql = "SELECT b.borrowing_id, br.full_name, bk.title, "
                + "b.borrow_date, b.due_date, b.status "
                + "FROM borrowing b "
                + "JOIN borrowers br ON b.borrower_id = br.borrower_id "
                + "JOIN books bk ON b.book_id = bk.book_id "
                + "ORDER BY b.borrowing_id DESC";

        try (Connection conn = DBConnection.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                borrowingModel.addRow(new Object[] {
                        rs.getInt("borrowing_id"),
                        rs.getString("full_name"),
                        rs.getString("title"),
                        rs.getDate("borrow_date"),
                        rs.getDate("due_date"),
                        rs.getString("status")
                });
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load borrowing records: " + ex.getMessage());
        }
    }

    

    private JPanel createReturnsPanel() {

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(lightBlue);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 5, 5, 5));

        JPanel form = createFormPanel(3);

        returnBorrowingIdField = new JTextField();
        remarksField = new JTextField();

        styleField(returnBorrowingIdField);
        styleField(remarksField);

        form.add(new JLabel("Borrowing ID:"));
        form.add(returnBorrowingIdField);

        form.add(new JLabel("Remarks:"));
        form.add(remarksField);

        JButton returnButton = createRoundedButton(
                "Return Book", green, new Color(45, 170, 120));

        JButton refreshButton = createRoundedButton(
                "Refresh Records", blue, new Color(55, 120, 205));

        form.add(returnButton);
        form.add(refreshButton);

        returnsModel = new DefaultTableModel(
                new String[] {
                        "Return ID",
                        "Borrowing ID",
                        "Return Date",
                        "Remarks"
                }, 0);

        returnsTable = new JTable(returnsModel);
        styleTable(returnsTable);

        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setBackground(lightBlue);

        tablePanel.add(
                createSectionTitle("Return Records"),
                BorderLayout.NORTH);

        tablePanel.add(
                new JScrollPane(returnsTable),
                BorderLayout.CENTER);

        panel.add(form, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);

        returnButton.addActionListener(e -> returnBook());
        refreshButton.addActionListener(e -> loadReturnsRecords());

        return panel;
    }

    private void returnBook() {

        try {

            int borrowingId = Integer.parseInt(
                    returnBorrowingIdField.getText().trim());

            String remarks = remarksField.getText().trim();

            try (Connection conn = DBConnection.getConnection()) {

                conn.setAutoCommit(false);

                try {

                    int bookId;

                    String checkSql = "SELECT book_id, status FROM borrowing "
                            + "WHERE borrowing_id = ? FOR UPDATE";

                    try (PreparedStatement check = conn.prepareStatement(checkSql)) {

                        check.setInt(1, borrowingId);

                        try (ResultSet rs = check.executeQuery()) {

                            if (!rs.next()) {
                                throw new IllegalArgumentException(
                                        "Borrowing record not found.");
                            }

                            if ("Returned".equalsIgnoreCase(
                                    rs.getString("status"))) {

                                throw new IllegalArgumentException(
                                        "This book has already been returned.");
                            }

                            bookId = rs.getInt("book_id");
                        }
                    }

                    String insertSql = "INSERT INTO returns "
                            + "(borrowing_id, return_date, remarks) "
                            + "VALUES (?, CURDATE(), ?)";

                    try (PreparedStatement pst = conn.prepareStatement(insertSql)) {

                        pst.setInt(1, borrowingId);
                        pst.setString(2, remarks);
                        pst.executeUpdate();
                    }

                    String updateBorrowing = "UPDATE borrowing SET status = 'Returned' "
                            + "WHERE borrowing_id = ?";

                    try (PreparedStatement pst = conn.prepareStatement(updateBorrowing)) {

                        pst.setInt(1, borrowingId);
                        pst.executeUpdate();
                    }

                    String updateBook = "UPDATE books SET available_quantity = available_quantity + 1 "
                            + "WHERE book_id = ?";

                    try (PreparedStatement pst = conn.prepareStatement(updateBook)) {

                        pst.setInt(1, bookId);
                        pst.executeUpdate();
                    }

                    conn.commit();

                    JOptionPane.showMessageDialog(
                            this, "Book returned successfully!");

                    returnBorrowingIdField.setText("");
                    remarksField.setText("");

                    refreshAllTables();

                } catch (SQLException | IllegalArgumentException ex) {

                    conn.rollback();
                    throw ex;
                }
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this, "Borrowing ID must be a number.");

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(this, ex.getMessage());

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this, "Return error: " + ex.getMessage());
        }
    }

    private void loadReturnsRecords() {

        returnsModel.setRowCount(0);

        String sql = "SELECT r.return_id, r.borrowing_id, r.return_date, r.remarks "
                + "FROM returns r "
                + "ORDER BY r.return_id DESC";

        try (Connection conn = DBConnection.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                returnsModel.addRow(new Object[] {
                        rs.getInt("return_id"),
                        rs.getInt("borrowing_id"),
                        rs.getDate("return_date"),
                        rs.getString("remarks")
                });
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load return records: " + ex.getMessage());
        }
    }


    private JPanel createOverduePanel() {

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(lightBlue);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 5, 5, 5));

        overdueModel = new DefaultTableModel(
                new String[] {
                        "Overdue ID",
                        "Borrowing ID",
                        "Borrower",
                        "Book",
                        "Due Date",
                        "Overdue Days",
                        "Penalty Amount"
                }, 0);

        overdueTable = new JTable(overdueModel);
        styleTable(overdueTable);

        JButton refreshButton = createRoundedButton(
                "Refresh Overdue Records",
                blue,
                new Color(55, 120, 205));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(lightBlue);
        topPanel.add(refreshButton, BorderLayout.CENTER);

        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setBackground(lightBlue);

        tablePanel.add(
                createSectionTitle("Overdue Records"),
                BorderLayout.NORTH);

        tablePanel.add(
                new JScrollPane(overdueTable),
                BorderLayout.CENTER);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);

        refreshButton.addActionListener(e -> loadOverdueRecords());

        return panel;
    }

 private void loadOverdueRecords() {

    overdueModel.setRowCount(0);

    try (Connection conn = DBConnection.getConnection();
            Statement st = conn.createStatement()) {

      
        st.executeUpdate(
                "DELETE FROM overdue_records WHERE borrowing_id IN "
                + "(SELECT borrowing_id FROM borrowing WHERE status = 'Returned')");

  
        st.executeUpdate(
                "INSERT INTO overdue_records (borrowing_id, overdue_days, penalty_amount) "
                + "SELECT borrowing_id, DATEDIFF(CURDATE(), due_date), "
                + "DATEDIFF(CURDATE(), due_date) * 5.00 "
                + "FROM borrowing WHERE status <> 'Returned' AND due_date < CURDATE() "
                + "ON DUPLICATE KEY UPDATE overdue_days = VALUES(overdue_days), "
                + "penalty_amount = VALUES(penalty_amount)");

        st.executeUpdate(
                "UPDATE borrowing SET status = 'Overdue' "
                + "WHERE status = 'Borrowed' AND due_date < CURDATE()");

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(
                this, "Unable to update overdue records: " + ex.getMessage());
    }

    String sql = "SELECT o.overdue_id, o.borrowing_id, "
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
            overdueModel.addRow(new Object[] {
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
        JOptionPane.showMessageDialog(
                this, "Unable to load overdue records: " + ex.getMessage());
    }
}

    

    private void refreshAllTables() {

        loadBorrowingRecords();
        loadReturnsRecords();
        loadOverdueRecords();
    }


    public void showTab(int index) {

        if (index >= 0 && index < tabs.getTabCount()) {
            tabs.setSelectedIndex(index);
        }
    }
}
