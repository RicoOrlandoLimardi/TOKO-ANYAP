package toko;

import java.security.SecureRandom;
import java.util.Base64;

/** Sesi satu pengguna di browser: siapa yang login, token CSRF, dan pesan singkat (flash). */
public class Sesi {
    private static final SecureRandom ACAK = new SecureRandom();

    public final String token = acak();
    public final String csrf = acak();
    public User user;           // null jika belum login
    public String pesan;        // pesan sekali tampil
    public boolean pesanGalat;

    private static String acak() {
        byte[] b = new byte[24];
        ACAK.nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }

    public void setPesan(String teks, boolean galat) {
        this.pesan = teks;
        this.pesanGalat = galat;
    }
}
