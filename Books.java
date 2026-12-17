import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Books extends JPanel {
    private JTextField txtISBN, txtTitle, txtAuthor, txtPublisher, txtQuantity, txtSearch;
    private JComboBox<String> cmbCategory;
    private JTable table;
    private DefaultTableModel model;
    private int selectedID = -1;
    private CardLayout layout;
    private JPanel main;

    public Books(CardLayout layout, JPanel main) {
        this.layout = layout;
        this.main = main;
        setLayout(new BorderLayout());

        Color navy = new Color(25, 42, 86);
        Color blue = new Color(45, 91, 180);
        Color bg = new Color(243, 246, 251);
        Color white = Color.WHITE;

        // Main panel
        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(bg);
        content.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        // Header
        RoundedPanel header = new RoundedPanel(new BorderLayout(), 22, navy, navy);
        header.setBackground(navy);
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel heading = new JLabel("BOOKS MANAGEMENT");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 28));
        heading.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Manage your library books and records");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(210, 220, 240));

        JPanel headerText = new JPanel();
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.setBackground(navy);
        headerText.add(heading);
        headerText.add(Box.createVerticalStrut(5));
        headerText.add(subtitle);
        header.add(headerText, BorderLayout.WEST);

        JButton btnBack = new JButton("← Back to Dashboard");
        styleButton(btnBack, new Color(100, 110, 125), Color.WHITE);
        header.add(btnBack, BorderLayout.EAST);
        btnBack.addActionListener(e -> layout.show(main, "DASHBOARD"));

        // Book information card
        RoundedPanel formCard = new RoundedPanel(new BorderLayout(10, 15), 18, white, new Color(220, 226, 237));
        formCard.setBackground(white);
        formCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel formTitle = new JLabel("Book Information");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        formTitle.setForeground(navy);

        JPanel form = new JPanel(new GridLayout(3, 4, 15, 13));
        form.setBackground(white);

        txtISBN = new JTextField();
        txtTitle = new JTextField();
        txtAuthor = new JTextField();
        txtPublisher = new JTextField();
        txtQuantity = new JTextField();

        cmbCategory = new JComboBox<>(new String[] {
                "Information Technology", "Science", "Mathematics",
                "English", "History", "Literature", "Other"
        });

        styleField(txtISBN);
        styleField(txtTitle);
        styleField(txtAuthor);
        styleField(txtPublisher);
        styleField(txtQuantity);

        cmbCategory.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbCategory.setPreferredSize(new Dimension(180, 36));
        cmbCategory.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(12, new Color(205, 215, 230)),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));

        form.add(createLabel("ISBN"));
        form.add(txtISBN);
        form.add(createLabel("Book Title"));
        form.add(txtTitle);

        form.add(createLabel("Author"));
        form.add(txtAuthor);
        form.add(createLabel("Category"));
        form.add(cmbCategory);

        form.add(createLabel("Publisher"));
        form.add(txtPublisher);
        form.add(createLabel("Quantity"));
        form.add(txtQuantity);

        // Action buttons
        JButton btnAdd = new JButton("+ Add Book");
        JButton btnEdit = new JButton("Edit Book");
        JButton btnDelete = new JButton("Delete Book");
        JButton btnClear = new JButton("Clear");

        styleButton(btnAdd, new Color(35, 150, 100), white);
        styleButton(btnEdit, blue, white);
        styleButton(btnDelete, new Color(210, 65, 65), white);
        styleButton(btnClear, new Color(100, 110, 125), white);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setBackground(white);
        buttons.add(btnAdd);
        buttons.add(btnEdit);
        buttons.add(btnDelete);
        buttons.add(btnClear);

        JPanel formTop = new JPanel(new BorderLayout());
        formTop.setBackground(white);
        formTop.add(formTitle, BorderLayout.WEST);

        formCard.add(formTop, BorderLayout.NORTH);
        formCard.add(form, BorderLayout.CENTER);
        formCard.add(buttons, BorderLayout.SOUTH);

        // Search panel
        txtSearch = new JTextField();
        styleField(txtSearch);

        JButton btnSearch = new JButton("Search");
        JButton btnRefresh = new JButton("Refresh");

        styleButton(btnSearch, blue, white);
        styleButton(btnRefresh, new Color(100, 110, 125), white);

        RoundedPanel searchPanel = new RoundedPanel(new BorderLayout(12, 0), 15, white, new Color(220, 226, 237));
        searchPanel.setBackground(white);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel searchLabel = new JLabel("Search Book:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchLabel.setForeground(navy);

        JPanel searchButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchButtons.setBackground(white);
        searchButtons.add(btnSearch);
        searchButtons.add(btnRefresh);

        searchPanel.add(searchLabel, BorderLayout.WEST);
        searchPanel.add(txtSearch, BorderLayout.CENTER);
        searchPanel.add(searchButtons, BorderLayout.EAST);

        // Books table
        model = new DefaultTableModel(new String[] {
                "ID", "ISBN", "Book Title", "Author",
                "Category", "Publisher", "Quantity", "Available"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model) {
            @Override
            public Component prepareRenderer(
                    javax.swing.table.TableCellRenderer renderer,
                    int row, int column) {

                Component c = super.prepareRenderer(renderer, row, column);

                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0
                            ? Color.WHITE
                            : new Color(240, 245, 252));
                    c.setForeground(new Color(45, 55, 75));
                }

                return c;
            }
        };

        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(35);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(210, 225, 250));
        table.setSelectionForeground(navy);
        table.setFillsViewportHeight(true);

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(navy);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(
                new Color(220, 226, 237)));
        scrollPane.getViewport().setBackground(white);

        // Table card
        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(0, 10), 18, white, new Color(220, 226, 237));
        tableCard.setBackground(white);
        tableCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel tableTitle = new JLabel("Book Records");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(navy);

        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        // Main body
        JPanel body = new JPanel(new BorderLayout(0, 15));
        body.setBackground(bg);
        body.add(formCard, BorderLayout.NORTH);

        JPanel recordsPanel = new JPanel(new BorderLayout(0, 12));
        recordsPanel.setBackground(bg);
        recordsPanel.add(searchPanel, BorderLayout.NORTH);
        recordsPanel.add(tableCard, BorderLayout.CENTER);

        body.add(recordsPanel, BorderLayout.CENTER);

        content.add(header, BorderLayout.NORTH);
        content.add(body, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        // Button actions
        btnAdd.addActionListener(e -> addBook());
        btnEdit.addActionListener(e -> editBook());
        btnDelete.addActionListener(e -> deleteBook());
        btnClear.addActionListener(e -> clearFields());

        btnSearch.addActionListener(e -> searchBooks());
        txtSearch.addActionListener(e -> searchBooks());

        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadBooks("");
        });

        // Table selection
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.convertRowIndexToModel(table.getSelectedRow());

                selectedID = Integer.parseInt(
                        model.getValueAt(row, 0).toString());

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

    // Rounded card panel with a soft outline.
    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color fill;
        private final Color outline;

        RoundedPanel(LayoutManager layout, int radius, Color fill, Color outline) {
            super(layout);
            this.radius = radius;
            this.fill = fill;
            this.outline = outline;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 1;
            int h = getHeight() - 1;
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w, h, radius, radius);
            g2.setColor(outline);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, w, h, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Rounded border for text fields and combo boxes.
    private static class RoundedBorder extends javax.swing.border.AbstractBorder {
        private final int radius;
        private final Color color;

        RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(7, 10, 7, 10);
        }
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(55, 65, 85));
        return label;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(180, 36));
        field.setOpaque(false);
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(12, new Color(205, 215, 230)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    }

    private void styleButton(JButton button, Color bg, Color fg) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(12, bg),
                BorderFactory.createEmptyBorder(9, 18, 9, 18)));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                AbstractButton b = (AbstractButton) c;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(b.getModel().isPressed() ? bg.darker() : bg);
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 18, 18);
                g2.dispose();
                super.paint(g, c);
            }
        });
    }

    // Uses the same MySQL connection method as LibraryMain.java.
    private Connection connect() throws SQLException {
        return DBConnection.getConnection();
    }

    private String cell(int row, int column) {
        Object value = model.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void addBook() {
        if (!validateFields())
            return;

        String sql = "INSERT INTO books (isbn, title, author, category, publisher, quantity, available_quantity) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = connect();
                PreparedStatement pst = con.prepareStatement(sql)) {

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

        if (!validateFields())
            return;

        String sql = "UPDATE books SET isbn=?, title=?, author=?, category=?, publisher=?, "
                + "quantity=?, available_quantity=available_quantity + (? - quantity) WHERE book_id=?";

        try (Connection con = connect();
                PreparedStatement pst = con.prepareStatement(sql)) {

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

            JOptionPane.showMessageDialog(this,
                    count > 0 ? "Book updated successfully!" : "Book record not found.");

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

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this book?",
                "Delete Confirmation",
                JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION)
            return;

        String sql = "DELETE FROM books WHERE book_id=?";

        try (Connection con = connect();
                PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, selectedID);
            int count = pst.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    count > 0 ? "Book deleted successfully!" : "Book record not found.");

            clearFields();
            loadBooks("");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Delete Error: The book may have existing borrowing records.\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchBooks() {
        loadBooks(txtSearch.getText().trim());
    }

    private void loadBooks(String keyword) {
        model.setRowCount(0);

        String sql = "SELECT book_id, isbn, title, author, category, publisher, quantity, available_quantity "
                + "FROM books WHERE isbn LIKE ? OR title LIKE ? OR author LIKE ? ORDER BY book_id DESC";

        try (Connection con = connect();
                PreparedStatement pst = con.prepareStatement(sql)) {

            String key = "%" + keyword + "%";
            pst.setString(1, key);
            pst.setString(2, key);
            pst.setString(3, key);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[] {
                            rs.getInt("book_id"),
                            rs.getString("isbn"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("category"),
                            rs.getString("publisher"),
                            rs.getInt("quantity"),
                            rs.getInt("available_quantity")
                    });
                }
            }

        } catch (SQLException ex) {
            showError("Load Error", ex);
        }
    }

    private boolean validateFields() {
        if (txtISBN.getText().trim().isEmpty()
                || txtTitle.getText().trim().isEmpty()
                || txtAuthor.getText().trim().isEmpty()
                || txtQuantity.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in ISBN, Book Title, Author, and Quantity.");
            return false;
        }

        try {
            if (Integer.parseInt(txtQuantity.getText().trim()) < 0) {
                JOptionPane.showMessageDialog(this, "Quantity cannot be negative.");
                return false;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Quantity must be a valid whole number.");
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
        JOptionPane.showMessageDialog(
                this,
                title + ": " + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }

}
