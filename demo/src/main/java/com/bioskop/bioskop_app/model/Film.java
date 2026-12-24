package com.bioskop.bioskop_app.model;

public class Film extends Entity {
    public static final String TAYANG = "Now Showing";
    private final String title, genre, rating, status, sinopsis;
    private final int duration;
    private final long price;

    public Film(int id, String title, String genre, int duration, long price,
                String rating, String status, String sinopsis) {
        super(id);
        this.title = title;
        this.genre = genre;
        this.duration = duration;
        this.price = price;
        this.rating = rating;
        this.status = status;
        this.sinopsis = sinopsis == null ? "" : sinopsis;
    }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public int getDuration() { return duration; }
    public long getPrice() { return price; }
    public String getRating() { return rating; }
    public String getStatus() { return status; }
    public String getSinopsis() { return sinopsis; }
    @Override public String getInfo() { return genre + "  |  " + rating + "  |  " + duration + " menit"; }
    @Override public String toString() { return title; }
}
