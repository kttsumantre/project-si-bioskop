package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Film;
import com.bioskop.bioskop_app.model.Transaksi;
import com.bioskop.bioskop_app.service.FilmService;
import com.bioskop.bioskop_app.service.TransaksiService;
import com.bioskop.bioskop_app.util.FormatUtil;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.*;

public class RingkasanController extends PageController<AdminController> {
    @FXML private Label lblTanggal, lblPendapatan, lblPendapatanSub, lblTiket, lblTiketSub,
            lblAktif, lblFilmSub, lblMenunggu, lblMenungguSub;
    @FXML private VBox filmChartBox, statusChartBox, methodChartBox;
    @FXML private TableView<Transaksi> table;

    @Override
    protected void onShow() {
        lblTanggal.setText(FormatUtil.tanggalPenuh(LocalDate.now()) + "  •  Ringkasan penjualan, katalog film, dan antrean verifikasi kasir.");
        if (table.getColumns().isEmpty()) {
            Ui.transaksiColumns(table, true);
            table.setPlaceholder(Ui.label("Belum ada transaksi yang tercatat.", "muted"));
        }
        loadData();
    }

    @FXML
    private void handleRefresh() {
        Ui.guard(() -> {
            shell.refreshPendingBadge();
            loadData();
        });
    }

    private void loadData() {
        List<Film> films = new FilmService().readAll();
        List<Transaksi> trx = new TransaksiService().getAll();

        List<Transaksi> lunas = trx.stream().filter(t -> "LUNAS".equals(t.getStatus())).toList();
        List<Transaksi> menunggu = trx.stream().filter(t -> "MENUNGGU".equals(t.getStatus())).toList();
        long batalCount = trx.stream().filter(t -> "BATAL".equals(t.getStatus())).count();

        long totalOmzet = lunas.stream().mapToLong(Transaksi::getTotalHarga).sum();
        int totalTiket = lunas.stream().mapToInt(Transaksi::getJumlahTiket).sum();
        long filmAktif = films.stream().filter(f -> Film.TAYANG.equals(f.getStatus())).count();
        long filmSoon = films.stream().filter(f -> "Coming Soon".equals(f.getStatus())).count();
        long nilaiMenunggu = menunggu.stream().mapToLong(Transaksi::getTotalHarga).sum();

        lblPendapatan.setText(FormatUtil.rupiah(totalOmzet));
        lblPendapatanSub.setText(lunas.size() + " transaksi terverifikasi lunas");

        lblTiket.setText(String.valueOf(totalTiket));
        lblTiketSub.setText(lunas.isEmpty() ? "Belum ada tiket terjual"
                : String.format("Rata-rata %.1f tiket / transaksi", (double) totalTiket / lunas.size()));

        lblAktif.setText(String.valueOf(filmAktif));
        lblFilmSub.setText("dari " + films.size() + " film (" + filmSoon + " Coming Soon)");

        lblMenunggu.setText(String.valueOf(menunggu.size()));
        lblMenungguSub.setText(menunggu.isEmpty() ? "Semua transaksi beres ✓"
                : FormatUtil.rupiah(nilaiMenunggu) + " • Klik verifikasi →");

        renderFilmChart(lunas);
        renderStatusAndMethods(trx, lunas.size(), menunggu.size(), (int) batalCount);
        table.getItems().setAll(trx.stream().limit(10).toList());
    }

    private void renderFilmChart(List<Transaksi> lunas) {
        filmChartBox.getChildren().clear();
        if (lunas.isEmpty()) {
            filmChartBox.getChildren().add(Ui.label("Belum ada data penjualan tiket lunas untuk ditampilkan.", "muted"));
            return;
        }
        Map<String, Long> revenue = new HashMap<>();
        Map<String, Integer> tickets = new HashMap<>();
        for (Transaksi t : lunas) {
            revenue.merge(t.getFilmTitle(), t.getTotalHarga(), Long::sum);
            tickets.merge(t.getFilmTitle(), t.getJumlahTiket(), Integer::sum);
        }
        long max = revenue.values().stream().mapToLong(Long::longValue).max().orElse(1);

        revenue.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(6)
                .forEach(entry -> {
                    String title = entry.getKey();
                    long rev = entry.getValue();
                    int tix = tickets.getOrDefault(title, 0);
                    double ratio = Math.max(0.05, (double) rev / max);
                    filmChartBox.getChildren().add(progressRow(
                            title,
                            FormatUtil.rupiah(rev) + "  (" + tix + " tiket)",
                            ratio, "bar-fill-gold"));
                });
    }

    private void renderStatusAndMethods(List<Transaksi> all, int lunas, int menunggu, int batal) {
        statusChartBox.getChildren().clear();
        int total = Math.max(1, all.size());
        statusChartBox.getChildren().addAll(
                progressRow("Lunas", lunas + " (" + Math.round(lunas * 100.0 / total) + "%)", (double) lunas / total, "bar-fill-emerald"),
                progressRow("Menunggu Kasir", menunggu + " (" + Math.round(menunggu * 100.0 / total) + "%)", (double) menunggu / total, "bar-fill-warn"),
                progressRow("Dibatalkan", batal + " (" + Math.round(batal * 100.0 / total) + "%)", (double) batal / total, "bar-fill-danger")
        );

        methodChartBox.getChildren().clear();
        methodChartBox.getChildren().add(Ui.label("Metode Pembayaran Terpopuler", "caption"));
        if (all.isEmpty()) {
            methodChartBox.getChildren().add(Ui.label("Belum ada data metode pembayaran.", "muted"));
            return;
        }
        Map<String, Long> methods = new HashMap<>();
        for (Transaksi t : all) {
            methods.merge(t.getMetodeBayar(), 1L, Long::sum);
        }
        methods.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(e -> methodChartBox.getChildren().add(
                        Ui.row(e.getKey(), e.getValue() + " transaksi", "card-title")));
    }

    private VBox progressRow(String left, String right, double ratio, String fillClass) {
        HBox top = Ui.row(left, right, "text-secondary");
        StackPane track = new StackPane();
        track.getStyleClass().add("bar-track");
        track.setAlignment(Pos.CENTER_LEFT);

        Region fill = new Region();
        fill.getStyleClass().add(fillClass);
        fill.setMinHeight(10);
        fill.setMaxHeight(10);
        fill.prefWidthProperty().bind(track.widthProperty().multiply(Math.min(1.0, Math.max(0.0, ratio))));
        fill.maxWidthProperty().bind(fill.prefWidthProperty());
        track.getChildren().add(fill);

        return new VBox(5, top, track);
    }

    @FXML private void goFilm() { shell.showFilm(); }
    @FXML private void goJadwal() { shell.showJadwal(); }
    @FXML private void goTransaksi() { shell.showTransaksi(); }
}
