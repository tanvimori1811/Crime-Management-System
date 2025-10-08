package frontend;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

import backend.DBConnection;

public class ReportsPage extends JFrame {

    private JTable reportTable;
    private DefaultTableModel tableModel;

    public ReportsPage() {
        setTitle("Crime Reports");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(220, 220, 220));

        // Heading
        JLabel headingLabel = new JLabel("Crime Reports & Case Status", SwingConstants.CENTER);
        headingLabel.setFont(new Font("Arial", Font.BOLD, 22));
        headingLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(headingLabel, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel();
        reportTable = new JTable(tableModel);
        tableModel.addColumn("Complaint ID");
        tableModel.addColumn("Citizen ID");
        tableModel.addColumn("Crime Type");
        tableModel.addColumn("Description");
        tableModel.addColumn("Status");
        tableModel.addColumn("Assigned Officer");

        JScrollPane scrollPane = new JScrollPane(reportTable);
        add(scrollPane, BorderLayout.CENTER);

        // Apply custom renderer for Status column (index 4)
        reportTable.getColumnModel().getColumn(4).setCellRenderer(new StatusColorRenderer());

        loadReports();

        setVisible(true);
    }

    private void loadReports() {
        try {
            Connection con = DBConnection.getConnection();
            if(con == null) return;

            String sql = "SELECT c.complaint_id, c.citizen_id, c.crime_type, c.description, c.status, o.name AS officer_name " +
                         "FROM complaints c LEFT JOIN officers o ON c.assigned_officer_id = o.officer_id";

            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            tableModel.setRowCount(0); // clear table

            while(rs.next()) {
                int cid = rs.getInt("complaint_id");
                int citizenId = rs.getInt("citizen_id");
                String crimeType = rs.getString("crime_type");
                String desc = rs.getString("description");
                String status = rs.getString("status");
                String officer = rs.getString("officer_name");
                if(officer == null) officer = "Not Assigned";

                tableModel.addRow(new Object[]{cid, citizenId, crimeType, desc, status, officer});
            }

            rs.close();
            pst.close();
            con.close();

        } catch(SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    // Custom cell renderer for Status column
    static class StatusColorRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            String status = (String) value;
            if(status.equalsIgnoreCase("Pending")) {
                c.setBackground(Color.YELLOW);
                c.setForeground(Color.BLACK);
            } else if(status.equalsIgnoreCase("Assigned")) {
                c.setBackground(Color.ORANGE);
                c.setForeground(Color.BLACK);
            } else if(status.equalsIgnoreCase("In Progress")) {
                c.setBackground(new Color(173, 216, 230)); // light blue
                c.setForeground(Color.BLACK);
            } else if(status.equalsIgnoreCase("Completed")) {
                c.setBackground(Color.GREEN);
                c.setForeground(Color.BLACK);
            } else {
                c.setBackground(Color.WHITE);
                c.setForeground(Color.BLACK);
            }

            return c;
        }
    }

    public static void main(String[] args) {
        new ReportsPage();
    }
}
