
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LibraryMain extends JFrame {

    JTextField IDnum = new JTextField();
    JPasswordField pass = new JPasswordField();

    JTextField Nid = new JTextField();
    JTextField Namef = new JTextField();
    JTextField Namel = new JTextField();
    JPasswordField Npass = new JPasswordField();
    JPasswordField Cpass = new JPasswordField();
    

    CardLayout layout = new CardLayout();
    JPanel main = new JPanel(layout);
    BorrowReturnPanel borrowReturnPanel;
    Borrower borrowers;

    // COLORS
    Color darkBlue = new Color(20, 45, 75);
    Color lightBlue = new Color(240, 245, 250);
    Color btblue = new Color(37, 99, 180);

    public LibraryMain() {

        setTitle("School Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
       setSize(1100, 700);
        setLocationRelativeTo(null);

        main.add(login(), "LOGIN");
        main.add(signup(), "SIGNUP");
        main.add(dashboard(), "DASHBOARD");
        borrowReturnPanel = new BorrowReturnPanel(layout, main);
        main.add(borrowReturnPanel, "BORROW_RETURN");
        borrowers = new Borrower(layout, main);
        main.add(borrowers, "BORROWER");


        add(main);
    }

    private JPanel login() {

        JPanel Lform = new JPanel(new GridLayout(0, 1, 10, 10));
       Lform.setBackground(new Color(230, 240, 250));
       Lform.setBorder(BorderFactory.createEmptyBorder(60, 70, 60, 70));
       Lform.setPreferredSize(new Dimension(400, 350));

        JLabel header = new JLabel("School Library", SwingConstants.CENTER);
        header.setFont(new Font("Times New Roman", Font.BOLD, 25));
        header.setForeground(darkBlue);

        JLabel id = new JLabel("Enter ID Number: ");
        JLabel pword = new JLabel("Enter Password: ");

        JButton Lb = new JButton("Log in");
        JButton Sb = new JButton("Sign up");
        Lb.setBackground(darkBlue);
        Lb.setForeground(Color.WHITE);
        Sb.setBackground(Color.WHITE);
        Sb.setForeground(darkBlue);
        Lb.setFocusPainted(false);
        Sb.setFocusPainted(false);
        IDnum.setFont(new Font("Arial", Font.PLAIN, 14));
        pass.setFont(new Font("Arial", Font.PLAIN, 14));
        IDnum.setPreferredSize(new Dimension(200, 35));
        pass.setPreferredSize(new Dimension(200, 35));

        Lform.add(header);
        Lform.add(id);
        Lform.add(IDnum);
        Lform.add(pword);
        Lform.add(pass);
        Lform.add(Lb);
        Lform.add(Sb);

        Lb.addActionListener(e -> {

            String idn = IDnum.getText().trim();
            String password = new String(pass.getPassword());

            if (idn.isEmpty() || password.isEmpty()) {

                JOptionPane.showMessageDialog(this,
                    "Please fill in the given spaces.");

            } else {

                try (Connection DB = DBConnection.getConnection()) {

                    String sql = "SELECT * FROM users WHERE librarian_id = ? AND password = ?";

                    PreparedStatement pst = DB.prepareStatement(sql);

                    pst.setString(1, idn);
                    pst.setString(2, password);

                    ResultSet Res = pst.executeQuery();

                    if (Res.next()) {

                        layout.show(main, "DASHBOARD");
                          

                    } else {

                        JOptionPane.showMessageDialog(this,
                            "Failed to Log in: Invalid ID Number or Password");
                    }

                } catch (SQLException fc) {

                    JOptionPane.showMessageDialog(this,
                        "Database Failed to Connect: " + fc.getMessage());

                    fc.printStackTrace();
                }
            }
        });

        Sb.addActionListener(e -> {
            layout.show(main, "SIGNUP");
        });

        JPanel Inthecenter = new JPanel(new GridBagLayout());
        Inthecenter.setBackground(lightBlue);

        Inthecenter.add(Lform);

        return Inthecenter;
    }

    private JPanel signup() {

       JPanel sform = new JPanel(new GridLayout(0, 1, 5, 5));
        sform.setBackground(new Color(230, 240, 250));
        sform.setBorder(BorderFactory.createEmptyBorder(25, 50, 25, 50));
        sform.setPreferredSize(new Dimension(450, 550));


        JLabel header = new JLabel("Create an Account");
        header.setFont(new Font("Times New Roman", Font.BOLD, 25));
        header.setForeground(darkBlue);

        JLabel NidLabel = new JLabel("Enter ID Number: ");
        JLabel NpassLabel = new JLabel("Enter Password: ");
        JLabel CpassLabel = new JLabel("Confirm Password: ");
        JLabel NamefLabel = new JLabel("First Name:");
        JLabel NamelLabel = new JLabel("Last Name:");
    

   

        JButton r = new JButton("Return to Log in");
        JButton S = new JButton("Sign up");

        S.setBackground(darkBlue);
        S.setForeground(Color.WHITE);
        r.setBackground(Color.WHITE);
        r.setForeground(darkBlue);
        S.setFocusPainted(false);
        r.setFocusPainted(false);
        NidLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        NpassLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        CpassLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        NidLabel.setPreferredSize(new Dimension(200, 35));
        NpassLabel.setPreferredSize(new Dimension(200, 35));
        CpassLabel.setPreferredSize(new Dimension(200, 35));


        sform.add(header);
        sform.add(NamefLabel);
        sform.add(Namef);
        sform.add(NamelLabel);
        sform.add(Namel);
        sform.add(NidLabel);
        sform.add(Nid);
        sform.add(NpassLabel);
        sform.add(Npass);
        sform.add(CpassLabel);
        sform.add(Cpass);
        sform.add(S);
        sform.add(r);

        S.addActionListener(e -> {

            String firstName = Namef.getText().trim();
            String lastName = Namel.getText().trim();
            String nID = Nid.getText().trim();
            String Npassword = new String(Npass.getPassword());
            String Cpassword = new String(Cpass.getPassword());


           if (nID.isEmpty() || firstName.isEmpty() || lastName.isEmpty()
    || Npassword.isEmpty() || Cpassword.isEmpty()) {

                JOptionPane.showMessageDialog(this,
                    "Please fill in the given spaces.");

            } else if (!Npassword.equals(Cpassword)) {

                JOptionPane.showMessageDialog(this,
                    "Passwords do not match!");

            } else {

                try (Connection DB = DBConnection.getConnection()) {

                    String sql = "INSERT INTO users (librarian_id, first_name, last_name, password) VALUES (?, ?, ?, ?)";

                    PreparedStatement pst = DB.prepareStatement(sql);

                    pst.setString(1, nID);
                    pst.setString(2, firstName);
                    pst.setString(3, lastName);
                    pst.setString(4, Npassword);
                   
                    pst.executeUpdate();

                    JOptionPane.showMessageDialog(this,
                        "Registration Successful");
                        layout.show(main, "LOGIN");

                    IDnum.setText(nID);
                    pass.setText("");

                    Nid.setText("");
                    Npass.setText("");
                    Cpass.setText("");
                    Namef.setText("");
                    Namel.setText("");
                

                    layout.show(main, "LOGIN");

                } catch (SQLIntegrityConstraintViolationException fc) {

                    JOptionPane.showMessageDialog(this,
                        "Already an Existing Account!");

                } catch (SQLException fc) {

                    JOptionPane.showMessageDialog(this,
                        "Database Failed to Connect: " + fc.getMessage());

                    fc.printStackTrace();
                }
            }
        });

        r.addActionListener(e -> {
            layout.show(main, "LOGIN");
        });

       JPanel Inthecenter = new JPanel(new GridBagLayout());
        Inthecenter.setBackground(lightBlue);

        Inthecenter.add(sform);

        return Inthecenter;
    }

   private JPanel dashboard() {

    JPanel Dform = new JPanel(new BorderLayout());
    Dform.setBackground(lightBlue);

   JPanel side2 = new JPanel();
    side2.setLayout(new BoxLayout(side2, BoxLayout.Y_AXIS));
    side2.setBackground(darkBlue);
    side2.setPreferredSize(new Dimension(185, 0));
    side2.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

   JLabel header = new JLabel("LIBRARY MENU", SwingConstants.CENTER);
    header.setFont(new Font("Arial", Font.BOLD, 17));
    header.setForeground(Color.WHITE);
    header.setPreferredSize(new Dimension(185, 65));
    header.setMaximumSize(new Dimension(185, 65));

    JButton books = new JButton("Books");
    books.setFont(new Font("Arial", Font.BOLD, 13));
    books.setForeground(Color.WHITE);
    books.setBackground(btblue);
    books.setFocusPainted(false);
    books.setBorderPainted(false);
    books.setOpaque(true);
    books.setHorizontalAlignment(SwingConstants.LEFT);
    books.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));
    books.setCursor(new Cursor(Cursor.HAND_CURSOR));
    books.setPreferredSize(new Dimension(165, 45));
    books.setMaximumSize(new Dimension(165, 45));
    books.setAlignmentX(Component.LEFT_ALIGNMENT);

    JButton borrowers = new JButton("Borrowers");
    borrowers.setFont(new Font("Arial", Font.BOLD, 13));
    borrowers.setForeground(Color.WHITE);
    borrowers.setBackground(btblue);
    borrowers.setFocusPainted(false);
    borrowers.setBorderPainted(false);
    borrowers.setOpaque(true);
    borrowers.setHorizontalAlignment(SwingConstants.LEFT);
    borrowers.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));
    borrowers.setCursor(new Cursor(Cursor.HAND_CURSOR));
    borrowers.setPreferredSize(new Dimension(165, 45));
    borrowers.setMaximumSize(new Dimension(165, 45));
    borrowers.setAlignmentX(Component.LEFT_ALIGNMENT);

    JButton borrowing = new JButton("Borrowing");
    borrowing.setFont(new Font("Arial", Font.BOLD, 13));
    borrowing.setForeground(Color.WHITE);
    borrowing.setBackground(btblue);
    borrowing.setFocusPainted(false);
    borrowing.setBorderPainted(false);
    borrowing.setOpaque(true);
    borrowing.setHorizontalAlignment(SwingConstants.LEFT);
    borrowing.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));
    borrowing.setCursor(new Cursor(Cursor.HAND_CURSOR));
    borrowing.setPreferredSize(new Dimension(165, 45));
    borrowing.setMaximumSize(new Dimension(165, 45));
    borrowing.setAlignmentX(Component.LEFT_ALIGNMENT);


    JButton returns = new JButton("Returns");
    returns.setFont(new Font("Arial", Font.BOLD, 13));
    returns.setForeground(Color.WHITE);
    returns.setBackground(btblue);
    returns.setFocusPainted(false);
    returns.setBorderPainted(false);
    returns.setOpaque(true);
    returns.setHorizontalAlignment(SwingConstants.LEFT);
    returns.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));
    returns.setCursor(new Cursor(Cursor.HAND_CURSOR));
    returns.setPreferredSize(new Dimension(165, 45));
    returns.setMaximumSize(new Dimension(165, 45));
    returns.setAlignmentX(Component.LEFT_ALIGNMENT);


    JButton overdue = new JButton("Overdue Records");
    overdue.setFont(new Font("Arial", Font.BOLD, 13));
    overdue.setForeground(Color.WHITE);
    overdue.setBackground(btblue);
    overdue.setFocusPainted(false);
    overdue.setBorderPainted(false);
    overdue.setOpaque(true);
    overdue.setHorizontalAlignment(SwingConstants.LEFT);
    overdue.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));
    overdue.setCursor(new Cursor(Cursor.HAND_CURSOR));
    overdue.setPreferredSize(new Dimension(165, 45));
    overdue.setMaximumSize(new Dimension(165, 45));
    overdue.setAlignmentX(Component.LEFT_ALIGNMENT);

    JButton logout = new JButton("Logout");
    logout.setFont(new Font("Arial", Font.BOLD, 13));
    logout.setForeground(Color.WHITE);
    logout.setBackground(btblue);
    logout.setFocusPainted(false);
    logout.setBorderPainted(false);
    logout.setOpaque(true);
    logout.setHorizontalAlignment(SwingConstants.LEFT);
    logout.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));
    logout.setCursor(new Cursor(Cursor.HAND_CURSOR));
    logout.setPreferredSize(new Dimension(165, 45));
    logout.setMaximumSize(new Dimension(165, 45));
    logout.setAlignmentX(Component.LEFT_ALIGNMENT);

    side2.add(header);
    side2.add(books);
    side2.add(borrowers);
    side2.add(borrowing);
    side2.add(returns);
    side2.add(overdue);
    side2.add(Box.createVerticalGlue());
    side2.add(logout);
    
    // DASHBOARD INFORMATION
      JPanel information = new JPanel(new GridLayout(2, 3, 15, 15));
      information.setBackground(lightBlue);
      information.setPreferredSize(new Dimension(690, 280));

        JPanel booksCard = new JPanel(new GridLayout(2, 1));
        JLabel booksNumber = new JLabel("0");
        JLabel booksText = new JLabel("Total Books");
        booksCard.setBackground(Color.WHITE);
        booksCard.setPreferredSize(new Dimension(215, 125));
       booksCard.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createLineBorder(btblue, 2, true),
    BorderFactory.createEmptyBorder(15, 15, 15, 15)
));
        booksNumber.setFont(new Font("Arial", Font.BOLD, 28));
        booksNumber.setForeground(darkBlue);
        booksText.setFont(new Font("Arial", Font.BOLD, 14));
        booksText.setForeground(Color.GRAY);

        JPanel borrowersCard = new JPanel(new GridLayout(2, 1));
        JLabel borrowersNumber = new JLabel("0");
        JLabel borrowersText = new JLabel("Total Borrowers");
        borrowersCard.setBackground(Color.WHITE);
       borrowersCard.setPreferredSize(new Dimension(215, 125));
        borrowersCard.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createLineBorder(btblue, 2, true),
    BorderFactory.createEmptyBorder(15, 15, 15, 15)
));
        borrowersNumber.setFont(new Font("Arial", Font.BOLD, 28));
        borrowersNumber.setForeground(darkBlue);
        borrowersText.setFont(new Font("Arial", Font.BOLD, 14));
        borrowersText.setForeground(Color.GRAY);

        JPanel borrowingCard = new JPanel(new GridLayout(2, 1));
        JLabel borrowingNumber = new JLabel("0");
        JLabel borrowingText = new JLabel("Borrowed Books");
        borrowingCard.setBackground(Color.WHITE);
        borrowingCard.setPreferredSize(new Dimension(215, 125));
        borrowingCard.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createLineBorder(btblue, 2, true),
    BorderFactory.createEmptyBorder(15, 15, 15, 15)
));
        borrowingNumber.setFont(new Font("Arial", Font.BOLD, 28));
        borrowingNumber.setForeground(darkBlue);
        borrowingText.setFont(new Font("Arial", Font.BOLD, 14));
        borrowingText.setForeground(Color.GRAY);

            JPanel returnsCard = new JPanel(new GridLayout(2, 1));
            JLabel returnsNumber = new JLabel("0");
            JLabel returnsText = new JLabel("Returned Books");
            returnsCard.setBackground(Color.WHITE);
            returnsCard.setPreferredSize(new Dimension(215, 125));
            returnsCard.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createLineBorder(btblue, 2, true),
    BorderFactory.createEmptyBorder(15, 15, 15, 15)
));
            returnsNumber.setFont(new Font("Arial", Font.BOLD, 28));
            returnsNumber.setForeground(darkBlue);
            returnsText.setFont(new Font("Arial", Font.BOLD, 14));
            returnsText.setForeground(Color.GRAY);

            JPanel overdueCard = new JPanel(new GridLayout(2, 1));
            JLabel overdueNumber = new JLabel("0");
            JLabel overdueText = new JLabel("Overdue Books");
            overdueCard.setBackground(Color.WHITE);
           overdueCard.setPreferredSize(new Dimension(215, 125));
            overdueCard.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createLineBorder(btblue, 2, true),
    BorderFactory.createEmptyBorder(15, 15, 15, 15)
));
            overdueNumber.setFont(new Font("Arial", Font.BOLD, 28));
            overdueNumber.setForeground(darkBlue);
            overdueText.setFont(new Font("Arial", Font.BOLD, 14));
            overdueText.setForeground(Color.GRAY);




        JPanel ovcon = new JPanel();
        ovcon.setBackground(lightBlue);
        ovcon.setLayout(new BorderLayout());
        ovcon.setBorder(BorderFactory.createEmptyBorder(40,40,40,40));

        JLabel Welcome = new JLabel("Welcome to the School Library Management System!");
        Welcome.setFont(new Font("Times New Roman", Font.BOLD, 25));
        Welcome.setForeground(darkBlue);

        JPanel atthetop = new JPanel(new BorderLayout());
        atthetop.setBackground(lightBlue);
        atthetop.add(Welcome);

        JPanel box = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 10));
        box.setBackground(lightBlue);
        box.add(information);

    
        booksCard.add(booksNumber);
        booksCard.add(booksText);
        information.add(booksCard);
        borrowersCard.add(borrowersNumber);
        borrowersCard.add(borrowersText);
        information.add(borrowersCard);
        borrowingCard.add(borrowingNumber);
        borrowingCard.add(borrowingText);
        information.add(borrowingCard);
        returnsCard.add(returnsNumber);
        returnsCard.add(returnsText);
        information.add(returnsCard);
        overdueCard.add(overdueNumber);
        overdueCard.add(overdueText);
        information.add(overdueCard);

     Dform.add(side2, BorderLayout.WEST);
    Dform.add(ovcon, BorderLayout.CENTER);
     ovcon.add(atthetop, BorderLayout.NORTH);
      ovcon.add(box, BorderLayout.CENTER);

      logout.addActionListener(e -> {
            layout.show(main, "LOGIN");
        });

        books.addActionListener(e -> {
        Booksss book = new Booksss();
     book.setVisible(true);
    });

   borrowing.addActionListener(e -> {
    borrowReturnPanel.showTab(0);
    layout.show(main, "BORROW_RETURN");
});

    returns.addActionListener(e -> {
    borrowReturnPanel.showTab(1);
    layout.show(main, "BORROW_RETURN");
});

overdue.addActionListener(e -> {
    borrowReturnPanel.showTab(2);
    layout.show(main, "BORROW_RETURN");
});
borrowers.addActionListener(e -> {
    layout.show(main, "BORROWER");
});

    return Dform;
}

    

    public static void main(String[] args) {
    LibraryMain main = new LibraryMain();
    main.setVisible(true);
}
}
