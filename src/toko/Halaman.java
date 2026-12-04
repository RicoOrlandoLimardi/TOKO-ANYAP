package toko;

import static toko.Html.e;
import static toko.Html.ikon;

import java.time.LocalDate;
import java.util.List;

/** Semua tampilan HTML (versi desktop). Tidak memakai JavaScript. */
public final class Halaman {
    private Halaman() { }

    private static final String[][] MENU = {
        {"beranda", "home", "Beranda"},
        {"transaksi", "in", "Catat Transaksi"},
        {"pengeluaran", "out", "Catat Pengeluaran"},
        {"rekap", "rekap", "Rekap Harian"},
        {"saldo", "saldo", "Saldo Harian"},
    };

    private static String kepala(String judul) {
        return "<!doctype html><html lang=\"id\"><head><meta charset=\"utf-8\">"
             + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
             + "<title>" + e(judul) + " - Toko Sembako Anyap</title>"
             + "<link rel=\"icon\" type=\"image/svg+xml\" href=\"/assets/logo.svg\">"
             + "<link rel=\"stylesheet\" href=\"/assets/style.css\"><script src=\"/assets/app.js\" defer></script></head>";
    }

    private static String rp(long n) { return Uang.rupiah(n); }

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

    /** Chip tanggal di Rekap/Saldo: tampilannya sama dengan chip tanggal halaman lain ("Kamis, 3 Desember 2026").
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
         .append("<h1>Catat uang masuk dan<br>kembalian <em>tanpa ribet.</em></h1>")
         .append("<p>Satu tempat untuk transaksi tunai harian,<br>uang kembalian, dan rekap saldo toko.</p></section>")
         .append("<section class=\"form\"><form class=\"box\" method=\"post\" action=\"/login\" autocomplete=\"off\">")
         .append(csrf(s))
         .append("<h2>Masuk</h2><p>Masukkan username dan password Anda.</p>")
         .append("<div class=\"field\"><label for=\"username\">Username</label><div class=\"inp\"><span style=\"color:var(--muted);display:flex\">")
         .append(ikon("user", 18)).append("</span><input id=\"username\" name=\"username\" value=\"").append(e(idLama))
         .append("\" placeholder=\"anyap\" required autofocus></div></div>")
         .append("<div class=\"field\"><label for=\"password\">Password</label><div class=\"inp\"><span style=\"color:var(--muted);display:flex\">")
         .append(ikon("lock", 18)).append("</span><input id=\"password\" name=\"password\" type=\"password\" placeholder=\"Password\" required></div></div>")
         .append("<div class=\"errmsg\">").append(galat == null ? "" : e(galat)).append("</div>")
         .append("<button class=\"btn p\" style=\"width:100%\" type=\"submit\">Masuk</button>")
         .append("<div class=\"tip\">Akun demo: <b>anyap</b> / <b>anyap123</b></div></form></section></div></body></html>");
        return b.toString();
    }

    /* ----------------------------------------------------------- tabel */
    private static String kosong(int kolom, String teks) {
        return "<tr><td class=\"empty\" colspan=\"" + kolom + "\">" + e(teks) + "</td></tr>";
    }

    private static String tombolHapus(String jenis, String id) {
        return "<a class=\"hapus\" href=\"/hapus?jenis=" + jenis + "&amp;id=" + e(id) + "\" title=\"Hapus " + e(id)
             + "\" aria-label=\"Hapus " + e(id) + "\">Hapus</a>";
    }

    private static String barisTrx(Pemasukan t, boolean denganHapus) {
        return "<tr><td><b>" + e(t.getIdTransaksi()) + "</b></td><td>" + Waktu.jam(t.getWaktu()) + "</td><td class=\"r m\">"
             + rp(t.getNominal()) + "</td>"
             + (denganHapus ? "<td class=\"aksi\">" + tombolHapus("transaksi", t.getIdTransaksi()) + "</td>" : "") + "</tr>";
    }

    private static String tabelTrx(List<Pemasukan> daftar, boolean denganHapus, int maks) {
        StringBuilder b = new StringBuilder("<table><tr><th>ID</th><th>Waktu</th><th class=\"r\">Uang diterima</th>"
            + (denganHapus ? "<th class=\"aksi\"></th>" : "") + "</tr>");
        if (daftar.isEmpty()) { b.append(kosong(denganHapus ? 4 : 3, "Belum ada transaksi hari ini")); }
        for (int i = 0; i < daftar.size() && i < maks; i++) { b.append(barisTrx(daftar.get(i), denganHapus)); }
        return b.append("</table>").toString();
    }

    /* ---------------------------------------------------------- beranda */
    public static String beranda(Sesi s, RekapKeuangan r) {
        List<Pemasukan> terbaru = new java.util.ArrayList<>(r.getPemasukan());
        java.util.Collections.reverse(terbaru);
        String isi = "<div class=\"grid g3\"><div class=\"card dark\"><div class=\"k2\">Saldo hari ini</div>"
            + "<div style=\"font-size:42px;font-weight:800;margin-top:10px;color:var(--orange);letter-spacing:-.02em\">" + rp(r.hitungSaldo()) + "</div>"
            + "<div style=\"font-size:13px;color:#B8CADF;margin-top:8px\">Uang masuk dikurangi uang kembalian</div></div>"
            + "<div class=\"card stat\"><div class=\"k\"><span class=\"dot\" style=\"background:var(--ok)\"></span>Total pemasukan</div><div class=\"v\">"
            + rp(r.totalPemasukan()) + "</div><div class=\"n\">" + r.getPemasukan().size() + " transaksi tunai</div></div>"
            + "<div class=\"card stat\"><div class=\"k\"><span class=\"dot\" style=\"background:var(--out)\"></span>Total pengeluaran</div><div class=\"v\">"
            + rp(r.totalPengeluaran()) + "</div><div class=\"n\">" + r.getPengeluaran().size() + " kembalian</div></div></div>"
            + "<div class=\"grid g-main\" style=\"margin-top:20px\"><div class=\"card\"><h2>Transaksi terakhir</h2><div class=\"sub\">Pemasukan yang baru dicatat</div>"
            + tabelTrx(terbaru, false, 3) + "</div>"
            + "<div class=\"card stack\"><h2>Aksi cepat</h2>"
            + "<a class=\"btn o left\" href=\"/transaksi\">" + ikon("plus", 18) + "Catat Transaksi Pemasukan</a>"
            + "<a class=\"btn g left\" href=\"/pengeluaran\">" + ikon("out", 18) + "Catat Pengeluaran Kembalian</a>"
            + "<a class=\"btn g left\" href=\"/rekap\">" + ikon("rekap", 18) + "Lihat Rekap Harian</a></div></div>";
        return kerangka(s, "beranda", "Halo, " + s.user.getNama(), "Posisi keuangan toko hari ini", chipHariIni(), null, isi);
    }

    /* -------------------------------------------------------- transaksi */
    public static String transaksi(Sesi s, String idBaru, List<Pemasukan> hariIni, String uang, String galat) {
        boolean salah = galat != null;
        StringBuilder b = new StringBuilder("<form class=\"card\" method=\"post\" action=\"/transaksi\" autocomplete=\"off\">");
        b.append(csrf(s)).append("<input type=\"hidden\" name=\"aksi\" value=\"simpan\">")
         .append("<h2>Data transaksi</h2><div class=\"grid g3e\" style=\"margin-bottom:20px\">")
         .append("<div class=\"field\"><label>ID Transaksi</label><div class=\"inp ro\">").append(e(idBaru)).append("</div></div>")
         .append("<div class=\"field\"><label>Tanggal</label><div class=\"inp ro\">").append(Waktu.slash(Waktu.hariIni())).append("</div></div>")
         .append("<div class=\"field\"><label>Metode Pembayaran</label><div class=\"inp ro\">Tunai (terkunci)</div></div></div>")
         .append("<div class=\"field\"><label for=\"uang\">Uang dari Pelanggan</label><div class=\"inp big").append(salah ? " err" : "")
         .append("\"><span class=\"pre\">Rp</span><input id=\"uang\" name=\"uang\" inputmode=\"numeric\" placeholder=\"0\" data-rupiah value=\"")
         .append(e(uang)).append("\" autofocus></div>")
         .append("<div class=\"hint").append(salah ? " err" : "").append("\">").append(salah ? e(galat) : "").append("</div></div>")
         .append("<div class=\"actions\"><button class=\"btn p\" type=\"submit\">").append(ikon("check", 18)).append("Simpan</button>")
         .append("<a class=\"btn g\" href=\"/transaksi\">Batal</a></div></form>")
         .append("<div class=\"card\" style=\"margin-top:20px\"><h2>Transaksi hari ini</h2>")
         .append(tabelTrx(hariIni, true, Integer.MAX_VALUE)).append("</div>");
        return kerangka(s, "transaksi", "Catat Transaksi Pemasukan", "Catat uang yang diterima dari pelanggan", chipHariIni(), null, b.toString());
    }

    /* ------------------------------------------------------ pengeluaran */
    public static String pengeluaran(Sesi s, String idBaru, RekapKeuangan hariIni, String nominal, String keterangan, String galat) {
        boolean salah = galat != null;
        long jumlah = hariIni.totalPengeluaran();
        StringBuilder b = new StringBuilder("<div class=\"grid g-form2\"><form class=\"card\" method=\"post\" action=\"/pengeluaran\" autocomplete=\"off\">");
        b.append(csrf(s)).append("<input type=\"hidden\" name=\"aksi\" value=\"simpan\">")
         .append("<h2>Pengeluaran baru</h2><div class=\"stack\" style=\"gap:18px\">")
         .append("<div class=\"field\"><label>ID Pengeluaran</label><div class=\"inp ro\">").append(e(idBaru)).append("</div></div>")
         .append("<div class=\"field\"><label>Tanggal</label><div class=\"inp ro\">").append(Waktu.slash(Waktu.hariIni())).append("</div></div>")
         .append("<div class=\"field\"><label for=\"nominal\">Nominal</label><div class=\"inp").append(salah && Uang.baca(nominal) <= 0 ? " err" : "")
         .append("\"><span class=\"pre\">Rp</span><input id=\"nominal\" name=\"nominal\" inputmode=\"numeric\" placeholder=\"0\" data-rupiah value=\"").append(e(nominal)).append("\" autofocus></div></div>")
         .append("<div class=\"field\"><label for=\"ket\">Keterangan</label><div class=\"inp").append(salah && keterangan.trim().isEmpty() ? " err" : "")
         .append("\"><input id=\"ket\" name=\"keterangan\" maxlength=\"80\" placeholder=\"Contoh: Kembalian TRX-006\" value=\"").append(e(keterangan)).append("\"></div>")
         .append("<div class=\"hint err\">").append(salah ? e(galat) : "").append("</div></div></div>")
         .append("<div class=\"actions\" style=\"margin-top:12px\"><button class=\"btn p\" type=\"submit\">Simpan Pengeluaran</button>")
         .append("<a class=\"btn g\" href=\"/pengeluaran\">Batal</a></div></form>")
         .append("<div class=\"card\"><h2>Pengeluaran hari ini</h2><div class=\"sub\">Total ").append(rp(jumlah)).append(" dari ")
         .append(hariIni.getPengeluaran().size()).append(" kembalian</div><table><tr><th>ID</th><th>Keterangan</th><th class=\"r\">Nominal</th><th class=\"aksi\"></th></tr>");
        if (hariIni.getPengeluaran().isEmpty()) { b.append(kosong(4, "Belum ada pengeluaran hari ini")); }
        for (Pengeluaran p : hariIni.getPengeluaran()) {
            b.append("<tr><td><b>").append(e(p.getIdPengeluaran())).append("</b></td><td>").append(e(p.getKeterangan()))
             .append("</td><td class=\"r m\">").append(rp(p.getNominal())).append("</td><td class=\"aksi\">")
             .append(tombolHapus("pengeluaran", p.getIdPengeluaran())).append("</td></tr>");
        }
        b.append("</table><div style=\"margin-top:16px;padding-top:14px;border-top:1.5px solid var(--line);display:flex;justify-content:space-between;font-weight:700;color:var(--navy)\">")
         .append("<span>Total pengeluaran</span><span>").append(rp(jumlah)).append("</span></div></div></div>");
        // Kesalahan isian sudah tampil di bawah kolom; tidak perlu toast kedua.
        return kerangka(s, "pengeluaran", "Catat Pengeluaran", "Uang kembalian yang diberikan kepada pelanggan", chipHariIni(), null, b.toString());
    }

    /* ------------------------------------------------------ konfirmasi */
    public static String konfirmasiHapus(Sesi s, String jenis, String id, String uraian) {
        String url = jenis.equals("transaksi") ? "/transaksi" : "/pengeluaran";
        String isi = "<div class=\"card konfirm\"><h2>Hapus " + e(id) + "?</h2><div class=\"sub\">Data yang dihapus tidak bisa dikembalikan.</div><p>"
            + e(uraian) + "</p>"
            + "<form method=\"post\" action=\"" + url + "\">" + csrf(s) + "<input type=\"hidden\" name=\"aksi\" value=\"hapus\">"
            + "<input type=\"hidden\" name=\"id\" value=\"" + e(id) + "\"><div class=\"actions\">"
            + "<button class=\"btn d\" type=\"submit\">" + ikon("trash", 18) + "Ya, hapus</button>"
            + "<a class=\"btn g\" href=\"" + url + "\">Batal</a></div></form></div>";
        return kerangka(s, jenis, "Konfirmasi Hapus", "Pastikan data yang dipilih sudah benar", chipHariIni(), null, isi);
    }

    /* ------------------------------------------------------------ rekap */
    public static String rekap(Sesi s, RekapKeuangan r) {
        StringBuilder b = new StringBuilder("<div class=\"grid g2\">");
        b.append("<div class=\"card\"><div style=\"display:flex;justify-content:space-between;align-items:center;margin-bottom:12px\"><h2 style=\"margin:0\">Pemasukan</h2>")
         .append("<span class=\"pill in\">").append(rp(r.totalPemasukan())).append("</span></div>")
         .append("<table><tr><th>ID</th><th>Waktu</th><th class=\"r\">Nominal</th></tr>");
        if (r.getPemasukan().isEmpty()) { b.append(kosong(3, "Tidak ada transaksi pada tanggal ini")); }
        for (Pemasukan t : r.getPemasukan()) {
            b.append("<tr><td><b>").append(e(t.getIdTransaksi())).append("</b></td><td>").append(Waktu.jam(t.getWaktu()))
             .append("</td><td class=\"r m\">").append(rp(t.getNominal())).append("</td></tr>");
        }
        b.append("</table></div><div class=\"card\"><div style=\"display:flex;justify-content:space-between;align-items:center;margin-bottom:12px\"><h2 style=\"margin:0\">Pengeluaran (kembalian)</h2>")
         .append("<span class=\"pill out\">").append(rp(r.totalPengeluaran())).append("</span></div>")
         .append("<table><tr><th>ID</th><th>Keterangan</th><th class=\"r\">Nominal</th></tr>");
        if (r.getPengeluaran().isEmpty()) { b.append(kosong(3, "Tidak ada pengeluaran pada tanggal ini")); }
        for (Pengeluaran p : r.getPengeluaran()) {
            b.append("<tr><td><b>").append(e(p.getIdPengeluaran())).append("</b></td><td>").append(e(p.getKeterangan()))
             .append("</td><td class=\"r m\">").append(rp(p.getNominal())).append("</td></tr>");
        }
        b.append("</table></div></div><div class=\"card sumrow\" style=\"margin-top:20px\">")
         .append("<div><div class=\"l\">Total pemasukan</div><div class=\"n pos\">").append(rp(r.totalPemasukan())).append("</div></div><div class=\"op\">&minus;</div>")
         .append("<div><div class=\"l\">Total pengeluaran</div><div class=\"n neg\">").append(rp(r.totalPengeluaran())).append("</div></div><div class=\"op\">=</div>")
         .append("<div><div class=\"l\">Saldo</div><div class=\"n\" style=\"color:var(--navy)\">").append(rp(r.hitungSaldo())).append("</div></div></div>");
        return kerangka(s, "rekap", "Rekap Harian", "Class RekapKeuangan: transaksi dan pengeluaran pada satu tanggal",
                chipTanggal("/rekap", r.getTanggal()), null, b.toString());
    }

    /* ------------------------------------------------------------ saldo */
    public static String saldo(Sesi s, RekapKeuangan r) {
        long masuk = r.totalPemasukan(), keluar = r.totalPengeluaran();
        long persenKeluar = masuk > 0 ? Math.min(100, keluar * 100 / masuk) : 0;
        String isi = "<div class=\"grid g-form\" style=\"align-items:stretch\">"
            + "<div class=\"card dark\" style=\"display:flex;flex-direction:column;justify-content:center;padding:40px\">"
            + "<div class=\"k2\" style=\"letter-spacing:.1em;font-size:14px\">Saldo akhir hari</div>"
            + "<div style=\"font-size:60px;font-weight:800;color:var(--orange);letter-spacing:-.03em;margin-top:12px;word-break:break-word\">" + rp(r.hitungSaldo()) + "</div>"
            + "<div style=\"margin-top:18px;font-size:15px;color:#D3DEEB;line-height:1.55;max-width:420px\">Saldo adalah total uang masuk dari transaksi tunai dikurangi total uang kembalian yang diberikan ke pelanggan.</div></div>"
            + "<div class=\"card\"><h2>Rincian perhitungan</h2><div class=\"sub\">" + e(Waktu.panjang(r.getTanggal())) + "</div><div class=\"stack\" style=\"gap:16px\">"
            + "<div><div class=\"row2\"><span>Total pemasukan <span style=\"color:var(--muted)\">(" + r.getPemasukan().size() + " transaksi)</span></span><b class=\"pos\">" + rp(masuk) + "</b></div>"
            + "<div class=\"bar\"><i style=\"width:" + (masuk > 0 ? 100 : 0) + "%;background:var(--ok)\"></i></div></div>"
            + "<div><div class=\"row2\"><span>Total pengeluaran <span style=\"color:var(--muted)\">(" + r.getPengeluaran().size() + " kembalian)</span></span><b class=\"neg\">" + rp(keluar) + "</b></div>"
            + "<div class=\"bar\"><i style=\"width:" + persenKeluar + "%;background:var(--out)\"></i></div></div><div class=\"divider\"></div>"
            + "<div class=\"row2\" style=\"font-size:16px;margin:0\"><b style=\"color:var(--navy)\">Saldo</b><b style=\"color:var(--navy)\">" + rp(r.hitungSaldo()) + "</b></div></div>"
            + "<div style=\"margin-top:24px\"><a class=\"btn p\" href=\"/rekap?tgl=" + r.getTanggal() + "\">" + ikon("rekap", 18) + "Buka Rekap Harian</a></div></div></div>";
        return kerangka(s, "saldo", "Saldo Harian", "Hasil hitungSaldo() untuk tanggal terpilih", chipTanggal("/saldo", r.getTanggal()), null, isi);
    }
}
