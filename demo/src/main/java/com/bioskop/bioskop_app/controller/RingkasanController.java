package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Film;
import com.bioskop.bioskop_app.model.Transaksi;
import com.bioskop.bioskop_app.service.FilmService;
import com.bioskop.bioskop_app.service.TransaksiService;
import com.bioskop.bioskop_app.util.FormatUtil;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class RingkasanController extends PageController<AdminController> {
    @FXML private Label lblFilm, lblTiket, lblPendapatan, lblAktif;
    @FXML private TableView<Transaksi> table;

    @Override
    protected void onShow() {
        Ui.transaksiColumns(table, true);
        table.setPlaceholder(new Label("Belum ada transaksi."));
        List<Film> films = new FilmService().readAll();
        List<Transaksi> trx = new TransaksiService().getAll();
        List<Transaksi> lunas = trx.stream().filter(t -> "LUNAS".equals(t.getStatus())).toList();
        lblFilm.setText(String.valueOf(films.size()));
        lblAktif.setText(String.valueOf(films.stream().filter(f -> Film.TAYANG.equals(f.getStatus())).count()));
        lblTiket.setText(String.valueOf(lunas.stream().mapToInt(Transaksi::getJumlahTiket).sum()));
        lblPendapatan.setText(FormatUtil.rupiah(lunas.stream().mapToLong(Transaksi::getTotalHarga).sum()));
        table.getItems().setAll(trx.stream().limit(10).toList());
    }
}
