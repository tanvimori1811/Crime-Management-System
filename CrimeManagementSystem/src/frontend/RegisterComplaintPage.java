package frontend;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

import backend.DBConnection;

public class RegisterComplaintPage extends JFrame {

    private JTextField citizenIdField;
    private JTextField crimeTypeField;
    private JTextArea descriptionArea;
    private JButton submitBtn, cancelBtn;

    public RegisterComplaintPage() {
        setTitle("Register Complaint");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(220, 220, 220));

        // Heading
        JLabel headingLabel = new JLabel("Register Complaint");
        headingLabel.setFont(new Font("Arial", Font.BOLD, 22));
        headingLabel.setBounds(120, 20, 300, 30);
        add(headingLabel);

        // Citizen ID
        JLabel citizenLabel = new JLabel("Citizen ID:");
        citizenLabel.setFont(new Font("Arial", Font.BOLD, 16));
        citizenLabel.setBounds(50, 80, 120, 25);
        add(citizenLabel);

        citizenIdField = new JTextField();
        citizenIdField.setBounds(180, 80, 200, 25);
        add(citizenIdField);

        // Crime Type
        JLabel typeLabel = new JLabel("Crime Type:");
        typeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        typeLabel.setBounds(50, 130, 120, 25);
        add(typeLabel);

        crimeTypeField = new JTextField();
        crimeTypeField.setBounds(180, 130, 200, 25);
        add(crimeTypeField);

        // Description
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("Arial", Font.BOLD, 16));
        descLabel.setBounds(50, 180, 120, 25);
        add(descLabel);

        descriptionArea = new JTextArea();
        descriptionArea.setBounds(180, 180, 250, 120);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        add(descriptionArea);

        // Submit Button
        submitBtn = new JButton("Submit");
        submitBtn.setBounds(120, 330, 100, 35);
        submitBtn.setBackground(Color.BLACK);
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFont(new Font("Arial", Font.BOLD, 16));
        add(submitBtn);

        // Cancel Button
        cancelBtn = new JButton("Cancel");
        cancelBtn.setBounds(250, 330, 100, 35);
        cancelBtn.setBackground(Color.RED);
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 16));
        add(cancelBtn);

        // Button actions
        submitBtn.addActionListener(e -> submitComplaint());
        cancelBtn.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void submitComplaint() {
        String citizenIdText = citizenIdField.getText();
        String crimeType = crimeTypeField.getText();
        String description = descriptionArea.getText();

        if (citizenIdText.isEmpty() || crimeType.isEmpty() || description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields");
            return;
        }

        int citizenId;
        try {
            citizenId = Integer.parseInt(citizenIdText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Citizen ID must be a number");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return;

            String sql = "INSERT INTO complaints (citizen_id, crime_type, description, date_filed) VALUES (?, ?, ?, CURDATE())";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, citizenId);
            pst.setString(2, crimeType);
            pst.setString(3, description);

            int row = pst.executeUpdate();
            if (row > 0) {
                JOptionPane.showMessageDialog(this, "Complaint Registered Successfully!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to register complaint");
            }

            pst.close();
            con.close();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    // Test independently
    public static void main(String[] args) {
        new RegisterComplaintPage();
    }
}
