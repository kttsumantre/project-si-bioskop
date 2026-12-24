package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Transaksi;
import com.bioskop.bioskop_app.util.FormatUtil;
import com.bioskop.bioskop_app.util.Navigator;
import javafx.fxml.FXML;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class TiketController extends PageController<CustomerController> {
    @FXML private VBox header, ticketHead, ticketBody, ticketStub;
    private Transaksi t;

    private String status() {
        return switch (t.getStatus()) {
            case "LUNAS" -> "Lunas";
            case "BATAL" -> "Dibatalkan";
            default -> "Bayar di kasir sebelum film dimulai";
        };
    }

    @Override
    protected void onShow() {
        t = shell.tiket;
        header.getChildren().add(Ui.stepper(4));
        ticketHead.getChildren().addAll(Ui.label("BIOSKOP XXI PRO", "ticket-brand"),
                Ui.label(t.getFilmTitle(), "ticket-film"));
        ticketBody.getChildren().addAll(
                Ui.row("Nama", t.getNamaPelanggan(), "body"),
                Ui.row("Studio", t.getStudio(), "body"),
                Ui.row("Waktu", t.getJadwalTeks(), "body"),
                Ui.row("Kursi", t.getKursi(), "total"),
                Ui.row("Pembayaran", t.getMetodeBayar(), "body"),
                Ui.row("Total", FormatUtil.rupiah(t.getTotalHarga()), "body"));
        ticketStub.getChildren().addAll(Ui.label("Kode booking", "muted"),
                Ui.label(t.getKodeBooking(), "booking-code"), Ui.label(status(), "gold"));
    }

    @FXML
    private void handleSimpan() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Simpan struk");
        fc.setInitialFileName(t.getKodeBooking() + ".txt");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Teks", "*.txt"));
        File file = fc.showSaveDialog(Navigator.stage());
        if (file == null) return;
        String struk = String.join(System.lineSeparator(),
                "========== E-TICKET BIOSKOP XXI PRO ==========",
                "Kode Booking : " + t.getKodeBooking(),
                "Pelanggan    : " + t.getNamaPelanggan(),
                "Film         : " + t.getFilmTitle(),
                "Studio       : " + t.getStudio(),
                "Waktu        : " + t.getJadwalTeks(),
                "Kursi        : " + t.getKursi(),
                "Jumlah Tiket : " + t.getJumlahTiket(),
                "Diskon       : " + FormatUtil.rupiah(t.getDiskon()),
                "Total        : " + FormatUtil.rupiah(t.getTotalHarga()),
                "Pembayaran   : " + t.getMetodeBayar() + " (" + status() + ")",
                "==============================================", "");
        try {
            Files.writeString(file.toPath(), struk);
            Ui.info("Struk disimpan ke " + file.getAbsolutePath());
        } catch (IOException e) {
            Ui.info("Struk gagal disimpan: " + e.getMessage());
        }
    }

    @FXML private void handleBeranda() { shell.showBeranda(); }
}
