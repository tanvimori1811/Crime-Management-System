package frontend;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

import backend.DBConnection;

public class AssignCasePage extends JFrame {

    private JTextField complaintIdField;
    private JComboBox<String> officerCombo;
    private JButton assignBtn, cancelBtn;

    public AssignCasePage() {
        setTitle("Assign Case");
        setSize(500, 350);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(220, 220, 220));

        // Heading
        JLabel headingLabel = new JLabel("Assign Case to Officer");
        headingLabel.setFont(new Font("Arial", Font.BOLD, 22));
        headingLabel.setBounds(90, 20, 350, 30);
        add(headingLabel);

        // Complaint ID
        JLabel complaintLabel = new JLabel("Complaint ID:");
        complaintLabel.setFont(new Font("Arial", Font.BOLD, 16));
        complaintLabel.setBounds(50, 80, 130, 25);
        add(complaintLabel);

        complaintIdField = new JTextField();
        complaintIdField.setBounds(180, 80, 200, 25);
        add(complaintIdField);

        // Officer Dropdown
        JLabel officerLabel = new JLabel("Assign Officer:");
        officerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        officerLabel.setBounds(50, 130, 130, 25);
        add(officerLabel);

        officerCombo = new JComboBox<>();
        officerCombo.setBounds(180, 130, 200, 25);
        add(officerCombo);

        // Populate officers from DB
        populateOfficers();

        // Assign Button
        assignBtn = new JButton("Assign");
        assignBtn.setBounds(120, 200, 100, 35);
        assignBtn.setBackground(Color.BLACK);
        assignBtn.setForeground(Color.WHITE);
        assignBtn.setFont(new Font("Arial", Font.BOLD, 16));
        add(assignBtn);

        // Cancel Button
        cancelBtn = new JButton("Cancel");
        cancelBtn.setBounds(250, 200, 100, 35);
        cancelBtn.setBackground(Color.RED);
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 16));
        add(cancelBtn);

        // Button Actions
        assignBtn.addActionListener(e -> assignCase());
        cancelBtn.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void populateOfficers() {
        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return;

            String sql = "SELECT officer_id, name FROM officers";
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("officer_id");
                String name = rs.getString("name");
                officerCombo.addItem(id + " - " + name);
            }

            rs.close();
            pst.close();
            con.close();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    private void assignCase() {
        String complaintText = complaintIdField.getText();
        if (complaintText.isEmpty() || officerCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please enter Complaint ID and select an officer");
            return;
        }

        int complaintId;
        try {
            complaintId = Integer.parseInt(complaintText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Complaint ID must be a number");
            return;
        }

        // Get selected officer ID
        String selectedOfficer = (String) officerCombo.getSelectedItem();
        int officerId = Integer.parseInt(selectedOfficer.split(" - ")[0]);

        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return;

            String sql = "UPDATE complaints SET assigned_officer_id=?, status='Assigned' WHERE complaint_id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, officerId);
            pst.setInt(2, complaintId);

            int row = pst.executeUpdate();
            if (row > 0) {
                JOptionPane.showMessageDialog(this, "Case Assigned Successfully!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Complaint ID not found");
            }

            pst.close();
            con.close();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    // Test independently
    public static void main(String[] args) {
        new AssignCasePage();
    }
}
