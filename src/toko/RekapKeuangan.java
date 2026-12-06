package toko;

import java.time.LocalDate;
import java.util.List;

/**
 * Class RekapKeuangan: rekap satu tanggal. Berhubungan dengan Pengeluaran dan Transaksi (Pemasukan).
 * Laba/rugi = pemasukan - pengeluaran TOKO. Pengeluaran pribadi tidak dihitung sebagai biaya usaha.
 */
public class RekapKeuangan {
    private final LocalDate tanggal;
    private final List<Pemasukan> pemasukan;
    private final List<Pengeluaran> pengeluaran;

    public RekapKeuangan(LocalDate tanggal, List<Pemasukan> pemasukan, List<Pengeluaran> pengeluaran) {
        this.tanggal = tanggal;
        this.pemasukan = pemasukan;
        this.pengeluaran = pengeluaran;
    }

    public LocalDate getTanggal() { return tanggal; }
    public List<Pemasukan> getPemasukan() { return pemasukan; }
    public List<Pengeluaran> getPengeluaran() { return pengeluaran; }

    public long totalPemasukan() {
        long t = 0;
        for (Pemasukan p : pemasukan) { t += p.getNominal(); }
        return t;
    }

    /** Total pengeluaran satu jenis (toko atau pribadi). */
    public long totalPengeluaran(JenisPengeluaran jenis) {
        long t = 0;
        for (Pengeluaran p : pengeluaran) { if (p.getJenis() == jenis) { t += p.getNominal(); } }
        return t;
    }

    public int jumlahPengeluaran(JenisPengeluaran jenis) {
        int n = 0;
        for (Pengeluaran p : pengeluaran) { if (p.getJenis() == jenis) { n++; } }
        return n;
    }

    public long totalPengeluaranToko() { return totalPengeluaran(JenisPengeluaran.TOKO); }

    public long totalPengeluaranPribadi() { return totalPengeluaran(JenisPengeluaran.PRIBADI); }

    /** Semua pengeluaran (toko + pribadi). */
    public long totalPengeluaran() { return totalPengeluaranToko() + totalPengeluaranPribadi(); }

    /** hitungLabaRugi(): pemasukan dikurangi pengeluaran toko. Positif = laba, negatif = rugi. */
    public long hitungLabaRugi() {
        return totalPemasukan() - totalPengeluaranToko();
    }

    /** Sisa uang setelah pengeluaran pribadi juga dikeluarkan. */
    public long sisaSetelahPribadi() {
        return hitungLabaRugi() - totalPengeluaranPribadi();
    }
}
