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

public class PembeliPanel extends JPanel {
    private final DefaultTableModel tableModel;
    private final JLabel statusLabel;

    public PembeliPanel() {
        super(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"ID Pembeli", "Nama Pembeli", "No. HP", "Email"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Muat Ulang");
        refreshButton.addActionListener(event -> loadPembeli());
        statusLabel = new JLabel("Menghubungkan ke database...");
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.add(refreshButton);
        footer.add(statusLabel);
        add(footer, BorderLayout.SOUTH);

        loadPembeli();
    }

    private void loadPembeli() {
        statusLabel.setText("Memuat data pembeli...");
        new SwingWorker<List<Pembeli>, Void>() {
            @Override
            protected List<Pembeli> doInBackground() throws SQLException {
                Pembeli.createTableIfNotExists();
                return Pembeli.getAll();
            }

            @Override
            protected void done() {
                try {
                    List<Pembeli> pembelis = get();
                    tableModel.setRowCount(0);
                    for (Pembeli pembeli : pembelis) {
                        tableModel.addRow(new Object[]{
                            pembeli.getIdPembeli(),
                            pembeli.getNamaPembeli(),
                            pembeli.getNoHp(),
                            pembeli.getEmail()
                        });
                    }
                    statusLabel.setText("Berhasil memuat " + pembelis.size() + " pembeli.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    statusLabel.setText("Pemuatan data pembeli terganggu.");
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    statusLabel.setText("Gagal memuat data pembeli: " + cause.getMessage());
                }
            }
        }.execute();
    }
}
