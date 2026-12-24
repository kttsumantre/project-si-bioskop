package com.bioskop.bioskop_app.service;

import com.bioskop.bioskop_app.model.Admin;
import com.bioskop.bioskop_app.model.Customer;
import com.bioskop.bioskop_app.model.User;
import com.bioskop.bioskop_app.util.AppException;
import com.bioskop.bioskop_app.util.Db;
import com.bioskop.bioskop_app.util.PasswordUtil;

public class AuthService {
    private record Akun(User user, String hash) { }

    public User login(String username, String password) {
        return Db.query("SELECT * FROM users WHERE username=?", rs -> {
                    int id = rs.getInt("id_user");
                    String u = rs.getString("username"), nama = rs.getString("nama_lengkap");
                    User user = "admin".equals(rs.getString("role")) ? new Admin(id, u, nama) : new Customer(id, u, nama);
                    return new Akun(user, rs.getString("password_hash"));
                }, username).stream()
                .filter(a -> PasswordUtil.verify(password, a.hash()))
                .map(Akun::user)
                .findFirst()
                .orElseThrow(() -> new AppException("Username atau password salah."));
    }

    public void register(String nama, String username, String password) {
        if (nama.length() < 3 || nama.length() > 100) throw new AppException("Nama lengkap harus 3-100 karakter.");
        if (!username.matches("[A-Za-z0-9_.]{3,50}")) throw new AppException("Username 3-50 karakter: huruf, angka, titik, atau garis bawah.");
        if (password.length() < 6) throw new AppException("Password minimal 6 karakter.");
        if (!Db.query("SELECT 1 FROM users WHERE username=?", rs -> 1, username).isEmpty()) {
            throw new AppException("Username sudah digunakan.");
        }
        Db.update("INSERT INTO users (username, password_hash, nama_lengkap) VALUES (?,?,?)",
                username, PasswordUtil.hash(password), nama);
    }
}
