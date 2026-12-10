package toko;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Class User (satu-satunya aktor: Pemilik Toko, sekaligus kasir).
 * Atribut : idUser (PK, angka), username, nama, password
 * Method  : login(), catatTransaksi(), catatPengeluaran()
 */
public class User {
    private final int idUser;
    private final String username;
    private final String nama;
    private final String password; // hash PBKDF2, bukan teks polos

    public User(int idUser, String username, String nama, String password) {
        this.idUser = idUser;
        this.username = username;
        this.nama = nama;
        this.password = password;
    }

    public int getIdUser() { return idUser; }
    public String getUsername() { return username; }
    public String getNama() { return nama; }
    public String getPasswordHash() { return password; }

    /** login(): true jika password yang diketik cocok. */
    public boolean login(String passwordDiketik) {
        return Sandi.cocok(passwordDiketik, password);
    }

    /** catatTransaksi(): mencatat Pemasukan tunai (uang yang diterima dari pelanggan). */
    public Pemasukan catatTransaksi(Penyimpanan db, long uangDiterima, String keterangan) throws Exception {
        return db.simpanPemasukan(idUser, uangDiterima, keterangan, Waktu.hariIni(), Waktu.sekarang());
    }

    /** catatPengeluaran(): mencatat Pengeluaran untuk keperluan toko atau keperluan pribadi. */
    public Pengeluaran catatPengeluaran(Penyimpanan db, long nominal, String keterangan, JenisPengeluaran jenis) throws Exception {
        return db.simpanPengeluaran(idUser, nominal, keterangan, jenis, Waktu.hariIni());
    }
}
