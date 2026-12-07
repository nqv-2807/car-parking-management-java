/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package qlbdx;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

// Class lưu trữ thông tin người dùng
class UserData {
    private static Map<String, String> adminUsers = new HashMap<>();
    static final String DB_URL = "jdbc:mysql://localhost:3306/doanqlbdx1";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", "YOUR_MYSQL_PASSWORD");

    static {
        adminUsers.put("admin", "admin123");
    }

    public static boolean validateAdmin(String username, String password) {
        return adminUsers.containsKey(username) && adminUsers.get(username).equals(password);
    }

    public static boolean validateEmployee(String empId, String password) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement("SELECT EMP_PASSWORD FROM EMPLOYEE WHERE EMP_ID = ?")) {
            stmt.setString(1, empId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("EMP_PASSWORD").equals(password);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi kết nối cơ sở dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    public static boolean employeeExists(String empId) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM EMPLOYEE WHERE EMP_ID = ?")) {
            stmt.setString(1, empId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean resetEmployeePassword(String empId, String newPassword) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement("UPDATE EMPLOYEE SET EMP_PASSWORD = ? WHERE EMP_ID = ?")) {
            stmt.setString(1, newPassword);
            stmt.setString(2, empId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean resetAdminPassword(String username, String newPassword) {
        if (adminUsers.containsKey(username)) {
            adminUsers.put(username, newPassword);
            return true;
        }
        return false;
    }
}

// Class giao diện đăng nhập
class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        setTitle("Đăng nhập");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 250);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(new JLabel("Tên đăng nhập/ID:"), gbc);

        gbc.gridx = 1;
        usernameField = new JTextField(20);
        usernameField.setPreferredSize(new Dimension(250, 30));
        mainPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(new JLabel("Mật khẩu:"), gbc);

        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        passwordField.setPreferredSize(new Dimension(250, 30));
        mainPanel.add(passwordField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton loginButton = new JButton("Đăng nhập");
        JButton forgotPasswordButton = new JButton("Quên mật khẩu");

        Font buttonFont = new Font("Arial", Font.PLAIN, 14);
        loginButton.setFont(buttonFont);
        forgotPasswordButton.setFont(buttonFont);

        buttonPanel.add(loginButton);
        buttonPanel.add(forgotPasswordButton);

        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        loginButton.addActionListener(e -> performLogin());
        forgotPasswordButton.addActionListener(e -> openForgotPasswordFrame());
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ thông tin!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (UserData.validateAdmin(username, password)) {
            JOptionPane.showMessageDialog(this, "Đăng nhập thành công (Quản lý)!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new ManagerMenuFrame().setVisible(true);
        } else if (UserData.validateEmployee(username, password)) {
            JOptionPane.showMessageDialog(this, "Đăng nhập thành công (Nhân viên)!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new EmployeeMenuFrame().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Tên đăng nhập/ID hoặc mật khẩu không đúng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openForgotPasswordFrame() {
        new ForgotPasswordFrame().setVisible(true);
    }
}

// Class giao diện menu cho nhân viên
class EmployeeMenuFrame extends JFrame {
    public EmployeeMenuFrame() {
        setTitle("Hệ thống quản lý bãi đỗ xe - Nhân viên");
        setSize(500, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel headerLabel = new JLabel("Chức năng nhân viên", SwingConstants.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 20));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(headerLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 20, 20));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JButton manageCarsButton = new JButton("Quản lý ô tô");
        JButton manageMembersButton = new JButton("Quản lý thành viên");
        JButton paymentBillButton = new JButton("Hóa đơn thanh toán");
        JButton logoutButton = new JButton("Đăng xuất");

        Font buttonFont = new Font("Arial", Font.PLAIN, 16);
        JButton[] buttons = {manageCarsButton, manageMembersButton, paymentBillButton, logoutButton};
        for (JButton btn : buttons) {
            btn.setFont(buttonFont);
            btn.setFocusPainted(false);
        }

        buttonPanel.add(manageCarsButton);
        buttonPanel.add(manageMembersButton);
        buttonPanel.add(paymentBillButton);
        buttonPanel.add(logoutButton);

        add(buttonPanel, BorderLayout.CENTER);

        manageCarsButton.addActionListener(e -> {new ParkingSystemGUI().setVisible(true);dispose();});
        manageMembersButton.addActionListener(e -> {new MemberManagement().setVisible(true);dispose();});
        paymentBillButton.addActionListener(e -> {new HoaDonThanhToan().setVisible(true);dispose();});
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
    }
}

// Class giao diện menu cho quản lý
class ManagerMenuFrame extends JFrame {
    public ManagerMenuFrame() {
        setTitle("Hệ thống quản lý bãi đỗ xe - Quản lý");
        setSize(500, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel headerLabel = new JLabel("Chức năng quản lý", SwingConstants.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 20));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(headerLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 20, 20));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JButton manageEmployeesButton = new JButton("Quản lý nhân viên");
        JButton updateFeeButton = new JButton("Cập nhật phí");
        JButton revenueStatsButton = new JButton("Thống kê doanh thu");
        JButton logoutButton = new JButton("Đăng xuất");

        Font buttonFont = new Font("Arial", Font.PLAIN, 16);
        JButton[] buttons = {manageEmployeesButton, updateFeeButton, revenueStatsButton, logoutButton};
        for (JButton btn : buttons) {
            btn.setFont(buttonFont);
            btn.setFocusPainted(false);
        }

        buttonPanel.add(manageEmployeesButton);
        buttonPanel.add(updateFeeButton);
        buttonPanel.add(revenueStatsButton);
        buttonPanel.add(logoutButton);

        add(buttonPanel, BorderLayout.CENTER);

        manageEmployeesButton.addActionListener(e -> {new quanlynhanvien().setVisible(true);dispose();});
        updateFeeButton.addActionListener(e -> {new FeeManagement().setVisible(true);dispose();});
        revenueStatsButton.addActionListener(e -> {new RevenueStatistics().setVisible(true);dispose();});
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
    }
}

// Class giao diện quên mật khẩu
class ForgotPasswordFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmNewPasswordField;

    public ForgotPasswordFrame() {
        setTitle("Quên mật khẩu");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel headerLabel = new JLabel("Đặt lại mật khẩu", SwingConstants.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(headerLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(new JLabel("Tên đăng nhập/ID:"), gbc);

        gbc.gridx = 1;
        usernameField = new JTextField(20);
        usernameField.setPreferredSize(new Dimension(250, 30));
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(new JLabel("Mật khẩu mới:"), gbc);

        gbc.gridx = 1;
        newPasswordField = new JPasswordField(20);
        newPasswordField.setPreferredSize(new Dimension(250, 30));
        newPasswordField.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(newPasswordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(new JLabel("Xác nhận mật khẩu:"), gbc);

        gbc.gridx = 1;
        confirmNewPasswordField = new JPasswordField(20);
        confirmNewPasswordField.setPreferredSize(new Dimension(250, 30));
        confirmNewPasswordField.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(confirmNewPasswordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        JLabel requirementsLabel = new JLabel("Mật khẩu phải có ít nhất 6 ký tự", SwingConstants.CENTER);
        requirementsLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        requirementsLabel.setForeground(Color.GRAY);
        mainPanel.add(requirementsLabel, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton resetButton = new JButton("Đặt lại mật khẩu");
        JButton cancelButton = new JButton("Hủy");

        Font buttonFont = new Font("Arial", Font.PLAIN, 14);
        resetButton.setFont(buttonFont);
        cancelButton.setFont(buttonFont);
        resetButton.setBackground(new Color(60, 179, 113));
        resetButton.setForeground(Color.WHITE);
        cancelButton.setBackground(new Color(220, 20, 60));
        cancelButton.setForeground(Color.WHITE);

        buttonPanel.add(resetButton);
        buttonPanel.add(cancelButton);

        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        resetButton.addActionListener(e -> performPasswordReset());
        cancelButton.addActionListener(e -> dispose());
    }

    private void performPasswordReset() {
        String username = usernameField.getText().trim();
        String newPassword = new String(newPasswordField.getPassword());
        String confirmNewPassword = new String(confirmNewPasswordField.getPassword());

        if (username.isEmpty() || newPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ thông tin!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (newPassword.length() < 6) {
            JOptionPane.showMessageDialog(this, "Mật khẩu mới phải có ít nhất 6 ký tự!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!newPassword.equals(confirmNewPassword)) {
            JOptionPane.showMessageDialog(this, "Mật khẩu xác nhận không khớp!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean success;
        if (username.equals("admin")) {
            success = UserData.resetAdminPassword(username, newPassword);
        } else {
            if (!UserData.employeeExists(username)) {
                JOptionPane.showMessageDialog(this, "Tên đăng nhập/ID không tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            success = UserData.resetEmployeePassword(username, newPassword);
        }

        if (success) {
            JOptionPane.showMessageDialog(this, "Đặt lại mật khẩu thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Lỗi khi đặt lại mật khẩu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// Main class để chạy ứng dụng
public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}   
