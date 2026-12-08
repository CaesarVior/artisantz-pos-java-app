package views;

import config.DatabaseConnection;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class FrameUserLog extends JFrame {

    public FrameUserLog() {
        setTitle("Data User dan Log - Artisantz POS");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] userColumns = {"ID User", "Nama", "Email", "Role", "Status"};
        DefaultTableModel userModel = new DefaultTableModel(userColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable userTable = new JTable(userModel);
        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.setBorder(BorderFactory.createTitledBorder("Data User"));
        userPanel.add(new JScrollPane(userTable), BorderLayout.CENTER);

        String[] logColumns = {"ID Log", "Waktu", "Nama User", "Aktivitas", "Keterangan"};
        DefaultTableModel logModel = new DefaultTableModel(logColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable logTable = new JTable(logModel);
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(BorderFactory.createTitledBorder("Log Transaksi"));
        logPanel.add(new JScrollPane(logTable), BorderLayout.CENTER);

        mainPanel.add(userPanel);
        mainPanel.add(logPanel);

        add(mainPanel, BorderLayout.CENTER);
        add(new JLabel("Data dimuat dari database."), BorderLayout.SOUTH);

        this.userModel = userModel;
        this.logModel = logModel;
    }

    private final DefaultTableModel userModel;
    private final DefaultTableModel logModel;

    public void loadData() {
        String userSql = "SELECT id, name, email, role, deleted_at FROM users ORDER BY id";
        String logSql = "SELECT id_log, waktu, nama_user, aksi, keterangan "
                + "FROM transaksi_log ORDER BY waktu DESC, id_log DESC";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement userStmt = conn.prepareStatement(userSql);
                PreparedStatement logStmt = conn.prepareStatement(logSql);
                ResultSet userRs = userStmt.executeQuery()) {

            userModel.setRowCount(0);
            while (userRs.next()) {
                userModel.addRow(new Object[] {
                        userRs.getLong("id"),
                        userRs.getString("name"),
                        userRs.getString("email"),
                        userRs.getString("role"),
                        userRs.getTimestamp("deleted_at") == null ? "Aktif" : "Nonaktif"
                });
            }

            try (ResultSet logRs = logStmt.executeQuery()) {
                logModel.setRowCount(0);
                while (logRs.next()) {
                    logModel.addRow(new Object[] {
                            logRs.getLong("id_log"),
                            logRs.getTimestamp("waktu"),
                            logRs.getString("nama_user"),
                            logRs.getString("aksi"),
                            logRs.getString("keterangan")
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat data user dan log: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FrameUserLog frame = new FrameUserLog();
            frame.loadData();
            frame.setVisible(true);
        });
    }
}
