package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Film;
import com.bioskop.bioskop_app.model.Jadwal;
import com.bioskop.bioskop_app.service.FilmService;
import com.bioskop.bioskop_app.service.JadwalService;
import com.bioskop.bioskop_app.util.AppException;
import com.bioskop.bioskop_app.util.FormatUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.time.LocalTime;

public class JadwalController extends PageController<AdminController> {
    @FXML private TextField tfSearch, tfJam;
    @FXML private ComboBox<Film> cbFilm;
    @FXML private ComboBox<String> cbStudio;
    @FXML private DatePicker dpTanggal;
    @FXML private TableView<Jadwal> table;
    @FXML private Button btnSimpan, btnHapus;
    @FXML private Label lblForm;

    private final JadwalService service = new JadwalService();
    private final ObservableList<Jadwal> data = FXCollections.observableArrayList();

    @Override
    protected void onShow() {
        cbStudio.getItems().setAll("Studio 1", "Studio 1 (IMAX)", "Studio 2", "Studio 3", "Premiere");
        cbFilm.getItems().setAll(new FilmService().readAll().stream()
                .filter(f -> Film.TAYANG.equals(f.getStatus())).toList());
        Ui.column(table, "Film", 180, Jadwal::getFilmTitle);
        Ui.column(table, "Studio", 130, Jadwal::getStudio);
        Ui.column(table, "Tanggal", 130, j -> FormatUtil.tanggal(j.getTanggal()));
        Ui.column(table, "Jam", 70, j -> j.getJamTayang().toString());

        FilteredList<Jadwal> filtered = new FilteredList<>(data);
        tfSearch.textProperty().addListener((o, a, b) -> {
            String q = b.trim().toLowerCase();
            filtered.setPredicate(j -> (j.getFilmTitle() + " " + j.getStudio() + " " + j.getTanggal() + " "
                    + FormatUtil.tanggal(j.getTanggal())).toLowerCase().contains(q));
        });
        table.setItems(filtered);
        table.getSelectionModel().selectedItemProperty().addListener((o, a, j) -> isi(j));
        btnHapus.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        isi(null);
        data.setAll(service.readAll());
    }

    private void isi(Jadwal j) {
        lblForm.setText(j == null ? "Jadwal baru" : "Ubah jadwal");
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
                throw new AppException("Pilih film, studio, dan tanggal.");
            }
            if (!jam.matches("([01]\\d|2[0-3]):[0-5]\\d")) throw new AppException("Jam harus berformat HH:mm, contoh 19:30.");
            Jadwal lama = table.getSelectionModel().getSelectedItem();
            Jadwal j = new Jadwal(lama == null ? 0 : lama.getId(), film.getId(), film.getTitle(),
                    cbStudio.getValue(), dpTanggal.getValue(), LocalTime.parse(jam));
            if (lama == null) service.create(j);
            else service.update(j);
            data.setAll(service.readAll());
            handleBaru();
            Ui.info("Jadwal tersimpan.");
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
            data.setAll(service.readAll());
            handleBaru();
        });
    }
}
