package model;

public record User(long id, String name, String email, String role, boolean aktif) {

    public String statusLabel() {
        return aktif ? "Aktif" : "Nonaktif";
    }
}
