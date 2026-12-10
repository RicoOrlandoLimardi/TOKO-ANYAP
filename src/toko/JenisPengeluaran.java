package toko;

/**
 * Jenis pengeluaran: keperluan toko (biaya usaha, mengurangi laba) atau keperluan pribadi (di luar laba rugi).
 * Awalan ID dibedakan: PGT-yyMMdd untuk toko, PGP-yyMMdd untuk pribadi.
 */
public enum JenisPengeluaran {
    TOKO("toko", "Keperluan Toko", "Toko", "PGT"),
    PRIBADI("pribadi", "Keperluan Pribadi", "Pribadi", "PGP");

    private final String kode;      // dipakai di form
    private final String nama;      // teks pilihan
    private final String singkat;   // label di tabel
    private final String awalanId;

    JenisPengeluaran(String kode, String nama, String singkat, String awalanId) {
        this.kode = kode;
        this.nama = nama;
        this.singkat = singkat;
        this.awalanId = awalanId;
    }

    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public String getSingkat() { return singkat; }
    public String getAwalanId() { return awalanId; }

    /** ID Pengeluaran untuk satu tanggal, mis. PGT-261207. */
    public String idUntuk(java.time.LocalDate tgl) { return awalanId + "-" + Waktu.kode(tgl); }

    /** Membaca "toko" / "pribadi" (atau TOKO / PRIBADI dari database). Null jika tidak dikenal. */
    public static JenisPengeluaran dari(String s) {
        if (s == null) { return null; }
        for (JenisPengeluaran j : values()) {
            if (j.kode.equalsIgnoreCase(s.trim())) { return j; }
        }
        return null;
    }

    /** Dari awalan ID, mis. "PGP-261205" -> PRIBADI. Null jika bukan format baru. */
    public static JenisPengeluaran dariId(String id) {
        for (JenisPengeluaran j : values()) {
            if (id.startsWith(j.awalanId + "-")) { return j; }
        }
        return null;
    }
}
