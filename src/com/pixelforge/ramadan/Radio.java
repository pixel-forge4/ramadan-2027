package com.pixelforge.ramadan;

// Live Quran radio. Both hosts were fetched and confirmed to return audio/mpeg.
public class Radio {
    public static final String[] NAMES = {
            "عبد الباسط عبد الصمد",
            "محمد صديق المنشاوي",
            "محمود خليل الحصري",
            "ماهر المعيقلي",
            "عبد الرحمن السديس",
            "ياسر الدوسري"
    };
    public static final String[] SLUGS = {
            "abdulbasit_abdulsamad",
            "mohammed_siddiq_alminshawi",
            "mahmoud_khalil_alhussary",
            "maher",
            "abdulrahman_alsudaes",
            "yasser_aldosari"
    };
    // primary host first: backup.qurango.net, then the main host
    public static final String[] HOSTS = {
            "https://backup.qurango.net/radio/",
            "https://qurango.net/radio/"
    };

    public static final int IDLE = 0, CONNECTING = 1, PLAYING = 2, PAUSED = 3, DEAD = 4, SILENT = 5;

    public static final int MODE_NONE = 0, MODE_STREAM = 1, MODE_FILE = 2;
    public static volatile int mode = MODE_NONE;
    public static volatile int fileSurah = 0;
    public static volatile int posMs = 0, durMs = 0;
    public static volatile int state = IDLE;
    public static volatile int index = 0;
    public static volatile int host = 0;

    public static String url(int i, int h) { return HOSTS[h] + SLUGS[i]; }

    public static String status() {
        switch (state) {
            case CONNECTING: return host == 0 ? "جارٍ الاتصال..." : "جارٍ الاتصال بالسيرفر البديل...";
            case PLAYING: return "بث مباشر";
            case PAUSED: return "موقّف مؤقتاً";
            case DEAD: return "البث مقطوع دابا";
            case SILENT: return "ما كاينش صوت — جرب قارئ آخر";
            default: return "ما كاين حتى بث";
        }
    }
}
