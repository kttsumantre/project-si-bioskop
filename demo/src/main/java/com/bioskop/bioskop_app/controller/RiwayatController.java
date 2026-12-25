package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Transaksi;
import com.bioskop.bioskop_app.service.TransaksiService;
import com.bioskop.bioskop_app.util.FormatUtil;
import com.bioskop.bioskop_app.util.SessionManager;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

public class RiwayatController extends PageController<CustomerController> {
    @FXML private Label lblTotalPesanan, lblLunas, lblMenunggu, lblBelanja;
    @FXML private HBox filterChips;
    @FXML private TextField tfSearch;
    @FXML private VBox ticketList;

    private final ToggleGroup statusGroup = new ToggleGroup();
    private List<Transaksi> allTickets = List.of();

    @Override
    protected void onShow() {
        allTickets = new TransaksiService().getByUser(SessionManager.getCurrentUser().getId());

        long lunas = allTickets.stream().filter(t -> "LUNAS".equals(t.getStatus())).count();
        long menunggu = allTickets.stream().filter(t -> "MENUNGGU".equals(t.getStatus())).count();
        long belanja = allTickets.stream().filter(t -> "LUNAS".equals(t.getStatus()))
                .mapToLong(Transaksi::getTotalHarga).sum();

        lblTotalPesanan.setText(String.valueOf(allTickets.size()));
        lblLunas.setText(String.valueOf(lunas));
        lblMenunggu.setText(String.valueOf(menunggu));
        lblBelanja.setText(FormatUtil.rupiah(belanja));

        filterChips.getChildren().clear();
        for (String status : new String[]{"Semua", "LUNAS", "MENUNGGU", "BATAL"}) {
            ToggleButton chip = new ToggleButton(status);
            chip.getStyleClass().add("chip");
            chip.setToggleGroup(statusGroup);
            chip.setSelected("Semua".equals(status));
            chip.setOnAction(e -> {
                chip.setSelected(true);
                render();
            });
            filterChips.getChildren().add(chip);
        }

        tfSearch.textProperty().addListener((o, a, b) -> render());
        render();
    }

    private void render() {
        String q = tfSearch.getText().trim().toLowerCase();
        String status = statusGroup.getSelectedToggle() == null ? "Semua"
                : ((ToggleButton) statusGroup.getSelectedToggle()).getText();

        List<Transaksi> filtered = allTickets.stream()
                .filter(t -> "Semua".equals(status) || status.equals(t.getStatus()))
                .filter(t -> (t.getKodeBooking() + " " + t.getFilmTitle() + " " + t.getStudio() + " " + t.getKursi())
                        .toLowerCase().contains(q))
                .toList();

        ticketList.getChildren().clear();
        if (filtered.isEmpty()) {
            Button btnCari = new Button("Lihat Film Sedang Tayang");
            btnCari.getStyleClass().add("btn-primary");
            btnCari.setOnAction(e -> shell.showBeranda());
            VBox empty = new VBox(10,
                    Ui.label(allTickets.isEmpty() ? "Belum ada tiket." : "Tidak ada tiket yang cocok.", "section-title"),
                    Ui.label("Pesan film favorit Anda untuk mendapatkan E-Ticket QR secara instan.", "muted"),
                    btnCari);
            empty.getStyleClass().add("card");
            empty.setAlignment(Pos.CENTER_LEFT);
            ticketList.getChildren().add(empty);
            return;
        }

        for (Transaksi t : filtered) {
            ticketList.getChildren().add(ticketCard(t));
        }
    }

    private HBox ticketCard(Transaksi t) {
        StackPane thumb = Ui.poster(t.getFilmTitle(), "", "", null, 60, 86);

        HBox titleRow = new HBox(10,
                Ui.label(t.getFilmTitle(), "section-title"),
                Ui.studioBadge(t.getStudio()),
                Ui.statusBadge(t.getStatus()));
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label infoLine = Ui.label(t.getStudio() + "  •  " + t.getJadwalTeks(), "text-secondary");
        Label seatLine = Ui.label("Kode: " + t.getKodeBooking() + "  •  Kursi: " + t.getKursi()
                + " (" + t.getJumlahTiket() + " tiket)  •  " + t.getMetodeBayar(), "caption");

        VBox infoCol = new VBox(5, titleRow, infoLine, seatLine);
        HBox.setHgrow(infoCol, Priority.ALWAYS);

        Button btnBuka = new Button("Buka E-Tiket");
        btnBuka.getStyleClass().addAll("LUNAS".equals(t.getStatus()) ? "btn-primary" : "btn-outline-gold", "btn-sm");
        btnBuka.setOnAction(e -> shell.showTiket(t));

        VBox rightCol = new VBox(8,
                Ui.label(FormatUtil.rupiah(t.getTotalHarga()), "price"),
                btnBuka);
        rightCol.setAlignment(Pos.CENTER_RIGHT);
        rightCol.setMinWidth(140);

        HBox card = new HBox(18, thumb, infoCol, rightCol);
        card.getStyleClass().add("card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-cursor: hand;");
        card.setOnMouseClicked(e -> {
            if (!(e.getTarget() instanceof Button)) shell.showTiket(t);
        });
        return card;
    }

    @FXML
    private void handlePesanBaru() {
        shell.showBeranda();
    }
}
