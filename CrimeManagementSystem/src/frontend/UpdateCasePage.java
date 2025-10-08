package frontend;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

import backend.DBConnection;

public class UpdateCasePage extends JFrame {

    private JTextField caseIdField;
    private JComboBox<String> statusCombo;
    private JButton updateBtn, cancelBtn;

    public UpdateCasePage() {
        setTitle("Update Case Status");
        setSize(500, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(220, 220, 220));

        // Heading
        JLabel headingLabel = new JLabel("Update Case Status");
        headingLabel.setFont(new Font("Arial", Font.BOLD, 22));
        headingLabel.setBounds(120, 20, 350, 30);
        add(headingLabel);

        // Case ID
        JLabel caseLabel = new JLabel("Case ID:");
        caseLabel.setFont(new Font("Arial", Font.BOLD, 16));
        caseLabel.setBounds(50, 80, 100, 25);
        add(caseLabel);

        caseIdField = new JTextField();
        caseIdField.setBounds(160, 80, 200, 25);
        add(caseIdField);

        // Status Dropdown
        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        statusLabel.setBounds(50, 130, 100, 25);
        add(statusLabel);

        statusCombo = new JComboBox<>();
        statusCombo.addItem("Pending");
        statusCombo.addItem("Assigned");
        statusCombo.addItem("In Progress");
        statusCombo.addItem("Completed");
        statusCombo.setBounds(160, 130, 200, 25);
        add(statusCombo);

        // Update Button
        updateBtn = new JButton("Update");
        updateBtn.setBounds(120, 200, 100, 35);
        updateBtn.setBackground(Color.BLACK);
        updateBtn.setForeground(Color.WHITE);
        updateBtn.setFont(new Font("Arial", Font.BOLD, 16));
        add(updateBtn);

        // Cancel Button
        cancelBtn = new JButton("Cancel");
        cancelBtn.setBounds(250, 200, 100, 35);
        cancelBtn.setBackground(Color.RED);
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 16));
        add(cancelBtn);

        // Button Actions
        updateBtn.addActionListener(e -> updateCase());
        cancelBtn.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void updateCase() {
        String caseText = caseIdField.getText();
        String status = (String) statusCombo.getSelectedItem();

        if (caseText.isEmpty() || status == null) {
            JOptionPane.showMessageDialog(this, "Please enter Case ID and select status");
            return;
        }

        int caseId;
        try {
            caseId = Integer.parseInt(caseText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Case ID must be a number");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return;

            String sql = "UPDATE complaints SET status=? WHERE complaint_id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, status);
            pst.setInt(2, caseId);

            int row = pst.executeUpdate();
            if (row > 0) {
                JOptionPane.showMessageDialog(this, "Case Status Updated Successfully!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Case ID not found");
            }

            pst.close();
            con.close();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    // Test independently
    public static void main(String[] args) {
        new UpdateCasePage();
    }
}
