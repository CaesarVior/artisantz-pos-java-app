package views;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import model.Pembeli;
import repository.ReadRepository;

public class PembeliPanel extends JPanel implements NavigablePage {

    private final ReadRepository<Pembeli> repository;
    private final DefaultTableModel tableModel;
    private final JLabel statusLabel;
    private final JButton refreshButton;

    public PembeliPanel(ReadRepository<Pembeli> repository) {
        super(new BorderLayout(0, 10));
        this.repository = repository;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = { "ID Pembeli", "Nama Pembeli", "No. HP", "Email" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);

        refreshButton = new JButton("Muat Ulang");
        refreshButton.addActionListener(event -> refresh());
        statusLabel = new JLabel("Siap memuat data pembeli.");
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.add(refreshButton);
        footer.add(statusLabel);
        add(footer, BorderLayout.SOUTH);
    }

    @Override
    public String getTitle() {
        return "Pembeli";
    }

    @Override
    public JComponent getView() {
        return this;
    }

    @Override
    public void refresh() {
        statusLabel.setText("Memuat data pembeli...");
        refreshButton.setEnabled(false);

        new SwingWorker<List<Pembeli>, Void>() {
            @Override
            protected List<Pembeli> doInBackground() throws Exception {
                return repository.findAll();
            }

            @Override
            protected void done() {
                refreshButton.setEnabled(true);
                try {
                    List<Pembeli> pembelis = get();
                    tableModel.setRowCount(0);
                    for (Pembeli pembeli : pembelis) {
                        tableModel.addRow(new Object[] {
                                pembeli.idPembeli(),
                                pembeli.namaPembeli(),
                                pembeli.noHp(),
                                pembeli.email()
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
