package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.util.AppException;
import com.bioskop.bioskop_app.util.Navigator;
import com.bioskop.bioskop_app.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;

/** Kerangka navigasi + area konten untuk admin maupun pelanggan. */
public abstract class ShellController {
    @FXML private StackPane content;
    @FXML private Label lblUser;
    private Button aktif;
    private String activeClass = "nav-active";
    private PageController<?> currentController;

    protected void setActiveStyleClass(String cls) {
        this.activeClass = cls;
    }

    protected void initUser() {
        if (lblUser != null && SessionManager.getCurrentUser() != null) {
            lblUser.setText(SessionManager.getCurrentUser().getNamaLengkap());
        }
    }

    protected void highlight(Button menu) {
        if (aktif != null) aktif.getStyleClass().remove(activeClass);
        if (menu != null) {
            if (!menu.getStyleClass().contains(activeClass)) {
                menu.getStyleClass().add(activeClass);
            }
            aktif = menu;
        } else {
            aktif = null;
        }
    }

    @SuppressWarnings("unchecked")
    <S extends ShellController> void open(String page) {
        if (currentController != null) {
            try {
                currentController.onHide();
            } catch (RuntimeException ignored) { }
        }
        try {
            FXMLLoader loader = Navigator.loader(page);
            Node view = loader.load();
            content.getChildren().setAll(view);
            PageController<S> controller = loader.getController();
            currentController = controller;
            controller.attach((S) this);
        } catch (IOException e) {
            throw new AppException("Halaman gagal dibuka: " + page, e);
        }
    }

    @FXML
    protected void handleLogout() {
        if (Ui.confirm("Apakah Anda yakin ingin keluar dari akun ini?")) {
            if (currentController != null) {
                try { currentController.onHide(); } catch (RuntimeException ignored) { }
            }
            Navigator.showLogin();
        }
    }
}
