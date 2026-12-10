package views;

import config.ConnectionProvider;
import config.DatabaseConnection;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import model.KategoriMenu;
import model.Meja;
import model.MenuItem;
import repository.CrudRepository;
import repository.JdbcDetailTransaksiRepository;
import repository.JdbcKategoriRepository;
import repository.JdbcMejaRepository;
import repository.JdbcMenuRepository;
import repository.JdbcPembayaranDigitalRepository;
import repository.JdbcPembayaranTunaiRepository;
import repository.JdbcPembeliRepository;
import repository.JdbcTransaksiLogRepository;
import repository.JdbcUserRepository;
import service.HttpOcrService;
import service.OcrService;

public class MainFrame extends JFrame {

    private static final int SIDEBAR_WIDTH = 180;

    private final JSplitPane splitPane;
    private final JButton[] navButtons;

    public MainFrame(List<NavigablePage> pages) {
        setTitle("Artisantz POS");
        setSize(1050, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

        JLabel brandLabel = new JLabel("Artisantz POS");
        brandLabel.setAlignmentX(LEFT_ALIGNMENT);

        sidebar.add(brandLabel);
        sidebar.add(Box.createVerticalStrut(16));

        navButtons = new JButton[pages.size()];
        for (int i = 0; i < pages.size(); i++) {
            NavigablePage page = pages.get(i);
            JButton button = createNavButton(page.getTitle());
            navButtons[i] = button;
            int pageIndex = i;
            button.addActionListener(e -> showPage(pages.get(pageIndex), button));
            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(8));
        }

        sidebar.add(Box.createVerticalGlue());

        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sidebar, pages.get(0).getView());
        splitPane.setDividerLocation(SIDEBAR_WIDTH);
        splitPane.setDividerSize(4);
        splitPane.setEnabled(false);

        setContentPane(splitPane);
        showPage(pages.get(0), navButtons[0]);
    }

    private JButton createNavButton(String title) {
        JButton button = new JButton(title);
        button.setAlignmentX(LEFT_ALIGNMENT);
        return button;
    }

    private void showPage(NavigablePage page, JButton activeButton) {
        page.refresh();
        splitPane.setRightComponent(page.getView());
        splitPane.setDividerLocation(SIDEBAR_WIDTH);
        for (JButton button : navButtons) {
            button.setEnabled(button != activeButton);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ConnectionProvider db = new DatabaseConnection();
            OcrService ocrService = new HttpOcrService();

            CrudRepository<KategoriMenu> kategoriRepo = new JdbcKategoriRepository(db);
            CrudRepository<MenuItem> menuRepo = new JdbcMenuRepository(db);
            CrudRepository<Meja> mejaRepo = new JdbcMejaRepository(db);

            List<NavigablePage> pages = List.of(
                    new CategoryPanel(kategoriRepo),
                    new MenuPanel(menuRepo, kategoriRepo),
                    new MejaPanel(mejaRepo),
                    new PembeliPanel(new JdbcPembeliRepository(db)),
                    new Transaksi(db, ocrService),
                    new DetailTransaksi(new JdbcDetailTransaksiRepository(db)),
                    new PembayaranPanel(
                            new JdbcPembayaranTunaiRepository(db),
                            new JdbcPembayaranDigitalRepository(db)),
                    new UserLogPanel(
                            new JdbcUserRepository(db),
                            new JdbcTransaksiLogRepository(db)));

            MainFrame frame = new MainFrame(pages);
            frame.setVisible(true);
        });
    }
}