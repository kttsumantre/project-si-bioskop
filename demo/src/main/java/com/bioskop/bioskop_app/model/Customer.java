package com.bioskop.bioskop_app.model;

public class Customer extends User {
    public Customer(int id, String username, String nama) { super(id, username, nama); }
    @Override public boolean isAdmin() { return false; }
}
