package views;

import config.ConnectionProvider;
import config.DatabaseConnection;
import java.util.ArrayList;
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

public class MainFrame extends JFrame {

    private static final int SIDEBAR_WIDTH = 180;

    private final JSplitPane splitPane;
    private final CategoryPanel categoryPanel;
    private final MenuPanel menuPanel;
    private final MejaPanel mejaPanel;
    private final PembeliPanel pembeliPanel;
    private final Transaksi transaksiPanel;
    private final DetailTransaksi detailTransaksiPanel;
    private final FramePembayaran pembayaranFrame;
    private final FrameUserLog userLogFrame;
    private final JComponent pembayaranPanel;
    private final JComponent userLogPanel;
    private final JButton[] navButtons;
    private JButton pembayaranNavButton;

    setTitle("Artisantz POS");
        setSize(1050, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

        JLabel brandLabel = new JLabel("Artisantz POS");
        brandLabel.setAlignmentX(LEFT_ALIGNMENT);

        JButton categoryNavButton = createNavButton("Kategori Menu");
        JButton menuNavButton = createNavButton("Daftar Menu");
        JButton mejaNavButton = createNavButton("Meja");
        JButton pembeliNavButton = createNavButton("Pembeli");
        JButton transaksiNavButton = createNavButton("Transaksi Baru");
        JButton detailTransaksiNavButton = createNavButton("Detail Transaksi");
        pembayaranNavButton = createNavButton("Pembayaran");
        JButton userLogNavButton = createNavButton("User & Log");

        navButtons = new JButton[] {
                categoryNavButton,
                menuNavButton,
                mejaNavButton,
                pembeliNavButton,
                transaksiNavButton,
                detailTransaksiNavButton,
                pembayaranNavButton,
                userLogNavButton
        };

        sidebar.add(brandLabel);
        sidebar.add(Box.createVerticalStrut(16));

        for (NavigablePage page : pages) {
            JButton button = new JButton(page.getTitle());
            button.setAlignmentX(LEFT_ALIGNMENT);
            button.addActionListener(e -> showPage(page, button));
            navButtons.add(button);
            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(8));
        }
        sidebar.add(Box.createVerticalGlue());

        // Panel konten
        categoryPanel = new CategoryPanel();
        menuPanel = new MenuPanel();
        mejaPanel = new MejaPanel();
        pembeliPanel = new PembeliPanel();
        transaksiPanel = new Transaksi();
        detailTransaksiPanel = new DetailTransaksi();
        pembayaranFrame = new FramePembayaran();
        pembayaranPanel = extractContent(pembayaranFrame);
        userLogFrame = new FrameUserLog();
        userLogPanel = extractContent(userLogFrame);
        transaksiPanel.setOnConfirmed(() -> {
            pembayaranFrame.loadData();
            userLogFrame.loadData();
            showPage(pembayaranPanel, pembayaranNavButton);
        });

        // JSplitPane memisahkan sidebar kiri dan konten kanan (murni javax.swing)
        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sidebar, categoryPanel);
        splitPane.setDividerLocation(SIDEBAR_WIDTH);
        splitPane.setDividerSize(4);
        splitPane.setEnabled(false);

        categoryNavButton.addActionListener(e -> {
            categoryPanel.loadData();
            showPage(categoryPanel, categoryNavButton);
        });
        menuNavButton.addActionListener(e -> {
            menuPanel.loadData();
            showPage(menuPanel, menuNavButton);
        });
        mejaNavButton.addActionListener(e -> {
            showPage(mejaPanel, mejaNavButton);
        });
        pembeliNavButton.addActionListener(e -> {
            showPage(pembeliPanel, pembeliNavButton);
        });
        transaksiNavButton.addActionListener(e -> {
            transaksiPanel.loadData();
            showPage(transaksiPanel, transaksiNavButton);
        });
        detailTransaksiNavButton.addActionListener(e -> {
            detailTransaksiPanel.loadData();
            showPage(detailTransaksiPanel, detailTransaksiNavButton);
        });
        pembayaranNavButton.addActionListener(e -> {
            pembayaranFrame.loadData();
            showPage(pembayaranPanel, pembayaranNavButton);
        });
        userLogNavButton.addActionListener(e -> {
            userLogFrame.loadData();
            showPage(userLogPanel, userLogNavButton);
        });

        setContentPane(splitPane);
        showPage(firstPage, navButtons.get(0));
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

            CrudRepository<KategoriMenu> kategoriRepo = new JdbcKategoriRepository(db);
            CrudRepository<MenuItem> menuRepo = new JdbcMenuRepository(db);
            CrudRepository<Meja> mejaRepo = new JdbcMejaRepository(db);

            List<NavigablePage> pages = List.of(
                    new CategoryPanel(kategoriRepo),
                    new MenuPanel(menuRepo, kategoriRepo),
                    new MejaPanel(mejaRepo),
                    new PembeliPanel(new JdbcPembeliRepository(db)),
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
