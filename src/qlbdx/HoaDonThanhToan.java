package qlbdx;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;

public class HoaDonThanhToan extends JFrame {
    private JTextField searchField;
    private JButton searchButton, refreshButton, exitButton;
    private JTable invoiceTable;
    private DefaultTableModel tableModel;
    private Connection connection;
    private SimpleDateFormat dateFormat;

    public HoaDonThanhToan() {
        setTitle("Hóa Đơn Thanh Toán");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        initComponents();
        setupLayout();
        connectToDatabase();
        loadDataFromDatabase();
    }

    private void initComponents() {
        searchField = new JTextField(20);
        searchButton = new JButton("Tìm Kiếm");
        refreshButton = new JButton("Làm Mới");
        exitButton = new JButton("Thoát");

        // Cập nhật tên cột theo CSDL mới
        String[] columnNames = {"Mã Vé", "Biển Số", "Giờ Vào", "Giờ Ra", "Số Tiền", "Phương Thức"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        invoiceTable = new JTable(tableModel);

        // Thiết lập độ rộng cột
        invoiceTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        invoiceTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        invoiceTable.getColumnModel().getColumn(2).setPreferredWidth(180);
        invoiceTable.getColumnModel().getColumn(3).setPreferredWidth(180);
        invoiceTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        invoiceTable.getColumnModel().getColumn(5).setPreferredWidth(150);

        // Sự kiện nút
        searchButton.addActionListener(e -> searchInvoice());
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadDataFromDatabase();
        });
        exitButton.addActionListener(e -> {
            closeConnection();
            setVisible(false); // Hide current frame
            new EmployeeMenuFrame().setVisible(true); // Show EmployeeMenuFrame
        });
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("HÓA ĐƠN THANH TOÁN");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titlePanel.add(titleLabel);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Tìm kiếm theo biển số:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);
        searchPanel.add(exitButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(titlePanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.CENTER);

        JScrollPane scrollPane = new JScrollPane(invoiceTable);
        scrollPane.setPreferredSize(new Dimension(980, 500));

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    private void connectToDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://localhost:3306/doanqlbdx1";
            String username = "root";
            String password = System.getenv().getOrDefault("DB_PASSWORD", "YOUR_MYSQL_PASSWORD");
            connection = DriverManager.getConnection(url, username, password);
            System.out.println("Kết nối CSDL thành công!");
        } catch (ClassNotFoundException | SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi kết nối CSDL: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Đã đóng kết nối CSDL!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadDataFromDatabase() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                tableModel.setRowCount(0);
                
                if (connection == null) {
                    connectToDatabase();
                    if (connection == null) return null;
                }

                try {
                    // Truy vấn JOIN 2 bảng tickets và payments
                    String query = " SELECT * FROM invoice_view " ;
                    
                    try (Statement stmt = connection.createStatement();
                         ResultSet rs = stmt.executeQuery(query)) {
                        
                        while (rs.next()) {
                            String ticketId = rs.getString("ticket_code");
                            String licensePlate = rs.getString("license_plate");
                            Timestamp entryTime = rs.getTimestamp("entry_time");
                            Timestamp exitTime = rs.getTimestamp("exit_time");
                            Double amountPaid = rs.getDouble("amount_paid");
                            String paymentMethod = rs.getString("payment_method");

                            // Format dữ liệu
                            String entryTimeStr = dateFormat.format(entryTime);
                            String exitTimeStr = (exitTime != null) ? dateFormat.format(exitTime) : "Chưa thanh toán";
                            String amountStr = (amountPaid > 0) ? String.format("%,.0f VND", amountPaid) : "0 VND";
                            String methodStr = (paymentMethod != null) ? paymentMethod : "Chưa xác định";

                            Object[] row = {
                                ticketId,
                                licensePlate,
                                entryTimeStr,
                                exitTimeStr,
                                amountStr,
                                methodStr
                            };
                            tableModel.addRow(row);
                        }
                    }
                } catch (SQLException e) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(HoaDonThanhToan.this,
                                "Lỗi tải dữ liệu: " + e.getMessage(),
                                "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
                    });
                }
                return null;
            }
        }.execute();
    }

private void searchInvoice() {
    String searchText = searchField.getText().trim();

    if (searchText.isEmpty()) {
        JOptionPane.showMessageDialog(this,
                "Vui lòng nhập thông tin tìm kiếm (biển số hoặc mã vé)!",
                "Thông báo", JOptionPane.WARNING_MESSAGE);
        return;
    }

    new SwingWorker<Void, Void>() {
        @Override
        protected Void doInBackground() {
            tableModel.setRowCount(0);

            if (connection == null) {
                connectToDatabase();
                if (connection == null) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(HoaDonThanhToan.this,
                                "Không thể kết nối đến cơ sở dữ liệu!",
                                "Lỗi kết nối", JOptionPane.ERROR_MESSAGE);
                    });
                    return null;
                }
            }

            try {
                // Truy vấn tìm kiếm với JOIN, tìm theo biển số hoặc mã vé
                String query = "SELECT t.ticket_id, t.license_plate, t.entry_time, " +
                             "p.exit_time, p.amount_paid, p.payment_method " +
                             "FROM tickets t LEFT JOIN payments p ON t.id = p.ticket_ref " +
                             "WHERE (t.license_plate LIKE ? OR t.ticket_id LIKE ?) AND t.is_valid = TRUE";
                
                try (PreparedStatement pstmt = connection.prepareStatement(query)) {
                    // Sử dụng wildcard cho cả hai trường
                    String searchPattern = "%" + searchText + "%";
                    pstmt.setString(1, searchPattern);
                    pstmt.setString(2, searchPattern);

                    try (ResultSet rs = pstmt.executeQuery()) {
                        boolean hasResults = false;
                        while (rs.next()) {
                            hasResults = true;
                            String ticketId = rs.getString("ticket_id");
                            String licensePlate = rs.getString("license_plate");
                            Timestamp entryTime = rs.getTimestamp("entry_time");
                            Timestamp exitTime = rs.getTimestamp("exit_time");
                            Double amountPaid = rs.getDouble("amount_paid");
                            String paymentMethod = rs.getString("payment_method");

                            String entryTimeStr = dateFormat.format(entryTime);
                            String exitTimeStr = (exitTime != null) ? dateFormat.format(exitTime) : "Chưa thanh toán";
                            String amountStr = (amountPaid > 0) ? String.format("%,.0f VND", amountPaid) : "0 VND";
                            String methodStr = (paymentMethod != null) ? paymentMethod : "Chưa xác định";

                            Object[] row = {
                                ticketId,
                                licensePlate,
                                entryTimeStr,
                                exitTimeStr,
                                amountStr,
                                methodStr
                            };
                            tableModel.addRow(row);
                        }

                        if (!hasResults) {
                            SwingUtilities.invokeLater(() -> {
                                JOptionPane.showMessageDialog(HoaDonThanhToan.this,
                                        "Không tìm thấy hóa đơn nào khớp với thông tin tìm kiếm!",
                                        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                            });
                        }
                    }
                }
            } catch (SQLException e) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(HoaDonThanhToan.this,
                            "Lỗi tìm kiếm: " + e.getMessage(),
                            "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
                });
            }
            return null;
        }
    }.execute();
}

    @Override
    public void dispose() {
        // Override to prevent direct disposal when closing the window
        // Instead, redirect to EmployeeMenuFrame
        closeConnection();
        setVisible(false); // Hide current frame
        new EmployeeMenuFrame().setVisible(true); // Show EmployeeMenuFrame
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            HoaDonThanhToan frame = new HoaDonThanhToan();
            frame.setVisible(true);
        });
    }
}
