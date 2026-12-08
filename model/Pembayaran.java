package model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;

public abstract class Pembayaran {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final long idPembayaran;
    private final long idTransaksi;
    private final BigDecimal nominal;
    private final String statusPembayaran;
    private final Timestamp waktuPembayaran;
    private final Long paidBy;

    protected Pembayaran(
            long idPembayaran,
            long idTransaksi,
            BigDecimal nominal,
            String statusPembayaran,
            Timestamp waktuPembayaran,
            Long paidBy) {
        this.idPembayaran = idPembayaran;
        this.idTransaksi = idTransaksi;
        this.nominal = nominal;
        this.statusPembayaran = statusPembayaran;
        this.waktuPembayaran = waktuPembayaran;
        this.paidBy = paidBy;
    }

    public long getIdPembayaran() {
        return idPembayaran;
    }

    public long getIdTransaksi() {
        return idTransaksi;
    }

    public BigDecimal getNominal() {
        return nominal;
    }

    public String getStatusPembayaran() {
        return statusPembayaran;
    }

    public Timestamp getWaktuPembayaran() {
        return waktuPembayaran;
    }

    public String getFormattedWaktu() {
        return waktuPembayaran == null ? "" : waktuPembayaran.toLocalDateTime().format(DATE_TIME_FORMATTER);
    }

    public Long getPaidBy() {
        return paidBy;
    }

    public abstract String getJenisPembayaran();

    public abstract Object[] toTableRow();
}
