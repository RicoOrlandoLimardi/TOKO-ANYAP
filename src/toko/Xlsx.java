package toko;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Penulis file .xlsx sederhana (Java murni, tanpa library): hanya yang dibutuhkan ekspor rekap.
 * File .xlsx = arsip ZIP berisi beberapa file XML. Rumus ditulis bersama nilai hasilnya, jadi angka
 * langsung tampil di program apa pun, dan Excel menghitung ulang sendiri saat file dibuka.
 */
public final class Xlsx {
    /* Nomor gaya (urutan sama dengan daftar di styles.xml di bawah). */
    public static final int NORMAL = 0, JUDUL = 1, CATATAN = 2, HEADER = 3, TEKS = 4, RUPIAH = 5, RUPIAH_IN = 6,
        TANGGAL = 7, WAKTU = 8, ANGKA = 9, T_TEKS = 10, T_RUPIAH = 11, T_ANGKA = 12, TANGGAL_IN = 13, TEKS_IN = 14,
        ANGKA_IN = 15, WAKTU_IN = 16, HEADER_KIRI = 17;

    private static final class Sel { String teks; Double angka; String rumus; int gaya; }

    public static final class Lembar {
        final String nama;
        final TreeMap<Integer, TreeMap<Integer, Sel>> baris = new TreeMap<>();
        double[] lebar = new double[0];
        int bekuBaris = 0;          // jumlah baris teratas yang dibekukan
        String saring = null;       // mis. "A1:H20"
        int tinggiHeader = 0;       // baris yang diberi tinggi khusus (header)

        Lembar(String nama) { this.nama = nama; }

        private Sel sel(int b, int k, int gaya) {
            Sel s = baris.computeIfAbsent(b, x -> new TreeMap<>()).computeIfAbsent(k, x -> new Sel());
            s.gaya = gaya;
            return s;
        }

        /** Baris dan kolom dihitung mulai 1 (A = 1). */
        public Lembar teks(int b, int k, String t, int gaya) { sel(b, k, gaya).teks = t; return this; }
        public Lembar angka(int b, int k, double v, int gaya) { sel(b, k, gaya).angka = v; return this; }
        /** Rumus + nilai hasilnya (nilai ditulis supaya terbaca walau belum dihitung ulang). */
        public Lembar rumus(int b, int k, String f, double nilai, int gaya) {
            Sel s = sel(b, k, gaya); s.rumus = f; s.angka = nilai; return this;
        }
        public Lembar lebar(double... w) { this.lebar = w; return this; }
        public Lembar beku(int barisAtas) { this.bekuBaris = barisAtas; return this; }
        public Lembar saring(String rentang) { this.saring = rentang; return this; }
        public Lembar tinggiHeader(int b) { this.tinggiHeader = b; return this; }
    }

    private final List<Lembar> lembar = new ArrayList<>();

    public Lembar tambah(String nama) { Lembar l = new Lembar(nama); lembar.add(l); return l; }

    /** Huruf kolom: 1 -> A, 27 -> AA. */
    public static String huruf(int k) {
        StringBuilder sb = new StringBuilder();
        while (k > 0) { k--; sb.insert(0, (char) ('A' + k % 26)); k /= 26; }
        return sb.toString();
    }

    public static String alamat(int b, int k) { return huruf(k) + b; }

    private static String xml(String s) {
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '&') { sb.append("&amp;"); }
            else if (c == '<') { sb.append("&lt;"); }
            else if (c == '>') { sb.append("&gt;"); }
            else if (c == '"') { sb.append("&quot;"); }
            else if (c < 0x20 && c != '\t' && c != '\n' && c != '\r') { /* karakter terlarang di XML: buang */ }
            else { sb.append(c); }
        }
        return sb.toString();
    }

    private static String angkaXml(double v) {
        if (v == Math.rint(v) && Math.abs(v) < 1e15) { return Long.toString((long) v); }
        return Double.toString(v);
    }

    public byte[] tulis() throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ZipOutputStream z = new ZipOutputStream(bos, StandardCharsets.UTF_8)) {
            masuk(z, "[Content_Types].xml", tipeKonten());
            masuk(z, "_rels/.rels", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                + "</Relationships>");
            masuk(z, "xl/workbook.xml", workbook());
            masuk(z, "xl/_rels/workbook.xml.rels", relasi());
            masuk(z, "xl/styles.xml", gaya());
            for (int i = 0; i < lembar.size(); i++) { masuk(z, "xl/worksheets/sheet" + (i + 1) + ".xml", sheet(lembar.get(i), i == 0)); }
        }
        return bos.toByteArray();
    }

    private static void masuk(ZipOutputStream z, String nama, String isi) throws IOException {
        z.putNextEntry(new ZipEntry(nama));
        z.write(isi.getBytes(StandardCharsets.UTF_8));
        z.closeEntry();
    }

    private static final String HEAD = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>";

    private String tipeKonten() {
        StringBuilder b = new StringBuilder(HEAD)
            .append("<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">")
            .append("<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>")
            .append("<Default Extension=\"xml\" ContentType=\"application/xml\"/>")
            .append("<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>")
            .append("<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>");
        for (int i = 1; i <= lembar.size(); i++) {
            b.append("<Override PartName=\"/xl/worksheets/sheet").append(i)
             .append(".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>");
        }
        return b.append("</Types>").toString();
    }

    private String workbook() {
        StringBuilder b = new StringBuilder(HEAD)
            .append("<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">")
            .append("<bookViews><workbookView activeTab=\"0\"/></bookViews><sheets>");
        for (int i = 0; i < lembar.size(); i++) {
            b.append("<sheet name=\"").append(xml(lembar.get(i).nama)).append("\" sheetId=\"").append(i + 1).append("\" r:id=\"rId").append(i + 1).append("\"/>");
        }
        b.append("</sheets>");
        // Hitung ulang semua rumus saat dibuka di Excel
        b.append("<calcPr calcId=\"191029\" fullCalcOnLoad=\"1\"/>");
        // Rentang saringan otomatis dinamai supaya Excel mengenalinya
        boolean ada = false;
        StringBuilder n = new StringBuilder("<definedNames>");
        for (int i = 0; i < lembar.size(); i++) {
            Lembar l = lembar.get(i);
            if (l.saring != null) {
                ada = true;
                String[] p = l.saring.split(":");
                n.append("<definedName name=\"_xlnm._FilterDatabase\" localSheetId=\"").append(i).append("\" hidden=\"1\">'")
                 .append(xml(l.nama)).append("'!").append(mutlak(p[0])).append(":").append(mutlak(p[1])).append("</definedName>");
            }
        }
        n.append("</definedNames>");
        if (ada) {
            // definedNames harus sebelum calcPr
            int i = b.indexOf("<calcPr");
            b.insert(i, n);
        }
        return b.append("</workbook>").toString();
    }

    private static String mutlak(String a) {
        int i = 0;
        while (i < a.length() && Character.isLetter(a.charAt(i))) { i++; }
        return "$" + a.substring(0, i) + "$" + a.substring(i);
    }

    private String relasi() {
        StringBuilder b = new StringBuilder(HEAD).append("<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">");
        for (int i = 1; i <= lembar.size(); i++) {
            b.append("<Relationship Id=\"rId").append(i).append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet").append(i).append(".xml\"/>");
        }
        b.append("<Relationship Id=\"rId").append(lembar.size() + 1).append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>");
        return b.append("</Relationships>").toString();
    }

    /** Gaya sel. Font Arial; biru = isian data (bukan rumus); latar cokelat tua = header. */
    private static String gaya() {
        String rp = "&quot;Rp&quot; #,##0;[Red]&quot;-Rp&quot; #,##0";
        StringBuilder b = new StringBuilder(HEAD)
            .append("<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">")
            .append("<numFmts count=\"3\"><numFmt numFmtId=\"164\" formatCode=\"").append(rp).append("\"/>")
            .append("<numFmt numFmtId=\"165\" formatCode=\"dd/mm/yyyy\"/><numFmt numFmtId=\"166\" formatCode=\"hh:mm\"/></numFmts>")
            .append("<fonts count=\"6\">")
            .append(font(10, false, false, "FF000000"))      // 0 biasa
            .append(font(14, true, false, "FF3A2412"))       // 1 judul
            .append(font(9, false, true, "FF8B6B43"))        // 2 catatan
            .append(font(10, true, false, "FFFFFFFF"))       // 3 header
            .append(font(10, false, false, "FF0000FF"))      // 4 biru (isian)
            .append(font(10, true, false, "FF3A2412"))       // 5 tebal (total)
            .append("</fonts><fills count=\"4\"><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill>")
            .append("<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF3A2317\"/><bgColor indexed=\"64\"/></patternFill></fill>")
            .append("<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFF6ECD2\"/><bgColor indexed=\"64\"/></patternFill></fill></fills>")
            .append("<borders count=\"2\"><border><left/><right/><top/><bottom/><diagonal/></border>")
            .append("<border><left/><right/><top/><bottom style=\"thin\"><color rgb=\"FFEBDBB8\"/></bottom><diagonal/></border></borders>")
            .append("<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>")
            .append("<cellXfs count=\"18\">")
            .append(xf(0, 0, 0, 0, null))                    // 0 NORMAL
            .append(xf(1, 0, 0, 0, null))                    // 1 JUDUL
            .append(xf(2, 0, 0, 0, null))                    // 2 CATATAN
            .append(xf(3, 2, 0, 0, "center"))                // 3 HEADER
            .append(xf(0, 0, 1, 0, null))                    // 4 TEKS
            .append(xf(0, 0, 1, 164, null))                  // 5 RUPIAH (rumus)
            .append(xf(4, 0, 1, 164, null))                  // 6 RUPIAH_IN
            .append(xf(0, 0, 1, 165, "center"))              // 7 TANGGAL (rumus/hasil)
            .append(xf(4, 0, 1, 166, "center"))              // 8 WAKTU
            .append(xf(0, 0, 1, 1, "center"))                // 9 ANGKA (numFmt 1 = 0)
            .append(xf(5, 3, 1, 0, null))                    // 10 T_TEKS
            .append(xf(5, 3, 1, 164, null))                  // 11 T_RUPIAH
            .append(xf(5, 3, 1, 1, "center"))                // 12 T_ANGKA
            .append(xf(4, 0, 1, 165, "center"))              // 13 TANGGAL_IN
            .append(xf(4, 0, 1, 0, null))                    // 14 TEKS_IN
            .append(xf(4, 0, 1, 1, "center"))                // 15 ANGKA_IN
            .append(xf(4, 0, 1, 166, "center"))              // 16 WAKTU_IN
            .append(xf(3, 2, 0, 0, "left"))                  // 17 HEADER_KIRI
            .append("</cellXfs><cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles></styleSheet>");
        return b.toString();
    }

    private static String font(int ukuran, boolean tebal, boolean miring, String warna) {
        return "<font>" + (tebal ? "<b/>" : "") + (miring ? "<i/>" : "") + "<sz val=\"" + ukuran + "\"/><color rgb=\"" + warna
            + "\"/><name val=\"Arial\"/><family val=\"2\"/></font>";
    }

    private static String xf(int font, int fill, int border, int fmt, String rata) {
        return "<xf numFmtId=\"" + fmt + "\" fontId=\"" + font + "\" fillId=\"" + fill + "\" borderId=\"" + border + "\" xfId=\"0\""
            + (fmt != 0 ? " applyNumberFormat=\"1\"" : "") + " applyFont=\"1\""
            + (fill != 0 ? " applyFill=\"1\"" : "") + (border != 0 ? " applyBorder=\"1\"" : "")
            + (rata != null ? " applyAlignment=\"1\"><alignment horizontal=\"" + rata + "\" vertical=\"center\" wrapText=\"1\"/></xf>" : "/>");
    }

    private String sheet(Lembar l, boolean aktif) {
        int maxB = l.baris.isEmpty() ? 1 : l.baris.lastKey(), maxK = 1;
        for (TreeMap<Integer, Sel> r : l.baris.values()) { if (!r.isEmpty()) { maxK = Math.max(maxK, r.lastKey()); } }
        StringBuilder b = new StringBuilder(HEAD)
            .append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">")
            .append("<dimension ref=\"A1:").append(alamat(maxB, maxK)).append("\"/>")
            .append("<sheetViews><sheetView showGridLines=\"0\"").append(aktif ? " tabSelected=\"1\"" : "").append(" workbookViewId=\"0\">");
        if (l.bekuBaris > 0) {
            b.append("<pane ySplit=\"").append(l.bekuBaris).append("\" topLeftCell=\"A").append(l.bekuBaris + 1)
             .append("\" activePane=\"bottomLeft\" state=\"frozen\"/><selection pane=\"bottomLeft\"/>");
        }
        b.append("</sheetView></sheetViews><sheetFormatPr defaultRowHeight=\"16\"/>");
        if (l.lebar.length > 0) {
            b.append("<cols>");
            for (int i = 0; i < l.lebar.length; i++) {
                b.append("<col min=\"").append(i + 1).append("\" max=\"").append(i + 1).append("\" width=\"").append(l.lebar[i]).append("\" customWidth=\"1\"/>");
            }
            b.append("</cols>");
        }
        b.append("<sheetData>");
        for (java.util.Map.Entry<Integer, TreeMap<Integer, Sel>> r : l.baris.entrySet()) {
            b.append("<row r=\"").append(r.getKey()).append("\"");
            if (r.getKey() == l.tinggiHeader) { b.append(" ht=\"32\" customHeight=\"1\""); }
            else if (r.getKey() == 1 && l.tinggiHeader != 1 && l.baris.get(1).size() == 1 && l.baris.get(1).firstEntry().getValue().gaya == JUDUL) { b.append(" ht=\"24\" customHeight=\"1\""); }
            b.append(">");
            for (java.util.Map.Entry<Integer, Sel> c : r.getValue().entrySet()) {
                Sel s = c.getValue();
                String a = alamat(r.getKey(), c.getKey());
                b.append("<c r=\"").append(a).append("\" s=\"").append(s.gaya).append("\"");
                if (s.rumus != null) {
                    b.append("><f>").append(xml(s.rumus)).append("</f><v>").append(angkaXml(s.angka)).append("</v></c>");
                } else if (s.teks != null) {
                    b.append(" t=\"inlineStr\"><is><t xml:space=\"preserve\">").append(xml(s.teks)).append("</t></is></c>");
                } else if (s.angka != null) {
                    b.append("><v>").append(angkaXml(s.angka)).append("</v></c>");
                } else {
                    b.append("/>");
                }
            }
            b.append("</row>");
        }
        b.append("</sheetData>");
        if (l.saring != null) { b.append("<autoFilter ref=\"").append(l.saring).append("\"/>"); }
        return b.append("</worksheet>").toString();
    }
}
