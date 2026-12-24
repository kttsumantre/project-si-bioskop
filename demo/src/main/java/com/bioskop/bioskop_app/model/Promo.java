package com.bioskop.bioskop_app.model;

import java.util.Arrays;
import java.util.Optional;

public enum Promo {
    DISKON20(20), MEMBER10(10);

    private final int persen;
    Promo(int persen) { this.persen = persen; }
    public int getPersen() { return persen; }
    public long potongan(long subtotal) { return subtotal * persen / 100; }
    public static Optional<Promo> cari(String kode) {
        return Arrays.stream(values()).filter(p -> p.name().equalsIgnoreCase(kode.trim())).findFirst();
    }
}
