package frontend;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.io.File;

import backend.DBConnection;

public class EvidenceManagementPage extends JFrame {

    private JTextField complaintIdField;
    private JTextArea descriptionArea;
    private JTextField filePathField;
    private JButton browseBtn, uploadBtn, cancelBtn;

    public EvidenceManagementPage() {
        setTitle("Evidence Management");
        setSize(550, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(220, 220, 220));

        // Heading
        JLabel headingLabel = new JLabel("Add Evidence to Complaint");
        headingLabel.setFont(new Font("Arial", Font.BOLD, 22));
        headingLabel.setBounds(90, 20, 400, 30);
        add(headingLabel);

        // Complaint ID
        JLabel complaintLabel = new JLabel("Complaint ID:");
        complaintLabel.setFont(new Font("Arial", Font.BOLD, 16));
        complaintLabel.setBounds(50, 80, 130, 25);
        add(complaintLabel);

        complaintIdField = new JTextField();
        complaintIdField.setBounds(180, 80, 200, 25);
        add(complaintIdField);

        // Description
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("Arial", Font.BOLD, 16));
        descLabel.setBounds(50, 130, 130, 25);
        add(descLabel);

        descriptionArea = new JTextArea();
        descriptionArea.setBounds(180, 130, 250, 100);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        add(descriptionArea);

        // File Path
        JLabel fileLabel = new JLabel("Evidence File:");
        fileLabel.setFont(new Font("Arial", Font.BOLD, 16));
        fileLabel.setBounds(50, 250, 130, 25);
        add(fileLabel);

        filePathField = new JTextField();
        filePathField.setBounds(180, 250, 170, 25);
        filePathField.setEditable(false);
        add(filePathField);

        browseBtn = new JButton("Browse");
        browseBtn.setBounds(360, 250, 80, 25);
        browseBtn.setBackground(Color.BLACK);
        browseBtn.setForeground(Color.WHITE);
        add(browseBtn);

        // Buttons
        uploadBtn = new JButton("Upload");
        uploadBtn.setBounds(120, 320, 100, 35);
        uploadBtn.setBackground(Color.BLACK);
        uploadBtn.setForeground(Color.WHITE);
        uploadBtn.setFont(new Font("Arial", Font.BOLD, 16));
        add(uploadBtn);

        cancelBtn = new JButton("Cancel");
        cancelBtn.setBounds(250, 320, 100, 35);
        cancelBtn.setBackground(Color.RED);
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 16));
        add(cancelBtn);

        // Button Actions
        browseBtn.addActionListener(e -> browseFile());
        uploadBtn.addActionListener(e -> uploadEvidence());
        cancelBtn.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void browseFile() {
        JFileChooser fileChooser = new JFileChooser();
        int option = fileChooser.showOpenDialog(this);
        if(option == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            filePathField.setText(file.getAbsolutePath());
        }
    }

    private void uploadEvidence() {
        String complaintText = complaintIdField.getText();
        String description = descriptionArea.getText();
        String filePath = filePathField.getText();

        if(complaintText.isEmpty() || description.isEmpty() || filePath.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields and select a file");
            return;
        }

        int complaintId;
        try {
            complaintId = Integer.parseInt(complaintText);
        } catch(NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Complaint ID must be a number");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();
            if(con == null) return;

            String sql = "INSERT INTO evidence (complaint_id, description, file_path) VALUES (?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, complaintId);
            pst.setString(2, description);
            pst.setString(3, filePath);

            int row = pst.executeUpdate();
            if(row > 0) {
                JOptionPane.showMessageDialog(this, "Evidence Uploaded Successfully!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to upload evidence");
            }

            pst.close();
            con.close();

        } catch(SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    // Test independently
    public static void main(String[] args) {
        new EvidenceManagementPage();
    }
}
