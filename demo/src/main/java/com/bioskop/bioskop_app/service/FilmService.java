package com.bioskop.bioskop_app.service;

import com.bioskop.bioskop_app.model.Film;
import com.bioskop.bioskop_app.util.AppException;
import com.bioskop.bioskop_app.util.Db;

import java.util.List;

public class FilmService implements CrudService<Film> {
    @Override
    public void create(Film f) {
        validate(f);
        Db.update("INSERT INTO film (title, genre, duration, price, rating, status, sinopsis) VALUES (?,?,?,?,?,?,?)",
                f.getTitle(), f.getGenre(), f.getDuration(), f.getPrice(), f.getRating(), f.getStatus(), f.getSinopsis());
    }

    @Override
    public List<Film> readAll() {
        return Db.query("SELECT * FROM film ORDER BY title", rs -> new Film(rs.getInt("id_film"),
                rs.getString("title"), rs.getString("genre"), rs.getInt("duration"), rs.getLong("price"),
                rs.getString("rating"), rs.getString("status"), rs.getString("sinopsis")));
    }

    @Override
    public void update(Film f) {
        validate(f);
        Db.update("UPDATE film SET title=?, genre=?, duration=?, price=?, rating=?, status=?, sinopsis=? WHERE id_film=?",
                f.getTitle(), f.getGenre(), f.getDuration(), f.getPrice(), f.getRating(), f.getStatus(),
                f.getSinopsis(), f.getId());
    }

    @Override
    public void delete(int id) {
        if (!Db.query("SELECT 1 FROM jadwal WHERE id_film=? LIMIT 1", rs -> 1, id).isEmpty()) {
            throw new AppException("Film ini masih punya jadwal tayang. Hapus jadwalnya dulu, "
                    + "atau ubah status film menjadi \"Tidak Tayang\".");
        }
        Db.update("DELETE FROM film WHERE id_film=?", id);
    }

    private void validate(Film f) {
        if (f.getTitle().isBlank() || f.getTitle().length() > 150) throw new AppException("Judul wajib diisi (maksimal 150 karakter).");
        if (f.getGenre() == null || f.getRating() == null || f.getStatus() == null) throw new AppException("Pilih genre, rating, dan status.");
        if (f.getDuration() < 1 || f.getDuration() > 400) throw new AppException("Durasi harus 1-400 menit.");
        if (f.getPrice() < 1000 || f.getPrice() > 1_000_000) throw new AppException("Harga harus Rp 1.000 sampai Rp 1.000.000.");
    }
}
