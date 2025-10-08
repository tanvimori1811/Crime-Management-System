package frontend;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

import backend.DBConnection;

public class LoginPage extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginBtn;

    public LoginPage() {
        setTitle("Crime Management System - Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(220, 220, 220));

        // ===== Heading =====
        JLabel heading = new JLabel("Crime Management System");
        heading.setFont(new Font("Arial", Font.BOLD, 20));
        heading.setBounds(50, 20, 300, 30);
        add(heading);

        // ===== Username =====
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Arial", Font.BOLD, 16));
        userLabel.setBounds(50, 80, 100, 25);
        add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(160, 80, 180, 25);
        add(usernameField);

        // ===== Password =====
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.BOLD, 16));
        passLabel.setBounds(50, 130, 100, 25);
        add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(160, 130, 180, 25);
        add(passwordField);

        // ===== Login Button =====
        loginBtn = new JButton("Login");
        loginBtn.setBounds(140, 190, 100, 35);
        loginBtn.setBackground(Color.BLACK);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("Arial", Font.BOLD, 16));
        add(loginBtn);

        loginBtn.addActionListener(e -> login());

        setVisible(true);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if(username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();
            if(con == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed");
                return;
            }

            String sql = "SELECT * FROM officers WHERE username=? AND password=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, username);
            pst.setString(2, password);

            ResultSet rs = pst.executeQuery();

            if(rs.next()) {
                String role = rs.getString("role"); // make sure role column exists
                JOptionPane.showMessageDialog(this, "Login Successful! Role: " + role);
                new Dashboard(role); // pass role to dashboard
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password");
                passwordField.setText("");
            }

            rs.close();
            pst.close();
            con.close();

        } catch(SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    // ===== Main method =====
    public static void main(String[] args) {
        new LoginPage();
    }
}
