package repository;

import config.ConnectionProvider;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.PembayaranTunai;

public class JdbcPembayaranTunaiRepository implements ReadRepository<PembayaranTunai> {

    private final ConnectionProvider connectionProvider;

    public JdbcPembayaranTunaiRepository(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    @Override
    public List<PembayaranTunai> findAll() throws SQLException {
        String sql = """
                SELECT id_pembayaran, id_transaksi, nominal, cash_received,
                       status_pembayaran, waktu_pembayaran, paid_by
                FROM pembayaran_tunai
                ORDER BY id_pembayaran
                """;
        List<PembayaranTunai> results = new ArrayList<>();
        try (Connection conn = connectionProvider.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                long paidByVal = rs.getLong("paid_by");
                Long paidBy = rs.wasNull() ? null : paidByVal;
                results.add(new PembayaranTunai(
                        rs.getLong("id_pembayaran"),
                        rs.getLong("id_transaksi"),
                        rs.getBigDecimal("nominal"),
                        rs.getBigDecimal("cash_received"),
                        rs.getString("status_pembayaran"),
                        rs.getTimestamp("waktu_pembayaran"),
                        paidBy));
            }
        }
        return results;
    }
}
