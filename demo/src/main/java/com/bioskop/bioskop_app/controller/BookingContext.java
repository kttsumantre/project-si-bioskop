package com.bioskop.bioskop_app.controller;

import com.bioskop.bioskop_app.model.Film;
import com.bioskop.bioskop_app.model.Jadwal;
import com.bioskop.bioskop_app.model.Promo;

import java.util.Set;
import java.util.TreeSet;

/** Data pemesanan yang dibawa antar langkah Cinema XXI workflow. */
class BookingContext {
    final Film film;
    Jadwal jadwal;
    final Set<String> kursi = new TreeSet<>();
    Promo promo;

    BookingContext(Film film) {
        this.film = film;
    }

    BookingContext(Film film, Promo defaultPromo) {
        this.film = film;
        this.promo = defaultPromo;
    }

    long subtotal() { return film.getPrice() * kursi.size(); }
    long diskon() { return promo == null ? 0 : promo.potongan(subtotal()); }
    long total() { return subtotal() - diskon(); }
}
