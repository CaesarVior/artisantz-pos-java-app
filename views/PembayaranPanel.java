package views;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import model.Pembayaran;
import model.PembayaranDigital;
import model.PembayaranTunai;
import repository.ReadRepository;

public class PembayaranPanel extends JPanel implements NavigablePage {

    private final ReadRepository<PembayaranTunai> tunaiRepository;
    private final ReadRepository<PembayaranDigital> digitalRepository;
    private final DefaultTableModel tunaiModel;
    private final DefaultTableModel digitalModel;
    private final JLabel statusLabel;
    private final JButton refreshButton;

    public PembayaranPanel(
            ReadRepository<PembayaranTunai> tunaiRepository,
            ReadRepository<PembayaranDigital> digitalRepository) {
        super(new BorderLayout());
        this.tunaiRepository = tunaiRepository;
        this.digitalRepository = digitalRepository;

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel tunaiLabel = new JLabel("Pembayaran Tunai", SwingConstants.CENTER);
        tunaiLabel.setFont(new Font("Arial", Font.BOLD, 16));
        tunaiLabel.setAlignmentX(CENTER_ALIGNMENT);

        String[] tunaiColumns = {
                "ID Pembayaran", "ID Transaksi", "Nominal", "Uang Diterima",
                "Status", "Waktu Pembayaran", "ID Kasir"
        };
        tunaiModel = createTableModel(tunaiColumns);
        JScrollPane tunaiScroll = new JScrollPane(new JTable(tunaiModel));
        tunaiScroll.setPreferredSize(new Dimension(950, 220));

        JLabel digitalLabel = new JLabel("Pembayaran Digital", SwingConstants.CENTER);
        digitalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        digitalLabel.setAlignmentX(CENTER_ALIGNMENT);

        String[] digitalColumns = {
                "ID Pembayaran", "ID Transaksi", "Metode Digital", "No. Referensi",
                "Nominal", "Status", "Waktu Pembayaran", "ID Kasir"
        };
        digitalModel = createTableModel(digitalColumns);
        JScrollPane digitalScroll = new JScrollPane(new JTable(digitalModel));
        digitalScroll.setPreferredSize(new Dimension(950, 220));

        contentPanel.add(tunaiLabel);
        contentPanel.add(tunaiScroll);
        contentPanel.add(digitalLabel);
        contentPanel.add(digitalScroll);
        add(contentPanel, BorderLayout.CENTER);

        refreshButton = new JButton("Muat Ulang");
        refreshButton.addActionListener(event -> refresh());
        statusLabel = new JLabel("Siap memuat data pembayaran.");
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.add(refreshButton);
        footer.add(statusLabel);
        add(footer, BorderLayout.SOUTH);
    }

    @Override
    public String getTitle() {
        return "Pembayaran";
    }

    @Override
    public JComponent getView() {
        return this;
    }

    @Override
    public void refresh() {
        statusLabel.setText("Memuat data pembayaran...");
        refreshButton.setEnabled(false);

        new SwingWorker<PaymentSnapshot, Void>() {
            @Override
            protected PaymentSnapshot doInBackground() throws Exception {
                return new PaymentSnapshot(tunaiRepository.findAll(), digitalRepository.findAll());
            }

            @Override
            protected void done() {
                refreshButton.setEnabled(true);
                try {
                    PaymentSnapshot data = get();
                    populateTable(tunaiModel, data.cashPayments());
                    populateTable(digitalModel, data.digitalPayments());
                    statusLabel.setText("Berhasil memuat " + data.cashPayments().size()
                            + " pembayaran tunai dan " + data.digitalPayments().size()
                            + " pembayaran digital.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    statusLabel.setText("Pemuatan data pembayaran terganggu.");
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    statusLabel.setText("Gagal memuat data pembayaran: " + cause.getMessage());
                }
            }
        }.execute();
    }

    private static void populateTable(DefaultTableModel model, List<? extends Pembayaran> payments) {
        model.setRowCount(0);
        for (Pembayaran payment : payments) {
            model.addRow(payment.toTableRow());
        }
    }

    private static DefaultTableModel createTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private record PaymentSnapshot(
            List<PembayaranTunai> cashPayments,
            List<PembayaranDigital> digitalPayments) {
    }
}
