package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Film;
import com.bioskop.bioskop_app.service.FilmService;
import com.bioskop.bioskop_app.util.AppException;
import com.bioskop.bioskop_app.util.FormatUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class FilmController extends PageController<AdminController> {
    @FXML private TextField tfSearch, tfTitle, tfDuration, tfPrice;
    @FXML private ComboBox<String> cbGenre, cbRating, cbStatus;
    @FXML private TextArea taSinopsis;
    @FXML private TableView<Film> table;
    @FXML private Button btnSimpan, btnHapus;
    @FXML private Label lblForm;

    private final FilmService service = new FilmService();
    private final ObservableList<Film> data = FXCollections.observableArrayList();

    @Override
    protected void onShow() {
        cbGenre.getItems().setAll("Action", "Adventure", "Animation", "Comedy", "Drama", "Horror", "Romance", "Sci-Fi", "Thriller");
        cbRating.getItems().setAll("SU", "13+", "17+");
        cbStatus.getItems().setAll(Film.TAYANG, "Coming Soon", "Tidak Tayang");
        Ui.column(table, "Judul", 180, Film::getTitle);
        Ui.column(table, "Genre", 90, Film::getGenre);
        Ui.column(table, "Usia", 55, Film::getRating);
        Ui.column(table, "Durasi", 70, f -> f.getDuration() + " mnt");
        Ui.column(table, "Harga", 90, f -> FormatUtil.rupiah(f.getPrice()));
        Ui.column(table, "Status", 110, Film::getStatus);

        FilteredList<Film> filtered = new FilteredList<>(data);
        tfSearch.textProperty().addListener((o, a, b) -> {
            String q = b.trim().toLowerCase();
            filtered.setPredicate(f -> (f.getTitle() + " " + f.getGenre() + " " + f.getStatus()).toLowerCase().contains(q));
        });
        table.setItems(filtered);
        table.getSelectionModel().selectedItemProperty().addListener((o, a, f) -> isi(f));
        btnHapus.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        isi(null);
        data.setAll(service.readAll());
    }

    private void isi(Film f) {
        lblForm.setText(f == null ? "Film baru" : "Ubah film");
        btnSimpan.setText(f == null ? "Tambah Film" : "Simpan Perubahan");
        tfTitle.setText(f == null ? "" : f.getTitle());
        cbGenre.setValue(f == null ? null : f.getGenre());
        tfDuration.setText(f == null ? "" : String.valueOf(f.getDuration()));
        tfPrice.setText(f == null ? "" : String.valueOf(f.getPrice()));
        cbRating.setValue(f == null ? "SU" : f.getRating());
        cbStatus.setValue(f == null ? Film.TAYANG : f.getStatus());
        taSinopsis.setText(f == null ? "" : f.getSinopsis());
    }

    private static int angka(TextField tf, String nama) {
        String s = tf.getText().trim();
        if (!s.matches("\\d{1,9}")) throw new AppException(nama + " harus berupa angka bulat tanpa titik atau koma.");
        return Integer.parseInt(s);
    }

    @FXML
    private void handleSimpan() {
        Ui.guard(() -> {
            Film lama = table.getSelectionModel().getSelectedItem();
            Film f = new Film(lama == null ? 0 : lama.getId(), tfTitle.getText().trim(), cbGenre.getValue(),
                    angka(tfDuration, "Durasi"), angka(tfPrice, "Harga"), cbRating.getValue(), cbStatus.getValue(),
                    taSinopsis.getText().trim());
            if (lama == null) service.create(f);
            else service.update(f);
            data.setAll(service.readAll());
            handleBaru();
            Ui.info("Film tersimpan.");
        });
    }

    @FXML
    private void handleBaru() {
        table.getSelectionModel().clearSelection();
        isi(null);
    }

    @FXML
    private void handleHapus() {
        Film f = table.getSelectionModel().getSelectedItem();
        if (f == null || !Ui.confirm("Hapus film \"" + f.getTitle() + "\"?")) return;
        Ui.guard(() -> {
            service.delete(f.getId());
            data.setAll(service.readAll());
            handleBaru();
        });
    }
}
