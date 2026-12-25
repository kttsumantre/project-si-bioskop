package com.bioskop.bioskop_app.service;

import com.bioskop.bioskop_app.model.Promo;
import com.bioskop.bioskop_app.model.Transaksi;
import com.bioskop.bioskop_app.util.AppException;
import com.bioskop.bioskop_app.util.DatabaseConnection;
import com.bioskop.bioskop_app.util.Db;
import com.bioskop.bioskop_app.util.FormatUtil;

import java.security.SecureRandom;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

public class TransaksiService {
    public static final String KASIR = "Bayar di Kasir";
    public static final int MAKS_KURSI = 8;
    public static final int KAPASITAS_STUDIO = 40;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String SELECT = """
            SELECT t.*, u.nama_lengkap, f.title, j.studio, j.tanggal, j.jam_tayang
            FROM transaksi t
            JOIN users u ON u.id_user = t.id_user
            JOIN jadwal j ON j.id_jadwal = t.id_jadwal
            JOIN film f ON f.id_film = j.id_film
            """;

    public Set<String> getBookedSeats(int idJadwal) {
        return new HashSet<>(Db.query("SELECT nomor_kursi FROM kursi_terpesan WHERE id_jadwal=?",
                rs -> rs.getString(1), idJadwal));
    }

    /** Jumlah kursi terpesan per id_jadwal untuk tampilan okupansi real-time. */
    public Map<Integer, Integer> getBookedCounts() {
        Map<Integer, Integer> map = new HashMap<>();
        Db.query("SELECT id_jadwal, COUNT(*) AS cnt FROM kursi_terpesan GROUP BY id_jadwal", rs -> {
            map.put(rs.getInt("id_jadwal"), rs.getInt("cnt"));
            return null;
        });
        return map;
    }

    public int countMenunggu() {
        List<Integer> res = Db.query("SELECT COUNT(*) FROM transaksi WHERE status='MENUNGGU'", rs -> rs.getInt(1));
        return res.isEmpty() ? 0 : res.get(0);
    }

    private String kodeBaru() {
        String kode;
        do {
            kode = "TIX-" + (100_000 + RANDOM.nextInt(900_000));
        } while (!Db.query("SELECT 1 FROM transaksi WHERE kode_booking=?", rs -> 1, kode).isEmpty());
        return kode;
    }

    /** Harga dihitung ulang dari database; transaksi dan kunci kursi disimpan secara atomik. */
    public Transaksi createBooking(int idUser, int idJadwal, List<String> kursi, Promo promo, String metode) {
        if (kursi.isEmpty() || kursi.size() > MAKS_KURSI) throw new AppException("Pilih 1 sampai " + MAKS_KURSI + " kursi.");
        String kode = kodeBaru();

        try (Connection c = DatabaseConnection.connect()) {
            c.setAutoCommit(false);
            try {
                long harga;
                try (PreparedStatement s = c.prepareStatement("SELECT f.price, j.tanggal, j.jam_tayang "
                        + "FROM jadwal j JOIN film f ON f.id_film = j.id_film WHERE j.id_jadwal=?")) {
                    Db.bind(s, idJadwal);
                    try (ResultSet rs = s.executeQuery()) {
                        if (!rs.next()) throw new AppException("Jadwal sudah tidak tersedia.");
                        LocalDate tgl = LocalDate.parse(rs.getString("tanggal"));
                        if (tgl.atTime(LocalTime.parse(rs.getString("jam_tayang"))).isBefore(LocalDateTime.now())) {
                            throw new AppException("Film pada jadwal ini sudah mulai.");
                        }
                        harga = rs.getLong("price");
                    }
                }
                long subtotal = harga * kursi.size();
                long diskon = promo == null ? 0 : promo.potongan(subtotal);
                int id;
                try (PreparedStatement s = c.prepareStatement("""
                        INSERT INTO transaksi (kode_booking, id_user, id_jadwal, kursi, jumlah_tiket, subtotal,
                        diskon, total_harga, kode_promo, metode_bayar, status) VALUES (?,?,?,?,?,?,?,?,?,?,?)""",
                        Statement.RETURN_GENERATED_KEYS)) {
                    Db.bind(s, kode, idUser, idJadwal, String.join(", ", kursi), kursi.size(), subtotal, diskon,
                            subtotal - diskon, promo == null ? null : promo.name(), metode,
                            KASIR.equals(metode) ? "MENUNGGU" : "LUNAS");
                    s.executeUpdate();
                    try (ResultSet keys = s.getGeneratedKeys()) {
                        keys.next();
                        id = keys.getInt(1);
                    }
                }
                try (PreparedStatement s = c.prepareStatement(
                        "INSERT INTO kursi_terpesan (id_jadwal, nomor_kursi, id_transaksi) VALUES (?,?,?)")) {
                    for (String k : kursi) {
                        Db.bind(s, idJadwal, k, id);
                        s.addBatch();
                    }
                    s.executeBatch();
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                throw new AppException("Kursi baru saja dipesan orang lain. Silakan pilih kursi lain.", e);
            }
            throw Db.translate(e);
        }
        return query("WHERE t.kode_booking=?", kode).get(0);
    }

    public List<Transaksi> getAll() { return query(""); }
    public List<Transaksi> getByUser(int idUser) { return query("WHERE t.id_user=?", idUser); }

    public void tandaiLunas(int id) {
        if (Db.update("UPDATE transaksi SET status='LUNAS' WHERE id_transaksi=? AND status='MENUNGGU'", id) == 0) {
            throw new AppException("Hanya transaksi berstatus MENUNGGU yang bisa dilunasi.");
        }
    }

    /** Membatalkan pesanan kasir yang belum dibayar dan melepas kursinya (atomik). */
    public void batalkan(int id) {
        try (Connection c = DatabaseConnection.connect()) {
            c.setAutoCommit(false);
            try (PreparedStatement u = c.prepareStatement(
                         "UPDATE transaksi SET status='BATAL' WHERE id_transaksi=? AND status='MENUNGGU'");
                 PreparedStatement d = c.prepareStatement("DELETE FROM kursi_terpesan WHERE id_transaksi=?")) {
                Db.bind(u, id);
                if (u.executeUpdate() == 0) throw new AppException("Hanya transaksi berstatus MENUNGGU yang bisa dibatalkan.");
                Db.bind(d, id);
                d.executeUpdate();
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw Db.translate(e);
        }
    }

    private List<Transaksi> query(String where, Object... args) {
        return Db.query(SELECT + where + " ORDER BY t.waktu_transaksi DESC, t.id_transaksi DESC", rs -> new Transaksi(
                rs.getInt("id_transaksi"), rs.getString("kode_booking"), rs.getString("nama_lengkap"),
                rs.getString("title"), rs.getString("studio"),
                FormatUtil.tanggal(LocalDate.parse(rs.getString("tanggal"))) + " - "
                        + LocalTime.parse(rs.getString("jam_tayang")),
                rs.getString("kursi"), rs.getInt("jumlah_tiket"), rs.getLong("diskon"),
                rs.getLong("total_harga"), rs.getString("metode_bayar"), rs.getString("status"),
                rs.getTimestamp("waktu_transaksi").toLocalDateTime()), args);
    }
}
