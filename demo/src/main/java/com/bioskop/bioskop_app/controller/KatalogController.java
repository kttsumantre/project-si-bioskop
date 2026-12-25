package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Film;
import com.bioskop.bioskop_app.model.Jadwal;
import com.bioskop.bioskop_app.service.FilmService;
import com.bioskop.bioskop_app.service.JadwalService;
import com.bioskop.bioskop_app.util.FormatUtil;
import com.bioskop.bioskop_app.util.PosterStore;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.*;

public class KatalogController extends PageController<CustomerController> {
    private static final String SEMUA = "Semua Genre";
    private static final String SEMUA_RATING = "Semua Usia";

    @FXML private VBox heroWrapper;
    @FXML private StackPane heroShell;
    @FXML private HBox hero, heroControls;
    @FXML private Label lblHeading, lblSubheading;
    @FXML private TextField tfSearch;
    @FXML private ComboBox<String> cbRating, cbSort;
    @FXML private FlowPane genreChips, filmGrid;

    private final ToggleGroup genreGroup = new ToggleGroup();
    private List<Film> films = List.of();
    private Map<Integer, List<String>> filmFormats = Map.of();
    private Map<Integer, Long> filmScheduleCounts = Map.of();
    private int heroIndex = 0;
    private Timeline carouselTimer;
    private boolean comingSoon;

    @Override
    protected void onShow() {
        comingSoon = shell.comingSoonMode;
        String targetStatus = comingSoon ? "Coming Soon" : Film.TAYANG;
        films = new FilmService().readAll().stream()
                .filter(f -> targetStatus.equals(f.getStatus()))
                .toList();

        if (!comingSoon) {
            List<Jadwal> semuaJadwal = new JadwalService().getSemuaMendatang();
            Map<Integer, LinkedHashSet<String>> fmtMap = new HashMap<>();
            Map<Integer, Long> cntMap = new HashMap<>();
            for (Jadwal j : semuaJadwal) {
                fmtMap.computeIfAbsent(j.getIdFilm(), k -> new LinkedHashSet<>()).add(Ui.studioTier(j.getStudio()));
                cntMap.merge(j.getIdFilm(), 1L, Long::sum);
            }
            Map<Integer, List<String>> resolved = new HashMap<>();
            fmtMap.forEach((k, v) -> resolved.put(k, new ArrayList<>(v)));
            filmFormats = resolved;
            filmScheduleCounts = cntMap;
        }

        lblHeading.setText(comingSoon ? "Akan Tayang" : "Sedang Tayang");
        lblSubheading.setText(comingSoon
                ? "Film pilihan yang segera hadir di layar Cinema XXI."
                : "Pilih film untuk melihat jadwal studio Regular, IMAX, dan The Premiere.");

        cbRating.getItems().setAll(SEMUA_RATING, "SU", "13+", "17+");
        cbRating.setValue(SEMUA_RATING);
        cbRating.setOnAction(e -> render());

        cbSort.getItems().setAll("Urutkan: A-Z", "Harga Terendah", "Harga Tertinggi", "Durasi Terlama");
        cbSort.setValue("Urutkan: A-Z");
        cbSort.setOnAction(e -> render());

        setupHero();
        setupGenres();
        tfSearch.textProperty().addListener((o, a, b) -> render());
        render();
    }

    @Override
    protected void onHide() {
        if (carouselTimer != null) carouselTimer.stop();
    }

    private void setupHero() {
        boolean showHero = !comingSoon && !films.isEmpty();
        heroWrapper.setVisible(showHero);
        heroWrapper.setManaged(showHero);
        if (!showHero) return;

        Rectangle clip = new Rectangle();
        clip.setArcWidth(32);
        clip.setArcHeight(32);
        clip.widthProperty().bind(heroShell.widthProperty());
        clip.heightProperty().bind(heroShell.heightProperty());
        heroShell.setClip(clip);

        heroIndex = 0;
        renderHeroSlide();

        if (films.size() > 1) {
            carouselTimer = new Timeline(new KeyFrame(Duration.seconds(7), e -> {
                heroIndex = (heroIndex + 1) % films.size();
                renderHeroSlide();
            }));
            carouselTimer.setCycleCount(Timeline.INDEFINITE);
            carouselTimer.play();
        }
    }

    private void renderHeroSlide() {
        Film f = films.get(heroIndex);
        List<String> formats = filmFormats.getOrDefault(f.getId(), List.of("REGULAR 2D"));
        long jadwalCount = filmScheduleCounts.getOrDefault(f.getId(), 0L);

        // Gunakan poster film sebagai latar atmosferik widescreen di belakang scrim gelap
        Image bgImg = PosterStore.posterFor(f.getTitle());
        if (bgImg == null) bgImg = PosterStore.cinemaBackdrop();
        if (bgImg != null && bgImg.getWidth() > 0) {
            BackgroundSize bgSize = new BackgroundSize(100, 100, true, true, false, true);
            heroShell.setBackground(new Background(new BackgroundImage(
                    bgImg, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, bgSize)));
        }

        HBox badges = new HBox(8);
        badges.setAlignment(Pos.CENTER_LEFT);
        badges.getChildren().add(Ui.ratingBadge(f.getRating()));
        for (String fmt : formats) {
            badges.getChildren().add(Ui.studioBadge(fmt));
        }

        Label title = Ui.label(f.getTitle(), "hero-title");
        Label meta = Ui.label(f.getGenre() + "  •  " + FormatUtil.durasi(f.getDuration())
                + "  •  " + FormatUtil.rupiah(f.getPrice())
                + (jadwalCount > 0 ? "  •  " + jadwalCount + " jadwal" : ""), "text-secondary");
        Label sinopsis = Ui.label(f.getSinopsis(), "muted");
        sinopsis.setMaxWidth(580);

        Button btnBeli = new Button("Beli Tiket");
        btnBeli.getStyleClass().add("btn-primary");
        btnBeli.setOnAction(e -> shell.pesan(f));

        Button btnDetail = new Button("Lihat Jadwal");
        btnDetail.getStyleClass().add("btn-secondary");
        btnDetail.setOnAction(e -> shell.pesan(f));

        HBox actions = new HBox(10, btnBeli, btnDetail);
        actions.setAlignment(Pos.CENTER_LEFT);
        actions.setStyle("-fx-padding: 6 0 0 0;");

        VBox teks = new VBox(10, badges, title, meta, sinopsis, actions);
        teks.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(teks, Priority.ALWAYS);

        StackPane posterNode = Ui.poster(f, 180, 260);
        posterNode.setStyle("-fx-cursor: hand;");
        posterNode.setOnMouseClicked(e -> shell.pesan(f));

        hero.getChildren().setAll(teks, posterNode);

        heroControls.getChildren().clear();
        if (films.size() > 1) {
            Button prev = new Button("‹");
            prev.getStyleClass().addAll("btn-secondary", "btn-sm");
            prev.setOnAction(e -> {
                heroIndex = (heroIndex - 1 + films.size()) % films.size();
                renderHeroSlide();
            });
            heroControls.getChildren().add(prev);

            for (int i = 0; i < films.size(); i++) {
                int idx = i;
                Button dot = new Button();
                dot.getStyleClass().add("hero-dot");
                if (i == heroIndex) dot.getStyleClass().add("hero-dot-active");
                dot.setOnAction(e -> {
                    heroIndex = idx;
                    renderHeroSlide();
                });
                heroControls.getChildren().add(dot);
            }

            Button next = new Button("›");
            next.getStyleClass().addAll("btn-secondary", "btn-sm");
            next.setOnAction(e -> {
                heroIndex = (heroIndex + 1) % films.size();
                renderHeroSlide();
            });
            heroControls.getChildren().add(next);
        }
    }

    private void setupGenres() {
        genreChips.getChildren().clear();
        List<String> daftar = new ArrayList<>(films.stream().map(Film::getGenre).distinct().sorted().toList());
        daftar.add(0, SEMUA);
        for (String g : daftar) {
            ToggleButton chip = new ToggleButton(g);
            chip.getStyleClass().add("chip");
            chip.setToggleGroup(genreGroup);
            chip.setSelected(SEMUA.equals(g));
            chip.setOnAction(e -> {
                chip.setSelected(true);
                render();
            });
            genreChips.getChildren().add(chip);
        }
    }

    private void render() {
        String q = tfSearch.getText().trim().toLowerCase();
        String g = genreGroup.getSelectedToggle() == null ? SEMUA
                : ((ToggleButton) genreGroup.getSelectedToggle()).getText();
        String rating = cbRating.getValue() == null ? SEMUA_RATING : cbRating.getValue();
        String sort = cbSort.getValue() == null ? "Urutkan: A-Z" : cbSort.getValue();

        Comparator<Film> comparator = switch (sort) {
            case "Harga Terendah" -> Comparator.comparingLong(Film::getPrice);
            case "Harga Tertinggi" -> Comparator.comparingLong(Film::getPrice).reversed();
            case "Durasi Terlama" -> Comparator.comparingInt(Film::getDuration).reversed();
            default -> Comparator.comparing(Film::getTitle, String.CASE_INSENSITIVE_ORDER);
        };

        List<Film> hasil = films.stream()
                .filter(f -> (f.getTitle() + " " + f.getGenre()).toLowerCase().contains(q))
                .filter(f -> SEMUA.equals(g) || f.getGenre().equals(g))
                .filter(f -> SEMUA_RATING.equals(rating) || f.getRating().equals(rating))
                .sorted(comparator)
                .toList();

        filmGrid.getChildren().setAll(hasil.stream().map(this::kartu).toList());
        if (filmGrid.getChildren().isEmpty()) {
            VBox empty = new VBox(8,
                    Ui.label(comingSoon ? "Belum ada film Akan Tayang." : "Film tidak ditemukan.", "section-title"),
                    Ui.label(comingSoon
                            ? "Tambahkan film berstatus \"Coming Soon\" dari halaman Admin."
                            : "Coba ubah kata kunci pencarian, genre, atau filter rating usia.", "muted"));
            empty.getStyleClass().add("card");
            empty.setPrefWidth(520);
            filmGrid.getChildren().add(empty);
        }
    }

    private VBox kartu(Film f) {
        List<String> formats = filmFormats.getOrDefault(f.getId(), List.of());
        StackPane poster = Ui.poster(f, comingSoon ? List.of() : formats, 212, 304);

        Label judul = Ui.label(f.getTitle(), "card-title");
        judul.setWrapText(false);
        judul.setTooltip(new Tooltip(f.getTitle()));

        Label meta = Ui.label(f.getGenre() + " • " + f.getDuration() + " mnt", "caption");

        HBox footer = new HBox(8);
        footer.setAlignment(Pos.CENTER_LEFT);
        if (comingSoon) {
            footer.getChildren().add(Ui.label("Segera Tayang", "badge", "badge-warning"));
        } else {
            footer.getChildren().add(Ui.label(FormatUtil.rupiah(f.getPrice()), "price"));
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            footer.getChildren().add(sp);
            long cnt = filmScheduleCounts.getOrDefault(f.getId(), 0L);
            footer.getChildren().add(Ui.label(cnt > 0 ? cnt + " jadwal" : "Belum ada jadwal", "caption"));
        }

        VBox info = new VBox(4, judul, meta, footer);
        info.setStyle("-fx-padding: 6 2 0 2;");

        VBox card = new VBox(6, poster, info);
        card.getStyleClass().add("film-card");
        card.setPrefWidth(212);
        card.setMaxWidth(212);
        card.setOnMouseClicked(e -> {
            if (comingSoon) {
                Ui.info(f.getTitle() + " (" + f.getRating() + " • " + f.getGenre() + " • " + f.getDuration()
                        + " menit)\n\n" + (f.getSinopsis().isBlank() ? "Sinopsis segera hadir." : f.getSinopsis())
                        + "\n\nSegera tayang di Cinema XXI.");
            } else {
                shell.pesan(f);
            }
        });
        return card;
    }
}
