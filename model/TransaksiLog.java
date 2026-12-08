package model;

import java.sql.Timestamp;

public record TransaksiLog(long idLog, Timestamp waktu, String namaUser, String aksi, String keterangan) {
}
