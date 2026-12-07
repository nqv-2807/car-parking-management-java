package qlbdx;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.math.BigDecimal;

public class ParkingSystemGUI extends JFrame {
    // Components for the form section
    private JTextField cardIdField, ownerNameField, licensePlateField, phoneField, entryDateField, daysStayedField;
    private JComboBox<String> ticketTypeCombo;
    private JButton resetButton, addButton, deleteButton, editButton, paymentButton, exitButton, searchButton;
    private JTable vehicleTable;
    private DefaultTableModel tableModel;
    private Connection connection;

    // Constructor
    public ParkingSystemGUI() {
        setTitle("Nhật Ký Quản Lý Ô Tô");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        initComponents();
        setupLayout();
        setupListeners();
        connectToDatabase();
        loadDataFromDatabase();
        setEntryDateToCurrent();
    }

    private void initComponents() {
        cardIdField = new JTextField(15);
        cardIdField.setEditable(false);
        ownerNameField = new JTextField(15);
        licensePlateField = new JTextField(15);
        phoneField = new JTextField(15);
        entryDateField = new JTextField(15);
        entryDateField.setEditable(false);
        daysStayedField = new JTextField(15);
        daysStayedField.setEditable(false);

        ticketTypeCombo = new JComboBox<>(new String[]{"Vé ngày", "Vé tháng"});

        resetButton = new JButton("Làm mới");
        addButton = new JButton("Thêm");
        deleteButton = new JButton("Xóa");
        editButton = new JButton("Sửa");
        paymentButton = new JButton("Thanh Toán");
        exitButton = new JButton("Thoát");
        searchButton = new JButton("Tìm kiếm");

        String[] columnNames = {"Mã thẻ", "Tên chủ xe", "SĐT", "Biển Số Xe", "Ngày vào", "Loại vé"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vehicleTable = new JTable(tableModel);
        vehicleTable.getTableHeader().setReorderingAllowed(false);
    }

    private void setupLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JLabel titleLabel = new JLabel("Nhật Ký Quản Lý Ô Tô");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 24));
        JLabel subtitleLabel = new JLabel("Yêu cầu nhập đúng định dạng năm-tháng-ngày");
        subtitleLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Mã Thẻ:"), gbc);
        gbc.gridx = 1;
        formPanel.add(cardIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Tên Chủ Xe:"), gbc);
        gbc.gridx = 1;
        formPanel.add(ownerNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Biển Số:"), gbc);
        gbc.gridx = 1;
        formPanel.add(licensePlateField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("SĐT:"), gbc);
        gbc.gridx = 1;
        formPanel.add(phoneField, gbc);

        gbc.gridx = 2; gbc.gridy = 0;
        formPanel.add(new JLabel("Ngày Vào:"), gbc);
        gbc.gridx = 3;
        formPanel.add(entryDateField, gbc);

        gbc.gridx = 2; gbc.gridy = 1;
        formPanel.add(new JLabel("Loại Vé:"), gbc);
        gbc.gridx = 3;
        formPanel.add(ticketTypeCombo, gbc);

        gbc.gridx = 2; gbc.gridy = 2;
        formPanel.add(new JLabel("Số Ngày Đã Gửi:"), gbc);
        gbc.gridx = 3;
        formPanel.add(daysStayedField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(resetButton);
        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(editButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(paymentButton);
        buttonPanel.add(exitButton);
        paymentButton.setForeground(Color.RED);

        JScrollPane tableScrollPane = new JScrollPane(vehicleTable, 
            JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, 
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        tableScrollPane.setPreferredSize(new Dimension(750, 300));

        JPanel topSection = new JPanel(new BorderLayout());
        topSection.add(titlePanel, BorderLayout.NORTH);
        topSection.add(formPanel, BorderLayout.CENTER);
        topSection.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(topSection, BorderLayout.NORTH);
        mainPanel.add(tableScrollPane, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void setupListeners() {
        resetButton.addActionListener(e -> resetForm());
        addButton.addActionListener(e -> addVehicle());
        deleteButton.addActionListener(e -> deleteVehicle());
        editButton.addActionListener(e -> editVehicle());
        paymentButton.addActionListener(e -> processPayment());
        searchButton.addActionListener(e -> searchVehicle());
        exitButton.addActionListener(e -> exitApplication());

        vehicleTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && vehicleTable.getSelectedRow() != -1) {
                displaySelectedVehicle();
            }
        });
    }

    private void connectToDatabase() {
        try {
            String url = "jdbc:mysql://localhost:3306/doanqlbdx1";
            String username = "root";
            String password = System.getenv().getOrDefault("DB_PASSWORD", "YOUR_MYSQL_PASSWORD");
            connection = DriverManager.getConnection(url, username, password);
            System.out.println("Kết nối cơ sở dữ liệu thành công!");

            DatabaseMetaData meta = connection.getMetaData();
            ResultSet columns = meta.getColumns(null, null, "vehicles", "ticket_type");
            boolean ticketTypeExists = columns.next();
            columns.close();

            if (!ticketTypeExists) {
                try (Statement stmt = connection.createStatement()) {
                    stmt.executeUpdate("ALTER TABLE vehicles ADD ticket_type ENUM('Vé ngày', 'Vé tháng') DEFAULT 'Vé ngày'");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Không thể kết nối đến cơ sở dữ liệu: " + e.getMessage(),
                    "Lỗi kết nối", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Đã đóng kết nối cơ sở dữ liệu!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadDataFromDatabase() {
        tableModel.setRowCount(0);

        try {
            if (connection == null || connection.isClosed()) {
                connectToDatabase();
            }

            String query = "SELECT ticket_code, owner_name, phone_number, license_plate, entry_time, ticket_type " +
                           "FROM vehicle_view ORDER BY entry_time DESC";
            try (Statement statement = connection.createStatement();
                 ResultSet resultSet = statement.executeQuery(query)) {
                while (resultSet.next()) {
                    String ticketCode = resultSet.getString("ticket_code");
                    String ownerName = resultSet.getString("owner_name");
                    String phoneNumber = resultSet.getString("phone_number");
                    String licensePlate = resultSet.getString("license_plate");
                    Timestamp entryTime = resultSet.getTimestamp("entry_time");
                    String ticketType = resultSet.getString("ticket_type");

                    Object[] row = {
                        ticketCode,
                        ownerName != null ? ownerName : "",
                        phoneNumber != null ? phoneNumber : "",
                        licensePlate,
                        entryTime != null ? entryTime.toString() : "",
                        ticketType != null ? ticketType : "Vé ngày"
                    };
                    tableModel.addRow(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Lỗi khi tải dữ liệu: " + e.getMessage(),
                    "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setEntryDateToCurrent() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        entryDateField.setText(dateFormat.format(new Date()));
    }

    private String getAvailableCardId() {
        try {
            Set<String> usedIds = new HashSet<>();
            String queryActive = "SELECT ticket_id FROM tickets WHERE is_valid = TRUE";
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(queryActive)) {
                while (rs.next()) {
                    usedIds.add(rs.getString("ticket_id"));
                }
            }

            String queryPaid = "SELECT ticket_id FROM tickets WHERE is_valid = FALSE";
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(queryPaid)) {
                while (rs.next()) {
                    String ticketId = rs.getString("ticket_id");
                    if (!usedIds.contains(ticketId)) {
                        return ticketId;
                    }
                }
            }

            for (int i = 1; i <= 100; i++) {
                String formattedId = String.format("%03d", i);
                if (!usedIds.contains(formattedId)) {
                    return formattedId;
                }
            }
            return null;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void resetForm() {
        cardIdField.setText("");
        ownerNameField.setText("");
        licensePlateField.setText("");
        phoneField.setText("");
        setEntryDateToCurrent();
        ticketTypeCombo.setSelectedIndex(0);
        daysStayedField.setText("");
        vehicleTable.clearSelection();
    }

    private void addVehicle() {
        if (validateInputs()) {
            try {
                if (connection == null || connection.isClosed()) {
                    connectToDatabase();
                }

                String ticketId = getAvailableCardId();
                if (ticketId == null) {
                    JOptionPane.showMessageDialog(this,
                            "Không còn mã thẻ khả dụng (001-100). Vui lòng xóa một số bản ghi.",
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String ownerName = ownerNameField.getText().trim();
                String phone = phoneField.getText().trim();
                String licensePlate = licensePlateField.getText().trim();
                String entryTime = entryDateField.getText().trim();
                String ticketType = ticketTypeCombo.getSelectedItem().toString();

                Integer memberId = null;
                String memberQuery = "SELECT member_id FROM members WHERE phone_number = ? OR license_plate = ?";
                try (PreparedStatement pstmt = connection.prepareStatement(memberQuery)) {
                    pstmt.setString(1, phone);
                    pstmt.setString(2, licensePlate);
                    try (ResultSet rs = pstmt.executeQuery()) {
                        if (rs.next()) {
                            memberId = rs.getInt("member_id");
                        }
                    }
                }

                if (memberId == null && !ownerName.isEmpty() && !phone.isEmpty()) {
                    String insertMember = "INSERT INTO members (full_name, phone_number, license_plate, register_date, expire_date) VALUES (?, ?, ?, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 YEAR))";
                    try (PreparedStatement pstmt = connection.prepareStatement(insertMember, Statement.RETURN_GENERATED_KEYS)) {
                        pstmt.setString(1, ownerName);
                        pstmt.setString(2, phone);
                        pstmt.setString(3, licensePlate);
                        pstmt.executeUpdate();
                        try (ResultSet rs = pstmt.getGeneratedKeys()) {
                            if (rs.next()) {
                                memberId = rs.getInt(1);
                            }
                        }
                    }
                }

                String ticketQuery = "INSERT INTO tickets (ticket_id, license_plate, entry_time, is_valid) VALUES (?, ?, ?, TRUE)";
                try (PreparedStatement pstmt = connection.prepareStatement(ticketQuery)) {
                    pstmt.setString(1, ticketId);
                    pstmt.setString(2, licensePlate);
                    pstmt.setString(3, entryTime);
                    pstmt.executeUpdate();
                }

                String vehicleQuery = "INSERT INTO vehicles (member_id, license_plate, entry_time, ticket_type) VALUES (?, ?, ?, ?)";
                try (PreparedStatement pstmt = connection.prepareStatement(vehicleQuery)) {
                    if (memberId != null) {
                        pstmt.setInt(1, memberId);
                    } else {
                        pstmt.setNull(1, Types.INTEGER);
                    }
                    pstmt.setString(2, licensePlate);
                    pstmt.setString(3, entryTime);
                    pstmt.setString(4, ticketType);
                    pstmt.executeUpdate();
                }

                loadDataFromDatabase();
                resetForm();
                JOptionPane.showMessageDialog(this, "Đã thêm xe thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi thêm xe: " + e.getMessage(), "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteVehicle() {
        int selectedRow = vehicleTable.getSelectedRow();
        if (selectedRow != -1) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Bạn có chắc chắn muốn xóa bản ghi xe này?",
                    "Xác nhận xóa", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    if (connection == null || connection.isClosed()) {
                        connectToDatabase();
                    }

                    String ticketId = tableModel.getValueAt(selectedRow, 0).toString();
                    String licensePlate = tableModel.getValueAt(selectedRow, 3).toString();
                    String entryTime = tableModel.getValueAt(selectedRow, 4).toString();

                    String vehicleQuery = "DELETE FROM vehicles WHERE license_plate = ? AND entry_time = ?";
                    try (PreparedStatement pstmt = connection.prepareStatement(vehicleQuery)) {
                        pstmt.setString(1, licensePlate);
                        pstmt.setTimestamp(2, Timestamp.valueOf(entryTime));
                        pstmt.executeUpdate();
                    }

                    String ticketQuery = "DELETE FROM tickets WHERE ticket_id = ? AND license_plate = ? AND entry_time = ?";
                    try (PreparedStatement pstmt = connection.prepareStatement(ticketQuery)) {
                        pstmt.setString(1, ticketId);
                        pstmt.setString(2, licensePlate);
                        pstmt.setTimestamp(3, Timestamp.valueOf(entryTime));
                        pstmt.executeUpdate();
                    }

                    loadDataFromDatabase();
                    resetForm();
                    JOptionPane.showMessageDialog(this, "Đã xóa bản ghi xe thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                } catch (SQLException e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Lỗi khi xóa xe: " + e.getMessage(), "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một xe để xóa.", "Không có lựa chọn", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void editVehicle() {
        int selectedRow = vehicleTable.getSelectedRow();
        if (selectedRow != -1) {
            if (validateInputs()) {
                try {
                    if (connection == null || connection.isClosed()) {
                        connectToDatabase();
                    }

                    String ticketId = cardIdField.getText().trim();
                    String ownerName = ownerNameField.getText().trim();
                    String phone = phoneField.getText().trim();
                    String licensePlate = licensePlateField.getText().trim();
                    String entryTime = entryDateField.getText().trim();
                    String ticketType = ticketTypeCombo.getSelectedItem().toString();
                    String oldLicensePlate = tableModel.getValueAt(selectedRow, 3).toString();
                    String oldEntryTime = tableModel.getValueAt(selectedRow, 4).toString();

                    Integer memberId = null;
                    String memberQuery = "SELECT member_id FROM members WHERE phone_number = ? OR license_plate = ?";
                    try (PreparedStatement pstmt = connection.prepareStatement(memberQuery)) {
                        pstmt.setString(1, phone);
                        pstmt.setString(2, licensePlate);
                        try (ResultSet rs = pstmt.executeQuery()) {
                            if (rs.next()) {
                                memberId = rs.getInt("member_id");
                            }
                        }
                    }

                    if (memberId == null && !ownerName.isEmpty() && !phone.isEmpty()) {
                        String insertMember = "INSERT INTO members (full_name, phone_number, license_plate, register_date, expire_date) VALUES (?, ?, ?, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 YEAR))";
                        try (PreparedStatement pstmt = connection.prepareStatement(insertMember, Statement.RETURN_GENERATED_KEYS)) {
                            pstmt.setString(1, ownerName);
                            pstmt.setString(2, phone);
                            pstmt.setString(3, licensePlate);
                            pstmt.executeUpdate();
                            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                                if (rs.next()) {
                                    memberId = rs.getInt(1);
                                }
                            }
                        }
                    }

                    String vehicleQuery = "UPDATE vehicles SET member_id = ?, license_plate = ?, entry_time = ?, ticket_type = ? WHERE license_plate = ? AND entry_time = ?";
                    try (PreparedStatement pstmt = connection.prepareStatement(vehicleQuery)) {
                        if (memberId != null) {
                            pstmt.setInt(1, memberId);
                        } else {
                            pstmt.setNull(1, Types.INTEGER);
                        }
                        pstmt.setString(2, licensePlate);
                        pstmt.setTimestamp(3, Timestamp.valueOf(entryTime));
                        pstmt.setString(4, ticketType);
                        pstmt.setString(5, oldLicensePlate);
                        pstmt.setTimestamp(6, Timestamp.valueOf(oldEntryTime));
                        pstmt.executeUpdate();
                    }

                    String ticketQuery = "UPDATE tickets SET license_plate = ?, entry_time = ? WHERE ticket_id = ? AND license_plate = ? AND entry_time = ?";
                    try (PreparedStatement pstmt = connection.prepareStatement(ticketQuery)) {
                        pstmt.setString(1, licensePlate);
                        pstmt.setTimestamp(2, Timestamp.valueOf(entryTime));
                        pstmt.setString(3, ticketId);
                        pstmt.setString(4, oldLicensePlate);
                        pstmt.setTimestamp(5, Timestamp.valueOf(oldEntryTime));
                        pstmt.executeUpdate();
                    }

                    loadDataFromDatabase();
                    resetForm();
                    JOptionPane.showMessageDialog(this, "Đã cập nhật bản ghi xe thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                } catch (SQLException e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật xe: " + e.getMessage(), "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một xe để sửa.", "Không có lựa chọn", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void searchVehicle() {
        String searchTerm = JOptionPane.showInputDialog(this, "Nhập biển số xe để tìm kiếm:", "Tìm kiếm xe", JOptionPane.PLAIN_MESSAGE);
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            try {
                if (connection == null || connection.isClosed()) {
                    connectToDatabase();
                }

                tableModel.setRowCount(0);
                String query = "SELECT ticket_code, owner_name, phone_number, license_plate, entry_time, ticket_type " +
                               "FROM vehicle_view WHERE license_plate LIKE ?";
                try (PreparedStatement pstmt = connection.prepareStatement(query)) {
                    pstmt.setString(1, "%" + searchTerm.trim() + "%");
                    try (ResultSet resultSet = pstmt.executeQuery()) {
                        while (resultSet.next()) {
                            String ticketCode = resultSet.getString("ticket_code");
                            String ownerName = resultSet.getString("owner_name");
                            String phoneNumber = resultSet.getString("phone_number");
                            String licensePlate = resultSet.getString("license_plate");
                            Timestamp entryTime = resultSet.getTimestamp("entry_time");
                            String ticketType = resultSet.getString("ticket_type");

                            Object[] row = {
                                ticketCode,
                                ownerName != null ? ownerName : "",
                                phoneNumber != null ? phoneNumber : "",
                                licensePlate,
                                entryTime != null ? entryTime.toString() : "",
                                ticketType != null ? ticketType : "Vé ngày"
                            };
                            tableModel.addRow(row);
                        }
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi tìm kiếm xe: " + e.getMessage(), "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void processPayment() {
        int selectedRow = vehicleTable.getSelectedRow();
        if (selectedRow != -1) {
            String entryTimeStr = tableModel.getValueAt(selectedRow, 4).toString();
            String ticketType = tableModel.getValueAt(selectedRow, 5).toString();

            try {
                // Fetch current fees from database
                BigDecimal dailyRate = BigDecimal.ZERO;
                BigDecimal monthlyRate = BigDecimal.ZERO;
                String feeQuery = "SELECT fee_type, amount FROM parking_fees WHERE fee_type IN ('daily', 'monthly')";
                try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(feeQuery)) {
                    while (rs.next()) {
                        String feeType = rs.getString("fee_type");
                        BigDecimal amount = rs.getBigDecimal("amount");
                        if ("daily".equals(feeType)) {
                            dailyRate = amount;
                        } else if ("monthly".equals(feeType)) {
                            monthlyRate = amount;
                        }
                    }
                }

                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Date entryDate = dateFormat.parse(entryTimeStr);
                Date currentDate = new Date();

                long diffInMillies = Math.abs(currentDate.getTime() - entryDate.getTime());
                long diffInDays = diffInMillies / (24 * 60 * 60 * 1000) + 1;

                BigDecimal totalFee;
                if (ticketType.equals("Vé ngày")) {
                    totalFee = dailyRate.multiply(new BigDecimal(diffInDays));
                } else {
                    totalFee = BigDecimal.ZERO; // Set total fee to 0 for monthly tickets
                }

                String message = "Chi tiết thanh toán:\n\n" +
                        "Chủ xe: " + tableModel.getValueAt(selectedRow, 1) + "\n" +
                        "Loại xe: Ô Tô\n" +
                        "Ngày vào: " + entryTimeStr + "\n" +
                        "Loại vé: " + ticketType + "\n" +
                        "Số ngày gửi: " + diffInDays + "\n" +
                        "Tổng phí: " + totalFee.toString() + " VND";

                JOptionPane.showMessageDialog(this, message, "Xử lý thanh toán", JOptionPane.INFORMATION_MESSAGE);

                int confirm = JOptionPane.showConfirmDialog(this,
                        "Xác nhận thanh toán và xóa xe khỏi bản ghi?",
                        "Xác nhận thanh toán", JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    String ticketId = tableModel.getValueAt(selectedRow, 0).toString();
                    String licensePlate = tableModel.getValueAt(selectedRow, 3).toString();

                    String paymentQuery = "INSERT INTO payments (ticket_ref, exit_time, payment_method, amount_paid) VALUES ((SELECT id FROM tickets WHERE ticket_id = ? AND license_plate = ? AND entry_time = ?), ?, ?, ?)";
                    try (PreparedStatement pstmt = connection.prepareStatement(paymentQuery)) {
                        pstmt.setString(1, ticketId);
                        pstmt.setString(2, licensePlate);
                        pstmt.setTimestamp(3, Timestamp.valueOf(entryTimeStr));
                        pstmt.setTimestamp(4, new Timestamp(currentDate.getTime()));
                        pstmt.setString(5, ticketType.equals("Vé ngày") ? "Tiền mặt" : "Thành viên");
                        pstmt.setBigDecimal(6, totalFee);
                        pstmt.executeUpdate();
                    }

                    String ticketQuery = "UPDATE tickets SET is_valid = FALSE WHERE ticket_id = ? AND license_plate = ? AND entry_time = ?";
                    try (PreparedStatement pstmt = connection.prepareStatement(ticketQuery)) {
                        pstmt.setString(1, ticketId);
                        pstmt.setString(2, licensePlate);
                        pstmt.setTimestamp(3, Timestamp.valueOf(entryTimeStr));
                        pstmt.executeUpdate();
                    }

                    String vehicleQuery = "DELETE FROM vehicles WHERE license_plate = ? AND entry_time = ?";
                    try (PreparedStatement pstmt = connection.prepareStatement(vehicleQuery)) {
                        pstmt.setString(1, licensePlate);
                        pstmt.setTimestamp(2, Timestamp.valueOf(entryTimeStr));
                        pstmt.executeUpdate();
                    }

                    loadDataFromDatabase();
                    resetForm();
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Lỗi khi xử lý thanh toán: " + e.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một xe để xử lý thanh toán.",
                    "Không có lựa chọn", JOptionPane.WARNING_MESSAGE);
        }
    }


    private void exitApplication() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn quay lại menu nhân viên?",
                "Xác nhận thoát", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            closeConnection();
            dispose();
            try {
                EmployeeMenuFrame employeeMenu = new EmployeeMenuFrame();
                employeeMenu.setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Lỗi khi mở menu nhân viên: " + e.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        }
    }

    private String getSafeValue(Object value) {
        return value == null ? "" : value.toString();
    }

    private void displaySelectedVehicle() {
        int selectedRow = vehicleTable.getSelectedRow();
        if (selectedRow != -1) {
            cardIdField.setText(getSafeValue(tableModel.getValueAt(selectedRow, 0)));
            ownerNameField.setText(getSafeValue(tableModel.getValueAt(selectedRow, 1)));
            phoneField.setText(getSafeValue(tableModel.getValueAt(selectedRow, 2)));
            licensePlateField.setText(getSafeValue(tableModel.getValueAt(selectedRow, 3)));
            entryDateField.setText(getSafeValue(tableModel.getValueAt(selectedRow, 4)));
            ticketTypeCombo.setSelectedItem(getSafeValue(tableModel.getValueAt(selectedRow, 5)));

            try {
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Date entryDate = dateFormat.parse(entryDateField.getText().trim());
                Date currentDate = new Date();

                long diffInMillies = Math.abs(currentDate.getTime() - entryDate.getTime());
                long diffInDays = diffInMillies / (24 * 60 * 60 * 1000);

                daysStayedField.setText(String.valueOf(diffInDays));
            } catch (Exception e) {
                daysStayedField.setText("Lỗi");
            }
        }
    }

    private boolean validateInputs() {
        if (ownerNameField.getText().trim().isEmpty() ||
            licensePlateField.getText().trim().isEmpty() ||
            phoneField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng điền đầy đủ các trường bắt buộc (Tên chủ xe, Biển số, SĐT).",
                    "Lỗi xác thực", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        String datePattern = "\\d{4}-\\d{2}-\\d{2}\\s\\d{2}:\\d{2}:\\d{2}";
        if (!entryDateField.getText().trim().matches(datePattern)) {
            JOptionPane.showMessageDialog(this,
                    "Định dạng ngày vào không hợp lệ. Phải là YYYY-MM-DD HH:MM:SS.",
                    "Lỗi định dạng ngày", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!phoneField.getText().trim().matches("\\d+")) {
            JOptionPane.showMessageDialog(this,
                    "Số điện thoại chỉ được chứa chữ số.",
                    "Số điện thoại không hợp lệ", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new ParkingSystemGUI().setVisible(true);
        });
    }

    @Override
    public void setVisible(boolean b) {
        super.setVisible(b);
    }
}
