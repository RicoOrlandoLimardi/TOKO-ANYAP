package toko;

import java.util.TimeZone;

/** Titik awal program: java -cp out toko.Main */
public class Main {
    public static void main(String[] args) throws Exception {
        TimeZone.setDefault(TimeZone.getTimeZone(Waktu.ZONA));
        Konfigurasi cfg = new Konfigurasi("config.properties");
        Penyimpanan db = new PenyimpananFile(cfg.folderData());
        System.out.println("Data disimpan di folder: " + cfg.folderData() + "/");
        new Aplikasi(db).mulai(cfg.port());
    }
}
