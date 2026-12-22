package com.pixelforge.ramadan;

import android.content.Context;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

// Tanzil Uthmani text, 6236 ayat, loaded once from assets/quran-uthmani.txt.
public class Quran {
    static final String BASMALA = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ";
    public static final String SOURCE = "Tanzil Quran Text (Uthmani, v1.1) - CC BY 3.0 - tanzil.net";

    public static final String[] NAMES = {"الفاتحة", "البقرة", "آل عمران", "النساء", "المائدة", "الأنعام", "الأعراف", "الأنفال", "التوبة", "يونس", "هود", "يوسف", "الرعد", "ابراهيم", "الحجر", "النحل", "الإسراء", "الكهف", "مريم", "طه", "الأنبياء", "الحج", "المؤمنون", "النور", "الفرقان", "الشعراء", "النمل", "القصص", "العنكبوت", "الروم", "لقمان", "السجدة", "الأحزاب", "سبإ", "فاطر", "يس", "الصافات", "ص", "الزمر", "غافر", "فصلت", "الشورى", "الزخرف", "الدخان", "الجاثية", "الأحقاف", "محمد", "الفتح", "الحجرات", "ق", "الذاريات", "الطور", "النجم", "القمر", "الرحمن", "الواقعة", "الحديد", "المجادلة", "الحشر", "الممتحنة", "الصف", "الجمعة", "المنافقون", "التغابن", "الطلاق", "التحريم", "الملك", "القلم", "الحاقة", "المعارج", "نوح", "الجن", "المزمل", "المدثر", "القيامة", "الانسان", "المرسلات", "النبإ", "النازعات", "عبس", "التكوير", "الإنفطار", "المطففين", "الإنشقاق", "البروج", "الطارق", "الأعلى", "الغاشية", "الفجر", "البلد", "الشمس", "الليل", "الضحى", "الشرح", "التين", "العلق", "القدر", "البينة", "الزلزلة", "العاديات", "القارعة", "التكاثر", "العصر", "الهمزة", "الفيل", "قريش", "الماعون", "الكوثر", "الكافرون", "النصر", "المسد", "الإخلاص", "الفلق", "الناس"};

    public static final int[] COUNTS = {7, 286, 200, 176, 120, 165, 206, 75, 129, 109, 123, 111, 43, 52, 99, 128, 111, 110, 98, 135, 112, 78, 118, 64, 77, 227, 93, 88, 69, 60, 34, 30, 73, 54, 45, 83, 182, 88, 75, 85, 54, 53, 89, 59, 37, 35, 38, 29, 18, 45, 60, 49, 62, 55, 78, 96, 29, 22, 24, 13, 14, 11, 11, 18, 12, 12, 30, 52, 52, 44, 28, 28, 20, 56, 40, 31, 50, 40, 46, 42, 29, 19, 36, 25, 22, 17, 19, 26, 30, 20, 15, 21, 11, 8, 8, 19, 5, 8, 8, 11, 11, 8, 3, 9, 5, 4, 7, 3, 6, 3, 5, 4, 5, 6};

    static String[][] AYAT = null;
    static boolean loading, failed;

    public static int surahCount() { return NAMES.length; }

    public static void load(Context c) {
        if (AYAT != null || loading || c == null) return;
        try {
            loadStream(c.getAssets().open("quran-uthmani.txt"));
        } catch (Throwable t) {
            failed = true;
        }
    }

    public static void loadStream(InputStream in) {
        if (AYAT != null || loading) return;
        loading = true;
        try {
            int n = NAMES.length;
            String[][] a = new String[n][];
            for (int i = 0; i < n; i++) a[i] = new String[COUNTS[i]];
            BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"));
            String line;
            while ((line = r.readLine()) != null) {
                if (line.length() == 0 || line.charAt(0) == '#') continue;
                int p1 = line.indexOf('|');
                int p2 = line.indexOf('|', p1 + 1);
                if (p1 < 0 || p2 < 0) continue;
                int s = Integer.parseInt(line.substring(0, p1)) - 1;
                int v = Integer.parseInt(line.substring(p1 + 1, p2)) - 1;
                if (s < 0 || s >= n || v < 0 || v >= a[s].length) continue;
                a[s][v] = line.substring(p2 + 1);
            }
            r.close();
            for (int i = 1; i < n; i++) a[i][0] = stripBasmala(a[i][0]);
            AYAT = a;
        } catch (Throwable t) {
            failed = true;
        } finally {
            loading = false;
        }
    }

    static String bare(String s) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 1552 && c <= 1562) || (c >= 1611 && c <= 1631) || c == 1648 || (c >= 1750 && c <= 1773)) continue;
            b.append(c);
        }
        return b.toString();
    }

    static String stripBasmala(String s) {
        if (s == null || s.length() <= 38 || s.charAt(38) != ' ') return s;
        if (!bare(s.substring(0, 38)).equals(bare(BASMALA))) return s;
        return s.substring(38).trim();
    }

    public static boolean ready() { return AYAT != null; }

    public static boolean failed() { return failed; }

    public static String ayah(int sura, int aya) {
        String[][] a = AYAT;
        if (a == null || sura < 1 || sura > a.length) return "";
        String[] row = a[sura - 1];
        if (aya < 1 || aya > row.length) return "";
        String v = row[aya - 1];
        return v == null ? "" : v;
    }

    public static int[] search(String q, int limit) {
        if (AYAT == null || q == null) return new int[0];
        String n = normalize(q);
        if (n.length() < 2) return new int[0];
        int[] hits = scan(n, limit);
        if (hits.length != 0) return hits;
        String sk = skeleton(n);
        return sk.length() >= 2 ? scan(sk, limit) : hits;
    }

    static int[] scan(String needle, int limit) {
        int[] out = new int[limit];
        int m = 0;
        for (int s = 0; s < AYAT.length && m < limit; s++) {
            String[] row = AYAT[s];
            for (int v = 0; v < row.length && m < limit; v++) {
                if (row[v] == null) continue;
                String norm = normalize(row[v]);
                if (norm.indexOf(needle) >= 0 || skeleton(norm).indexOf(needle) >= 0) {
                    out[m++] = (s + 1) * 10000 + v + 1;
                }
            }
        }
        int[] r = new int[m];
        System.arraycopy(out, 0, r, 0, m);
        return r;
    }

    public static String skeleton(String s) {
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == 1575 || c == 1608 || c == 1610 || c == 1607 || c == 1569 || c == 1577) continue;
            b.append(c);
        }
        return b.toString();
    }

    public static String normalize(String s) {
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 1552 && c <= 1567) || (c >= 1611 && c <= 1631) || c == 1648
                    || (c >= 1750 && c <= 1773) || (c >= 2272 && c <= 2303)
                    || c == 1757 || c == 1536 || c == 1600 || c == 8206 || c == 8207 || c == 1564) continue;
            if (c == 1571 || c == 1573 || c == 1570 || c == 1649) c = 1575;
            if (c == 1572) c = 1608;
            if (c == 1574) c = 1610;
            if (c == 1609) c = 1610;
            if (c == 1577) c = 1607;
            b.append(c);
        }
        return b.toString();
    }
}
