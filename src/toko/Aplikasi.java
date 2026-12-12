package toko;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

/** Server website (com.sun.net.httpserver bawaan Java) dan pembagian halaman. */
public class Aplikasi {
    private final Penyimpanan db;
    private final Map<String, Sesi> semuaSesi = new ConcurrentHashMap<>();

    public Aplikasi(Penyimpanan db) {
        this.db = db;
    }

    public void mulai(int port) throws IOException {
        // Hanya bisa dibuka dari komputer ini (localhost).
        HttpServer server;
        try {
            server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
        } catch (java.net.BindException e) {
            System.out.println("GAGAL: port " + port + " sedang dipakai program lain (mis. Apache XAMPP atau program ini yang masih terbuka).");
            System.out.println("Tutup program itu, atau ganti web.port di config.properties (mis. 8080), lalu jalankan lagi.");
            return;
        }
        server.createContext("/", this::tangani);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        String akhir = port == 80 ? "" : ":" + port;
        System.out.println("Website berjalan. Buka salah satu alamat ini di browser:");
        System.out.println("   http://localhost" + akhir + "/");
        System.out.println("   http://anyap-toko-sembako.test" + akhir + "/");
        System.out.println("(tekan Ctrl+C untuk berhenti)");
    }

    /* ----------------------------------------------------------- permintaan */
    private static final class Req {
        final HttpExchange ex;
        final String metode;
        final String path;
        final Map<String, String> query;
        Map<String, String> form = new HashMap<>();
        Sesi sesi;
        boolean sesiBaru;

        Req(HttpExchange ex) {
            this.ex = ex;
            this.metode = ex.getRequestMethod();
            this.path = ex.getRequestURI().getPath();
            this.query = parse(ex.getRequestURI().getRawQuery());
        }

        String q(String k) { String v = query.get(k); return v == null ? "" : v; }
        String f(String k) { String v = form.get(k); return v == null ? "" : v; }
    }

    private static Map<String, String> parse(String s) {
        Map<String, String> m = new HashMap<>();
        if (s == null || s.isEmpty()) { return m; }
        for (String kv : s.split("&")) {
            int i = kv.indexOf('=');
            try {
                String k = URLDecoder.decode(i < 0 ? kv : kv.substring(0, i), "UTF-8");
                String v = i < 0 ? "" : URLDecoder.decode(kv.substring(i + 1), "UTF-8");
                m.put(k, v);
            } catch (Exception ignore) { /* abaikan pasangan rusak */ }
        }
        return m;
    }

    private static String bacaBody(HttpExchange ex) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n, total = 0;
        try (InputStream in = ex.getRequestBody()) {
            while ((n = in.read(buf)) > 0) {
                total += n;
                if (total > 65536) { throw new IOException("Permintaan terlalu besar"); }
                out.write(buf, 0, n);
            }
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    private Sesi ambilSesi(Req r) {
        String cookie = r.ex.getRequestHeaders().getFirst("Cookie");
        if (cookie != null) {
            for (String c : cookie.split(";")) {
                c = c.trim();
                if (c.startsWith("SID=")) {
                    Sesi s = semuaSesi.get(c.substring(4));
                    if (s != null) { return s; }
                }
            }
        }
        return null;
    }

    private void daftarkan(Req r, Sesi s) {
        if (semuaSesi.size() > 2000) { semuaSesi.clear(); }
        semuaSesi.put(s.token, s);
        r.ex.getResponseHeaders().add("Set-Cookie", "SID=" + s.token + "; Path=/; HttpOnly; SameSite=Lax");
    }

    /* ------------------------------------------------------------- jawaban */
    private static void kirim(Req r, int kode, String tipe, byte[] isi) throws IOException {
        r.ex.getResponseHeaders().set("Content-Type", tipe);
        r.ex.getResponseHeaders().set("Cache-Control", "no-store");
        r.ex.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        r.ex.sendResponseHeaders(kode, isi.length == 0 ? -1 : isi.length);
        if (isi.length > 0) {
            try (OutputStream o = r.ex.getResponseBody()) { o.write(isi); }
        }
        r.ex.close();
    }

    private static void html(Req r, int kode, String isi) throws IOException {
        kirim(r, kode, "text/html; charset=utf-8", isi.getBytes(StandardCharsets.UTF_8));
    }

    private static void alihkan(Req r, String tujuan) throws IOException {
        r.ex.getResponseHeaders().set("Location", tujuan);
        kirim(r, 303, "text/plain", new byte[0]);
    }

    /* ---------------------------------------------------------- pembagian */
    private void tangani(HttpExchange ex) throws IOException {
        Req r = new Req(ex);
        try {
            r.sesi = ambilSesi(r);
            if (r.sesi == null) {
                r.sesi = new Sesi();
                daftarkan(r, r.sesi);
            }
            if (r.metode.equals("POST")) {
                r.form = parse(bacaBody(ex));
                String token = r.f("csrf");
                if (!MessageDigest.isEqual(token.getBytes(StandardCharsets.UTF_8), r.sesi.csrf.getBytes(StandardCharsets.UTF_8))) {
                    html(r, 419, "<p>Sesi habis atau tidak valid. <a href=\"/\">Muat ulang</a></p>");
                    return;
                }
            } else if (!r.metode.equals("GET")) {
                kirim(r, 405, "text/plain", new byte[0]);
                return;
            }

            if (r.path.startsWith("/assets/")) { aset(r); return; }
            if (r.path.equals("/")) { alihkan(r, r.sesi.user != null ? "/beranda" : "/login"); return; }
            if (r.path.equals("/login")) { login(r); return; }

            if (r.sesi.user == null) { alihkan(r, "/login"); return; }   // semua halaman lain wajib login
            switch (r.path) {
                case "/logout": logout(r); break;
                case "/beranda": beranda(r); break;
                case "/transaksi": transaksi(r); break;
                case "/pengeluaran": pengeluaran(r); break;
                case "/hapus": konfirmasiHapus(r); break;
                case "/rekap": rekap(r); break;
                case "/ekspor": ekspor(r); break;
                case "/laba-rugi":   // alamat lama, sekarang digabung ke Rekap Harian
                case "/saldo": alihkan(r, r.q("tgl").matches("\\d{4}-\\d{2}-\\d{2}") ? "/rekap?tgl=" + r.q("tgl") : "/rekap"); break;
                default: html(r, 404, "<p>Halaman tidak ditemukan. <a href=\"/\">Kembali</a></p>");
            }
        } catch (Exception err) {
            err.printStackTrace();
            try {
                r.sesi.setPesan("Terjadi kesalahan saat membaca/menyimpan data. Coba lagi.", true);
                if (r.sesi.user != null && !r.path.equals("/beranda")) { alihkan(r, "/beranda"); }
                else { html(r, 500, "<p>Terjadi kesalahan pada program. <a href=\"/\">Coba lagi</a>.</p>"); }
            } catch (Exception ignore) { r.ex.close(); }
        }
    }

    /** Berkas statis dari folder public/ (daftar nama dibatasi, tidak bisa keluar folder). */
    private void aset(Req r) throws IOException {
        String nama = r.path.substring("/assets/".length());
        String tipe;
        switch (nama) {
            case "style.css": tipe = "text/css; charset=utf-8"; break;
            case "app.js": tipe = "application/javascript; charset=utf-8"; break;
            case "maskot.svg":
            case "hiasan.svg":
            case "logo.svg": tipe = "image/svg+xml"; break;
            default: html(r, 404, "Berkas tidak ada"); return;
        }
        Path p = Paths.get("public", nama);
        if (!Files.exists(p)) { html(r, 404, nama + " tidak ada di folder public"); return; }
        kirim(r, 200, tipe, Files.readAllBytes(p));
    }

    /* --------------------------------------------------------------- login */
    private void login(Req r) throws Exception {
        if (r.sesi.user != null) { alihkan(r, "/beranda"); return; }
        if (r.metode.equals("GET")) { html(r, 200, Halaman.login(r.sesi, null, "")); return; }
        String id = r.f("username").trim();
        String pw = r.f("password");
        User u = db.cariUser(id);
        if (u != null && u.login(pw)) {
            semuaSesi.remove(r.sesi.token);          // sesi baru setelah login (mencegah session fixation)
            Sesi baru = new Sesi();
            baru.user = u;
            baru.setPesan("Selamat datang, " + u.getNama() + ".", false);
            daftarkan(r, baru);
            alihkan(r, "/beranda");
        } else {
            try { Thread.sleep(400); } catch (InterruptedException ignore) { Thread.currentThread().interrupt(); }
            html(r, 200, Halaman.login(r.sesi, "Username atau password salah.", id));
        }
    }

    private void logout(Req r) throws IOException {
        if (!r.metode.equals("POST")) { alihkan(r, "/beranda"); return; }
        semuaSesi.remove(r.sesi.token);
        Sesi baru = new Sesi();
        baru.setPesan("Anda sudah keluar.", false);
        daftarkan(r, baru);
        alihkan(r, "/login");
    }

    /* ------------------------------------------------------------- halaman */
    private void beranda(Req r) throws Exception {
        LocalDate hariIni = Waktu.hariIni();
        List<RekapKeuangan> minggu = new java.util.ArrayList<>();
        for (int i = 6; i >= 0; i--) { minggu.add(db.rekap(hariIni.minusDays(i))); }
        html(r, 200, Halaman.beranda(r.sesi, minggu));
    }

    /** Nomor baris dari form / alamat. 0 jika kosong atau salah. */
    private static int nomor(String s) {
        try { return Math.max(0, Integer.parseInt(s.trim())); } catch (Exception e) { return 0; }
    }

    private static String ket(String s) {
        String k = s.trim();
        return k.length() > 80 ? k.substring(0, 80) : k;
    }

    private void transaksi(Req r) throws Exception {
        if (r.metode.equals("POST")) {
            String aksi = r.f("aksi");
            String id = Transaksi.idUntuk(Waktu.hariIni());
            if (aksi.equals("hapus")) {
                int no = nomor(r.f("nomor"));
                if (db.hapusTransaksi(no, Waktu.hariIni())) { r.sesi.setPesan(id + " nomor " + no + " dihapus", false); }
                else { r.sesi.setPesan("Data tidak ditemukan atau bukan data hari ini.", true); }
                alihkan(r, "/transaksi");
                return;
            }
            if (aksi.equals("ubah")) {
                int no = nomor(r.f("nomor"));
                long n = Uang.baca(r.f("uang"));
                String ketUbah = ket(r.f("keterangan"));
                if (n <= 0) { r.sesi.setPesan("Uang dari pelanggan harus lebih dari 0.", true); }
                else if (ketUbah.isEmpty()) { r.sesi.setPesan("Keterangan wajib diisi.", true); }
                else if (n > Uang.MAKS) { r.sesi.setPesan("Nominal terlalu besar.", true); }
                else if (db.ubahTransaksi(no, n, ketUbah, Waktu.hariIni())) { r.sesi.setPesan(id + " nomor " + no + " diubah menjadi " + Uang.rupiah(n), false); }
                else { r.sesi.setPesan("Data tidak ditemukan atau bukan data hari ini.", true); }
                alihkan(r, "/transaksi");
                return;
            }
            if (aksi.equals("simpan")) {
                long n = Uang.baca(r.f("uang"));
                String ket = ket(r.f("keterangan"));
                String galat = null;
                if (n <= 0 || ket.isEmpty()) { galat = "Uang dan keterangan wajib diisi."; }
                else if (n > Uang.MAKS) { galat = "Nominal terlalu besar."; }
                if (galat != null) { tampilTransaksi(r, r.f("uang"), r.f("keterangan"), galat); return; }
                Pemasukan p = r.sesi.user.catatTransaksi(db, n, ket);
                r.sesi.setPesan(p.getIdTransaksi() + " nomor " + p.getNomor() + " tersimpan: " + Uang.rupiah(n), false);
                alihkan(r, "/transaksi");
                return;
            }
            alihkan(r, "/transaksi");
            return;
        }
        tampilTransaksi(r, "", "", null);
    }

    private void tampilTransaksi(Req r, String uang, String ket, String galat) throws Exception {
        RekapKeuangan h = db.rekap(Waktu.hariIni());   // urut dari Nomor 1 ke bawah
        html(r, 200, Halaman.transaksi(r.sesi, db.nomorTransaksiBerikut(Waktu.hariIni()), h.getPemasukan(), uang, ket, galat));
    }

    private void pengeluaran(Req r) throws Exception {
        if (r.metode.equals("POST")) {
            String aksi = r.f("aksi");
            if (aksi.equals("hapus")) {
                int no = nomor(r.f("nomor"));
                if (db.hapusPengeluaran(no, Waktu.hariIni())) { r.sesi.setPesan("Pengeluaran nomor " + no + " dihapus", false); }
                else { r.sesi.setPesan("Data tidak ditemukan atau bukan data hari ini.", true); }
                alihkan(r, "/pengeluaran");
                return;
            }
            if (aksi.equals("ubah")) {
                int no = nomor(r.f("nomor"));
                long n = Uang.baca(r.f("nominal"));
                String ket = ket(r.f("keterangan"));
                if (n <= 0 || ket.isEmpty()) { r.sesi.setPesan("Nominal dan keterangan wajib diisi.", true); }
                else if (n > Uang.MAKS) { r.sesi.setPesan("Nominal terlalu besar.", true); }
                else if (db.ubahPengeluaran(no, n, ket, Waktu.hariIni())) { r.sesi.setPesan("Pengeluaran nomor " + no + " diubah menjadi " + Uang.rupiah(n), false); }
                else { r.sesi.setPesan("Data tidak ditemukan atau bukan data hari ini.", true); }
                alihkan(r, "/pengeluaran");
                return;
            }
            if (aksi.equals("simpan")) {
                long n = Uang.baca(r.f("nominal"));
                String ket = ket(r.f("keterangan"));
                JenisPengeluaran jenis = JenisPengeluaran.dari(r.f("jenis"));
                String galat = null;
                if (jenis == null) { galat = "Pilih jenis pengeluaran."; jenis = JenisPengeluaran.TOKO; }
                else if (n <= 0 || ket.isEmpty()) { galat = "Nominal dan keterangan wajib diisi."; }
                else if (n > Uang.MAKS) { galat = "Nominal terlalu besar."; }
                if (galat != null) { tampilPengeluaran(r, r.f("nominal"), r.f("keterangan"), jenis, galat); return; }
                Pengeluaran p = r.sesi.user.catatPengeluaran(db, n, ket, jenis);
                r.sesi.setPesan(p.getIdPengeluaran() + " nomor " + p.getNomor() + " tersimpan: " + Uang.rupiah(n), false);
                alihkan(r, "/pengeluaran");
                return;
            }
            alihkan(r, "/pengeluaran");
            return;
        }
        tampilPengeluaran(r, "", "", JenisPengeluaran.TOKO, null);
    }

    private void tampilPengeluaran(Req r, String nominal, String ket, JenisPengeluaran jenis, String galat) throws Exception {
        RekapKeuangan h = db.rekap(Waktu.hariIni());
        html(r, 200, Halaman.pengeluaran(r.sesi, db.nomorPengeluaranBerikut(Waktu.hariIni()), jenis, h, nominal, ket, galat));
    }

    private void konfirmasiHapus(Req r) throws Exception {
        String jenis = r.q("jenis");
        int no = nomor(r.q("nomor"));
        RekapKeuangan h = db.rekap(Waktu.hariIni());
        String uraian = null, id = null;
        if (jenis.equals("transaksi")) {
            for (Pemasukan p : h.getPemasukan()) {
                if (p.getNomor() == no) {
                    id = p.getIdTransaksi();
                    uraian = "Jam " + Waktu.jam(p.getWaktu()) + ", uang diterima " + Uang.rupiah(p.getNominal())
                        + (p.getKeterangan().isEmpty() ? "" : " (" + p.getKeterangan() + ")") + ".";
                }
            }
        } else if (jenis.equals("pengeluaran")) {
            for (Pengeluaran p : h.getPengeluaran()) {
                if (p.getNomor() == no) { id = p.getIdPengeluaran(); uraian = p.getKeterangan() + ", " + Uang.rupiah(p.getNominal()) + "."; }
            }
        }
        if (uraian == null) {
            r.sesi.setPesan("Data tidak ditemukan atau bukan data hari ini.", true);
            alihkan(r, jenis.equals("pengeluaran") ? "/pengeluaran" : "/transaksi");
            return;
        }
        html(r, 200, Halaman.konfirmasiHapus(r.sesi, jenis, no, id, uraian));
    }

    private void rekap(Req r) throws Exception {
        LocalDate hari = Waktu.hariIni(), tgl = hari;
        try {
            LocalDate d = LocalDate.parse(r.q("tgl"));
            if (!d.isAfter(hari)) { tgl = d; }     // tanggal masa depan -> hari ini
        } catch (Exception ignore) { /* kosong / salah format -> hari ini */ }
        RekapKeuangan rk = db.rekap(tgl);
        List<Integer> tahun = EksporExcel.tahunTersedia(db.semuaPemasukan(), db.semuaPengeluaran());
        html(r, 200, Halaman.rekap(r.sesi, rk, tahun));
    }

    /** Unduh rekap sebagai file Excel: /ekspor?data=harian|bulanan|tahunan&tahun=2026 */
    private void ekspor(Req r) throws Exception {
        String mode = r.q("data");
        if (!mode.equals("harian") && !mode.equals("tahunan")) { mode = "bulanan"; }
        int tahun = Waktu.hariIni().getYear();
        try {
            int t = Integer.parseInt(r.q("tahun").trim());
            if (t >= 2000 && t <= 2100) { tahun = t; }
        } catch (Exception ignore) { /* kosong / salah -> tahun ini */ }
        byte[] isi = EksporExcel.buat(mode, tahun, db.semuaPemasukan(), db.semuaPengeluaran());
        r.ex.getResponseHeaders().set("Content-Disposition", "attachment; filename=\"" + EksporExcel.namaBerkas(mode, tahun) + "\"");
        kirim(r, 200, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", isi);
    }
}