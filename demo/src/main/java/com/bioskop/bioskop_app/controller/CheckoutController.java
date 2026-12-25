package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Promo;
import com.bioskop.bioskop_app.model.Transaksi;
import com.bioskop.bioskop_app.service.TransaksiService;
import com.bioskop.bioskop_app.util.FormatUtil;
import com.bioskop.bioskop_app.util.SessionManager;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

/** Langkah 3 Cinema XXI: Pembayaran, Voucher Promo, dan Timer Reservasi. */
public class CheckoutController extends PageController<CustomerController> {
    @FXML private VBox header, summary, metodePane;
    @FXML private TextField tfPromo;
    @FXML private Label lblPromo, lblTimer;
    @FXML private HBox quickPromos;
    @FXML private Button btnBayar, btnHapusPromo;

    private final ToggleGroup metodeGroup = new ToggleGroup();
    private BookingContext booking;
    private Timeline timer;
    private int secondsLeft = 600;

    @Override
    protected void onShow() {
        booking = shell.booking;
        if (booking == null || booking.jadwal == null || booking.kursi.isEmpty()) {
            shell.showBeranda();
            return;
        }
        header.getChildren().add(Ui.stepper(3));

        buildPaymentMethods();
        buildQuickPromos();

        if (booking.promo != null) {
            tfPromo.setText(booking.promo.name());
            showPromoStatus("✓ Voucher " + booking.promo.name() + " aktif (hemat " + booking.promo.getPersen() + "%).", true);
        }

        startTimer();
        ringkas();
    }

    @Override
    protected void onHide() {
        if (timer != null) timer.stop();
    }

    private void startTimer() {
        secondsLeft = 600;
        updateTimerLabel();
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            secondsLeft--;
            updateTimerLabel();
            if (secondsLeft <= 0) {
                timer.stop();
                Ui.info("Batas waktu pembayaran habis. Silakan konfirmasi kembali pilihan kursi Anda.");
                shell.showKursi();
            }
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    private void updateTimerLabel() {
        int m = Math.max(0, secondsLeft) / 60;
        int s = Math.max(0, secondsLeft) % 60;
        lblTimer.setText(String.format("%02d:%02d", m, s));
    }

    private void buildPaymentMethods() {
        String[][] methods = {
                {"QRIS", "INSTAN • OTOMATIS LUNAS", "Scan QR dengan seluruh aplikasi e-wallet & mobile banking Indonesia."},
                {"E-Wallet", "INSTAN • OTOMATIS LUNAS", "Bayar cepat menggunakan GoPay, OVO, DANA, atau ShopeePay."},
                {"Transfer Bank", "INSTAN • OTOMATIS LUNAS", "Virtual Account BCA, Mandiri, BNI, dan BRI terverifikasi otomatis."},
                {TransaksiService.KASIR, "VERIFIKASI LOKET", "Kursi dikunci sementara — bayar tunai/debit di loket Cinema XXI sebelum film mulai."}
        };

        metodePane.getChildren().clear();
        for (int i = 0; i < methods.length; i++) {
            String key = methods[i][0];
            String tag = methods[i][1];
            String desc = methods[i][2];

            Label title = Ui.label(key, "card-title");
            Label badge = Ui.label(tag, "badge",
                    TransaksiService.KASIR.equals(key) ? "badge-warning" : "badge-emerald");
            HBox top = new HBox(10, title, new Region(), badge);
            HBox.setHgrow(top.getChildren().get(1), Priority.ALWAYS);
            top.setAlignment(Pos.CENTER_LEFT);

            VBox content = new VBox(4, top, Ui.label(desc, "caption"));
            content.setMaxWidth(Double.MAX_VALUE);

            ToggleButton card = new ToggleButton();
            card.setUserData(key);
            card.setGraphic(content);
            card.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            card.setMaxWidth(Double.MAX_VALUE);
            card.getStyleClass().add("pay-card");
            card.setToggleGroup(metodeGroup);
            card.setSelected(i == 0);
            card.setOnAction(e -> {
                card.setSelected(true);
                ringkas();
            });
            metodePane.getChildren().add(card);
        }
    }

    private void buildQuickPromos() {
        quickPromos.getChildren().setAll(Ui.label("Pilih cepat:", "caption"));
        for (Promo p : Promo.values()) {
            Button chip = new Button(p.name() + " (-" + p.getPersen() + "%)");
            chip.getStyleClass().addAll("btn-secondary", "btn-sm");
            chip.setOnAction(e -> {
                tfPromo.setText(p.name());
                handlePromo();
            });
            quickPromos.getChildren().add(chip);
        }
    }

    private String metodeTerpilih() {
        Toggle sel = metodeGroup.getSelectedToggle();
        return sel == null ? "QRIS" : String.valueOf(sel.getUserData());
    }

    private void showPromoStatus(String text, boolean ok) {
        lblPromo.setText(text);
        lblPromo.getStyleClass().setAll(ok ? "emerald-text" : "danger-text");
        lblPromo.setVisible(true);
        lblPromo.setManaged(true);
        btnHapusPromo.setVisible(booking.promo != null);
        btnHapusPromo.setManaged(booking.promo != null);
    }

    private void ringkas() {
        String metode = metodeTerpilih();
        boolean kasir = TransaksiService.KASIR.equals(metode);

        HBox movieRow = new HBox(12,
                Ui.poster(booking.film, java.util.List.of(Ui.studioTier(booking.jadwal.getStudio())), 64, 90),
                new VBox(5,
                        Ui.label(booking.film.getTitle(), "card-title"),
                        Ui.studioBadge(booking.jadwal.getStudio()),
                        Ui.label(booking.jadwal.getStudio(), "caption")));
        movieRow.setAlignment(Pos.CENTER_LEFT);

        summary.getChildren().setAll(
                Ui.label("Ringkasan Pembayaran", "section-title"),
                movieRow,
                new Separator(),
                Ui.row("Tanggal & Jam", FormatUtil.tanggal(booking.jadwal.getTanggal()) + " • " + booking.jadwal.getJamTayang(), "body"),
                Ui.row("Kursi (" + booking.kursi.size() + ")", String.join(", ", booking.kursi), "gold"),
                Ui.row("Metode Bayar", metode, "body"),
                new Separator(),
                Ui.row("Harga Tiket (" + booking.kursi.size() + " × " + FormatUtil.rupiah(booking.film.getPrice()) + ")",
                        FormatUtil.rupiah(booking.subtotal()), "body"),
                Ui.row("Diskon Promo" + (booking.promo != null ? " (" + booking.promo.name() + ")" : ""),
                        booking.diskon() > 0 ? "- " + FormatUtil.rupiah(booking.diskon()) : "Rp 0",
                        booking.diskon() > 0 ? "emerald-text" : "muted"),
                Ui.row("Biaya Layanan", "Gratis", "emerald-text"),
                new Separator(),
                Ui.row("Total Pembayaran", FormatUtil.rupiah(booking.total()), "total")
        );

        btnBayar.setText(kasir
                ? "Konfirmasi Reservasi Kasir (" + FormatUtil.rupiah(booking.total()) + ")"
                : "Bayar Sekarang • " + FormatUtil.rupiah(booking.total()));
    }

    @FXML
    private void handlePromo() {
        String kode = tfPromo.getText().trim();
        if (kode.isEmpty()) {
            handleHapusPromo();
            return;
        }
        booking.promo = Promo.cari(kode).orElse(null);
        if (booking.promo == null) {
            showPromoStatus("Kode promo \"" + kode + "\" tidak ditemukan. Coba DISKON20 atau MEMBER10.", false);
        } else {
            showPromoStatus("✓ Voucher " + booking.promo.name() + " berhasil dipakai — hemat "
                    + booking.promo.getPersen() + "% (" + FormatUtil.rupiah(booking.diskon()) + ").", true);
        }
        ringkas();
    }

    @FXML
    private void handleHapusPromo() {
        booking.promo = null;
        tfPromo.clear();
        lblPromo.setVisible(false);
        lblPromo.setManaged(false);
        btnHapusPromo.setVisible(false);
        btnHapusPromo.setManaged(false);
        ringkas();
    }

    @FXML
    private void handleKembali() {
        shell.showKursi();
    }

    @FXML
    private void handleBayar() {
        String m = metodeTerpilih();
        String aksi = TransaksiService.KASIR.equals(m) ? "Konfirmasi reservasi bayar di kasir sebesar " : "Lanjutkan pembayaran sebesar ";
        if (!Ui.confirm(aksi + FormatUtil.rupiah(booking.total()) + " menggunakan " + m + "?")) return;

        Ui.guard(() -> {
            if (timer != null) timer.stop();
            Transaksi t = new TransaksiService().createBooking(
                    SessionManager.getCurrentUser().getId(),
                    booking.jadwal.getId(),
                    java.util.List.copyOf(booking.kursi),
                    booking.promo,
                    m);
            shell.showTiket(t);
        });
    }
}
