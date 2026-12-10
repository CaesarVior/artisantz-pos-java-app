package views;

import java.math.BigDecimal;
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
import model.KategoriMenu;
import model.MenuItem;
import repository.CrudRepository;
import repository.ReadRepository;

public class MenuPanel extends JPanel implements NavigablePage {

    private static final int ACTION_COLUMN = 7;
    private static final String[] STATUS_OPTIONS = { "aktif", "nonaktif" };

    private final CrudRepository<MenuItem> menuRepository;
    private final ReadRepository<KategoriMenu> kategoriRepository;
    private final DefaultTableModel tableModel;
    private final JTextField searchField;

    public MenuPanel(CrudRepository<MenuItem> menuRepository, ReadRepository<KategoriMenu> kategoriRepository) {
        this.menuRepository = menuRepository;
        this.kategoriRepository = kategoriRepository;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titleLabel = new JLabel("Daftar Menu");
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);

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

        String[] columns = { "ID", "Nama Menu", "Kategori", "Harga", "Status", "Varian", "Deskripsi", "Aksi" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == ACTION_COLUMN;
            }
        };
        JTable table = new JTable(tableModel);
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
    }

    @Override
    public String getTitle() {
        return "Daftar Menu";
    }

    @Override
    public JComponent getView() {
        return this;
    }

    @Override
    public void refresh() {
        loadData(searchField.getText());
    }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        try {
            List<MenuItem> items = menuRepository.search(keyword);
            for (MenuItem item : items) {
                tableModel.addRow(new Object[] {
                        item.id(),
                        item.namaMenu(),
                        item.namaKategori(),
                        item.harga(),
                        item.status(),
                        item.varian(),
                        item.deskripsi(),
                        ""
                });
            }
        } catch (Exception e) {
            showError("Gagal memuat data menu: " + e.getMessage());
        }
    }

    private void showAddDialog() {
        List<KategoriMenu> categories;
        try {
            categories = kategoriRepository.findAll();
        } catch (Exception e) {
            showError("Gagal memuat daftar kategori: " + e.getMessage());
            return;
        }

        if (categories.isEmpty()) {
            showError("Tambahkan minimal 1 kategori di halaman Kategori Menu terlebih dahulu.");
            return;
        }

        JTextField nameField = new JTextField(20);
        JComboBox<KategoriMenu> categoryBox = new JComboBox<>(categories.toArray(new KategoriMenu[0]));
        JTextField priceField = new JTextField(20);
        NumericInputFilter.install(priceField, this, "Harga", true);
        JComboBox<String> statusBox = new JComboBox<>(STATUS_OPTIONS);
        JTextField varianField = new JTextField(20);
        JTextField deskripsiField = new JTextField(20);

        int result = JOptionPane.showConfirmDialog(
                this,
                buildForm(nameField, categoryBox, priceField, statusBox, varianField, deskripsiField),
                "Tambah Menu",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        MenuItem menu = buildMenuFromForm(0, nameField, categoryBox, priceField, statusBox, varianField, deskripsiField);
        if (menu == null) {
            return;
        }

        try {
            menuRepository.insert(menu);
            refresh();
        } catch (Exception e) {
            showError("Gagal menambah menu: " + e.getMessage());
        }
    }

    private void showEditDialog(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) {
            return;
        }

        List<KategoriMenu> categories;
        try {
            categories = kategoriRepository.findAll();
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
        JComboBox<KategoriMenu> categoryBox = new JComboBox<>(categories.toArray(new KategoriMenu[0]));
        for (KategoriMenu item : categories) {
            if (item.namaKategori().equals(currentCategory)) {
                categoryBox.setSelectedItem(item);
                break;
            }
        }
        JTextField priceField = new JTextField(currentPrice.toPlainString(), 20);
        NumericInputFilter.install(priceField, this, "Harga", true);
        JComboBox<String> statusBox = new JComboBox<>(STATUS_OPTIONS);
        statusBox.setSelectedItem(currentStatus);
        JTextField varianField = new JTextField(currentVarian, 20);
        JTextField deskripsiField = new JTextField(currentDeskripsi, 20);

        int result = JOptionPane.showConfirmDialog(
                this,
                buildForm(nameField, categoryBox, priceField, statusBox, varianField, deskripsiField),
                "Edit Menu",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        MenuItem menu = buildMenuFromForm(id, nameField, categoryBox, priceField, statusBox, varianField, deskripsiField);
        if (menu == null) {
            return;
        }

        try {
            menuRepository.update(menu);
            refresh();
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

        try {
            menuRepository.delete(id);
            refresh();
        } catch (Exception e) {
            showError("Gagal menghapus menu: " + e.getMessage());
        }
    }

    private MenuItem buildMenuFromForm(
            long id,
            JTextField nameField,
            JComboBox<KategoriMenu> categoryBox,
            JTextField priceField,
            JComboBox<String> statusBox,
            JTextField varianField,
            JTextField deskripsiField) {

        String name = nameField.getText().trim();
        BigDecimal price = parsePrice(priceField.getText());
        KategoriMenu category = (KategoriMenu) categoryBox.getSelectedItem();
        String status = (String) statusBox.getSelectedItem();
        String varian = varianField.getText().trim();
        String deskripsi = deskripsiField.getText().trim();

        if (name.isEmpty() || price == null || category == null) {
            showError("Pastikan nama menu dan harga (angka >= 0) terisi dengan benar.");
            return null;
        }

        return new MenuItem(id, name, category.id(), category.namaKategori(), price, status, varian, deskripsi);
    }

    private JPanel buildForm(
            JTextField nameField,
            JComboBox<KategoriMenu> categoryBox,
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
