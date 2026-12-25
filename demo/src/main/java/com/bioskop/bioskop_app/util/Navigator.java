package com.bioskop.bioskop_app.util;

import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/** Satu Stage dan satu Scene; pindah halaman hanya mengganti root. */
public final class Navigator {
    private static final String BASE = "/com/bioskop/bioskop_app/";
    private static Stage stage;
    private Navigator() { }

    public static void start(Stage s) throws IOException {
        stage = s;
        Scene scene = new Scene(loader("login-view").load());
        scene.getStylesheets().add(stylesheet());
        stage.setScene(scene);
        stage.setTitle("Cinema XXI Pro — Sistem Pemesanan Tiket Bioskop");
        stage.getIcons().add(new Image(Objects.requireNonNull(Navigator.class.getResourceAsStream(BASE + "images/logo.png"))));
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        stage.setMinWidth(Math.min(1040, screen.getWidth()));
        stage.setMinHeight(Math.min(680, screen.getHeight()));
        windowed();
        stage.show();
    }

    public static FXMLLoader loader(String name) {
        return new FXMLLoader(Objects.requireNonNull(Navigator.class.getResource(BASE + name + ".fxml"), name));
    }
    public static String stylesheet() {
        return Objects.requireNonNull(Navigator.class.getResource(BASE + "theme.css")).toExternalForm();
    }
    public static Stage stage() { return stage; }

    public static void showHome(boolean admin) {
        stage.setTitle(admin ? "Cinema XXI Pro — Backoffice Admin" : "Cinema XXI Pro — Beli Tiket Bioskop");
        setRoot(admin ? "admin-view" : "customer-view");
        stage.setMaximized(true);
    }
    public static void showLogin() {
        SessionManager.clear();
        stage.setTitle("Cinema XXI Pro — Masuk / Buat Akun");
        setRoot("login-view");
        stage.setMaximized(false);
        windowed();
    }

    private static void windowed() {
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        stage.setWidth(Math.min(1160, screen.getWidth()));
        stage.setHeight(Math.min(740, screen.getHeight()));
        stage.centerOnScreen();
    }
    private static void setRoot(String name) {
        try {
            Parent root = loader(name).load();
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            throw new AppException("Halaman gagal dibuka: " + name, e);
        }
    }
}
