package qlbdx;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.*;

public class RevenueStatistics extends JFrame {
    private JComboBox<Integer> yearComboBox;
    private JTable statsTable;
    private DefaultTableModel tableModel;
    private JButton btnRefresh, btnExit;
    private Connection conn;
    private NumberFormat currencyFormat;

    public RevenueStatistics() {
        setTitle("Thống Kê Doanh Thu");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        // Initialize database connection
        initDatabaseConnection();

        // Initialize currency formatter
        currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));

        initComponents();
        setupLayout();
        setupListeners();
        loadYears();
        loadStatistics();
    }

    private void initDatabaseConnection() {
        try {
            String url = "jdbc:mysql://localhost:3306/doanqlbdx1";
            String username = "root";
            String password = System.getenv().getOrDefault("DB_PASSWORD", "YOUR_MYSQL_PASSWORD");
            conn = DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Không thể kết nối cơ sở dữ liệu: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void initComponents() {
        yearComboBox = new JComboBox<>();
        yearComboBox.setPreferredSize(new Dimension(100, 30));

        String[] columns = {
            "Tháng/Năm", "Số Vé Ngày", "Doanh Thu Vé Ngày (VND)",
            "Số Vé Tháng", "Doanh Thu Vé Tháng (VND)", "Tổng Doanh Thu (VND)"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        statsTable = new JTable(tableModel);
        statsTable.setRowHeight(25);
        statsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        statsTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        btnRefresh = new JButton("Làm Mới");
        btnExit = new JButton("Thoát");
    }

    private void setupLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JLabel titleLabel = new JLabel("Thống Kê Doanh Thu");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 24));
        titlePanel.add(titleLabel);

        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Chọn năm:"));
        filterPanel.add(yearComboBox);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnExit);

        // Table
        JScrollPane tableScrollPane = new JScrollPane(statsTable);

        // Top section
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(titlePanel, BorderLayout.NORTH);
        topPanel.add(filterPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(tableScrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void setupListeners() {
        yearComboBox.addActionListener(e -> loadStatistics());
        btnRefresh.addActionListener(e -> loadStatistics());
        btnExit.addActionListener(e -> {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            setVisible(false); // Hide current frame
            new ManagerMenuFrame().setVisible(true); // Show ManagerMenuFrame
        });
    }

    private void loadYears() {
        String query = "SELECT DISTINCT YEAR(exit_time) AS year FROM payments WHERE exit_time IS NOT NULL " +
                      "UNION " +
                      "SELECT DISTINCT YEAR(register_date) AS year FROM members WHERE register_date IS NOT NULL " +
                      "ORDER BY year DESC";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            boolean hasYears = false;
            while (rs.next()) {
                yearComboBox.addItem(rs.getInt("year"));
                hasYears = true;
            }
            if (!hasYears) {
                int currentYear = Calendar.getInstance().get(Calendar.YEAR);
                yearComboBox.addItem(currentYear);
            }
            yearComboBox.setSelectedIndex(0); // Select the most recent year
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi tải danh sách năm: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadStatistics() {
        Integer selectedYear = (Integer) yearComboBox.getSelectedItem();
        if (selectedYear == null) return;

        tableModel.setRowCount(0); // Clear table

        // Get monthly_fee from settings
        double monthlyFee = 300000.00; // Default
        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT monthly_fee FROM settings WHERE id = 1");
            if (rs.next()) {
                monthlyFee = rs.getDouble("monthly_fee");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Daily tickets: Non-members
        String dailyQuery = "SELECT YEAR(p.exit_time) AS year, MONTH(p.exit_time) AS month, " +
                          "COUNT(*) AS ticket_count, SUM(p.amount_paid) AS revenue " +
                          "FROM payments p " +
                          "JOIN tickets t ON p.ticket_ref = t.id " +
                          "LEFT JOIN members m ON UPPER(TRIM(t.license_plate)) = UPPER(TRIM(m.license_plate)) " +
                          "AND m.expire_date >= p.exit_time " +
                          "WHERE YEAR(p.exit_time) = ? AND m.member_id IS NULL " +
                          "GROUP BY YEAR(p.exit_time), MONTH(p.exit_time)";
        // Monthly tickets: Members
        String monthlyQuery = "SELECT YEAR(register_date) AS year, MONTH(register_date) AS month, " +
                            "COUNT(*) AS member_count, " +
                            "SUM(TIMESTAMPDIFF(MONTH, register_date, expire_date) + 1) * ? AS revenue " +
                            "FROM members " +
                            "WHERE YEAR(register_date) = ? " +
                            "GROUP BY YEAR(register_date), MONTH(register_date)";

        try (PreparedStatement dailyStmt = conn.prepareStatement(dailyQuery);
             PreparedStatement monthlyStmt = conn.prepareStatement(monthlyQuery)) {

            // Daily tickets
            dailyStmt.setInt(1, selectedYear);
            ResultSet dailyRs = dailyStmt.executeQuery();
            Map<Integer, DailyRecord> dailyMap = new HashMap<>();
            while (dailyRs.next()) {
                int month = dailyRs.getInt("month");
                dailyMap.put(month, new DailyRecord(dailyRs.getInt("ticket_count"), dailyRs.getDouble("revenue")));
            }

            // Monthly tickets
            monthlyStmt.setDouble(1, monthlyFee);
            monthlyStmt.setInt(2, selectedYear);
            ResultSet monthlyRs = monthlyStmt.executeQuery();
            Map<Integer, MonthlyRecord> monthlyMap = new HashMap<>();
            while (monthlyRs.next()) {
                int month = monthlyRs.getInt("month");
                monthlyMap.put(month, new MonthlyRecord(monthlyRs.getInt("member_count"), monthlyRs.getDouble("revenue")));
            }

            // Combine and display
            for (int month = 1; month <= 12; month++) {
                DailyRecord daily = dailyMap.getOrDefault(month, new DailyRecord(0, 0.0));
                MonthlyRecord monthly = monthlyMap.getOrDefault(month, new MonthlyRecord(0, 0.0));
                double totalRevenue = daily.revenue + monthly.revenue;
                Vector<Object> row = new Vector<>();
                row.add(String.format("%02d/%d", month, selectedYear));
                row.add(daily.count);
                row.add(currencyFormat.format(daily.revenue));
                row.add(monthly.count);
                row.add(currencyFormat.format(monthly.revenue));
                row.add(currencyFormat.format(totalRevenue));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi tải thống kê: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class DailyRecord {
        int count;
        double revenue;

        DailyRecord(int count, double revenue) {
            this.count = count;
            this.revenue = revenue;
        }
    }

    private static class MonthlyRecord {
        int count;
        double revenue;

        MonthlyRecord(int count, double revenue) {
            this.count = count;
            this.revenue = revenue;
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new RevenueStatistics().setVisible(true);
        });
    }
}
