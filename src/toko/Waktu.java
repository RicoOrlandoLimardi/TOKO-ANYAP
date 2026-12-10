package toko;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

/** Waktu sekarang (zona WIB) dan format tanggal bahasa Indonesia. */
public final class Waktu {
    public static final ZoneId ZONA = ZoneId.of("Asia/Jakarta");
    private static final String[] HARI = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};
    private static final String[] BULAN = {"Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli",
        "Agustus", "September", "Oktober", "November", "Desember"};

    private Waktu() { }

    public static LocalDate hariIni() { return LocalDate.now(ZONA); }

    public static LocalTime sekarang() { return LocalTime.now(ZONA).withNano(0); }

    /** Kamis, 3 Desember 2026 */
    public static String panjang(LocalDate d) {
        return HARI[d.getDayOfWeek().getValue() - 1] + ", " + d.getDayOfMonth() + " " + BULAN[d.getMonthValue() - 1] + " " + d.getYear();
    }

    /** 3 Des 2026 */
    public static String pendek(LocalDate d) {
        return d.getDayOfMonth() + " " + BULAN[d.getMonthValue() - 1].substring(0, 3) + " " + d.getYear();
    }

    /** 261207 (tahun 2 angka, bulan, tanggal): dipakai sebagai bagian ID, mis. TRX-261207 */
    public static String kode(LocalDate d) {
        return String.format("%02d%02d%02d", d.getYear() % 100, d.getMonthValue(), d.getDayOfMonth());
    }

    /** 03/12/2026 */
    public static String slash(LocalDate d) {
        return String.format("%02d/%02d/%d", d.getDayOfMonth(), d.getMonthValue(), d.getYear());
    }

    /** Sen, Sel, ... */
    public static String singkat(LocalDate d) {
        return HARI[d.getDayOfWeek().getValue() - 1].substring(0, 3);
    }

    /** Sabtu, 5 Desember */
    public static String hariTanggal(LocalDate d) {
        return HARI[d.getDayOfWeek().getValue() - 1] + ", " + d.getDayOfMonth() + " " + BULAN[d.getMonthValue() - 1];
    }

    public static String jam(LocalTime t) {
        return String.format("%02d:%02d", t.getHour(), t.getMinute());
    }
}
