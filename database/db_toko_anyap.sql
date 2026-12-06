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
-- Isi database: 3 tabel + 1 view
--   user        -> akun login (Pemilik Toko)
--   transaksi   -> uang masuk dari pelanggan (class Transaksi / turunannya Pemasukan)
--   pengeluaran -> uang keluar untuk keperluan toko atau pribadi (class Pengeluaran, berdiri sendiri)
--   rekap_keuangan (VIEW) -> class RekapKeuangan: DIHITUNG dari transaksi + pengeluaran,
--                            tidak disimpan sebagai data sendiri supaya angkanya selalu cocok.
--                            laba/rugi = pemasukan - pengeluaran TOKO (pribadi di luar laba rugi).
--
-- Format ID : TRX-yyyyMMdd-nnn (transaksi), PGT-yyyyMMdd-nnn (pengeluaran toko),
--             PGP-yyyyMMdd-nnn (pengeluaran pribadi). Nomor urut nnn mulai 001 tiap hari,
--             dihitung terpisah per jenis. Contoh: PGP-20261205-001 = pengeluaran pribadi pertama 5 Desember 2026
--
-- CATATAN: strukturnya berubah dari versi sebelumnya (kolom jenis, view baru). Impor ulang
--          akan menghapus data lama dan mengisi data contoh yang baru.
-- ---------------------------------------------------------------------------

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
SET time_zone = "+07:00";
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS `db_toko_anyap`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `db_toko_anyap`;

-- Hapus objek lama supaya file ini aman diimpor ulang
DROP VIEW  IF EXISTS `rekap_keuangan`;
DROP VIEW  IF EXISTS `laba_rugi_harian`;
DROP TABLE IF EXISTS `pengeluaran`;
DROP TABLE IF EXISTS `transaksi`;
DROP TABLE IF EXISTS `user`;

-- ---------------------------------------------------------------------------
-- Tabel user
-- password_hash = hash PBKDF2 dari class Sandi (Java), bukan teks polos
-- ---------------------------------------------------------------------------
CREATE TABLE `user` (
  `username`      varchar(20)  NOT NULL,
  `nama`          varchar(60)  NOT NULL,
  `password_hash` varchar(255) NOT NULL COMMENT 'hash PBKDF2 (class Sandi di Java)',
  PRIMARY KEY (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ---------------------------------------------------------------------------
-- Tabel transaksi  (Pemasukan = Transaksi: uang yang DITERIMA dari pelanggan, tunai)
-- ---------------------------------------------------------------------------
CREATE TABLE `transaksi` (
  `id_transaksi`      varchar(20)   NOT NULL COMMENT 'TRX-yyyyMMdd-nnn',
  `username`          varchar(20)   NOT NULL,
  `tanggal`           date          NOT NULL,
  `waktu`             time          NOT NULL,
  `metode_pembayaran` varchar(20)   NOT NULL DEFAULT 'Tunai',
  `nominal`           decimal(12,0) NOT NULL,
  PRIMARY KEY (`id_transaksi`),
  KEY `idx_transaksi_tanggal` (`tanggal`),
  KEY `idx_transaksi_user` (`username`),
  CONSTRAINT `fk_transaksi_user` FOREIGN KEY (`username`) REFERENCES `user` (`username`)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT `ck_transaksi_nominal` CHECK (`nominal` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ---------------------------------------------------------------------------
-- Tabel pengeluaran  (uang keluar untuk keperluan toko / pribadi; berdiri sendiri)
-- ---------------------------------------------------------------------------
CREATE TABLE `pengeluaran` (
  `id_pengeluaran` varchar(20)   NOT NULL COMMENT 'PGT-yyyyMMdd-nnn (toko) / PGP-yyyyMMdd-nnn (pribadi)',
  `username`       varchar(20)   NOT NULL,
  `tanggal`        date          NOT NULL,
  `nominal`        decimal(12,0) NOT NULL,
  `keterangan`     varchar(80)   NOT NULL,
  `jenis`          enum('TOKO','PRIBADI') NOT NULL COMMENT 'keperluan toko atau keperluan pribadi',
  `dibuat`         timestamp(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT 'urutan pencatatan',
  PRIMARY KEY (`id_pengeluaran`),
  KEY `idx_pengeluaran_tanggal` (`tanggal`),
  KEY `idx_pengeluaran_user` (`username`),
  KEY `idx_pengeluaran_jenis` (`jenis`),
  CONSTRAINT `fk_pengeluaran_user` FOREIGN KEY (`username`) REFERENCES `user` (`username`)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT `ck_pengeluaran_nominal` CHECK (`nominal` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ---------------------------------------------------------------------------
-- Data user.  Akun demo: username = anyap, password = anyap123
-- ---------------------------------------------------------------------------
INSERT INTO `user` (`username`, `nama`, `password_hash`) VALUES
('anyap', 'Anyap', 'pbkdf2$120000$//ayvq0vjz1SqZMLh6FxEA==$9iVl9PWU6Y1ceLXefGuL+EsAX/gQgVLyYE05w5dT2tc=');

-- ---------------------------------------------------------------------------
-- Data contoh transaksi (4 Desember 2026): lihat lewat Rekap Harian, pilih tanggal itu
-- ---------------------------------------------------------------------------
INSERT INTO `transaksi` (`id_transaksi`, `username`, `tanggal`, `waktu`, `metode_pembayaran`, `nominal`) VALUES
('TRX-20261204-001', 'anyap', '2026-12-04', '08:10:00', 'Tunai',  50000),
('TRX-20261204-002', 'anyap', '2026-12-04', '09:10:00', 'Tunai', 100000),
('TRX-20261204-003', 'anyap', '2026-12-04', '10:10:00', 'Tunai',  20000),
('TRX-20261204-004', 'anyap', '2026-12-04', '11:10:00', 'Tunai', 200000),
('TRX-20261204-005', 'anyap', '2026-12-04', '12:10:00', 'Tunai',  75000);

-- ---------------------------------------------------------------------------
-- Data contoh pengeluaran (4 Desember 2026): 2 keperluan toko, 1 keperluan pribadi
-- ---------------------------------------------------------------------------
INSERT INTO `pengeluaran` (`id_pengeluaran`, `username`, `tanggal`, `nominal`, `keterangan`, `jenis`, `dibuat`) VALUES
('PGT-20261204-001', 'anyap', '2026-12-04',  25000, 'Beli plastik kresek', 'TOKO',    '2026-12-04 09:00:00.001'),
('PGP-20261204-001', 'anyap', '2026-12-04',  15000, 'Beli kopi',           'PRIBADI', '2026-12-04 09:00:00.002'),
('PGT-20261204-002', 'anyap', '2026-12-04', 150000, 'Bayar listrik toko',  'TOKO',    '2026-12-04 09:00:00.003');

-- ---------------------------------------------------------------------------
-- View rekap_keuangan  (class RekapKeuangan)
-- laba_rugi          = total_pemasukan - pengeluaran_toko   (negatif = rugi)
-- sisa_setelah_pribadi = laba_rugi - pengeluaran_pribadi
-- ---------------------------------------------------------------------------
CREATE VIEW `rekap_keuangan` AS
SELECT
  d.`tanggal`                                                         AS `tanggal`,
  COALESCE(p.`total`, 0)                                              AS `total_pemasukan`,
  COALESCE(k.`toko`, 0)                                               AS `pengeluaran_toko`,
  COALESCE(k.`pribadi`, 0)                                            AS `pengeluaran_pribadi`,
  COALESCE(p.`total`, 0) - COALESCE(k.`toko`, 0)                      AS `laba_rugi`,
  COALESCE(p.`total`, 0) - COALESCE(k.`toko`, 0) - COALESCE(k.`pribadi`, 0) AS `sisa_setelah_pribadi`
FROM (
  SELECT `tanggal` FROM `transaksi`
  UNION
  SELECT `tanggal` FROM `pengeluaran`
) AS d
LEFT JOIN (
  SELECT `tanggal`, SUM(`nominal`) AS `total` FROM `transaksi` GROUP BY `tanggal`
) AS p ON p.`tanggal` = d.`tanggal`
LEFT JOIN (
  SELECT `tanggal`,
         SUM(CASE WHEN `jenis` = 'TOKO'    THEN `nominal` ELSE 0 END) AS `toko`,
         SUM(CASE WHEN `jenis` = 'PRIBADI' THEN `nominal` ELSE 0 END) AS `pribadi`
  FROM `pengeluaran` GROUP BY `tanggal`
) AS k ON k.`tanggal` = d.`tanggal`;

SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------------
-- Contoh query yang dipakai aplikasi
-- ---------------------------------------------------------------------------
--   Login (cari akun, lalu password dicek di Java oleh Sandi.cocok):
--     SELECT * FROM user WHERE username = 'anyap';
--   Laba rugi satu hari:
--     SELECT * FROM rekap_keuangan WHERE tanggal = '2026-12-04';
--   Daftar transaksi satu hari:
--     SELECT id_transaksi, waktu, nominal FROM transaksi WHERE tanggal = '2026-12-04' ORDER BY waktu;
-- ---------------------------------------------------------------------------
