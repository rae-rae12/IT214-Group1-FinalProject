
import javax.swing.*;
import javax.swing.plaf.DimensionUIResource;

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

    // SIDEBAR
    JPanel side2 = new JPanel();
    side2.setLayout(new BoxLayout(side2, BoxLayout.Y_AXIS));
    side2.setBackground(darkBlue);
    side2.setPreferredSize(new Dimension(220, 60));
    side2.setBorder(BorderFactory.createEmptyBorder(25, 0, 20, 15));

<<<<<<< HEAD
    JLabel logo = new JLabel("Library Menu");
    logo.setFont(new Font("Arial", Font.BOLD, 19));
=======
    JLabel logo = new JLabel("DASHBOARD");
    logo.setFont(new Font("Poppins", Font.BOLD, 25));
>>>>>>> 40ca83408d52f33a83c1e312de7151914599dd30
    logo.setForeground(Color.WHITE);
    logo.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel ikaduhaLogo = new JLabel("SCHOOL LIBRARY");
    ikaduhaLogo.setFont(new Font("Poppins", Font.PLAIN, 11));
    ikaduhaLogo.setForeground(new Color(190, 210, 235));
    ikaduhaLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

    side2.add(logo);
    side2.add(Box.createVerticalStrut(5));
    side2.add(ikaduhaLogo);
    side2.add(Box.createVerticalStrut(45));

<<<<<<< HEAD
=======
    JLabel menu = new JLabel("MAIN MENU");
    menu.setForeground(new Color(170, 190, 215));
    menu.setFont(new Font("Poppins", Font.BOLD, 11));

    side2.add(menu);
    side2.add(Box.createVerticalStrut(15));
>>>>>>> 40ca83408d52f33a83c1e312de7151914599dd30

    JButton books = new RoundedButton("Books", btblue, new Color(55, 120, 205));
    JButton borrowers = new RoundedButton("Borrowers", btblue, new Color(55, 120, 205));
    JButton borrowing = new RoundedButton("Borrowing", btblue, new Color(55, 120, 205));
    JButton returns = new RoundedButton("Returns", btblue, new Color(55, 120, 205));
    JButton overdue = new RoundedButton("Overdue Records", btblue, new Color(55, 120, 205));

    JButton[] menuButtons = {books, borrowers, borrowing, returns, overdue};

    for (JButton btn : menuButtons) {
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(220, 45));
         btn.setPreferredSize(new Dimension(260, 45));

        side2.add(btn);
        side2.add(Box.createVerticalStrut(12));
    }

    side2.add(Box.createVerticalGlue());

    JButton logout = new RoundedButton(
        "Logout", new Color(190, 65, 65), new Color(215, 75, 75)
    );

    logout.setAlignmentX(Component.CENTER_ALIGNMENT);
    logout.setMaximumSize(new Dimension(220, 55));
    logout.setPreferredSize(new Dimension(260, 55));
  
    side2.add(logout);

    // MAIN CONTENT
    JPanel content = new JPanel(new BorderLayout(0, 25));
    content.setBackground(lightBlue);
    content.setBorder(BorderFactory.createEmptyBorder(35, 35, 30, 35));

    // HEADER
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setBackground(lightBlue);

    JPanel heading = new JPanel();
    heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
    heading.setBackground(lightBlue);

    JLabel welcome = new JLabel("Dashboard");
    welcome.setFont(new Font("Poppins", Font.BOLD, 30));
    welcome.setForeground(darkBlue);

    JLabel subtitle = new JLabel(
        "Welcome to your School Library Management System."
    );
    subtitle.setFont(new Font("Poppins", Font.PLAIN, 14));
    subtitle.setForeground(Color.GRAY);

    heading.add(welcome);
    heading.add(Box.createVerticalStrut(8));
    heading.add(subtitle);

    JLabel status = new JLabel(" LIBRARY ADMIN ");
    status.setFont(new Font("Poppins", Font.BOLD, 12));
    status.setForeground(btblue);
    status.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(190, 215, 245), 1, true),
        BorderFactory.createEmptyBorder(10, 12, 10, 12)
    ));

    headerPanel.add(heading, BorderLayout.WEST);
    headerPanel.add(status, BorderLayout.EAST);

    // STATISTICS
    JPanel information = new JPanel(new GridLayout(2, 3, 20, 20));
    information.setBackground(lightBlue);

    information.add(createStatCard("01", "0", "Total Books",
        "Registered books", btblue));

    information.add(createStatCard("02", "0", "Total Borrowers",
        "Registered members", new Color(30, 145, 130)));

    information.add(createStatCard("03", "0", "Borrowed Books",
        "Currently borrowed", new Color(225, 155, 55)));

    information.add(createStatCard("04", "0", "Returned Books",
        "Successfully returned", new Color(65, 145, 95)));

    information.add(createStatCard("05", "0", "Overdue Books",
        "Past due date", new Color(195, 75, 75)));

    // BOTTOM INFORMATION
    JPanel bottom = new RoundedPanel(Color.WHITE, 15);
    bottom.setLayout(new BorderLayout());
    bottom.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

    JLabel bottomTitle = new JLabel("Library Management Overview");
    bottomTitle.setFont(new Font("Poppins", Font.BOLD, 16));
    bottomTitle.setForeground(darkBlue);

    JLabel bottomText = new JLabel(
        "Manage books, borrowers, borrowing and returns efficiently."
    );
    bottomText.setFont(new Font("Poppins", Font.PLAIN, 13));
    bottomText.setForeground(Color.GRAY);

    JPanel bottomContent = new JPanel();
    bottomContent.setLayout(new BoxLayout(bottomContent, BoxLayout.Y_AXIS));
    bottomContent.setOpaque(false);

    bottomContent.add(bottomTitle);
    bottomContent.add(Box.createVerticalStrut(8));
    bottomContent.add(bottomText);

    bottom.add(bottomContent, BorderLayout.CENTER);

    JPanel centerContent = new JPanel(new BorderLayout(0, 25));
    centerContent.setBackground(lightBlue);
    centerContent.add(information, BorderLayout.CENTER);
    centerContent.add(bottom, BorderLayout.SOUTH);

    content.add(headerPanel, BorderLayout.NORTH);
    content.add(centerContent, BorderLayout.CENTER);

    Dform.add(side2, BorderLayout.WEST);
    Dform.add(content, BorderLayout.CENTER);

    // BUTTON ACTIONS
    logout.addActionListener(e -> {
        layout.show(main, "LOGIN");
    });

    books.addActionListener(e -> {
        Books book = new Books();
        book.setVisible(true);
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

private JPanel createStatCard(
    String icon, String number, String title,
    String description, Color accent
) {

    RoundedPanel card = new RoundedPanel(Color.WHITE, 15);

    card.setLayout(new BorderLayout(0, 12));
    card.setBorder(BorderFactory.createEmptyBorder(20, 18, 20, 18));

    JLabel iconLabel = new JLabel(icon);
    iconLabel.setFont(new Font("Arial", Font.BOLD, 13));
    iconLabel.setForeground(accent);

    JLabel numberLabel = new JLabel(number);
    numberLabel.setFont(new Font("Arial", Font.BOLD, 32));
    numberLabel.setForeground(darkBlue);

    JLabel titleLabel = new JLabel(title);
    titleLabel.setFont(new Font("Arial", Font.BOLD, 15));
    titleLabel.setForeground(darkBlue);

    JLabel descriptionLabel = new JLabel(description);
    descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 12));
    descriptionLabel.setForeground(Color.GRAY);

    JPanel details = new JPanel();
    details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
    details.setOpaque(false);

    details.add(numberLabel);
    details.add(Box.createVerticalStrut(8));
    details.add(titleLabel);
    details.add(Box.createVerticalStrut(5));
    details.add(descriptionLabel);

    card.add(iconLabel, BorderLayout.NORTH);
    card.add(details, BorderLayout.CENTER);

    return card;
}

class RoundedPanel extends JPanel {

    private Color bg;
    private int radius;

    public RoundedPanel(Color bg, int radius) {
        this.bg = bg;
        this.radius = radius;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(bg);
        g2.fillRoundRect(
            0, 0, getWidth(), getHeight(), radius, radius
        );

        g2.setColor(new Color(220, 228, 238));
        g2.drawRoundRect(
            0, 0, getWidth() - 1, getHeight() - 1, radius, radius
        );

        g2.dispose();
    }
}

class RoundedButton extends JButton {

    private Color normal;
    private Color hover;

    public RoundedButton(String text, Color normal, Color hover) {
        super(text);

        this.normal = normal;
        this.hover = hover;

        setFont(new Font("Poppins", Font.BOLD, 14));
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setHorizontalAlignment(SwingConstants.LEFT);
        setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 10));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(getModel().isRollover() ? hover : normal);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

        g2.dispose();

        super.paintComponent(g);
    }
}


    public static void main(String[] args) {
    LibraryMain main = new LibraryMain();
    main.setVisible(true);
}
}
