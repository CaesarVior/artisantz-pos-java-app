package views;

import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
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
import repository.CrudRepository;

public class CategoryPanel extends JPanel implements NavigablePage {

    private static final int ACTION_COLUMN = 2;

    private final CrudRepository<KategoriMenu> repository;
    private final DefaultTableModel tableModel;
    private final JTextField searchField;

    public CategoryPanel(CrudRepository<KategoriMenu> repository) {
        this.repository = repository;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titleLabel = new JLabel("Kategori Menu");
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

        String[] columns = { "ID", "Nama Kategori", "Aksi" };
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
        return "Kategori Menu";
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
            List<KategoriMenu> items = repository.search(keyword);
            for (KategoriMenu item : items) {
                tableModel.addRow(new Object[] { item.id(), item.namaKategori(), "" });
            }
        } catch (Exception e) {
            showError("Gagal memuat data kategori: " + e.getMessage());
        }
    }

    private void showAddDialog() {
        JTextField nameField = new JTextField(20);
        int result = JOptionPane.showConfirmDialog(
                this, buildForm(nameField), "Tambah Kategori Menu",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showError("Nama kategori tidak boleh kosong.");
            return;
        }

        try {
            repository.insert(new KategoriMenu(0, name));
            refresh();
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
        int result = JOptionPane.showConfirmDialog(
                this, buildForm(nameField), "Edit Kategori Menu",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String newName = nameField.getText().trim();
        if (newName.isEmpty()) {
            showError("Nama kategori tidak boleh kosong.");
            return;
        }

        try {
            repository.update(new KategoriMenu(id, newName));
            refresh();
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

        try {
            repository.delete(id);
            refresh();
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
