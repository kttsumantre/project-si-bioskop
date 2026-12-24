package com.bioskop.bioskop_app.model;

import java.time.LocalDateTime;

public class Transaksi extends Entity {
    private final String kodeBooking, namaPelanggan, filmTitle, studio, jadwalTeks, kursi, metodeBayar, status;
    private final int jumlahTiket;
    private final long diskon, totalHarga;
    private final LocalDateTime waktu;

    public Transaksi(int id, String kodeBooking, String namaPelanggan, String filmTitle, String studio,
                     String jadwalTeks, String kursi, int jumlahTiket, long diskon, long totalHarga,
                     String metodeBayar, String status, LocalDateTime waktu) {
        super(id);
        this.kodeBooking = kodeBooking;
        this.namaPelanggan = namaPelanggan;
        this.filmTitle = filmTitle;
        this.studio = studio;
        this.jadwalTeks = jadwalTeks;
        this.kursi = kursi;
        this.jumlahTiket = jumlahTiket;
        this.diskon = diskon;
        this.totalHarga = totalHarga;
        this.metodeBayar = metodeBayar;
        this.status = status;
        this.waktu = waktu;
    }
    public String getKodeBooking() { return kodeBooking; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public String getFilmTitle() { return filmTitle; }
    public String getStudio() { return studio; }
    public String getJadwalTeks() { return jadwalTeks; }
    public String getKursi() { return kursi; }
    public int getJumlahTiket() { return jumlahTiket; }
    public long getDiskon() { return diskon; }
    public long getTotalHarga() { return totalHarga; }
    public String getMetodeBayar() { return metodeBayar; }
    public String getStatus() { return status; }
    public LocalDateTime getWaktu() { return waktu; }
    @Override public String getInfo() { return kodeBooking + " - " + filmTitle + " (" + kursi + ")"; }
}
