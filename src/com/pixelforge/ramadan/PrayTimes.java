package com.pixelforge.ramadan;

import java.util.Calendar;
import java.util.TimeZone;

// Offline prayer times. The UTC offset always comes from the selected city's own
// timezone (DST included), never from the phone and never from a constant.
public class PrayTimes {
    public static final int FAJR = 0, SUNRISE = 1, DHUHR = 2, ASR = 3, MAGHRIB = 4, ISHA = 5, IMSAK = 6;

    public static TimeZone zone(City c) { return TimeZone.getTimeZone(c.tz); }

    public static Calendar now(City c) { return Calendar.getInstance(zone(c)); }

    // Morocco moved to GMT (UTC+0) on 20 Sep 2026 by Decree 2.26.530, which also
    // repealed the old rule that went back to GMT during Ramadan. Timezone databases
    // on older devices still report +1 for Morocco, so that case is corrected here.
    static final long MOROCCO_GMT_FROM;

    static {
        Calendar u = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        u.clear();
        u.set(2026, Calendar.SEPTEMBER, 20, 2, 0, 0);
        MOROCCO_GMT_FROM = u.getTimeInMillis();
    }

    // UTC noon of that date, used to pick the offset in force that day.
    static long utcNoon(int year, int month, int day) {
        Calendar u = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        u.clear();
        u.set(year, month - 1, day, 12, 0, 0);
        return u.getTimeInMillis();
    }

    // UTC offset in hours for that date in the city's timezone. The offset comes from
    // the timezone data bundled in the app; the phone's own database is only a fallback
    // for a zone the bundle does not know.
    //
    // Morocco is GMT (UTC+0) from 20 September 2026: Decree 2.26.530, published in the
    // Official Bulletin, put clocks back 60 minutes at 2:00 a.m. that day and repealed the
    // 2018 decree that kept the country on UTC+1 outside Ramadan, so there is no Ramadan
    // switch any more. IANA tzdata still ships +60 for Africa/Casablanca on many devices,
    // and the bundled TzRules table carries it too, so this override is what keeps every
    // prayer time right for Moroccan users. Do not remove it as redundant.
    public static double offsetHours(City c, int year, int month, int day) {
        long noon = utcNoon(year, month, day);
        int mins = TzRules.offsetMinutes(c.tz, noon);
        if (mins == Integer.MIN_VALUE) mins = TimeZone.getTimeZone(c.tz).getOffset(noon) / 60000;
        double off = mins / 60.0;
        // Decree 2.26.530: Morocco is GMT from 20 Sep 2026, even on devices whose
        // timezone data still carries the old +1 rule.
        if (noon >= MOROCCO_GMT_FROM && off != 0
                && (c.tz.equals("Africa/Casablanca") || c.tz.equals("Africa/El_Aaiun"))) off = 0;
        return off;
    }

    public static String offsetLabel(double off) {
        int mins = (int) Math.round(off * 60);
        int a = Math.abs(mins);
        String mm = (a % 60) < 10 ? "0" + (a % 60) : String.valueOf(a % 60);
        return "UTC" + (mins < 0 ? "-" : "+") + (a / 60) + ":" + mm;
    }

    // minutes after local midnight, in the city's local time
    public static double[] compute(City city, Method m, int year, int month, int day) {
        double tz = offsetHours(city, year, month, day);
        Calendar cal = Calendar.getInstance(zone(city));
        cal.clear();
        cal.set(year, month - 1, day);
        int doy = cal.get(Calendar.DAY_OF_YEAR);
        double g = 2 * Math.PI * (doy - 1 + (12.0 - tz) / 24.0) / 365.0;
        double eqt = 229.18 * (0.000075 + 0.001868 * Math.cos(g) - 0.032077 * Math.sin(g)
                - 0.014615 * Math.cos(2 * g) - 0.040849 * Math.sin(2 * g)); // minutes
        double decl = 0.006918 - 0.399912 * Math.cos(g) + 0.070257 * Math.sin(g)
                - 0.006758 * Math.cos(2 * g) + 0.000907 * Math.sin(2 * g)
                - 0.002697 * Math.cos(3 * g) + 0.00148 * Math.sin(3 * g); // radians
        double dhuhrTrue = 12 * 60 + tz * 60 - city.lng * 4 - eqt; // minutes
        double latR = Math.toRadians(city.lat);

        // Each prayer is computed from true noon and adjusted on its own, so one
        // convention's precaution minutes never shift the others.
        double[] out = new double[7];
        out[DHUHR] = dhuhrTrue + m.dhuhrAdjust;
        out[SUNRISE] = timeForAngle(dhuhrTrue, latR, decl, -m.sunriseAngle, true) + m.sunriseAdjust;
        out[FAJR] = timeForAngle(dhuhrTrue, latR, decl, -m.fajrAngle, true) + m.fajrAdjust;
        double alt = Math.atan(1.0 / (m.asrFactor + Math.tan(Math.abs(latR - decl))));
        out[ASR] = timeForAlt(dhuhrTrue, latR, decl, alt, false);
        out[MAGHRIB] = timeForAngle(dhuhrTrue, latR, decl, -m.sunriseAngle, false) + m.maghribMinutes + m.maghribAdjust;
        out[ISHA] = m.ishaMinutes > 0
                ? out[MAGHRIB] + m.ishaMinutes
                : timeForAngle(dhuhrTrue, latR, decl, -m.ishaAngle, false) + m.ishaAdjust;

        // High latitude: the sun never reaches the angle. Fall back to the angle-based
        // night portion (angle/60 of the night), the convention most prayer tables use.
        double night = 24 * 60 - (out[MAGHRIB] - out[SUNRISE]);
        if (Double.isNaN(out[FAJR])) out[FAJR] = out[SUNRISE] - night * (m.fajrAngle / 60.0) + m.fajrAdjust;
        if (Double.isNaN(out[ISHA])) out[ISHA] = out[MAGHRIB] + night * (m.ishaAngle / 60.0) + m.ishaAdjust;
        if (Double.isNaN(out[SUNRISE]) || Double.isNaN(out[MAGHRIB])) {
            // no sunrise/sunset at all (polar day/night): split the day evenly
            out[SUNRISE] = dhuhrTrue - 6 * 60;
            out[MAGHRIB] = dhuhrTrue + 6 * 60;
        }
        out[IMSAK] = out[FAJR] - m.imsakMinutes;
        return out;
    }

    static double timeForAngle(double dhuhr, double latR, double decl, double angleDeg, boolean morning) {
        double a = Math.toRadians(angleDeg);
        double cosH = (Math.sin(a) - Math.sin(latR) * Math.sin(decl)) / (Math.cos(latR) * Math.cos(decl));
        if (cosH < -1 || cosH > 1) return Double.NaN;
        double H = Math.toDegrees(Math.acos(cosH)) * 4; // minutes
        return morning ? dhuhr - H : dhuhr + H;
    }

    static double timeForAlt(double dhuhr, double latR, double decl, double altR, boolean morning) {
        double cosH = (Math.sin(altR) - Math.sin(latR) * Math.sin(decl)) / (Math.cos(latR) * Math.cos(decl));
        if (cosH < -1 || cosH > 1) return Double.NaN;
        double H = Math.toDegrees(Math.acos(cosH)) * 4;
        return morning ? dhuhr - H : dhuhr + H;
    }

    public static String fmt(double mins) {
        if (Double.isNaN(mins)) return "--";
        int m = (int) Math.round(mins) % (24 * 60);
        if (m < 0) m += 24 * 60;
        return (m / 60) + ":" + (m % 60 < 10 ? "0" : "") + (m % 60);
    }
}
