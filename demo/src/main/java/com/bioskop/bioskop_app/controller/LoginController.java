package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.User;
import com.bioskop.bioskop_app.service.AuthService;
import com.bioskop.bioskop_app.util.Navigator;
import com.bioskop.bioskop_app.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class LoginController {
    @FXML private TextField tfUsername, tfRegNama, tfRegUsername;
    @FXML private PasswordField pfPassword, pfRegPassword, pfRegUlang;
    @FXML private VBox boxLogin, boxRegister;
    @FXML private ToggleButton btnMasuk, btnDaftar;

    private final AuthService auth = new AuthService();

    @FXML private void initialize() { showLogin(); }

    @FXML private void showLogin() { pilih(true); }
    @FXML private void showRegister() { pilih(false); }

    private void pilih(boolean login) {
        btnMasuk.setSelected(login);
        btnDaftar.setSelected(!login);
        boxLogin.setVisible(login);
        boxLogin.setManaged(login);
        boxRegister.setVisible(!login);
        boxRegister.setManaged(!login);
    }

    @FXML
    private void handleSubmit() {
        if (boxLogin.isVisible()) handleLogin();
        else handleRegister();
    }

    private void handleLogin() {
        Ui.guard(() -> {
            String username = tfUsername.getText().trim();
            if (username.isEmpty() || pfPassword.getText().isEmpty()) {
                Ui.info("Isi username dan password.");
                return;
            }
            User user = auth.login(username, pfPassword.getText());
            SessionManager.setCurrentUser(user);
            Navigator.showHome(user.isAdmin());
        });
    }

    private void handleRegister() {
        Ui.guard(() -> {
            if (!pfRegPassword.getText().equals(pfRegUlang.getText())) {
                Ui.info("Konfirmasi password tidak sama.");
                return;
            }
            String username = tfRegUsername.getText().trim();
            auth.register(tfRegNama.getText().trim(), username, pfRegPassword.getText());
            Ui.info("Akun berhasil dibuat. Silakan masuk.");
            tfUsername.setText(username);
            showLogin();
            pfPassword.requestFocus();
        });
    }
}
