package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Film;
import com.bioskop.bioskop_app.model.Jadwal;
import com.bioskop.bioskop_app.service.FilmService;
import com.bioskop.bioskop_app.service.JadwalService;
import com.bioskop.bioskop_app.service.TransaksiService;
import com.bioskop.bioskop_app.util.AppException;
import com.bioskop.bioskop_app.util.FormatUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

public class JadwalController extends PageController<AdminController> {
    private static final String SEMUA_STUDIO = "Semua Studio";
    private static final List<String> STUDIOS = List.of("Studio 1", "Studio 1 (IMAX)", "Studio 2", "Studio 3", "Premiere");

    @FXML private TextField tfSearch, tfJam;
    @FXML private ComboBox<Film> cbFilm;
    @FXML private ComboBox<String> cbStudio, cbFilterStudio;
    @FXML private DatePicker dpTanggal;
    @FXML private CheckBox chkMendatang;
    @FXML private TableView<Jadwal> table;
    @FXML private Button btnSimpan, btnHapus;
    @FXML private Label lblForm, lblCountSummary;
    @FXML private FlowPane jamPresets;

    private final JadwalService service = new JadwalService();
    private final TransaksiService transaksiService = new TransaksiService();
    private final ObservableList<Jadwal> data = FXCollections.observableArrayList();
    private Map<Integer, Integer> bookedCounts = Map.of();
    private FilteredList<Jadwal> filtered;

    @Override
    protected void onShow() {
        cbStudio.getItems().setAll(STUDIOS);
        cbFilterStudio.getItems().setAll(SEMUA_STUDIO);
        cbFilterStudio.getItems().addAll(STUDIOS);
        cbFilterStudio.setValue(SEMUA_STUDIO);

        cbFilm.getItems().setAll(new FilmService().readAll().stream()
                .filter(f -> Film.TAYANG.equals(f.getStatus())).toList());

        Ui.column(table, "Film", 180, Jadwal::getFilmTitle);
        Ui.column(table, "Studio", 130, Jadwal::getStudio);
        Ui.badgeColumn(table, "Kelas", 105, j -> Ui.studioTier(j.getStudio()), Ui::studioBadge);
        Ui.column(table, "Tanggal", 135, j -> FormatUtil.tanggal(j.getTanggal()));
        Ui.column(table, "Jam", 70, j -> j.getJamTayang().toString());
        Ui.column(table, "Okupansi", 105, j -> bookedCounts.getOrDefault(j.getId(), 0)
                + " / " + TransaksiService.KAPASITAS_STUDIO + " kursi");
        Ui.badgeColumn(table, "Status", 100, j -> j.sudahLewat() ? "Selesai" : "Mendatang", Ui::statusBadge);
        table.setPlaceholder(Ui.label("Tidak ada jadwal tayang.", "muted"));

        jamPresets.getChildren().clear();
        for (String jam : new String[]{"11:00", "13:00", "15:00", "17:00", "19:00", "21:15"}) {
            Button chip = new Button(jam);
            chip.getStyleClass().addAll("btn-secondary", "btn-sm");
            chip.setOnAction(e -> tfJam.setText(jam));
            jamPresets.getChildren().add(chip);
        }

        filtered = new FilteredList<>(data);
        tfSearch.textProperty().addListener((o, a, b) -> applyFilter());
        cbFilterStudio.setOnAction(e -> applyFilter());
        chkMendatang.setOnAction(e -> applyFilter());

        table.setItems(filtered);
        table.getSelectionModel().selectedItemProperty().addListener((o, a, j) -> isi(j));
        btnHapus.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());

        isi(null);
        refresh();
    }

    private void refresh() {
        bookedCounts = transaksiService.getBookedCounts();
        data.setAll(service.readAll());
        long aktif = data.stream().filter(j -> !j.sudahLewat()).count();
        lblCountSummary.setText(aktif + " Jadwal Mendatang  •  " + data.size() + " Total");
        applyFilter();
        table.refresh();
    }

    private void applyFilter() {
        String q = tfSearch.getText().trim().toLowerCase();
        String studio = cbFilterStudio.getValue() == null ? SEMUA_STUDIO : cbFilterStudio.getValue();
        boolean hanyaMendatang = chkMendatang.isSelected();
        filtered.setPredicate(j -> (!hanyaMendatang || !j.sudahLewat())
                && (SEMUA_STUDIO.equals(studio) || studio.equals(j.getStudio()))
                && (j.getFilmTitle() + " " + j.getStudio() + " " + j.getTanggal() + " "
                + FormatUtil.tanggal(j.getTanggal())).toLowerCase().contains(q));
    }

    private void isi(Jadwal j) {
        lblForm.setText(j == null ? "Jadwal Tayang Baru" : "Ubah Jadwal Tayang");
        btnSimpan.setText(j == null ? "Tambah Jadwal" : "Simpan Perubahan");
        cbFilm.setValue(j == null ? null : cbFilm.getItems().stream()
                .filter(f -> f.getId() == j.getIdFilm()).findFirst().orElse(null));
        cbStudio.setValue(j == null ? null : j.getStudio());
        dpTanggal.setValue(j == null ? LocalDate.now() : j.getTanggal());
        tfJam.setText(j == null ? "" : j.getJamTayang().toString());
    }

    @FXML
    private void handleSimpan() {
        Ui.guard(() -> {
            Film film = cbFilm.getValue();
            String jam = tfJam.getText().trim();
            if (film == null || cbStudio.getValue() == null || dpTanggal.getValue() == null) {
                throw new AppException("Pilih film, studio, dan tanggal terlebih dahulu.");
            }
            if (!jam.matches("([01]\\d|2[0-3]):[0-5]\\d")) {
                throw new AppException("Jam harus berformat HH:mm, contoh 19:30.");
            }
            Jadwal lama = table.getSelectionModel().getSelectedItem();
            Jadwal j = new Jadwal(lama == null ? 0 : lama.getId(), film.getId(), film.getTitle(),
                    cbStudio.getValue(), dpTanggal.getValue(), LocalTime.parse(jam));
            if (lama == null) service.create(j);
            else service.update(j);
            refresh();
            handleBaru();
            Ui.info(lama == null ? "Jadwal baru berhasil ditambahkan." : "Perubahan jadwal berhasil disimpan.");
        });
    }

    @FXML
    private void handleBaru() {
        table.getSelectionModel().clearSelection();
        isi(null);
    }

    @FXML
    private void handleHapus() {
        Jadwal j = table.getSelectionModel().getSelectedItem();
        if (j == null || !Ui.confirm("Hapus jadwal " + j.getFilmTitle() + " di " + j.getInfo() + "?")) return;
        Ui.guard(() -> {
            service.delete(j.getId());
            refresh();
            handleBaru();
        });
    }
}
