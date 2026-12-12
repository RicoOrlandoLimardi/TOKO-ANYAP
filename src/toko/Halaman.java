package toko;

import java.time.LocalDate;
import java.util.List;
import static toko.Html.e;
import static toko.Html.ikon;

/** Semua tampilan HTML (versi desktop). Tidak memakai JavaScript. */
public final class Halaman {
    private Halaman() { }

    private static final String[][] MENU = {
        {"beranda", "home", "Beranda"},
        {"transaksi", "in", "Catat Pemasukan"},
        {"pengeluaran", "out", "Catat Pengeluaran"},
        {"rekap", "rekap", "Rekap Keuangan"},
    };

    private static String kepala(String judul) {
        return "<!doctype html><html lang=\"id\"><head><meta charset=\"utf-8\">"
             + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
             + "<title>" + e(judul) + " - Toko Sembako Anyap</title>"
             + "<link rel=\"icon\" type=\"image/svg+xml\" href=\"/assets/logo.svg\">"
             + "<link rel=\"stylesheet\" href=\"/assets/style.css\"><script src=\"/assets/app.js\" defer></script></head>";
    }

    private static String rp(long n) { return Uang.rupiah(n); }

    /** Laba tampil biasa, rugi diberi tanda minus di depan angka. */
    private static String rpLaba(long n) { return n < 0 ? "&minus; " + Uang.rupiah(-n) : Uang.rupiah(n); }

    private static String csrf(Sesi s) {
        return "<input type=\"hidden\" name=\"csrf\" value=\"" + e(s.csrf) + "\">";
    }

    /** Kerangka halaman setelah login: menu kiri, judul dan tanggal di atas, isi di tengah. */
    private static String kerangka(Sesi s, String aktif, String judul, String sub, String chip, String galat, String isi) {
        StringBuilder b = new StringBuilder(kepala(judul));
        b.append("<body><div class=\"app\"><aside class=\"side\">")
         .append("<div class=\"brand\"><div class=\"logo\"><img src=\"/assets/logo.svg\" alt=\"\"></div><div><b>Toko Anyap</b><span>Sistem Keuangan</span></div></div>")
         .append("<div class=\"nav-label\">Menu</div><nav class=\"nav\">");
        for (String[] m : MENU) {
            b.append("<a href=\"/").append(m[0]).append("\" class=\"").append(m[0].equals(aktif) ? "on" : "").append("\">")
             .append(ikon(m[1], 20)).append(m[2]).append("</a>");
        }
        b.append("</nav><div class=\"me\"><div class=\"av\">").append(e(s.user.getNama().substring(0, 1).toUpperCase()))
         .append("</div><div><b>").append(e(s.user.getNama())).append("</b><span>Pemilik Toko</span></div></div>")
         .append("<form class=\"keluar\" method=\"post\" action=\"/logout\">").append(csrf(s))
         .append("<button type=\"submit\">").append(ikon("logout", 16)).append("Keluar</button></form></aside>")
         .append("<main class=\"main\"><div class=\"top\"><div><h1>").append(e(judul)).append("</h1><p>").append(e(sub)).append("</p></div>")
         .append(chip).append("</div>").append(isi).append("</main></div>");
        if (galat != null) {
            b.append("<div class=\"toast err\" role=\"alert\">").append(e(galat)).append("</div>");
        } else if (s.pesan != null) {
            b.append("<div class=\"toast").append(s.pesanGalat ? " err" : "").append("\" role=\"status\">").append(e(s.pesan)).append("</div>");
        }
        s.pesan = null;
        return b.append("</body></html>").toString();
    }

    private static String chipHariIni() {
        return "<div class=\"chip\">" + ikon("cal", 16) + e(Waktu.panjang(Waktu.hariIni())) + "</div>";
    }

    /** Chip tanggal di Rekap/Laba Rugi: tampilannya sama dengan chip tanggal halaman lain ("Kamis, 3 Desember 2026").
     *  Kolom tanggal asli transparan di atasnya: klik chip membuka pemilih tanggal, lalu halaman otomatis berganti (app.js). */
    private static String chipTanggal(String aksi, LocalDate tgl) {
        return "<form class=\"chip pilih\" method=\"get\" action=\"" + aksi + "\" data-tanggal title=\"Klik untuk memilih tanggal lain\">"
             + ikon("cal", 16) + "<span>" + e(Waktu.panjang(tgl)) + "</span>"
             + "<input type=\"date\" name=\"tgl\" value=\"" + tgl + "\" max=\"" + Waktu.hariIni() + "\" aria-label=\"Pilih tanggal\">"
             + "<noscript><button class=\"toggle\" type=\"submit\">Tampilkan</button></noscript></form>";
    }

    /* ------------------------------------------------------------ login */
    public static String login(Sesi s, String galat, String idLama) {
        StringBuilder b = new StringBuilder(kepala("Login"));
        b.append("<body><div class=\"login\"><section class=\"hero\">")
         .append("<div class=\"circ\" style=\"width:520px;height:520px;right:-170px;top:-150px\"></div>")
         .append("<div class=\"circ\" style=\"width:340px;height:340px;right:-60px;top:-40px\"></div>")
         .append("<div class=\"brand\"><div class=\"logo\"><img src=\"/assets/logo.svg\" alt=\"\"></div><div><b>Toko Sembako Anyap</b><span>Pencatatan dan Rekap Keuangan</span></div></div>")
         .append("<div class=\"maskot\"><img src=\"/assets/maskot.svg\" alt=\"Maskot Toko Anyap\"></div>")
         .append("<h1>Catat Pemasukan dan<br>Pengeluaran <em>Tanpa Ribet.</em></h1>")
         .append("<p>Satu tempat untuk transaksi tunai harian,<br>pengeluaran toko, dan laba rugi harian.</p></section>")
         .append("<section class=\"form\"><img class=\"hiasan\" src=\"/assets/hiasan.svg\" alt=\"\"><form class=\"box\" method=\"post\" action=\"/login\" autocomplete=\"off\">")
         .append(csrf(s))
         .append("<h2>Masuk</h2><p>Masukkan username dan password Anda.</p>")
         .append("<div class=\"field\"><label for=\"username\">Username</label><div class=\"inp\"><span style=\"color:var(--muted);display:flex\">")
         .append(ikon("user", 18)).append("</span><input id=\"username\" name=\"username\" value=\"").append(e(idLama))
         .append("\" placeholder=\"Username\" required autofocus></div></div>")
         .append("<div class=\"field\"><label for=\"password\">Password</label><div class=\"inp\"><span style=\"color:var(--muted);display:flex\">")
         .append(ikon("lock", 18)).append("</span><input id=\"password\" name=\"password\" type=\"password\" placeholder=\"Password\" required></div></div>")
         .append("<div class=\"errmsg\">").append(galat == null ? "" : e(galat)).append("</div>")
         .append("<button class=\"btn p\" style=\"width:100%\" type=\"submit\">Masuk</button></form>")
         .append("</section></div></body></html>");
        return b.toString();
    }

    /* ----------------------------------------------------------- tabel */
    private static String kosong(int kolom, String teks) {
        return "<tr><td class=\"empty\" colspan=\"" + kolom + "\">" + e(teks) + "</td></tr>";
    }

    /** Tombol Edit dan Hapus pada satu baris. Baris dikenali lewat Nomor (data hari ini). Data baris dibawa lewat atribut data-* untuk mengisi popup (app.js). */
    private static String tombolAksi(String jenis, String idTampil, int nomor, String... data) {
        StringBuilder d = new StringBuilder(" data-id=\"" + e(idTampil) + "\" data-nomor=\"" + nomor + "\"");
        for (int i = 0; i + 1 < data.length; i += 2) { d.append(" data-").append(data[i]).append("=\"").append(e(data[i + 1])).append("\""); }
        String nama = idTampil + " nomor " + nomor;
        return "<button type=\"button\" class=\"aksi-btn ed\" data-aksi=\"ubah\"" + d + " aria-label=\"Ubah " + e(nama) + "\">Edit</button>"
             + "<a class=\"aksi-btn hp\" data-aksi=\"hapus\" href=\"/hapus?jenis=" + jenis + "&amp;nomor=" + nomor + "\"" + d
             + " aria-label=\"Hapus " + e(nama) + "\">Hapus</a>";
    }

    private static String barisTrx(Pemasukan t, boolean lengkap) {
        return "<tr><td><b>" + e(t.getIdTransaksi()) + "</b></td><td>" + t.getNomor() + "</td><td>" + Waktu.jam(t.getWaktu()) + "</td>"
             + "<td>" + e(t.getKeterangan()) + "</td>"
             + "<td class=\"m\">" + rp(t.getNominal()) + "</td>"
             + (lengkap ? "<td class=\"aksi\">" + tombolAksi("transaksi", t.getIdTransaksi(), t.getNomor(), "waktu", Waktu.jam(t.getWaktu()),
                 "nominal", String.valueOf(t.getNominal()), "rp", rp(t.getNominal()), "ket", t.getKeterangan()) + "</td>" : "") + "</tr>";
    }

    /** lengkap = halaman Catat Transaksi (dengan Keterangan dan tombol Edit/Hapus); tidak lengkap = ringkas di Beranda. */
    private static String tabelTrx(List<Pemasukan> daftar, boolean lengkap, int maks) {
        StringBuilder b = new StringBuilder("<table class=\"t-trx" + (lengkap ? "" : " ringkas") + "\"><tr><th>ID Pemasukan</th><th>Nomor</th><th>Waktu</th>"
            + "<th>Keterangan</th><th>Uang diterima</th>" + (lengkap ? "<th class=\"aksi\"></th>" : "") + "</tr>");
        if (daftar.isEmpty()) { b.append(kosong(lengkap ? 6 : 5, "Belum ada pemasukan hari ini")); }
        for (int i = 0; i < daftar.size() && i < maks; i++) { b.append(barisTrx(daftar.get(i), lengkap)); }
        return b.append("</table>").toString();
    }

    /* ---------------------------------------------------------- beranda */
    /** @param minggu 7 rekap berurutan (6 hari sebelumnya, lalu hari ini sebagai elemen terakhir) */
    public static String beranda(Sesi s, List<RekapKeuangan> minggu) {
        RekapKeuangan r = minggu.get(minggu.size() - 1);
        List<Pemasukan> terbaru = new java.util.ArrayList<>(r.getPemasukan());
        java.util.Collections.reverse(terbaru);
        long laba = r.hitungLabaRugi();
        String isi = "<div class=\"grid g3\"><div class=\"card dark\"><div class=\"k2\">" + (laba >= 0 ? "Laba hari ini" : "Rugi hari ini") + "</div>"
            + "<div style=\"font-size:42px;font-weight:800;margin-top:10px;color:" + (laba >= 0 ? "#FFFFFF" : "#FFB4A2") + ";letter-spacing:-.02em\">" + rpLaba(laba) + "</div>"
            + "<div style=\"font-size:13px;color:#E3CDA6;margin-top:8px\">Pemasukan dikurangi Pengeluaran Toko</div></div>"
            + "<div class=\"card stat\"><div class=\"k\"><span class=\"dot\" style=\"background:var(--ok)\"></span>Total Pemasukan</div><div class=\"v\">"
            + rp(r.totalPemasukan()) + "</div><div class=\"n\">" + r.getPemasukan().size() + " Pemasukan</div></div>"
            + "<div class=\"card stat\"><div class=\"k\"><span class=\"dot\" style=\"background:var(--out)\"></span>Total Pengeluaran</div><div class=\"v\">"
            + rp(r.totalPengeluaran()) + "</div><div class=\"n\">" + r.getPengeluaran().size() + " Pengeluaran</div></div></div>"
            + "<div class=\"grid g-main\" style=\"margin-top:20px\"><div class=\"card\"><h2>Pemasukan Terakhir</h2><div class=\"sub\">Pemasukan yang Telah Dicatat</div>"
            + tabelTrx(terbaru, false, 3) + "</div>"
            + grafikMingguan(minggu) + "</div>"
            + bandingKemarin(minggu)
            + ringkasMingguan(minggu);
        return kerangka(s, "beranda", "Halo, " + s.user.getNama(), "Kondisi Keuangan Toko hari ini", chipHariIni(), null, isi);
    }

    private static String singkatRb(long n) {
        long a = Math.abs(n);
        String t = a >= 1000 ? (a / 1000) + "rb" : String.valueOf(a);
        return n < 0 ? "&minus;" + t : t;
    }

    private static String grafikMingguan(List<RekapKeuangan> minggu) {
        long maks = 1;
        long total = 0;
        for (RekapKeuangan h : minggu) { maks = Math.max(maks, Math.abs(h.hitungLabaRugi())); total += h.hitungLabaRugi(); }
        double skala = 100.0 / maks;
        StringBuilder b = new StringBuilder("<div class=\"card grafik\"><h2>Laba/Rugi selama 7 Hari Terakhir</h2><div class=\"sub\">Tren Laba/Rugi Harian Toko</div><div class=\"gf-bars\">");
        for (int i = 0; i < minggu.size(); i++) {
            RekapKeuangan h = minggu.get(i);
            long v = h.hitungLabaRugi();
            boolean hariIni = i == minggu.size() - 1;
            int tinggi = v == 0 ? 0 : (int) Math.max(3, Math.min(Math.abs(v) * skala, v > 0 ? 100 : 24));
            b.append("<div class=\"gf-col\"><div class=\"gf-atas\">");
            if (v > 0) { b.append("<span class=\"gf-nilai pos\">").append(singkatRb(v)).append("</span><i class=\"b-pos\" style=\"height:").append(tinggi).append("px\"></i>"); }
            b.append("</div><div class=\"gf-bawah\">");
            if (v < 0) { b.append("<i class=\"b-neg\" style=\"height:").append(tinggi).append("px\"></i><span class=\"gf-nilai neg\">").append(singkatRb(v)).append("</span>"); }
            else if (v == 0) { b.append("<span class=\"gf-nilai\">0</span>"); }
            b.append("</div><div class=\"gf-hr").append(hariIni ? " ini" : "").append("\">")
             .append(hariIni ? "Hari ini" : Waktu.singkat(h.getTanggal())).append("</div></div>");
        }
        return b.append("</div><div class=\"total7\"><span>Total 7 hari</span><b class=\"").append(total >= 0 ? "pos" : "neg").append("\">")
                .append(rpLaba(total)).append("</b></div></div>").toString();
    }

    private static String bandingKemarin(List<RekapKeuangan> minggu) {
        long kini = minggu.get(minggu.size() - 1).hitungLabaRugi();
        long lalu = minggu.get(minggu.size() - 2).hitungLabaRugi();
        long selisih = kini - lalu;
        String arah = selisih > 0 ? "naik" : "turun";
        String ikon = selisih > 0 ? "&#9650;" : (selisih < 0 ? "&#9660;" : "&#8212;");
        String kelas = selisih >= 0 ? "naik" : "turun";
        String judul = selisih == 0 ? "Laba hari ini sama dengan kemarin"
            : "Laba hari ini " + arah + " <span class=\"" + (selisih > 0 ? "pos" : "neg") + "\">" + rp(Math.abs(selisih)) + "</span>";
        return "<div class=\"card banding\" style=\"margin-top:20px\"><div class=\"ik " + kelas + "\">" + ikon + "</div>"
            + "<div class=\"tk\"><div class=\"k\">Dibanding kemarin</div><div class=\"j\">" + judul + "</div></div>"
            + "<div class=\"kv\"><div><div class=\"k\">Kemarin</div><b class=\"" + (lalu >= 0 ? "pos" : "neg") + "\">" + rpLaba(lalu) + "</b></div>"
            + "<span class=\"pnh\"><svg width=\"40\" height=\"20\" viewBox=\"0 0 40 20\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\" stroke-linecap=\"round\" stroke-linejoin=\"round\" aria-hidden=\"true\"><path d=\"M2 10H37\"/><path d=\"M29 3l8 7-8 7\"/></svg></span>"
            + "<div class=\"kn\"><div class=\"k\">Hari ini</div><b class=\"" + (kini >= 0 ? "pos" : "neg") + "\">" + rpLaba(kini) + "</b></div></div></div>";
    }

    private static String ringkasMingguan(List<RekapKeuangan> minggu) {
        RekapKeuangan terbaik = minggu.get(0);
        long total = 0;
        int rugi = 0;
        for (RekapKeuangan h : minggu) {
            long v = h.hitungLabaRugi();
            total += v;
            if (v < 0) { rugi++; }
            if (v > terbaik.hitungLabaRugi()) { terbaik = h; }
        }
        long rata = Math.round((double) total / minggu.size());
        return "<div class=\"grid g3e\" style=\"margin-top:20px\">"
            + "<div class=\"card stat\"><div class=\"k\"><span class=\"dot\" style=\"background:var(--ok)\"></span>Hari terbaik</div><div class=\"v pos\">"
            + rpLaba(terbaik.hitungLabaRugi()) + "</div><div class=\"n\">" + Waktu.hariTanggal(terbaik.getTanggal()) + "</div></div>"
            + "<div class=\"card stat\"><div class=\"k\"><span class=\"dot\" style=\"background:var(--gold2)\"></span>Rata-rata laba per hari</div><div class=\"v\">"
            + rpLaba(rata) + "</div><div class=\"n\">dari 7 hari terakhir</div></div>"
            + "<div class=\"card stat\"><div class=\"k\"><span class=\"dot\" style=\"background:var(--out)\"></span>Hari rugi</div><div class=\"v neg\">"
            + rugi + " hari</div><div class=\"n\">dari 7 hari terakhir</div></div></div>";
    }

    /* -------------------------------------------------------- transaksi */
    public static String transaksi(Sesi s, int nomorBaru, List<Pemasukan> hariIni, String uang, String ket, String galat) {
        boolean salah = galat != null;
        boolean uangKosong = salah && Uang.baca(uang) <= 0, ketKosong = salah && ket.trim().isEmpty();
        boolean wajib = uangKosong || ketKosong;
        StringBuilder b = new StringBuilder("<form class=\"card\" method=\"post\" action=\"/transaksi\" autocomplete=\"off\">");
        b.append(csrf(s)).append("<input type=\"hidden\" name=\"aksi\" value=\"simpan\">")
         .append("<h2>Data Pemasukan</h2><div class=\"grid g4\" style=\"margin-bottom:20px\">")
         .append("<div class=\"field\"><label>ID Pemasukan</label><div class=\"inp ro\">").append(e(Pemasukan.idUntuk(Waktu.hariIni()))).append("</div></div>")
         .append("<div class=\"field\"><label>Nomor</label><div class=\"inp ro\">").append(nomorBaru).append("</div></div>")
         .append("<div class=\"field\"><label>Tanggal</label><div class=\"inp ro\">").append(Waktu.slash(Waktu.hariIni())).append("</div></div>")
         .append("<div class=\"field\"><label>Metode Pembayaran</label><div class=\"inp ro\">Tunai</div></div></div>")
         .append("<div class=\"field\" style=\"margin-bottom:18px\"><label for=\"uang\">Uang yang Masuk</label><div class=\"inp big").append(salah && Uang.baca(uang) <= 0 ? " err" : "")
         .append("\"><span class=\"pre\">Rp</span><input id=\"uang\" name=\"uang\" inputmode=\"numeric\" placeholder=\"0\" data-rupiah value=\"")
         .append(e(uang)).append("\" autofocus></div></div>")
         .append("<div class=\"field\"><label for=\"ket\">Keterangan</label><div class=\"inp").append(salah && ket.trim().isEmpty() ? " err" : "")
         .append("\"><input id=\"ket\" name=\"keterangan\" maxlength=\"80\" placeholder=\"Contoh: Pesanan brownies Bu Sari\" value=\"").append(e(ket)).append("\"></div>")
         .append("<div class=\"hint").append(salah ? " err" : "").append("\">").append(salah && !wajib ? e(galat) : "").append("</div></div>")
         .append("<div class=\"actions\"><button class=\"btn p\" type=\"submit\">").append(ikon("check", 18)).append("Simpan</button>")
         .append("<a class=\"btn g\" href=\"/transaksi\">Batal</a></div></form>")
         .append("<div class=\"card\" style=\"margin-top:20px\"><h2>Pemasukan Hari Ini</h2>")
         .append(tabelTrx(hariIni, true, Integer.MAX_VALUE)).append("</div>").append(popup(s, false))
         .append(wajib ? popupWajib(uangKosong, ketKosong, "Uang", ketKosong ? "ket" : "uang") : "");
        return kerangka(s, "transaksi", "Catat Pemasukan", "Catat Uang yang Masuk", chipHariIni(), null, b.toString());
    }

    /* ------------------------------------------------------ pengeluaran */
    public static String pengeluaran(Sesi s, int nomorBaru, JenisPengeluaran jenis, RekapKeuangan hariIni,
                                     String nominal, String keterangan, String galat) {
        boolean salah = galat != null;
        boolean uangKosong = salah && Uang.baca(nominal) <= 0, ketKosong = salah && keterangan.trim().isEmpty();
        boolean wajib = uangKosong || ketKosong;
        long toko = hariIni.totalPengeluaranToko(), pribadi = hariIni.totalPengeluaranPribadi();
        String idToko = JenisPengeluaran.TOKO.idUntuk(Waktu.hariIni()), idPribadi = JenisPengeluaran.PRIBADI.idUntuk(Waktu.hariIni());
        String idTampil = jenis == JenisPengeluaran.PRIBADI ? idPribadi : idToko;
        StringBuilder b = new StringBuilder("<form class=\"card\" method=\"post\" action=\"/pengeluaran\" autocomplete=\"off\">");
        b.append(csrf(s)).append("<input type=\"hidden\" name=\"aksi\" value=\"simpan\">")
         .append("<h2>Data Pengeluaran</h2><div class=\"grid g4\" style=\"margin-bottom:20px\">")
         .append("<div class=\"field\"><label>ID Pengeluaran</label><div class=\"inp ro\" id=\"id-pengeluaran\" data-id-toko=\"").append(e(idToko))
         .append("\" data-id-pribadi=\"").append(e(idPribadi)).append("\">").append(e(idTampil)).append("</div></div>")
         .append("<div class=\"field\"><label>Nomor</label><div class=\"inp ro\">").append(nomorBaru).append("</div></div>")
         .append("<div class=\"field\"><label>Tanggal</label><div class=\"inp ro\">").append(Waktu.slash(Waktu.hariIni())).append("</div></div>")
         .append("<div class=\"field\"><label for=\"jenis\">Jenis Pengeluaran</label><div class=\"inp pilihan\"><select id=\"jenis\" name=\"jenis\">");
        for (JenisPengeluaran j : JenisPengeluaran.values()) {
            b.append("<option value=\"").append(j.getKode()).append("\"").append(j == jenis ? " selected" : "").append(">")
             .append(e(j.getNama())).append("</option>");
        }
        b.append("</select></div></div></div>")
         .append("<div class=\"field\" style=\"margin-bottom:18px\"><label for=\"nominal\">Uang yang Keluar</label><div class=\"inp big").append(salah && Uang.baca(nominal) <= 0 ? " err" : "")
         .append("\"><span class=\"pre\">Rp</span><input id=\"nominal\" name=\"nominal\" inputmode=\"numeric\" placeholder=\"0\" data-rupiah value=\"").append(e(nominal)).append("\" autofocus></div></div>")
         .append("<div class=\"field\"><label for=\"ket\">Keterangan</label><div class=\"inp").append(salah && keterangan.trim().isEmpty() ? " err" : "")
         .append("\"><input id=\"ket\" name=\"keterangan\" maxlength=\"80\" placeholder=\"Contoh: Beli plastik kresek\" value=\"").append(e(keterangan)).append("\"></div>")
         .append("<div class=\"hint err\">").append(salah && !wajib ? e(galat) : "").append("</div></div>")
         .append("<div class=\"actions\"><button class=\"btn p\" type=\"submit\">").append(ikon("check", 18)).append("Simpan</button>")
         .append("<a class=\"btn g\" href=\"/pengeluaran\">Batal</a></div></form>")
         .append("<div class=\"card\" style=\"margin-top:20px\"><h2>Pengeluaran Hari Ini</h2><div class=\"sub\">Total ").append(rp(toko + pribadi)).append(" dari ")
         .append(hariIni.getPengeluaran().size()).append(" pengeluaran &middot; Toko ").append(rp(toko)).append(" &middot; Pribadi ").append(rp(pribadi))
         .append("</div><table class=\"t-pgl\"><tr><th>ID Pengeluaran</th><th>Nomor</th><th>Jenis</th><th>Keterangan</th><th>Nominal</th><th class=\"aksi\"></th></tr>");
        if (hariIni.getPengeluaran().isEmpty()) { b.append(kosong(6, "Belum ada pengeluaran hari ini")); }
        for (Pengeluaran p : hariIni.getPengeluaran()) {
            b.append("<tr><td><b>").append(e(p.getIdPengeluaran())).append("</b></td><td>").append(p.getNomor()).append("</td><td>").append(pilJenis(p.getJenis())).append("</td><td>")
             .append(e(p.getKeterangan())).append("</td><td class=\"m\">").append(rp(p.getNominal())).append("</td><td class=\"aksi\">")
             .append(tombolAksi("pengeluaran", p.getIdPengeluaran(), p.getNomor(), "jenis", p.getJenis().getNama(), "nominal", String.valueOf(p.getNominal()),
                 "rp", rp(p.getNominal()), "ket", p.getKeterangan())).append("</td></tr>");
        }
        b.append("</table></div>").append(popup(s, true)).append(wajib ? popupWajib(uangKosong, ketKosong, "Nominal", ketKosong ? "ket" : "nominal") : "");
        // Kesalahan isian sudah tampil di bawah kolom; tidak perlu toast kedua.
        return kerangka(s, "pengeluaran", "Catat Pengeluaran", "Catat Uang yang Dikeluarkan untuk Keperluan Toko dan Keperluan Pribadi", chipHariIni(), null, b.toString());
    }

    /** Popup kecil (gaya Edit/Hapus) saat isian wajib belum diisi. idFokus = kolom yang disorot setelah popup ditutup. */
    private static String popupWajib(boolean uangKosong, boolean ketKosong, String namaUang, String idFokus) {
        String judul, isi;
        if (uangKosong && ketKosong) { judul = "Isian belum lengkap"; isi = namaUang + " dan keterangan wajib diisi sebelum disimpan."; }
        else if (ketKosong) { judul = "Keterangan belum diisi"; isi = "Isi keterangan lebih dulu, lalu simpan lagi."; }
        else { judul = namaUang + " belum diisi"; isi = "Isi " + namaUang.toLowerCase() + " lebih dulu, lalu simpan lagi."; }
        return "<div class=\"pop-ov\" id=\"ov-wajib\" data-fokus=\"" + idFokus + "\"><div class=\"pop c\" role=\"alertdialog\" aria-modal=\"true\" aria-labelledby=\"jud-wajib\">"
            + "<div class=\"pop-ic\">!</div><h3 id=\"jud-wajib\">" + judul + "</h3><div class=\"pop-s\" style=\"margin-bottom:0\">" + isi + "</div>"
            + "<div class=\"pop-btns\"><button type=\"button\" class=\"pop-bt p\" data-tutup-wajib>Oke</button></div></div></div>";
    }

    private static String pilJenis(JenisPengeluaran j) {
        return "<span class=\"pill " + (j == JenisPengeluaran.TOKO ? "toko" : "pribadi") + "\">" + e(j.getSingkat()) + "</span>";
    }

    /* ------------------------------------------------------ popup */
    /** Popup Ubah dan Hapus (tersembunyi; dibuka oleh app.js saat tombol Edit/Hapus diklik). Tinggi kedua popup sama. */
    private static String popup(Sesi s, boolean pengeluaran) {
        String url = pengeluaran ? "/pengeluaran" : "/transaksi";
        String objek = pengeluaran ? "pengeluaran" : "transaksi";
        String nm = pengeluaran ? "Pengeluaran" : "Transaksi";
        String tinggi = "style=\"height:488px\"";
        String tgl = e(Waktu.slash(Waktu.hariIni()));
        StringBuilder b = new StringBuilder();
        // ---- popup ubah
        b.append("<div class=\"pop-ov\" id=\"ov-ubah\" hidden><form class=\"pop\" method=\"post\" action=\"").append(url).append("\" ").append(tinggi)
         .append(" autocomplete=\"off\" role=\"dialog\" aria-modal=\"true\" aria-labelledby=\"jud-ubah\">").append(csrf(s))
         .append("<input type=\"hidden\" name=\"aksi\" value=\"ubah\"><input type=\"hidden\" name=\"nomor\">")
         .append("<h3 id=\"jud-ubah\">Ubah ").append(nm).append("</h3>")
         .append("<div class=\"pop-s\">Nominal dan keterangan bisa diubah. ID, nomor, tanggal, dan ")
         .append(pengeluaran ? "jenis" : "metode pembayaran").append(" terkunci.</div>")
         .append("<div class=\"pop-row\"><div class=\"pop-f\"><label>ID ").append(nm).append("</label><div class=\"pop-i\" data-isi=\"id\"></div></div>")
         .append("<div class=\"pop-f\"><label>Nomor</label><div class=\"pop-i\" data-isi=\"nomor\"></div></div></div>")
         .append("<div class=\"pop-row\"><div class=\"pop-f\"><label>Tanggal</label><div class=\"pop-i\">").append(tgl).append("</div></div>")
         .append("<div class=\"pop-f\"><label>").append(pengeluaran ? "Jenis" : "Metode").append("</label><div class=\"pop-i\"")
         .append(pengeluaran ? " data-isi=\"jenis\"></div></div></div>" : ">Tunai (terkunci)</div></div></div>");
        b.append("<div class=\"pop-f\"><label for=\"u-nominal\">").append(pengeluaran ? "Nominal" : "Uang yang Masuk")
         .append("</label><div class=\"pop-i aktif\"><b>Rp</b><input id=\"u-nominal\" name=\"").append(pengeluaran ? "nominal" : "uang")
         .append("\" inputmode=\"numeric\" data-rupiah data-masuk=\"nominal\" required></div></div>")
         .append("<div class=\"pop-f\"><label for=\"u-ket\">Keterangan</label><div class=\"pop-i aktif\"><input id=\"u-ket\" name=\"keterangan\" maxlength=\"80\" data-masuk=\"ket\"")
         .append(" required></div></div>");
        b.append("<div class=\"pop-btns\"><button type=\"button\" class=\"pop-bt\" data-tutup>Batal</button><button type=\"submit\" class=\"pop-bt p\">Simpan perubahan</button></div></form></div>");
        // ---- popup hapus
        b.append("<div class=\"pop-ov\" id=\"ov-hapus\" hidden><form class=\"pop c\" method=\"post\" action=\"").append(url).append("\" ").append(tinggi)
         .append(" role=\"dialog\" aria-modal=\"true\" aria-labelledby=\"jud-hapus\">").append(csrf(s))
         .append("<input type=\"hidden\" name=\"aksi\" value=\"hapus\"><input type=\"hidden\" name=\"nomor\">")
         .append("<div class=\"pop-ic\">!</div><h3 id=\"jud-hapus\">Hapus ").append(objek).append(" ini?</h3>")
         .append("<div class=\"pop-s\">Data yang sudah dihapus tidak bisa dikembalikan dan akan mengubah rekap hari ini.</div><div class=\"pop-rinci\">")
         .append("<div><span>ID</span><b data-isi=\"id\"></b></div><div><span>Nomor</span><b data-isi=\"nomor\"></b></div>");
        if (pengeluaran) {
            b.append("<div><span>Jenis</span><b data-isi=\"jenis\"></b></div><div><span>Keterangan</span><b data-isi=\"ket\"></b></div><div><span>Nominal</span><b data-isi=\"rp\"></b></div>");
        } else {
            b.append("<div><span>Waktu</span><b data-isi=\"waktu\"></b></div><div><span>Keterangan</span><b data-isi=\"ket\"></b></div><div><span>Uang yang Masuk</span><b data-isi=\"rp\"></b></div>");
        }
        return b.append("</div><div class=\"pop-btns\"><button type=\"button\" class=\"pop-bt\" data-tutup>Batal</button>")
                .append("<button type=\"submit\" class=\"pop-bt d\">Ya, hapus</button></div></form></div>").toString();
    }

    /* ------------------------------------------------------ konfirmasi */
    public static String konfirmasiHapus(Sesi s, String jenis, int nomor, String id, String uraian) {
        String url = jenis.equals("transaksi") ? "/transaksi" : "/pengeluaran";
        String isi = "<div class=\"card konfirm\"><h2>Hapus " + e(id) + " nomor " + nomor + "?</h2><div class=\"sub\">Data yang dihapus tidak bisa dikembalikan.</div><p>"
            + e(uraian) + "</p>"
            + "<form method=\"post\" action=\"" + url + "\">" + csrf(s) + "<input type=\"hidden\" name=\"aksi\" value=\"hapus\">"
            + "<input type=\"hidden\" name=\"nomor\" value=\"" + nomor + "\"><div class=\"actions\">"
            + "<button class=\"btn d\" type=\"submit\">" + ikon("trash", 18) + "Ya, hapus</button>"
            + "<a class=\"btn g\" href=\"" + url + "\">Batal</a></div></form></div>";
        return kerangka(s, jenis, "Konfirmasi Hapus", "Pastikan data yang dipilih sudah benar", chipHariIni(), null, isi);
    }

    /* ------------------------------------------------------------ rekap */
    /** Rekap Keuangan + laba rugi dalam satu halaman: rincian pemasukan dan pengeluaran, hasil akhirnya, lalu ekspor Excel.
     *  @param tahun tahun-tahun yang punya data (terbaru lebih dulu), untuk pilihan Tahun di bagian ekspor */
    public static String rekap(Sesi s, RekapKeuangan r, List<Integer> tahun) {
        StringBuilder b = new StringBuilder("<div class=\"grid g2 rekap\">");
        b.append("<div class=\"card\"><h2 class=\"judul-dot\" style=\"margin:0 0 12px\"><span class=\"dot\" style=\"background:var(--ok)\"></span>Pemasukan</h2>")
         .append("<div class=\"tbl-scroll\"><table class=\"t-masuk\"><tr><th>ID Pemasukan</th><th>No</th><th>Waktu</th><th>Keterangan</th><th>Nominal</th></tr>");
        if (r.getPemasukan().isEmpty()) { b.append(kosong(5, "Tidak ada pemasukan pada tanggal ini")); }
        for (Pemasukan t : r.getPemasukan()) {
            b.append("<tr><td><b>").append(e(t.getIdTransaksi())).append("</b></td><td>").append(t.getNomor()).append("</td><td>").append(Waktu.jam(t.getWaktu()))
             .append("</td><td>").append(e(t.getKeterangan())).append("</td><td class=\"m\">").append(rp(t.getNominal())).append("</td></tr>");
        }
        b.append("</table></div></div><div class=\"card\"><h2 class=\"judul-dot\" style=\"margin:0 0 12px\"><span class=\"dot\" style=\"background:var(--out)\"></span>Pengeluaran</h2>")
         .append("<div class=\"tbl-scroll\"><table class=\"t-keluar\"><tr><th>ID Pengeluaran</th><th>No</th><th>Jenis</th><th>Keterangan</th><th>Nominal</th></tr>");
        if (r.getPengeluaran().isEmpty()) { b.append(kosong(5, "Tidak ada pengeluaran pada tanggal ini")); }
        for (Pengeluaran p : r.getPengeluaran()) {
            b.append("<tr><td><b>").append(e(p.getIdPengeluaran())).append("</b></td><td>").append(p.getNomor()).append("</td><td>").append(pilJenis(p.getJenis()))
             .append("</td><td>").append(e(p.getKeterangan())).append("</td><td class=\"m\">").append(rp(p.getNominal())).append("</td></tr>");
        }
        b.append("</table></div></div></div>");

        long masuk = r.totalPemasukan(), toko = r.totalPengeluaranToko(), pribadi = r.totalPengeluaranPribadi();
        long laba = r.hitungLabaRugi(), sisa = r.sisaSetelahPribadi();
        boolean untung = laba > 0;
        b.append("<div class=\"grid g-form\" style=\"margin-top:20px;align-items:stretch;grid-template-columns:1.18fr 1fr\">")
         .append("<div class=\"card dark lr\"><div class=\"lr-atas\"><div class=\"k2\" style=\"letter-spacing:.1em;font-size:14px\">")
         .append(laba >= 0 ? "LABA HARI INI" : "RUGI HARI INI").append("</div><span class=\"status ").append(untung ? "untung" : laba < 0 ? "rugi" : "").append("\">")
         .append(untung ? "&#9650; Untung" : laba < 0 ? "&#9660; Rugi": "").append("</span></div>")
         .append("<div class=\"lr-angka\" style=\"color:").append(laba < 0 ? "#FFB4A2" : "#FFFFFF").append("\">").append(rpLaba(laba)).append("</div>")
         .append("<div class=\"lr-ket\">Total pemasukan dikurangi pengeluaran toko. Pengeluaran pribadi tidak dihitung sebagai biaya usaha.</div></div>")
         .append("<div class=\"card\"><h2>Rincian Perhitungan</h2><div class=\"stack\" style=\"gap:14px;margin-top:10px\">")
         .append("<div class=\"row2\"><span>Total Pemasukan <span style=\"color:var(--muted)\">(").append(r.getPemasukan().size())
         .append(" transaksi)</span></span><b class=\"pos\">").append(rp(masuk)).append("</b></div>")
         .append("<div class=\"row2\"><span>Pengeluaran Toko <span style=\"color:var(--muted)\">(").append(r.jumlahPengeluaran(JenisPengeluaran.TOKO))
         .append(" pengeluaran)</span></span><b class=\"neg\">&minus; ").append(rp(toko)).append("</b></div>")
         .append("<div class=\"luar\"><div class=\"luar-j\">DI LUAR LABA RUGI</div>")
         .append("<div class=\"row2\"><span>Pengeluaran Pribadi <span style=\"color:var(--muted)\">(").append(r.jumlahPengeluaran(JenisPengeluaran.PRIBADI))
         .append(")</span></span><b class=\"neg\">&minus; ").append(rp(pribadi)).append("</b></div>")
         .append("<div class=\"row2\" style=\"margin:0\"><span>Sisa Uang Setelah Pengeluaran Pribadi</span><b>").append(rpLaba(sisa)).append("</b></div></div>")
         .append("</div></div></div>")
         .append(barEkspor(r.getTanggal(), tahun));
        return kerangka(s, "rekap", "Rekap Keuangan", "Rincian Pemasukan, Pengeluaran, dan Laba/Rugi pada Tanggal Terpilih",
                chipTanggal("/rekap", r.getTanggal()), null, b.toString());
    }

    /* --------------------------------------------------------- ekspor excel */
    private static String pilihan(String nama, String label, String nilaiAwal, String teksAwal, String[][] item) {
        StringBuilder b = new StringBuilder("<div class=\"dd\" data-dd=\"" + nama + "\" style=\"" + (nama.equals("data") ? "margin-left:auto;width:190px" : "width:130px") + "\">")
            .append("<input type=\"hidden\" name=\"").append(nama).append("\" value=\"").append(e(nilaiAwal)).append("\">")
            .append("<button type=\"button\" class=\"sel\" aria-haspopup=\"listbox\" aria-expanded=\"false\"><span><span class=\"pf\">").append(label)
            .append("</span><b>").append(e(teksAwal)).append("</b></span>").append(ikon("chev", 16)).append("</button>")
            .append("<div class=\"ddm\" role=\"listbox\" hidden>");
        for (String[] it : item) {
            b.append("<button type=\"button\" role=\"option\" class=\"mi").append(it[0].equals(nilaiAwal) ? " on" : "").append("\" data-nilai=\"").append(e(it[0]))
             .append("\" data-teks=\"").append(e(it[1])).append("\"><b>").append(e(it[1])).append("</b>")
             .append(it.length > 2 ? "<span>" + e(it[2]) + "</span>" : "").append("</button>");
        }
        return b.append("</div></div>").toString();
    }

    /** Pilihan tahun berbentuk kotak kalender tahun (12 tahun per halaman); isinya digambar app.js saat dibuka. */
    private static String pilihanTahun(int awal, int skrg) {
        return "<div class=\"dd\" data-dd=\"tahun\" style=\"width:130px\"><input type=\"hidden\" name=\"tahun\" value=\"" + awal + "\">"
            + "<button type=\"button\" class=\"sel\" aria-haspopup=\"dialog\" aria-expanded=\"false\"><span><span class=\"pf\">Tahun</span><b>" + awal + "</b></span>"
            + ikon("chev", 16) + "</button><div class=\"ddm thn\" hidden data-skrg=\"" + skrg + "\"></div></div>";
    }

    /** Garis ekspor Excel selebar halaman, di bawah Laba hari ini dan Rincian perhitungan. */
    private static String barEkspor(LocalDate tgl, List<Integer> tahun) {
        int awal = tahun.contains(tgl.getYear()) ? tgl.getYear() : tahun.get(0);
        String[][] data = {
            {"harian", "Harian", "Satu baris per tanggal yang punya data"},
            {"bulanan", "Bulanan", "Januari sampai Desember, per tahun"},
            {"tahunan", "Tahunan", "Satu baris per tahun"}};
        return "<form class=\"card ekspor\" method=\"get\" action=\"/ekspor\" data-ekspor>"
            + "<div class=\"exi\">" + ikon("sheet", 20) + "</div>"
            + "<div class=\"bt\"><b>Ekspor ke Excel</b><span>Rekap_Keuangan_Toko_Anyap.xlsx</span></div>"
            + pilihan("data", "Data", "bulanan", "Bulanan", data)
            + pilihanTahun(awal, Waktu.hariIni().getYear())
            + "<button class=\"exbtn\" type=\"submit\">" + ikon("out", 18) + "Ekspor Excel</button></form>";
    }
}