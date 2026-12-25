package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Promo;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;

public class PromoController extends PageController<CustomerController> {
    @FXML private FlowPane voucherGrid;

    @Override
    protected void onShow() {
        voucherGrid.getChildren().setAll(
                voucherCard(Promo.DISKON20, "Spesial Akhir Pekan XXI",
                        "Hemat langsung 20% untuk seluruh pembelian tiket Regular, IMAX, maupun The Premiere."),
                voucherCard(Promo.MEMBER10, "Privilege Member Cinema XXI",
                        "Diskon eksklusif 10% khusus pengguna terdaftar Cinema XXI Pro kapan saja tanpa minimal pembelian.")
        );
    }

    private VBox voucherCard(Promo promo, String judul, String deskripsi) {
        HBox top = new HBox(10,
                Ui.label("DISKON " + promo.getPersen() + "%", "badge", "badge-gold"),
                Ui.label("AKTIF", "badge", "badge-emerald"));
        top.setAlignment(Pos.CENTER_LEFT);

        Label title = Ui.label(judul, "section-title");
        Label desc = Ui.label(deskripsi, "muted");
        desc.setMaxWidth(360);

        Label code = Ui.label(promo.name(), "voucher-code");

        Button btnSalin = new Button("Salin Kode");
        btnSalin.getStyleClass().addAll("btn-secondary", "btn-sm");
        btnSalin.setOnAction(e -> {
            ClipboardContent cc = new ClipboardContent();
            cc.putString(promo.name());
            Clipboard.getSystemClipboard().setContent(cc);
            btnSalin.setText("✓ Tersalin");
        });

        Button btnPakai = new Button("Gunakan & Pilih Film");
        btnPakai.getStyleClass().addAll("btn-primary", "btn-sm");
        btnPakai.setOnAction(e -> {
            shell.pilihPromoUntukPesanan(promo);
            shell.showBeranda();
        });

        HBox bottom = new HBox(10, code, new Region(), btnSalin, btnPakai);
        HBox.setHgrow(bottom.getChildren().get(1), Priority.ALWAYS);
        bottom.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(12, top, title, desc, new Separator(), bottom);
        card.getStyleClass().add("voucher-card");
        card.setPrefWidth(420);
        return card;
    }
}
