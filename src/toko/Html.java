package toko;

/** Pembantu HTML kecil: escape teks dan ikon SVG. */
public final class Html {
    private Html() { }

    /** Mencegah XSS: semua teks dari pengguna/data wajib lewat sini. */
    public static String e(String s) {
        if (s == null) { return ""; }
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&': sb.append("&amp;"); break;
                case '<': sb.append("&lt;"); break;
                case '>': sb.append("&gt;"); break;
                case '"': sb.append("&quot;"); break;
                case '\'': sb.append("&#39;"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String ikon(String nama, int ukuran) {
        String d;
        switch (nama) {
            case "home": d = "<path d=\"M3 11l9-8 9 8v9a1 1 0 01-1 1h-5v-6H9v6H4a1 1 0 01-1-1z\"/>"; break;
            case "in": d = "<rect x=\"3\" y=\"5\" width=\"18\" height=\"14\" rx=\"2\"/><path d=\"M12 9v6M9 12h6\"/>"; break;
            case "out": d = "<path d=\"M12 4v12M7 11l5 5 5-5M5 20h14\"/>"; break;
            case "rekap": d = "<rect x=\"5\" y=\"3\" width=\"14\" height=\"18\" rx=\"2\"/><path d=\"M9 8h6M9 12h6M9 16h4\"/>"; break;
            case "saldo": d = "<circle cx=\"12\" cy=\"12\" r=\"9\"/><path d=\"M14.5 9a2.5 2 0 00-2.5-1.5c-1.5 0-2.5 .8-2.5 2s1 1.7 2.5 2 2.5 .8 2.5 2-1 2-2.5 2A2.7 2 0 019.5 15M12 6v1.5M12 16.5V18\"/>"; break;
            case "cal": d = "<rect x=\"3\" y=\"5\" width=\"18\" height=\"16\" rx=\"2\"/><path d=\"M3 10h18M8 3v4M16 3v4\"/>"; break;
            case "check": d = "<path d=\"M5 12l5 5 9-10\"/>"; break;
            case "user": d = "<circle cx=\"12\" cy=\"8\" r=\"4\"/><path d=\"M4 21c1-4 4-6 8-6s7 2 8 6\"/>"; break;
            case "lock": d = "<rect x=\"5\" y=\"11\" width=\"14\" height=\"10\" rx=\"2\"/><path d=\"M8 11V8a4 4 0 018 0v3\"/>"; break;
            case "logout": d = "<path d=\"M9 21H5a2 2 0 01-2-2V5a2 2 0 012-2h4M16 17l5-5-5-5M21 12H9\"/>"; break;
            case "trash": d = "<path d=\"M4 7h16M10 11v6M14 11v6M6 7l1 13h10l1-13M9 7V4h6v3\"/>"; break;
            case "plus": d = "<path d=\"M12 5v14M5 12h14\"/>"; break;
            case "calc": d = "<rect x=\"5\" y=\"3\" width=\"14\" height=\"18\" rx=\"2\"/><path d=\"M8 7h8M8 12h2M12 12h2M8 16h2M12 16h2\"/>"; break;
            case "sheet": d = "<rect x=\"3\" y=\"4\" width=\"18\" height=\"16\" rx=\"2\"/><path d=\"M3 10h18M3 15h18M9 4v16\"/>"; break;
            case "chev": d = "<path d=\"M6 9l6 6 6-6\"/>"; break;
            default: d = "";
        }
        return "<svg viewBox=\"0 0 24 24\" width=\"" + ukuran + "\" height=\"" + ukuran
             + "\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\" stroke-linecap=\"round\" stroke-linejoin=\"round\" aria-hidden=\"true\">"
             + d + "</svg>";
    }
}
