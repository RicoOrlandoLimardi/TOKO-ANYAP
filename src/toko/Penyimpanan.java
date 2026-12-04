package toko;

import java.time.LocalDate;
import java.time.LocalTime;

/** Akses data. Implementasi: PenyimpananFile (file teks di folder data/). */
public interface Penyimpanan {
    User cariUser(String idUser) throws Exception;

    /** Simpan Transaksi (Pemasukan): uang yang diterima dari pelanggan. */
    Pemasukan simpanPemasukan(String idUser, long uangDiterima, LocalDate tgl, LocalTime waktu) throws Exception;

    /** Hapus transaksi hanya jika tanggalnya = hariIni. */
    boolean hapusTransaksi(String idTransaksi, LocalDate hariIni) throws Exception;

    Pengeluaran simpanPengeluaran(String idUser, long nominal, String keterangan, LocalDate tgl) throws Exception;

    /** Hapus pengeluaran hanya jika tanggalnya = hariIni. */
    boolean hapusPengeluaran(String idPengeluaran, LocalDate hariIni) throws Exception;

    RekapKeuangan rekap(LocalDate tgl) throws Exception;

    String idTransaksiBerikut() throws Exception;

    String idPengeluaranBerikut() throws Exception;
}
