package toko;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hash password dengan PBKDF2 (bawaan Java, tanpa library tambahan).
 * Format yang disimpan di kolom user.password:  pbkdf2$jumlahPutaran$salt$hash  (Base64)
 *
 * Membuat hash baru untuk password lain:
 *   java -cp out toko.Sandi passwordBaru
 */
public final class Sandi {
    private static final int PUTARAN = 120000;

    private Sandi() { }

    public static String buatHash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] h = pbkdf2(password, salt, PUTARAN);
        return "pbkdf2$" + PUTARAN + "$" + Base64.getEncoder().encodeToString(salt) + "$" + Base64.getEncoder().encodeToString(h);
    }

    public static boolean cocok(String password, String tersimpan) {
        try {
            String[] p = tersimpan.split("\\$");
            if (p.length != 4 || !p[0].equals("pbkdf2")) { return false; }
            byte[] salt = Base64.getDecoder().decode(p[2]);
            byte[] asli = Base64.getDecoder().decode(p[3]);
            byte[] coba = pbkdf2(password, salt, Integer.parseInt(p[1]));
            return MessageDigest.isEqual(asli, coba);
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static byte[] pbkdf2(String password, byte[] salt, int putaran) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, putaran, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Pemakaian: java -cp out toko.Sandi <password>");
            return;
        }
        System.out.println(buatHash(args[0]));
    }
}
