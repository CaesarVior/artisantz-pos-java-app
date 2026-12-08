package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class PembayaranTunai extends Pembayaran {

    private final BigDecimal cashReceived;

    public PembayaranTunai(
            long idPembayaran,
            long idTransaksi,
            BigDecimal nominal,
            BigDecimal cashReceived,
            String statusPembayaran,
            Timestamp waktuPembayaran,
            Long paidBy) {
        super(idPembayaran, idTransaksi, nominal, statusPembayaran, waktuPembayaran, paidBy);
        this.cashReceived = cashReceived;
    }

    public BigDecimal getCashReceived() {
        return cashReceived;
    }

    @Override
    public String getJenisPembayaran() {
        return "Tunai";
    }

    @Override
    public Object[] toTableRow() {
        return new Object[] {
                getIdPembayaran(),
                getIdTransaksi(),
                getNominal(),
                cashReceived,
                getStatusPembayaran(),
                getFormattedWaktu(),
                getPaidBy()
        };
    }
}
