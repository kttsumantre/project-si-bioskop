-- Bioskop XXI Pro v3 (MySQL 8 / MariaDB 10.4+)
-- PERHATIAN: skrip ini menghapus lalu membuat ulang database bioskop_db.
DROP DATABASE IF EXISTS bioskop_db;
CREATE DATABASE bioskop_db CHARACTER SET utf8mb4;
USE bioskop_db;

CREATE TABLE users (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(200) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    role ENUM('admin','customer') NOT NULL DEFAULT 'customer'
) ENGINE=InnoDB;

CREATE TABLE film (
    id_film INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL UNIQUE,
    genre VARCHAR(50) NOT NULL,
    duration INT NOT NULL,
    price BIGINT NOT NULL,
    rating ENUM('SU','13+','17+') NOT NULL DEFAULT 'SU',
    status ENUM('Now Showing','Coming Soon','Tidak Tayang') NOT NULL DEFAULT 'Now Showing',
    sinopsis TEXT
) ENGINE=InnoDB;

CREATE TABLE jadwal (
    id_jadwal INT AUTO_INCREMENT PRIMARY KEY,
    id_film INT NOT NULL,
    studio VARCHAR(30) NOT NULL,
    tanggal DATE NOT NULL,
    jam_tayang TIME NOT NULL,
    UNIQUE KEY uk_studio_waktu (studio, tanggal, jam_tayang),
    FOREIGN KEY (id_film) REFERENCES film(id_film)
) ENGINE=InnoDB;

CREATE TABLE transaksi (
    id_transaksi INT AUTO_INCREMENT PRIMARY KEY,
    kode_booking CHAR(10) NOT NULL UNIQUE,
    id_user INT NOT NULL,
    id_jadwal INT NOT NULL,
    kursi VARCHAR(255) NOT NULL,
    jumlah_tiket INT NOT NULL,
    subtotal BIGINT NOT NULL,
    diskon BIGINT NOT NULL DEFAULT 0,
    total_harga BIGINT NOT NULL,
    kode_promo VARCHAR(20),
    metode_bayar VARCHAR(30) NOT NULL,
    status ENUM('LUNAS','MENUNGGU','BATAL') NOT NULL,
    waktu_transaksi TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_user) REFERENCES users(id_user),
    FOREIGN KEY (id_jadwal) REFERENCES jadwal(id_jadwal)
) ENGINE=InnoDB;

-- Kunci kursi: satu kursi hanya bisa dimiliki satu transaksi per jadwal
CREATE TABLE kursi_terpesan (
    id_jadwal INT NOT NULL,
    nomor_kursi VARCHAR(4) NOT NULL,
    id_transaksi INT NOT NULL,
    PRIMARY KEY (id_jadwal, nomor_kursi),
    FOREIGN KEY (id_jadwal) REFERENCES jadwal(id_jadwal),
    FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Akun contoh: admin / admin123, budi / budi123
INSERT INTO users (username, password_hash, nama_lengkap, role) VALUES
('admin', 'pbkdf2$120000$49R3JjRcbSRe3yjPGgx7BQ==$U6vFq8tgiBxO+LDHk8WZYSezDI6e3Nfy8/DV/xGrJms=', 'Administrator Bioskop', 'admin'),
('budi', 'pbkdf2$120000$lFrFlXgAkn/uF+7RYDsGXQ==$flDmhD2lGCEZzsh02w4Z5mODBpU8hXx0TyWnaDanYTA=', 'Budi Santoso', 'customer');

INSERT INTO film (title, genre, duration, price, rating, status, sinopsis) VALUES
('Agak Laen','Comedy',119,45000,'13+','Now Showing','Empat sahabat penjaga rumah hantu harus menutupi kejadian tak terduga agar bisnis mereka tetap ramai.'),
('Dune: Part Two','Sci-Fi',166,60000,'13+','Now Showing','Paul Atreides bersatu dengan suku Fremen dalam perjalanan balas dendam dan takdir di planet Arrakis.'),
('Pengabdi Setan 2','Horror',119,50000,'17+','Now Showing','Keluarga Rini pindah ke rumah susun demi keamanan, namun teror baru justru menanti mereka.'),
('Inside Out 2','Animation',96,40000,'SU','Now Showing','Emosi baru muncul di kepala Riley saat ia memasuki masa remaja yang penuh tantangan.');

-- Jadwal contoh untuk 7 hari ke depan
INSERT INTO jadwal (id_film, studio, tanggal, jam_tayang)
SELECT s.id_film, s.studio, DATE_ADD(CURDATE(), INTERVAL d.n DAY), s.jam
FROM (SELECT 1 id_film,'Studio 1' studio,'13:00' jam UNION ALL SELECT 1,'Studio 2','16:30'
      UNION ALL SELECT 1,'Studio 2','21:30' UNION ALL SELECT 2,'Studio 1 (IMAX)','15:00'
      UNION ALL SELECT 2,'Studio 1 (IMAX)','19:00' UNION ALL SELECT 3,'Studio 3','18:45'
      UNION ALL SELECT 3,'Studio 3','21:15' UNION ALL SELECT 4,'Studio 2','11:00'
      UNION ALL SELECT 4,'Premiere','14:00') s
CROSS JOIN (SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3
            UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6) d;
