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
 *   data/pengeluaran.txt  id [TAB] tanggal [TAB] nominal [TAB] keterangan [TAB] jenis (TOKO / PRIBADI)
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
        int jam = 8;
        for (long u : uang) {
            trx.add(new Pemasukan(idTransaksiBerikut(kemarin), kemarin, LocalTime.of(jam++, 10), "Tunai", u));
        }
        // contoh pengeluaran: dua keperluan toko dan satu keperluan pribadi
        pgl.add(new Pengeluaran(idPengeluaranBerikut(JenisPengeluaran.TOKO, kemarin), kemarin, 25000, "Beli plastik kresek", JenisPengeluaran.TOKO));
        pgl.add(new Pengeluaran(idPengeluaranBerikut(JenisPengeluaran.PRIBADI, kemarin), kemarin, 15000, "Beli kopi", JenisPengeluaran.PRIBADI));
        pgl.add(new Pengeluaran(idPengeluaranBerikut(JenisPengeluaran.TOKO, kemarin), kemarin, 150000, "Bayar listrik toko", JenisPengeluaran.TOKO));
        // riwayat 5 hari sebelumnya agar grafik 7 hari di Beranda terisi: {mundur hari, pemasukan, pengeluaran toko}
        long[][] riwayat = {{6, 150000, 30000}, {5, 100000, 15000}, {4, 20000, 50000}, {3, 180000, 30000}, {2, 230000, 30000}};
        for (long[] h : riwayat) {
            LocalDate tgl = Waktu.hariIni().minusDays(h[0]);
            trx.add(new Pemasukan(idTransaksiBerikut(tgl), tgl, LocalTime.of(9, 30), "Tunai", h[1]));
            pgl.add(new Pengeluaran(idPengeluaranBerikut(JenisPengeluaran.TOKO, tgl), tgl, h[2], "Belanja kebutuhan toko", JenisPengeluaran.TOKO));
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
        for (String[] f : baris(fPgl, 4)) {   // file lama (4 kolom, tanpa jenis) dianggap keperluan toko
            JenisPengeluaran j = f.length > 4 ? JenisPengeluaran.dari(f[4]) : null;
            if (j == null) { j = JenisPengeluaran.dariId(f[0]); }
            if (j == null) { j = JenisPengeluaran.TOKO; }
            pgl.add(new Pengeluaran(f[0], LocalDate.parse(f[1]), Long.parseLong(f[2]), f[3], j));
        }
        boolean ubah = false;
        if (cariUser("anyap") == null) {   // data lama (akun pemilik01): ganti ke akun baru, data transaksi tetap
            users.clear();
            users.add(akunBawaan());
            ubah = true;
        }
        if (migrasiId()) { ubah = true; }
        if (ubah) { tulisSemua(); }
    }

    private static boolean idBaru(String id, String awalan) { return id.matches(awalan + "-\\d{8}-\\d{3,}"); }

    /**
     * Data lama memakai ID berurutan (TRX-001, PGL-001, atau PGL-yyyyMMdd-nnn). Ubah ke format baru:
     * TRX-yyyyMMdd-nnn untuk transaksi, PGT-yyyyMMdd-nnn / PGP-yyyyMMdd-nnn untuk pengeluaran
     * (nomor urut mulai 001 tiap tanggal). Teks "Kembalian TRX-001" di keterangan ikut diperbarui.
     */
    private boolean migrasiId() {
        boolean perlu = false;
        for (Pemasukan p : trx) { if (!idBaru(p.getIdTransaksi(), "TRX")) { perlu = true; } }
        for (Pengeluaran p : pgl) {
            if (!idBaru(p.getIdPengeluaran(), p.getJenis().getAwalanId())) { perlu = true; }
        }
        if (!perlu) { return false; }
        java.util.Map<String, String> peta = new java.util.HashMap<>();
        List<String> idTrx = new ArrayList<>();
        for (Pemasukan p : trx) { if (idBaru(p.getIdTransaksi(), "TRX")) { idTrx.add(p.getIdTransaksi()); } }
        List<Pemasukan> trxBaru = new ArrayList<>();
        for (Pemasukan p : trx) {
            String id = p.getIdTransaksi();
            if (!idBaru(id, "TRX")) {
                String aw = awalan("TRX", p.getTanggal());
                id = aw + String.format("%03d", nomorTerbesar(idTrx, aw) + 1);
                idTrx.add(id);
                peta.put(p.getIdTransaksi(), id);
            }
            trxBaru.add(new Pemasukan(id, p.getTanggal(), p.getWaktu(), p.getMetodePembayaran(), p.getNominal()));
        }
        List<String> idPgl = new ArrayList<>();
        for (Pengeluaran p : pgl) { if (idBaru(p.getIdPengeluaran(), p.getJenis().getAwalanId())) { idPgl.add(p.getIdPengeluaran()); } }
        List<Pengeluaran> pglBaru = new ArrayList<>();
        for (Pengeluaran p : pgl) {
            String id = p.getIdPengeluaran();
            if (!idBaru(id, p.getJenis().getAwalanId())) {
                String aw = awalan(p.getJenis().getAwalanId(), p.getTanggal());
                id = aw + String.format("%03d", nomorTerbesar(idPgl, aw) + 1);
                idPgl.add(id);
            }
            String ket = p.getKeterangan();
            for (java.util.Map.Entry<String, String> e : peta.entrySet()) { ket = ket.replace(e.getKey(), e.getValue()); }
            pglBaru.add(new Pengeluaran(id, p.getTanggal(), p.getNominal(), ket, p.getJenis()));
        }
        trx.clear(); trx.addAll(trxBaru);
        pgl.clear(); pgl.addAll(pglBaru);
        return true;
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
            c.add(p.getIdPengeluaran() + "\t" + p.getTanggal() + "\t" + p.getNominal() + "\t" + p.getKeterangan()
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

    /** Awalan ID untuk satu tanggal, mis. "TRX-20261205-". */
    static String awalan(String kode, LocalDate tgl) { return kode + "-" + tgl.toString().replace("-", "") + "-"; }

    /** Nomor urut terbesar pada ID yang berawalan tertentu (0 jika belum ada). */
    static int nomorTerbesar(List<String> semuaId, String awalan) {
        int max = 0;
        for (String id : semuaId) {
            if (id.startsWith(awalan)) { max = Math.max(max, Integer.parseInt(id.substring(awalan.length()))); }
        }
        return max;
    }

    @Override
    public synchronized String idTransaksiBerikut(LocalDate tgl) {
        List<String> ids = new ArrayList<>();
        for (Pemasukan p : trx) { ids.add(p.getIdTransaksi()); }
        String aw = awalan("TRX", tgl);
        return aw + String.format("%03d", nomorTerbesar(ids, aw) + 1);
    }

    @Override
    public synchronized String idPengeluaranBerikut(JenisPengeluaran jenis, LocalDate tgl) {
        List<String> ids = new ArrayList<>();
        for (Pengeluaran p : pgl) { ids.add(p.getIdPengeluaran()); }
        String aw = awalan(jenis.getAwalanId(), tgl);
        return aw + String.format("%03d", nomorTerbesar(ids, aw) + 1);
    }

    @Override
    public synchronized User cariUser(String idUser) {
        for (User u : users) { if (u.getIdUser().equalsIgnoreCase(idUser)) { return u; } }   // username tidak peka huruf besar/kecil
        return null;
    }

    @Override
    public synchronized Pemasukan simpanPemasukan(String idUser, long uangDiterima, LocalDate tgl, LocalTime waktu) throws IOException {
        Pemasukan p = new Pemasukan(idTransaksiBerikut(tgl), tgl, waktu, "Tunai", uangDiterima);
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
    public synchronized boolean ubahTransaksi(String id, long nominalBaru, LocalDate hariIni) throws IOException {
        for (Pemasukan p : trx) {
            if (p.getIdTransaksi().equals(id)) {
                if (!p.getTanggal().equals(hariIni)) { return false; }
                p.setNominal(nominalBaru);
                tulisSemua();
                return true;
            }
        }
        return false;
    }

    @Override
    public synchronized Pengeluaran simpanPengeluaran(String idUser, long nominal, String keterangan, JenisPengeluaran jenis, LocalDate tgl) throws IOException {
        String ket = keterangan.replaceAll("[\\t\\r\\n]+", " ");
        Pengeluaran p = new Pengeluaran(idPengeluaranBerikut(jenis, tgl), tgl, nominal, ket, jenis);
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
    public synchronized boolean ubahPengeluaran(String id, long nominalBaru, String keteranganBaru, LocalDate hariIni) throws IOException {
        for (Pengeluaran p : pgl) {
            if (p.getIdPengeluaran().equals(id)) {
                if (!p.getTanggal().equals(hariIni)) { return false; }
                p.setNominal(nominalBaru);
                p.setKeterangan(keteranganBaru.replaceAll("[\\t\\r\\n]+", " "));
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
