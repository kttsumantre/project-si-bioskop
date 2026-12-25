package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.User;
import com.bioskop.bioskop_app.service.AuthService;
import com.bioskop.bioskop_app.util.AppException;
import com.bioskop.bioskop_app.util.Navigator;
import com.bioskop.bioskop_app.util.PosterStore;
import com.bioskop.bioskop_app.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;

public class LoginController {
    @FXML private StackPane backdropPane, pwTrack;
    @FXML private HBox brandHeader, alertBox;
    @FXML private Label lblAlert, lblPwStrength, lblPwMatch;
    @FXML private TextField tfUsername, tfPasswordVisible, tfRegNama, tfRegUsername, tfRegPasswordVisible;
    @FXML private PasswordField pfPassword, pfRegPassword, pfRegUlang;
    @FXML private VBox boxLogin, boxRegister;
    @FXML private ToggleButton btnMasuk, btnDaftar;
    @FXML private Button btnToggleLoginPw, btnToggleRegPw;
    @FXML private Region pwFill;

    private final AuthService auth = new AuthService();
    private boolean showLoginPw, showRegPw;

    @FXML
    private void initialize() {
        Image backdrop = PosterStore.cinemaBackdrop();
        if (backdrop != null && backdrop.getWidth() > 0) {
            BackgroundSize bgSize = new BackgroundSize(100, 100, true, true, false, true);
            backdropPane.setBackground(new Background(new BackgroundImage(
                    backdrop, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, bgSize)));
        }

        VBox titleBox = new VBox(1,
                Ui.label("CINEMA XXI", "xxi-brand-name"),
                Ui.label("M.TIX TICKETING", "xxi-brand-sub"));
        brandHeader.getChildren().setAll(Ui.brandCrest(44), titleBox);

        tfPasswordVisible.textProperty().bindBidirectional(pfPassword.textProperty());
        tfRegPasswordVisible.textProperty().bindBidirectional(pfRegPassword.textProperty());

        pfRegPassword.textProperty().addListener((o, a, b) -> {
            updatePasswordStrength(b);
            updatePasswordMatch();
        });
        pfRegUlang.textProperty().addListener((o, a, b) -> updatePasswordMatch());

        showLogin();
    }

    @FXML private void showLogin() { pilih(true); }
    @FXML private void showRegister() { pilih(false); }

    private void pilih(boolean login) {
        hideAlert();
        btnMasuk.setSelected(login);
        btnDaftar.setSelected(!login);
        boxLogin.setVisible(login);
        boxLogin.setManaged(login);
        boxRegister.setVisible(!login);
        boxRegister.setManaged(!login);
    }

    @FXML
    private void toggleLoginPassword() {
        showLoginPw = !showLoginPw;
        pfPassword.setVisible(!showLoginPw);
        pfPassword.setManaged(!showLoginPw);
        tfPasswordVisible.setVisible(showLoginPw);
        tfPasswordVisible.setManaged(showLoginPw);
        btnToggleLoginPw.setText(showLoginPw ? "Sembunyikan" : "Tampilkan");
    }

    @FXML
    private void toggleRegPassword() {
        showRegPw = !showRegPw;
        pfRegPassword.setVisible(!showRegPw);
        pfRegPassword.setManaged(!showRegPw);
        tfRegPasswordVisible.setVisible(showRegPw);
        tfRegPasswordVisible.setManaged(showRegPw);
        btnToggleRegPw.setText(showRegPw ? "Sembunyikan" : "Tampilkan");
    }

    private void updatePasswordStrength(String pw) {
        pwFill.getStyleClass().removeAll("pw-weak", "pw-mid", "pw-strong");
        if (pw == null || pw.isEmpty()) {
            pwFill.setPrefWidth(0);
            pwFill.setMaxWidth(0);
            lblPwStrength.setText("Min. 6 karakter");
            lblPwStrength.getStyleClass().setAll("caption");
            return;
        }
        int score = 0;
        if (pw.length() >= 6) score++;
        if (pw.length() >= 10) score++;
        if (pw.matches(".*[A-Z].*") && pw.matches(".*[a-z].*")) score++;
        if (pw.matches(".*\\d.*")) score++;
        if (pw.matches(".*[^A-Za-z0-9].*")) score++;

        double trackW = pwTrack.getWidth() > 0 ? pwTrack.getWidth() : 200;
        if (pw.length() < 6 || score <= 1) {
            pwFill.getStyleClass().add("pw-weak");
            pwFill.setPrefWidth(trackW * 0.33);
            pwFill.setMaxWidth(trackW * 0.33);
            lblPwStrength.setText(pw.length() < 6 ? "Terlalu pendek" : "Lemah");
            lblPwStrength.getStyleClass().setAll("caption", "danger-text");
        } else if (score <= 3) {
            pwFill.getStyleClass().add("pw-mid");
            pwFill.setPrefWidth(trackW * 0.66);
            pwFill.setMaxWidth(trackW * 0.66);
            lblPwStrength.setText("Cukup kuat");
            lblPwStrength.getStyleClass().setAll("caption", "gold");
        } else {
            pwFill.getStyleClass().add("pw-strong");
            pwFill.setPrefWidth(trackW);
            pwFill.setMaxWidth(trackW);
            lblPwStrength.setText("Sangat kuat");
            lblPwStrength.getStyleClass().setAll("caption", "emerald-text");
        }
    }

    private void updatePasswordMatch() {
        String p1 = pfRegPassword.getText();
        String p2 = pfRegUlang.getText();
        if (p2.isEmpty()) {
            lblPwMatch.setText("");
            lblPwMatch.getStyleClass().setAll("caption");
        } else if (p1.equals(p2)) {
            lblPwMatch.setText("Cocok");
            lblPwMatch.getStyleClass().setAll("caption", "emerald-text");
        } else {
            lblPwMatch.setText("Belum sama");
            lblPwMatch.getStyleClass().setAll("caption", "danger-text");
        }
    }

    private void showAlert(String msg, boolean success) {
        alertBox.getStyleClass().setAll(success ? "alert-success" : "alert-error");
        lblAlert.setText(msg);
        lblAlert.getStyleClass().setAll(success ? "emerald-text" : "danger-text");
        alertBox.setVisible(true);
        alertBox.setManaged(true);
    }

    private void hideAlert() {
        alertBox.setVisible(false);
        alertBox.setManaged(false);
    }

    @FXML
    private void handleSubmit() {
        if (boxLogin.isVisible()) handleLogin();
        else handleRegister();
    }

    private void handleLogin() {
        hideAlert();
        String username = tfUsername.getText().trim();
        String password = pfPassword.getText();
        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Isi username dan password Anda.", false);
            return;
        }
        try {
            User user = auth.login(username, password);
            SessionManager.setCurrentUser(user);
            Navigator.showHome(user.isAdmin());
        } catch (AppException e) {
            showAlert(e.getMessage(), false);
        } catch (RuntimeException e) {
            e.printStackTrace();
            showAlert("Gagal terhubung ke database: " + e.getMessage(), false);
        }
    }

    private void handleRegister() {
        hideAlert();
        String nama = tfRegNama.getText().trim();
        String username = tfRegUsername.getText().trim();
        String password = pfRegPassword.getText();
        String ulang = pfRegUlang.getText();

        if (nama.isEmpty() || username.isEmpty() || password.isEmpty()) {
            showAlert("Semua kolom pendaftaran wajib diisi.", false);
            return;
        }
        if (!password.equals(ulang)) {
            showAlert("Konfirmasi password tidak sama.", false);
            return;
        }
        try {
            auth.register(nama, username, password);
            tfRegNama.clear();
            tfRegUsername.clear();
            pfRegPassword.clear();
            pfRegUlang.clear();
            tfUsername.setText(username);
            pfPassword.clear();
            pilih(true);
            showAlert("Akun \"" + username + "\" berhasil dibuat. Silakan masuk.", true);
            pfPassword.requestFocus();
        } catch (AppException e) {
            showAlert(e.getMessage(), false);
        } catch (RuntimeException e) {
            e.printStackTrace();
            showAlert("Pendaftaran gagal: " + e.getMessage(), false);
        }
    }
}
