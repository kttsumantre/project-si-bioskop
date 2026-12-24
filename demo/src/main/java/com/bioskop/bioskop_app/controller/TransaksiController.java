package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Transaksi;
import com.bioskop.bioskop_app.service.TransaksiService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.function.IntConsumer;

public class TransaksiController extends PageController<AdminController> {
    @FXML private TextField tfSearch;
    @FXML private TableView<Transaksi> table;
    @FXML private Button btnLunas, btnBatal;

    private final TransaksiService service = new TransaksiService();
    private final ObservableList<Transaksi> data = FXCollections.observableArrayList();

    @Override
    protected void onShow() {
        Ui.transaksiColumns(table, true);
        table.setPlaceholder(new Label("Tidak ada transaksi."));
        FilteredList<Transaksi> filtered = new FilteredList<>(data);
        tfSearch.textProperty().addListener((o, a, b) -> {
            String q = b.trim().toLowerCase();
            filtered.setPredicate(t -> (t.getKodeBooking() + " " + t.getNamaPelanggan() + " " + t.getFilmTitle() + " "
                    + t.getMetodeBayar() + " " + t.getStatus()).toLowerCase().contains(q));
        });
        table.setItems(filtered);
        table.getSelectionModel().selectedItemProperty().addListener((o, a, t) -> tombol(t));
        tombol(null);
        data.setAll(service.getAll());
    }

    private void tombol(Transaksi t) {
        boolean menunggu = t != null && "MENUNGGU".equals(t.getStatus());
        btnLunas.setDisable(!menunggu);
        btnBatal.setDisable(!menunggu);
    }

    @FXML private void handleLunas() { ubah("Tandai sudah dibayar", service::tandaiLunas); }
    @FXML private void handleBatal() { ubah("Batalkan dan lepas kursi untuk", service::batalkan); }

    private void ubah(String aksi, IntConsumer operasi) {
        Transaksi t = table.getSelectionModel().getSelectedItem();
        if (t == null || !Ui.confirm(aksi + " " + t.getKodeBooking() + "?")) return;
        Ui.guard(() -> {
            operasi.accept(t.getId());
            data.setAll(service.getAll());
        });
    }
}
