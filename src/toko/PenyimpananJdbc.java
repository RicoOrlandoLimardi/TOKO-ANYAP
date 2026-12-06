package toko;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Penyimpanan ke database MySQL / MariaDB (XAMPP) lewat JDBC.
 * Tabel: user, transaksi, pengeluaran (lihat database/db_toko_anyap.sql).
 * Rekap dan saldo TIDAK disimpan: dihitung dari tabel transaksi dan pengeluaran (class RekapKeuangan).
 * Setiap operasi membuka koneksi sendiri dan menutupnya lagi (sederhana dan aman untuk satu toko).
 */
public class PenyimpananJdbc implements Penyimpanan {
    private final String url, user, sandi;

    public PenyimpananJdbc(String url, String user, String sandi) throws SQLException {
        this.url = url;
        this.user = user;
        this.sandi = sandi;
        try (Connection c = buka()) {   // uji koneksi saat program mulai
            c.getMetaData();
        }
    }

    private Connection buka() throws SQLException {
        return DriverManager.getConnection(url, user, sandi);
    }

    @Override
    public User cariUser(String username) throws SQLException {
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement("SELECT username, nama, password_hash FROM `user` WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new User(rs.getString(1), rs.getString(2), rs.getString(3)) : null;
            }
        }
    }

    /** ID berikut = nomor terbesar pada tanggal itu + 1, mis. TRX-20261205-001. */
    private static String idBerikut(Connection c, String tabel, String kolom, String kode, LocalDate tgl) throws SQLException {
        String awal = PenyimpananFile.awalan(kode, tgl);
        List<String> ids = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT " + kolom + " FROM " + tabel + " WHERE tanggal = ?")) {
            ps.setDate(1, Date.valueOf(tgl));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) { ids.add(rs.getString(1)); }
            }
        }
        return awal + String.format("%03d", PenyimpananFile.nomorTerbesar(ids, awal) + 1);
    }

    @Override
    public String idTransaksiBerikut(LocalDate tgl) throws SQLException {
        try (Connection c = buka()) { return idBerikut(c, "transaksi", "id_transaksi", "TRX", tgl); }
    }

    @Override
    public String idPengeluaranBerikut(JenisPengeluaran jenis, LocalDate tgl) throws SQLException {
        try (Connection c = buka()) { return idBerikut(c, "pengeluaran", "id_pengeluaran", jenis.getAwalanId(), tgl); }
    }

    @Override
    public synchronized Pemasukan simpanPemasukan(String username, long uangDiterima, LocalDate tgl, LocalTime waktu) throws SQLException {
        try (Connection c = buka()) {
            String id = idBerikut(c, "transaksi", "id_transaksi", "TRX", tgl);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO transaksi (id_transaksi, username, tanggal, waktu, metode_pembayaran, nominal) VALUES (?,?,?,?,?,?)")) {
                ps.setString(1, id);
                ps.setString(2, username);
                ps.setDate(3, Date.valueOf(tgl));
                ps.setTime(4, Time.valueOf(waktu));
                ps.setString(5, "Tunai");
                ps.setLong(6, uangDiterima);
                ps.executeUpdate();
            }
            return new Pemasukan(id, tgl, waktu, "Tunai", uangDiterima);
        }
    }

    @Override
    public synchronized boolean hapusTransaksi(String id, LocalDate hariIni) throws SQLException {
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement("DELETE FROM transaksi WHERE id_transaksi = ? AND tanggal = ?")) {
            ps.setString(1, id);
            ps.setDate(2, Date.valueOf(hariIni));   // hanya data hari ini yang boleh dihapus
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public synchronized boolean ubahTransaksi(String id, long nominalBaru, LocalDate hariIni) throws SQLException {
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement("UPDATE transaksi SET nominal = ? WHERE id_transaksi = ? AND tanggal = ?")) {
            ps.setLong(1, nominalBaru);
            ps.setString(2, id);
            ps.setDate(3, Date.valueOf(hariIni));   // hanya data hari ini yang boleh diubah
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public synchronized Pengeluaran simpanPengeluaran(String username, long nominal, String keterangan, JenisPengeluaran jenis, LocalDate tgl) throws SQLException {
        try (Connection c = buka()) {
            String id = idBerikut(c, "pengeluaran", "id_pengeluaran", jenis.getAwalanId(), tgl);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO pengeluaran (id_pengeluaran, username, tanggal, nominal, keterangan, jenis) VALUES (?,?,?,?,?,?)")) {
                ps.setString(1, id);
                ps.setString(2, username);
                ps.setDate(3, Date.valueOf(tgl));
                ps.setLong(4, nominal);
                ps.setString(5, keterangan);
                ps.setString(6, jenis.name());
                ps.executeUpdate();
            }
            return new Pengeluaran(id, tgl, nominal, keterangan, jenis);
        }
    }

    @Override
    public synchronized boolean hapusPengeluaran(String id, LocalDate hariIni) throws SQLException {
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pengeluaran WHERE id_pengeluaran = ? AND tanggal = ?")) {
            ps.setString(1, id);
            ps.setDate(2, Date.valueOf(hariIni));
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public synchronized boolean ubahPengeluaran(String id, long nominalBaru, String keteranganBaru, LocalDate hariIni) throws SQLException {
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement("UPDATE pengeluaran SET nominal = ?, keterangan = ? WHERE id_pengeluaran = ? AND tanggal = ?")) {
            ps.setLong(1, nominalBaru);
            ps.setString(2, keteranganBaru);
            ps.setString(3, id);
            ps.setDate(4, Date.valueOf(hariIni));
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public RekapKeuangan rekap(LocalDate tgl) throws SQLException {
        List<Pemasukan> a = new ArrayList<>();
        List<Pengeluaran> b = new ArrayList<>();
        try (Connection c = buka()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id_transaksi, waktu, metode_pembayaran, nominal FROM transaksi WHERE tanggal = ? ORDER BY waktu, id_transaksi")) {
                ps.setDate(1, Date.valueOf(tgl));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        a.add(new Pemasukan(rs.getString(1), tgl, rs.getTime(2).toLocalTime(), rs.getString(3), rs.getLong(4)));
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id_pengeluaran, nominal, keterangan, jenis FROM pengeluaran WHERE tanggal = ? ORDER BY dibuat, id_pengeluaran")) {
                ps.setDate(1, Date.valueOf(tgl));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) { b.add(new Pengeluaran(rs.getString(1), tgl, rs.getLong(2), rs.getString(3),
                            JenisPengeluaran.dari(rs.getString(4)))); }
                }
            }
        }
        return new RekapKeuangan(tgl, a, b);
    }
}
