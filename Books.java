import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Books extends JFrame {
    private JTextField txtISBN, txtTitle, txtAuthor;
    private JTextField txtPublisher, txtQuantity, txtSearch;
    private JComboBox<String> cmbCategory;
    private JTable table;
    private DefaultTableModel model;

    private int selectedID = -1;

    private final String URL = "jdbc:mysql://localhost:3306/SchoolLibrary_db";
    private final String USERNAME = "Admin";
    private final String PASSWORD = "";
    
    public Books(){
        setTitle("Books Management");
        setSize(1050, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("BOOKS MANAGEMENT", JLabel.CENTER);
        heading.setFont(new Font("Poppins", Font.BOLD, 25));

        main.add(heading, BorderLayout.NORTH);

        //NAA DIRI ANG PART SA FORM PARA SA BOOKS MANAGEMENT
        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
        form.setBorder(BorderFactory.createTitleBorder("BOOK DETAILS"));

        txtISBN = new JTextField();
        txtTitle = new JTextField();
        txtAuthor = new JTextField();
        txtPublisher = new JTextField();
        txtQuantity = new JTextField();

        cmbCategory =  new JComboBox<>(new String[]{
            "Information Technology",
            "Science",
            "Mathematics",
            "History",
            "Literature",
            "English",
            "other"
        });

        form.add(new JLabel("ISBN: "));
        form.add(txtISBN);

        form.add(new JLabel("Book Title: "));
        form.add(txtTitle);

        form.add(new JLabel("Author: "));
        form.add(txtAuthor);

        form.add(new JLabel("Publisher: "));
        form.add(txtPublisher);

        form.add(new JLabel("Quantity: "));
        form.add(txtQuantity);

        form.add(new JLabel("Category: "));
        form.add(cmbCategory);

        //NAA DIRI ANG MGA BUTTONS PARA SA BOOKS MANAGEMENT
        JButton btnAdd = new JButton("Add Book: ");
        JButton btnEdit = new JButton ("Edit Book: ");
        JButton btnDelete = new JButton ("Delete Book: ");
        JButton btnClear = new JButton("Clear Fields: ");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));

        buttons.add(btnAdd);
        buttons.add(btnEdit);
        buttons.add(btnDelete);
        buttons.add(btnClear);

        //DIRI ANG SEARCH BAR PARA SA BOOKS MANAGEMENT
        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));

        txtSearch


    }
}