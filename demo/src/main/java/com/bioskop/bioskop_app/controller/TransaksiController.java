package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Transaksi;
import com.bioskop.bioskop_app.service.TransaksiService;
import com.bioskop.bioskop_app.util.FormatUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.util.function.IntConsumer;

public class TransaksiController extends PageController<AdminController> {
    @FXML private TextField tfSearch;
    @FXML private TableView<Transaksi> table;
    @FXML private Button btnLunas, btnBatal;
    @FXML private HBox statusChips;
    @FXML private Label lblTotal, lblMenunggu, lblLunas, lblBatal, lblOmzet, lblSelectedDetail;

    private final TransaksiService service = new TransaksiService();
    private final ObservableList<Transaksi> data = FXCollections.observableArrayList();
    private final ToggleGroup statusGroup = new ToggleGroup();
    private FilteredList<Transaksi> filtered;

    @Override
    protected void onShow() {
        Ui.transaksiColumns(table, true);
        table.setPlaceholder(Ui.label("Tidak ada transaksi yang cocok.", "muted"));

        statusChips.getChildren().clear();
        for (String st : new String[]{"Semua", "MENUNGGU", "LUNAS", "BATAL"}) {
            ToggleButton chip = new ToggleButton(st);
            chip.getStyleClass().add("chip");
            chip.setToggleGroup(statusGroup);
            chip.setSelected("Semua".equals(st));
            chip.setOnAction(e -> {
                chip.setSelected(true);
                applyFilter();
            });
            statusChips.getChildren().add(chip);
        }

        filtered = new FilteredList<>(data);
        tfSearch.textProperty().addListener((o, a, b) -> applyFilter());
        table.setItems(filtered);
        table.getSelectionModel().selectedItemProperty().addListener((o, a, t) -> onSelect(t));

        onSelect(null);
        refresh();
    }

    @FXML
    private void handleRefresh() {
        Ui.guard(this::refresh);
    }

    private void refresh() {
        data.setAll(service.getAll());
        long menunggu = data.stream().filter(t -> "MENUNGGU".equals(t.getStatus())).count();
        long lunas = data.stream().filter(t -> "LUNAS".equals(t.getStatus())).count();
        long batal = data.stream().filter(t -> "BATAL".equals(t.getStatus())).count();
        long omzet = data.stream().filter(t -> "LUNAS".equals(t.getStatus())).mapToLong(Transaksi::getTotalHarga).sum();

        lblTotal.setText(String.valueOf(data.size()));
        lblMenunggu.setText(String.valueOf(menunggu));
        lblLunas.setText(String.valueOf(lunas));
        lblBatal.setText(String.valueOf(batal));
        lblOmzet.setText(FormatUtil.rupiah(omzet));

        applyFilter();
        shell.refreshPendingBadge();
    }

    private void applyFilter() {
        String q = tfSearch.getText().trim().toLowerCase();
        String st = statusGroup.getSelectedToggle() == null ? "Semua"
                : ((ToggleButton) statusGroup.getSelectedToggle()).getText();
        filtered.setPredicate(t -> ("Semua".equals(st) || st.equals(t.getStatus()))
                && (t.getKodeBooking() + " " + t.getNamaPelanggan() + " " + t.getFilmTitle() + " "
                + t.getKursi() + " " + t.getMetodeBayar() + " " + t.getStatus()).toLowerCase().contains(q));
    }

    private void onSelect(Transaksi t) {
        boolean menunggu = t != null && "MENUNGGU".equals(t.getStatus());
        btnLunas.setDisable(!menunggu);
        btnBatal.setDisable(!menunggu);
        if (t == null) {
            lblSelectedDetail.setText("Pilih baris transaksi berstatus MENUNGGU untuk verifikasi pembayaran kasir atau pembatalan.");
        } else {
            lblSelectedDetail.setText(t.getKodeBooking() + "  •  " + t.getNamaPelanggan() + "  •  "
                    + t.getFilmTitle() + " (" + t.getStudio() + ")  •  Kursi " + t.getKursi()
                    + "  •  " + FormatUtil.rupiah(t.getTotalHarga()) + " [" + t.getStatus() + "]");
        }
    }

    @FXML private void handleLunas() { ubah("Konfirmasi pembayaran lunas untuk", service::tandaiLunas); }
    @FXML private void handleBatal() { ubah("Batalkan pesanan dan lepaskan kursi untuk", service::batalkan); }

    private void ubah(String aksi, IntConsumer operasi) {
        Transaksi t = table.getSelectionModel().getSelectedItem();
        if (t == null || !Ui.confirm(aksi + " kode booking " + t.getKodeBooking() + " (" + t.getNamaPelanggan() + ")?")) return;
        Ui.guard(() -> {
            operasi.accept(t.getId());
            refresh();
            onSelect(null);
        });
    }
}
