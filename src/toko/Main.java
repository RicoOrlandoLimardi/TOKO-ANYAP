package toko;

import java.util.TimeZone;

/** Titik awal program: java -cp "out:lib/*" toko.Main */
public class Main {
    public static void main(String[] args) throws Exception {
        TimeZone.setDefault(TimeZone.getTimeZone(Waktu.ZONA));
        Konfigurasi cfg = new Konfigurasi("config.properties");
        Penyimpanan db;
        if (cfg.penyimpanan().equals("file")) {
            db = new PenyimpananFile(cfg.folderData());
            System.out.println("Data disimpan di folder: " + cfg.folderData() + "/ (tanpa database)");
        } else {
            try {
                db = new PenyimpananJdbc(cfg.dbUrl(), cfg.dbUser(), cfg.dbPassword());
            } catch (java.sql.SQLException e) {
                System.out.println();
                System.out.println("GAGAL terhubung ke database MySQL: " + e.getMessage());
                System.out.println("Periksa:");
                System.out.println("  1. XAMPP: modul MySQL sudah Start (hijau).");
                System.out.println("  2. File database/db_toko_anyap.sql sudah diimpor lewat phpMyAdmin.");
                System.out.println("  3. File driver mysql-connector-j-x.x.x.jar ada di folder lib/.");
                System.out.println("  4. db.url, db.user, db.password di config.properties sudah benar.");
                System.exit(1);
                return;
            }
            System.out.println("Terhubung ke database MySQL.");
        }
        new Aplikasi(db).mulai(cfg.port());
    }
}
