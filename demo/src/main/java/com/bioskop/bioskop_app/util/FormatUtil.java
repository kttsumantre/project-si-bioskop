package com.bioskop.bioskop_app.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class FormatUtil {
    private static final Locale ID = new Locale("id", "ID");
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", ID);
    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("d MMM yyyy HH:mm", ID);
    private FormatUtil() { }

    public static String rupiah(long amount) { return "Rp " + NumberFormat.getIntegerInstance(ID).format(amount); }
    public static String tanggal(LocalDate d) { return TANGGAL.format(d); }
    public static String waktu(LocalDateTime d) { return WAKTU.format(d); }
}
