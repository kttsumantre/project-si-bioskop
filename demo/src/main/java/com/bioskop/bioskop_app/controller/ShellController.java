package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.util.AppException;
import com.bioskop.bioskop_app.util.Navigator;
import com.bioskop.bioskop_app.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;

/** Kerangka sidebar + area konten untuk admin maupun pelanggan. */
public abstract class ShellController {
    @FXML private StackPane content;
    @FXML private Label lblUser;
    private Button aktif;

    protected void initUser() {
        lblUser.setText(SessionManager.getCurrentUser().getNamaLengkap());
    }

    protected void highlight(Button menu) {
        if (aktif != null) aktif.getStyleClass().remove("nav-active");
        menu.getStyleClass().add("nav-active");
        aktif = menu;
    }

    @SuppressWarnings("unchecked")
    <S extends ShellController> void open(String page) {
        try {
            FXMLLoader loader = Navigator.loader(page);
            content.getChildren().setAll(loader.<javafx.scene.Node>load());
            PageController<S> controller = loader.getController();
            controller.attach((S) this);
        } catch (IOException e) {
            throw new AppException("Halaman gagal dibuka: " + page, e);
        }
    }

    @FXML
    private void handleLogout() {
        if (Ui.confirm("Keluar dari akun ini?")) Navigator.showLogin();
    }
}
