package views;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.TransaksiLog;
import model.User;
import repository.ReadRepository;

public class UserLogPanel extends JPanel implements NavigablePage {

    private final ReadRepository<User> userRepository;
    private final ReadRepository<TransaksiLog> logRepository;
    private final DefaultTableModel userModel;
    private final DefaultTableModel logModel;

    public UserLogPanel(
            ReadRepository<User> userRepository,
            ReadRepository<TransaksiLog> logRepository) {
        super(new BorderLayout());
        this.userRepository = userRepository;
        this.logRepository = logRepository;

        JPanel mainPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] userColumns = { "ID User", "Nama", "Email", "Role", "Status" };
        userModel = createReadOnlyModel(userColumns);
        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.setBorder(BorderFactory.createTitledBorder("Data User"));
        userPanel.add(new JScrollPane(new JTable(userModel)), BorderLayout.CENTER);

        String[] logColumns = { "ID Log", "Waktu", "Nama User", "Aktivitas", "Keterangan" };
        logModel = createReadOnlyModel(logColumns);
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(BorderFactory.createTitledBorder("Log Transaksi"));
        logPanel.add(new JScrollPane(new JTable(logModel)), BorderLayout.CENTER);

        mainPanel.add(userPanel);
        mainPanel.add(logPanel);

        add(mainPanel, BorderLayout.CENTER);
        add(new JLabel("Data dimuat dari database."), BorderLayout.SOUTH);
    }

    @Override
    public String getTitle() {
        return "User & Log";
    }

    @Override
    public JComponent getView() {
        return this;
    }

    @Override
    public void refresh() {
        try {
            userModel.setRowCount(0);
            for (User user : userRepository.findAll()) {
                userModel.addRow(new Object[] {
                        user.id(),
                        user.name(),
                        user.email(),
                        user.role(),
                        user.statusLabel()
                });
            }

            logModel.setRowCount(0);
            for (TransaksiLog log : logRepository.findAll()) {
                logModel.addRow(new Object[] {
                        log.idLog(),
                        log.waktu(),
                        log.namaUser(),
                        log.aksi(),
                        log.keterangan()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat data user dan log: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static DefaultTableModel createReadOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
