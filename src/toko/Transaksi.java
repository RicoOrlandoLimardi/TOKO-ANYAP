package toko;

import java.time.LocalDate;
import java.time.LocalTime;

/** Class Transaksi (induk). Pemasukan adalah turunannya. */
public class Transaksi {
    private final String idTransaksi;
    private final LocalDate tanggal;
    private final LocalTime waktu;
    private final String metodePembayaran;
    private long nominal;

    public Transaksi(String idTransaksi, LocalDate tanggal, LocalTime waktu, String metodePembayaran, long nominal) {
        this.idTransaksi = idTransaksi;
        this.tanggal = tanggal;
        this.waktu = waktu;
        this.metodePembayaran = metodePembayaran;
        this.nominal = nominal;
    }

    public String getIdTransaksi() { return idTransaksi; }
    public LocalDate getTanggal() { return tanggal; }
    public LocalTime getWaktu() { return waktu; }
    public String getMetodePembayaran() { return metodePembayaran; }
    public long getNominal() { return nominal; }

    /** Dipakai fitur ubah data: hanya nominal yang boleh berubah, ID dan tanggal tetap. */
    public void setNominal(long nominal) { this.nominal = nominal; }
}
