package views;

import config.ConnectionProvider;
import config.DatabaseConnection;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JComponent;
import javax.swing.table.DefaultTableModel;

public class Transaksi extends JPanel implements NavigablePage {

    private record CustomerItem(long id, String name) {
        @Override
        public String toString() {
            return id == 0 ? "-- Customer Baru --" : name;
        }
    }

    private record TableItem(long id, String code) {
        @Override
        public String toString() {
            return code;
        }
    }

    private record MenuItem(long id, String name, BigDecimal price) {
        @Override
        public String toString() {
            return name + " - " + price;
        }
    }

    private final JComboBox<CustomerItem> customerBox;
    private final JTextField customerNameField;
    private final JTextField customerPhoneField;
    private final JTextField customerEmailField;
    private final JComboBox<TableItem> tableBox;
    private final JComboBox<MenuItem> menuBox;
    private final JTextField quantityField;
    private final JComboBox<String> paymentBox;
    private final JTextField cashField;
    private final JLabel splitCashLabel;
    private final JTextField splitCashField;
    private final JLabel splitDigitalAmountLabel;
    private final JTextField splitDigitalAmountField;
    private final JComboBox<String> digitalMethodBox;
    private final JTextField referenceField;
    private final DefaultTableModel cartModel;
    private final JLabel totalLabel;
    private final JButton confirmButton;
    private final ConnectionProvider connectionProvider;
    private Runnable onConfirmed = () -> {};

    public Transaksi() {
        this(new DatabaseConnection());
    }

    public Transaksi(ConnectionProvider connectionProvider) {
        super(new BorderLayout(12, 12));
        this.connectionProvider = connectionProvider;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Transaksi"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        customerBox = new JComboBox<>();
        customerNameField = new JTextField(18);
        customerPhoneField = new JTextField(18);
        customerEmailField = new JTextField(18);
        tableBox = new JComboBox<>();
        menuBox = new JComboBox<>();
        quantityField = new JTextField("1", 5);
        paymentBox = new JComboBox<>(new String[] { "Tunai", "Digital", "Split Payment" });
        cashField = new JTextField("0", 12);
        splitCashField = new JTextField("0", 12);
        splitDigitalAmountField = new JTextField("0", 12);
        digitalMethodBox = new JComboBox<>(new String[] { "QRIS", "Debit", "Kartu Kredit", "E-Wallet" });
        referenceField = new JTextField(16);

        addFormRow(formPanel, c, 0, "Customer:", customerBox);
        addFormRow(formPanel, c, 1, "Nama Customer Baru:", customerNameField);
        addFormRow(formPanel, c, 2, "No. HP:", customerPhoneField);
        addFormRow(formPanel, c, 3, "Email:", customerEmailField);
        addFormRow(formPanel, c, 4, "Meja:", tableBox);
        addFormRow(formPanel, c, 5, "Menu:", menuBox);
        addFormRow(formPanel, c, 6, "Jumlah:", quantityField);
        addFormRow(formPanel, c, 7, "Pembayaran:", paymentBox);
        addFormRow(formPanel, c, 8, "Uang Diterima:", cashField);
        addFormRow(formPanel, c, 9, "Metode Digital:", digitalMethodBox);
        addFormRow(formPanel, c, 10, "No. Referensi:", referenceField);
        splitCashLabel = addFormRow(formPanel, c, 11, "Bagian Tunai:", splitCashField);
        splitDigitalAmountLabel = addFormRow(formPanel, c, 12, "Bagian Digital:", splitDigitalAmountField);

        JButton addCartButton = new JButton("Tambah ke Pesanan");
        addCartButton.addActionListener(event -> addToCart());
        c.gridx = 1;
        c.gridy = 13;
        c.weightx = 1;
        formPanel.add(addCartButton, c);

        customerBox.addActionListener(event -> updateCustomerForm());
        paymentBox.addActionListener(event -> updatePaymentForm());

        cartModel = new DefaultTableModel(
                new String[] { "ID Menu", "Nama Menu", "Harga", "Jumlah", "Subtotal" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable cartTable = new JTable(cartModel);
        cartTable.setRowHeight(26);

        JPanel cartPanel = new JPanel(new BorderLayout(0, 8));
        cartPanel.setBorder(BorderFactory.createTitledBorder("Pesanan"));
        cartPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JButton removeButton = new JButton("Hapus Item");
        removeButton.addActionListener(event -> removeSelectedItem(cartTable));
        totalLabel = new JLabel("Total: Rp 0");

        JPanel cartFooter = new JPanel(new BorderLayout());
        cartFooter.add(removeButton, BorderLayout.WEST);
        cartFooter.add(totalLabel, BorderLayout.EAST);
        cartPanel.add(cartFooter, BorderLayout.SOUTH);

        JPanel mainForm = new JPanel(new BorderLayout(12, 12));
        mainForm.add(formPanel, BorderLayout.WEST);
        mainForm.add(cartPanel, BorderLayout.CENTER);

        confirmButton = new JButton("Konfirmasi & Bayar");
        confirmButton.addActionListener(event -> confirmTransaction());

        JPanel footer = new JPanel(new BorderLayout());
        footer.add(confirmButton, BorderLayout.EAST);
        add(mainForm, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        loadFormData();
        updateCustomerForm();
        updatePaymentForm();
    }

    public void setOnConfirmed(Runnable onConfirmed) {
        this.onConfirmed = onConfirmed == null ? () -> {} : onConfirmed;
    }

    @Override
    public String getTitle() {
        return "Transaksi Baru";
    }

    @Override
    public JComponent getView() {
        return this;
    }

    @Override
    public void refresh() {
        loadFormData();
    }

    private JLabel addFormRow(
            JPanel panel, GridBagConstraints c, int row, String label, java.awt.Component component) {
        JLabel labelComponent = new JLabel(label);
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;
        panel.add(labelComponent, c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(component, c);
        return labelComponent;
    }

    private void loadFormData() {
        try (Connection conn = connectionProvider.getConnection()) {
            customerBox.removeAllItems();
            customerBox.addItem(new CustomerItem(0, ""));

            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT id_pembeli, nama_pembeli FROM pembeli ORDER BY id_pembeli");
                    ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    customerBox.addItem(new CustomerItem(
                            rs.getLong("id_pembeli"),
                            rs.getString("nama_pembeli")));
                }
            }

            tableBox.removeAllItems();
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT id_meja, kode_meja FROM meja "
                            + "WHERE status = 'tersedia' ORDER BY id_meja");
                    ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tableBox.addItem(new TableItem(
                            rs.getLong("id_meja"),
                            rs.getString("kode_meja")));
                }
            }

            menuBox.removeAllItems();
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT id_menu, nama_menu, harga FROM menu "
                            + "WHERE status = 'aktif' ORDER BY nama_menu");
                    ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    menuBox.addItem(new MenuItem(
                            rs.getLong("id_menu"),
                            rs.getString("nama_menu"),
                            rs.getBigDecimal("harga")));
                }
            }
        } catch (Exception e) {
            showError("Gagal memuat data transaksi: " + e.getMessage());
        }
    }

    public void loadData() {
        loadFormData();
    }

    private void updateCustomerForm() {
        boolean newCustomer = customerBox.getSelectedItem() instanceof CustomerItem item && item.id == 0;
        customerNameField.setEnabled(newCustomer);
        customerPhoneField.setEnabled(newCustomer);
        customerEmailField.setEnabled(newCustomer);
    }

    private void updatePaymentForm() {
        String paymentType = (String) paymentBox.getSelectedItem();
        boolean cash = "Tunai".equals(paymentType);
        boolean digital = "Digital".equals(paymentType);
        boolean split = "Split Payment".equals(paymentType);
        cashField.setEnabled(cash);
        digitalMethodBox.setEnabled(digital || split);
        referenceField.setEnabled(digital || split);
        splitCashLabel.setVisible(split);
        splitCashField.setVisible(split);
        splitDigitalAmountLabel.setVisible(split);
        splitDigitalAmountField.setVisible(split);
        if (cash) {
            cashField.setText(getTotal().toString());
            referenceField.setText("");
        } else if (split) {
            BigDecimal cashPart = getTotal().divide(BigDecimal.valueOf(2), 2, RoundingMode.DOWN);
            splitCashField.setText(cashPart.toString());
            splitDigitalAmountField.setText(getTotal().subtract(cashPart).toString());
        }
        revalidate();
        repaint();
    }

    private void addToCart() {
        MenuItem menu = (MenuItem) menuBox.getSelectedItem();
        if (menu == null) {
            showError("Tidak ada menu aktif.");
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Jumlah harus berupa angka.");
            return;
        }
        if (quantity <= 0) {
            showError("Jumlah minimal 1.");
            return;
        }

        for (int i = 0; i < cartModel.getRowCount(); i++) {
            long id = (long) cartModel.getValueAt(i, 0);
            if (id == menu.id) {
                int currentQuantity = (int) cartModel.getValueAt(i, 3);
                int newQuantity = currentQuantity + quantity;
                cartModel.setValueAt(newQuantity, i, 3);
                cartModel.setValueAt(menu.price.multiply(BigDecimal.valueOf(newQuantity)), i, 4);
                updateTotal();
                return;
            }
        }

        cartModel.addRow(new Object[] {
                menu.id,
                menu.name,
                menu.price,
                quantity,
                menu.price.multiply(BigDecimal.valueOf(quantity))
        });
        updateTotal();
    }

    private void removeSelectedItem(JTable table) {
        int row = table.getSelectedRow();
        if (row >= 0) {
            cartModel.removeRow(row);
            updateTotal();
        }
    }

    private BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            total = total.add((BigDecimal) cartModel.getValueAt(i, 4));
        }
        return total;
    }

    private void updateTotal() {
        BigDecimal total = getTotal();
        totalLabel.setText("Total: Rp " + total);
        if ("Tunai".equals(paymentBox.getSelectedItem())) {
            cashField.setText(total.toString());
        }
    }

    private void confirmTransaction() {
        if (cartModel.getRowCount() == 0) {
            showError("Tambahkan minimal satu menu.");
            return;
        }
        if (tableBox.getSelectedItem() == null) {
            showError("Pilih meja yang tersedia.");
            return;
        }

        CustomerItem customer = (CustomerItem) customerBox.getSelectedItem();
        Long customerId = null;
        if (customer != null && customer.id != 0) {
            customerId = customer.id;
        } else {
            String name = customerNameField.getText().trim();
            if (name.isEmpty()) {
                showError("Nama customer baru tidak boleh kosong.");
                return;
            }
            customerNameField.setText(name);
        }

        BigDecimal total = getTotal();
        if (total.signum() <= 0) {
            showError("Total transaksi harus lebih dari 0.");
            return;
        }
        String paymentType = (String) paymentBox.getSelectedItem();
        BigDecimal splitCashAmount = null;
        BigDecimal splitDigitalAmount = null;
        if ("Tunai".equals(paymentType)) {
            BigDecimal cash;
            try {
                cash = new BigDecimal(cashField.getText().trim());
            } catch (NumberFormatException e) {
                showError("Uang diterima harus berupa angka.");
                return;
            }
            if (cash.compareTo(total) < 0) {
                showError("Uang diterima kurang dari total pembayaran.");
                return;
            }
        } else if ("Split Payment".equals(paymentType)) {
            try {
                splitCashAmount = new BigDecimal(splitCashField.getText().trim());
                splitDigitalAmount = new BigDecimal(splitDigitalAmountField.getText().trim());
            } catch (NumberFormatException e) {
                showError("Bagian tunai dan digital harus berupa angka.");
                return;
            }
            if (splitCashAmount.signum() <= 0 || splitDigitalAmount.signum() <= 0) {
                showError("Bagian tunai dan digital harus lebih dari 0.");
                return;
            }
            if (splitCashAmount.add(splitDigitalAmount).compareTo(total) != 0) {
                showError("Jumlah pembayaran tunai dan digital harus sama dengan total transaksi.");
                return;
            }
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Konfirmasi transaksi sebesar Rp " + total + "?",
                "Konfirmasi Pembayaran",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        confirmButton.setEnabled(false);
        try {
            long transactionId = saveTransaction(
                    customerId, total, paymentType, splitCashAmount, splitDigitalAmount);
            JOptionPane.showMessageDialog(
                    this,
                    "Pembayaran berhasil. ID transaksi: " + transactionId,
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);
            clearAfterPayment();
            loadFormData();
            onConfirmed.run();
        } catch (Exception e) {
            showError("Gagal menyimpan transaksi: " + e.getMessage());
        } finally {
            confirmButton.setEnabled(true);
        }
    }

    private long saveTransaction(
            Long existingCustomerId,
            BigDecimal total,
            String paymentType,
            BigDecimal splitCashAmount,
            BigDecimal splitDigitalAmount)
            throws SQLException {
        try (Connection conn = connectionProvider.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Long customerId = existingCustomerId;
                if (customerId == null) {
                    customerId = insertCustomer(conn);
                }

                TableItem table = (TableItem) tableBox.getSelectedItem();
                long transactionId;
                try (PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO transaksi (id_pembeli, id_meja, status, total) "
                                + "VALUES (?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    if (customerId == null) {
                        stmt.setNull(1, java.sql.Types.BIGINT);
                    } else {
                        stmt.setLong(1, customerId);
                    }
                    stmt.setLong(2, table.id);
                    stmt.setString(3, "diterima");
                    stmt.setBigDecimal(4, total);
                    stmt.executeUpdate();
                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("ID transaksi tidak berhasil dibuat.");
                        }
                        transactionId = rs.getLong(1);
                    }
                }

                for (int i = 0; i < cartModel.getRowCount(); i++) {
                    long menuId = (long) cartModel.getValueAt(i, 0);
                    int quantity = (int) cartModel.getValueAt(i, 3);
                    BigDecimal price = (BigDecimal) cartModel.getValueAt(i, 2);
                    BigDecimal subtotal = (BigDecimal) cartModel.getValueAt(i, 4);

                    try (PreparedStatement stmt = conn.prepareStatement(
                            "INSERT INTO detail_transaksi "
                                    + "(id_transaksi, id_menu, jumlah, harga, subtotal) "
                                    + "VALUES (?, ?, ?, ?, ?)")) {
                        stmt.setLong(1, transactionId);
                        stmt.setLong(2, menuId);
                        stmt.setInt(3, quantity);
                        stmt.setBigDecimal(4, price);
                        stmt.setBigDecimal(5, subtotal);
                        stmt.executeUpdate();
                    }
                }

                if ("Tunai".equals(paymentType)) {
                    BigDecimal cash = new BigDecimal(cashField.getText().trim());
                    try (PreparedStatement stmt = conn.prepareStatement(
                            "INSERT INTO pembayaran_tunai "
                                    + "(id_transaksi, nominal, cash_received, status_pembayaran) "
                                    + "VALUES (?, ?, ?, 'berhasil')")) {
                        stmt.setLong(1, transactionId);
                        stmt.setBigDecimal(2, total);
                        stmt.setBigDecimal(3, cash);
                        stmt.executeUpdate();
                    }
                } else if ("Digital".equals(paymentType)) {
                    String reference = referenceField.getText().trim();
                    try (PreparedStatement stmt = conn.prepareStatement(
                            "INSERT INTO pembayaran_digital "
                                    + "(id_transaksi, metode_digital, no_referensi, nominal, status_pembayaran) "
                                    + "VALUES (?, ?, ?, ?, 'berhasil')")) {
                        stmt.setLong(1, transactionId);
                        stmt.setString(2, (String) digitalMethodBox.getSelectedItem());
                        stmt.setString(3, reference.isEmpty() ? null : reference);
                        stmt.setBigDecimal(4, total);
                        stmt.executeUpdate();
                    }
                } else {
                    BigDecimal cash = splitCashAmount;
                    String reference = referenceField.getText().trim();
                    try (PreparedStatement stmt = conn.prepareStatement(
                            "INSERT INTO pembayaran_tunai "
                                    + "(id_transaksi, nominal, cash_received, status_pembayaran) "
                                    + "VALUES (?, ?, ?, 'berhasil')")) {
                        stmt.setLong(1, transactionId);
                        stmt.setBigDecimal(2, cash);
                        stmt.setBigDecimal(3, cash);
                        stmt.executeUpdate();
                    }
                    try (PreparedStatement stmt = conn.prepareStatement(
                            "INSERT INTO pembayaran_digital "
                                    + "(id_transaksi, metode_digital, no_referensi, nominal, status_pembayaran) "
                                    + "VALUES (?, ?, ?, ?, 'berhasil')")) {
                        stmt.setLong(1, transactionId);
                        stmt.setString(2, (String) digitalMethodBox.getSelectedItem());
                        stmt.setString(3, reference.isEmpty() ? null : reference);
                        stmt.setBigDecimal(4, splitDigitalAmount);
                        stmt.executeUpdate();
                    }
                }

                try (PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE meja SET status = 'terisi', updated_at = CURRENT_TIMESTAMP "
                                + "WHERE id_meja = ?")) {
                    stmt.setLong(1, table.id);
                    stmt.executeUpdate();
                }

                try (PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO transaksi_log (id_transaksi, nama_user, aksi, keterangan) "
                                + "VALUES (?, 'Kasir', 'Tambah Transaksi', ?)")) {
                    stmt.setLong(1, transactionId);
                    stmt.setString(2, "Transaksi #" + transactionId + " dibayar "
                            + paymentType.toLowerCase());
                    stmt.executeUpdate();
                }

                conn.commit();
                return transactionId;
            } catch (Exception e) {
                conn.rollback();
                throw e instanceof SQLException
                        ? (SQLException) e
                        : new SQLException(e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private Long insertCustomer(Connection conn) throws SQLException {
        String name = customerNameField.getText().trim();
        String phone = customerPhoneField.getText().trim();
        String email = customerEmailField.getText().trim();

        try (PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO pembeli (nama_pembeli, no_hp, email) VALUES (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, name);
            stmt.setString(2, phone.isEmpty() ? null : phone);
            stmt.setString(3, email.isEmpty() ? null : email);
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                return rs.next() ? rs.getLong(1) : null;
            }
        }
    }

    private void clearAfterPayment() {
        cartModel.setRowCount(0);
        customerNameField.setText("");
        customerPhoneField.setText("");
        customerEmailField.setText("");
        referenceField.setText("");
        splitCashField.setText("0");
        splitDigitalAmountField.setText("0");
        quantityField.setText("1");
        updateTotal();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
