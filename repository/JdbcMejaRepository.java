package repository;

import config.ConnectionProvider;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Meja;

public class JdbcMejaRepository implements CrudRepository<Meja> {

    private final ConnectionProvider connectionProvider;

    public JdbcMejaRepository(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    @Override
    public List<Meja> findAll() throws SQLException {
        return search("");
    }

    @Override
    public List<Meja> search(String keyword) throws SQLException {
        ensureTableExists();

        String trimmed = keyword == null ? "" : keyword.trim();
        boolean hasKeyword = !trimmed.isEmpty();

        String sql = hasKeyword
                ? "SELECT id_meja, kode_meja, status, updated_at FROM meja "
                        + "WHERE kode_meja LIKE ? OR status LIKE ? OR CAST(id_meja AS CHAR) LIKE ? "
                        + "ORDER BY id_meja"
                : "SELECT id_meja, kode_meja, status, updated_at FROM meja ORDER BY id_meja";

        List<Meja> results = new ArrayList<>();
        try (Connection conn = connectionProvider.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (hasKeyword) {
                String pattern = "%" + trimmed + "%";
                stmt.setString(1, pattern);
                stmt.setString(2, pattern);
                stmt.setString(3, pattern);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(new Meja(
                            rs.getLong("id_meja"),
                            rs.getString("kode_meja"),
                            rs.getString("status"),
                            rs.getTimestamp("updated_at")));
                }
            }
        }
        return results;
    }

    @Override
    public void insert(Meja item) throws SQLException {
        String sql = "INSERT INTO meja (kode_meja, status) VALUES (?, ?)";
        try (Connection conn = connectionProvider.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, item.kodeMeja());
            stmt.setString(2, item.status());
            stmt.executeUpdate();
        }
    }

    @Override
    public void update(Meja item) throws SQLException {
        String sql = "UPDATE meja SET kode_meja = ?, status = ?, updated_at = CURRENT_TIMESTAMP WHERE id_meja = ?";
        try (Connection conn = connectionProvider.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, item.kodeMeja());
            stmt.setString(2, item.status());
            stmt.setLong(3, item.idMeja());
            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM meja WHERE id_meja = ?";
        try (Connection conn = connectionProvider.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    private void ensureTableExists() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS meja ("
                + "id_meja INT NOT NULL AUTO_INCREMENT PRIMARY KEY, "
                + "kode_meja VARCHAR(10) NOT NULL, "
                + "status VARCHAR(20) NOT NULL, "
                + "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP "
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        try (Connection conn = connectionProvider.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }
}
