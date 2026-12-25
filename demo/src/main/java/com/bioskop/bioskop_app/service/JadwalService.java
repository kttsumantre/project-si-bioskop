package com.bioskop.bioskop_app.service;

import com.bioskop.bioskop_app.model.Film;
import com.bioskop.bioskop_app.model.Jadwal;
import com.bioskop.bioskop_app.util.AppException;
import com.bioskop.bioskop_app.util.Db;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class JadwalService implements CrudService<Jadwal> {
    private static final int JEDA_MENIT = 15;
    private static final String SELECT = "SELECT j.*, f.title, f.duration FROM jadwal j JOIN film f USING (id_film) ";

    private static Jadwal map(ResultSet rs) throws SQLException {
        return new Jadwal(rs.getInt("id_jadwal"), rs.getInt("id_film"), rs.getString("title"), rs.getString("studio"),
                LocalDate.parse(rs.getString("tanggal")), LocalTime.parse(rs.getString("jam_tayang")));
    }

    @Override
    public void create(Jadwal j) {
        validate(j);
        Db.update("INSERT INTO jadwal (id_film, studio, tanggal, jam_tayang) VALUES (?,?,?,?)",
                j.getIdFilm(), j.getStudio(), j.getTanggal().toString(), j.getJamTayang().toString());
    }

    @Override
    public List<Jadwal> readAll() {
        return Db.query(SELECT + "ORDER BY j.tanggal, j.jam_tayang, j.studio", JadwalService::map);
    }

    /** Semua jadwal mendatang lintas film (untuk badge format studio di katalog). */
    public List<Jadwal> getSemuaMendatang() {
        return Db.query(SELECT + "WHERE j.tanggal>=? ORDER BY j.tanggal, j.jam_tayang",
                        JadwalService::map, LocalDate.now().toString())
                .stream().filter(j -> !j.sudahLewat()).toList();
    }

    /** Jadwal yang masih bisa dipesan untuk satu film. */
    public List<Jadwal> getMendatang(Film film) {
        return Db.query(SELECT + "WHERE j.id_film=? AND j.tanggal>=? ORDER BY j.tanggal, j.jam_tayang",
                        JadwalService::map, film.getId(), LocalDate.now().toString())
                .stream().filter(j -> !j.sudahLewat()).toList();
    }

    @Override
    public void update(Jadwal j) {
        cekBelumAdaTransaksi(j.getId(), "diubah");
        validate(j);
        Db.update("UPDATE jadwal SET id_film=?, studio=?, tanggal=?, jam_tayang=? WHERE id_jadwal=?",
                j.getIdFilm(), j.getStudio(), j.getTanggal().toString(), j.getJamTayang().toString(), j.getId());
    }

    @Override
    public void delete(int id) {
        cekBelumAdaTransaksi(id, "dihapus");
        Db.update("DELETE FROM jadwal WHERE id_jadwal=?", id);
    }

    private void cekBelumAdaTransaksi(int id, String aksi) {
        if (!Db.query("SELECT 1 FROM transaksi WHERE id_jadwal=? LIMIT 1", rs -> 1, id).isEmpty()) {
            throw new AppException("Jadwal ini sudah punya riwayat transaksi sehingga tidak bisa " + aksi + ".");
        }
    }

    /** Menolak jadwal lampau dan jadwal yang bertabrakan di studio yang sama. */
    private void validate(Jadwal j) {
        if (j.sudahLewat()) throw new AppException("Waktu tayang sudah lewat.");
        int durasi = Db.query("SELECT duration FROM film WHERE id_film=?", rs -> rs.getInt(1), j.getIdFilm())
                .stream().findFirst().orElseThrow(() -> new AppException("Film tidak ditemukan."));
        LocalDateTime mulai = LocalDateTime.of(j.getTanggal(), j.getJamTayang());
        LocalDateTime selesai = mulai.plusMinutes(durasi + JEDA_MENIT);

        Db.query(SELECT + "WHERE j.studio=? AND j.id_jadwal<>? AND j.tanggal BETWEEN ? AND ?",
                rs -> {
                    Jadwal lain = map(rs);
                    LocalDateTime m = LocalDateTime.of(lain.getTanggal(), lain.getJamTayang());
                    if (mulai.isBefore(m.plusMinutes(rs.getInt("duration") + JEDA_MENIT)) && m.isBefore(selesai)) {
                        throw new AppException("Bentrok dengan \"" + lain.getFilmTitle() + "\" pukul "
                                + lain.getJamTayang() + " di " + lain.getStudio() + ".");
                    }
                    return lain;
                },
                j.getStudio(), j.getId(), j.getTanggal().minusDays(1).toString(), j.getTanggal().plusDays(1).toString());
    }
}
