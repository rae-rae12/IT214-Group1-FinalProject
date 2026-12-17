    import javax.swing.*;
    import javax.swing.table.DefaultTableModel;
    import java.awt.*;
    import java.awt.event.ActionEvent;
    import java.awt.event.ActionListener;
    import java.sql.Connection;
    import java.sql.PreparedStatement;
    import java.sql.ResultSet;
    import java.sql.SQLException;
    import java.sql.Statement;

 public class Borrower extends JPanel {
   
            Color darkBlue = new Color (20, 45, 75);
            Color lightBlue = new Color (240, 245, 250);
            Color btblue = new Color (37, 99, 180);

            JTextField idField = new JTextField();
            JTextField nameField = new JTextField();
            JTextField sectionField = new JTextField();
            JComboBox<String> yearField = new JComboBox<>(new String[]{
            "1st Year",
            "2nd Year",
            "3rd Year",
            "4th Year"
        });
            JTextField searchField = new JTextField(20);
            JComboBox<String> statusBox;

            class RoundedButton extends JButton {

             RoundedButton registerBtn = new RoundedButton("Register Student", btblue, darkBlue);
             RoundedButton searchBtn = new RoundedButton("Search", btblue, darkBlue);
             RoundedButton showAllBtn = new RoundedButton("Show All", darkBlue, btblue);
             RoundedButton toggleStatusBtn = new RoundedButton("Toggle Allowed / Blocked", btblue, darkBlue);
             RoundedButton deleteBtn = new RoundedButton("Remove Student", new Color(180, 40, 40), new Color(120, 20, 20));
             RoundedButton backBtn = new RoundedButton("Back to Dashboard", darkBlue, btblue);
            }
            
             DefaultTableModel tableModel;
             JTable borrowerTable;

             public Borrower (CardLayout layout, JPanel main){
             setLayout(new BorderLayout(15, 15));
             setBackground(lightBlue);
             setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

                JPanel topHeader = new JPanel(new BorderLayout());
                topHeader.setBackground(lightBlue);

                JLabel title = new JLabel("Manage Borrowers");
                title.setFont(new Font("Times New Roman", Font.BOLD, 25));
                title.setForeground(darkBlue);

                topHeader.add(title, BorderLayout.WEST);
                topHeader.add(backBtn, BorderLayout.EAST);

                add(topHeader, BorderLayout.NORTH);

                JPanel formPanel = new JPanel(new GridLayout(0, 1, 8, 8));
                formPanel.setBackground(new Color(230, 240, 250));
                formPanel.setPreferredSize(new Dimension(300, 0));
                formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(btblue, 2),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
                 ));
                 JLabel formTitle = new JLabel("Register New Student");
                 formTitle.setFont(new Font("Arial", Font.BOLD, 16));
                 formTitle.setForeground(darkBlue);

                 String[] statuses = {"Allowed", "Blocked"};
                 statusBox = new JComboBox<String>(statuses);

                 styleButton (registerBtn, btblue);

                 formPanel.add(formTitle);
                 formPanel.add(new JLabel("Student ID:"));
                 formPanel.add(idField);
                 formPanel.add(new JLabel("Full Name:"));
                 formPanel.add(nameField);
                 formPanel.add(new JLabel("Course / Section:"));
                 formPanel.add(sectionField);
                 formPanel.add(new JLabel("Year Level:"));
                 formPanel.add(yearField);
                 formPanel.add(new JLabel("Borrowing Status:"));
                 formPanel.add(statusBox);
                 formPanel.add(new JLabel(""));
                 formPanel.add(registerBtn);

                 add(formPanel, BorderLayout.WEST);

                 JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
                 centerPanel.setBackground(lightBlue);

                 JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                 searchPanel.setBackground(lightBlue);

                 searchPanel.add(new JLabel("Search Name or ID:"));
                 searchPanel.add(searchField);
                 searchPanel.add(searchBtn);
                 searchPanel.add(showAllBtn);

                 centerPanel.add(searchPanel, BorderLayout.NORTH);

                 String[] columns = {"Student ID", "Full Name", "Course / Section","Year Level", "Status"};
                 tableModel = new DefaultTableModel(columns, 0);
                 borrowerTable = new JTable(tableModel);
                 borrowerTable.setRowHeight(25);
                 borrowerTable.getTableHeader().setBackground(darkBlue);
                 borrowerTable.getTableHeader().setForeground(Color.WHITE);

                 JScrollPane scrollPane = new JScrollPane(borrowerTable);
                 centerPanel.add(scrollPane, BorderLayout.CENTER);

                 JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                 bottomPanel.setBackground(lightBlue);

                 bottomPanel.add(toggleStatusBtn);
                 bottomPanel.add(deleteBtn);
                 centerPanel.add(bottomPanel, BorderLayout.SOUTH);

                 add(centerPanel, BorderLayout.CENTER);

                 loadBorrowers("");
                 
                 backBtn.addActionListener(new ActionListener(){
                 public void actionPerformed(ActionEvent e){
                    layout.show(main, "DASHBOARD");
                 }
             });
                registerBtn.addActionListener(new ActionListener(){
                    public void actionPerformed(ActionEvent e){
                        registerStudent();
                    }
                });
                searchBtn.addActionListener(new ActionListener(){
                    public void actionPerformed(ActionEvent e){
                        String keyword = searchField.getText().trim();
                        loadBorrowers(keyword);
                    }
                });
                showAllBtn.addActionListener(new ActionListener(){
                    public void actionPerformed(ActionEvent e){
                        searchField.setText("");
                        loadBorrowers("");
                    }
                });
                toggleStatusBtn.addActionListener(new ActionListener(){
                    public void actionPerformed(ActionEvent e){
                        toggleStudentStatus();
                    }
                });
                deleteBtn.addActionListener(new ActionListener(){
                    public void actionPerformed(ActionEvent e){
                        deleteStudent();
                    }
                });
            }
                public void styleButton(JButton btn, Color bgColor) {
                    btn.setBackground(bgColor);
                    btn.setForeground(Color.WHITE);
                    btn.setFont(new Font("Arial", Font.BOLD, 12));
                    btn.setFocusPainted(false);
                }
                public void loadBorrowers(String keyword){

                    tableModel.setRowCount(0);

                    try {
                        Connection conn = DBConnection.getConnection();

                        String sql;

                        if(keyword.equals("")){
                            sql = "SELECT * FROM borrowers";
                        } else {
                            sql = "SELECT * FROM borrowers WHERE student_id LIKE ? OR full_name LIKE ?";
                        }

                        PreparedStatement pstmt = conn.prepareStatement(sql);

                        if(!keyword.equals("")){
                            pstmt.setString(1, "%" + keyword + "%");
                            pstmt.setString(2, "%" + keyword + "%");
                        }

                        ResultSet rs = pstmt.executeQuery();

                        while (rs.next()){

                            String id = rs.getString("student_id");
                            String name = rs.getString("full_name");
                            String section = rs.getString("course_section");
                            String year = rs.getString("year_level");
                            String status = rs.getString("status");

                            Object[] row = {id, name, section, year, status};

                            tableModel.addRow(row);
                        }

                        rs.close();
                        pstmt.close();
                        conn.close();

                    } catch (SQLException ex){
                        JOptionPane.showMessageDialog(this, "Error loading data: " + ex.getMessage());
                    }
                }
                public void registerStudent(){

                    String id = idField.getText().trim();
                    String name = nameField.getText().trim();
                    String section = sectionField.getText().trim();
                    String year = yearField.getSelectedItem().toString();
                    String status = statusBox.getSelectedItem().toString();

                    if(id.equals("") || name.equals("") || section.equals("")){
                    JOptionPane.showMessageDialog(this, "Please fill in all fields!");
                    return;
}

                    try {
                        Connection conn = DBConnection.getConnection();

                        String sql = "INSERT INTO borrowers (student_id, full_name, course_section, year_level, status) VALUES (?, ?, ?, ?, ?)";

                        PreparedStatement pstmt = conn.prepareStatement(sql);

                        pstmt.setString(1, id);
                        pstmt.setString(2, name);
                        pstmt.setString(3, section);
                        pstmt.setString(4, year);
                        pstmt.setString(5, status);

                        pstmt.executeUpdate();

                        pstmt.close();
                        conn.close();

                        idField.setText("");
                        nameField.setText("");
                        sectionField.setText("");
                        yearField.setSelectedIndex(0);

                        loadBorrowers("");

                        JOptionPane.showMessageDialog(this, "Student registered successfully!");

                    } catch (SQLException ex){
                        JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
                    }
                }
                public void toggleStudentStatus(){
                    int selectedRow = borrowerTable.getSelectedRow();

                    if(selectedRow == -1){
                        JOptionPane.showMessageDialog(this, "Please select a student from the table first.");
                        return;
                    }
                    String studentID = tableModel.getValueAt(selectedRow, 0).toString();
                    String currentStatus = tableModel.getValueAt(selectedRow, 4).toString();
                    String newStatus;

                    if(currentStatus.equals("Allowed")){
                        newStatus = "Blocked";
                    }else{
                        newStatus = "Allowed";
                    }
                    try {
                        Connection conn = DBConnection.getConnection();
                        String sql = "UPDATE borrowers SET status = ? WHERE student_id = ?";
                        PreparedStatement pstmt = conn.prepareStatement(sql);

                        pstmt.setString(1, newStatus);
                        pstmt.setString(2, studentID);
                        pstmt.executeUpdate();

                        pstmt.close();
                        conn.close();

                        loadBorrowers("");
                    } catch (SQLException ex){
                        JOptionPane.showMessageDialog(this, "Error uploading status: " + ex.getMessage());
                    }
                }
                public void deleteStudent(){
                    int selectedRow = borrowerTable.getSelectedRow();

                    if (selectedRow == -1){
                        JOptionPane.showMessageDialog(this, "Please select a student to remove.");
                        return;
                    }
                    int choice = JOptionPane.showConfirmDialog(this, "Remove this student?", "Confirm", JOptionPane.YES_NO_OPTION);

                    if (choice == JOptionPane.YES_OPTION){
                        String studentId = tableModel.getValueAt(selectedRow, 0).toString();

                        try {
                            Connection conn = DBConnection.getConnection();
                            String sql = "DELETE FROM borrowers WHERE student_id = ?";
                            PreparedStatement pstmt = conn.prepareStatement(sql);

                            pstmt.setString(1, studentId);
                            pstmt.executeUpdate();

                            pstmt.close();
                            conn.close();

                            loadBorrowers("");
                        } catch (SQLException ex){
                            JOptionPane.showMessageDialog(this, "Error deleting student: " + ex.getMessage());
                        }
                    }
                }
            }


