
import javax.swing.*;
import java.awt.*;

public class LibraryMain extends JFrame {

    public LibraryMain() {

        setTitle("School Library Management System");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(3, 2, 15, 15));
        panel.setBorder(
            BorderFactory.createEmptyBorder(40, 40, 40, 40)
        );

        JLabel title = new JLabel(
            "SCHOOL LIBRARY MANAGEMENT SYSTEM",
            SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 22));

        JButton booksButton = new JButton("Books");
        JButton borrowersButton = new JButton("Borrowers");
        JButton borrowingButton = new JButton("Borrowing");
        JButton returnsButton = new JButton("Returns");
        JButton overdueButton = new JButton("Overdue Records");

        panel.add(booksButton);
        panel.add(borrowersButton);
        panel.add(borrowingButton);
        panel.add(returnsButton);
        panel.add(overdueButton);

        add(title, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);

        // Test database connection
        if (DBConnection.getConnection() != null) {
            System.out.println("Ready to use the system!");
        }

    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LibraryMain().setVisible(true);
        });
    }
}
