package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.service.TransaksiService;
import com.bioskop.bioskop_app.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class AdminController extends ShellController {
    @FXML private HBox brandBox;
    @FXML private StackPane avatarHolder;
    @FXML private Button navRingkasan, navFilm, navJadwal, navTransaksi;
    @FXML private Label lblPendingBadge;

    @FXML
    private void initialize() {
        setActiveStyleClass("nav-active");
        initUser();

        VBox brandText = new VBox(1,
                Ui.label("XXI BACKOFFICE", "xxi-brand-name"),
                Ui.label("CINEMA MANAGEMENT", "xxi-brand-sub"));
        brandBox.getChildren().setAll(Ui.brandCrest(40), brandText);

        String nama = SessionManager.getCurrentUser() == null ? "A" : SessionManager.getCurrentUser().getNamaLengkap();
        avatarHolder.getChildren().setAll(Ui.avatar(nama, 34));

        refreshPendingBadge();
        showRingkasan();
    }

    public void refreshPendingBadge() {
        try {
            int pending = new TransaksiService().countMenunggu();
            lblPendingBadge.setText(String.valueOf(pending));
            lblPendingBadge.setVisible(pending > 0);
            lblPendingBadge.setManaged(pending > 0);
        } catch (RuntimeException ignored) { }
    }

    @FXML public void showRingkasan() { go(navRingkasan, "admin/ringkasan"); }
    @FXML public void showFilm() { go(navFilm, "admin/film"); }
    @FXML public void showJadwal() { go(navJadwal, "admin/jadwal"); }
    @FXML public void showTransaksi() { go(navTransaksi, "admin/transaksi"); }

    private void go(Button menu, String page) {
        highlight(menu);
        refreshPendingBadge();
        open(page);
    }
}
