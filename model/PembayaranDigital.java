package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class PembayaranDigital extends Pembayaran {

    private final String metodeDigital;
    private final String noReferensi;

    public PembayaranDigital(
            long idPembayaran,
            long idTransaksi,
            String metodeDigital,
            String noReferensi,
            BigDecimal nominal,
            String statusPembayaran,
            Timestamp waktuPembayaran,
            Long paidBy) {
        super(idPembayaran, idTransaksi, nominal, statusPembayaran, waktuPembayaran, paidBy);
        this.metodeDigital = metodeDigital;
        this.noReferensi = noReferensi;
    }

    public String getMetodeDigital() {
        return metodeDigital;
    }

    public String getNoReferensi() {
        return noReferensi;
    }

    @Override
    public String getJenisPembayaran() {
        return "Digital";
    }

    @Override
    public Object[] toTableRow() {
        return new Object[] {
                getIdPembayaran(),
                getIdTransaksi(),
                metodeDigital,
                noReferensi,
                getNominal(),
                getStatusPembayaran(),
                getFormattedWaktu(),
                getPaidBy()
        };
    }
}
