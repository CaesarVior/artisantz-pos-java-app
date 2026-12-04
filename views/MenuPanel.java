package views;

import config.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class MenuPanel extends JPanel {

    private static final int ACTION_COLUMN = 7;
    private static final String[] STATUS_OPTIONS = { "aktif", "nonaktif" };

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField;

    private record CategoryItem(long id, String name) {
        @Override
        public String toString() {
            return name;
        }
    }

    public MenuPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Judul di luar border tabel
        JLabel titleLabel = new JLabel("Daftar Menu");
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

        // Tabel Menu dengan kolom Aksi
        String[] columns = { "ID", "Nama Menu", "Kategori", "Harga", "Status", "Varian", "Deskripsi", "Aksi" };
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
                ? """
                  SELECT m.id_menu, m.nama_menu, COALESCE(k.nama_kategori, '-') AS nama_kategori,
                         m.harga, m.status, COALESCE(m.varian, '') AS varian, COALESCE(m.deskripsi, '') AS deskripsi
                  FROM menu m
                  LEFT JOIN kategori_menu k ON m.id_kategori = k.id_kategori
                  WHERE m.nama_menu LIKE ?
                     OR COALESCE(k.nama_kategori, '') LIKE ?
                     OR m.status LIKE ?
                     OR COALESCE(m.varian, '') LIKE ?
                     OR COALESCE(m.deskripsi, '') LIKE ?
                  ORDER BY m.id_menu
                  """
                : """
                  SELECT m.id_menu, m.nama_menu, COALESCE(k.nama_kategori, '-') AS nama_kategori,
                         m.harga, m.status, COALESCE(m.varian, '') AS varian, COALESCE(m.deskripsi, '') AS deskripsi
                  FROM menu m
                  LEFT JOIN kategori_menu k ON m.id_kategori = k.id_kategori
                  ORDER BY m.id_menu
                  """;

        tableModel.setRowCount(0);

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (hasKeyword) {
                String pattern = "%" + trimmed + "%";
                stmt.setString(1, pattern);
                stmt.setString(2, pattern);
                stmt.setString(3, pattern);
                stmt.setString(4, pattern);
                stmt.setString(5, pattern);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tableModel.addRow(new Object[] {
                            rs.getLong("id_menu"),
                            rs.getString("nama_menu"),
                            rs.getString("nama_kategori"),
                            rs.getBigDecimal("harga"),
                            rs.getString("status"),
                            rs.getString("varian"),
                            rs.getString("deskripsi"),
                            ""
                    });
                }
            }
        } catch (Exception e) {
            showError("Gagal memuat data menu: " + e.getMessage());
        }
    }

    private List<CategoryItem> fetchCategories() throws Exception {
        List<CategoryItem> list = new ArrayList<>();
        String sql = "SELECT id_kategori, nama_kategori FROM kategori_menu ORDER BY nama_kategori";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new CategoryItem(rs.getLong("id_kategori"), rs.getString("nama_kategori")));
            }
        }
        return list;
    }

    private void showAddDialog() {
        List<CategoryItem> categories;
        try {
            categories = fetchCategories();
        } catch (Exception e) {
            showError("Gagal memuat daftar kategori: " + e.getMessage());
            return;
        }

        if (categories.isEmpty()) {
            showError("Tambahkan minimal 1 kategori di halaman Kategori Menu terlebih dahulu.");
            return;
        }

        JTextField nameField = new JTextField(20);
        JComboBox<CategoryItem> categoryBox = new JComboBox<>(categories.toArray(new CategoryItem[0]));
        JTextField priceField = new JTextField(20);
        JComboBox<String> statusBox = new JComboBox<>(STATUS_OPTIONS);
        JTextField varianField = new JTextField(20);
        JTextField deskripsiField = new JTextField(20);

        JPanel form = buildForm(nameField, categoryBox, priceField, statusBox, varianField, deskripsiField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Tambah Menu",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        BigDecimal price = parsePrice(priceField.getText());
        CategoryItem category = (CategoryItem) categoryBox.getSelectedItem();
        String status = (String) statusBox.getSelectedItem();
        String varian = varianField.getText().trim();
        String deskripsi = deskripsiField.getText().trim();

        if (name.isEmpty() || price == null || category == null) {
            showError("Pastikan nama menu dan harga (angka >= 0) terisi dengan benar.");
            return;
        }

        String sql = "INSERT INTO menu (nama_menu, id_kategori, harga, status, varian, deskripsi) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setLong(2, category.id());
            stmt.setBigDecimal(3, price);
            stmt.setString(4, status);
            setNullableString(stmt, 5, varian);
            setNullableString(stmt, 6, deskripsi);
            stmt.executeUpdate();
            loadData();
        } catch (Exception e) {
            showError("Gagal menambah menu: " + e.getMessage());
        }
    }

    private void showEditDialog(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) {
            return;
        }

        List<CategoryItem> categories;
        try {
            categories = fetchCategories();
        } catch (Exception e) {
            showError("Gagal memuat daftar kategori: " + e.getMessage());
            return;
        }

        long id = (long) tableModel.getValueAt(row, 0);
        String currentName = (String) tableModel.getValueAt(row, 1);
        String currentCategory = (String) tableModel.getValueAt(row, 2);
        BigDecimal currentPrice = (BigDecimal) tableModel.getValueAt(row, 3);
        String currentStatus = (String) tableModel.getValueAt(row, 4);
        String currentVarian = (String) tableModel.getValueAt(row, 5);
        String currentDeskripsi = (String) tableModel.getValueAt(row, 6);

        JTextField nameField = new JTextField(currentName, 20);
        JComboBox<CategoryItem> categoryBox = new JComboBox<>(categories.toArray(new CategoryItem[0]));
        for (CategoryItem item : categories) {
            if (item.name().equals(currentCategory)) {
                categoryBox.setSelectedItem(item);
                break;
            }
        }
        JTextField priceField = new JTextField(currentPrice.toPlainString(), 20);
        JComboBox<String> statusBox = new JComboBox<>(STATUS_OPTIONS);
        statusBox.setSelectedItem(currentStatus);
        JTextField varianField = new JTextField(currentVarian, 20);
        JTextField deskripsiField = new JTextField(currentDeskripsi, 20);

        JPanel form = buildForm(nameField, categoryBox, priceField, statusBox, varianField, deskripsiField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Edit Menu",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        BigDecimal price = parsePrice(priceField.getText());
        CategoryItem category = (CategoryItem) categoryBox.getSelectedItem();
        String status = (String) statusBox.getSelectedItem();
        String varian = varianField.getText().trim();
        String deskripsi = deskripsiField.getText().trim();

        if (name.isEmpty() || price == null || category == null) {
            showError("Pastikan nama menu dan harga (angka >= 0) terisi dengan benar.");
            return;
        }

        String sql = "UPDATE menu SET nama_menu = ?, id_kategori = ?, harga = ?, status = ?, varian = ?, deskripsi = ? WHERE id_menu = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setLong(2, category.id());
            stmt.setBigDecimal(3, price);
            stmt.setString(4, status);
            setNullableString(stmt, 5, varian);
            setNullableString(stmt, 6, deskripsi);
            stmt.setLong(7, id);
            stmt.executeUpdate();
            loadData();
        } catch (Exception e) {
            showError("Gagal mengubah menu: " + e.getMessage());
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
                "Hapus menu \"" + name + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM menu WHERE id_menu = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
            loadData();
        } catch (Exception e) {
            showError("Gagal menghapus menu: " + e.getMessage());
        }
    }

    private JPanel buildForm(
            JTextField nameField,
            JComboBox<CategoryItem> categoryBox,
            JTextField priceField,
            JComboBox<String> statusBox,
            JTextField varianField,
            JTextField deskripsiField) {

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        addFormField(form, "Nama Menu:", nameField);
        addFormField(form, "Kategori:", categoryBox);
        addFormField(form, "Harga:", priceField);
        addFormField(form, "Status:", statusBox);
        addFormField(form, "Varian (opsional):", varianField);
        addFormField(form, "Deskripsi (opsional):", deskripsiField);

        return form;
    }

    private void addFormField(JPanel form, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setAlignmentX(LEFT_ALIGNMENT);
        field.setAlignmentX(LEFT_ALIGNMENT);

        form.add(label);
        form.add(Box.createVerticalStrut(4));
        form.add(field);
        form.add(Box.createVerticalStrut(8));
    }

    private void setNullableString(PreparedStatement stmt, int index, String value) throws Exception {
        if (value == null || value.isEmpty()) {
            stmt.setNull(index, Types.VARCHAR);
        } else {
            stmt.setString(index, value);
        }
    }

    private BigDecimal parsePrice(String raw) {
        try {
            BigDecimal value = new BigDecimal(raw.trim());
            return value.compareTo(BigDecimal.ZERO) >= 0 ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
