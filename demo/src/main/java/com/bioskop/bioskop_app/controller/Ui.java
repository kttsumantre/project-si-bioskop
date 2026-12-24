package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Film;
import com.bioskop.bioskop_app.model.Transaksi;
import com.bioskop.bioskop_app.util.AppException;
import com.bioskop.bioskop_app.util.FormatUtil;
import com.bioskop.bioskop_app.util.Navigator;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Function;

/** Komponen dan dialog yang dipakai bersama. */
final class Ui {
    private Ui() { }

    /** Menjalankan aksi dan menampilkan kesalahan sebagai dialog. */
    static boolean guard(Runnable aksi) {
        try {
            aksi.run();
            return true;
        } catch (AppException e) {
            show(Alert.AlertType.WARNING, e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            show(Alert.AlertType.ERROR, "Terjadi kesalahan tak terduga: " + e.getMessage());
        }
        return false;
    }

    static void info(String pesan) { show(Alert.AlertType.INFORMATION, pesan); }

    static boolean confirm(String pesan) {
        return show(Alert.AlertType.CONFIRMATION, pesan);
    }

    private static boolean show(Alert.AlertType type, String pesan) {
        Alert a = new Alert(type);
        a.initOwner(Navigator.stage());
        a.setTitle("Bioskop XXI Pro");
        a.setHeaderText(null);
        a.setGraphic(null);
        a.setContentText(pesan);
        a.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        a.getDialogPane().getStylesheets().add(Navigator.stylesheet());
        return a.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }

    static Label label(String teks, String... kelas) {
        Label l = new Label(teks);
        l.getStyleClass().addAll(kelas);
        l.setWrapText(true);
        return l;
    }

    static HBox row(String kiri, String kanan, String kelas) {
        Label a = label(kiri, "muted");
        Label b = label(kanan, kelas);
        a.setMinWidth(Region.USE_PREF_SIZE);
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox h = new HBox(12, a, space, b);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    /** Poster tipografis, warnanya mengikuti genre. */
    static StackPane poster(Film f, double width, double height) {
        Label judul = label(f.getTitle(), "poster-title");
        Label rating = label(f.getRating(), "rating");
        StackPane p = new StackPane(judul, rating);
        p.getStyleClass().addAll("poster", "genre-" + f.getGenre().toLowerCase().replaceAll("[^a-z]", ""));
        StackPane.setAlignment(judul, Pos.BOTTOM_LEFT);
        StackPane.setAlignment(rating, Pos.TOP_RIGHT);
        p.setMinSize(width, height);
        p.setPrefSize(width, height);
        p.setMaxSize(width, height);
        return p;
    }

    static HBox stepper(int aktif) {
        String[] nama = {"Pilih film", "Jadwal & kursi", "Pembayaran", "E-tiket"};
        HBox box = new HBox(8);
        for (int i = 0; i < nama.length; i++) {
            box.getChildren().add(label((i + 1) + ". " + nama[i], "step", i + 1 == aktif ? "step-on" : "step-off"));
        }
        return box;
    }

    static <T> void column(TableView<T> table, String judul, double lebar, Function<T, String> nilai) {
        TableColumn<T, String> c = new TableColumn<>(judul);
        c.setPrefWidth(lebar);
        c.setCellValueFactory(d -> new ReadOnlyStringWrapper(nilai.apply(d.getValue())));
        table.getColumns().add(c);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    static void transaksiColumns(TableView<Transaksi> t, boolean denganPelanggan) {
        column(t, "Kode", 95, Transaksi::getKodeBooking);
        if (denganPelanggan) column(t, "Pelanggan", 110, Transaksi::getNamaPelanggan);
        column(t, "Film", 140, Transaksi::getFilmTitle);
        column(t, "Jadwal", 230, x -> x.getStudio() + ", " + x.getJadwalTeks());
        column(t, "Kursi", 70, Transaksi::getKursi);
        column(t, "Total", 95, x -> FormatUtil.rupiah(x.getTotalHarga()));
        column(t, "Metode", 110, Transaksi::getMetodeBayar);
        column(t, "Status", 80, Transaksi::getStatus);
        column(t, "Dipesan", 130, x -> FormatUtil.waktu(x.getWaktu()));
    }
}
