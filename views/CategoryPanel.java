package views;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class CategoryPanel extends JPanel {

    private static final int ACTION_COLUMN = 2;

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField;

    public CategoryPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Judul di luar border tabel
        JLabel titleLabel = new JLabel("Kategori Menu");
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);

        // Baris pencarian + tombol Tambah
        JPanel toolbarPanel = new JPanel();
        toolbarPanel.setLayout(new BoxLayout(toolbarPanel, BoxLayout.X_AXIS));
        toolbarPanel.setAlignmentX(LEFT_ALIGNMENT);

        searchField = new JTextField(18);
        searchField.setMaximumSize(searchField.getPreferredSize());
        searchField.addActionListener(e -> loadData(searchField.getText()));

        JButton searchButton = new JButton("Cari");
        searchButton.addActionListener(e -> loadData(searchField.getText()));

        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(e -> {
            searchField.setText("");
            loadData("");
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

        // Tabel Kategori Menu dengan kolom Aksi
        String[] columns = { "ID", "Nama Kategori", "Aksi" };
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

        loadData();
    }

    public void loadData() {
        loadData(searchField.getText());
    }

    private void loadData(String keyword) {
        String trimmed = keyword == null ? "" : keyword.trim();
        boolean hasKeyword = !trimmed.isEmpty();

        String sql = hasKeyword
                ? "SELECT id_kategori, nama_kategori FROM kategori_menu WHERE nama_kategori LIKE ? OR CAST(id_kategori AS CHAR) LIKE ? ORDER BY id_kategori"
                : "SELECT id_kategori, nama_kategori FROM kategori_menu ORDER BY id_kategori";

        tableModel.setRowCount(0);

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (hasKeyword) {
                String pattern = "%" + trimmed + "%";
                stmt.setString(1, pattern);
                stmt.setString(2, pattern);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tableModel.addRow(new Object[] {
                            rs.getLong("id_kategori"),
                            rs.getString("nama_kategori"),
                            ""
                    });
                }
            }
        } catch (Exception e) {
            showError("Gagal memuat data kategori: " + e.getMessage());
        }
    }

    private void showAddDialog() {
        JTextField nameField = new JTextField(20);
        JPanel form = buildForm(nameField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Tambah Kategori Menu",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showError("Nama kategori tidak boleh kosong.");
            return;
        }

        String sql = "INSERT INTO kategori_menu (nama_kategori) VALUES (?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.executeUpdate();
            loadData();
        } catch (Exception e) {
            showError("Gagal menambah kategori: " + e.getMessage());
        }
    }

    private void showEditDialog(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) {
            return;
        }

        long id = (long) tableModel.getValueAt(row, 0);
        String currentName = (String) tableModel.getValueAt(row, 1);

        JTextField nameField = new JTextField(currentName, 20);
        JPanel form = buildForm(nameField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Edit Kategori Menu",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String newName = nameField.getText().trim();
        if (newName.isEmpty()) {
            showError("Nama kategori tidak boleh kosong.");
            return;
        }

        String sql = "UPDATE kategori_menu SET nama_kategori = ? WHERE id_kategori = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newName);
            stmt.setLong(2, id);
            stmt.executeUpdate();
            loadData();
        } catch (Exception e) {
            showError("Gagal mengubah kategori: " + e.getMessage());
        }
    }

    private void deleteRow(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) {
            return;
        }

        long id = (long) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus kategori \"" + name + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM kategori_menu WHERE id_kategori = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
            loadData();
        } catch (Exception e) {
            showError("Gagal menghapus kategori: " + e.getMessage());
        }
    }

    private JPanel buildForm(JTextField nameField) {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel label = new JLabel("Nama Kategori:");
        label.setAlignmentX(LEFT_ALIGNMENT);
        nameField.setAlignmentX(LEFT_ALIGNMENT);

        form.add(label);
        form.add(Box.createVerticalStrut(4));
        form.add(nameField);
        return form;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
