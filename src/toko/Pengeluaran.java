package toko;

import java.time.LocalDate;

/** Class Pengeluaran: berdiri sendiri (bukan turunan Transaksi). Isinya uang kembalian ke pelanggan. */
public class Pengeluaran {
    private final String idPengeluaran;
    private final LocalDate tanggal;
    private final long nominal;
    private final String keterangan;

    public Pengeluaran(String idPengeluaran, LocalDate tanggal, long nominal, String keterangan) {
        this.idPengeluaran = idPengeluaran;
        this.tanggal = tanggal;
        this.nominal = nominal;
        this.keterangan = keterangan;
    }

    public String getIdPengeluaran() { return idPengeluaran; }
    public LocalDate getTanggal() { return tanggal; }
    public long getNominal() { return nominal; }
    public String getKeterangan() { return keterangan; }
}
