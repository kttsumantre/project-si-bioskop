# Cinema XXI Pro 3.0

Aplikasi desktop pemesanan tiket dan manajemen operasional bioskop berbasis **JavaFX 22** dan **MySQL**, dirancang dengan tampilan editorial modern dan alur kerja (*workflow*) pemesanan tiket seperti situs resmi **Cinema XXI (21cineplex / m.tix)**.

---

## Ringkasan Aplikasi

Cinema XXI Pro memisahkan pengalaman pengguna ke dalam dua portal utama sesuai peran akun di database:

### 1. Portal Pelanggan (`customer`)
Dirancang dengan navigasi atas bergaya web Cinema XXI dan alur pemesanan 4 langkah:
- **Sedang Tayang & Akan Tayang**: Banner spotlight widescreen dengan rotasi otomatis, katalog poster film 2:3, pencarian real-time, filter genre, filter rating usia (`SU`, `13+`, `17+`), pengurutan harga/durasi, serta badge kelas studio (`REGULAR 2D`, `IMAX`, `THE PREMIERE`).
- **Promo & Voucher**: Daftar promo aktif yang dapat disalin atau langsung dipasang untuk transaksi berikutnya.
- **Alur Pemesanan 4 Tahap**:
  1. **Detail Film & Pilih Jadwal** — Sinopsis lengkap, strip kartu tanggal horizontal, serta jadwal tayang yang dikelompokkan per studio lengkap dengan jumlah sisa kursi secara *real-time*.
  2. **Pilih Kursi Studio** — Denah kursi interaktif baris `A`–`E` (kapasitas 40 kursi, maksimal 8 kursi per transaksi) dengan status tersedia, pilihan Anda, dan terpesan yang terkunci secara atomik di database.
  3. **Pembayaran** — Timer batas waktu pemesanan 10 menit, penerapan kode promo, dan pilihan metode pembayaran (`QRIS`, `E-Wallet`, `Transfer Bank`, atau `Bayar di Kasir`).
  4. **E-Tiket Digital** — Boarding pass bergaya Cinema XXI dengan **QR Code** deterministik, kode booking unik (`TIX-XXXXXX`), status pembayaran, dan ekspor struk `.txt`.
- **Tiket Saya**: Ringkasan statistik pesanan pribadi, filter status (`LUNAS`, `MENUNGGU`, `BATAL`), dan kartu riwayat E-Tiket yang dapat dibuka kembali kapan saja.

### 2. Portal Backoffice Admin (`admin`)
Dirancang sebagai panel operasional bioskop dengan sidebar navigasi:
- **Dashboard Ringkasan**: KPI pendapatan lunas, tiket terjual, film aktif, antrean verifikasi kasir, grafik bar performa pendapatan per film, distribusi status & metode pembayaran, serta 10 transaksi terbaru.
- **Manajemen Film**: Tambah, ubah, hapus, dan filter film lengkap dengan thumbnail poster di tabel serta fitur **Pilih Poster...** (PNG/JPG) untuk memasang gambar poster kustom pada film baru.
- **Jadwal Tayang**: Penjadwalan studio dengan deteksi otomatis bentrok waktu (termasuk jeda pembersihan studio 15 menit), preset jam tayang cepat, filter studio, dan pemantauan okupansi kursi real-time.
- **Data Transaksi**: Pencarian dan filter transaksi, verifikasi pelunasan pesanan `Bayar di Kasir` (`MENUNGGU` → `LUNAS`), serta pembatalan pesanan yang otomatis melepas kursi terpesan di database.

---

## Prasyarat

- **JDK 17** atau lebih baru
- **Apache Maven 3.8+**
- **MySQL 8.0+** atau **MariaDB 10.4+** (misalnya melalui XAMPP / MySQL Server)

---

## Cara Instalasi & Menjalankan

1. **Jalankan layanan MySQL** dan impor skrip database `bioskop_db.sql`:
   ```sql
   SOURCE bioskop_db.sql;
   ```
   > **Perhatian:** Skrip `bioskop_db.sql` akan menghapus database `bioskop_db` lama (jika ada) lalu membuat ulang tabel dan data awal beserta jadwal contoh untuk 7 hari ke depan.

2. **Sesuaikan konfigurasi database** pada file `demo/src/main/resources/db.properties` jika username/password MySQL Anda bukan `root` tanpa password:
   ```properties
   db.url=jdbc:mysql://localhost:3306/bioskop_db?connectTimeout=3000&useSSL=false&allowPublicKeyRetrieval=true
   db.user=root
   db.password=
   ```

3. **Jalankan aplikasi** melalui Maven:
   ```powershell
   cd demo
   mvn clean javafx:run
   ```

---

## Akun Demo

Gunakan akun bawaan dari `bioskop_db.sql` berikut pada halaman **Masuk** (atau buat akun pelanggan baru melalui tab **Buat Akun**):

| Peran | Username | Password | Hak Akses |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin` | `admin123` | Dashboard Ringkasan, Manajemen Film, Jadwal Tayang, Verifikasi Transaksi |
| **Pelanggan** | `budi` | `budi123` | Katalog Film, Pemesanan Tiket, Promo, E-Tiket & Riwayat |

---

## Kode Promo Aktif

Pelanggan dapat memasukkan kode promo berikut di halaman **Promo** atau langsung pada langkah **Pembayaran**:

| Kode Promo | Potongan | Keterangan |
| :--- | :--- | :--- |
| `DISKON20` | **20%** | Potongan spesial untuk semua studio & metode pembayaran |
| `MEMBER10` | **10%** | Diskon member Cinema XXI tanpa minimal pembelian |

---

## Struktur Proyek

```text
bioskop-app-pro/
├── bioskop_db.sql                         # Skema & data awal MySQL (users, film, jadwal, transaksi, kursi_terpesan)
├── README.md                              # Dokumentasi aplikasi
└── demo/
    ├── pom.xml                            # Konfigurasi Maven & JavaFX 22
    └── src/main/
        ├── java/com/bioskop/bioskop_app/
        │   ├── MainApp.java               # Entry point aplikasi
        │   ├── controller/                # Controller Login, Admin, Customer, dan helper UI
        │   ├── model/                     # Entitas Film, Jadwal, Transaksi, Promo, User
        │   ├── service/                   # Logika bisnis & transaksi atomik database
        │   └── util/                      # Koneksi DB, PBKDF2 hash, Navigator, PosterStore, FormatUtil
        └── resources/
            ├── db.properties              # Konfigurasi koneksi MySQL
            └── com/bioskop/bioskop_app/
                ├── theme.css              # Design system Cinema XXI
                ├── *.fxml                 # Layout Login, Admin, dan Customer
                └── images/                # Logo, latar auditorium, dan poster film
```

---

## Catatan Tambahan

- **Jadwal Tayang Contoh**: Data jadwal pada `bioskop_db.sql` berlaku selama **7 hari sejak tanggal impor**. Setelah melewati rentang tersebut, admin dapat menambahkan jadwal baru melalui menu **Jadwal Tayang**.
- **Poster Kustom**: Poster bawaan untuk seluruh film awal sudah tersedia di `images/posters/`. Jika admin menambahkan film baru dan memilih gambar lewat tombol **Pilih Poster...**, gambar disimpan otomatis di `~/.bioskop-xxi/posters/` dan langsung tampil di seluruh halaman tanpa mengubah skema database.
- **Keamanan Password**: Seluruh password akun disimpan dalam bentuk hash **PBKDF2WithHmacSHA256** dengan salt acak (tidak pernah disimpan dalam teks biasa).

## Tampilan
<img width="1920" height="1080" alt="Screenshot 2026-12-25 194853" src="https://github.com/user-attachments/assets/8e1fcf5c-c714-4931-9215-db390bc6036b" />
<img width="1920" height="1080" alt="Screenshot 2026-12-25 194908" src="https://github.com/user-attachments/assets/2967c3d5-2fdc-4b2e-a815-6e9d409351a9" />
<img width="1920" height="1080" alt="Screenshot 2026-12-25 194928" src="https://github.com/user-attachments/assets/a1839122-5116-4531-a0ca-f8ea5bf03584" />
<img width="1920" height="1080" alt="Screenshot 2026-12-25 194947" src="https://github.com/user-attachments/assets/4757daad-8b3c-4d91-856e-af2690e1b5c9" />
<img width="1920" height="1080" alt="Screenshot 2026-12-25 194839" src="https://github.com/user-attachments/assets/0ee41f51-4bbc-4e2f-b6dd-3f036c3caef6" />
