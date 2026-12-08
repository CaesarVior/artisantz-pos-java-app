package model;

public record DetailTransaksiItem(
        Object idDetail,
        Object idTransaksi,
        Object idMenu,
        String namaMenu,
        Object jumlah,
        Object hargaSatuan,
        Object subtotal) {

    public Object[] toTableRow() {
        return new Object[] {
                idDetail, idTransaksi, idMenu, namaMenu, jumlah, hargaSatuan, subtotal
        };
    }

    public boolean matchesKeyword(String lowerNeedle) {
        for (Object value : toTableRow()) {
            if (value != null && String.valueOf(value).toLowerCase().contains(lowerNeedle)) {
                return true;
            }
        }
        return false;
    }
}
