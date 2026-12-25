package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Film;
import com.bioskop.bioskop_app.model.Jadwal;
import com.bioskop.bioskop_app.service.JadwalService;
import com.bioskop.bioskop_app.service.TransaksiService;
import com.bioskop.bioskop_app.util.FormatUtil;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.*;

/** Langkah 1 Cinema XXI: Detail Film & Pemilihan Jadwal Tayang per Studio. */
public class DetailFilmController extends PageController<CustomerController> {
    @FXML private VBox header, studioGroupsBox;
    @FXML private HBox filmDetailCard;
    @FXML private FlowPane dateStrip;
    @FXML private Label lblSelectedDate, lblSelectedSchedule;
    @FXML private Button btnPilihKursi;

    private final ToggleGroup dateGroup = new ToggleGroup();
    private final ToggleGroup timeGroup = new ToggleGroup();
    private BookingContext booking;
    private List<Jadwal> allJadwal = List.of();
    private Map<Integer, Integer> bookedCounts = Map.of();

    @Override
    protected void onShow() {
        booking = shell.booking;
        Film f = booking.film;

        header.getChildren().add(Ui.stepper(1));
        allJadwal = new JadwalService().getMendatang(f);
        bookedCounts = new TransaksiService().getBookedCounts();

        List<String> studioTiers = allJadwal.stream().map(j -> Ui.studioTier(j.getStudio())).distinct().toList();

        HBox badgeRow = new HBox(8);
        badgeRow.setAlignment(Pos.CENTER_LEFT);
        badgeRow.getChildren().addAll(Ui.ratingBadge(f.getRating()),
                Ui.label(f.getGenre().toUpperCase(), "badge", "badge-muted"),
                Ui.label(FormatUtil.durasi(f.getDuration()), "badge", "badge-info"));
        for (String tier : studioTiers) {
            badgeRow.getChildren().add(Ui.studioBadge(tier));
        }

        Label title = Ui.label(f.getTitle(), "page-title");
        Label sinopsis = Ui.label(f.getSinopsis().isBlank() ? "Belum ada sinopsis untuk film ini." : f.getSinopsis(), "text-secondary");
        sinopsis.setMaxWidth(760);

        HBox priceBox = new HBox(10,
                Ui.label("Harga Tiket:", "muted"),
                Ui.label(FormatUtil.rupiah(f.getPrice()) + " / kursi", "price"));
        priceBox.setAlignment(Pos.CENTER_LEFT);

        VBox infoCol = new VBox(10, badgeRow, title, sinopsis, priceBox);
        HBox.setHgrow(infoCol, Priority.ALWAYS);

        filmDetailCard.getChildren().setAll(Ui.poster(f, studioTiers, 140, 196), infoCol);

        if (allJadwal.isEmpty()) {
            dateStrip.getChildren().add(Ui.label("Belum ada jadwal tayang mendatang untuk film ini. Silakan pilih film lain.", "muted"));
            btnPilihKursi.setDisable(true);
            return;
        }

        LocalDate initialDate = booking.jadwal != null ? booking.jadwal.getTanggal() : allJadwal.get(0).getTanggal();
        allJadwal.stream().map(Jadwal::getTanggal).distinct().forEach(tgl -> {
            VBox cardContent = new VBox(2,
                    Ui.label(FormatUtil.hariSingkat(tgl), "caption"),
                    Ui.label(String.valueOf(tgl.getDayOfMonth()), "section-title"),
                    Ui.label(FormatUtil.bulanSingkat(tgl), "caption"));
            cardContent.setAlignment(Pos.CENTER);

            ToggleButton dateBtn = new ToggleButton();
            dateBtn.setGraphic(cardContent);
            dateBtn.getStyleClass().add("date-card");
            dateBtn.setToggleGroup(dateGroup);
            dateBtn.setSelected(tgl.equals(initialDate));
            dateBtn.setOnAction(e -> {
                dateBtn.setSelected(true);
                renderShowtimes(tgl);
            });
            dateStrip.getChildren().add(dateBtn);
        });

        renderShowtimes(initialDate);
    }

    private void renderShowtimes(LocalDate date) {
        lblSelectedDate.setText(FormatUtil.tanggalPenuh(date));
        List<Jadwal> dayList = allJadwal.stream().filter(j -> j.getTanggal().equals(date)).toList();

        // Kelompokkan jadwal berdasarkan studio (seperti Cinema XXI)
        Map<String, List<Jadwal>> byStudio = new LinkedHashMap<>();
        for (Jadwal j : dayList) {
            byStudio.computeIfAbsent(j.getStudio(), k -> new ArrayList<>()).add(j);
        }

        studioGroupsBox.getChildren().clear();
        timeGroup.getToggles().clear();

        Jadwal preselect = dayList.stream()
                .filter(j -> booking.jadwal != null && j.getId() == booking.jadwal.getId())
                .findFirst()
                .orElse(dayList.stream().filter(j -> sisaKursi(j) > 0).findFirst().orElse(null));

        for (Map.Entry<String, List<Jadwal>> entry : byStudio.entrySet()) {
            String studio = entry.getKey();
            List<Jadwal> slots = entry.getValue();

            HBox headerRow = new HBox(10,
                    Ui.studioBadge(studio),
                    Ui.label(studio, "section-title"),
                    new Region(),
                    Ui.label(FormatUtil.rupiah(booking.film.getPrice()), "price"));
            HBox.setHgrow(headerRow.getChildren().get(2), Priority.ALWAYS);
            headerRow.setAlignment(Pos.CENTER_LEFT);

            FlowPane slotPane = new FlowPane(12, 12);
            for (Jadwal j : slots) {
                int sisa = sisaKursi(j);
                boolean penuh = sisa <= 0;

                Label lblJam = Ui.label(j.getJamTayang().toString(), "section-title");
                Label lblSisa = Ui.label(penuh ? "Penuh" : sisa + " kursi tersisa",
                        penuh ? "danger-text" : (sisa <= 8 ? "gold" : "caption"));
                VBox content = new VBox(2, lblJam, lblSisa);
                content.setAlignment(Pos.CENTER);

                ToggleButton slotBtn = new ToggleButton();
                slotBtn.setGraphic(content);
                slotBtn.getStyleClass().add("time-slot");
                slotBtn.setToggleGroup(timeGroup);
                slotBtn.setDisable(penuh);
                slotBtn.setSelected(j == preselect);
                slotBtn.setOnAction(e -> {
                    slotBtn.setSelected(true);
                    selectJadwal(j);
                });
                slotPane.getChildren().add(slotBtn);
            }

            VBox groupCard = new VBox(12, headerRow, new Separator(), slotPane);
            groupCard.getStyleClass().add("card");
            studioGroupsBox.getChildren().add(groupCard);
        }

        selectJadwal(preselect);
    }

    private int sisaKursi(Jadwal j) {
        int booked = bookedCounts.getOrDefault(j.getId(), 0);
        return Math.max(0, TransaksiService.KAPASITAS_STUDIO - booked);
    }

    private void selectJadwal(Jadwal j) {
        if (j == null) {
            booking.jadwal = null;
            booking.kursi.clear();
            lblSelectedSchedule.setText("Semua kursi pada tanggal ini sudah terisi penuh.");
            btnPilihKursi.setDisable(true);
            return;
        }
        if (booking.jadwal == null || booking.jadwal.getId() != j.getId()) {
            booking.kursi.clear();
        }
        booking.jadwal = j;
        int sisa = sisaKursi(j);
        lblSelectedSchedule.setText(j.getStudio() + "  •  " + FormatUtil.tanggal(j.getTanggal())
                + " pukul " + j.getJamTayang() + "  (" + sisa + "/" + TransaksiService.KAPASITAS_STUDIO + " kursi tersedia)");
        btnPilihKursi.setDisable(false);
    }

    @FXML
    private void handleKembali() {
        shell.showBeranda();
    }

    @FXML
    private void handleLanjutKursi() {
        if (booking.jadwal == null) {
            Ui.info("Pilih jam tayang terlebih dahulu.");
            return;
        }
        shell.showKursi();
    }
}
