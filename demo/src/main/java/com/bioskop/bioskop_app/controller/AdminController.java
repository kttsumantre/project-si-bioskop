package com.bioskop.bioskop_app.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class AdminController extends ShellController {
    @FXML private Button navRingkasan, navFilm, navJadwal, navTransaksi;

    @FXML
    private void initialize() {
        initUser();
        showRingkasan();
    }
    @FXML private void showRingkasan() { go(navRingkasan, "admin/ringkasan"); }
    @FXML private void showFilm() { go(navFilm, "admin/film"); }
    @FXML private void showJadwal() { go(navJadwal, "admin/jadwal"); }
    @FXML private void showTransaksi() { go(navTransaksi, "admin/transaksi"); }

    private void go(Button menu, String page) {
        highlight(menu);
        open(page);
    }
}
