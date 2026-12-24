package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Promo;
import com.bioskop.bioskop_app.model.Transaksi;
import com.bioskop.bioskop_app.service.TransaksiService;
import com.bioskop.bioskop_app.util.FormatUtil;
import com.bioskop.bioskop_app.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class CheckoutController extends PageController<CustomerController> {
    @FXML private VBox header, summary;
    @FXML private TextField tfPromo;
    @FXML private Label lblPromo;
    @FXML private FlowPane metodePane;
    @FXML private Button btnBayar;

    private final ToggleGroup metode = new ToggleGroup();
    private BookingContext booking;

    @Override
    protected void onShow() {
        booking = shell.booking;
        header.getChildren().add(Ui.stepper(3));
        for (String m : new String[]{"QRIS", "E-Wallet", "Transfer Bank", TransaksiService.KASIR}) {
            ToggleButton t = new ToggleButton(m);
            t.getStyleClass().add("pay-option");
            t.setToggleGroup(metode);
            t.setSelected("QRIS".equals(m));
            t.setOnAction(e -> {
                t.setSelected(true);
                ringkas();
            });
            metodePane.getChildren().add(t);
        }
        if (booking.promo != null) tfPromo.setText(booking.promo.name());
        ringkas();
    }

    private String metodeTerpilih() { return ((ToggleButton) metode.getSelectedToggle()).getText(); }

    private void ringkas() {
        summary.getChildren().setAll(Ui.label("Ringkasan pesanan", "section-title"),
                Ui.label(booking.film.getTitle(), "card-title"),
                Ui.row("Studio", booking.jadwal.getStudio(), "body"),
                Ui.row("Waktu", FormatUtil.tanggal(booking.jadwal.getTanggal()) + " - " + booking.jadwal.getJamTayang(), "body"),
                Ui.row("Kursi", String.join(", ", booking.kursi), "body"),
                new Separator(),
                Ui.row(booking.kursi.size() + " x " + FormatUtil.rupiah(booking.film.getPrice()),
                        FormatUtil.rupiah(booking.subtotal()), "body"),
                Ui.row("Diskon", "- " + FormatUtil.rupiah(booking.diskon()), "body"),
                Ui.row("Total bayar", FormatUtil.rupiah(booking.total()), "total"));
        btnBayar.setText(TransaksiService.KASIR.equals(metodeTerpilih()) ? "Pesan, Bayar di Kasir" : "Bayar Sekarang");
    }

    @FXML
    private void handlePromo() {
        booking.promo = Promo.cari(tfPromo.getText()).orElse(null);
        lblPromo.setText(booking.promo == null ? "Kode promo tidak dikenal."
                : "Kode " + booking.promo.name() + " dipakai, diskon " + booking.promo.getPersen() + "%.");
        ringkas();
    }

    @FXML private void handleKembali() { shell.showKursi(); }

    @FXML
    private void handleBayar() {
        String m = metodeTerpilih();
        if (!Ui.confirm("Konfirmasi " + FormatUtil.rupiah(booking.total()) + " dengan " + m + "?")) return;
        Ui.guard(() -> {
            Transaksi t = new TransaksiService().createBooking(SessionManager.getCurrentUser().getId(),
                    booking.jadwal.getId(), java.util.List.copyOf(booking.kursi), booking.promo, m);
            shell.showTiket(t);
        });
    }
}
