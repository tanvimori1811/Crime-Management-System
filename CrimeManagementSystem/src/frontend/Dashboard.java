package frontend;

import java.awt.*;
import javax.swing.*;

public class Dashboard extends JFrame {

    private JButton registerBtn, assignBtn, updateBtn, evidenceBtn, reportsBtn;
    private String userRole;

    public Dashboard(String role) {
        this.userRole = role;

        setTitle("Crime Management System - Dashboard");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(220, 220, 220));

        // ===== Logo =====
        ImageIcon originalIcon = new ImageIcon("images/logo.jpg"); // original image
        Image scaledImage = originalIcon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH); // scale
        JLabel logoLabel = new JLabel(new ImageIcon(scaledImage));
        logoLabel.setBounds(20, 20, 60, 60);
        add(logoLabel);

        // ===== Heading =====
        JLabel heading = new JLabel("Crime Management System");
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setBounds(100, 30, 350, 30); // next to logo
        add(heading);

        // ===== Role display =====
        JLabel roleLabel = new JLabel("Logged in as: " + userRole);
        roleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        roleLabel.setBounds(20, 100, 200, 25);
        add(roleLabel);

        // ===== Vertical Buttons =====
        int btnX = 120;
        int btnWidth = 250;
        int btnHeight = 50;
        int startY = 150;
        int gap = 20;

        registerBtn = createButton("Register Complaint", btnX, startY, btnWidth, btnHeight);
        assignBtn = createButton("Assign Case", btnX, startY + (btnHeight + gap) * 1, btnWidth, btnHeight);
        updateBtn = createButton("Update Case", btnX, startY + (btnHeight + gap) * 2, btnWidth, btnHeight);
        evidenceBtn = createButton("Evidence Management", btnX, startY + (btnHeight + gap) * 3, btnWidth, btnHeight);
        reportsBtn = createButton("Reports", btnX, startY + (btnHeight + gap) * 4, btnWidth, btnHeight);

        add(registerBtn);
        add(assignBtn);
        add(updateBtn);
        add(evidenceBtn);
        add(reportsBtn);

        // ===== Button Actions =====
        registerBtn.addActionListener(e -> new RegisterComplaintPage());
        assignBtn.addActionListener(e -> new AssignCasePage());
        updateBtn.addActionListener(e -> new UpdateCasePage());
        evidenceBtn.addActionListener(e -> new EvidenceManagementPage());
        reportsBtn.addActionListener(e -> new ReportsPage());

        // ===== Role-based Access =====
        setButtonAccess();

        setVisible(true);
    }

    // Helper method to create styled buttons
    private JButton createButton(String text, int x, int y, int width, int height) {
        JButton btn = new JButton(text);
        btn.setBounds(x, y, width, height);
        btn.setBackground(Color.BLACK);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 18));
        return btn;
    }

    private void setButtonAccess() {
        if(userRole.equals("Officer")) {
            registerBtn.setEnabled(false);
            assignBtn.setEnabled(false);
        }
    }

    // ===== Main method =====
    public static void main(String[] args) {
        new Dashboard("Admin"); // Change to "Officer" to test
    }
}
