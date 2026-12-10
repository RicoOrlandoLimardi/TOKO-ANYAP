package toko;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Akses data. Implementasi: PenyimpananJdbc (MySQL) dan PenyimpananFile (file teks di folder data/).
 * Baris transaksi/pengeluaran dikenali lewat tanggal + Nomor (urutan pada hari itu).
 */
public interface Penyimpanan {
    User cariUser(String username) throws Exception;

    /** Simpan Transaksi (Pemasukan): uang yang diterima dari pelanggan. ID = TRX-yyMMdd, Nomor = urutan berikutnya hari itu. */
    Pemasukan simpanPemasukan(int idUser, long uangDiterima, String keterangan, LocalDate tgl, LocalTime waktu) throws Exception;

    /** Hapus transaksi bernomor tsb hanya jika tanggalnya = hariIni. */
    boolean hapusTransaksi(int nomor, LocalDate hariIni) throws Exception;

    /** Ubah nominal dan keterangan transaksi bernomor tsb hanya jika tanggalnya = hariIni. */
    boolean ubahTransaksi(int nomor, long nominalBaru, String keteranganBaru, LocalDate hariIni) throws Exception;

    Pengeluaran simpanPengeluaran(int idUser, long nominal, String keterangan, JenisPengeluaran jenis, LocalDate tgl) throws Exception;

    /** Hapus pengeluaran bernomor tsb hanya jika tanggalnya = hariIni. */
    boolean hapusPengeluaran(int nomor, LocalDate hariIni) throws Exception;

    /** Ubah nominal dan keterangan pengeluaran bernomor tsb hanya jika tanggalnya = hariIni. */
    boolean ubahPengeluaran(int nomor, long nominalBaru, String keteranganBaru, LocalDate hariIni) throws Exception;

    /** Rekap satu tanggal; daftar diurutkan dari Nomor 1 ke bawah. */
    RekapKeuangan rekap(LocalDate tgl) throws Exception;

    /** Nomor transaksi berikut untuk tanggal tsb (mulai 1 tiap hari). */
    int nomorTransaksiBerikut(LocalDate tgl) throws Exception;

    /** Nomor pengeluaran berikut untuk tanggal tsb (mulai 1 tiap hari; toko dan pribadi satu urutan). */
    int nomorPengeluaranBerikut(LocalDate tgl) throws Exception;

    /** Seluruh data semua tanggal (untuk ekspor Excel), urut tanggal lalu Nomor. */
    List<Pemasukan> semuaPemasukan() throws Exception;

    List<Pengeluaran> semuaPengeluaran() throws Exception;
}
