
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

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

    // COLORS
    private final Color darkBlue = new Color(25, 45, 85);
    private final Color lightBlue = new Color(242, 246, 252);
    private final Color blue = new Color(45, 100, 185);
    private final Color green = new Color(35, 155, 105);
    private final Color red = new Color(210, 70, 70);
    private final Color gray = new Color(105, 115, 130);
    private final Color textColor = new Color(45, 55, 75);

    public BorrowReturnPanel(CardLayout layout, JPanel main) {

        setLayout(new BorderLayout());
        setBackground(lightBlue);

        // ===== MAIN HEADER =====

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(darkBlue);
        header.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel title = new JLabel("BORROWING & RETURNS");
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Manage borrowing, returns and overdue library records");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(new Color(205, 220, 240));

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(7));
        titlePanel.add(subtitle);

        JButton backButton = createButton(
                "Back to Dashboard", gray);

        backButton.addActionListener(e -> layout.show(main, "DASHBOARD"));

        header.add(titlePanel, BorderLayout.WEST);
        header.add(backButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // ===== TABS =====

        tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 14));
        tabs.setBackground(lightBlue);
        tabs.setForeground(darkBlue);
        tabs.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));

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

    // ===== DESIGN HELPERS =====

    private JPanel createCard(String title) {

        RoundedPanel card = new RoundedPanel(Color.WHITE, 15);
        card.setLayout(new BorderLayout(10, 15));

        card.setBorder(BorderFactory.createEmptyBorder(
                20, 22, 20, 22));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.BOLD, 19));
        heading.setForeground(darkBlue);

        card.add(heading, BorderLayout.NORTH);

        return card;
    }

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(textColor);

        return label;
    }

    private void styleField(JTextField field) {

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setForeground(textColor);
        field.setBackground(Color.WHITE);

        field.setPreferredSize(new Dimension(200, 40));

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(210, 218, 230), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(color);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(155, 42));

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private void styleTable(JTable table) {

        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(38);

        table.setShowGrid(true);
        table.setGridColor(new Color(225, 230, 238));

        table.setSelectionBackground(
                new Color(215, 230, 250));

        table.setSelectionForeground(darkBlue);

        table.setFillsViewportHeight(true);

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));

        table.getTableHeader().setBackground(darkBlue);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(
                new Dimension(0, 42));

        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value,
                    boolean selected, boolean focused,
                    int row, int column) {

                Component c = super.getTableCellRendererComponent(
                        table, value, selected, focused, row, column);

                if (!selected) {
                    c.setBackground(
                            row % 2 == 0
                                    ? Color.WHITE
                                    : new Color(245, 248, 252));
                    c.setForeground(textColor);
                }

                setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

                return c;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i)
                    .setCellRenderer(renderer);
        }
    }

    private JScrollPane createTableScroll(JTable table) {

        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(
                new Color(220, 226, 235)));

        scroll.getViewport().setBackground(Color.WHITE);

        return scroll;
    }

    private JPanel createContentPanel() {

        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(lightBlue);

        panel.setBorder(BorderFactory.createEmptyBorder(
                20, 22, 20, 22));

        return panel;
    }

    // ================= BORROWING =================

    private JPanel createBorrowingPanel() {

        JPanel panel = createContentPanel();

        JPanel formCard = createCard("Borrowing Information");

        borrowerIdField = new JTextField();
        bookIdField = new JTextField();
        borrowDateField = new JTextField(LocalDate.now().toString());
        dueDateField = new JTextField();

        styleField(borrowerIdField);
        styleField(bookIdField);
        styleField(borrowDateField);
        styleField(dueDateField);

        JPanel fields = new JPanel(new GridLayout(4, 2, 20, 15));
        fields.setOpaque(false);

        fields.add(createLabel("Borrower ID"));
        fields.add(borrowerIdField);

        fields.add(createLabel("Book ID"));
        fields.add(bookIdField);

        fields.add(createLabel("Borrow Date (YYYY-MM-DD)"));
        fields.add(borrowDateField);

        fields.add(createLabel("Due Date (YYYY-MM-DD)"));
        fields.add(dueDateField);

        JButton borrowButton = createButton(
                "+ Borrow Book", green);

        JButton refreshButton = createButton(
                "Refresh Records", blue);

        JPanel buttons = new JPanel(new FlowLayout(
                FlowLayout.LEFT, 10, 5));
        buttons.setOpaque(false);

        buttons.add(borrowButton);
        buttons.add(refreshButton);

        JPanel formContent = new JPanel(new BorderLayout(0, 18));
        formContent.setOpaque(false);

        formContent.add(fields, BorderLayout.CENTER);
        formContent.add(buttons, BorderLayout.SOUTH);

        formCard.add(formContent, BorderLayout.CENTER);

        // TABLE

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

        JPanel tableCard = createCard("Borrowing Records");
        tableCard.add(
                createTableScroll(borrowingTable),
                BorderLayout.CENTER);

        panel.add(formCard, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);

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
                            this,
                            "Book borrowed successfully!");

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
                    this,
                    "Borrower ID and Book ID must be numbers.");

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(this, ex.getMessage());

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Database error: " + ex.getMessage());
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

    // ================= RETURNS ==================

    private JPanel createReturnsPanel() {

        JPanel panel = createContentPanel();

        JPanel formCard = createCard("Return Book Information");

        returnBorrowingIdField = new JTextField();
        remarksField = new JTextField();

        styleField(returnBorrowingIdField);
        styleField(remarksField);

        JPanel fields = new JPanel(new GridLayout(2, 2, 20, 15));
        fields.setOpaque(false);

        fields.add(createLabel("Borrowing ID"));
        fields.add(returnBorrowingIdField);

        fields.add(createLabel("Remarks"));
        fields.add(remarksField);

        JButton returnButton = createButton(
                "Return Book", green);

        JButton refreshButton = createButton(
                "Refresh Records", blue);

        JPanel buttons = new JPanel(new FlowLayout(
                FlowLayout.LEFT, 10, 5));
        buttons.setOpaque(false);

        buttons.add(returnButton);
        buttons.add(refreshButton);

        JPanel formContent = new JPanel(new BorderLayout(0, 18));
        formContent.setOpaque(false);

        formContent.add(fields, BorderLayout.CENTER);
        formContent.add(buttons, BorderLayout.SOUTH);

        formCard.add(formContent, BorderLayout.CENTER);

        // TABLE

        returnsModel = new DefaultTableModel(
                new String[] {
                        "Return ID",
                        "Borrowing ID",
                        "Return Date",
                        "Remarks"
                }, 0);

        returnsTable = new JTable(returnsModel);

        JPanel tableCard = createCard("Return Records");

        tableCard.add(
                createTableScroll(returnsTable),
                BorderLayout.CENTER);

        panel.add(formCard, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);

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
                            this,
                            "Book returned successfully!");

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
                    this,
                    "Borrowing ID must be a number.");

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(this, ex.getMessage());

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Return error: " + ex.getMessage());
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

    // ================= OVERDUE RECORDS =================

    private JPanel createOverduePanel() {

        JPanel panel = createContentPanel();

        JPanel tableCard = createCard("Overdue Book Records");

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

        JButton refreshButton = createButton(
                "Refresh Overdue Records", blue);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);

        buttonPanel.add(refreshButton);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel description = new JLabel(
                "Monitor books that have passed their due dates.");

        description.setFont(new Font("Arial", Font.PLAIN, 13));
        description.setForeground(gray);

        top.add(description, BorderLayout.WEST);
        top.add(buttonPanel, BorderLayout.EAST);

        tableCard.add(top, BorderLayout.NORTH);

        tableCard.add(
                createTableScroll(overdueTable),
                BorderLayout.CENTER);

        panel.add(tableCard, BorderLayout.CENTER);

        refreshButton.addActionListener(e -> loadOverdueRecords());

        return panel;
    }

    private void loadOverdueRecords() {

        overdueModel.setRowCount(0);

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
                    this,
                    "Unable to load overdue records: " + ex.getMessage());
        }
    }

    // ================= REFRESH ALL =================

    private void refreshAllTables() {

        loadBorrowingRecords();
        loadReturnsRecords();
        loadOverdueRecords();
    }

    // ================= ROUNDED PANEL =================

    private class RoundedPanel extends JPanel {

        private Color backgroundColor;
        private int radius;

        public RoundedPanel(Color color, int radius) {

            this.backgroundColor = color;
            this.radius = radius;

            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(backgroundColor);

            g2.fillRoundRect(
                    0, 0, getWidth(), getHeight(),
                    radius, radius);

            g2.setColor(new Color(225, 231, 240));

            g2.drawRoundRect(
                    0, 0, getWidth() - 1, getHeight() - 1,
                    radius, radius);

            g2.dispose();

            super.paintComponent(g);
        }
    }
}
