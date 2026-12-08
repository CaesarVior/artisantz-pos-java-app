package views;

import config.DatabaseConnection;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public class DetailTransaksi extends JPanel {

    private final DefaultTableModel tableModel;
    private final JTextField searchField;
    private final JLabel statusLabel;
    private final JButton refreshButton;

    public DetailTransaksi() {
        super(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titleLabel = new JLabel("Detail Transaksi");
        titleLabel.setFont(titleLabel.getFont().deriveFont(titleLabel.getFont().getStyle() | java.awt.Font.BOLD, 16f));
        add(titleLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        JPanel toolbarPanel = new JPanel();
        toolbarPanel.setLayout(new BoxLayout(toolbarPanel, BoxLayout.X_AXIS));
        toolbarPanel.setAlignmentX(LEFT_ALIGNMENT);

        searchField = new JTextField(18);
        searchField.setMaximumSize(searchField.getPreferredSize());
        searchField.addActionListener(event -> loadData(searchField.getText()));

        JButton searchButton = new JButton("Cari");
        searchButton.addActionListener(event -> loadData(searchField.getText()));

        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(event -> {
            searchField.setText("");
            loadData("");
        });

        refreshButton = new JButton("Muat Ulang");
        refreshButton.addActionListener(event -> loadData(searchField.getText()));

        toolbarPanel.add(searchField);
        toolbarPanel.add(Box.createHorizontalStrut(6));
        toolbarPanel.add(searchButton);
        toolbarPanel.add(Box.createHorizontalStrut(6));
        toolbarPanel.add(resetButton);
        toolbarPanel.add(Box.createHorizontalStrut(6));
        toolbarPanel.add(refreshButton);

        String[] columns = {
                "ID Detail", "ID Transaksi", "ID Menu", "Nama Menu",
                "Jumlah", "Harga Satuan", "Subtotal"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setAlignmentX(LEFT_ALIGNMENT);

        centerPanel.add(toolbarPanel);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(scrollPane);
        add(centerPanel, BorderLayout.CENTER);

        statusLabel = new JLabel("Menghubungkan ke database...");
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.add(statusLabel);
        add(footer, BorderLayout.SOUTH);

        loadData();
    }

    public void loadData() {
        loadData(searchField.getText());
    }

    private void loadData(String keyword) {
        statusLabel.setText("Memuat data detail transaksi...");
        refreshButton.setEnabled(false);
        String normalizedKeyword = keyword == null ? "" : keyword.trim();

        new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() throws Exception {
                Map<String, String> menuNames = loadMenuNames();
                List<Object[]> rows = new ArrayList<>();

                try (Connection conn = DatabaseConnection.getConnection();
                        Statement stmt = conn.createStatement();
                        ResultSet rs = stmt.executeQuery("SELECT * FROM detail_transaksi")) {
                    ResultSetMetaData meta = rs.getMetaData();
                    int detailIdColumn = findColumn(meta, "iddetail", "iddetailtransaksi");
                    int transactionIdColumn = findColumn(meta, "idtransaksi");
                    int menuIdColumn = findColumn(meta, "idmenu");
                    int quantityColumn = findColumn(meta, "qty", "quantity", "jumlah", "kuantitas");
                    int unitPriceColumn = findColumn(meta, "hargasatuan", "harga", "price");
                    int subtotalColumn = findColumn(meta, "subtotal", "totalharga", "total");

                    while (rs.next()) {
                        Object detailId = detailIdColumn == -1 ? null : rs.getObject(detailIdColumn);
                        Object transactionId = transactionIdColumn == -1 ? null : rs.getObject(transactionIdColumn);
                        Object menuId = menuIdColumn == -1 ? null : rs.getObject(menuIdColumn);
                        Object quantity = quantityColumn == -1 ? null : rs.getObject(quantityColumn);
                        Object unitPrice = unitPriceColumn == -1 ? null : rs.getObject(unitPriceColumn);
                        Object subtotal = subtotalColumn == -1 ? null : rs.getObject(subtotalColumn);

                        String menuName = menuId == null
                                ? "-"
                                : menuNames.getOrDefault(String.valueOf(menuId), "-");

                        rows.add(new Object[] {
                                detailId,
                                transactionId,
                                menuId,
                                menuName,
                                quantity,
                                unitPrice,
                                subtotal
                        });
                    }
                }

                if (!normalizedKeyword.isEmpty()) {
                    String needle = normalizedKeyword.toLowerCase();
                    List<Object[]> filtered = new ArrayList<>();
                    for (Object[] row : rows) {
                        for (Object value : row) {
                            if (value != null && String.valueOf(value).toLowerCase().contains(needle)) {
                                filtered.add(row);
                                break;
                            }
                        }
                    }
                    return filtered;
                }

                return rows;
            }

            @Override
            protected void done() {
                refreshButton.setEnabled(true);
                try {
                    List<Object[]> rows = get();
                    tableModel.setRowCount(0);
                    for (Object[] row : rows) {
                        tableModel.addRow(row);
                    }
                    statusLabel.setText(normalizedKeyword.isEmpty()
                            ? "Berhasil memuat " + rows.size() + " detail transaksi."
                            : "Ditemukan " + rows.size() + " detail transaksi.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    statusLabel.setText("Pemuatan detail transaksi terganggu.");
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    statusLabel.setText("Gagal memuat detail transaksi: " + cause.getMessage());
                }
            }
        }.execute();
    }

    private static Map<String, String> loadMenuNames() {
        Map<String, String> names = new HashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(
                        "SELECT id_menu, nama_menu FROM menu")) {
            while (rs.next()) {
                names.put(String.valueOf(rs.getObject("id_menu")), rs.getString("nama_menu"));
            }
        } catch (Exception ignored) {
            // Nama menu bersifat opsional jika tabel menu tidak tersedia.
        }
        return names;
    }

    private static int findColumn(ResultSetMetaData meta, String... candidates) throws Exception {
        for (int i = 1; i <= meta.getColumnCount(); i++) {
            String name = normalize(meta.getColumnLabel(i));
            for (String candidate : candidates) {
                if (name.equals(candidate)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private static String normalize(String value) {
        return value == null
                ? ""
                : value.toLowerCase().replace("_", "").replace("-", "").replace(" ", "");
    }
}
