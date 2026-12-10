-- ---------------------------------------------------------------------------
-- Database  : db_toko_anyap
-- Proyek    : Sistem Pencatatan dan Rekap Keuangan Toko Sembako Anyap
-- Kelompok  : DJR (PBO)
-- Format    : MySQL / MariaDB (cocok untuk XAMPP + phpMyAdmin)
--
-- Cara impor di phpMyAdmin:
--   1. Jalankan Apache dan MySQL di XAMPP, buka http://localhost/phpmyadmin
--   2. Klik tab "Impor" (Import), pilih file ini, lalu klik "Kirim" (Go)
--   Database dan tabel dibuat otomatis, jadi tidak perlu membuat database dulu.
--
-- Isi database: 3 tabel (user.id_user = PK, dipakai sebagai FK di transaksi dan pengeluaran)
--   user        -> akun login (Pemilik Toko)
--   transaksi   -> uang masuk dari pelanggan (class Transaksi / turunannya Pemasukan)
--   pengeluaran -> uang keluar untuk keperluan toko atau pribadi (class Pengeluaran, berdiri sendiri)
--   (tidak ada tabel rekap_keuangan) -> class RekapKeuangan: DIHITUNG dari transaksi + pengeluaran,
--                            tidak disimpan sebagai data sendiri supaya angkanya selalu cocok.
--                            laba/rugi = pemasukan - pengeluaran TOKO (pribadi di luar laba rugi).
--
-- Format ID : dua kolom. "ID" memuat jenis dan tanggal (yyMMdd), "nomor" = urutan pada hari itu (1, 2, 3, ...).
--             TRX-yyMMdd (transaksi), PGT-yyMMdd (pengeluaran toko), PGP-yyMMdd (pengeluaran pribadi).
--             Nomor pengeluaran satu urutan per hari (toko dan pribadi digabung). Pasangan (ID, nomor) tidak pernah kembar.
--             Contoh: id PGP-261205 + nomor 2 = pengeluaran ke-2 pada 5 Desember 2026, jenis pribadi.
--
-- CATATAN: strukturnya berubah dari versi sebelumnya (ID + nomor, kolom keterangan di transaksi). Impor ulang
--          akan menghapus data lama dan mengisi data contoh yang baru. Ingin menyimpan data lama? Jalankan
--          database/migrasi_id_nomor.sql (bukan file ini).
-- ---------------------------------------------------------------------------

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
SET time_zone = "+07:00";
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS `db_toko_anyap`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `db_toko_anyap`;

-- Hapus objek lama supaya file ini aman diimpor ulang
DROP VIEW  IF EXISTS `rekap_keuangan`;  -- sisa versi lama; sekarang tidak ada tabel/view rekap
DROP VIEW  IF EXISTS `laba_rugi_harian`;
DROP TABLE IF EXISTS `pengeluaran`;
DROP TABLE IF EXISTS `transaksi`;
DROP TABLE IF EXISTS `user`;

-- ---------------------------------------------------------------------------
-- Tabel user
-- password_hash = hash PBKDF2 dari class Sandi (Java), bukan teks polos
-- ---------------------------------------------------------------------------
CREATE TABLE `user` (
  `id_user`       int          NOT NULL AUTO_INCREMENT,
  `username`      varchar(20)  NOT NULL COMMENT 'nama untuk login (unik)',
  `nama`          varchar(60)  NOT NULL,
  `password_hash` varchar(255) NOT NULL COMMENT 'hash PBKDF2 (class Sandi di Java)',
  PRIMARY KEY (`id_user`),
  UNIQUE KEY `uq_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ---------------------------------------------------------------------------
-- Tabel transaksi  (Pemasukan = Transaksi: uang yang DITERIMA dari pelanggan, tunai)
-- ---------------------------------------------------------------------------
CREATE TABLE `transaksi` (
  `id_transaksi`      varchar(20)   NOT NULL COMMENT 'TRX-yyMMdd (sama untuk satu hari)',
  `nomor`             int           NOT NULL COMMENT 'urutan transaksi pada hari itu: 1, 2, 3, ...',
  `id_user`           int           NOT NULL,
  `tanggal`           date          NOT NULL,
  `waktu`             time          NOT NULL,
  `metode_pembayaran` varchar(20)   NOT NULL DEFAULT 'Tunai',
  `nominal`           decimal(12,0) NOT NULL,
  `keterangan`        varchar(80)   NOT NULL DEFAULT '',
  PRIMARY KEY (`id_transaksi`, `nomor`),
  UNIQUE KEY `uq_transaksi_tanggal_nomor` (`tanggal`, `nomor`),
  KEY `idx_transaksi_tanggal` (`tanggal`),
  KEY `idx_transaksi_user` (`id_user`),
  CONSTRAINT `fk_transaksi_user` FOREIGN KEY (`id_user`) REFERENCES `user` (`id_user`)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT `ck_transaksi_nominal` CHECK (`nominal` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ---------------------------------------------------------------------------
-- Tabel pengeluaran  (uang keluar untuk keperluan toko / pribadi; berdiri sendiri)
-- ---------------------------------------------------------------------------
CREATE TABLE `pengeluaran` (
  `id_pengeluaran` varchar(20)   NOT NULL COMMENT 'PGT-yyMMdd (toko) / PGP-yyMMdd (pribadi)',
  `nomor`          int           NOT NULL COMMENT 'urutan pengeluaran pada hari itu (toko + pribadi satu urutan)',
  `id_user`        int           NOT NULL,
  `tanggal`        date          NOT NULL,
  `nominal`        decimal(12,0) NOT NULL,
  `keterangan`     varchar(80)   NOT NULL,
  `jenis`          enum('TOKO','PRIBADI') NOT NULL COMMENT 'keperluan toko atau keperluan pribadi',
  `dibuat`         timestamp(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT 'urutan pencatatan',
  PRIMARY KEY (`id_pengeluaran`, `nomor`),
  UNIQUE KEY `uq_pengeluaran_tanggal_nomor` (`tanggal`, `nomor`),
  KEY `idx_pengeluaran_tanggal` (`tanggal`),
  KEY `idx_pengeluaran_user` (`id_user`),
  KEY `idx_pengeluaran_jenis` (`jenis`),
  CONSTRAINT `fk_pengeluaran_user` FOREIGN KEY (`id_user`) REFERENCES `user` (`id_user`)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT `ck_pengeluaran_nominal` CHECK (`nominal` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ---------------------------------------------------------------------------
-- Data user.  Akun demo: username = anyap, password = anyap123
-- ---------------------------------------------------------------------------
INSERT INTO `user` (`id_user`, `username`, `nama`, `password_hash`) VALUES
(1, 'anyap', 'Anyap', 'pbkdf2$120000$//ayvq0vjz1SqZMLh6FxEA==$9iVl9PWU6Y1ceLXefGuL+EsAX/gQgVLyYE05w5dT2tc=');

-- ---------------------------------------------------------------------------
-- Data contoh transaksi (4 Desember 2026): lihat lewat Rekap Harian, pilih tanggal itu
-- ---------------------------------------------------------------------------
INSERT INTO `transaksi` (`id_transaksi`, `nomor`, `id_user`, `tanggal`, `waktu`, `metode_pembayaran`, `nominal`, `keterangan`) VALUES
('TRX-261204', 1, 1, '2026-12-04', '08:10:00', 'Tunai',  50000, 'Pesanan brownies Bu Sari'),
('TRX-261204', 2, 1, '2026-12-04', '09:10:00', 'Tunai', 100000, 'Kue ulang tahun'),
('TRX-261204', 3, 1, '2026-12-04', '10:10:00', 'Tunai',  20000, 'Roti tawar'),
('TRX-261204', 4, 1, '2026-12-04', '11:10:00', 'Tunai', 200000, 'Pesanan Pak Budi'),
('TRX-261204', 5, 1, '2026-12-04', '12:10:00', 'Tunai',  75000, 'Penjualan siang');

-- ---------------------------------------------------------------------------
-- Data contoh pengeluaran (4 Desember 2026): 2 keperluan toko, 1 keperluan pribadi
-- ---------------------------------------------------------------------------
INSERT INTO `pengeluaran` (`id_pengeluaran`, `nomor`, `id_user`, `tanggal`, `nominal`, `keterangan`, `jenis`, `dibuat`) VALUES
('PGT-261204', 1, 1, '2026-12-04',  25000, 'Beli plastik kresek', 'TOKO',    '2026-12-04 09:00:00.001'),
('PGP-261204', 2, 1, '2026-12-04',  15000, 'Beli kopi',           'PRIBADI', '2026-12-04 09:00:00.002'),
('PGT-261204', 3, 1, '2026-12-04', 150000, 'Bayar listrik toko',  'TOKO',    '2026-12-04 09:00:00.003');

SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------------
-- Contoh query yang dipakai aplikasi
-- ---------------------------------------------------------------------------
--   Login (cari akun, lalu password dicek di Java oleh Sandi.cocok):
--     SELECT * FROM user WHERE username = 'anyap';
--   Rekap/laba rugi satu hari (TIDAK ada tabel rekap_keuangan; dihitung dari transaksi + pengeluaran):
--     SELECT
--       (SELECT COALESCE(SUM(nominal),0) FROM transaksi WHERE tanggal='2026-12-04') AS total_pemasukan,
--       (SELECT COALESCE(SUM(nominal),0) FROM pengeluaran WHERE tanggal='2026-12-04' AND jenis='TOKO') AS pengeluaran_toko,
--       (SELECT COALESCE(SUM(nominal),0) FROM pengeluaran WHERE tanggal='2026-12-04' AND jenis='PRIBADI') AS pengeluaran_pribadi;
--     laba_rugi = total_pemasukan - pengeluaran_toko
--   Daftar transaksi satu hari:
--     SELECT id_transaksi, nomor, waktu, keterangan, nominal FROM transaksi WHERE tanggal = '2026-12-04' ORDER BY nomor;
-- ---------------------------------------------------------------------------
