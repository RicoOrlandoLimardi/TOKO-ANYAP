package toko;

import java.time.LocalDate;
import java.time.LocalTime;

/** Class Pemasukan: turunan Transaksi (pewarisan). Mencatat uang masuk dari pelanggan; nominal = uang yang diterima. */
public class Pemasukan extends Transaksi {
    public Pemasukan(String idTransaksi, LocalDate tanggal, LocalTime waktu, String metodePembayaran, long nominal) {
        super(idTransaksi, tanggal, waktu, metodePembayaran, nominal);
    }
}
