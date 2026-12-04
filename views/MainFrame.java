package views;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;

public class MainFrame extends JFrame {

    private final JSplitPane splitPane;
    private final CategoryPanel categoryPanel;
    private final MenuPanel menuPanel;
    private final JButton categoryNavButton;
    private final JButton menuNavButton;

    public MainFrame() {
        setTitle("Artisantz POS");
        setSize(900, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Sidebar navigasi kiri (100% Swing)
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

        JLabel brandLabel = new JLabel("Artisantz POS");
        brandLabel.setAlignmentX(LEFT_ALIGNMENT);

        categoryNavButton = new JButton("Kategori Menu");
        categoryNavButton.setAlignmentX(LEFT_ALIGNMENT);

        menuNavButton = new JButton("Daftar Menu");
        menuNavButton.setAlignmentX(LEFT_ALIGNMENT);

        sidebar.add(brandLabel);
        sidebar.add(Box.createVerticalStrut(16));
        sidebar.add(categoryNavButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(menuNavButton);
        sidebar.add(Box.createVerticalGlue());

        // Dua panel konten terpisah
        categoryPanel = new CategoryPanel();
        menuPanel = new MenuPanel();

        // JSplitPane memisahkan sidebar kiri dan konten kanan (murni javax.swing)
        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sidebar, categoryPanel);
        splitPane.setDividerLocation(180);
        splitPane.setDividerSize(4);
        splitPane.setEnabled(false);

        categoryNavButton.addActionListener(e -> showCategoryPage());
        menuNavButton.addActionListener(e -> showMenuPage());

        setContentPane(splitPane);
        showCategoryPage();
    }

    private void showCategoryPage() {
        categoryPanel.loadData();
        splitPane.setRightComponent(categoryPanel);
        splitPane.setDividerLocation(180);
        categoryNavButton.setEnabled(false);
        menuNavButton.setEnabled(true);
    }

    private void showMenuPage() {
        menuPanel.loadData();
        splitPane.setRightComponent(menuPanel);
        splitPane.setDividerLocation(180);
        categoryNavButton.setEnabled(true);
        menuNavButton.setEnabled(false);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
