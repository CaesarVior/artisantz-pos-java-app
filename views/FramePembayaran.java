package views;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

import config.DatabaseConnection;

public class FramePembayaran extends JFrame {

    private final JTable tunaiTable;
    private final JTable digitalTable;
    private final DefaultTableModel tunaiModel;
    private final DefaultTableModel digitalModel;
    private final JLabel statusLabel;
    private final JButton refreshButton;

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public FramePembayaran() {
        setTitle("Artisantz POS - Data Pembayaran");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel tunaiLabel = new JLabel("Pembayaran Tunai", SwingConstants.CENTER);
        tunaiLabel.setFont(new Font("Arial", Font.BOLD, 16));
        tunaiLabel.setAlignmentX(CENTER_ALIGNMENT);

        String[] tunaiColumns = {
            "ID Pembayaran", "ID Transaksi", "Nominal", "Uang Diterima",
            "Status", "Waktu Pembayaran", "ID Kasir"
        };
        tunaiModel = createTableModel(tunaiColumns);
        tunaiTable = new JTable(tunaiModel);
        JScrollPane tunaiScroll = new JScrollPane(tunaiTable);
        tunaiScroll.setPreferredSize(new Dimension(950, 220));

        JLabel digitalLabel = new JLabel("Pembayaran Digital", SwingConstants.CENTER);
        digitalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        digitalLabel.setAlignmentX(CENTER_ALIGNMENT);

        String[] digitalColumns = {
            "ID Pembayaran", "ID Transaksi", "Metode Digital", "No. Referensi",
            "Nominal", "Status", "Waktu Pembayaran", "ID Kasir"
        };
        digitalModel = createTableModel(digitalColumns);
        digitalTable = new JTable(digitalModel);
        JScrollPane digitalScroll = new JScrollPane(digitalTable);
        digitalScroll.setPreferredSize(new Dimension(950, 220));

        mainPanel.add(tunaiLabel);
        mainPanel.add(tunaiScroll);
        mainPanel.add(digitalLabel);
        mainPanel.add(digitalScroll);
        add(mainPanel, BorderLayout.CENTER);

        refreshButton = new JButton("Muat Ulang");
        refreshButton.addActionListener(event -> loadData());
        statusLabel = new JLabel("Menghubungkan ke database...");
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.add(refreshButton);
        footer.add(statusLabel);
        add(footer, BorderLayout.SOUTH);

        loadData();
    }

    private static DefaultTableModel createTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public void loadData() {
        statusLabel.setText("Memuat data pembayaran...");
        refreshButton.setEnabled(false);

        new SwingWorker<PaymentData, Void>() {
            @Override
            protected PaymentData doInBackground() throws Exception {
                try (Connection conn = DatabaseConnection.getConnection()) {
                    return new PaymentData(loadCashRows(conn), loadDigitalRows(conn));
                }
            }

            @Override
            protected void done() {
                refreshButton.setEnabled(true);
                try {
                    PaymentData data = get();
                    tunaiModel.setRowCount(0);
                    for (Object[] row : data.cashRows) {
                        tunaiModel.addRow(row);
                    }
                    digitalModel.setRowCount(0);
                    for (Object[] row : data.digitalRows) {
                        digitalModel.addRow(row);
                    }
                    statusLabel.setText("Berhasil memuat " + data.cashRows.size()
                            + " pembayaran tunai dan " + data.digitalRows.size()
                            + " pembayaran digital.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    statusLabel.setText("Pemuatan data pembayaran terganggu.");
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    statusLabel.setText("Gagal memuat data pembayaran: "
                            + cause.getMessage());
                }
            }
        }.execute();
    }

    private static List<Object[]> loadCashRows(Connection conn) throws Exception {
        List<Object[]> rows = new ArrayList<>();
        String sql = """
                SELECT id_pembayaran, id_transaksi, nominal, cash_received,
                       status_pembayaran, waktu_pembayaran, paid_by
                FROM pembayaran_tunai
                ORDER BY id_pembayaran
                """;
        try (PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[] {
                    rs.getLong("id_pembayaran"),
                    rs.getLong("id_transaksi"),
                    rs.getBigDecimal("nominal"),
                    rs.getBigDecimal("cash_received"),
                    rs.getString("status_pembayaran"),
                    formatDateTime(rs.getTimestamp("waktu_pembayaran")),
                    nullableLong(rs, "paid_by")
                });
            }
        }
        return rows;
    }

    private static List<Object[]> loadDigitalRows(Connection conn) throws Exception {
        List<Object[]> rows = new ArrayList<>();
        String sql = """
                SELECT id_pembayaran, id_transaksi, metode_digital, no_referensi,
                       nominal, status_pembayaran, waktu_pembayaran, paid_by
                FROM pembayaran_digital
                ORDER BY id_pembayaran
                """;
        try (PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[] {
                    rs.getLong("id_pembayaran"),
                    rs.getLong("id_transaksi"),
                    rs.getString("metode_digital"),
                    rs.getString("no_referensi"),
                    rs.getBigDecimal("nominal"),
                    rs.getString("status_pembayaran"),
                    formatDateTime(rs.getTimestamp("waktu_pembayaran")),
                    nullableLong(rs, "paid_by")
                });
            }
        }
        return rows;
    }

    private static String formatDateTime(Timestamp value) {
        return value == null ? "" : value.toLocalDateTime().format(DATE_TIME_FORMATTER);
    }

    private static Long nullableLong(ResultSet rs, String column) throws Exception {
        long value = rs.getLong(column);
        return rs.wasNull() ? null : value;
    }

    private static final class PaymentData {
        private final List<Object[]> cashRows;
        private final List<Object[]> digitalRows;

        private PaymentData(List<Object[]> cashRows, List<Object[]> digitalRows) {
            this.cashRows = cashRows;
            this.digitalRows = digitalRows;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FramePembayaran frame = new FramePembayaran();
            frame.setVisible(true);
        });
    }
}
