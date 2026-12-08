package repository;

import config.ConnectionProvider;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.MenuItem;

public class JdbcMenuRepository implements CrudRepository<MenuItem> {

    private final ConnectionProvider connectionProvider;

    public JdbcMenuRepository(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    @Override
    public List<MenuItem> findAll() throws SQLException {
        return search("");
    }

    @Override
    public List<MenuItem> search(String keyword) throws SQLException {
        String trimmed = keyword == null ? "" : keyword.trim();
        boolean hasKeyword = !trimmed.isEmpty();

        String sql = hasKeyword
                ? """
                  SELECT m.id_menu, m.nama_menu, m.id_kategori,
                         COALESCE(k.nama_kategori, '-') AS nama_kategori,
                         m.harga, m.status,
                         COALESCE(m.varian, '') AS varian,
                         COALESCE(m.deskripsi, '') AS deskripsi
                  FROM menu m
                  LEFT JOIN kategori_menu k ON m.id_kategori = k.id_kategori
                  WHERE m.nama_menu LIKE ?
                     OR COALESCE(k.nama_kategori, '') LIKE ?
                     OR m.status LIKE ?
                     OR COALESCE(m.varian, '') LIKE ?
                     OR COALESCE(m.deskripsi, '') LIKE ?
                  ORDER BY m.id_menu
                  """
                : """
                  SELECT m.id_menu, m.nama_menu, m.id_kategori,
                         COALESCE(k.nama_kategori, '-') AS nama_kategori,
                         m.harga, m.status,
                         COALESCE(m.varian, '') AS varian,
                         COALESCE(m.deskripsi, '') AS deskripsi
                  FROM menu m
                  LEFT JOIN kategori_menu k ON m.id_kategori = k.id_kategori
                  ORDER BY m.id_menu
                  """;

        List<MenuItem> results = new ArrayList<>();
        try (Connection conn = connectionProvider.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (hasKeyword) {
                String pattern = "%" + trimmed + "%";
                stmt.setString(1, pattern);
                stmt.setString(2, pattern);
                stmt.setString(3, pattern);
                stmt.setString(4, pattern);
                stmt.setString(5, pattern);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(new MenuItem(
                            rs.getLong("id_menu"),
                            rs.getString("nama_menu"),
                            rs.getLong("id_kategori"),
                            rs.getString("nama_kategori"),
                            rs.getBigDecimal("harga"),
                            rs.getString("status"),
                            rs.getString("varian"),
                            rs.getString("deskripsi")));
                }
            }
        }
        return results;
    }

    @Override
    public void insert(MenuItem item) throws SQLException {
        String sql = "INSERT INTO menu (nama_menu, id_kategori, harga, status, varian, deskripsi) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = connectionProvider.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, item.namaMenu());
            stmt.setLong(2, item.idKategori());
            stmt.setBigDecimal(3, item.harga());
            stmt.setString(4, item.status());
            setNullableString(stmt, 5, item.varian());
            setNullableString(stmt, 6, item.deskripsi());
            stmt.executeUpdate();
        }
    }

    @Override
    public void update(MenuItem item) throws SQLException {
        String sql = "UPDATE menu SET nama_menu = ?, id_kategori = ?, harga = ?, status = ?, varian = ?, deskripsi = ? WHERE id_menu = ?";
        try (Connection conn = connectionProvider.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, item.namaMenu());
            stmt.setLong(2, item.idKategori());
            stmt.setBigDecimal(3, item.harga());
            stmt.setString(4, item.status());
            setNullableString(stmt, 5, item.varian());
            setNullableString(stmt, 6, item.deskripsi());
            stmt.setLong(7, item.id());
            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM menu WHERE id_menu = ?";
        try (Connection conn = connectionProvider.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    private static void setNullableString(PreparedStatement stmt, int index, String value) throws SQLException {
        if (value == null || value.isEmpty()) {
            stmt.setNull(index, Types.VARCHAR);
        } else {
            stmt.setString(index, value);
        }
    }
}
