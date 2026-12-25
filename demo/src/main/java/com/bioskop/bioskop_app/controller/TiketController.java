package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Transaksi;
import com.bioskop.bioskop_app.util.FormatUtil;
import com.bioskop.bioskop_app.util.Navigator;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/** Langkah 4 Cinema XXI: E-Ticket Boarding Pass dengan QR Code & Struk Digital. */
public class TiketController extends PageController<CustomerController> {
    @FXML private VBox header, ticketHead, ticketBody, ticketStub;
    @FXML private HBox statusBanner;
    private Transaksi t;

    private String statusText() {
        return switch (t.getStatus()) {
            case "LUNAS" -> "LUNAS — Tiket Siap Digunakan";
            case "BATAL" -> "DIBATALKAN — Kursi Telah Dilepas";
            default -> "MENUNGGU PEMBAYARAN DI KASIR";
        };
    }

    @Override
    protected void onShow() {
        t = shell.tiket;
        if (t == null) {
            shell.showBeranda();
            return;
        }
        header.getChildren().setAll(Ui.stepper(4));

        // Status banner di atas tiket
        String bannerCls = switch (t.getStatus()) {
            case "LUNAS" -> "alert-success";
            case "BATAL" -> "alert-error";
            default -> "alert-warning";
        };
        String bannerMsg = switch (t.getStatus()) {
            case "LUNAS" -> "E-Tiket terbit! Tunjukkan QR Code atau Kode Booking ini kepada petugas pintu studio.";
            case "BATAL" -> "Pesanan ini telah dibatalkan. Silakan lakukan pemesanan ulang jika masih ingin menonton.";
            default -> "Kursi Anda telah dikunci. Segera lakukan pembayaran di loket kasir Cinema XXI sebelum jadwal tayang.";
        };
        statusBanner.getStyleClass().setAll(bannerCls);
        statusBanner.getChildren().setAll(
                Ui.statusBadge(t.getStatus()),
                Ui.label(bannerMsg, "body"));

        // Ticket Gold Header
        HBox headTop = new HBox(10,
                Ui.label("CINEMA XXI PRO  •  E-TICKET", "ticket-brand"),
                new Region(),
                Ui.label(Ui.studioTier(t.getStudio()), "ticket-brand"));
        HBox.setHgrow(headTop.getChildren().get(1), Priority.ALWAYS);
        headTop.setAlignment(Pos.CENTER_LEFT);
        ticketHead.getChildren().setAll(headTop, Ui.label(t.getFilmTitle(), "ticket-film"));

        // Ticket Body Details
        ticketBody.getChildren().setAll(
                Ui.row("Pemesan", t.getNamaPelanggan(), "card-title"),
                Ui.row("Studio", t.getStudio(), "body"),
                Ui.row("Jadwal Tayang", t.getJadwalTeks(), "gold"),
                Ui.row("Nomor Kursi (" + t.getJumlahTiket() + " Tiket)", t.getKursi(), "total"),
                new Separator(),
                Ui.row("Metode Pembayaran", t.getMetodeBayar(), "body"),
                Ui.row("Diskon Promo", t.getDiskon() > 0 ? "- " + FormatUtil.rupiah(t.getDiskon()) : "Rp 0",
                        t.getDiskon() > 0 ? "emerald-text" : "muted"),
                Ui.row("Total Dibayar", FormatUtil.rupiah(t.getTotalHarga()), "price"),
                Ui.row("Waktu Pemesanan", FormatUtil.waktu(t.getWaktu()), "caption")
        );

        // Ticket Stub with Native QR Code + Booking Code
        HBox stubRow = new HBox(22,
                Ui.qrCode(t.getKodeBooking(), 116),
                new VBox(6,
                        Ui.label("Kode Booking", "caption"),
                        Ui.label(t.getKodeBooking(), "booking-code"),
                        Ui.statusBadge(t.getStatus()),
                        Ui.label("Pindai QR di gate masuk studio", "caption")));
        stubRow.setAlignment(Pos.CENTER);

        Label footerNote = Ui.label(statusText(), "caption");
        ticketStub.getChildren().setAll(stubRow, footerNote);
    }

    @FXML
    private void handleSimpan() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Simpan Struk E-Tiket Cinema XXI");
        fc.setInitialFileName(t.getKodeBooking() + ".txt");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("File Teks (*.txt)", "*.txt"));
        File file = fc.showSaveDialog(Navigator.stage());
        if (file == null) return;
        String struk = String.join(System.lineSeparator(),
                "==============================================",
                "         E-TICKET CINEMA XXI PRO 3.0          ",
                "==============================================",
                "Kode Booking : " + t.getKodeBooking(),
                "Status       : " + statusText(),
                "Pelanggan    : " + t.getNamaPelanggan(),
                "Film         : " + t.getFilmTitle(),
                "Studio       : " + t.getStudio() + " (" + Ui.studioTier(t.getStudio()) + ")",
                "Waktu Tayang : " + t.getJadwalTeks(),
                "Kursi        : " + t.getKursi() + " (" + t.getJumlahTiket() + " tiket)",
                "Diskon       : " + FormatUtil.rupiah(t.getDiskon()),
                "Total Bayar  : " + FormatUtil.rupiah(t.getTotalHarga()),
                "Pembayaran   : " + t.getMetodeBayar(),
                "Waktu Pesan  : " + FormatUtil.waktu(t.getWaktu()),
                "==============================================",
                " Tunjukkan kode booking saat memasuki studio. ",
                "==============================================", "");
        try {
            Files.writeString(file.toPath(), struk);
            Ui.info("Struk E-Tiket berhasil disimpan ke:\n" + file.getAbsolutePath());
        } catch (IOException e) {
            Ui.info("Struk gagal disimpan: " + e.getMessage());
        }
    }

    @FXML private void handleRiwayat() { shell.showRiwayat(); }
    @FXML private void handleBeranda() { shell.showBeranda(); }
}
