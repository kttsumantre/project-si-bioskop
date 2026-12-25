package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Film;
import com.bioskop.bioskop_app.service.FilmService;
import com.bioskop.bioskop_app.util.AppException;
import com.bioskop.bioskop_app.util.FormatUtil;
import com.bioskop.bioskop_app.util.Navigator;
import com.bioskop.bioskop_app.util.PosterStore;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;

public class FilmController extends PageController<AdminController> {
    @FXML private TextField tfSearch, tfTitle, tfDuration, tfPrice;
    @FXML private ComboBox<String> cbGenre, cbRating, cbStatus;
    @FXML private TextArea taSinopsis;
    @FXML private TableView<Film> table;
    @FXML private Button btnSimpan, btnHapus;
    @FXML private Label lblForm, lblCountSummary;
    @FXML private HBox statusChips;
    @FXML private StackPane posterPreviewHolder;

    private final FilmService service = new FilmService();
    private final ObservableList<Film> data = FXCollections.observableArrayList();
    private final ToggleGroup statusFilter = new ToggleGroup();
    private FilteredList<Film> filtered;
    private File selectedPosterFile;

    @Override
    protected void onShow() {
        cbGenre.getItems().setAll("Action", "Adventure", "Animation", "Comedy", "Drama", "Horror", "Romance", "Sci-Fi", "Thriller");
        cbRating.getItems().setAll("SU", "13+", "17+");
        cbStatus.getItems().setAll(Film.TAYANG, "Coming Soon", "Tidak Tayang");

        // Kolom Judul lengkap dengan thumbnail poster film asli
        TableColumn<Film, Film> colJudul = new TableColumn<>("Film");
        colJudul.setPrefWidth(220);
        colJudul.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue()));
        colJudul.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Film item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    HBox box = new HBox(10,
                            Ui.poster(item.getTitle(), item.getGenre(), item.getRating(), null, 28, 38),
                            Ui.label(item.getTitle(), "body"));
                    box.setAlignment(Pos.CENTER_LEFT);
                    setGraphic(box);
                    setText(null);
                }
            }
        });
        table.getColumns().add(colJudul);
        Ui.column(table, "Genre", 95, Film::getGenre);
        Ui.badgeColumn(table, "Usia", 65, Film::getRating, Ui::ratingBadge);
        Ui.column(table, "Durasi", 78, f -> f.getDuration() + " mnt");
        Ui.column(table, "Harga Tiket", 100, f -> FormatUtil.rupiah(f.getPrice()));
        Ui.badgeColumn(table, "Status", 120, Film::getStatus, Ui::statusBadge);
        table.setPlaceholder(Ui.label("Tidak ada data film.", "muted"));

        statusChips.getChildren().clear();
        for (String st : new String[]{"Semua", Film.TAYANG, "Coming Soon", "Tidak Tayang"}) {
            ToggleButton chip = new ToggleButton(st);
            chip.getStyleClass().add("chip");
            chip.setToggleGroup(statusFilter);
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
        table.getSelectionModel().selectedItemProperty().addListener((o, a, f) -> isi(f));
        btnHapus.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());

        tfTitle.textProperty().addListener((o, a, b) -> updatePosterPreview());
        cbGenre.valueProperty().addListener((o, a, b) -> updatePosterPreview());
        cbRating.valueProperty().addListener((o, a, b) -> updatePosterPreview());

        isi(null);
        refresh();
    }

    private void refresh() {
        data.setAll(service.readAll());
        long aktif = data.stream().filter(f -> Film.TAYANG.equals(f.getStatus())).count();
        lblCountSummary.setText(data.size() + " Film  •  " + aktif + " Tayang");
        applyFilter();
        table.refresh();
    }

    private void applyFilter() {
        String q = tfSearch.getText().trim().toLowerCase();
        String st = statusFilter.getSelectedToggle() == null ? "Semua"
                : ((ToggleButton) statusFilter.getSelectedToggle()).getText();
        filtered.setPredicate(f -> ("Semua".equals(st) || st.equals(f.getStatus()))
                && (f.getTitle() + " " + f.getGenre() + " " + f.getStatus()).toLowerCase().contains(q));
    }

    private void isi(Film f) {
        selectedPosterFile = null;
        lblForm.setText(f == null ? "Tambah Film Baru" : "Ubah Data Film");
        btnSimpan.setText(f == null ? "Tambah Film" : "Simpan Perubahan");
        tfTitle.setText(f == null ? "" : f.getTitle());
        cbGenre.setValue(f == null ? "Action" : f.getGenre());
        tfDuration.setText(f == null ? "" : String.valueOf(f.getDuration()));
        tfPrice.setText(f == null ? "" : String.valueOf(f.getPrice()));
        cbRating.setValue(f == null ? "SU" : f.getRating());
        cbStatus.setValue(f == null ? Film.TAYANG : f.getStatus());
        taSinopsis.setText(f == null ? "" : f.getSinopsis());
        updatePosterPreview();
    }

    private void updatePosterPreview() {
        if (selectedPosterFile != null && selectedPosterFile.isFile()) {
            Image img = new Image(selectedPosterFile.toURI().toString());
            StackPane frame = new StackPane(Ui.coverView(img, 90, 128));
            frame.getStyleClass().add("poster-frame");
            javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle(90, 128);
            clip.setArcWidth(18);
            clip.setArcHeight(18);
            frame.setClip(clip);
            posterPreviewHolder.getChildren().setAll(frame);
            return;
        }
        String title = tfTitle.getText().isBlank() ? "Judul Film" : tfTitle.getText().trim();
        String genre = cbGenre.getValue() == null ? "Action" : cbGenre.getValue();
        String rating = cbRating.getValue() == null ? "SU" : cbRating.getValue();
        posterPreviewHolder.getChildren().setAll(Ui.poster(title, genre, rating, null, 90, 128));
    }

    @FXML
    private void handlePilihPoster() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Pilih Gambar Poster Film");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Gambar (*.png, *.jpg, *.jpeg)", "*.png", "*.jpg", "*.jpeg"));
        File file = fc.showOpenDialog(Navigator.stage());
        if (file != null) {
            selectedPosterFile = file;
            updatePosterPreview();
        }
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
            String judul = tfTitle.getText().trim();
            Film f = new Film(lama == null ? 0 : lama.getId(), judul, cbGenre.getValue(),
                    angka(tfDuration, "Durasi"), angka(tfPrice, "Harga"), cbRating.getValue(), cbStatus.getValue(),
                    taSinopsis.getText().trim());
            if (lama == null) service.create(f);
            else service.update(f);

            if (selectedPosterFile != null) {
                try {
                    PosterStore.saveCustomPoster(judul, selectedPosterFile);
                } catch (IOException e) {
                    throw new AppException("Film tersimpan, tetapi gagal menyimpan file poster: " + e.getMessage());
                }
            }

            refresh();
            handleBaru();
            Ui.info(lama == null ? "Film baru berhasil ditambahkan." : "Perubahan film berhasil disimpan.");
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
            refresh();
            handleBaru();
        });
    }
}
