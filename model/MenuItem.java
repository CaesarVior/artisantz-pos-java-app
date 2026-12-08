package model;

import java.math.BigDecimal;

public record MenuItem(
        long id,
        String namaMenu,
        long idKategori,
        String namaKategori,
        BigDecimal harga,
        String status,
        String varian,
        String deskripsi) {
}
