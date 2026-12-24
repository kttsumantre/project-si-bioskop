package com.bioskop.bioskop_app.model;

/** Password tidak disimpan di objek; hanya hash-nya yang ada di database. */
public abstract class User extends Entity {
    private final String username, namaLengkap;
    protected User(int id, String username, String namaLengkap) {
        super(id);
        this.username = username;
        this.namaLengkap = namaLengkap;
    }
    public String getUsername() { return username; }
    public String getNamaLengkap() { return namaLengkap; }
    public abstract boolean isAdmin();
    @Override public String getInfo() { return (isAdmin() ? "Admin: " : "Pelanggan: ") + namaLengkap; }
}
