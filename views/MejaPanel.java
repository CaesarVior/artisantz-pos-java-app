package views;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public class MejaPanel extends JPanel {
    private final DefaultTableModel tableModel;
    private final JLabel statusLabel;

    public MejaPanel() {
        super(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"ID Meja", "Kode Meja", "Status", "Updated At"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Muat Ulang");
        refreshButton.addActionListener(event -> loadMeja());
        statusLabel = new JLabel("Menghubungkan ke database...");
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.add(refreshButton);
        footer.add(statusLabel);
        add(footer, BorderLayout.SOUTH);

        loadMeja();
    }

    private void loadMeja() {
        statusLabel.setText("Memuat data meja...");
        new SwingWorker<List<Meja>, Void>() {
            @Override
            protected List<Meja> doInBackground() throws SQLException {
                Meja.createTableIfNotExists();
                return Meja.getAll();
            }

            @Override
            protected void done() {
                try {
                    List<Meja> mejas = get();
                    tableModel.setRowCount(0);
                    for (Meja meja : mejas) {
                        tableModel.addRow(new Object[]{
                            meja.getIdMeja(),
                            meja.getKodeMeja(),
                            meja.getStatus(),
                            meja.getUpdatedAt()
                        });
                    }
                    statusLabel.setText("Berhasil memuat " + mejas.size() + " meja.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    statusLabel.setText("Pemuatan data meja terganggu.");
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    statusLabel.setText("Gagal memuat data meja: " + cause.getMessage());
                }
            }
        }.execute();
    }
}
