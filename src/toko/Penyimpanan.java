package toko;

import java.time.LocalDate;
import java.time.LocalTime;

/** Akses data. Implementasi: PenyimpananJdbc (MySQL) dan PenyimpananFile (file teks di folder data/). */
public interface Penyimpanan {
    User cariUser(String idUser) throws Exception;

    /** Simpan Transaksi (Pemasukan): uang yang diterima dari pelanggan. */
    Pemasukan simpanPemasukan(String idUser, long uangDiterima, LocalDate tgl, LocalTime waktu) throws Exception;

    /** Hapus transaksi hanya jika tanggalnya = hariIni. */
    boolean hapusTransaksi(String idTransaksi, LocalDate hariIni) throws Exception;

    /** Ubah nominal transaksi hanya jika tanggalnya = hariIni. */
    boolean ubahTransaksi(String idTransaksi, long nominalBaru, LocalDate hariIni) throws Exception;

    Pengeluaran simpanPengeluaran(String idUser, long nominal, String keterangan, JenisPengeluaran jenis, LocalDate tgl) throws Exception;

    /** Hapus pengeluaran hanya jika tanggalnya = hariIni. */
    boolean hapusPengeluaran(String idPengeluaran, LocalDate hariIni) throws Exception;

    /** Ubah nominal dan keterangan pengeluaran hanya jika tanggalnya = hariIni. */
    boolean ubahPengeluaran(String idPengeluaran, long nominalBaru, String keteranganBaru, LocalDate hariIni) throws Exception;

    RekapKeuangan rekap(LocalDate tgl) throws Exception;

    /** ID berikut untuk tanggal tsb, format TRX-yyyyMMdd-nnn (nomor urut mulai 001 tiap hari). */
    String idTransaksiBerikut(LocalDate tgl) throws Exception;

    /** ID berikut untuk jenis dan tanggal tsb: PGT-yyyyMMdd-nnn (toko) atau PGP-yyyyMMdd-nnn (pribadi). Nomor urut dihitung terpisah per jenis, mulai 001 tiap hari. */
    String idPengeluaranBerikut(JenisPengeluaran jenis, LocalDate tgl) throws Exception;
}
