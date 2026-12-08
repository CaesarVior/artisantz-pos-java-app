package repository;

import config.ConnectionProvider;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.TransaksiLog;

public class JdbcTransaksiLogRepository implements ReadRepository<TransaksiLog> {

    private final ConnectionProvider connectionProvider;

    public JdbcTransaksiLogRepository(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    @Override
    public List<TransaksiLog> findAll() throws SQLException {
        String sql = "SELECT id_log, waktu, nama_user, aksi, keterangan "
                + "FROM transaksi_log ORDER BY waktu DESC, id_log DESC";
        List<TransaksiLog> results = new ArrayList<>();
        try (Connection conn = connectionProvider.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                results.add(new TransaksiLog(
                        rs.getLong("id_log"),
                        rs.getTimestamp("waktu"),
                        rs.getString("nama_user"),
                        rs.getString("aksi"),
                        rs.getString("keterangan")));
            }
        }
        return results;
    }
}
