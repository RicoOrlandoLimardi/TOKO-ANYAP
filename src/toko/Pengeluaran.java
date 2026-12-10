package toko;

import java.time.LocalDate;

/**
 * ID Pengeluaran = PGT-yyMMdd (toko) atau PGP-yyMMdd (pribadi); Nomor = urutan pengeluaran pada hari itu (toko dan pribadi
 * dihitung satu urutan). Pasangan (ID Pengeluaran, Nomor) selalu unik.
 */
/** Class Pengeluaran: berdiri sendiri (bukan turunan Transaksi). Uang yang dikeluarkan untuk keperluan toko atau pribadi. */
public class Pengeluaran {
    private final String idPengeluaran;
    private final int nomor;
    private final LocalDate tanggal;
    private long nominal;
    private String keterangan;
    private final JenisPengeluaran jenis;

    public Pengeluaran(String idPengeluaran, int nomor, LocalDate tanggal, long nominal, String keterangan, JenisPengeluaran jenis) {
        this.idPengeluaran = idPengeluaran;
        this.nomor = nomor;
        this.tanggal = tanggal;
        this.nominal = nominal;
        this.keterangan = keterangan;
        this.jenis = jenis;
    }

    public String getIdPengeluaran() { return idPengeluaran; }
    public int getNomor() { return nomor; }
    public LocalDate getTanggal() { return tanggal; }
    public long getNominal() { return nominal; }
    public String getKeterangan() { return keterangan; }
    public JenisPengeluaran getJenis() { return jenis; }

    /** Dipakai fitur ubah data: ID, tanggal, dan jenis tetap. */
    public void setNominal(long nominal) { this.nominal = nominal; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }
}
