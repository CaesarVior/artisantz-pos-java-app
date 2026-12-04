package views;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;

public class Meja {
    private long idMeja;
    private String kodeMeja;
    private String status;
    private Timestamp updatedAt;

    public long getIdMeja() {
        return idMeja;
    }

    public String getKodeMeja() {
        return kodeMeja;
    }

    public String getStatus() {
        return status;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public static void createTableIfNotExists() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS meja ("
                + "id_meja INT NOT NULL AUTO_INCREMENT PRIMARY KEY, "
                + "kode_meja VARCHAR(10) NOT NULL, "
                + "status VARCHAR(20) NOT NULL, "
                + "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP "
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        try (Connection connection = DatabaseConnection.getConnection();
                Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "SHOW COLUMNS FROM meja LIKE 'kode_meja'")) {
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Kolom kode_meja tidak ditemukan pada tabel meja.");
                }
            }
        }
    }

    public static ArrayList<Meja> getAll() throws SQLException {
        ArrayList<Meja> mejas = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "SELECT id_meja, kode_meja, status, updated_at "
                        + "FROM meja ORDER BY id_meja");
                ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                Meja meja = new Meja();
                meja.idMeja = rs.getLong("id_meja");
                meja.kodeMeja = rs.getString("kode_meja");
                meja.status = rs.getString("status");
                meja.updatedAt = rs.getTimestamp("updated_at");
                mejas.add(meja);
            }
        }
        return mejas;
    }

    public static int insert(String kodeMeja, String status) throws SQLException {
        String sql = "INSERT INTO meja (kode_meja, status) VALUES (?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, kodeMeja);
            statement.setString(2, status);

            if (statement.executeUpdate() == 0) {
                return -1;
            }

            try (ResultSet rs = statement.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }
}
