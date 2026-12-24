package com.bioskop.bioskop_app.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Jadwal extends Entity {
    private final int idFilm;
    private final String filmTitle, studio;
    private final LocalDate tanggal;
    private final LocalTime jamTayang;

    public Jadwal(int id, int idFilm, String filmTitle, String studio, LocalDate tanggal, LocalTime jamTayang) {
        super(id);
        this.idFilm = idFilm;
        this.filmTitle = filmTitle;
        this.studio = studio;
        this.tanggal = tanggal;
        this.jamTayang = jamTayang;
    }
    public int getIdFilm() { return idFilm; }
    public String getFilmTitle() { return filmTitle; }
    public String getStudio() { return studio; }
    public LocalDate getTanggal() { return tanggal; }
    public LocalTime getJamTayang() { return jamTayang; }
    public boolean sudahLewat() { return LocalDateTime.of(tanggal, jamTayang).isBefore(LocalDateTime.now()); }
    @Override public String getInfo() { return studio + ", " + tanggal + " " + jamTayang; }
}
