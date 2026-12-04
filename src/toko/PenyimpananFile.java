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
 *   data/user.txt         id_user [TAB] nama [TAB] hash password
 *   data/transaksi.txt    id [TAB] tanggal [TAB] waktu [TAB] metode [TAB] nominal
 *   data/pengeluaran.txt  id [TAB] tanggal [TAB] nominal [TAB] keterangan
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
        long[] kembalian = {2500, 14000, 0, 36500, 7000};   // contoh pengeluaran: uang kembalian ke pelanggan
        int jam = 8;
        for (int k = 0; k < uang.length; k++) {
            Pemasukan p = new Pemasukan(idTransaksiBerikut(), kemarin, LocalTime.of(jam++, 10), "Tunai", uang[k]);
            trx.add(p);
            if (kembalian[k] > 0) { pgl.add(new Pengeluaran(idPengeluaranBerikut(), kemarin, kembalian[k], "Kembalian " + p.getIdTransaksi())); }
        }
        tulisSemua();
    }

    private static User akunBawaan() {
        return new User("anyap", "Anyap", Sandi.buatHash("anyap123"));
    }

    private void muat() throws IOException {
        for (String[] f : baris(fUser, 3)) { users.add(new User(f[0], f[1], f[2])); }
        for (String[] f : baris(fTrx, 5)) {   // file lama (7 kolom) tetap terbaca: kolom ke-5 = nominal
            trx.add(new Pemasukan(f[0], LocalDate.parse(f[1]), LocalTime.parse(f[2]), f[3], Long.parseLong(f[4])));
        }
        for (String[] f : baris(fPgl, 4)) {
            pgl.add(new Pengeluaran(f[0], LocalDate.parse(f[1]), Long.parseLong(f[2]), f[3]));
        }
        if (cariUser("anyap") == null) {   // data lama (akun pemilik01): ganti ke akun baru, data transaksi tetap
            users.clear();
            users.add(akunBawaan());
            tulisSemua();
        }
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
        for (User u : users) { a.add(u.getIdUser() + "\t" + u.getNama() + "\t" + u.getPasswordHash()); }
        for (Pemasukan p : trx) {
            b.add(p.getIdTransaksi() + "\t" + p.getTanggal() + "\t" + p.getWaktu() + "\t" + p.getMetodePembayaran()
                + "\t" + p.getNominal());
        }
        for (Pengeluaran p : pgl) {
            c.add(p.getIdPengeluaran() + "\t" + p.getTanggal() + "\t" + p.getNominal() + "\t" + p.getKeterangan());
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

    private static int nomor(String id) { return Integer.parseInt(id.substring(id.indexOf('-') + 1)); }

    @Override
    public synchronized String idTransaksiBerikut() {
        int max = 0;
        for (Pemasukan p : trx) { max = Math.max(max, nomor(p.getIdTransaksi())); }
        return String.format("TRX-%03d", max + 1);
    }

    @Override
    public synchronized String idPengeluaranBerikut() {
        int max = 0;
        for (Pengeluaran p : pgl) { max = Math.max(max, nomor(p.getIdPengeluaran())); }
        return String.format("PGL-%03d", max + 1);
    }

    @Override
    public synchronized User cariUser(String idUser) {
        for (User u : users) { if (u.getIdUser().equalsIgnoreCase(idUser)) { return u; } }   // username tidak peka huruf besar/kecil
        return null;
    }

    @Override
    public synchronized Pemasukan simpanPemasukan(String idUser, long uangDiterima, LocalDate tgl, LocalTime waktu) throws IOException {
        Pemasukan p = new Pemasukan(idTransaksiBerikut(), tgl, waktu, "Tunai", uangDiterima);
        trx.add(p);
        tulisSemua();
        return p;
    }

    @Override
    public synchronized boolean hapusTransaksi(String id, LocalDate hariIni) throws IOException {
        for (Pemasukan p : trx) {
            if (p.getIdTransaksi().equals(id)) {
                if (!p.getTanggal().equals(hariIni)) { return false; }
                trx.remove(p);
                tulisSemua();
                return true;
            }
        }
        return false;
    }

    @Override
    public synchronized Pengeluaran simpanPengeluaran(String idUser, long nominal, String keterangan, LocalDate tgl) throws IOException {
        String ket = keterangan.replaceAll("[\\t\\r\\n]+", " ");
        Pengeluaran p = new Pengeluaran(idPengeluaranBerikut(), tgl, nominal, ket);
        pgl.add(p);
        tulisSemua();
        return p;
    }

    @Override
    public synchronized boolean hapusPengeluaran(String id, LocalDate hariIni) throws IOException {
        for (Pengeluaran p : pgl) {
            if (p.getIdPengeluaran().equals(id)) {
                if (!p.getTanggal().equals(hariIni)) { return false; }
                pgl.remove(p);
                tulisSemua();
                return true;
            }
        }
        return false;
    }

    @Override
    public synchronized RekapKeuangan rekap(LocalDate tgl) {
        List<Pemasukan> a = new ArrayList<>();
        List<Pengeluaran> b = new ArrayList<>();
        for (Pemasukan p : trx) { if (p.getTanggal().equals(tgl)) { a.add(p); } }
        for (Pengeluaran p : pgl) { if (p.getTanggal().equals(tgl)) { b.add(p); } }
        return new RekapKeuangan(tgl, a, b);
    }
}
