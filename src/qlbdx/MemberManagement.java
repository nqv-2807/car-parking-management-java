package qlbdx;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Vector;

public class MemberManagement extends JFrame {
    private JTextField txtFullName, txtLicensePlate, txtPhone, txtMonths;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnAdd, btnEdit, btnDelete, btnSearch, btnRefresh, btnExit;
    private Connection conn;

    public MemberManagement() {
        setTitle("Quản Lý Thành Viên Bãi Đỗ Xe");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // Initialize database connection
        initDatabaseConnection();

        initComponents();
        setupLayout();
        setupListeners();
        loadMembers(); // Load data from database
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
        txtFullName = new JTextField(15);
        txtLicensePlate = new JTextField(15);
        txtPhone = new JTextField(15);
        txtMonths = new JTextField(15);

        btnAdd = new JButton("Thêm");
        btnEdit = new JButton("Sửa");
        btnDelete = new JButton("Xóa");
        btnSearch = new JButton("Tìm Kiếm");
        btnRefresh = new JButton("Làm Mới");
        btnExit = new JButton("Thoát");

        String[] columns = {"Mã Thành Viên", "Tên Chủ Xe", "SĐT", "Biển Số Xe", "Ngày Đăng Ký", "Ngày Hết Hạn"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setReorderingAllowed(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
    }

    private void setupLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JLabel titleLabel = new JLabel("Quản Lý Thành Viên Bãi Đỗ Xe");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 24));
        titlePanel.add(titleLabel);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel[] labels = {
            new JLabel("Họ Tên:"),
            new JLabel("Biển Số Xe:"),
            new JLabel("Số Điện Thoại:"),
            new JLabel("Số Tháng Đăng Ký:")
        };

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(labels[0], gbc);
        gbc.gridx = 1;
        formPanel.add(txtFullName, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(labels[1], gbc);
        gbc.gridx = 1;
        formPanel.add(txtLicensePlate, gbc);

        gbc.gridx = 2; gbc.gridy = 0;
        formPanel.add(labels[2], gbc);
        gbc.gridx = 3;
        formPanel.add(txtPhone, gbc);

        gbc.gridx = 2; gbc.gridy = 1;
        formPanel.add(labels[3], gbc);
        gbc.gridx = 3;
        formPanel.add(txtMonths, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnExit);

        JScrollPane tableScrollPane = new JScrollPane(table);
        tableScrollPane.setPreferredSize(new Dimension(750, 200));

        JPanel topSection = new JPanel(new BorderLayout());
        topSection.add(titlePanel, BorderLayout.NORTH);
        topSection.add(formPanel, BorderLayout.CENTER);
        topSection.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(topSection, BorderLayout.NORTH);
        mainPanel.add(tableScrollPane, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void setupListeners() {
        btnAdd.addActionListener(e -> addMember());
        btnEdit.addActionListener(e -> editMember());
        btnDelete.addActionListener(e -> deleteMember());
        btnSearch.addActionListener(e -> searchMember());
        btnRefresh.addActionListener(e -> resetForm());
        btnExit.addActionListener(e -> exitToMainMenu());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int selectedRow = table.getSelectedRow();
                txtFullName.setText(tableModel.getValueAt(selectedRow, 1).toString());
                txtPhone.setText(tableModel.getValueAt(selectedRow, 2).toString());
                txtLicensePlate.setText(tableModel.getValueAt(selectedRow, 3).toString());
                txtMonths.setText("");
            }
        });
    }

    private void exitToMainMenu() {
        try {
            // Close database connection
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
            // Open EmployeeMenuFrame
            EmployeeMenuFrame employeeMenu = new EmployeeMenuFrame();
            employeeMenu.setVisible(true);
            // Dispose current window
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi đóng kết nối cơ sở dữ liệu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadMembers() {
        tableModel.setRowCount(0); // Clear existing rows
        String query = "SELECT member_id, full_name, phone_number, license_plate, register_date, expire_date FROM members";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("member_id"));
                row.add(rs.getString("full_name"));
                row.add(rs.getString("phone_number"));
                row.add(rs.getString("license_plate"));
                row.add(rs.getString("register_date"));
                row.add(rs.getString("expire_date"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu thành viên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private double getMonthlyFee() {
        String query = "SELECT monthly_fee FROM settings WHERE id = 1";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getDouble("monthly_fee");
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy thông tin phí!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return 300000; // Fallback to default if not found
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi tải phí hiện tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return 300000; // Fallback to default on error
        }
    }

    private void addMember() {
        String fullName = txtFullName.getText().trim();
        String licensePlate = txtLicensePlate.getText().trim();
        String phone = txtPhone.getText().trim();
        String monthsStr = txtMonths.getText().trim();

        if (fullName.isEmpty() || licensePlate.isEmpty() || phone.isEmpty() || monthsStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ thông tin!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int months = Integer.parseInt(monthsStr);
            if (months <= 0) {
                JOptionPane.showMessageDialog(this, "Số tháng đăng ký phải lớn hơn 0!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String regDate = sdf.format(new Date());
            Date regDateObj = sdf.parse(regDate);
            regDateObj.setMonth(regDateObj.getMonth() + months);
            String expDate = sdf.format(regDateObj);

            String query = "INSERT INTO members (full_name, phone_number, license_plate, register_date, expire_date) VALUES (?, ?, ?, ?, ?)";
            int memberId = -1;
            try (PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, fullName);
                pstmt.setString(2, phone);
                pstmt.setString(3, licensePlate);
                pstmt.setString(4, regDate);
                pstmt.setString(5, expDate);
                pstmt.executeUpdate();

                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    memberId = rs.getInt(1);
                    Vector<String> row = new Vector<>();
                    row.add(String.valueOf(memberId)); // member_id
                    row.add(fullName);
                    row.add(phone);
                    row.add(licensePlate);
                    row.add(regDate);
                    row.add(expDate);
                    tableModel.addRow(row);
                }
            }

            JOptionPane.showMessageDialog(this, "Thêm thành viên thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            showMemberDetailsDialog(memberId, fullName, phone, licensePlate, regDate, expDate, months);
            resetForm();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi định dạng số tháng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException | java.text.ParseException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi thêm thành viên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showMemberDetailsDialog(int memberId, String fullName, String phone, String licensePlate, 
                                       String regDate, String expDate, int months) {
        JDialog dialog = new JDialog(this, "Thông Tin Thành Viên", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel detailsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;

        NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
        double monthlyRate = getMonthlyFee(); // Fetch from database
        double totalCost = months * monthlyRate;

        SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        String formattedRegDate = regDate;
        String formattedExpDate = expDate;
        try {
            formattedRegDate = displayFormat.format(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(regDate));
            formattedExpDate = displayFormat.format(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(expDate));
        } catch (java.text.ParseException e) {
            e.printStackTrace();
        }

        JLabel[] labels = {
            new JLabel("Mã Thành Viên:"),
            new JLabel("Họ Tên:"),
            new JLabel("Số Điện Thoại:"),
            new JLabel("Biển Số Xe:"),
            new JLabel("Ngày Đăng Ký:"),
            new JLabel("Ngày Hết Hạn:"),
            new JLabel("Số Tháng Đăng Ký:"),
            new JLabel("Tổng Số Tiền:")
        };

        String[] values = {
            String.valueOf(memberId),
            fullName,
            phone,
            licensePlate,
            formattedRegDate,
            formattedExpDate,
            String.valueOf(months),
            currencyFormat.format(totalCost) + " VND"
        };

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i;
            labels[i].setFont(new Font("Arial", Font.BOLD, 14));
            detailsPanel.add(labels[i], gbc);

            gbc.gridx = 1;
            JLabel valueLabel = new JLabel(values[i]);
            valueLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            detailsPanel.add(valueLabel, gbc);
        }

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton closeButton = new JButton("Đóng");
        closeButton.setFont(new Font("Arial", Font.PLAIN, 14));
        closeButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(closeButton);

        dialog.add(detailsPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void editMember() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn thành viên để sửa!", "Không có lựa chọn", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String fullName = txtFullName.getText().trim();
        String phone = txtPhone.getText().trim();
        String licensePlate = txtLicensePlate.getText().trim();
        String monthsStr = txtMonths.getText().trim();
        String memberId = tableModel.getValueAt(selectedRow, 0).toString();

        if (fullName.isEmpty() || phone.isEmpty() || licensePlate.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ thông tin!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String query = "UPDATE members SET full_name = ?, phone_number = ?, license_plate = ?";
            if (!monthsStr.isEmpty()) {
                query += ", expire_date = DATE_ADD(register_date, INTERVAL ? MONTH)";
            }
            query += " WHERE member_id = ?";

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, fullName);
                pstmt.setString(2, phone);
                pstmt.setString(3, licensePlate);
                if (!monthsStr.isEmpty()) {
                    pstmt.setInt(4, Integer.parseInt(monthsStr));
                    pstmt.setString(5, memberId);
                } else {
                    pstmt.setString(4, memberId);
                }
                pstmt.executeUpdate();

                tableModel.setValueAt(fullName, selectedRow, 1);
                tableModel.setValueAt(phone, selectedRow, 2);
                tableModel.setValueAt(licensePlate, selectedRow, 3);

                if (!monthsStr.isEmpty()) {
                    String expDateQuery = "SELECT expire_date FROM members WHERE member_id = ?";
                    try (PreparedStatement expStmt = conn.prepareStatement(expDateQuery)) {
                        expStmt.setString(1, memberId);
                        ResultSet rs = expStmt.executeQuery();
                        if (rs.next()) {
                            tableModel.setValueAt(rs.getString("expire_date"), selectedRow, 5);
                        }
                    }
                }

                JOptionPane.showMessageDialog(this, "Sửa thành viên thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật thành viên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi định dạng số tháng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteMember() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn thành viên để xóa!", "Không có lựa chọn", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String memberId = tableModel.getValueAt(selectedRow, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa thành viên này?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String query = "DELETE FROM members WHERE member_id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                    pstmt.setString(1, memberId);
                    pstmt.executeUpdate();
                    tableModel.removeRow(selectedRow);
                    JOptionPane.showMessageDialog(this, "Xóa thành viên thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi xóa thành viên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchMember() {
        String searchName = txtFullName.getText().trim().toLowerCase();
        String searchLicensePlate = txtLicensePlate.getText().trim().toLowerCase();
        String searchPhone = txtPhone.getText().trim().toLowerCase();

        String query = "SELECT member_id, full_name, phone_number, license_plate, register_date, expire_date FROM members WHERE 1=1";
        if (!searchName.isEmpty()) {
            query += " AND LOWER(full_name) LIKE ?";
        }
        if (!searchLicensePlate.isEmpty()) {
            query += " AND LOWER(license_plate) LIKE ?";
        }
        if (!searchPhone.isEmpty()) {
            query += " AND LOWER(phone_number) LIKE ?";
        }

        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            int paramIndex = 1;
            if (!searchName.isEmpty()) {
                pstmt.setString(paramIndex++, "%" + searchName + "%");
            }
            if (!searchLicensePlate.isEmpty()) {
                pstmt.setString(paramIndex++, "%" + searchLicensePlate + "%");
            }
            if (!searchPhone.isEmpty()) {
                pstmt.setString(paramIndex++, "%" + searchPhone + "%");
            }

            ResultSet rs = pstmt.executeQuery();
            tableModel.setRowCount(0); // Clear table
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("member_id"));
                row.add(rs.getString("full_name"));
                row.add(rs.getString("phone_number"));
                row.add(rs.getString("license_plate"));
                row.add(rs.getString("register_date"));
                row.add(rs.getString("expire_date"));
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi tìm kiếm thành viên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm() {
        txtFullName.setText("");
        txtLicensePlate.setText("");
        txtPhone.setText("");
        txtMonths.setText("");
        loadMembers(); // Reload all members
        table.clearSelection();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new MemberManagement().setVisible(true);
        });
    }
}
