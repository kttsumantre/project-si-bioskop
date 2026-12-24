package com.bioskop.bioskop_app.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Pembungkus JDBC: resource ditutup otomatis (try-with-resources) dan error diterjemahkan. */
public final class Db {
    public interface Mapper<T> { T map(ResultSet rs) throws SQLException; }
    private Db() { }

    public static <T> List<T> query(String sql, Mapper<T> mapper, Object... args) {
        try (Connection c = DatabaseConnection.connect(); PreparedStatement s = c.prepareStatement(sql)) {
            bind(s, args);
            try (ResultSet rs = s.executeQuery()) {
                List<T> list = new ArrayList<>();
                while (rs.next()) list.add(mapper.map(rs));
                return list;
            }
        } catch (SQLException e) {
            throw translate(e);
        }
    }
    public static int update(String sql, Object... args) {
        try (Connection c = DatabaseConnection.connect(); PreparedStatement s = c.prepareStatement(sql)) {
            bind(s, args);
            return s.executeUpdate();
        } catch (SQLException e) {
            throw translate(e);
        }
    }
    public static void bind(PreparedStatement s, Object... args) throws SQLException {
        for (int i = 0; i < args.length; i++) s.setObject(i + 1, args[i]);
    }
    public static AppException translate(SQLException e) {
        e.printStackTrace();
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        if (state.startsWith("08") || e.getErrorCode() == 1045 || e.getErrorCode() == 1049) {
            return new AppException("Tidak dapat terhubung ke database. Pastikan MySQL aktif, bioskop_db.sql "
                    + "sudah diimpor, dan db.properties sesuai.", e);
        }
        if (e.getErrorCode() == 1062) return new AppException("Data yang sama sudah ada.", e);
        if (e.getErrorCode() == 1451) return new AppException("Data masih dipakai sehingga tidak bisa dihapus.", e);
        return new AppException("Operasi database gagal: " + e.getMessage(), e);
    }
}
