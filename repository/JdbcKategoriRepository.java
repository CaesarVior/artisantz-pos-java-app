package repository;

import config.ConnectionProvider;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.KategoriMenu;

public class JdbcKategoriRepository implements CrudRepository<KategoriMenu> {

    private final ConnectionProvider connectionProvider;

    public JdbcKategoriRepository(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    @Override
    public List<KategoriMenu> findAll() throws SQLException {
        return search("");
    }

    @Override
    public List<KategoriMenu> search(String keyword) throws SQLException {
        String trimmed = keyword == null ? "" : keyword.trim();
        boolean hasKeyword = !trimmed.isEmpty();

        String sql = hasKeyword
                ? "SELECT id_kategori, nama_kategori FROM kategori_menu WHERE nama_kategori LIKE ? OR CAST(id_kategori AS CHAR) LIKE ? ORDER BY id_kategori"
                : "SELECT id_kategori, nama_kategori FROM kategori_menu ORDER BY id_kategori";

        List<KategoriMenu> results = new ArrayList<>();
        try (Connection conn = connectionProvider.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (hasKeyword) {
                String pattern = "%" + trimmed + "%";
                stmt.setString(1, pattern);
                stmt.setString(2, pattern);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(new KategoriMenu(
                            rs.getLong("id_kategori"),
                            rs.getString("nama_kategori")));
                }
            }
        }
        return results;
    }

    @Override
    public void insert(KategoriMenu item) throws SQLException {
        String sql = "INSERT INTO kategori_menu (nama_kategori) VALUES (?)";
        try (Connection conn = connectionProvider.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, item.namaKategori());
            stmt.executeUpdate();
        }
    }

    @Override
    public void update(KategoriMenu item) throws SQLException {
        String sql = "UPDATE kategori_menu SET nama_kategori = ? WHERE id_kategori = ?";
        try (Connection conn = connectionProvider.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, item.namaKategori());
            stmt.setLong(2, item.id());
            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM kategori_menu WHERE id_kategori = ?";
        try (Connection conn = connectionProvider.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }
}
