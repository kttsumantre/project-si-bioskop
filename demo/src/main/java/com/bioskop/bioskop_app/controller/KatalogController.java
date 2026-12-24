package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Film;
import com.bioskop.bioskop_app.service.FilmService;
import com.bioskop.bioskop_app.util.FormatUtil;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

public class KatalogController extends PageController<CustomerController> {
    private static final String SEMUA = "Semua";
    @FXML private HBox hero;
    @FXML private TextField tfSearch;
    @FXML private FlowPane genreChips, filmGrid;

    private final ToggleGroup genre = new ToggleGroup();
    private List<Film> films;

    @Override
    protected void onShow() {
        films = new FilmService().readAll().stream().filter(f -> Film.TAYANG.equals(f.getStatus())).toList();
        buatHero();

        List<String> daftar = new java.util.ArrayList<>(films.stream().map(Film::getGenre).distinct().sorted().toList());
        daftar.add(0, SEMUA);
        for (String g : daftar) {
            ToggleButton chip = new ToggleButton(g);
            chip.getStyleClass().add("chip");
            chip.setToggleGroup(genre);
            chip.setSelected(SEMUA.equals(g));
            chip.setOnAction(e -> {
                chip.setSelected(true);
                render();
            });
            genreChips.getChildren().add(chip);
        }
        tfSearch.textProperty().addListener((o, a, b) -> render());
        render();
    }

    private void buatHero() {
        hero.setVisible(!films.isEmpty());
        hero.setManaged(!films.isEmpty());
        if (films.isEmpty()) return;
        Film f = films.get(0);
        Button b = new Button("Pesan Tiket");
        b.getStyleClass().add("btn-primary");
        b.setOnAction(e -> shell.pesan(f));
        Label sinopsis = Ui.label(f.getSinopsis(), "muted");
        sinopsis.setMaxWidth(560);
        VBox teks = new VBox(12, Ui.label("Sedang tayang", "gold"), Ui.label(f.getTitle(), "hero-title"),
                Ui.label(f.getInfo(), "body"), sinopsis, b);
        teks.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(teks, Priority.ALWAYS);
        hero.getChildren().setAll(teks, Ui.poster(f, 170, 230));
    }

    private void render() {
        String q = tfSearch.getText().trim().toLowerCase();
        String g = ((ToggleButton) genre.getSelectedToggle()).getText();
        filmGrid.getChildren().setAll(films.stream()
                .filter(f -> f.getTitle().toLowerCase().contains(q))
                .filter(f -> SEMUA.equals(g) || f.getGenre().equals(g))
                .map(this::kartu).toList());
        if (filmGrid.getChildren().isEmpty()) {
            filmGrid.getChildren().add(new Label("Tidak ada film yang cocok. Coba kata kunci atau genre lain."));
        }
    }

    private VBox kartu(Film f) {
        Button b = new Button("Pesan Tiket");
        b.getStyleClass().add("btn-primary");
        b.setMaxWidth(Double.MAX_VALUE);
        b.setOnAction(e -> shell.pesan(f));
        Label judul = Ui.label(f.getTitle(), "card-title");
        judul.setWrapText(false);
        VBox card = new VBox(8, Ui.poster(f, 208, 250), judul,
                Ui.label(f.getGenre() + "  |  " + f.getDuration() + " menit", "muted"),
                Ui.label(FormatUtil.rupiah(f.getPrice()), "price"), b);
        card.getStyleClass().addAll("card", "film-card");
        card.setPrefWidth(236);
        card.setMaxWidth(236);
        return card;
    }
}
