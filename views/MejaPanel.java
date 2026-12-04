package views;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class MejaPanel extends JPanel {

    private static final int ACTION_COLUMN = 4;
    private static final String[] STATUS_OPTIONS = { "tersedia", "terisi", "reserved" };

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField;

    public MejaPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titleLabel = new JLabel("Data Meja");
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);

        JPanel toolbarPanel = new JPanel();
        toolbarPanel.setLayout(new BoxLayout(toolbarPanel, BoxLayout.X_AXIS));
        toolbarPanel.setAlignmentX(LEFT_ALIGNMENT);

        searchField = new JTextField(18);
        searchField.setMaximumSize(searchField.getPreferredSize());
        searchField.addActionListener(e -> loadMeja(searchField.getText()));

        JButton searchButton = new JButton("Cari");
        searchButton.addActionListener(e -> loadMeja(searchField.getText()));

        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(e -> {
            searchField.setText("");
            loadMeja("");
        });

        JButton addButton = new JButton("Tambah");
        addButton.addActionListener(e -> showAddDialog());

        toolbarPanel.add(searchField);
        toolbarPanel.add(Box.createHorizontalStrut(6));
        toolbarPanel.add(searchButton);
        toolbarPanel.add(Box.createHorizontalStrut(6));
        toolbarPanel.add(resetButton);
        toolbarPanel.add(Box.createHorizontalGlue());
        toolbarPanel.add(addButton);

        String[] columns = { "ID Meja", "Kode Meja", "Status", "Updated At", "Aksi" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == ACTION_COLUMN;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(34);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ActionCellSupport.install(table, ACTION_COLUMN, this::showEditDialog, this::deleteRow);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setAlignmentX(LEFT_ALIGNMENT);

        add(titleLabel);
        add(Box.createVerticalStrut(10));
        add(toolbarPanel);
        add(Box.createVerticalStrut(10));
        add(scrollPane);

        loadMeja("");
    }

    public void loadMeja() {
        loadMeja(searchField.getText());
    }

    private void loadMeja(String keyword) {
        String trimmed = keyword == null ? "" : keyword.trim();
        boolean hasKeyword = !trimmed.isEmpty();
        String sql = hasKeyword
                ? "SELECT id_meja, kode_meja, status, updated_at FROM meja "
                  + "WHERE kode_meja LIKE ? OR status LIKE ? OR CAST(id_meja AS CHAR) LIKE ? "
                  + "ORDER BY id_meja"
                : "SELECT id_meja, kode_meja, status, updated_at FROM meja ORDER BY id_meja";

        tableModel.setRowCount(0);
        try {
            Meja.createTableIfNotExists();
        } catch (Exception e) {
            showError("Gagal memuat data meja: " + e.getMessage());
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (hasKeyword) {
                String pattern = "%" + trimmed + "%";
                stmt.setString(1, pattern);
                stmt.setString(2, pattern);
                stmt.setString(3, pattern);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tableModel.addRow(new Object[] {
                            rs.getLong("id_meja"),
                            rs.getString("kode_meja"),
                            rs.getString("status"),
                            rs.getTimestamp("updated_at"),
                            ""
                    });
                }
            }
        } catch (Exception e) {
            showError("Gagal memuat data meja: " + e.getMessage());
        }
    }

    private void showAddDialog() {
        JTextField kodeField = new JTextField(20);
        JComboBox<String> statusBox = new JComboBox<>(STATUS_OPTIONS);
        JPanel form = buildForm(kodeField, statusBox);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Tambah Meja",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String kode = kodeField.getText().trim();
        String status = (String) statusBox.getSelectedItem();
        if (kode.isEmpty()) {
            showError("Kode meja tidak boleh kosong.");
            return;
        }

        String sql = "INSERT INTO meja (kode_meja, status) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, kode);
            stmt.setString(2, status);
            stmt.executeUpdate();
            loadMeja();
        } catch (Exception e) {
            showError("Gagal menambah meja: " + e.getMessage());
        }
    }

    private void showEditDialog(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) {
            return;
        }

        long id = (long) tableModel.getValueAt(row, 0);
        String currentKode = (String) tableModel.getValueAt(row, 1);
        String currentStatus = (String) tableModel.getValueAt(row, 2);

        JTextField kodeField = new JTextField(currentKode, 20);
        JComboBox<String> statusBox = new JComboBox<>(STATUS_OPTIONS);
        statusBox.setSelectedItem(currentStatus);
        JPanel form = buildForm(kodeField, statusBox);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Edit Meja",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String kode = kodeField.getText().trim();
        String status = (String) statusBox.getSelectedItem();
        if (kode.isEmpty()) {
            showError("Kode meja tidak boleh kosong.");
            return;
        }

        String sql = "UPDATE meja SET kode_meja = ?, status = ?, updated_at = CURRENT_TIMESTAMP "
                + "WHERE id_meja = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, kode);
            stmt.setString(2, status);
            stmt.setLong(3, id);
            stmt.executeUpdate();
            loadMeja();
        } catch (Exception e) {
            showError("Gagal mengubah meja: " + e.getMessage());
        }
    }

    private void deleteRow(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) {
            return;
        }

        long id = (long) tableModel.getValueAt(row, 0);
        String kode = (String) tableModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus meja \"" + kode + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM meja WHERE id_meja = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
            loadMeja();
        } catch (Exception e) {
            showError("Gagal menghapus meja: " + e.getMessage());
        }
    }

    private JPanel buildForm(JTextField kodeField, JComboBox<String> statusBox) {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel kodeLabel = new JLabel("Kode Meja:");
        kodeLabel.setAlignmentX(LEFT_ALIGNMENT);
        kodeField.setAlignmentX(LEFT_ALIGNMENT);

        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setAlignmentX(LEFT_ALIGNMENT);
        statusBox.setAlignmentX(LEFT_ALIGNMENT);

        form.add(kodeLabel);
        form.add(Box.createVerticalStrut(4));
        form.add(kodeField);
        form.add(Box.createVerticalStrut(8));
        form.add(statusLabel);
        form.add(Box.createVerticalStrut(4));
        form.add(statusBox);
        return form;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
