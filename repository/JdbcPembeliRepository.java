package repository;

import config.ConnectionProvider;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Pembeli;

public class JdbcPembeliRepository implements ReadRepository<Pembeli> {

    private final ConnectionProvider connectionProvider;

    public JdbcPembeliRepository(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    @Override
    public List<Pembeli> findAll() throws SQLException {
        ensureTableExists();

        String sql = "SELECT id_pembeli, nama_pembeli, no_hp, email FROM pembeli ORDER BY id_pembeli";
        List<Pembeli> results = new ArrayList<>();
        try (Connection conn = connectionProvider.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                results.add(new Pembeli(
                        rs.getLong("id_pembeli"),
                        rs.getString("nama_pembeli"),
                        rs.getString("no_hp"),
                        rs.getString("email")));
            }
        }
        return results;
    }

    private void ensureTableExists() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS pembeli ("
                + "id_pembeli INT NOT NULL AUTO_INCREMENT PRIMARY KEY, "
                + "nama_pembeli VARCHAR(100) NOT NULL, "
                + "no_hp VARCHAR(20) NULL DEFAULT NULL, "
                + "email VARCHAR(100) NULL DEFAULT NULL"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        try (Connection conn = connectionProvider.getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }
}
