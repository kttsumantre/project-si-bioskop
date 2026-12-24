package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Transaksi;
import com.bioskop.bioskop_app.service.TransaksiService;
import com.bioskop.bioskop_app.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class RiwayatController extends PageController<CustomerController> {
    @FXML private TableView<Transaksi> table;
    @FXML private Button btnLihat;

    @Override
    protected void onShow() {
        Ui.transaksiColumns(table, false);
        table.setPlaceholder(new Label("Belum ada tiket. Pesan film pertama Anda dari Beranda."));
        btnLihat.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        table.getItems().setAll(new TransaksiService().getByUser(SessionManager.getCurrentUser().getId()));
    }

    @FXML
    private void handleLihat() {
        shell.showTiket(table.getSelectionModel().getSelectedItem());
    }
}
