package repository;

import config.ConnectionProvider;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.PembayaranDigital;

public class JdbcPembayaranDigitalRepository implements ReadRepository<PembayaranDigital> {

    private final ConnectionProvider connectionProvider;

    public JdbcPembayaranDigitalRepository(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    @Override
    public List<PembayaranDigital> findAll() throws SQLException {
        String sql = """
                SELECT id_pembayaran, id_transaksi, metode_digital, no_referensi,
                       nominal, status_pembayaran, waktu_pembayaran, paid_by
                FROM pembayaran_digital
                ORDER BY id_pembayaran
                """;
        List<PembayaranDigital> results = new ArrayList<>();
        try (Connection conn = connectionProvider.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                long paidByVal = rs.getLong("paid_by");
                Long paidBy = rs.wasNull() ? null : paidByVal;
                results.add(new PembayaranDigital(
                        rs.getLong("id_pembayaran"),
                        rs.getLong("id_transaksi"),
                        rs.getString("metode_digital"),
                        rs.getString("no_referensi"),
                        rs.getBigDecimal("nominal"),
                        rs.getString("status_pembayaran"),
                        rs.getTimestamp("waktu_pembayaran"),
                        paidBy));
            }
        }
        return results;
    }
}
