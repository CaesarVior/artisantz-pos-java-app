package views;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;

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

    public MainFrame() {
        setTitle("Artisantz POS");
        setSize(1050, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Sidebar navigasi kiri (100% Swing)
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
        for (JButton button : navButtons) {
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
        showPage(categoryPanel, categoryNavButton);
    }

    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(LEFT_ALIGNMENT);
        return button;
    }

    private JComponent extractContent(JFrame sourceFrame) {
        JComponent content = (JComponent) sourceFrame.getContentPane();
        sourceFrame.dispose();
        return content;
    }

    private void showPage(JComponent panel, JButton activeButton) {
        splitPane.setRightComponent(panel);
        splitPane.setDividerLocation(SIDEBAR_WIDTH);
        for (JButton button : navButtons) {
            button.setEnabled(button != activeButton);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}

