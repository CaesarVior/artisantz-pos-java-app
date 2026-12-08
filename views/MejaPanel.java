package views;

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
import model.Meja;
import repository.CrudRepository;

public class MejaPanel extends JPanel implements NavigablePage {

    private static final int ACTION_COLUMN = 4;
    private static final String[] STATUS_OPTIONS = { "tersedia", "terisi", "reserved" };

    private final CrudRepository<Meja> repository;
    private final DefaultTableModel tableModel;
    private final JTextField searchField;

    public MejaPanel(CrudRepository<Meja> repository) {
        this.repository = repository;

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
        return "Meja";
    }

    @Override
    public JComponent getView() {
        return this;
    }

    @Override
    public void refresh() {
        loadMeja(searchField.getText());
    }

    private void loadMeja(String keyword) {
        tableModel.setRowCount(0);
        try {
            List<Meja> items = repository.search(keyword);
            for (Meja meja : items) {
                tableModel.addRow(new Object[] {
                        meja.idMeja(),
                        meja.kodeMeja(),
                        meja.status(),
                        meja.updatedAt(),
                        ""
                });
            }
        } catch (Exception e) {
            showError("Gagal memuat data meja: " + e.getMessage());
        }
    }

    private void showAddDialog() {
        JTextField kodeField = new JTextField(20);
        JComboBox<String> statusBox = new JComboBox<>(STATUS_OPTIONS);

        int result = JOptionPane.showConfirmDialog(
                this, buildForm(kodeField, statusBox), "Tambah Meja",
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

        try {
            repository.insert(new Meja(0, kode, status, null));
            refresh();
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

        int result = JOptionPane.showConfirmDialog(
                this, buildForm(kodeField, statusBox), "Edit Meja",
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

        try {
            repository.update(new Meja(id, kode, status, null));
            refresh();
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

        try {
            repository.delete(id);
            refresh();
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
