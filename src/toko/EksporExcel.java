package toko;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * Ekspor rekap ke Excel (.xlsx). Pilihan:
 *   harian  : satu baris per tanggal yang punya data, pada tahun terpilih
 *   bulanan : Januari sampai Desember pada tahun terpilih
 *   tahunan : satu baris per tahun (semua tahun yang punya data)
 * File berisi sheet ringkasan yang dipilih + sheet Pemasukan dan Pengeluaran (data asli).
 * Semua angka ringkasan adalah RUMUS (SUMIFS/COUNTIFS) dari dua sheet data itu, jadi kalau
 * data di sheet Pemasukan/Pengeluaran diubah di Excel, ringkasan ikut berubah.
 */
public final class EksporExcel {
    private EksporExcel() { }

    private static final String[] BULAN = {"Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli",
        "Agustus", "September", "Oktober", "November", "Desember"};

    public static String namaBerkas(String mode, int tahun) {
        return "Rekap_Keuangan_Toko_Anyap_" + judulMode(mode) + (mode.equals("tahunan") ? "" : "_" + tahun) + ".xlsx";
    }

    private static String judulMode(String mode) {
        return mode.equals("harian") ? "Harian" : mode.equals("tahunan") ? "Tahunan" : "Bulanan";
    }

    /** Nomor seri tanggal Excel (1 Jan 1900 = 1; sudah memperhitungkan "hari kabisat 1900" palsu di Excel). */
    private static double serial(LocalDate d) { return d.toEpochDay() + 25569; }

    private static double serial(LocalTime t) { return t.toSecondOfDay() / 86400.0; }

    /** Pilihan tahun: tahun ini + 5 tahun sebelumnya + tahun lain yang punya data, terbaru lebih dulu. */
    public static List<Integer> tahunTersedia(List<Pemasukan> m, List<Pengeluaran> k) {
        TreeSet<Integer> t = new TreeSet<>(java.util.Collections.reverseOrder());
        for (Pemasukan p : m) { t.add(p.getTanggal().getYear()); }
        for (Pengeluaran p : k) { t.add(p.getTanggal().getYear()); }
        int skrg = Waktu.hariIni().getYear();
        for (int y = skrg - 5; y <= skrg; y++) { t.add(y); }   // tahun ini dan 5 tahun sebelumnya selalu tersedia
        return new ArrayList<>(t);
    }

    public static byte[] buat(String mode, int tahun, List<Pemasukan> semuaM, List<Pengeluaran> semuaK) throws IOException {
        boolean tahunan = mode.equals("tahunan");
        List<Pemasukan> m = new ArrayList<>();
        List<Pengeluaran> k = new ArrayList<>();
        for (Pemasukan p : semuaM) { if (tahunan || p.getTanggal().getYear() == tahun) { m.add(p); } }
        for (Pengeluaran p : semuaK) { if (tahunan || p.getTanggal().getYear() == tahun) { k.add(p); } }

        Xlsx x = new Xlsx();
        Xlsx.Lembar ring = x.tambah(judulMode(mode));
        Xlsx.Lembar sm = x.tambah("Pemasukan");
        Xlsx.Lembar sk = x.tambah("Pengeluaran");
        dataPemasukan(sm, m);
        dataPengeluaran(sk, k);
        int akhirM = Math.max(2, m.size() + 1), akhirK = Math.max(2, k.size() + 1);
        Rng r = new Rng(akhirM, akhirK);
        if (mode.equals("harian")) { harian(ring, tahun, m, k, r); }
        else if (tahunan) { tahunanSheet(ring, m, k, r); }
        else { bulanan(ring, tahun, m, k, r); }
        return x.tulis();
    }

    /* ----------------------------------------------------------- sheet data */
    private static void dataPemasukan(Xlsx.Lembar s, List<Pemasukan> m) {
        String[] h = {"Tanggal", "Tahun", "Bulan", "ID Transaksi", "Nomor", "Waktu", "Keterangan", "Uang diterima"};
        for (int i = 0; i < h.length; i++) { s.teks(1, i + 1, h[i], i == 6 ? Xlsx.HEADER_KIRI : Xlsx.HEADER); }
        int b = 2;
        for (Pemasukan p : m) {
            s.angka(b, 1, serial(p.getTanggal()), Xlsx.TANGGAL_IN);
            s.rumus(b, 2, "YEAR(A" + b + ")", p.getTanggal().getYear(), Xlsx.ANGKA);
            s.rumus(b, 3, "MONTH(A" + b + ")", p.getTanggal().getMonthValue(), Xlsx.ANGKA);
            s.teks(b, 4, p.getIdTransaksi(), Xlsx.TEKS_IN);
            s.angka(b, 5, p.getNomor(), Xlsx.ANGKA_IN);
            s.angka(b, 6, serial(p.getWaktu()), Xlsx.WAKTU_IN);
            s.teks(b, 7, p.getKeterangan(), Xlsx.TEKS_IN);
            s.angka(b, 8, p.getNominal(), Xlsx.RUPIAH_IN);
            b++;
        }
        s.lebar(13, 8, 8, 16, 9, 9, 36, 18).beku(1).tinggiHeader(1).saring("A1:H" + Math.max(2, b - 1));
    }

    private static void dataPengeluaran(Xlsx.Lembar s, List<Pengeluaran> k) {
        String[] h = {"Tanggal", "Tahun", "Bulan", "ID Pengeluaran", "Nomor", "Jenis", "Keterangan", "Nominal"};
        for (int i = 0; i < h.length; i++) { s.teks(1, i + 1, h[i], i == 6 ? Xlsx.HEADER_KIRI : Xlsx.HEADER); }
        int b = 2;
        for (Pengeluaran p : k) {
            s.angka(b, 1, serial(p.getTanggal()), Xlsx.TANGGAL_IN);
            s.rumus(b, 2, "YEAR(A" + b + ")", p.getTanggal().getYear(), Xlsx.ANGKA);
            s.rumus(b, 3, "MONTH(A" + b + ")", p.getTanggal().getMonthValue(), Xlsx.ANGKA);
            s.teks(b, 4, p.getIdPengeluaran(), Xlsx.TEKS_IN);
            s.angka(b, 5, p.getNomor(), Xlsx.ANGKA_IN);
            s.teks(b, 6, p.getJenis().getSingkat(), Xlsx.TEKS_IN);
            s.teks(b, 7, p.getKeterangan(), Xlsx.TEKS_IN);
            s.angka(b, 8, p.getNominal(), Xlsx.RUPIAH_IN);
            b++;
        }
        s.lebar(13, 8, 8, 16, 9, 10, 36, 18).beku(1).tinggiHeader(1).saring("A1:H" + Math.max(2, b - 1));
    }

    /* ------------------------------------------------- rentang rumus dan hitung */
    private static final class Rng {
        final int am, ak;
        Rng(int am, int ak) { this.am = am; this.ak = ak; }
        String mTgl() { return "Pemasukan!$A$2:$A$" + am; }
        String mThn() { return "Pemasukan!$B$2:$B$" + am; }
        String mBln() { return "Pemasukan!$C$2:$C$" + am; }
        String mNom() { return "Pemasukan!$H$2:$H$" + am; }
        String kTgl() { return "Pengeluaran!$A$2:$A$" + ak; }
        String kThn() { return "Pengeluaran!$B$2:$B$" + ak; }
        String kBln() { return "Pengeluaran!$C$2:$C$" + ak; }
        String kJns() { return "Pengeluaran!$F$2:$F$" + ak; }
        String kNom() { return "Pengeluaran!$H$2:$H$" + ak; }
    }

    /** Hasil hitung satu baris ringkasan (untuk nilai di samping rumus). */
    private static final class Hit {
        long masuk, toko, pribadi; int jumlah;
        long laba() { return masuk - toko; }
        long sisa() { return laba() - pribadi; }
    }

    private interface Saring { boolean ok(LocalDate t); }

    private static Hit hitung(List<Pemasukan> m, List<Pengeluaran> k, Saring f) {
        Hit h = new Hit();
        for (Pemasukan p : m) { if (f.ok(p.getTanggal())) { h.masuk += p.getNominal(); h.jumlah++; } }
        for (Pengeluaran p : k) {
            if (f.ok(p.getTanggal())) { if (p.getJenis() == JenisPengeluaran.TOKO) { h.toko += p.getNominal(); } else { h.pribadi += p.getNominal(); } }
        }
        return h;
    }

    private static final String[] KOLOM_NILAI = {"Total pemasukan", "Pengeluaran toko", "Laba / Rugi", "Pengeluaran pribadi", "Sisa uang", "Jumlah transaksi"};

    private static void judul(Xlsx.Lembar s, String judul) {
        s.teks(1, 1, judul, Xlsx.JUDUL);
        s.teks(2, 1, "Laba / Rugi = total pemasukan - pengeluaran toko. Pengeluaran pribadi tidak dihitung sebagai biaya usaha. "
            + "Sisa uang = laba / rugi - pengeluaran pribadi. Angka dihitung otomatis dari sheet Pemasukan dan Pengeluaran.", Xlsx.CATATAN);
    }

    /** Tulis enam kolom nilai mulai kolom k0 pada baris b; krit = kriteria SUMIFS tambahan untuk pemasukan / pengeluaran. */
    private static void barisNilai(Xlsx.Lembar s, int b, int k0, Rng r, String kritM, String kritK, Hit h) {
        String C = Xlsx.huruf(k0), D = Xlsx.huruf(k0 + 1), E = Xlsx.huruf(k0 + 2), F = Xlsx.huruf(k0 + 3);
        s.rumus(b, k0, "SUMIFS(" + r.mNom() + "," + kritM + ")", h.masuk, Xlsx.RUPIAH);
        s.rumus(b, k0 + 1, "SUMIFS(" + r.kNom() + "," + kritK + "," + r.kJns() + ",\"Toko\")", h.toko, Xlsx.RUPIAH);
        s.rumus(b, k0 + 2, C + b + "-" + D + b, h.laba(), Xlsx.RUPIAH);
        s.rumus(b, k0 + 3, "SUMIFS(" + r.kNom() + "," + kritK + "," + r.kJns() + ",\"Pribadi\")", h.pribadi, Xlsx.RUPIAH);
        s.rumus(b, k0 + 4, E + b + "-" + F + b, h.sisa(), Xlsx.RUPIAH);
        s.rumus(b, k0 + 5, "COUNTIFS(" + kritM + ")", h.jumlah, Xlsx.ANGKA);
    }

    private static void barisTotal(Xlsx.Lembar s, int b, int k0, int dari, int sampai, Hit h) {
        String C = Xlsx.huruf(k0), D = Xlsx.huruf(k0 + 1), E = Xlsx.huruf(k0 + 2), F = Xlsx.huruf(k0 + 3);
        String[] kol = {C, D, null, F, null, Xlsx.huruf(k0 + 5)};
        s.rumus(b, k0, "SUM(" + C + dari + ":" + C + sampai + ")", h.masuk, Xlsx.T_RUPIAH);
        s.rumus(b, k0 + 1, "SUM(" + D + dari + ":" + D + sampai + ")", h.toko, Xlsx.T_RUPIAH);
        s.rumus(b, k0 + 2, C + b + "-" + D + b, h.laba(), Xlsx.T_RUPIAH);
        s.rumus(b, k0 + 3, "SUM(" + F + dari + ":" + F + sampai + ")", h.pribadi, Xlsx.T_RUPIAH);
        s.rumus(b, k0 + 4, E + b + "-" + F + b, h.sisa(), Xlsx.T_RUPIAH);
        s.rumus(b, k0 + 5, "SUM(" + kol[5] + dari + ":" + kol[5] + sampai + ")", h.jumlah, Xlsx.T_ANGKA);
    }

    private static void header(Xlsx.Lembar s, int b, String... awal) {
        int k = 1;
        for (String a : awal) { s.teks(b, k++, a, Xlsx.HEADER); }
        for (String n : KOLOM_NILAI) { s.teks(b, k++, n, Xlsx.HEADER); }
        s.tinggiHeader(b);
    }

    /* ------------------------------------------------------------- harian */
    private static void harian(Xlsx.Lembar s, int tahun, List<Pemasukan> m, List<Pengeluaran> k, Rng r) {
        judul(s, "Rekap Keuangan Harian Toko Anyap - " + tahun);
        header(s, 4, "Tanggal");
        TreeSet<LocalDate> tgl = new TreeSet<>();
        for (Pemasukan p : m) { tgl.add(p.getTanggal()); }
        for (Pengeluaran p : k) { tgl.add(p.getTanggal()); }
        int b = 5;
        for (LocalDate d : tgl) {
            s.angka(b, 1, serial(d), Xlsx.TANGGAL);
            Hit h = hitung(m, k, t -> t.equals(d));
            barisNilai(s, b, 2, r, r.mTgl() + ",$A" + b, r.kTgl() + ",$A" + b, h);
            b++;
        }
        if (tgl.isEmpty()) { s.teks(b, 1, "Belum ada data pada tahun " + tahun, Xlsx.CATATAN); b++; }
        else {
            s.teks(b, 1, "Total " + tahun, Xlsx.T_TEKS);
            barisTotal(s, b, 2, 5, b - 1, hitung(m, k, t -> true));
        }
        s.lebar(16, 17, 17, 17, 19, 17, 15).beku(4);
    }

    /* ------------------------------------------------------------ bulanan */
    private static void bulanan(Xlsx.Lembar s, int tahun, List<Pemasukan> m, List<Pengeluaran> k, Rng r) {
        judul(s, "Rekap Keuangan Bulanan Toko Anyap - " + tahun);
        header(s, 4, "Tahun", "No", "Bulan");
        int b = 5;
        for (int i = 1; i <= 12; i++) {
            s.angka(b, 1, tahun, Xlsx.ANGKA);
            s.angka(b, 2, i, Xlsx.ANGKA);
            s.teks(b, 3, BULAN[i - 1], Xlsx.TEKS);
            final int bln = i;
            Hit h = hitung(m, k, t -> t.getMonthValue() == bln);
            barisNilai(s, b, 4, r, r.mThn() + ",$A" + b + "," + r.mBln() + ",$B" + b, r.kThn() + ",$A" + b + "," + r.kBln() + ",$B" + b, h);
            b++;
        }
        s.teks(b, 1, "Total " + tahun, Xlsx.T_TEKS).teks(b, 2, "", Xlsx.T_TEKS).teks(b, 3, "", Xlsx.T_TEKS);
        barisTotal(s, b, 4, 5, b - 1, hitung(m, k, t -> true));
        s.lebar(10, 6, 14, 17, 17, 17, 19, 17, 15).beku(4);
    }

    /* ------------------------------------------------------------ tahunan */
    private static void tahunanSheet(Xlsx.Lembar s, List<Pemasukan> m, List<Pengeluaran> k, Rng r) {
        judul(s, "Rekap Keuangan Tahunan Toko Anyap");
        header(s, 4, "Tahun");
        TreeSet<Integer> thn = new TreeSet<>();
        for (Pemasukan p : m) { thn.add(p.getTanggal().getYear()); }
        for (Pengeluaran p : k) { thn.add(p.getTanggal().getYear()); }
        if (thn.isEmpty()) { thn.add(Waktu.hariIni().getYear()); }
        int b = 5;
        for (int y : thn) {
            s.angka(b, 1, y, Xlsx.ANGKA);
            Hit h = hitung(m, k, t -> t.getYear() == y);
            barisNilai(s, b, 2, r, r.mThn() + ",$A" + b, r.kThn() + ",$A" + b, h);
            b++;
        }
        if (thn.size() > 1) {
            s.teks(b, 1, "Semua tahun", Xlsx.T_TEKS);
            barisTotal(s, b, 2, 5, b - 1, hitung(m, k, t -> true));
        }
        s.lebar(16, 17, 17, 17, 19, 17, 15).beku(4);
    }
}
