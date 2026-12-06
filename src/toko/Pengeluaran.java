package toko;

import java.time.LocalDate;

/** Class Pengeluaran: berdiri sendiri (bukan turunan Transaksi). Uang yang dikeluarkan untuk keperluan toko atau pribadi. */
public class Pengeluaran {
    private final String idPengeluaran;
    private final LocalDate tanggal;
    private long nominal;
    private String keterangan;
    private final JenisPengeluaran jenis;

    public Pengeluaran(String idPengeluaran, LocalDate tanggal, long nominal, String keterangan, JenisPengeluaran jenis) {
        this.idPengeluaran = idPengeluaran;
        this.tanggal = tanggal;
        this.nominal = nominal;
        this.keterangan = keterangan;
        this.jenis = jenis;
    }

    public String getIdPengeluaran() { return idPengeluaran; }
    public LocalDate getTanggal() { return tanggal; }
    public long getNominal() { return nominal; }
    public String getKeterangan() { return keterangan; }
    public JenisPengeluaran getJenis() { return jenis; }

    /** Dipakai fitur ubah data: ID, tanggal, dan jenis tetap. */
    public void setNominal(long nominal) { this.nominal = nominal; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }
}
