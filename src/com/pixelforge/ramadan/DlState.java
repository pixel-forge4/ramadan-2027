package com.pixelforge.ramadan;

// Plain state shared by the download screen and the DownloadManager helper (no Android deps).
public class DlState {
    public static final String[] RECITERS = {
            "عبد الباسط عبد الصمد", "محمد صديق المنشاوي", "محمود خليل الحصري",
            "ماهر المعيقلي", "عبد الرحمن السديس", "ياسر الدوسري"
    };
    // Five reciters stream from mp3quran v3; Abdulbasit only exists there at 32 kbps, so he comes
    // from quranicaudio, whose base path is the 192 kbps set (64/96/128 return 404).
    public static final String[] BASES = {
            "https://download.quranicaudio.com/quran/abdul_basit_murattal/",
            "https://cdn.mp3quran.net/audio/muhammad-minshawi/r1/",
            "https://cdn.mp3quran.net/audio/mahmoud-husary/r1/",
            "https://cdn.mp3quran.net/audio/maher-muaiqly/r1/",
            "https://cdn.mp3quran.net/audio/abdulrahman-sudais/r1/",
            "https://cdn.mp3quran.net/audio/yasser-dosari/r1/"
    };
    public static final int NONE = 0, QUEUED = 1, RUNNING = 2, DONE = 3, FAILED = 4;
    public static int[] state = new int[115];
    public static int[] progress = new int[115];
    public static int reciter = 0;
}
