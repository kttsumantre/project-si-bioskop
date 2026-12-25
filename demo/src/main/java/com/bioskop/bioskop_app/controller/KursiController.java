package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Jadwal;
import com.bioskop.bioskop_app.service.TransaksiService;
import com.bioskop.bioskop_app.util.FormatUtil;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Set;

/** Langkah 2 Cinema XXI: Pemilihan Kursi Interaktif di Denah Studio. */
public class KursiController extends PageController<CustomerController> {
    @FXML private VBox header, summary;
    @FXML private Label lblStudioHeader, lblOccupancy, lblSelectedCount;
    @FXML private GridPane seatGrid;
    @FXML private Button btnLanjut;

    private final TransaksiService transaksi = new TransaksiService();
    private BookingContext booking;
    private Set<String> terisi = Set.of();

    @Override
    protected void onShow() {
        booking = shell.booking;
        if (booking == null || booking.jadwal == null) {
            shell.showBeranda();
            return;
        }
        header.getChildren().add(Ui.stepper(2));

        Jadwal j = booking.jadwal;
        lblStudioHeader.setText(j.getStudio() + "  •  " + FormatUtil.tanggal(j.getTanggal()) + "  •  " + j.getJamTayang());

        terisi = transaksi.getBookedSeats(j.getId());
        booking.kursi.removeAll(terisi);

        int tersedia = Math.max(0, TransaksiService.KAPASITAS_STUDIO - terisi.size());
        lblOccupancy.setText(tersedia + "/" + TransaksiService.KAPASITAS_STUDIO + " Kursi Tersedia");

        renderSeatGrid();
        ringkas();
    }

    private void renderSeatGrid() {
        seatGrid.getChildren().clear();
        String baris = "ABCDE";
        for (int r = 0; r < baris.length(); r++) {
            String rowChar = baris.substring(r, r + 1);
            Label leftLbl = Ui.label(rowChar, "muted");
            leftLbl.setMinWidth(20);
            leftLbl.setAlignment(Pos.CENTER);
            seatGrid.add(leftLbl, 0, r);

            for (int c = 1; c <= 8; c++) {
                String kode = rowChar + c;
                seatGrid.add(kursiButton(kode), c <= 4 ? c : c + 1, r);
            }

            // Lorong tengah
            VBox lorong = new VBox();
            lorong.setMinWidth(34);
            lorong.setAlignment(Pos.CENTER);
            if (r == 2) {
                Label l = Ui.label("LORONG", "caption");
                l.setStyle("-fx-font-size: 9px; -fx-opacity: 0.45;");
                lorong.getChildren().add(l);
            }
            seatGrid.add(lorong, 5, r);

            Label rightLbl = Ui.label(rowChar, "muted");
            rightLbl.setMinWidth(20);
            rightLbl.setAlignment(Pos.CENTER);
            seatGrid.add(rightLbl, 10, r);
        }
    }

    private ToggleButton kursiButton(String kode) {
        ToggleButton b = new ToggleButton(kode);
        b.getStyleClass().add("seat");
        b.setMinSize(46, 40);
        b.setPrefSize(46, 40);
        b.setAlignment(Pos.CENTER);

        if (terisi.contains(kode)) {
            b.getStyleClass().add("seat-booked");
            b.setDisable(true);
            b.setTooltip(new Tooltip("Kursi " + kode + " sudah terpesan"));
            return b;
        }

        b.setTooltip(new Tooltip("Kursi " + kode + " • " + FormatUtil.rupiah(booking.film.getPrice())));
        b.setSelected(booking.kursi.contains(kode));
        b.setOnAction(e -> {
            if (!b.isSelected()) {
                booking.kursi.remove(kode);
            } else if (booking.kursi.size() >= TransaksiService.MAKS_KURSI) {
                b.setSelected(false);
                Ui.info("Maksimal pemesanan " + TransaksiService.MAKS_KURSI + " kursi dalam satu transaksi.");
            } else {
                booking.kursi.add(kode);
            }
            ringkas();
        });
        return b;
    }

    private void ringkas() {
        Jadwal j = booking.jadwal;
        lblSelectedCount.setText(booking.kursi.size() + " / " + TransaksiService.MAKS_KURSI + " Dipilih");

        HBox movieMini = new HBox(12,
                Ui.poster(booking.film, java.util.List.of(Ui.studioTier(j.getStudio())), 68, 96),
                new VBox(5,
                        Ui.label(booking.film.getTitle(), "card-title"),
                        Ui.studioBadge(j.getStudio()),
                        Ui.label(booking.film.getGenre() + " • " + booking.film.getRating(), "caption")));
        movieMini.setAlignment(Pos.CENTER_LEFT);

        FlowPane seatPills = new FlowPane(6, 6);
        if (booking.kursi.isEmpty()) {
            seatPills.getChildren().add(Ui.label("Belum ada kursi dipilih", "muted"));
        } else {
            for (String k : booking.kursi) {
                seatPills.getChildren().add(Ui.label(k, "seat-pill"));
            }
        }

        summary.getChildren().setAll(
                Ui.label("Ringkasan Pesanan", "section-title"),
                movieMini,
                new Separator(),
                Ui.row("Studio", j.getStudio(), "body"),
                Ui.row("Tanggal", FormatUtil.tanggal(j.getTanggal()), "body"),
                Ui.row("Jam Tayang", j.getJamTayang().toString(), "gold"),
                Ui.row("Harga / Kursi", FormatUtil.rupiah(booking.film.getPrice()), "body"),
                new Separator(),
                Ui.label("Kursi Terpilih (" + booking.kursi.size() + ")", "muted"),
                seatPills,
                new Separator(),
                Ui.row("Subtotal", FormatUtil.rupiah(booking.subtotal()), "total")
        );
        btnLanjut.setDisable(booking.kursi.isEmpty());
    }

    @FXML
    private void handleResetKursi() {
        booking.kursi.clear();
        renderSeatGrid();
        ringkas();
    }

    @FXML
    private void handleKembali() {
        shell.showDetail();
    }

    @FXML
    private void handleLanjut() {
        if (booking.kursi.isEmpty()) {
            Ui.info("Pilih minimal 1 kursi terlebih dahulu.");
            return;
        }
        shell.showCheckout();
    }
}
