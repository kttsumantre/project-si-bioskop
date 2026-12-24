package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Film;
import com.bioskop.bioskop_app.model.Transaksi;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class CustomerController extends ShellController {
    @FXML private Button navBeranda, navRiwayat;
    BookingContext booking;
    Transaksi tiket;

    @FXML
    private void initialize() {
        initUser();
        showBeranda();
    }

    @FXML
    void showBeranda() {
        booking = null;
        highlight(navBeranda);
        open("customer/katalog");
    }

    @FXML
    void showRiwayat() {
        highlight(navRiwayat);
        open("customer/riwayat");
    }

    void pesan(Film film) {
        booking = new BookingContext(film);
        showKursi();
    }
    void showKursi() { open("customer/kursi"); }
    void showCheckout() { open("customer/checkout"); }
    void showTiket(Transaksi t) {
        tiket = t;
        booking = null;
        open("customer/tiket");
    }
}
