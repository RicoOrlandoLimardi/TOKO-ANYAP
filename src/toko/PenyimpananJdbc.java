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
    private static final String KOLOM_TRX = "id_transaksi, nomor, tanggal, waktu, metode_pembayaran, nominal, keterangan";
    private static final String KOLOM_PGL = "id_pengeluaran, nomor, tanggal, nominal, keterangan, jenis";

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
             PreparedStatement ps = c.prepareStatement("SELECT id_user, username, nama, password_hash FROM `user` WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new User(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)) : null;
            }
        }
    }

    /** Nomor berikut = nomor terbesar pada tanggal itu + 1 (1 jika belum ada data). */
    private static int nomorBerikut(Connection c, String tabel, LocalDate tgl) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT COALESCE(MAX(nomor), 0) + 1 FROM " + tabel + " WHERE tanggal = ?")) {
            ps.setDate(1, Date.valueOf(tgl));
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    @Override
    public int nomorTransaksiBerikut(LocalDate tgl) throws SQLException {
        try (Connection c = buka()) { return nomorBerikut(c, "transaksi", tgl); }
    }

    @Override
    public int nomorPengeluaranBerikut(LocalDate tgl) throws SQLException {
        try (Connection c = buka()) { return nomorBerikut(c, "pengeluaran", tgl); }
    }

    private static Pemasukan bacaTrx(ResultSet rs) throws SQLException {
        return new Pemasukan(rs.getString(1), rs.getInt(2), rs.getDate(3).toLocalDate(), rs.getTime(4).toLocalTime(),
                rs.getString(5), rs.getLong(6), rs.getString(7));
    }

    private static Pengeluaran bacaPgl(ResultSet rs) throws SQLException {
        return new Pengeluaran(rs.getString(1), rs.getInt(2), rs.getDate(3).toLocalDate(), rs.getLong(4), rs.getString(5),
                JenisPengeluaran.dari(rs.getString(6)));
    }

    @Override
    public synchronized Pemasukan simpanPemasukan(int idUser, long uangDiterima, String keterangan, LocalDate tgl, LocalTime waktu) throws SQLException {
        try (Connection c = buka()) {
            int nomor = nomorBerikut(c, "transaksi", tgl);
            String id = Transaksi.idUntuk(tgl);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO transaksi (id_transaksi, nomor, id_user, tanggal, waktu, metode_pembayaran, nominal, keterangan) VALUES (?,?,?,?,?,?,?,?)")) {
                ps.setString(1, id);
                ps.setInt(2, nomor);
                ps.setInt(3, idUser);
                ps.setDate(4, Date.valueOf(tgl));
                ps.setTime(5, Time.valueOf(waktu));
                ps.setString(6, "Tunai");
                ps.setLong(7, uangDiterima);
                ps.setString(8, keterangan);
                ps.executeUpdate();
            }
            return new Pemasukan(id, nomor, tgl, waktu, "Tunai", uangDiterima, keterangan);
        }
    }

    @Override
    public synchronized boolean hapusTransaksi(int nomor, LocalDate hariIni) throws SQLException {
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement("DELETE FROM transaksi WHERE nomor = ? AND tanggal = ?")) {
            ps.setInt(1, nomor);
            ps.setDate(2, Date.valueOf(hariIni));   // hanya data hari ini yang boleh dihapus
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public synchronized boolean ubahTransaksi(int nomor, long nominalBaru, String keteranganBaru, LocalDate hariIni) throws SQLException {
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement("UPDATE transaksi SET nominal = ?, keterangan = ? WHERE nomor = ? AND tanggal = ?")) {
            ps.setLong(1, nominalBaru);
            ps.setString(2, keteranganBaru);
            ps.setInt(3, nomor);
            ps.setDate(4, Date.valueOf(hariIni));   // hanya data hari ini yang boleh diubah
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public synchronized Pengeluaran simpanPengeluaran(int idUser, long nominal, String keterangan, JenisPengeluaran jenis, LocalDate tgl) throws SQLException {
        try (Connection c = buka()) {
            int nomor = nomorBerikut(c, "pengeluaran", tgl);
            String id = jenis.idUntuk(tgl);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO pengeluaran (id_pengeluaran, nomor, id_user, tanggal, nominal, keterangan, jenis) VALUES (?,?,?,?,?,?,?)")) {
                ps.setString(1, id);
                ps.setInt(2, nomor);
                ps.setInt(3, idUser);
                ps.setDate(4, Date.valueOf(tgl));
                ps.setLong(5, nominal);
                ps.setString(6, keterangan);
                ps.setString(7, jenis.name());
                ps.executeUpdate();
            }
            return new Pengeluaran(id, nomor, tgl, nominal, keterangan, jenis);
        }
    }

    @Override
    public synchronized boolean hapusPengeluaran(int nomor, LocalDate hariIni) throws SQLException {
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pengeluaran WHERE nomor = ? AND tanggal = ?")) {
            ps.setInt(1, nomor);
            ps.setDate(2, Date.valueOf(hariIni));
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public synchronized boolean ubahPengeluaran(int nomor, long nominalBaru, String keteranganBaru, LocalDate hariIni) throws SQLException {
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement("UPDATE pengeluaran SET nominal = ?, keterangan = ? WHERE nomor = ? AND tanggal = ?")) {
            ps.setLong(1, nominalBaru);
            ps.setString(2, keteranganBaru);
            ps.setInt(3, nomor);
            ps.setDate(4, Date.valueOf(hariIni));
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public RekapKeuangan rekap(LocalDate tgl) throws SQLException {
        List<Pemasukan> a = new ArrayList<>();
        List<Pengeluaran> b = new ArrayList<>();
        try (Connection c = buka()) {
            try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM_TRX + " FROM transaksi WHERE tanggal = ? ORDER BY nomor")) {
                ps.setDate(1, Date.valueOf(tgl));
                try (ResultSet rs = ps.executeQuery()) { while (rs.next()) { a.add(bacaTrx(rs)); } }
            }
            try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM_PGL + " FROM pengeluaran WHERE tanggal = ? ORDER BY nomor")) {
                ps.setDate(1, Date.valueOf(tgl));
                try (ResultSet rs = ps.executeQuery()) { while (rs.next()) { b.add(bacaPgl(rs)); } }
            }
        }
        return new RekapKeuangan(tgl, a, b);
    }

    @Override
    public List<Pemasukan> semuaPemasukan() throws SQLException {
        List<Pemasukan> a = new ArrayList<>();
        try (Connection c = buka(); PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM_TRX + " FROM transaksi ORDER BY tanggal, nomor");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) { a.add(bacaTrx(rs)); }
        }
        return a;
    }

    @Override
    public List<Pengeluaran> semuaPengeluaran() throws SQLException {
        List<Pengeluaran> b = new ArrayList<>();
        try (Connection c = buka(); PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM_PGL + " FROM pengeluaran ORDER BY tanggal, nomor");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) { b.add(bacaPgl(rs)); }
        }
        return b;
    }
}
