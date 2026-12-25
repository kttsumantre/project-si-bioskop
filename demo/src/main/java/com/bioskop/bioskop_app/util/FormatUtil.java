package com.bioskop.bioskop_app.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class FormatUtil {
    private static final Locale ID = new Locale("id", "ID");
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", ID);
    private static final DateTimeFormatter TANGGAL_PENUH = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", ID);
    private static final DateTimeFormatter HARI_SINGKAT = DateTimeFormatter.ofPattern("EEE", ID);
    private static final DateTimeFormatter BULAN_SINGKAT = DateTimeFormatter.ofPattern("MMM", ID);
    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("d MMM yyyy HH:mm", ID);

    private FormatUtil() { }

    public static String rupiah(long amount) {
        return "Rp " + NumberFormat.getIntegerInstance(ID).format(amount);
    }

    public static String tanggal(LocalDate d) {
        return TANGGAL.format(d);
    }

    public static String tanggalPenuh(LocalDate d) {
        return TANGGAL_PENUH.format(d);
    }

    public static String hariSingkat(LocalDate d) {
        if (d.equals(LocalDate.now())) return "HARI INI";
        if (d.equals(LocalDate.now().plusDays(1))) return "BESOK";
        return HARI_SINGKAT.format(d).toUpperCase(ID);
    }

    public static String bulanSingkat(LocalDate d) {
        return BULAN_SINGKAT.format(d).toUpperCase(ID);
    }

    public static String waktu(LocalDateTime d) {
        return WAKTU.format(d);
    }

    public static String durasi(int menit) {
        int jam = menit / 60;
        int sisa = menit % 60;
        if (jam == 0) return sisa + " menit";
        return jam + "j " + sisa + "m (" + menit + " mnt)";
    }
}
