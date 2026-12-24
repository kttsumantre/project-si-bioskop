package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Jadwal;
import com.bioskop.bioskop_app.service.JadwalService;
import com.bioskop.bioskop_app.service.TransaksiService;
import com.bioskop.bioskop_app.util.FormatUtil;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class KursiController extends PageController<CustomerController> {
    @FXML private VBox header, summary;
    @FXML private HBox filmInfo;
    @FXML private FlowPane dateChips, timeChips;
    @FXML private GridPane seatGrid;
    @FXML private Button btnLanjut;

    private final TransaksiService transaksi = new TransaksiService();
    private final ToggleGroup tanggalGroup = new ToggleGroup();
    private final ToggleGroup jamGroup = new ToggleGroup();
    private List<Jadwal> jadwal;
    private BookingContext booking;

    @Override
    protected void onShow() {
        booking = shell.booking;
        header.getChildren().add(Ui.stepper(2));
        VBox teks = new VBox(6, Ui.label(booking.film.getTitle(), "page-title"),
                Ui.label(booking.film.getInfo(), "muted"), Ui.label(booking.film.getSinopsis(), "muted"),
                Ui.label(FormatUtil.rupiah(booking.film.getPrice()) + " per tiket", "price"));
        HBox.setHgrow(teks, Priority.ALWAYS);
        filmInfo.getChildren().addAll(Ui.poster(booking.film, 90, 126), teks);

        jadwal = new JadwalService().getMendatang(booking.film);
        ringkas();
        if (jadwal.isEmpty()) {
            dateChips.getChildren().add(new Label("Belum ada jadwal untuk film ini. Silakan pilih film lain."));
            return;
        }
        LocalDate awal = booking.jadwal != null ? booking.jadwal.getTanggal() : jadwal.get(0).getTanggal();
        jadwal.stream().map(Jadwal::getTanggal).distinct().forEach(tgl -> {
            ToggleButton chip = chip(FormatUtil.tanggal(tgl), tanggalGroup, () -> tampilJam(tgl));
            chip.setSelected(tgl.equals(awal));
            dateChips.getChildren().add(chip);
        });
        tampilJam(awal);
    }

    private ToggleButton chip(String teks, ToggleGroup group, Runnable aksi) {
        ToggleButton b = new ToggleButton(teks);
        b.getStyleClass().add("chip");
        b.setToggleGroup(group);
        b.setOnAction(e -> {
            b.setSelected(true);
            Ui.guard(aksi);
        });
        return b;
    }

    private void tampilJam(LocalDate tanggal) {
        List<Jadwal> hari = jadwal.stream().filter(j -> j.getTanggal().equals(tanggal)).toList();
        Jadwal pilih = hari.stream().filter(j -> booking.jadwal != null && j.getId() == booking.jadwal.getId())
                .findFirst().orElse(hari.get(0));
        timeChips.getChildren().clear();
        for (Jadwal j : hari) {
            ToggleButton chip = chip(j.getJamTayang() + "   " + j.getStudio(), jamGroup, () -> pilihJadwal(j));
            chip.setSelected(j == pilih);
            timeChips.getChildren().add(chip);
        }
        pilihJadwal(pilih);
    }

    private void pilihJadwal(Jadwal j) {
        if (booking.jadwal == null || booking.jadwal.getId() != j.getId()) booking.kursi.clear();
        booking.jadwal = j;
        Set<String> terisi = transaksi.getBookedSeats(j.getId());
        booking.kursi.removeAll(terisi);
        seatGrid.getChildren().clear();
        String baris = "ABCDE";
        for (int r = 0; r < baris.length(); r++) {
            seatGrid.add(Ui.label(baris.substring(r, r + 1), "muted"), 0, r);
            for (int c = 1; c <= 8; c++) {
                seatGrid.add(kursi(baris.charAt(r) + String.valueOf(c), terisi), c <= 4 ? c : c + 1, r);
            }
            Region lorong = new Region();
            lorong.setMinWidth(28);
            seatGrid.add(lorong, 5, r);
        }
        ringkas();
    }

    private ToggleButton kursi(String kode, Set<String> terisi) {
        ToggleButton b = new ToggleButton(kode);
        b.getStyleClass().add("seat");
        b.setMinSize(44, 38);
        b.setAlignment(Pos.CENTER);
        if (terisi.contains(kode)) {
            b.getStyleClass().add("seat-booked");
            b.setDisable(true);
            return b;
        }
        b.setSelected(booking.kursi.contains(kode));
        b.setOnAction(e -> {
            if (!b.isSelected()) {
                booking.kursi.remove(kode);
            } else if (booking.kursi.size() >= TransaksiService.MAKS_KURSI) {
                b.setSelected(false);
                Ui.info("Maksimal " + TransaksiService.MAKS_KURSI + " kursi per transaksi.");
            } else {
                booking.kursi.add(kode);
            }
            ringkas();
        });
        return b;
    }

    private void ringkas() {
        Jadwal j = booking.jadwal;
        summary.getChildren().setAll(Ui.label("Pesanan Anda", "section-title"),
                Ui.row("Studio", j == null ? "-" : j.getStudio(), "body"),
                Ui.row("Waktu", j == null ? "-" : FormatUtil.tanggal(j.getTanggal()) + " - " + j.getJamTayang(), "body"),
                Ui.row("Kursi", booking.kursi.isEmpty() ? "-" : String.join(", ", booking.kursi), "body"),
                new Separator(),
                Ui.row("Subtotal", FormatUtil.rupiah(booking.subtotal()), "total"));
        btnLanjut.setDisable(booking.kursi.isEmpty());
    }

    @FXML private void handleKembali() { shell.showBeranda(); }
    @FXML private void handleLanjut() { shell.showCheckout(); }
}
