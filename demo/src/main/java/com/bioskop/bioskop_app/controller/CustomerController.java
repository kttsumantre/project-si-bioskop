package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Film;
import com.bioskop.bioskop_app.model.Promo;
import com.bioskop.bioskop_app.model.Transaksi;
import com.bioskop.bioskop_app.service.TransaksiService;
import com.bioskop.bioskop_app.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class CustomerController extends ShellController {
    @FXML private HBox brandBox;
    @FXML private StackPane avatarHolder;
    @FXML private Button navBeranda, navComingSoon, navPromo, navRiwayat;
    @FXML private Label lblActivePromo;

    BookingContext booking;
    Transaksi tiket;
    Promo pendingPromo;
    boolean comingSoonMode;

    @FXML
    private void initialize() {
        setActiveStyleClass("topnav-active");
        initUser();

        VBox brandText = new VBox(1,
                Ui.label("CINEMA XXI", "xxi-brand-name"),
                Ui.label("M.TIX ONLINE", "xxi-brand-sub"));
        brandBox.getChildren().setAll(Ui.brandCrest(38), brandText);

        String nama = SessionManager.getCurrentUser() == null ? "U" : SessionManager.getCurrentUser().getNamaLengkap();
        avatarHolder.getChildren().setAll(Ui.avatar(nama, 32));

        refreshTicketBadge();
        showBeranda();
    }

    @FXML
    private void handleBrandClick() {
        showBeranda();
    }

    @FXML
    void showBeranda() {
        booking = null;
        comingSoonMode = false;
        highlight(navBeranda);
        open("customer/katalog");
    }

    @FXML
    void showComingSoon() {
        booking = null;
        comingSoonMode = true;
        highlight(navComingSoon);
        open("customer/katalog");
    }

    @FXML
    void showPromo() {
        booking = null;
        highlight(navPromo);
        open("customer/promo");
    }

    @FXML
    void showRiwayat() {
        highlight(navRiwayat);
        refreshTicketBadge();
        open("customer/riwayat");
    }

    void pilihPromoUntukPesanan(Promo promo) {
        this.pendingPromo = promo;
        updatePromoBadge();
    }

    void updatePromoBadge() {
        if (pendingPromo == null) {
            lblActivePromo.setVisible(false);
            lblActivePromo.setManaged(false);
        } else {
            lblActivePromo.setText("VOUCHER AKTIF: " + pendingPromo.name() + " (-" + pendingPromo.getPersen() + "%)");
            lblActivePromo.setVisible(true);
            lblActivePromo.setManaged(true);
        }
    }

    void refreshTicketBadge() {
        try {
            if (SessionManager.getCurrentUser() == null) return;
            long aktif = new TransaksiService().getByUser(SessionManager.getCurrentUser().getId()).stream()
                    .filter(t -> !"BATAL".equals(t.getStatus())).count();
            navRiwayat.setText(aktif > 0 ? "Tiket Saya (" + aktif + ")" : "Tiket Saya");
        } catch (RuntimeException ignored) { }
    }

    /** Memulai alur pemesanan Cinema XXI dari langkah 1: Detail Film & Pilih Jadwal. */
    void pesan(Film film) {
        booking = new BookingContext(film, pendingPromo);
        highlight(navBeranda);
        showDetail();
    }

    void showDetail() {
        open("customer/detail");
    }

    void showKursi() {
        open("customer/kursi");
    }

    void showCheckout() {
        open("customer/checkout");
    }

    void showTiket(Transaksi t) {
        tiket = t;
        booking = null;
        pendingPromo = null;
        updatePromoBadge();
        refreshTicketBadge();
        open("customer/tiket");
    }
}
