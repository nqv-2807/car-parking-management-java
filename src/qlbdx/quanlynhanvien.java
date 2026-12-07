package qlbdx;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.math.BigDecimal;
import java.util.Vector;

public class quanlynhanvien extends JFrame {
    private JTextField txtEmployeeID, txtPersonalInfo, txtShift, txtSalary, txtPhone, txtPassword;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnAdd, btnEdit, btnDelete, btnSearch, btnRefresh, btnExit;
    private Connection conn;
    private int selectedRow = -1;

    public quanlynhanvien() {
        setTitle("Quản Lý Nhân Viên Bãi Đỗ Xe");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        initDatabaseConnection();
        initComponents();
        setupLayout();
        setupListeners();
        loadEmployees();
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
        txtEmployeeID = new JTextField(15);
        txtPersonalInfo = new JTextField(15);
        txtPhone = new JTextField(15);
        txtShift = new JTextField(15);
        txtSalary = new JTextField(15);
        txtPassword = new JTextField(15);

        btnAdd = new JButton("Thêm");
        btnEdit = new JButton("Sửa");
        btnDelete = new JButton("Xóa");
        btnSearch = new JButton("Tìm Kiếm");
        btnRefresh = new JButton("Làm Mới");
        btnExit = new JButton("Thoát");

        String[] columns = {"Mã Nhân Viên", "Tên Nhân Viên", "Số Điện Thoại", "Ca Làm Việc", "Lương", "Mật Khẩu"};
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
        JLabel titleLabel = new JLabel("Quản Lý Nhân Viên Bãi Đỗ Xe");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 24));
        titlePanel.add(titleLabel);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel[] labels = {
            new JLabel("Mã Nhân Viên:"),
            new JLabel("Tên Nhân Viên:"),
            new JLabel("Số Điện Thoại:"),
            new JLabel("Ca Làm Việc:"),
            new JLabel("Lương:"),
            new JLabel("Mật Khẩu:")
        };

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(labels[0], gbc);
        gbc.gridx = 1;
        formPanel.add(txtEmployeeID, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(labels[1], gbc);
        gbc.gridx = 1;
        formPanel.add(txtPersonalInfo, gbc);

        gbc.gridx = 2; gbc.gridy = 0;
        formPanel.add(labels[2], gbc);
        gbc.gridx = 3;
        formPanel.add(txtPhone, gbc);

        gbc.gridx = 2; gbc.gridy = 1;
        formPanel.add(labels[3], gbc);
        gbc.gridx = 3;
        formPanel.add(txtShift, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(labels[4], gbc);
        gbc.gridx = 1;
        formPanel.add(txtSalary, gbc);

        gbc.gridx = 2; gbc.gridy = 2;
        formPanel.add(labels[5], gbc);
        gbc.gridx = 3;
        formPanel.add(txtPassword, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnExit);

        JPanel topSection = new JPanel(new BorderLayout());
        topSection.add(titlePanel, BorderLayout.NORTH);
        topSection.add(formPanel, BorderLayout.CENTER);
        topSection.add(buttonPanel, BorderLayout.SOUTH);

        JScrollPane tableScrollPane = new JScrollPane(table);
        tableScrollPane.setPreferredSize(new Dimension(750, 200));

        mainPanel.add(topSection, BorderLayout.NORTH);
        mainPanel.add(tableScrollPane, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void setupListeners() {
        btnAdd.addActionListener(e -> addEmployee());
        btnEdit.addActionListener(e -> editEmployee());
        btnDelete.addActionListener(e -> deleteEmployee());
        btnSearch.addActionListener(e -> searchEmployee());
        btnRefresh.addActionListener(e -> refreshTable());
        btnExit.addActionListener(e -> exitToManagerMenu());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    loadEmployeeToFields(selectedRow);
                }
            }
        });
    }

    private void exitToManagerMenu() {
        dispose();
        new ManagerMenuFrame().setVisible(true);
    }

    private void loadEmployees() {
        tableModel.setRowCount(0);
        String query = "SELECT EMP_ID, EMP_NAME, EMP_PHONE, EMP_SHIFT, EMP_SALARY, EMP_PASSWORD FROM EMPLOYEE";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("EMP_ID"));
                row.add(rs.getString("EMP_NAME"));
                row.add(rs.getString("EMP_PHONE"));
                row.add(rs.getString("EMP_SHIFT"));
                row.add(rs.getBigDecimal("EMP_SALARY").toString());
                row.add(rs.getString("EMP_PASSWORD"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu nhân viên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addEmployee() {
        if (validateFields()) {
            try {
                String employeeID = txtEmployeeID.getText().trim();
                String personalInfo = txtPersonalInfo.getText().trim();
                String phone = txtPhone.getText().trim();
                String shift = txtShift.getText().trim();
                BigDecimal salary = new BigDecimal(txtSalary.getText().trim());
                String password = txtPassword.getText().trim();

                String query = "INSERT INTO EMPLOYEE (EMP_ID, EMP_NAME, EMP_PHONE, EMP_SHIFT, EMP_SALARY, EMP_PASSWORD) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                    pstmt.setString(1, employeeID);
                    pstmt.setString(2, personalInfo);
                    pstmt.setString(3, phone);
                    pstmt.setString(4, shift);
                    pstmt.setBigDecimal(5, salary);
                    pstmt.setString(6, password);
                    pstmt.executeUpdate();

                    Vector<String> row = new Vector<>();
                    row.add(employeeID);
                    row.add(personalInfo);
                    row.add(phone);
                    row.add(shift);
                    row.add(salary.toString());
                    row.add(password);
                    tableModel.addRow(row);

                    JOptionPane.showMessageDialog(this, "Thêm nhân viên thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    clearFields();
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi thêm nhân viên! Có thể mã nhân viên đã tồn tại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Lương phải là số hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editEmployee() {
        if (selectedRow >= 0) {
            if (validateFields()) {
                try {
                    String employeeID = txtEmployeeID.getText().trim();
                    String personalInfo = txtPersonalInfo.getText().trim();
                    String phone = txtPhone.getText().trim();
                    String shift = txtShift.getText().trim();
                    BigDecimal salary = new BigDecimal(txtSalary.getText().trim());
                    String password = txtPassword.getText().trim();
                    String oldEmployeeID = (String) tableModel.getValueAt(selectedRow, 0);

                    String query = "UPDATE EMPLOYEE SET EMP_ID = ?, EMP_NAME = ?, EMP_PHONE = ?, EMP_SHIFT = ?, EMP_SALARY = ?, EMP_PASSWORD = ? WHERE EMP_ID = ?";
                    try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                        pstmt.setString(1, employeeID);
                        pstmt.setString(2, personalInfo);
                        pstmt.setString(3, phone);
                        pstmt.setString(4, shift);
                        pstmt.setBigDecimal(5, salary);
                        pstmt.setString(6, password);
                        pstmt.setString(7, oldEmployeeID);
                        pstmt.executeUpdate();

                        tableModel.setValueAt(employeeID, selectedRow, 0);
                        tableModel.setValueAt(personalInfo, selectedRow, 1);
                        tableModel.setValueAt(phone, selectedRow, 2);
                        tableModel.setValueAt(shift, selectedRow, 3);
                        tableModel.setValueAt(salary.toString(), selectedRow, 4);
                        tableModel.setValueAt(password, selectedRow, 5);

                        JOptionPane.showMessageDialog(this, "Cập nhật nhân viên thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                        clearFields();
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật nhân viên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Lương phải là số hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên để sửa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void deleteEmployee() {
        if (selectedRow >= 0) {
            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xóa nhân viên này?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    String employeeID = (String) tableModel.getValueAt(selectedRow, 0);
                    String query = "DELETE FROM EMPLOYEE WHERE EMP_ID = ?";
                    try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                        pstmt.setString(1, employeeID);
                        pstmt.executeUpdate();
                        tableModel.removeRow(selectedRow);
                        clearFields();
                        selectedRow = -1;
                        JOptionPane.showMessageDialog(this, "Xóa nhân viên thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Lỗi khi xóa nhân viên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên để xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void searchEmployee() {
        String keyword = JOptionPane.showInputDialog(this, "Nhập mã nhân viên hoặc tên nhân viên:");
        if (keyword != null && !keyword.trim().isEmpty()) {
            keyword = keyword.toLowerCase().trim();
            String query = "SELECT EMP_ID, EMP_NAME, EMP_PHONE, EMP_SHIFT, EMP_SALARY, EMP_PASSWORD FROM EMPLOYEE WHERE LOWER(EMP_ID) LIKE ? OR LOWER(EMP_NAME) LIKE ?";
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, "%" + keyword + "%");
                pstmt.setString(2, "%" + keyword + "%");
                ResultSet rs = pstmt.executeQuery();
                tableModel.setRowCount(0);
                boolean found = false;
                while (rs.next()) {
                    Vector<String> row = new Vector<>();
                    row.add(rs.getString("EMP_ID"));
                    row.add(rs.getString("EMP_NAME"));
                    row.add(rs.getString("EMP_PHONE"));
                    row.add(rs.getString("EMP_SHIFT"));
                    row.add(rs.getBigDecimal("EMP_SALARY").toString());
                    row.add(rs.getString("EMP_PASSWORD"));
                    tableModel.addRow(row);
                    found = true;
                }
                if (!found) {
                    JOptionPane.showMessageDialog(this, "Không tìm thấy nhân viên nào!", "Kết quả tìm kiếm", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi tìm kiếm nhân viên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void refreshTable() {
        clearFields();
        loadEmployees();
    }

    private boolean validateFields() {
        if (txtEmployeeID.getText().trim().isEmpty() ||
            txtPersonalInfo.getText().trim().isEmpty() ||
            txtPhone.getText().trim().isEmpty() ||
            txtShift.getText().trim().isEmpty() ||
            txtSalary.getText().trim().isEmpty() ||
            txtPassword.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng điền đầy đủ thông tin!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private void clearFields() {
        txtEmployeeID.setText("");
        txtPersonalInfo.setText("");
        txtPhone.setText("");
        txtShift.setText("");
        txtSalary.setText("");
        txtPassword.setText("");
        selectedRow = -1;
        table.clearSelection();
    }

    private void loadEmployeeToFields(int rowIndex) {
        if (rowIndex >= 0) {
            txtEmployeeID.setText((String) tableModel.getValueAt(rowIndex, 0));
            txtPersonalInfo.setText((String) tableModel.getValueAt(rowIndex, 1));
            txtPhone.setText((String) tableModel.getValueAt(rowIndex, 2));
            txtShift.setText((String) tableModel.getValueAt(rowIndex, 3));
            txtSalary.setText((String) tableModel.getValueAt(rowIndex, 4));
            txtPassword.setText((String) tableModel.getValueAt(rowIndex, 5));
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new quanlynhanvien().setVisible(true);
        });
    }
}
