package views;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class Pembeli {
    private long idPembeli;
    private String namaPembeli;
    private String noHp;
    private String email;

    public long getIdPembeli() {
        return idPembeli;
    }

    public String getNamaPembeli() {
        return namaPembeli;
    }

    public String getNoHp() {
        return noHp;
    }

    public String getEmail() {
        return email;
    }

    public static void createTableIfNotExists() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS pembeli ("
                + "id_pembeli INT NOT NULL AUTO_INCREMENT PRIMARY KEY, "
                + "nama_pembeli VARCHAR(10) NOT NULL, "
                + "no_hp VARCHAR(20) NULL DEFAULT NULL, "
                + "email VARCHAR(100) NULL DEFAULT NULL"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        try (Connection connection = DatabaseConnection.getConnection();
                Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "SHOW COLUMNS FROM pembeli LIKE 'nama_pembeli'")) {
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Kolom nama_pembeli tidak ditemukan pada tabel pembeli.");
                }
            }
        }
    }

    public static ArrayList<Pembeli> getAll() throws SQLException {
        ArrayList<Pembeli> pembelis = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "SELECT id_pembeli, nama_pembeli, no_hp, email "
                        + "FROM pembeli ORDER BY id_pembeli");
                ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                Pembeli pembeli = new Pembeli();
                pembeli.idPembeli = rs.getLong("id_pembeli");
                pembeli.namaPembeli = rs.getString("nama_pembeli");
                pembeli.noHp = rs.getString("no_hp");
                pembeli.email = rs.getString("email");
                pembelis.add(pembeli);
            }
        }
        return pembelis;
    }

    public static int insert(String namaPembeli, String noHp, String email) throws SQLException {
        String sql = "INSERT INTO pembeli (nama_pembeli, no_hp, email) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, namaPembeli);
            statement.setString(2, noHp);
            statement.setString(3, email);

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
