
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
        borrowers = new Borrower(layout, main, this);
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


    Color sideBg = new Color(20, 45, 75);
    Color menuBlue = new Color(37, 99, 180);
    Color menuHover = new Color(50, 120, 205);
    Color logoutRed = new Color(190, 65, 64);
    Color logoutHover = new Color(210, 75, 75);

    Color lightBlue = new Color(240, 246, 251);
    Color panelBlue = new Color(238, 247, 251);


    JPanel Dform = new JPanel(new BorderLayout());
    Dform.setBackground(lightBlue);

    JPanel sideb = new JPanel();
    sideb.setLayout(new BoxLayout(sideb, BoxLayout.Y_AXIS));
    sideb.setBackground(sideBg);
    sideb.setPreferredSize(new Dimension(220, 700));
    sideb.setBorder(BorderFactory.createEmptyBorder(25, 15, 20, 15));

    JLabel logo = new JLabel("Library Menu");
    logo.setFont(new Font("Arial", Font.BOLD, 22));
    logo.setForeground(Color.WHITE);
    logo.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel logoSub = new JLabel("SCHOOL LIBRARY");
    logoSub.setFont(new Font("Arial", Font.PLAIN, 13));
    logoSub.setForeground(new Color(210, 225, 245));
    logoSub.setAlignmentX(Component.CENTER_ALIGNMENT);

    sideb.add(logo);
    sideb.add(Box.createVerticalStrut(5));
    sideb.add(logoSub);

    sideb.add(Box.createVerticalStrut(55));

   JButton books = new JButton("Books");
JButton borrowers = new JButton("Borrowers");
JButton borrowing = new JButton("Borrowing");
JButton returns = new JButton("Returns");
JButton overdue = new JButton("Overdue");

    JButton[] buttons = {
    books, borrowers, borrowing, returns, overdue
    };

    for (JButton btn : buttons) {

    btn.setFont(new Font("Arial", Font.BOLD, 15));
    btn.setForeground(Color.WHITE);
    btn.setBackground(menuBlue);
    btn.setMaximumSize(new Dimension(159, 45));
    btn.setPreferredSize(new Dimension(159, 45));
    btn.setAlignmentX(Component.CENTER_ALIGNMENT);

    btn.setFocusPainted(false);
    btn.setBorderPainted(false);
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

    sideb.add(btn);
    sideb.add(Box.createVerticalStrut(15));
}
    sideb.add(Box.createVerticalGlue());

    JButton logout = new JButton("Logout");

    logout.setFont(new Font("Arial", Font.BOLD, 15));
    logout.setForeground(Color.WHITE);
    logout.setBackground(logoutRed);
    logout.setMaximumSize(new Dimension(159, 45));
    logout.setPreferredSize(new Dimension(159, 45));
    logout.setAlignmentX(Component.CENTER_ALIGNMENT);

    logout.setFocusPainted(false);
    logout.setBorderPainted(false);
    logout.setCursor(new Cursor(Cursor.HAND_CURSOR));

    sideb.add(logout);


    JPanel content = new JPanel(new BorderLayout());
    content.setBackground(lightBlue);

  

    JPanel header = new JPanel(new BorderLayout());
    header.setBackground(panelBlue);
    header.setPreferredSize(new Dimension(880, 85));
    header.setBorder(
        BorderFactory.createEmptyBorder(20, 30, 20, 30)
    );

    JLabel systemTitle = new JLabel(
        "School Library Management System"
    );


    header.add(systemTitle, BorderLayout.WEST);
    


    JPanel welcomePanel = new JPanel(new BorderLayout());
    welcomePanel.setBackground(lightBlue);
    welcomePanel.setBorder(
        BorderFactory.createEmptyBorder(60, 55, 60, 55)
    );

    JPanel welcomeText = new JPanel();
    welcomeText.setLayout(
        new BoxLayout(welcomeText, BoxLayout.Y_AXIS)
    );
    welcomeText.setOpaque(false);

    JPanel line = new JPanel();
    line.setBackground(menuBlue);
    line.setPreferredSize(new Dimension(85, 7));
    line.setMaximumSize(new Dimension(85, 7));
    line.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel welcome1 = new JLabel("Welcome to ");
    welcome1.setFont(new Font("Arial", Font.BOLD, 42));
    welcome1.setForeground(sideBg);
    welcome1.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel welcome2 = new JLabel("School Library Management System.");
    welcome2.setFont(new Font("Arial", Font.BOLD, 42));
    welcome2.setForeground(menuBlue);
    welcome2.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel description1 = new JLabel(
        "Manage your books, borrowers, and"
    );

    description1.setFont(new Font("Arial", Font.PLAIN, 20));
    description1.setForeground(new Color(65, 85, 120));
    description1.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel description2 = new JLabel(
        "library transactions efficiently."
    );

    description2.setFont(new Font("Arial", Font.PLAIN, 20));
    description2.setForeground(new Color(65, 85, 120));
    description2.setAlignmentX(Component.LEFT_ALIGNMENT);

    welcomeText.add(Box.createVerticalGlue());
    welcomeText.add(line);
    welcomeText.add(Box.createVerticalStrut(25));
    welcomeText.add(welcome1);
    welcomeText.add(Box.createVerticalStrut(5));
    welcomeText.add(welcome2);
    welcomeText.add(Box.createVerticalStrut(25));
    welcomeText.add(description1);
    welcomeText.add(Box.createVerticalStrut(5));
    welcomeText.add(description2);
    welcomeText.add(Box.createVerticalStrut(35));


    JPanel message = new JPanel(
        new FlowLayout(FlowLayout.LEFT, 15, 15)
    );

    message.setBackground(new Color(220, 235, 250));
    message.setMaximumSize(new Dimension(460, 85));
    message.setPreferredSize(new Dimension(460, 85));
    message.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel messageIcon = new JLabel();
    messageIcon.setFont(new Font("Arial", Font.BOLD, 20));
    messageIcon.setForeground(menuBlue);

    JLabel messageText = new JLabel(
        "A library is not a luxury but one of the necessities of life."
    );

    JLabel messageText2 = new JLabel(
        "  — Dr. A.P.J. Abdul Kalam"
    );

    messageText.setFont(new Font("Arial", Font.PLAIN, 13));
    messageText.setForeground(sideBg);

    message.add(messageIcon);
    message.add(messageText);
    message.add(messageText2);

    welcomeText.add(message);
    welcomeText.add(Box.createVerticalGlue());

    welcomePanel.add(welcomeText, BorderLayout.CENTER);

    content.add(header, BorderLayout.NORTH);
    content.add(welcomePanel, BorderLayout.CENTER);

    Dform.add(sideb, BorderLayout.WEST);
    Dform.add(content, BorderLayout.CENTER);


    logout.addActionListener(e -> {
        layout.show(main, "LOGIN");
    });

        books.addActionListener(e -> {
        Books book = new Books(layout, main);
        main.add(book, "BOOKS");
        layout.show(main, "BOOKS");
    });

    borrowers.addActionListener(e -> {
        layout.show(main, "BORROWER");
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

    return Dform;
}


    public static void main(String[] args) {
    LibraryMain main = new LibraryMain();
    main.setVisible(true);
}
}
