package com.pixelforge.ramadan;

// Calculation conventions. Angles in degrees; adjustments in minutes.
public class Method {
    public final int id;
    public final String ar, en;
    public final double fajrAngle, ishaAngle, sunriseAngle, asrFactor;
    public final int ishaMinutes, maghribMinutes, imsakMinutes;
    public final int fajrAdjust, sunriseAdjust, dhuhrAdjust, maghribAdjust, ishaAdjust;

    Method(int id, String ar, String en, double fajrAngle, double ishaAngle, int ishaMinutes,
           double asrFactor, double sunriseAngle, int fajrAdjust, int sunriseAdjust,
           int dhuhrAdjust, int maghribAdjust, int ishaAdjust) {
        this.id = id; this.ar = ar; this.en = en;
        this.fajrAngle = fajrAngle; this.ishaAngle = ishaAngle;
        this.ishaMinutes = ishaMinutes; this.asrFactor = asrFactor;
        this.sunriseAngle = sunriseAngle;
        this.fajrAdjust = fajrAdjust; this.sunriseAdjust = sunriseAdjust;
        this.dhuhrAdjust = dhuhrAdjust; this.maghribAdjust = maghribAdjust;
        this.ishaAdjust = ishaAdjust;
        this.maghribMinutes = 0;
        this.imsakMinutes = 10;
    }

    public static final Method[] ALL = {
            new Method(0, "رابطة العالم الإسلامي", "Muslim World League", 18, 17, 0, 1, 0.833, 0, 0, 0, 0, 0),
            new Method(1, "أمريكا الشمالية - ISNA", "ISNA (North America)", 15, 15, 0, 1, 0.833, 0, 0, 0, 0, 0),
            new Method(2, "مصر", "Egyptian Authority", 19.5, 17.5, 0, 1, 0.833, 0, 0, 0, 0, 0),
            new Method(3, "أم القرى", "Umm al-Qura", 18.5, 0, 90, 1, 0.833, 0, 0, 0, 0, 0),
            new Method(4, "كراتشي", "Karachi", 18, 18, 0, 1, 0.833, 0, 0, 0, 0, 0),
            new Method(5, "المغرب - وزارة الأوقاف", "Morocco (Habous)", 18, 17, 0, 1, 1.5, -6, 0, 5, 2, 0),
            new Method(6, "تركيا - ديانت", "Turkey (Diyanet)", 18, 17, 0, 1, 0.833, 0, 0, 0, 0, 0),
            new Method(7, "دبي", "Dubai", 18.2, 18.2, 0, 1, 0.833, 0, 0, 0, 0, 0),
            new Method(8, "الكويت", "Kuwait", 18, 17.5, 0, 1, 0.833, 0, 0, 0, 0, 0),
            new Method(9, "قطر", "Qatar", 18, 0, 90, 1, 0.833, 0, 0, 0, 0, 0),
            new Method(10, "سنغافورة", "Singapore", 20, 18, 0, 1, 0.833, 0, 0, 0, 0, 0),
            new Method(11, "فرنسا - UOIF", "France (UOIF)", 12, 12, 0, 1, 0.833, 0, 0, 0, 0, 0),
            new Method(12, "روسيا", "Russia", 16, 15, 0, 1, 0.833, 0, 0, 0, 0, 0)
    };

    public static Method byId(int id) {
        for (int i = 0; i < ALL.length; i++) if (ALL[i].id == id) return ALL[i];
        return ALL[0];
    }

    // Default convention per country, following the local authority most apps use.
    public static Method defaultFor(String cc) {
        if (cc == null) return ALL[0];
        if (cc.equals("SA") || cc.equals("YE")) return byId(3);
        if (cc.equals("AE")) return byId(7);
        if (cc.equals("KW")) return byId(8);
        if (cc.equals("QA")) return byId(9);
        if (cc.equals("US") || cc.equals("CA")) return byId(1);
        if (cc.equals("EG") || cc.equals("SD")) return byId(2);
        if (cc.equals("MA")) return byId(5);
        if (cc.equals("TR")) return byId(6);
        if (cc.equals("SG") || cc.equals("MY")) return byId(10);
        if (cc.equals("FR")) return byId(11);
        if (cc.equals("RU")) return byId(12);
        if (cc.equals("PK") || cc.equals("IN") || cc.equals("BD") || cc.equals("AF")) return byId(4);
        return byId(0);
    }

    public String name(boolean arabic) { return arabic ? ar : en; }
}
