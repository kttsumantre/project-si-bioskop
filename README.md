# Bioskop XXI Pro 3.0

1. Jalankan MySQL, lalu impor `bioskop_db.sql` (PERINGATAN: database lama `bioskop_db` dihapus).
2. Sesuaikan `demo/src/main/resources/db.properties` jika user/password MySQL bukan root tanpa password.
3. `cd demo` lalu `mvn clean javafx:run` (JDK 17 ke atas).

Akun contoh: `admin` / `admin123`, `budi` / `budi123`.
Jadwal contoh berlaku 7 hari sejak SQL diimpor; setelah itu tambahkan lewat menu admin.
