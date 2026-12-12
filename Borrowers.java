// public class Borrowers {
//     import javax.swing.*;
//     import javax.swing.table.DefaultTableModel;
//     import java.awt.*;
//     import java.awt.event.ActionEvent;
//     import java.awt.event.ActionListener;
//     import java.sql.Connection;
//     import java.sql.PreparedStatement;
//     import java.sql.ResultSet;
//     import java.sql.SQLException;
//     import java.sql.Statement;

    //     public class Borrowers extends JPanel {
    //         Color darkBlue = new Color (20, 45, 75);
    //         Color lightBlue = new Color (240, 245, 250);
    //         Color btblue = new Color (37, 99, 180);

    //         JTextField idField = new JTextField();
    //         JTextField nameField = new JTextField();
    //         JTextField sectionField = new JTextField();
    //         JTextField searchField = new JTextField(20);
    //         JComboBox<String> statusBox;

    //         JButton registerBtn = new JButton("Register Student");
    //         JButton searchBtn = new JButton("Search");      
    //         JButton showAllBtn = new JButton("Show All");
    //         JButton toggleStatusBtn = new JButton("Toggle Allowed / Blocked");
    //         JButton deleteBtn = new JButton("Remove Student");
    //         JButton backBtn = new JButton("Back to Dashboard");

    //         DefaultTableModel tableModel;
    //         JTable borrowerTable;

    //         public Borrowers(CardLayout layout, JPanel main){
    //             setLayout(new BorderLayout(15, 15));
    //             setBackground(lightBlue);
    //             setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

    //             JPanel topHeader = new JPanel(new BorderLayout());
    //             topHeader.setBackground(lightBlue);

    //             JLabel title = new JLabel("Manage Borrowers");
    //             title.setFont(new Font("Times New Roman", Font.BOLD, 25));
    //             title.setForeground(darkBlue);

    //             styleButton(backBtn, darkBlue);
    //             topHeader.add(title, BorderLayout.WEST);
    //             topHeader.add(backBtn, BorderLayout.EAST);

    //             add(topHeader, BorderLayout.North);

    //             JPanel formPanel = new JPanel(new GridLayout(0, 1, 8, 8));
    //             formPanel.setBackground(new Color(230, 240, 250));
    //             formPanel.setPreferredSize(new Dimension(300, 0));
    //             formPanel.setBorder(BorderFactory.createCompoundBorder(
    //                 BorderFactory.createLineBorder(btblue, 2),
    //                 BorderFactory.createEmptyBorder(20, 20, 20, 20)
    //             ));
    //             JLabel formTitle = new JLabel("Register New Student");
    //             formTitle.setFont(new Font("Arial", Font.BOLD, 16));
    //             formTitle.setForeground(darkBlue);

    //             String[] statuses = {"Allowed", "Blocked"};
    //             StatusBox = new JComboBox<String>(statuses);

    //             styleButton(registerBtn, btblue);

    //             formPanel.add(formTitle);
    //             formPanel.add(new JLabel("Student ID:"));
    //             formPanel.add(idField);
    //             formPanel.add(new JLabel("Full Name:"));
    //             formPanel.add(nameField);
    //             formPanel.add(new JLabel("Year / Section:"));
    //             formPanel.add(sectionField);
    //             formPanel.add(new JLabel("Borrowing Status:"));
    //             formPanel.add(statusBox);
    //             formPanel.add(new JLabel(""));
    //             formPanel.add(registerBtn);

    //             add(formPanel, BorderLayout.WEST);

    //             JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
    //             centerPanel.setBackground(lightBlue);

    //             JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    //             searchPanel.setBackground(lightBlue);
    //             styleButton(searchBtn, btblue);
    //             styleButton(showAllBtn, darkBlue);

    //             searchPanel.add(new JLabel("Search Name or ID:"));
    //             searchPanel.add(searchField);
    //             searchPanel.add(searchBtn);
    //             searchPanel.add(showAllBtn);

    //             centerPanel.add(searchPanel, BorderLayout.NORTH);

    //             String[] columns = {"Student ID", "Full Name", "Year / Section", "Status"};
    //             tableModel = new DefaultTableModel(columns, 0);
    //             borrowerTable = new JTable(tableModel);
    //             borrowerTable.setRowHeight(25);
    //             borrowerTable.getTableHeader().setBackground(darkBlue);
    //             borrowerTable.getTableHeader().setForeground(Color.WHITE);

    //             JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    //             bottomPanel.setBackground(lightBlue);
    //             styleButton(toggleStatusBtn, btblue);
    //             styleButton(deleteBtn, new Color(180, 40, 40));

    //             bottomPanel.add(toggleStatusBtn);
    //             bottomPanel.add(deleteBtn);
    //             centerPanel.add(bottomPanel, BorderLayout.SOUTH);

    //             add(centerPanel, BorderLayout.CENTER);

    //             loadBorrowers("");
                

    //         }

    //     }
            
    // }
