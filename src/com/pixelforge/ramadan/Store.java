package com.pixelforge.ramadan;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Calendar;

public class Store {
    SharedPreferences sp;
    public Store(Context c) { if (c != null) sp = c.getSharedPreferences("ram", 0); }

    public static final int DAYS = 30;
    public static final int PAGES = 604; // mushaf pages

    // --- city and calculation method ---
    public int getCity() {
        if (sp == null) return 0;
        int i = sp.getInt("city", 0);
        if (i < 0 || i >= Cities.ALL.length) i = 0;
        return i;
    }

    public void setCity(int i) {
        if (i < 0) i = Cities.ALL.length - 1;
        if (i >= Cities.ALL.length) i = 0;
        if (sp != null) sp.edit().putInt("city", i).apply();
    }

    public City city() { return Cities.ALL[getCity()]; }

    // -1 means: follow the selected city's country convention
    public int getMethodId() { return sp == null ? -1 : sp.getInt("method", -1); }

    public void setMethodId(int id) { if (sp != null) sp.edit().putInt("method", id).apply(); }

    public Method method() {
        int id = getMethodId();
        return id < 0 ? Method.defaultFor(city().cc) : Method.byId(id);
    }

    // --- ramadan dates, in the selected city's timezone ---
    public long ramadanStartMs() {
        Calendar c = PrayTimes.now(city());
        c.clear();
        c.set(2027, Calendar.FEBRUARY, 8); // expected, moon sighting may shift
        return c.getTimeInMillis();
    }

    public long todayMs() {
        Calendar c = PrayTimes.now(city());
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public int daysUntilRamadan() {
        return (int) Math.round((ramadanStartMs() - todayMs()) / 86400000.0);
    }

    // 1..30 during Ramadan, 0 before, 31 after
    public int ramadanDay() {
        int d = (int) Math.floor((todayMs() - ramadanStartMs()) / 86400000.0) + 1;
        if (d < 1) return 0;
        if (d > DAYS) return 31;
        return d;
    }

    // --- reading position ---
    public int lastSurah() { return sp == null ? 1 : sp.getInt("lastSurah", 1); }
    public void setLastSurah(int s) { if (sp != null) sp.edit().putInt("lastSurah", s).apply(); }
    public int lastAyah() { return sp == null ? 1 : sp.getInt("lastAyah", 1); }
    public void setLastAyah(int a) { if (sp != null) sp.edit().putInt("lastAyah", a).apply(); }

    public int getBookmarkSurah() { return sp == null ? -1 : sp.getInt("bmS", -1); }
    public int getBookmarkAyah() { return sp == null ? 1 : sp.getInt("bmA", 1); }
    public void setBookmark(int s, int a) { if (sp != null) sp.edit().putInt("bmS", s).putInt("bmA", a).apply(); }
    public void clearBookmark() { if (sp != null) sp.edit().remove("bmS").remove("bmA").apply(); }

    static Store one;
    public static Store get(android.content.Context c) { return new Store(c); }

    public long downloadId(int r, int s) { return sp == null ? -1 : sp.getLong("dl_" + r + "_" + s, -1); }
    public void setDownloadId(int r, int s, long id) { if (sp != null) sp.edit().putLong("dl_" + r + "_" + s, id).apply(); }
    public void clearDownloadId(int r, int s) { if (sp != null) sp.edit().remove("dl_" + r + "_" + s).apply(); }

    // --- khatma ---
    public int pagesRead() { return sp.getInt("pages", 0); }
    public void addPages(int n) { sp.edit().putInt("pages", Math.max(0, Math.min(pagesRead() + n, PAGES * khatmas()))).apply(); }
    public void resetPages() { sp.edit().putInt("pages", 0).apply(); }
    public int khatmas() { return sp.getInt("khatmas", 1); }
    public void setKhatmas(int k) { sp.edit().putInt("khatmas", k).apply(); }
    public int totalPages() { return PAGES * khatmas(); }

    public int pagesPerDay() {
        int rd = ramadanDay();
        int daysLeft = rd >= 1 && rd <= DAYS ? DAYS - rd + 1 : DAYS;
        int left = totalPages() - pagesRead();
        return (int) Math.ceil((double) left / Math.max(1, daysLeft));
    }

    // --- adhkar, reset daily ---
    void dayRollover(String prefix) {
        long last = sp.getLong(prefix + "day", -1);
        if (last != todayMs()) {
            SharedPreferences.Editor e = sp.edit().putLong(prefix + "day", todayMs());
            for (int i = 0; i < 10; i++) e.putInt(prefix + i, 0);
            e.apply();
        }
    }
    public int dhikrCount(boolean sabah, int i) {
        String pr = sabah ? "s" : "m";
        dayRollover(pr);
        return sp.getInt(pr + i, 0);
    }
    public void tapDhikr(boolean sabah, int i, int target) {
        String pr = sabah ? "s" : "m";
        dayRollover(pr);
        int v = sp.getInt(pr + i, 0);
        if (v < target) sp.edit().putInt(pr + i, v + 1).apply();
    }
    public void resetDhikr(boolean sabah, int i) {
        sp.edit().putInt((sabah ? "s" : "m") + i, 0).apply();
    }

    // --- goals, reset daily, streak ---
    void goalRollover() {
        long last = sp.getLong("gday", -1);
        if (last != todayMs()) {
            boolean allDone = sp.getBoolean("gall", false);
            SharedPreferences.Editor e = sp.edit().putLong("gday", todayMs()).putBoolean("gall", false);
            if (last > 0 && !allDone) e.putInt("streak", 0);
            for (int i = 0; i < goalCount(); i++) e.putBoolean("g" + i, false);
            e.apply();
        }
    }
    public boolean goal(int i) { goalRollover(); return sp.getBoolean("g" + i, false); }
    public void toggleGoal(int i) {
        goalRollover();
        sp.edit().putBoolean("g" + i, !sp.getBoolean("g" + i, false)).apply();
        boolean all = true;
        for (int k = 0; k < goalCount(); k++) if (!sp.getBoolean("g" + k, false)) all = false;
        if (all && !sp.getBoolean("gall", false)) {
            sp.edit().putBoolean("gall", true).putInt("streak", sp.getInt("streak", 0) + 1).apply();
        } else if (!all) sp.edit().putBoolean("gall", false).apply();
    }
    public int streak() { goalRollover(); return sp.getInt("streak", 0); }

    // --- goals the owner adds himself, kept after the six built-in ones ---
    public String[] userGoals() {
        if (sp == null) return new String[0];
        String s = sp.getString("ugoals", "");
        if (s == null || s.length() == 0) return new String[0];
        return s.split("\n");
    }

    public int goalCount() { return Adhkar.GOALS.length + userGoals().length; }

    public String goalText(int i) {
        if (i < 0) return "";
        if (i < Adhkar.GOALS.length) return Adhkar.GOALS[i][0];
        String[] u = userGoals();
        int k = i - Adhkar.GOALS.length;
        return k < u.length ? u[k] : "";
    }

    // Appends one typed goal. Returns false when it is blank, already on the list, or the list is full.
    public boolean addGoal(String text) {
        if (sp == null || text == null) return false;
        String t = text.trim().replace('\n', ' ').replace('\r', ' ');
        while (t.indexOf("  ") >= 0) t = t.replace("  ", " ");
        if (t.length() == 0) return false;
        if (t.length() > 80) t = t.substring(0, 80).trim();
        int n = goalCount();
        if (n >= 40) return false;
        for (int i = 0; i < n; i++) if (goalText(i).equals(t)) return false;
        String[] u = userGoals();
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < u.length; i++) { if (i > 0) b.append('\n'); b.append(u[i]); }
        if (b.length() > 0) b.append('\n');
        b.append(t);
        sp.edit().putString("ugoals", b.toString()).apply();
        return true;
    }
}
