package toko;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Class User (satu-satunya aktor: Pemilik Toko, sekaligus kasir).
 * Atribut : idUser, nama, password
 * Method  : login(), catatTransaksi(), catatPengeluaran()
 */
public class User {
    private final String idUser;
    private final String nama;
    private final String password; // hash PBKDF2, bukan teks polos

    public User(String idUser, String nama, String password) {
        this.idUser = idUser;
        this.nama = nama;
        this.password = password;
    }

    public String getIdUser() { return idUser; }
    public String getNama() { return nama; }
    public String getPasswordHash() { return password; }

    /** login(): true jika password yang diketik cocok. */
    public boolean login(String passwordDiketik) {
        return Sandi.cocok(passwordDiketik, password);
    }

    /** catatTransaksi(): mencatat Pemasukan tunai (uang yang diterima dari pelanggan). */
    public Pemasukan catatTransaksi(Penyimpanan db, long uangDiterima) throws Exception {
        return db.simpanPemasukan(idUser, uangDiterima, Waktu.hariIni(), Waktu.sekarang());
    }

    /** catatPengeluaran(): mencatat Pengeluaran untuk keperluan toko atau keperluan pribadi. */
    public Pengeluaran catatPengeluaran(Penyimpanan db, long nominal, String keterangan, JenisPengeluaran jenis) throws Exception {
        return db.simpanPengeluaran(idUser, nominal, keterangan, jenis, Waktu.hariIni());
    }
}
