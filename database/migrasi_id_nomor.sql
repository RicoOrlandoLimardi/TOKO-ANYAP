-- ---------------------------------------------------------------------------
-- MIGRASI: ubah database LAMA ke struktur baru TANPA menghapus data.
--   Lama : id_transaksi = TRX-20261204-001, id_pengeluaran = PGT-20261204-001
--   Baru : id_transaksi = TRX-261204 + kolom nomor (1, 2, 3, ...);
--          id_pengeluaran = PGT-261204 / PGP-261204 + kolom nomor (satu urutan per hari);
--          kolom keterangan baru di tabel transaksi.
-- Cara: phpMyAdmin -> pilih database db_toko_anyap -> tab "Impor" -> pilih file ini -> Kirim.
-- Jalankan SEKALI saja. Perlu MariaDB 10.2+ / MySQL 8+ (bawaan XAMPP terbaru sudah cukup).
-- Database baru / data contoh: tidak perlu file ini, cukup impor db_toko_anyap.sql.
-- ---------------------------------------------------------------------------
USE `db_toko_anyap`;

-- Transaksi: nomor diambil dari 3 angka terakhir ID lama
ALTER TABLE `transaksi`
  DROP PRIMARY KEY,
  ADD COLUMN `nomor` int NOT NULL DEFAULT 0 AFTER `id_transaksi`,
  ADD COLUMN `keterangan` varchar(80) NOT NULL DEFAULT '' AFTER `nominal`;
UPDATE `transaksi` SET `nomor` = CAST(SUBSTRING_INDEX(`id_transaksi`, '-', -1) AS UNSIGNED);
UPDATE `transaksi` SET `id_transaksi` = CONCAT('TRX-', DATE_FORMAT(`tanggal`, '%y%m%d'));
ALTER TABLE `transaksi`
  ADD PRIMARY KEY (`id_transaksi`, `nomor`),
  ADD UNIQUE KEY `uq_transaksi_tanggal_nomor` (`tanggal`, `nomor`);

-- Pengeluaran: nomor baru = urutan pencatatan pada hari itu (toko dan pribadi digabung)
ALTER TABLE `pengeluaran`
  DROP PRIMARY KEY,
  ADD COLUMN `nomor` int NOT NULL DEFAULT 0 AFTER `id_pengeluaran`;
UPDATE `pengeluaran` p
  JOIN (SELECT `id_pengeluaran`, ROW_NUMBER() OVER (PARTITION BY `tanggal` ORDER BY `dibuat`, `id_pengeluaran`) AS n
        FROM `pengeluaran`) x ON x.`id_pengeluaran` = p.`id_pengeluaran`
  SET p.`nomor` = x.n;
UPDATE `pengeluaran` SET `id_pengeluaran` = CONCAT(LEFT(`id_pengeluaran`, 3), '-', DATE_FORMAT(`tanggal`, '%y%m%d'));
ALTER TABLE `pengeluaran`
  ADD PRIMARY KEY (`id_pengeluaran`, `nomor`),
  ADD UNIQUE KEY `uq_pengeluaran_tanggal_nomor` (`tanggal`, `nomor`);
