package com.bioskop.bioskop_app.util;

import javafx.scene.image.Image;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Mengelola pemuatan & penyimpanan gambar poster film serta aset visual bioskop. */
public final class PosterStore {
    private static final String IMG_BASE = "/com/bioskop/bioskop_app/images/";
    private static final Path CUSTOM_DIR = Path.of(System.getProperty("user.home"), ".bioskop-xxi", "posters");
    private static final Map<String, Image> CACHE = new ConcurrentHashMap<>();

    private static final Map<String, String> KEYWORD_POSTERS = Map.of(
            "agak laen", "agak-laen.jpg",
            "dune", "dune-part-two.jpg",
            "pengabdi setan", "pengabdi-setan-2.jpg",
            "inside out", "inside-out-2.jpg",
            "interstellar", "interstellar.jpg",
            "badarawuhi", "badarawuhi.jpg"
    );

    private PosterStore() { }

    public static String slug(String title) {
        if (title == null) return "";
        return title.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }

    /** Memuat foto auditorium bioskop untuk halaman Login & latar hero. */
    public static Image cinemaBackdrop() {
        return loadResource(IMG_BASE + "cinema-backdrop.jpg");
    }

    /** Memuat logo ikon aplikasi XXI. */
    public static Image appLogo() {
        return loadResource(IMG_BASE + "logo.png");
    }

    /** Mencari gambar poster untuk judul film (cek unggahan lokal admin dulu, lalu aset bawaan). */
    public static Image posterFor(String title) {
        if (title == null || title.isBlank()) return null;
        String slug = slug(title);

        // 1. Cek poster kustom hasil unggahan admin di ~/.bioskop-xxi/posters/
        for (String ext : new String[]{".png", ".jpg", ".jpeg"}) {
            Path p = CUSTOM_DIR.resolve(slug + ext);
            if (Files.isRegularFile(p)) {
                String key = "file:" + p.toAbsolutePath() + ":" + p.toFile().lastModified();
                return CACHE.computeIfAbsent(key, k -> new Image(p.toUri().toString(), false));
            }
        }

        // 2. Cek file bawaan berdasarkan slug persis
        for (String ext : new String[]{".jpg", ".png"}) {
            Image exact = loadResource(IMG_BASE + "posters/" + slug + ext);
            if (exact != null) return exact;
        }

        // 3. Cocokkan kata kunci judul film
        String lower = title.toLowerCase(Locale.ROOT);
        for (Map.Entry<String, String> entry : KEYWORD_POSTERS.entrySet()) {
            if (lower.contains(entry.getKey())) {
                Image img = loadResource(IMG_BASE + "posters/" + entry.getValue());
                if (img != null) return img;
            }
        }
        return null;
    }

    /** Menyimpan gambar poster kustom yang dipilih admin untuk film tertentu. */
    public static void saveCustomPoster(String title, File sourceFile) throws IOException {
        if (title == null || title.isBlank() || sourceFile == null) return;
        Files.createDirectories(CUSTOM_DIR);
        String slug = slug(title);
        String name = sourceFile.getName().toLowerCase(Locale.ROOT);
        String ext = name.endsWith(".jpg") ? ".jpg" : name.endsWith(".jpeg") ? ".jpeg" : ".png";

        for (String oldExt : new String[]{".png", ".jpg", ".jpeg"}) {
            Files.deleteIfExists(CUSTOM_DIR.resolve(slug + oldExt));
        }
        Path dest = CUSTOM_DIR.resolve(slug + ext);
        Files.copy(sourceFile.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
        CACHE.keySet().removeIf(k -> k.contains(slug));
    }

    private static Image loadResource(String path) {
        return CACHE.computeIfAbsent("res:" + path, k -> {
            try (InputStream is = PosterStore.class.getResourceAsStream(path)) {
                return is == null ? null : new Image(is);
            } catch (IOException e) {
                return null;
            }
        });
    }
}
