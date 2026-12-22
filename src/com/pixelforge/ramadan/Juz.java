package com.pixelforge.ramadan;

// Juz boundaries: the (surah, ayah) each of the 30 juz starts at.
// Source: api.quran.com v4 /juzs (verse_mapping), 30 juz, Madani mushaf.
public class Juz {
    static final int[][] S = {
            {1, 1}, {2, 142}, {2, 253}, {3, 93}, {4, 24}, {4, 148}, {5, 82}, {6, 111}, {7, 88}, {8, 41},
            {9, 93}, {11, 6}, {12, 53}, {15, 1}, {17, 1}, {18, 75}, {21, 1}, {23, 1}, {25, 21}, {27, 56},
            {29, 46}, {33, 31}, {36, 28}, {39, 32}, {41, 47}, {46, 1}, {51, 31}, {58, 1}, {67, 1}, {78, 1}
    };

    public static int of(int surah, int ayah) {
        int j = 1;
        for (int i = 0; i < S.length; i++)
            if (surah > S[i][0] || (surah == S[i][0] && ayah >= S[i][1])) j = i + 1;
        return j;
    }

    public static String ar(int n) {
        String dg = "٠١٢٣٤٥٦٧٨٩";
        StringBuilder b = new StringBuilder();
        String s = String.valueOf(n);
        for (int i = 0; i < s.length(); i++) b.append(dg.charAt(s.charAt(i) - '0'));
        return b.toString();
    }
}
