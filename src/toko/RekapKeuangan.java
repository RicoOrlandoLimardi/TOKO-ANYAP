package toko;

import java.time.LocalDate;
import java.util.List;

/** Class RekapKeuangan: rekap satu tanggal. Berhubungan dengan Pengeluaran dan Transaksi (Pemasukan). */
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

    public long totalPengeluaran() {
        long t = 0;
        for (Pengeluaran p : pengeluaran) { t += p.getNominal(); }
        return t;
    }

    /** hitungSaldo(): total pemasukan dikurangi total pengeluaran. */
    public long hitungSaldo() {
        return totalPemasukan() - totalPengeluaran();
    }
}
