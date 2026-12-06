package toko;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Membaca config.properties (port website, jenis penyimpanan, pengaturan database). */
public class Konfigurasi {
    private final Properties p = new Properties();

    public Konfigurasi(String file) {
        try (InputStream in = new FileInputStream(file)) {
            p.load(in);
        } catch (IOException e) {
            System.out.println("config.properties tidak ditemukan, memakai pengaturan bawaan.");
        }
    }

    /** "mysql" (bawaan) atau "file" (file teks di folder data/, tanpa database). */
    public String penyimpanan() { return p.getProperty("penyimpanan", "mysql").trim().toLowerCase(); }
    public String folderData() { return p.getProperty("data.folder", "data"); }
    public String dbUrl() {
        return p.getProperty("db.url", "jdbc:mysql://localhost:3306/db_toko_anyap?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Jakarta").trim();
    }
    public String dbUser() { return p.getProperty("db.user", "root").trim(); }
    public String dbPassword() { return p.getProperty("db.password", ""); }
    public int port() { return Integer.parseInt(p.getProperty("web.port", "8080").trim()); }
}
