package toko;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Membaca config.properties (port website dan folder data). */
public class Konfigurasi {
    private final Properties p = new Properties();

    public Konfigurasi(String file) {
        try (InputStream in = new FileInputStream(file)) {
            p.load(in);
        } catch (IOException e) {
            System.out.println("config.properties tidak ditemukan, memakai pengaturan bawaan.");
        }
    }

    public String folderData() { return p.getProperty("data.folder", "data"); }
    public int port() { return Integer.parseInt(p.getProperty("web.port", "8080").trim()); }
}
