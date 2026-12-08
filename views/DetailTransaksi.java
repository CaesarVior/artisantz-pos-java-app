package views;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import model.DetailTransaksiItem;
import repository.SearchableRepository;

public class DetailTransaksi extends JPanel implements NavigablePage {

    private final SearchableRepository<DetailTransaksiItem> repository;
    private final DefaultTableModel tableModel;
    private final JTextField searchField;
    private final JLabel statusLabel;
    private final JButton refreshButton;

    public DetailTransaksi(SearchableRepository<DetailTransaksiItem> repository) {
        super(new BorderLayout(0, 10));
        this.repository = repository;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titleLabel = new JLabel("Detail Transaksi");
        titleLabel.setFont(titleLabel.getFont().deriveFont(titleLabel.getFont().getStyle() | Font.BOLD, 16f));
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

        statusLabel = new JLabel("Siap memuat detail transaksi.");
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.add(statusLabel);
        add(footer, BorderLayout.SOUTH);
    }

    @Override
    public String getTitle() {
        return "Detail Transaksi";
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
        statusLabel.setText("Memuat data detail transaksi...");
        refreshButton.setEnabled(false);
        String normalizedKeyword = keyword == null ? "" : keyword.trim();

        new SwingWorker<List<DetailTransaksiItem>, Void>() {
            @Override
            protected List<DetailTransaksiItem> doInBackground() throws Exception {
                return repository.search(normalizedKeyword);
            }

            @Override
            protected void done() {
                refreshButton.setEnabled(true);
                try {
                    List<DetailTransaksiItem> items = get();
                    tableModel.setRowCount(0);
                    for (DetailTransaksiItem item : items) {
                        tableModel.addRow(item.toTableRow());
                    }
                    statusLabel.setText(normalizedKeyword.isEmpty()
                            ? "Berhasil memuat " + items.size() + " detail transaksi."
                            : "Ditemukan " + items.size() + " detail transaksi.");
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
}
