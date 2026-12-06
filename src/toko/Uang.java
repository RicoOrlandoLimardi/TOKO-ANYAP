package toko;

/** Format dan baca nominal rupiah. */
public final class Uang {
    public static final long MAKS = 999999999L;

    private Uang() { }

    /** 385000 -> 385.000 */
    public static String angka(long n) {
        String s = Long.toString(Math.abs(n));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            if (i > 0 && (s.length() - i) % 3 == 0) { sb.append('.'); }
            sb.append(s.charAt(i));
        }
        return (n < 0 ? "-" : "") + sb;
    }

    public static String rupiah(long n) { return "Rp " + angka(n); }

    /** Ambil angka dari isian ("68.500" -> 68500). Kosong -> 0. Terlalu panjang -> MAKS + 1. */
    public static long baca(String s) {
        if (s == null) { return 0; }
        StringBuilder d = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') { d.append(c); }
        }
        if (d.length() == 0) { return 0; }
        if (d.length() > 12) { return MAKS + 1; }
        return Long.parseLong(d.toString());
    }
}
