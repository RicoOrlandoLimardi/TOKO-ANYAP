-- ---------------------------------------------------------------------------
-- MIGRASI: tabel user memakai id_user (angka, PK); transaksi & pengeluaran memakai id_user sebagai FK
-- (sebelumnya username). Data TIDAK dihapus. Jalankan SEKALI di database db_toko_anyap
-- (phpMyAdmin -> tab "Impor"). Jika database masih versi paling lama, jalankan migrasi_id_nomor.sql dulu.
-- Database baru: cukup impor db_toko_anyap.sql.
-- ---------------------------------------------------------------------------
USE `db_toko_anyap`;
DROP VIEW IF EXISTS `rekap_keuangan`;   -- rekap tidak lagi disimpan; dihitung dari transaksi + pengeluaran

-- 1. lepas FK lama
ALTER TABLE `transaksi`   DROP FOREIGN KEY `fk_transaksi_user`,   DROP KEY `idx_transaksi_user`;
ALTER TABLE `pengeluaran` DROP FOREIGN KEY `fk_pengeluaran_user`, DROP KEY `idx_pengeluaran_user`;

-- 2. user: tambah id_user (PK), username jadi UNIQUE
ALTER TABLE `user` DROP PRIMARY KEY,
  ADD COLUMN `id_user` int NOT NULL AUTO_INCREMENT FIRST,
  ADD PRIMARY KEY (`id_user`),
  ADD UNIQUE KEY `uq_user_username` (`username`);

-- 3. transaksi & pengeluaran: username -> id_user
ALTER TABLE `transaksi`   ADD COLUMN `id_user` int NULL AFTER `nomor`;
ALTER TABLE `pengeluaran` ADD COLUMN `id_user` int NULL AFTER `nomor`;
UPDATE `transaksi`   t JOIN `user` u ON u.`username` = t.`username` SET t.`id_user` = u.`id_user`;
UPDATE `pengeluaran` p JOIN `user` u ON u.`username` = p.`username` SET p.`id_user` = u.`id_user`;
ALTER TABLE `transaksi`   MODIFY `id_user` int NOT NULL, DROP COLUMN `username`,
  ADD KEY `idx_transaksi_user` (`id_user`),
  ADD CONSTRAINT `fk_transaksi_user` FOREIGN KEY (`id_user`) REFERENCES `user` (`id_user`) ON UPDATE CASCADE ON DELETE RESTRICT;
ALTER TABLE `pengeluaran` MODIFY `id_user` int NOT NULL, DROP COLUMN `username`,
  ADD KEY `idx_pengeluaran_user` (`id_user`),
  ADD CONSTRAINT `fk_pengeluaran_user` FOREIGN KEY (`id_user`) REFERENCES `user` (`id_user`) ON UPDATE CASCADE ON DELETE RESTRICT;
