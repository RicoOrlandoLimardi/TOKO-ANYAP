package toko;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Class Transaksi (induk). Pemasukan adalah turunannya.
 * ID Transaksi = TRX-yyMMdd (sama untuk satu hari), Nomor = urutan transaksi pada hari itu (1, 2, 3, ...).
 * Pasangan (ID Transaksi, Nomor) selalu unik.
 */
public class Transaksi {
    private final String idTransaksi;
    private final int nomor;
    private final LocalDate tanggal;
    private final LocalTime waktu;
    private final String metodePembayaran;
    private long nominal;
    private String keterangan;

    public Transaksi(String idTransaksi, int nomor, LocalDate tanggal, LocalTime waktu, String metodePembayaran,
                     long nominal, String keterangan) {
        this.idTransaksi = idTransaksi;
        this.nomor = nomor;
        this.tanggal = tanggal;
        this.waktu = waktu;
        this.metodePembayaran = metodePembayaran;
        this.nominal = nominal;
        this.keterangan = keterangan == null ? "" : keterangan;
    }

    /** ID Transaksi untuk satu tanggal, mis. TRX-261207. */
    public static String idUntuk(LocalDate tgl) { return "TRX-" + Waktu.kode(tgl); }

    public String getIdTransaksi() { return idTransaksi; }
    public int getNomor() { return nomor; }
    public LocalDate getTanggal() { return tanggal; }
    public LocalTime getWaktu() { return waktu; }
    public String getMetodePembayaran() { return metodePembayaran; }
    public long getNominal() { return nominal; }
    public String getKeterangan() { return keterangan; }

    /** Dipakai fitur ubah data: nominal dan keterangan boleh berubah; ID, nomor, tanggal tetap. */
    public void setNominal(long nominal) { this.nominal = nominal; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan == null ? "" : keterangan; }
}
