package toko;

import java.time.LocalDate;
import java.time.LocalTime;

/** Class Pemasukan: turunan Transaksi (pewarisan). Mencatat uang masuk dari pelanggan; nominal = uang yang diterima. */
public class Pemasukan extends Transaksi {
    public Pemasukan(String idTransaksi, int nomor, LocalDate tanggal, LocalTime waktu, String metodePembayaran,
                     long nominal, String keterangan) {
        super(idTransaksi, nomor, tanggal, waktu, metodePembayaran, nominal, keterangan);
    }
}
