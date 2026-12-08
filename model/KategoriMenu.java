package model;

public record KategoriMenu(long id, String namaKategori) {

    @Override
    public String toString() {
        return namaKategori;
    }
}
