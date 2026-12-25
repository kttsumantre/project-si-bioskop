package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Film;
import com.bioskop.bioskop_app.model.Transaksi;
import com.bioskop.bioskop_app.util.AppException;
import com.bioskop.bioskop_app.util.FormatUtil;
import com.bioskop.bioskop_app.util.Navigator;
import com.bioskop.bioskop_app.util.PosterStore;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.List;
import java.util.function.Function;

/** Komponen UI Cinema XXI yang dipakai bersama lintas halaman. */
final class Ui {
    private Ui() { }

    static boolean guard(Runnable aksi) {
        try {
            aksi.run();
            return true;
        } catch (AppException e) {
            show(Alert.AlertType.WARNING, "Perhatian", e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            show(Alert.AlertType.ERROR, "Terjadi Kesalahan", "Terjadi kesalahan tak terduga: " + e.getMessage());
        }
        return false;
    }

    static void info(String pesan) {
        show(Alert.AlertType.INFORMATION, "Informasi", pesan);
    }

    static boolean confirm(String pesan) {
        return show(Alert.AlertType.CONFIRMATION, "Konfirmasi", pesan);
    }

    private static boolean show(Alert.AlertType type, String title, String pesan) {
        Alert a = new Alert(type);
        a.initOwner(Navigator.stage());
        a.setTitle("Cinema XXI — " + title);
        a.setHeaderText(null);
        a.setGraphic(null);
        a.setContentText(pesan);
        a.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        a.getDialogPane().setMinWidth(380);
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
        b.setWrapText(true);
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox h = new HBox(12, a, space, b);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    /** Emblem logo XXI dari gambar ikon aplikasi yang dipotong rapi. */
    static StackPane brandCrest(double size) {
        Image logo = PosterStore.appLogo();
        if (logo != null && logo.getWidth() > 0) {
            ImageView iv = coverView(logo, size, size);
            Rectangle clip = new Rectangle(size, size);
            clip.setArcWidth(16);
            clip.setArcHeight(16);
            iv.setClip(clip);
            StackPane wrap = new StackPane(iv);
            wrap.getStyleClass().add("xxi-crest");
            wrap.setMinSize(size, size);
            wrap.setPrefSize(size, size);
            wrap.setMaxSize(size, size);
            return wrap;
        }
        Label xxi = new Label("XXI");
        xxi.getStyleClass().add("xxi-crest-text");
        xxi.setStyle("-fx-font-size: " + Math.round(size * 0.40) + "px;");
        StackPane badge = new StackPane(xxi);
        badge.getStyleClass().add("xxi-crest");
        badge.setMinSize(size, size);
        badge.setPrefSize(size, size);
        badge.setMaxSize(size, size);
        return badge;
    }

    /** ImageView dengan center-crop (object-fit: cover) agar gambar tidak pernah gepeng. */
    static ImageView coverView(Image img, double targetW, double targetH) {
        ImageView iv = new ImageView(img);
        iv.setSmooth(true);
        iv.setPreserveRatio(false);
        iv.setFitWidth(targetW);
        iv.setFitHeight(targetH);

        double iw = img.getWidth();
        double ih = img.getHeight();
        if (iw > 0 && ih > 0 && targetW > 0 && targetH > 0) {
            double imgRatio = iw / ih;
            double boxRatio = targetW / targetH;
            double vw, vh, vx, vy;
            if (imgRatio > boxRatio) {
                vh = ih;
                vw = ih * boxRatio;
                vx = (iw - vw) / 2.0;
                vy = 0;
            } else {
                vw = iw;
                vh = iw / boxRatio;
                vx = 0;
                vy = (ih - vh) / 2.0;
            }
            iv.setViewport(new Rectangle2D(vx, vy, vw, vh));
        }
        return iv;
    }

    /** Avatar bulat berinisial. */
    static StackPane avatar(String nama, double size) {
        String inisial = "U";
        if (nama != null && !nama.isBlank()) {
            String[] parts = nama.trim().split("\\s+");
            inisial = parts.length == 1
                    ? parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase()
                    : (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
        }
        Label lbl = new Label(inisial);
        lbl.getStyleClass().add("avatar-text");
        StackPane p = new StackPane(lbl);
        p.getStyleClass().add("avatar");
        p.setMinSize(size, size);
        p.setPrefSize(size, size);
        p.setMaxSize(size, size);
        return p;
    }

    static Label ratingBadge(String rating) {
        String r = rating == null ? "SU" : rating;
        String cls = switch (r) {
            case "17+" -> "rating-17";
            case "13+" -> "rating-13";
            default -> "rating-su";
        };
        Label l = new Label(r);
        l.getStyleClass().add(cls);
        return l;
    }

    static String studioTier(String studio) {
        if (studio == null) return "REGULAR 2D";
        String u = studio.toUpperCase();
        if (u.contains("IMAX")) return "IMAX";
        if (u.contains("PREMIERE")) return "THE PREMIERE";
        return "REGULAR 2D";
    }

    static Label studioBadge(String studio) {
        String tier = studioTier(studio);
        Label l = new Label(tier);
        l.getStyleClass().add("badge");
        switch (tier) {
            case "IMAX" -> l.getStyleClass().add("badge-imax");
            case "THE PREMIERE" -> l.getStyleClass().add("badge-premiere");
            default -> l.getStyleClass().add("badge-regular");
        }
        return l;
    }

    static Label statusBadge(String status) {
        String s = status == null ? "-" : status;
        Label l = new Label(s);
        l.getStyleClass().add("badge");
        switch (s) {
            case "LUNAS", Film.TAYANG, "Mendatang" -> l.getStyleClass().add("badge-emerald");
            case "MENUNGGU", "Coming Soon" -> l.getStyleClass().add("badge-warning");
            case "BATAL" -> l.getStyleClass().add("badge-danger");
            default -> l.getStyleClass().add("badge-muted");
        }
        return l;
    }

    /** Poster film fotografi penuh (2:3) dari PosterStore dengan badge usia di sudut kanan atas. */
    static StackPane poster(Film f, double width, double height) {
        return poster(f.getTitle(), f.getGenre(), f.getRating(), null, width, height);
    }

    static StackPane poster(Film f, List<String> formats, double width, double height) {
        String fmt = (formats == null || formats.isEmpty()) ? null : formats.get(0);
        return poster(f.getTitle(), f.getGenre(), f.getRating(), fmt, width, height);
    }

    static StackPane poster(String title, String genre, String rating,
                            String formatTag, double width, double height) {
        StackPane frame = new StackPane();
        frame.getStyleClass().add("poster-frame");
        frame.setMinSize(width, height);
        frame.setPrefSize(width, height);
        frame.setMaxSize(width, height);

        Image img = PosterStore.posterFor(title);
        if (img != null && img.getWidth() > 0) {
            ImageView iv = coverView(img, width, height);
            frame.getChildren().add(iv);
        } else {
            Region fallback = new Region();
            fallback.getStyleClass().add("poster-fallback");
            VBox placeholder = new VBox(6,
                    label(title == null || title.isBlank() ? "Poster Film" : title, "card-title"),
                    label(genre == null ? "" : genre, "caption"));
            placeholder.setAlignment(Pos.BOTTOM_LEFT);
            placeholder.setPadding(new Insets(12));
            frame.getChildren().addAll(fallback, placeholder);
        }

        // Overlay sudut atas hanya jika ukuran poster cukup besar (bukan thumbnail mikro)
        if (width >= 90) {
            Region bottomScrim = new Region();
            bottomScrim.getStyleClass().add("poster-scrim-bottom");

            HBox topBar = new HBox(6);
            topBar.setAlignment(Pos.CENTER_LEFT);
            if (formatTag != null && !formatTag.isBlank() && width >= 150) {
                topBar.getChildren().add(studioBadge(formatTag));
            }
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            topBar.getChildren().addAll(spacer, ratingBadge(rating));

            BorderPane overlay = new BorderPane();
            overlay.setPadding(new Insets(width < 130 ? 7 : 10));
            overlay.setTop(topBar);
            frame.getChildren().addAll(bottomScrim, overlay);
        }

        Rectangle clip = new Rectangle(width, height);
        clip.setArcWidth(22);
        clip.setArcHeight(22);
        frame.setClip(clip);
        return frame;
    }

    /** Stepper 4-langkah Cinema XXI: 1. Jadwal -> 2. Kursi -> 3. Pembayaran -> 4. E-Tiket. */
    static HBox stepper(int aktif) {
        String[] nama = {"Pilih Jadwal", "Pilih Kursi", "Pembayaran", "E-Tiket"};
        HBox bar = new HBox(12);
        bar.getStyleClass().add("stepper-bar");
        bar.setAlignment(Pos.CENTER_LEFT);
        for (int i = 0; i < nama.length; i++) {
            int step = i + 1;
            boolean done = step < aktif;
            boolean on = step == aktif;

            Label circle = new Label(done ? "✓" : String.valueOf(step));
            circle.getStyleClass().addAll("step-circle",
                    done ? "step-circle-done" : (on ? "step-circle-on" : "step-circle-off"));

            Label text = new Label(nama[i]);
            text.getStyleClass().add(done ? "step-label-done" : (on ? "step-label-on" : "step-label-off"));

            HBox item = new HBox(8, circle, text);
            item.setAlignment(Pos.CENTER_LEFT);
            bar.getChildren().add(item);

            if (i < nama.length - 1) {
                Region line = new Region();
                line.getStyleClass().add(done ? "step-connector-done" : "step-connector");
                HBox.setHgrow(line, Priority.ALWAYS);
                line.setMinWidth(24);
                bar.getChildren().add(line);
            }
        }
        return bar;
    }

    /** Menggambar QR Code deterministik dari kode booking pada JavaFX Canvas. */
    static StackPane qrCode(String code, double size) {
        Canvas canvas = new Canvas(size, size);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        int n = 21;
        double cell = size / (n + 2.0);

        gc.setFill(Color.WHITE);
        gc.fillRoundRect(0, 0, size, size, 10, 10);
        gc.setFill(Color.web("#09090B"));

        boolean[][] m = new boolean[n][n];
        drawFinder(m, 0, 0);
        drawFinder(m, n - 7, 0);
        drawFinder(m, 0, n - 7);

        long seed = 1469598103934665603L;
        if (code != null) {
            for (int i = 0; i < code.length(); i++) {
                seed ^= code.charAt(i);
                seed *= 1099511628211L;
            }
        }
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                boolean inFinder = (r < 8 && c < 8) || (r < 8 && c >= n - 8) || (r >= n - 8 && c < 8);
                if (inFinder) continue;
                if (r == 6 || c == 6) {
                    m[r][c] = (r + c) % 2 == 0;
                } else {
                    seed ^= (seed << 13);
                    seed ^= (seed >>> 7);
                    seed ^= (seed << 17);
                    m[r][c] = (seed & 1L) == 0L;
                }
            }
        }

        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                if (m[r][c]) {
                    gc.fillRect((c + 1) * cell, (r + 1) * cell, Math.ceil(cell), Math.ceil(cell));
                }
            }
        }

        StackPane wrap = new StackPane(canvas);
        wrap.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 6;");
        wrap.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return wrap;
    }

    private static void drawFinder(boolean[][] m, int r0, int c0) {
        for (int r = 0; r < 7; r++) {
            for (int c = 0; c < 7; c++) {
                boolean border = r == 0 || r == 6 || c == 0 || c == 6;
                boolean inner = r >= 2 && r <= 4 && c >= 2 && c <= 4;
                m[r0 + r][c0 + c] = border || inner;
            }
        }
    }

    static <T> void column(TableView<T> table, String judul, double lebar, Function<T, String> nilai) {
        TableColumn<T, String> c = new TableColumn<>(judul);
        c.setPrefWidth(lebar);
        c.setCellValueFactory(d -> new ReadOnlyStringWrapper(nilai.apply(d.getValue())));
        table.getColumns().add(c);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    static <T> void badgeColumn(TableView<T> table, String judul, double lebar,
                                Function<T, String> nilai, Function<String, Label> factory) {
        TableColumn<T, String> c = new TableColumn<>(judul);
        c.setPrefWidth(lebar);
        c.setCellValueFactory(d -> new ReadOnlyStringWrapper(nilai.apply(d.getValue())));
        c.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    setGraphic(factory.apply(item));
                    setText(null);
                }
            }
        });
        table.getColumns().add(c);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    static void transaksiColumns(TableView<Transaksi> t, boolean denganPelanggan) {
        column(t, "Kode Booking", 105, Transaksi::getKodeBooking);
        if (denganPelanggan) column(t, "Pelanggan", 125, Transaksi::getNamaPelanggan);
        column(t, "Film", 145, Transaksi::getFilmTitle);
        column(t, "Studio & Jadwal", 220, x -> x.getStudio() + " • " + x.getJadwalTeks());
        column(t, "Kursi", 80, Transaksi::getKursi);
        column(t, "Total", 100, x -> FormatUtil.rupiah(x.getTotalHarga()));
        column(t, "Metode", 110, Transaksi::getMetodeBayar);
        badgeColumn(t, "Status", 100, Transaksi::getStatus, Ui::statusBadge);
        column(t, "Waktu Pesan", 130, x -> FormatUtil.waktu(x.getWaktu()));
    }
}
