package qlbdx;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;

public class FeeManagement extends JFrame {
    private JLabel lblCurrentDailyFee, lblCurrentMonthlyFee;
    private JTextField txtNewDailyFee, txtNewMonthlyFee;
    private JButton btnUpdate, btnRefresh, btnExit;
    private Connection conn;

    public FeeManagement() {
        setTitle("Cập Nhật Phí");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);

        initDatabaseConnection();
        initComponents();
        setupLayout();
        setupListeners();
        loadCurrentFees();
    }

    private void initDatabaseConnection() {
        try {
            String url = "jdbc:mysql://localhost:3306/doanqlbdx1";
            String username = "root";
            String password = System.getenv().getOrDefault("DB_PASSWORD", "YOUR_MYSQL_PASSWORD");
            conn = DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Không thể kết nối cơ sở dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void initComponents() {
        lblCurrentDailyFee = new JLabel("Phí ngày hiện tại: Đang tải...");
        lblCurrentDailyFee.setFont(new Font("Arial", Font.BOLD, 16));
        lblCurrentMonthlyFee = new JLabel("Phí tháng hiện tại: Đang tải...");
        lblCurrentMonthlyFee.setFont(new Font("Arial", Font.BOLD, 16));

        txtNewDailyFee = new JTextField(15);
        txtNewMonthlyFee = new JTextField(15);

        btnUpdate = new JButton("Cập Nhật");
        btnRefresh = new JButton("Làm Mới");
        btnExit = new JButton("Thoát");
    }

    private void setupLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JLabel titleLabel = new JLabel("Cập Nhật Phí");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 24));
        titlePanel.add(titleLabel);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(lblCurrentDailyFee, gbc);
        gbc.gridx = 1;
        formPanel.add(new JLabel());

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Phí ngày mới (VND):"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtNewDailyFee, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(lblCurrentMonthlyFee, gbc);
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Phí tháng mới (VND):"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtNewMonthlyFee, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnExit);

        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void setupListeners() {
        btnUpdate.addActionListener(e -> updateFees());
        btnRefresh.addActionListener(e -> loadCurrentFees());
        btnExit.addActionListener(e -> {
            ManagerMenuFrame managerMenu = new ManagerMenuFrame();
            managerMenu.setVisible(true);
            dispose();
        });
    }

    private void loadCurrentFees() {
        String query = "SELECT daily_fee, monthly_fee FROM settings WHERE id = 1";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                double dailyFee = rs.getDouble("daily_fee");
                double monthlyFee = rs.getDouble("monthly_fee");
                NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
                lblCurrentDailyFee.setText("Phí ngày hiện tại: " + currencyFormat.format(dailyFee) + " VND");
                lblCurrentMonthlyFee.setText("Phí tháng hiện tại: " + currencyFormat.format(monthlyFee) + " VND");
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy thông tin phí! Vui lòng kiểm tra bảng settings.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi tải phí: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateFees() {
        String newDailyFeeStr = txtNewDailyFee.getText().trim();
        String newMonthlyFeeStr = txtNewMonthlyFee.getText().trim();

        if (newDailyFeeStr.isEmpty() && newMonthlyFeeStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập ít nhất một phí mới!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean updateDaily = !newDailyFeeStr.isEmpty();
        boolean updateMonthly = !newMonthlyFeeStr.isEmpty();
        double newDailyFee = 0;
        double newMonthlyFee = 0;

        try {
            if (updateDaily) {
                newDailyFee = Double.parseDouble(newDailyFeeStr);
                if (newDailyFee <= 0) {
                    JOptionPane.showMessageDialog(this, "Phí ngày phải lớn hơn 0!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (newDailyFee > 1_000_000) {
                    JOptionPane.showMessageDialog(this, "Phí ngày quá lớn, vui lòng kiểm tra!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            if (updateMonthly) {
                newMonthlyFee = Double.parseDouble(newMonthlyFeeStr);
                if (newMonthlyFee <= 0) {
                    JOptionPane.showMessageDialog(this, "Phí tháng phải lớn hơn 0!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (newMonthlyFee > 10_000_000) {
                    JOptionPane.showMessageDialog(this, "Phí tháng quá lớn, vui lòng kiểm tra!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            String query;
            int rowsAffected = 0;

            if (updateDaily && updateMonthly) {
                query = "UPDATE settings SET daily_fee = ?, monthly_fee = ? WHERE id = 1";
                try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                    pstmt.setDouble(1, newDailyFee);
                    pstmt.setDouble(2, newMonthlyFee);
                    rowsAffected = pstmt.executeUpdate();
                }
            } else if (updateDaily) {
                query = "UPDATE settings SET daily_fee = ? WHERE id = 1";
                try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                    pstmt.setDouble(1, newDailyFee);
                    rowsAffected = pstmt.executeUpdate();
                }
            } else if (updateMonthly) {
                query = "UPDATE settings SET monthly_fee = ? WHERE id = 1";
                try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                    pstmt.setDouble(1, newMonthlyFee);
                    rowsAffected = pstmt.executeUpdate();
                }
            }

            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Cập nhật phí thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                loadCurrentFees();
                txtNewDailyFee.setText("");
                txtNewMonthlyFee.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy bản ghi (id = 1) trong bảng settings!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Phí phải là số hợp lệ (ví dụ: 15000 hoặc 300000)!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi cơ sở dữ liệu: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new FeeManagement().setVisible(true);
        });
    }
}
