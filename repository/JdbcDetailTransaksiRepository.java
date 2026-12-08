package repository;

import config.ConnectionProvider;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.DetailTransaksiItem;

public class JdbcDetailTransaksiRepository implements SearchableRepository<DetailTransaksiItem> {

    private final ConnectionProvider connectionProvider;

    public JdbcDetailTransaksiRepository(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    @Override
    public List<DetailTransaksiItem> findAll() throws SQLException {
        Map<String, String> menuNames = loadMenuNames();
        List<DetailTransaksiItem> items = new ArrayList<>();

        try (Connection conn = connectionProvider.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM detail_transaksi")) {
            ResultSetMetaData meta = rs.getMetaData();
            int detailIdCol = findColumn(meta, "iddetail", "iddetailtransaksi");
            int transactionIdCol = findColumn(meta, "idtransaksi");
            int menuIdCol = findColumn(meta, "idmenu");
            int quantityCol = findColumn(meta, "qty", "quantity", "jumlah", "kuantitas");
            int unitPriceCol = findColumn(meta, "hargasatuan", "harga", "price");
            int subtotalCol = findColumn(meta, "subtotal", "totalharga", "total");

            while (rs.next()) {
                Object detailId = detailIdCol == -1 ? null : rs.getObject(detailIdCol);
                Object transactionId = transactionIdCol == -1 ? null : rs.getObject(transactionIdCol);
                Object menuId = menuIdCol == -1 ? null : rs.getObject(menuIdCol);
                Object quantity = quantityCol == -1 ? null : rs.getObject(quantityCol);
                Object unitPrice = unitPriceCol == -1 ? null : rs.getObject(unitPriceCol);
                Object subtotal = subtotalCol == -1 ? null : rs.getObject(subtotalCol);

                String menuName = menuId == null
                        ? "-"
                        : menuNames.getOrDefault(String.valueOf(menuId), "-");

                items.add(new DetailTransaksiItem(
                        detailId, transactionId, menuId, menuName, quantity, unitPrice, subtotal));
            }
        }
        return items;
    }

    @Override
    public List<DetailTransaksiItem> search(String keyword) throws SQLException {
        List<DetailTransaksiItem> all = findAll();
        String trimmed = keyword == null ? "" : keyword.trim();
        if (trimmed.isEmpty()) {
            return all;
        }

        String needle = trimmed.toLowerCase();
        List<DetailTransaksiItem> filtered = new ArrayList<>();
        for (DetailTransaksiItem item : all) {
            if (item.matchesKeyword(needle)) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    private Map<String, String> loadMenuNames() {
        Map<String, String> names = new HashMap<>();
        try (Connection conn = connectionProvider.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT id_menu, nama_menu FROM menu")) {
            while (rs.next()) {
                names.put(String.valueOf(rs.getObject("id_menu")), rs.getString("nama_menu"));
            }
        } catch (SQLException ignored) {
            // Nama menu bersifat opsional jika tabel menu tidak tersedia.
        }
        return names;
    }

    private static int findColumn(ResultSetMetaData meta, String... candidates) throws SQLException {
        for (int i = 1; i <= meta.getColumnCount(); i++) {
            String name = normalize(meta.getColumnLabel(i));
            for (String candidate : candidates) {
                if (name.equals(candidate)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private static String normalize(String value) {
        return value == null
                ? ""
                : value.toLowerCase().replace("_", "").replace("-", "").replace(" ", "");
    }
}
