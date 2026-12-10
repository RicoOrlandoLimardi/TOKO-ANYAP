package toko;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Penyimpanan ke file teks biasa di folder data/ (tanpa database).
 *   data/user.txt         id_user (angka) [TAB] username [TAB] nama [TAB] hash password
 *   data/transaksi.txt    id [TAB] nomor [TAB] tanggal [TAB] waktu [TAB] metode [TAB] nominal [TAB] keterangan
 *   data/pengeluaran.txt  id [TAB] nomor [TAB] tanggal [TAB] nominal [TAB] keterangan [TAB] jenis (TOKO / PRIBADI)
 * Data dimuat ke memori saat program mulai, dan setiap perubahan langsung ditulis ke file.
 */
public class PenyimpananFile implements Penyimpanan {
    private final Path fUser, fTrx, fPgl;
    private final List<User> users = new ArrayList<>();
    private final List<Pemasukan> trx = new ArrayList<>();
    private final List<Pengeluaran> pgl = new ArrayList<>();

    public PenyimpananFile(String folder) throws IOException {
        Path dir = Paths.get(folder);
        Files.createDirectories(dir);
        fUser = dir.resolve("user.txt");
        fTrx = dir.resolve("transaksi.txt");
        fPgl = dir.resolve("pengeluaran.txt");
        if (!Files.exists(fUser)) { isiContoh(); } else { muat(); }
    }

    /** Pertama kali dijalankan: buat akun pemilik dan data contoh (kemarin). */
    private void isiContoh() throws IOException {
        users.add(akunBawaan());
        LocalDate kemarin = Waktu.hariIni().minusDays(1);
        long[] uang = {50000, 100000, 20000, 200000, 75000};
        String[] ket = {"Pesanan brownies Bu Sari", "Kue ulang tahun", "Roti tawar", "Pesanan Pak Budi", "Penjualan siang"};
        int jam = 8;
        for (int i = 0; i < uang.length; i++) {
            trx.add(new Pemasukan(Transaksi.idUntuk(kemarin), i + 1, kemarin, LocalTime.of(jam++, 10), "Tunai", uang[i], ket[i]));
        }
        // contoh pengeluaran: dua keperluan toko dan satu keperluan pribadi (satu urutan nomor per hari)
        pgl.add(new Pengeluaran(JenisPengeluaran.TOKO.idUntuk(kemarin), 1, kemarin, 25000, "Beli plastik kresek", JenisPengeluaran.TOKO));
        pgl.add(new Pengeluaran(JenisPengeluaran.PRIBADI.idUntuk(kemarin), 2, kemarin, 15000, "Beli kopi", JenisPengeluaran.PRIBADI));
        pgl.add(new Pengeluaran(JenisPengeluaran.TOKO.idUntuk(kemarin), 3, kemarin, 150000, "Bayar listrik toko", JenisPengeluaran.TOKO));
        // riwayat 5 hari sebelumnya agar grafik 7 hari di Beranda terisi: {mundur hari, pemasukan, pengeluaran toko}
        long[][] riwayat = {{6, 150000, 30000}, {5, 100000, 15000}, {4, 20000, 50000}, {3, 180000, 30000}, {2, 230000, 30000}};
        for (long[] h : riwayat) {
            LocalDate tgl = Waktu.hariIni().minusDays(h[0]);
            trx.add(new Pemasukan(Transaksi.idUntuk(tgl), 1, tgl, LocalTime.of(9, 30), "Tunai", h[1], "Penjualan harian"));
            pgl.add(new Pengeluaran(JenisPengeluaran.TOKO.idUntuk(tgl), 1, tgl, h[2], "Belanja kebutuhan toko", JenisPengeluaran.TOKO));
        }
        tulisSemua();
    }

    private static User akunBawaan() {
        return new User(1, "anyap", "Anyap", Sandi.buatHash("anyap123"));
    }

    /**
     * Format file baru: kolom ke-2 adalah Nomor (angka). Format lama (ID panjang TRX-20261205-001, tanpa Nomor,
     * kolom ke-2 berupa tanggal) otomatis diubah: ID jadi TRX-yyMMdd / PGT-yyMMdd / PGP-yyMMdd dan Nomor diberikan
     * per tanggal sesuai urutan di file.
     */
    private void muat() throws IOException {
        boolean userLama = false;
        for (String[] f : baris(fUser, 3)) {
            if (f[0].matches("\\d+") && f.length >= 4) { users.add(new User(Integer.parseInt(f[0]), f[1], f[2], f[3])); }
            else { users.add(new User(users.size() + 1, f[0], f[1], f[2])); userLama = true; }   // format lama: username, nama, hash
        }
        boolean lama = false;
        for (String[] f : baris(fTrx, 5)) {
            if (f[1].matches("\\d+") && f.length >= 7) {
                trx.add(new Pemasukan(f[0], Integer.parseInt(f[1]), LocalDate.parse(f[2]), LocalTime.parse(f[3]), f[4], Long.parseLong(f[5]), f[6]));
            } else {   // format lama: id, tanggal, waktu, metode, nominal
                LocalDate tgl = LocalDate.parse(f[1]);
                trx.add(new Pemasukan(f[0], 0, tgl, LocalTime.parse(f[2]), f[3], Long.parseLong(f[4]), ""));
                lama = true;
            }
        }
        for (String[] f : baris(fPgl, 4)) {
            if (f[1].matches("\\d+") && f.length >= 6) {
                JenisPengeluaran j = JenisPengeluaran.dari(f[5]);
                pgl.add(new Pengeluaran(f[0], Integer.parseInt(f[1]), LocalDate.parse(f[2]), Long.parseLong(f[3]), f[4], j == null ? JenisPengeluaran.TOKO : j));
            } else {   // format lama: id, tanggal, nominal, keterangan, [jenis]
                JenisPengeluaran j = f.length > 4 ? JenisPengeluaran.dari(f[4]) : null;
                if (j == null) { j = JenisPengeluaran.dariId(f[0]); }
                if (j == null) { j = JenisPengeluaran.TOKO; }
                pgl.add(new Pengeluaran(f[0], 0, LocalDate.parse(f[1]), Long.parseLong(f[2]), f[3], j));
                lama = true;
            }
        }
        boolean ubah = false;
        if (cariUser("anyap") == null) {   // data lama (akun pemilik01): ganti ke akun baru, data transaksi tetap
            users.clear();
            users.add(akunBawaan());
            ubah = true;
        }
        if (userLama) { ubah = true; }
        if (lama) { migrasiNomor(); ubah = true; }
        if (ubah) { tulisSemua(); }
    }

    /** Beri ID baru dan Nomor per tanggal pada data format lama (urutan file dipertahankan). */
    private void migrasiNomor() {
        java.util.Map<LocalDate, Integer> hitung = new java.util.HashMap<>();
        List<Pemasukan> t2 = new ArrayList<>();
        for (Pemasukan p : trx) {
            int n = hitung.merge(p.getTanggal(), 1, Integer::sum);
            t2.add(p.getNomor() > 0 ? p : new Pemasukan(Transaksi.idUntuk(p.getTanggal()), n, p.getTanggal(), p.getWaktu(),
                    p.getMetodePembayaran(), p.getNominal(), p.getKeterangan()));
        }
        hitung.clear();
        List<Pengeluaran> p2 = new ArrayList<>();
        for (Pengeluaran p : pgl) {
            int n = hitung.merge(p.getTanggal(), 1, Integer::sum);
            p2.add(p.getNomor() > 0 ? p : new Pengeluaran(p.getJenis().idUntuk(p.getTanggal()), n, p.getTanggal(),
                    p.getNominal(), p.getKeterangan(), p.getJenis()));
        }
        trx.clear(); trx.addAll(t2);
        pgl.clear(); pgl.addAll(p2);
    }

    private static List<String[]> baris(Path p, int kolom) throws IOException {
        List<String[]> hasil = new ArrayList<>();
        if (!Files.exists(p)) { return hasil; }
        for (String s : Files.readAllLines(p, StandardCharsets.UTF_8)) {
            if (s.trim().isEmpty()) { continue; }
            String[] f = s.split("\t", -1);
            if (f.length >= kolom) { hasil.add(f); }
        }
        return hasil;
    }

    private void tulisSemua() throws IOException {
        List<String> a = new ArrayList<>(), b = new ArrayList<>(), c = new ArrayList<>();
        for (User u : users) { a.add(u.getIdUser() + "\t" + u.getUsername() + "\t" + u.getNama() + "\t" + u.getPasswordHash()); }
        for (Pemasukan p : trx) {
            b.add(p.getIdTransaksi() + "\t" + p.getNomor() + "\t" + p.getTanggal() + "\t" + p.getWaktu() + "\t" + p.getMetodePembayaran()
                + "\t" + p.getNominal() + "\t" + p.getKeterangan());
        }
        for (Pengeluaran p : pgl) {
            c.add(p.getIdPengeluaran() + "\t" + p.getNomor() + "\t" + p.getTanggal() + "\t" + p.getNominal() + "\t" + p.getKeterangan()
                + "\t" + p.getJenis().name());
        }
        tulis(fUser, a);
        tulis(fTrx, b);
        tulis(fPgl, c);
    }

    /** Tulis ke file sementara lalu pindahkan, supaya file tidak rusak jika program mati di tengah. */
    private static void tulis(Path tujuan, List<String> isi) throws IOException {
        Path tmp = tujuan.resolveSibling(tujuan.getFileName() + ".tmp");
        Files.write(tmp, isi, StandardCharsets.UTF_8);
        Files.move(tmp, tujuan, StandardCopyOption.REPLACE_EXISTING);
    }

    private static String bersih(String s) { return s == null ? "" : s.replaceAll("[\\t\\r\\n]+", " ").trim(); }

    private static <T> int maks(List<T> daftar, LocalDate tgl, java.util.function.Function<T, LocalDate> tanggal,
                                java.util.function.ToIntFunction<T> nomor) {
        int m = 0;
        for (T x : daftar) { if (tanggal.apply(x).equals(tgl)) { m = Math.max(m, nomor.applyAsInt(x)); } }
        return m;
    }

    @Override
    public synchronized int nomorTransaksiBerikut(LocalDate tgl) {
        return maks(trx, tgl, Transaksi::getTanggal, Transaksi::getNomor) + 1;
    }

    @Override
    public synchronized int nomorPengeluaranBerikut(LocalDate tgl) {
        return maks(pgl, tgl, Pengeluaran::getTanggal, Pengeluaran::getNomor) + 1;
    }

    @Override
    public synchronized User cariUser(String username) {
        for (User u : users) { if (u.getUsername().equalsIgnoreCase(username)) { return u; } }   // username tidak peka huruf besar/kecil
        return null;
    }

    @Override
    public synchronized Pemasukan simpanPemasukan(int idUser, long uangDiterima, String keterangan, LocalDate tgl, LocalTime waktu) throws IOException {
        Pemasukan p = new Pemasukan(Transaksi.idUntuk(tgl), nomorTransaksiBerikut(tgl), tgl, waktu, "Tunai", uangDiterima, bersih(keterangan));
        trx.add(p);
        tulisSemua();
        return p;
    }

    private Pemasukan cariTrx(int nomor, LocalDate hariIni) {
        for (Pemasukan p : trx) { if (p.getNomor() == nomor && p.getTanggal().equals(hariIni)) { return p; } }
        return null;
    }

    private Pengeluaran cariPgl(int nomor, LocalDate hariIni) {
        for (Pengeluaran p : pgl) { if (p.getNomor() == nomor && p.getTanggal().equals(hariIni)) { return p; } }
        return null;
    }

    @Override
    public synchronized boolean hapusTransaksi(int nomor, LocalDate hariIni) throws IOException {
        Pemasukan p = cariTrx(nomor, hariIni);
        if (p == null) { return false; }
        trx.remove(p);
        tulisSemua();
        return true;
    }

    @Override
    public synchronized boolean ubahTransaksi(int nomor, long nominalBaru, String keteranganBaru, LocalDate hariIni) throws IOException {
        Pemasukan p = cariTrx(nomor, hariIni);
        if (p == null) { return false; }
        p.setNominal(nominalBaru);
        p.setKeterangan(bersih(keteranganBaru));
        tulisSemua();
        return true;
    }

    @Override
    public synchronized Pengeluaran simpanPengeluaran(int idUser, long nominal, String keterangan, JenisPengeluaran jenis, LocalDate tgl) throws IOException {
        Pengeluaran p = new Pengeluaran(jenis.idUntuk(tgl), nomorPengeluaranBerikut(tgl), tgl, nominal, bersih(keterangan), jenis);
        pgl.add(p);
        tulisSemua();
        return p;
    }

    @Override
    public synchronized boolean hapusPengeluaran(int nomor, LocalDate hariIni) throws IOException {
        Pengeluaran p = cariPgl(nomor, hariIni);
        if (p == null) { return false; }
        pgl.remove(p);
        tulisSemua();
        return true;
    }

    @Override
    public synchronized boolean ubahPengeluaran(int nomor, long nominalBaru, String keteranganBaru, LocalDate hariIni) throws IOException {
        Pengeluaran p = cariPgl(nomor, hariIni);
        if (p == null) { return false; }
        p.setNominal(nominalBaru);
        p.setKeterangan(bersih(keteranganBaru));
        tulisSemua();
        return true;
    }

    @Override
    public synchronized RekapKeuangan rekap(LocalDate tgl) {
        List<Pemasukan> a = new ArrayList<>();
        List<Pengeluaran> b = new ArrayList<>();
        for (Pemasukan p : trx) { if (p.getTanggal().equals(tgl)) { a.add(p); } }
        for (Pengeluaran p : pgl) { if (p.getTanggal().equals(tgl)) { b.add(p); } }
        a.sort(java.util.Comparator.comparingInt(Transaksi::getNomor));
        b.sort(java.util.Comparator.comparingInt(Pengeluaran::getNomor));
        return new RekapKeuangan(tgl, a, b);
    }

    @Override
    public synchronized List<Pemasukan> semuaPemasukan() {
        List<Pemasukan> a = new ArrayList<>(trx);
        a.sort(java.util.Comparator.comparing(Transaksi::getTanggal).thenComparingInt(Transaksi::getNomor));
        return a;
    }

    @Override
    public synchronized List<Pengeluaran> semuaPengeluaran() {
        List<Pengeluaran> b = new ArrayList<>(pgl);
        b.sort(java.util.Comparator.comparing(Pengeluaran::getTanggal).thenComparingInt(Pengeluaran::getNomor));
        return b;
    }
}
