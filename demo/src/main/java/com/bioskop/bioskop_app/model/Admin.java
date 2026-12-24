package com.bioskop.bioskop_app.model;

public class Admin extends User {
    public Admin(int id, String username, String nama) { super(id, username, nama); }
    @Override public boolean isAdmin() { return true; }
}
