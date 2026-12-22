package com.pixelforge.ramadan;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import java.util.ArrayList;
import java.util.Calendar;

// Every screen is built from the same blocks, in the same order:
// header -> ring -> two chips -> section caption -> rows -> footer line.
public class RRenderer {
    public static final String[] TAB_LABELS = {"رئيسية", "المواقيت", "الختمة", "الأذكار", "أهدافي"};
    static final String[] PRAYER_NAMES = {"الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء"};
    static final String[] MONTHS = {"يناير", "فبراير", "مارس", "أبريل", "ماي", "يونيو", "يوليوز",
            "غشت", "شتنبر", "أكتوبر", "نونبر", "دجنبر"};
    static final String[] DAYS = {"الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"};

    Design d;
    int w, h, screen = 0;
    public int quranSurah = 1;
    public int topAyah = 1, pendingAyah = -1;
    public RectF btnRadioPlay = new RectF(), btnRadioStop = new RectF(), btnRadioOpen = new RectF(), btnRadioRetry = new RectF();
    public RectF btnDlOpen = new RectF(), btnDlClear = new RectF();
    public RectF[] dlReciters = new RectF[DlState.RECITERS.length];
    public ArrayList<RectF> dlRows = new ArrayList<RectF>(), dlActs = new ArrayList<RectF>();
    public RectF btnPlPlay = new RectF(), btnPlPrev = new RectF(), btnPlNext = new RectF(), btnPlSeek = new RectF();
    public RectF[] radioRows = new RectF[Radio.NAMES.length];
    public float scrollRequest = -1;
    public RectF btnBookmark = new RectF();
    public RectF btnAddGoal = new RectF(), goalCard = new RectF(), goalField = new RectF(),
            goalOk = new RectF(), goalCancel = new RectF();
    public boolean goalAdd;
    public String goalDraft = "";
    public RectF btnBack = new RectF(), btnSurahOpen = new RectF(), btnResume = new RectF();
    boolean sabah = true;

    public RectF[] tabs = new RectF[5];
    public RectF btnCityPrev = new RectF(), btnCityNext = new RectF(), btnCityName = new RectF(),
            btnMethod = new RectF(), btnSources = new RectF(), btnSrcBack = new RectF(),
            btnP1 = new RectF(), btnP5 = new RectF(), btnP20 = new RectF(), btnReset = new RectF(),
            btnK1 = new RectF(), btnK2 = new RectF(), btnSabah = new RectF(), btnMasaa = new RectF();
    public ArrayList<RectF> items = new ArrayList<RectF>();
    public float contentH, topPad, scrollMax = -1;
    String footerText;

    public void compute(int W, int H) {
        w = W; h = H;
        d = new Design(W, H);
        topPad = d.sp(Design.S_XL);
        float navH = d.sp(64), navBottom = h - d.sp(Design.S_M);
        float gap = d.sp(4), m = d.sp(-4);
        float left = d.sp(Design.S_L) + m, right = w - d.sp(Design.S_L) - m;
        float iw = (right - left - gap * 6) / 5f;
        for (int i = 0; i < 5; i++) {
            float rgt = right - gap - i * (iw + gap);
            tabs[i] = new RectF(rgt - iw, navBottom - navH + d.sp(Design.S_XS), rgt, navBottom - d.sp(Design.S_XS));
        }
        float btn = d.sp(34), side = d.sp(Design.S_XS);
        btnCityPrev.set(w - d.sp(Design.S_L) - side - btn, topPad, w - d.sp(Design.S_L) - side, topPad + btn);
        btnCityNext.set(d.sp(Design.S_L) + side, topPad, d.sp(Design.S_L) + side + btn, topPad + btn);
        btnCityName.set(w * 0.25f, topPad, w * 0.75f, topPad + btn);
    }

    public int contentBottom() { return (int) (h - d.sp(Design.S_M + 64 + 12)); }

    // ---------- shared blocks ----------
    float shell(Canvas c, String title, String subtitle) { return shell(c, title, subtitle, false); }

    float shell(Canvas c, String title, String subtitle, boolean back) {
        d.header(c, title, subtitle, back ? 2 : 0);
        float side = d.sp(Design.S_XS), btn = d.sp(34);
        float x = d.sp(Design.S_L) + side;
        btnBack.set(x, topPad, x + btn, topPad + btn);
        btnCityPrev.set(w - d.sp(Design.S_L) - side - btn, topPad, w - d.sp(Design.S_L) - side, topPad + btn);
        return topPad + d.sp(34) + d.sp(Design.S_M);
    }

    float ringBlock(Canvas c, float y, float frac, String label, String value, String cdLabel, String cdValue) {
        float R = d.sp(98);
        // Clear the header's date line: the arc's top edge used to sit on the subtitle baseline.
        float top = y + d.sp(14);
        d.ring(c, w / 2f, top + R, R, frac, label, value, cdLabel, cdValue);
        return top + 2 * R;
    }

    float chipsBlock(Canvas c, float y, RectF rightRect, RectF leftRect, String rightLabel, String rightValue,
                     String leftLabel, String leftValue, boolean rightActive, boolean leftActive) {
        float chipH = d.sp(56), gap = d.sp(Design.S_S);
        float chipW = (w - 2 * d.sp(Design.S_L) - gap) / 2f;
        rightRect.set(w - d.sp(Design.S_L) - chipW, y, w - d.sp(Design.S_L), y + chipH);
        leftRect.set(d.sp(Design.S_L), y, d.sp(Design.S_L) + chipW, y + chipH);
        if (rightActive || leftActive) {
            d.button(c, rightRect, false);
            d.button(c, leftRect, false);
            if (rightActive) { d.fill(c, rightRect, d.sp(Design.R_CHIP), 0x33C8A45C); d.surface(c, rightRect, d.sp(Design.R_CHIP), 0x33C8A45C, 0x1AC8A45C, 0x8CD6B265); }
            if (leftActive) { d.fill(c, leftRect, d.sp(Design.R_CHIP), 0x33C8A45C); d.surface(c, leftRect, d.sp(Design.R_CHIP), 0x33C8A45C, 0x1AC8A45C, 0x8CD6B265); }
            d.text(c, rightLabel, rightRect.right - d.sp(13), rightRect.centerY() + d.sp(5), Design.T_CHIP_LABEL, Design.kufiB,
                    rightActive ? 0xFFF5E7C4 : Design.M2, Paint.Align.RIGHT, false);
            d.text(c, rightValue, rightRect.left + d.sp(13), rightRect.centerY() + d.sp(6), Design.T_CHIP_VALUE, Design.plexM,
                    0xFFF1E8D6, Paint.Align.LEFT, false);
            d.text(c, leftLabel, leftRect.right - d.sp(13), leftRect.centerY() + d.sp(5), Design.T_CHIP_LABEL, Design.kufiB,
                    leftActive ? 0xFFF5E7C4 : Design.M2, Paint.Align.RIGHT, false);
            d.text(c, leftValue, leftRect.left + d.sp(13), leftRect.centerY() + d.sp(6), Design.T_CHIP_VALUE, Design.plexM,
                    0xFFF1E8D6, Paint.Align.LEFT, false);
        } else {
            d.chip(c, rightRect, rightLabel, rightValue);
            d.chip(c, leftRect, leftLabel, leftValue);
        }
        return y + chipH;
    }

    float rowsBlock(Canvas c, float y, String[][] rows, int activeIndex, float rowH, float gap) {
        for (int i = 0; i < rows.length; i++) {
            RectF r = new RectF(d.sp(Design.S_L), y, w - d.sp(Design.S_L), y + rowH);
            d.row(c, r, rows[i][0], rows[i][1], i == activeIndex);
            y += rowH + gap;
        }
        return y;
    }

    void footer(Canvas c, String text) {
        footerText = text;
    }

    static String ayahCount(int n) {
        if (n == 1) return "آية واحدة";
        if (n == 2) return "آيتان";
        if (n >= 3 && n <= 10) return n + " آيات";
        return n + " آية";
    }

    String dateLine(Calendar now) {
        return DAYS[now.get(Calendar.DAY_OF_WEEK) - 1] + " " + now.get(Calendar.DAY_OF_MONTH) + " " + MONTHS[now.get(Calendar.MONTH)];
    }

    public void draw(Canvas c, Store st, int scr, float scroll, boolean sab, long now) {
        screen = scr; sabah = sab; scrollMax = -1;
        d.background(c);
        items.clear();
        footerText = null;
        if (scr == 0) drawHome(c, st);
        else if (scr == 1) drawTimes(c, st);
        else if (scr == 2) drawKhatma(c, st);
        else if (scr == 3) drawAdhkar(c, st, scroll);
        else if (scr == 4) drawGoals(c, st, scroll);
        else if (scr == 5) drawSurahList(c, st, scroll);
        else if (scr == 6) drawReader(c, st, scroll);
        else if (scr == 7) drawRadio(c, st);
        else if (scr == 8) drawDownloads(c, st, scroll);
        else drawPlayer(c, st);
        int active = scr == 5 || scr == 6 || scr == 8 || scr == 9 ? 2 : (scr == 7 ? -1 : scr);
        d.nav(c, active, TAB_LABELS);
        if (footerText != null)
            d.text(c, footerText, w / 2f, h - d.sp(Design.S_M + 64 + 30), Design.T_META, Design.plex, Design.M2, Paint.Align.CENTER, false);
        if (goalAdd && scr == 4) drawGoalSheet(c, st);
    }

    static int nextIndex(double[] t, double minutes) {
        for (int i = 0; i < 6; i++) if (t[i] > minutes) return i;
        return 0;
    }

    static String countdown(double secs) {
        if (secs < 0) secs = 0;
        int s = (int) (secs % 60), m = (int) ((secs / 60) % 60), hh = (int) (secs / 3600);
        return hh + ":" + (m < 10 ? "0" : "") + m + ":" + (s < 10 ? "0" : "") + s;
    }

    // ---------- screens ----------
    void drawTimes(Canvas c, Store st) {
        City city = st.city();
        Method m = st.method();
        Calendar now = PrayTimes.now(city);
        int yr = now.get(Calendar.YEAR), mo = now.get(Calendar.MONTH) + 1, dy = now.get(Calendar.DAY_OF_MONTH);
        double[] t = PrayTimes.compute(city, m, yr, mo, dy);
        float y = shell(c, city.name(true), dateLine(now));

        double minutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE) + now.get(Calendar.SECOND) / 60.0;
        int idx = nextIndex(t, minutes);
        double prev = idx == 0 ? t[5] - 24 * 60 : t[idx - 1];
        double next = t[idx];
        double frac = idx == 0
                ? (minutes + 24 * 60 - t[5]) / Math.max(1, (24 * 60 - t[5]) + t[0])
                : (minutes - prev) / Math.max(1, next - prev);
        y = ringBlock(c, y, (float) Math.max(0, Math.min(1, frac)), PRAYER_NAMES[idx],
                PrayTimes.fmt(t[idx]), "متبقٍ", countdown((next - minutes) * 60));

        y = chipsBlock(c, y + d.sp(Design.S_M), new RectF(), new RectF(),
                "الإمساك", PrayTimes.fmt(t[PrayTimes.IMSAK]),
                "الإفطار", PrayTimes.fmt(t[PrayTimes.MAGHRIB]), false, false) + d.sp(Design.S_XL);
        d.caption(c, y, "مواقيت اليوم");

        String[][] rows = new String[6][];
        for (int i = 0; i < 6; i++) rows[i] = new String[]{PRAYER_NAMES[i], PrayTimes.fmt(t[i])};
        y = rowsBlock(c, y + d.sp(Design.S_M), rows, idx, d.sp(46), d.sp(8));

        btnMethod.set(w * 0.2f, h - d.sp(Design.S_M + 64 + 36), w * 0.8f, h - d.sp(Design.S_M + 64 + 16));
        footer(c, m.name(true) + " · " + PrayTimes.offsetLabel(PrayTimes.offsetHours(city, yr, mo, dy)));
    }

    void drawHome(Canvas c, Store st) {
        City city = st.city();
        Calendar now = PrayTimes.now(city);
        int yr = now.get(Calendar.YEAR), mo = now.get(Calendar.MONTH) + 1, dy = now.get(Calendar.DAY_OF_MONTH);
        double[] t = PrayTimes.compute(city, st.method(), yr, mo, dy);
        float y = shell(c, "رفيق رمضان", dateLine(now));

        int rd = st.ramadanDay(), daysLeft = st.daysUntilRamadan();
        if (rd >= 1 && rd <= Store.DAYS)
            y = ringBlock(c, y, rd / (float) Store.DAYS, "يوم من رمضان", String.valueOf(rd), "باقي", (Store.DAYS - rd) + " يوم");
        else if (rd == 0)
            y = ringBlock(c, y, 1f - Math.min(1f, daysLeft / 365f), "باقي على رمضان", String.valueOf(daysLeft), "البداية", "8 فبراير");
        else
            y = ringBlock(c, y, 1f, "تقبل الله", "1448", "رمضان القادم", "1449");

        y = chipsBlock(c, y + d.sp(Design.S_M), new RectF(), new RectF(),
                "صفحات الختمة", st.pagesRead() + " من " + st.totalPages(),
                "أيام متتالية", String.valueOf(st.streak()), false, false) + d.sp(Design.S_XL);
        d.caption(c, y, "اليوم");

        double minutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        int idx = nextIndex(t, minutes);
        String[][] rows = {
                {"الإمساك", PrayTimes.fmt(t[PrayTimes.IMSAK])},
                {"الإفطار", PrayTimes.fmt(t[PrayTimes.MAGHRIB])},
                {"الصلاة القادمة", PRAYER_NAMES[idx] + "  " + PrayTimes.fmt(t[idx])},
                {"ورد الختمة اليومي", st.pagesPerDay() + " صفحة"},
                {"الراديو", Radio.state == Radio.PLAYING ? "شغّال دابا" : "بث مباشر"},
        };
        float rh = d.sp(46), rg = d.sp(8);
        float yEnd = rowsBlock(c, y + d.sp(Design.S_M), rows, 2, rh, rg);
        btnRadioOpen.set(d.sp(Design.S_L), yEnd - rg - rh, w - d.sp(Design.S_L), yEnd - rg);
        footer(c, st.method().name(true));
    }

    void drawKhatma(Canvas c, Store st) {
        City city = st.city();
        Calendar now = PrayTimes.now(city);
        float y = shell(c, "مخطط الختمة", dateLine(now));

        float frac = Math.min(1f, st.pagesRead() / (float) Math.max(1, st.totalPages()));
        y = ringBlock(c, y, frac, "قرأت", String.valueOf(st.pagesRead()), "من", String.valueOf(st.totalPages()));

        float chipH = d.sp(56), gap = d.sp(Design.S_S);
        float chipW = (w - 2 * d.sp(Design.S_L) - gap) / 2f;
        y += d.sp(Design.S_M);
        btnK1.set(w - d.sp(Design.S_L) - chipW, y, w - d.sp(Design.S_L), y + chipH);
        btnK2.set(d.sp(Design.S_L), y, d.sp(Design.S_L) + chipW, y + chipH);
        boolean one = st.khatmas() == 1;
        d.surface(c, btnK1, d.sp(Design.R_CHIP), one ? 0x33C8A45C : 0x0EFFFFFF, one ? 0x1AC8A45C : 0x04FFFFFF, one ? 0x8CD6B265 : 0x38C8A45C);
        d.surface(c, btnK2, d.sp(Design.R_CHIP), !one ? 0x33C8A45C : 0x0EFFFFFF, !one ? 0x1AC8A45C : 0x04FFFFFF, !one ? 0x8CD6B265 : 0x38C8A45C);
        d.text(c, "ختمة واحدة", btnK1.centerX(), btnK1.centerY() + d.sp(5), Design.T_CHIP_LABEL, Design.kufiB, one ? 0xFFF5E7C4 : Design.M2, Paint.Align.CENTER, false);
        d.text(c, "ختمتان", btnK2.centerX(), btnK2.centerY() + d.sp(5), Design.T_CHIP_LABEL, Design.kufiB, !one ? 0xFFF5E7C4 : Design.M2, Paint.Align.CENTER, false);
        y += chipH + d.sp(Design.S_XL);
        d.caption(c, y, "أضف الصفحات التي قرأتها");

        float rowH = d.sp(46), rgap = d.sp(8);
        float by = y + d.sp(Design.S_M);
        float bw = (w - 2 * d.sp(Design.S_L) - rgap * 2) / 3f;
        btnP20.set(w - d.sp(Design.S_L) - bw, by, w - d.sp(Design.S_L), by + rowH);
        btnP5.set(btnP20.left - rgap - bw, by, btnP20.left - rgap, by + rowH);
        btnP1.set(btnP5.left - rgap - bw, by, btnP5.left - rgap, by + rowH);
        d.button(c, btnP20, false); d.button(c, btnP5, false); d.button(c, btnP1, false);
        d.text(c, "+20", btnP20.centerX(), btnP20.centerY() + d.sp(6), Design.T_VALUE, Design.plexM, 0xFFF1E8D6, Paint.Align.CENTER, false);
        d.text(c, "+5", btnP5.centerX(), btnP5.centerY() + d.sp(6), Design.T_VALUE, Design.plexM, 0xFFF1E8D6, Paint.Align.CENTER, false);
        d.text(c, "+1", btnP1.centerX(), btnP1.centerY() + d.sp(6), Design.T_VALUE, Design.plexM, 0xFFF1E8D6, Paint.Align.CENTER, false);

        String[][] rows = {
                {"افتح المصحف", Quran.surahCount() + " سورة"},
                {"متابعة القراءة", Quran.NAMES[st.lastSurah() - 1]},
                {"تنزيل السور", "استمع بدون نت"},
                {"إعادة من الصفر", ""},
        };
        float ry = by + rowH + d.sp(Design.S_M);
        rowsBlock(c, ry, rows, -1, rowH, rgap);
        btnSurahOpen.set(d.sp(Design.S_L), ry, w - d.sp(Design.S_L), ry + rowH);
        btnResume.set(d.sp(Design.S_L), ry + rowH + rgap, w - d.sp(Design.S_L), ry + 2 * rowH + rgap);
        btnDlOpen.set(d.sp(Design.S_L), ry + 2 * (rowH + rgap), w - d.sp(Design.S_L), ry + 2 * (rowH + rgap) + rowH);
        btnReset.set(d.sp(Design.S_L), ry + 3 * (rowH + rgap), w - d.sp(Design.S_L), ry + 3 * (rowH + rgap) + rowH);
        footer(c, st.method().name(true));
    }

    void drawAdhkar(Canvas c, Store st, float scroll) {
        City city = st.city();
        Calendar now = PrayTimes.now(city);
        float y = shell(c, "الأذكار", dateLine(now));

        float chipH = d.sp(46), gap = d.sp(Design.S_S);
        float chipW = (w - 2 * d.sp(Design.S_L) - gap) / 2f;
        btnSabah.set(w - d.sp(Design.S_L) - chipW, y, w - d.sp(Design.S_L), y + chipH);
        btnMasaa.set(d.sp(Design.S_L), y, d.sp(Design.S_L) + chipW, y + chipH);
        d.surface(c, btnSabah, d.sp(Design.R_CHIP), sabah ? 0x33C8A45C : 0x0EFFFFFF, sabah ? 0x1AC8A45C : 0x04FFFFFF, sabah ? 0x8CD6B265 : 0x38C8A45C);
        d.surface(c, btnMasaa, d.sp(Design.R_CHIP), !sabah ? 0x33C8A45C : 0x0EFFFFFF, !sabah ? 0x1AC8A45C : 0x04FFFFFF, !sabah ? 0x8CD6B265 : 0x38C8A45C);
        d.text(c, "الصباح", btnSabah.centerX(), btnSabah.centerY() + d.sp(5), Design.T_CHIP_LABEL + 1.5f, Design.kufiB, sabah ? 0xFFF5E7C4 : Design.M2, Paint.Align.CENTER, false);
        d.text(c, "المساء", btnMasaa.centerX(), btnMasaa.centerY() + d.sp(5), Design.T_CHIP_LABEL + 1.5f, Design.kufiB, !sabah ? 0xFFF5E7C4 : Design.M2, Paint.Align.CENTER, false);

        float capY = y + chipH + d.sp(Design.S_XL);
        d.caption(c, capY, sabah ? "أذكار الصباح" : "أذكار المساء");

        String[][] list = sabah ? Adhkar.SABAH : Adhkar.MASAA;
        float startY = capY + d.sp(Design.S_M);
        float textW = w - 2 * d.sp(Design.S_L) - d.sp(78);
        float lineH = d.sp(19), rgap = d.sp(8);
        float[] heights = new float[list.length];
        for (int i = 0; i < list.length; i++) {
            int lines = wrap(list[i][0], textW, Design.T_BODY).length;
            heights[i] = Math.max(d.sp(62), lines * lineH + d.sp(30));
        }
        float iy = startY - scroll;
        // Same as the goals list: the rows scroll under the section caption, so clip them
        // to the area below it.
        c.save();
        c.clipRect(0, startY - d.sp(6), w, contentBottom());
        for (int i = 0; i < list.length; i++) {
            RectF r = new RectF(d.sp(Design.S_L), iy, w - d.sp(Design.S_L), iy + heights[i]);
            items.add(r);
            if (r.bottom > startY - d.sp(Design.S_S) && r.top < contentBottom() + d.sp(60)) {
                int target = Integer.parseInt(list[i][1]);
                int cnt = st.dhikrCount(sabah, i);
                boolean done = cnt >= target;
                d.surface(c, r, d.sp(Design.R_ROW), done ? 0x1A4B7A5E : 0x0AFFFFFF, done ? 0x0A4B7A5E : 0x03FFFFFF, done ? 0x554B7A5E : 0x14FFFFFF);
                String[] lines = wrap(list[i][0], textW, Design.T_BODY);
                float ty = r.top + d.sp(24);
                for (int k = 0; k < lines.length; k++) {
                    d.text(c, lines[k], r.right - d.sp(14), ty, Design.T_BODY, Design.kufi, done ? Design.M1 : 0xFFDCD5C6, Paint.Align.RIGHT, false);
                    ty += lineH;
                }
                float bx = r.left + d.sp(30), by = r.centerY();
                pCircle(c, bx, by, d.sp(20), done ? 0xFF3E9B6E : 0x1FC8A45C, done ? 0x00000000 : 0x47C8A45C);
                d.text(c, String.valueOf(cnt), bx, by + d.sp(2), Design.T_ROW, Design.plexM, done ? 0xFFFFFFFF : 0xFFF1E8D6, Paint.Align.CENTER, false);
                d.text(c, "من " + target, bx, by + d.sp(14), Design.T_MICRO, Design.plex, done ? 0xCCFFFFFF : Design.M3, Paint.Align.CENTER, false);
            }
            iy += heights[i] + rgap;
        }
        c.restore();
        float fy = iy + d.sp(Design.S_M);
        d.text(c, "المصادر", w / 2f, fy, Design.T_META, Design.plex, Design.M4, Paint.Align.CENTER, false);
        btnSources.set(w * 0.3f, fy - d.sp(16), w * 0.7f, fy + d.sp(6));
        contentH = fy - startY + scroll + d.sp(30);
    }

    void pCircle(Canvas c, float x, float y, float r, int fillColor, int strokeColor) {
        d.p.setShader(null); d.p.setStyle(Paint.Style.FILL); d.p.setColor(fillColor);
        c.drawCircle(x, y, r, d.p);
        if (strokeColor != 0) {
            d.p.setStyle(Paint.Style.STROKE); d.p.setStrokeWidth(d.sp(1)); d.p.setColor(strokeColor);
            c.drawCircle(x, y, r, d.p);
            d.p.setStyle(Paint.Style.FILL);
        }
    }

    void drawGoals(Canvas c, Store st, float scroll) {
        City city = st.city();
        Calendar now = PrayTimes.now(city);
        float y = shell(c, "أهدافي", dateLine(now));

        y = ringBlock(c, y, Math.min(1f, st.streak() / 30f), "السلسلة", String.valueOf(st.streak()), "يوم", "متتالي");

        int n = st.goalCount(), done = 0;
        for (int i = 0; i < n; i++) if (st.goal(i)) done++;
        y = chipsBlock(c, y + d.sp(Design.S_M), new RectF(), new RectF(),
                "أُنجز اليوم", String.valueOf(done), "الباقي", String.valueOf(n - done),
                false, false) + d.sp(Design.S_XL);
        // Caption with the add control sitting at the right end of its hairline.
        float capY = y, tw = d.textW("أهداف اليوم", Design.T_CAPTION, Design.kufi, false), cx = w / 2f;
        float addR = d.sp(15), addCx = w - d.sp(Design.S_L) - addR, addCy = capY - d.sp(7);
        btnAddGoal.set(addCx - addR - d.sp(6), addCy - addR - d.sp(6), addCx + addR + d.sp(6), addCy + addR + d.sp(6));
        d.text(c, "أهداف اليوم", cx, capY, Design.T_CAPTION, Design.kufi, 0xB3C8A45C, Paint.Align.CENTER, false);
        d.p.setStyle(Paint.Style.STROKE); d.p.setStrokeWidth(d.sp(1)); d.p.setColor(0x2EC8A45C);
        c.drawLine(d.sp(18), capY - d.sp(4), cx - tw / 2 - d.sp(12), capY - d.sp(4), d.p);
        c.drawLine(cx + tw / 2 + d.sp(12), capY - d.sp(4), addCx - addR - d.sp(8), capY - d.sp(4), d.p);
        d.p.setStyle(Paint.Style.FILL);
        pCircle(c, addCx, addCy, addR, 0x1FC8A45C, 0x8CD6B265);
        d.p.setStyle(Paint.Style.STROKE); d.p.setStrokeWidth(d.sp(1.7f)); d.p.setColor(Design.GOLD_LBL);
        c.drawLine(addCx - d.sp(6), addCy, addCx + d.sp(6), addCy, d.p);
        c.drawLine(addCx, addCy - d.sp(6), addCx, addCy + d.sp(6), d.p);
        d.p.setStyle(Paint.Style.FILL);

        float startY = y + d.sp(Design.S_M), rowH = d.sp(56), rgap = d.sp(8);
        float iy = startY - scroll;
        // The list scrolls under the caption; clip it so a row can never ride up over
        // "أهداف اليوم" or the chips above it, and stop the clip on a row boundary so no
        // card is ever sliced by the bottom edge.
        float listTop = startY - d.sp(6);
        float visH = contentBottom() - listTop;
        int fullRows = Math.max(1, (int) Math.floor((visH + rgap) / (rowH + rgap)));
        float listBottom = Math.min(contentBottom(), startY + fullRows * (rowH + rgap) - rgap);
        // The list starts below the ring and the chips, so its scroll range is its own height
        // minus the window the clip leaves, not the whole screen's.
        scrollMax = Math.max(0, (n * (rowH + rgap) - rgap) - (listBottom - listTop));
        c.save();
        c.clipRect(0, listTop, w, listBottom);
        for (int i = 0; i < n; i++) {
            RectF r = new RectF(d.sp(Design.S_L), iy, w - d.sp(Design.S_L), iy + rowH);
            items.add(r);
            boolean ok = st.goal(i);
            d.surface(c, r, d.sp(Design.R_ROW), ok ? 0x1A4B7A5E : 0x0AFFFFFF, ok ? 0x0A4B7A5E : 0x03FFFFFF, ok ? 0x554B7A5E : 0x14FFFFFF);
            d.text(c, st.goalText(i), r.right - d.sp(14), r.centerY() + d.sp(5), Design.T_ROW, Design.kufi, ok ? Design.M1 : 0xFFDCD5C6, Paint.Align.RIGHT, false);
            float cb = d.sp(13), cxr = r.left + d.sp(24), cyr = r.centerY();
            d.p.setStyle(Paint.Style.STROKE); d.p.setStrokeWidth(d.sp(1.6f)); d.p.setColor(ok ? 0xFF3E9B6E : 0x8CC8A45C);
            c.drawRoundRect(new RectF(cxr - cb, cyr - cb, cxr + cb, cyr + cb), d.sp(6), d.sp(6), d.p);
            if (ok) {
                Path ck = new Path();
                ck.moveTo(cxr - cb * 0.5f, cyr);
                ck.lineTo(cxr - cb * 0.1f, cyr + cb * 0.45f);
                ck.lineTo(cxr + cb * 0.55f, cyr - cb * 0.45f);
                d.p.setColor(0xFF3E9B6E); d.p.setStrokeWidth(d.sp(2));
                c.drawPath(ck, d.p);
            }
            d.p.setStyle(Paint.Style.FILL);
            iy += rowH + rgap;
        }
        c.restore();
        float fy = iy + d.sp(Design.S_M);
        d.text(c, st.method().name(true), w / 2f, fy, Design.T_META, Design.plex, Design.M4, Paint.Align.CENTER, false);
        contentH = fy - startY + scroll + d.sp(30);
    }

    // Positions the add sheet without drawing it, so the activity can put its text field
    // exactly on top of the drawn one.
    public void layoutGoalSheet() {
        float pad = d.sp(Design.S_L);
        float cw = w - 2 * d.sp(Design.S_XL);
        float left = (w - cw) / 2f;
        float ch = d.sp(196);
        float top = h * 0.20f;
        goalCard.set(left, top, left + cw, top + ch);
        goalField.set(left + pad, top + d.sp(60), left + cw - pad, top + d.sp(112));
        float gap = d.sp(Design.S_S), bw = (goalField.width() - gap) / 2f;
        goalOk.set(goalField.right - bw, top + ch - d.sp(58), goalField.right, top + ch - d.sp(12));
        goalCancel.set(goalField.left, goalOk.top, goalField.left + bw, goalOk.bottom);
    }

    void drawGoalSheet(Canvas c, Store st) {
        layoutGoalSheet();
        d.p.setStyle(Paint.Style.FILL); d.p.setColor(0xD9070D1C);
        c.drawRect(0, 0, w, h, d.p);
        d.surface(c, goalCard, d.sp(16), 0xFF101B33, 0xFF0B1426, 0x66D6B265);
        d.text(c, "هدف جديد", w / 2f, goalCard.top + d.sp(38), Design.T_TITLE, Design.kufiB, 0xFFEFD79A, Paint.Align.CENTER, false);
        d.surface(c, goalField, d.sp(12), 0x14FFFFFF, 0x08FFFFFF, 0x38C8A45C);
        if (goalDraft == null || goalDraft.length() == 0)
            d.text(c, "اكتب هدفك", goalField.right - d.sp(14), goalField.centerY() + d.sp(5), 13.5f, Design.plex, 0x88A9B5CC, Paint.Align.RIGHT, false);
        d.button(c, goalOk, true);
        d.text(c, "أضف", goalOk.centerX(), goalOk.centerY() + d.sp(6), Design.T_CHIP_LABEL, Design.kufiB, 0xFF0B1426, Paint.Align.CENTER, false);
        d.button(c, goalCancel, false);
        d.text(c, "إلغاء", goalCancel.centerX(), goalCancel.centerY() + d.sp(5), Design.T_CHIP_LABEL, Design.kufiB, Design.M2, Paint.Align.CENTER, false);
    }

    void backChevron(Canvas c) {
        float side = d.sp(Design.S_XS), btn = d.sp(34);
        float x = d.sp(Design.S_L) + side, y = topPad;
        btnBack.set(x, y, x + btn, y + btn);
        d.p.setShader(null); d.p.setStyle(Paint.Style.STROKE); d.p.setStrokeWidth(d.sp(1.8f)); d.p.setColor(Design.GOLD_LBL);
        float cx = x + btn / 2f + d.sp(2), cy = y + btn / 2f, r = d.sp(6);
        c.drawLine(cx + r * 0.4f, cy - r, cx - r * 0.5f, cy, d.p);
        c.drawLine(cx - r * 0.5f, cy, cx + r * 0.4f, cy + r, d.p);
        d.p.setStyle(Paint.Style.FILL);
    }

    void drawSurahList(Canvas c, Store st, float scroll) {
        Calendar now = PrayTimes.now(st.city());
        float y = shell(c, "المصحف", Quran.surahCount() + " سورة · " + dateLine(now), true) + d.sp(Design.S_L);
        d.caption(c, y, "اختر سورة");
        float startY = y + d.sp(Design.S_M), rowH = d.sp(52), rgap = d.sp(6);
        float iy = startY - scroll;
        for (int i = 0; i < Quran.surahCount(); i++) {
            RectF r = new RectF(d.sp(Design.S_L), iy, w - d.sp(Design.S_L), iy + rowH);
            items.add(r);
            if (r.bottom > startY - d.sp(Design.S_S) && r.top < contentBottom() + d.sp(60)) {
                d.card(c, r, i + 1 == quranSurah);
                d.text(c, Quran.NAMES[i], r.right - d.sp(50), r.centerY() + d.sp(5), Design.T_ROW, Design.kufiB,
                        i + 1 == quranSurah ? 0xFFEFD79A : 0xFFDCD5C6, Paint.Align.RIGHT, false);
                d.text(c, ayahCount(Quran.COUNTS[i]), r.left + d.sp(16), r.centerY() + d.sp(5), Design.T_META, Design.plex, Design.M3, Paint.Align.LEFT, false);
                float bx = r.right - d.sp(26), by = r.centerY();
                pCircle(c, bx, by, d.sp(14), i + 1 == quranSurah ? 0xFFC8A45C : 0x1FC8A45C, 0);
                d.text(c, String.valueOf(i + 1), bx, by + d.sp(4), Design.T_META, Design.plexM, i + 1 == quranSurah ? 0xFF0B1426 : 0xFFF1E8D6, Paint.Align.CENTER, false);
            }
            iy += rowH + rgap;
        }
        float fy = iy + d.sp(Design.S_M);
        d.text(c, Quran.SOURCE, w / 2f, fy, Design.T_META, Design.plex, Design.M4, Paint.Align.CENTER, false);
        contentH = fy - startY + scroll + d.sp(30);
    }

    void drawPlayer(Canvas c, Store st) {
        int s = Math.max(1, Math.min(114, Radio.fileSurah));
        float y = shell(c, "سورة " + Quran.NAMES[s - 1], DlState.RECITERS[Math.max(0, Math.min(DlState.RECITERS.length - 1, Radio.index))], true);
        y += d.sp(Design.S_XL);

        // big surah card
        float cardH = d.sp(150);
        RectF card = new RectF(d.sp(Design.S_L), y, w - d.sp(Design.S_L), y + cardH);
        d.surface(c, card, d.sp(Design.R_CHIP), 0x24C8A45C, 0x10C8A45C, 0x66D6B265);
        d.text(c, DlState.RECITERS[Math.max(0, Math.min(DlState.RECITERS.length - 1, Radio.index))], card.centerX(), card.top + d.sp(46), 17, Design.kufiB, 0xFFF3ECDD, Paint.Align.CENTER, false);
        d.text(c, ayahCount(Quran.COUNTS[s - 1]) + " · تلاوة محفوظة", card.centerX(), card.top + d.sp(72), Design.T_META, Design.plex, Design.M3, Paint.Align.CENTER, false);

        int dur = Math.max(1, Radio.durMs), pos = Math.min(Radio.posMs, dur);
        btnPlSeek.set(card.left + d.sp(20), card.top + d.sp(96), card.right - d.sp(20), card.top + d.sp(112));
        float frac = pos / (float) dur;
        d.p.setShader(null); d.p.setStyle(Paint.Style.FILL); d.p.setColor(0x2EFFFFFF);
        c.drawRoundRect(new RectF(btnPlSeek.left, btnPlSeek.centerY() - d.sp(2.5f), btnPlSeek.right, btnPlSeek.centerY() + d.sp(2.5f)), d.sp(3), d.sp(3), d.p);
        d.p.setColor(0xFFC8A45C);
        c.drawRoundRect(new RectF(btnPlSeek.left, btnPlSeek.centerY() - d.sp(2.5f), btnPlSeek.left + btnPlSeek.width() * frac, btnPlSeek.centerY() + d.sp(2.5f)), d.sp(3), d.sp(3), d.p);
        pCircle(c, btnPlSeek.left + btnPlSeek.width() * frac, btnPlSeek.centerY(), d.sp(6), 0xFFE3C079, 0);
        // transport controls stay LTR like every other player: elapsed on the left, total on the right
        d.text(c, mmss(pos), btnPlSeek.left, card.top + d.sp(132), Design.T_MICRO, Design.plex, Design.M3, Paint.Align.LEFT, false);
        d.text(c, mmss(dur), btnPlSeek.right, card.top + d.sp(132), Design.T_MICRO, Design.plex, Design.M3, Paint.Align.RIGHT, false);

        // controls
        float cy = card.bottom + d.sp(64);
        float bx = w / 2f;
        btnPlPlay.set(bx - d.sp(34), cy - d.sp(34), bx + d.sp(34), cy + d.sp(34));
        // 48dp touch targets, LTR order: previous on the left, next on the right
        btnPlPrev.set(bx - d.sp(100), cy - d.sp(24), bx - d.sp(52), cy + d.sp(24));
        btnPlNext.set(bx + d.sp(52), cy - d.sp(24), bx + d.sp(100), cy + d.sp(24));
        boolean playing = Radio.state == Radio.PLAYING;
        pCircle(c, bx, cy, d.sp(34), playing ? 0xFFC8A45C : 0x1FC8A45C, 0);
        d.p.setShader(null); d.p.setStyle(Paint.Style.FILL); d.p.setColor(playing ? 0xFF0B1426 : 0xFFE3C079);
        if (playing) {
            c.drawRect(bx - d.sp(7), cy - d.sp(9), bx - d.sp(2.5f), cy + d.sp(9), d.p);
            c.drawRect(bx + d.sp(2.5f), cy - d.sp(9), bx + d.sp(7), cy + d.sp(9), d.p);
        } else {
            Path tri = new Path();
            tri.moveTo(bx - d.sp(6), cy - d.sp(10)); tri.lineTo(bx + d.sp(10), cy); tri.lineTo(bx - d.sp(6), cy + d.sp(10)); tri.close();
            c.drawPath(tri, d.p);
        }
        // prev / next: filled skip glyphs (triangle + bar), drawn as paths
        d.p.setShader(null); d.p.setStyle(Paint.Style.FILL); d.p.setColor(0xFFE3C079);
        float pcx = btnPlPrev.centerX();
        Path tp = new Path();
        tp.moveTo(pcx + d.sp(9), cy - d.sp(9)); tp.lineTo(pcx - d.sp(2.5f), cy); tp.lineTo(pcx + d.sp(9), cy + d.sp(9)); tp.close();
        c.drawPath(tp, d.p);
        c.drawRect(pcx - d.sp(7.5f), cy - d.sp(9), pcx - d.sp(5), cy + d.sp(9), d.p);
        float ncx = btnPlNext.centerX();
        Path tn = new Path();
        tn.moveTo(ncx - d.sp(9), cy - d.sp(9)); tn.lineTo(ncx + d.sp(2.5f), cy); tn.lineTo(ncx - d.sp(9), cy + d.sp(9)); tn.close();
        c.drawPath(tn, d.p);
        c.drawRect(ncx + d.sp(5), cy - d.sp(9), ncx + d.sp(7.5f), cy + d.sp(9), d.p);
        d.p.setStyle(Paint.Style.FILL);

        int next = s + 1;
        if (next <= 114 && DlState.state[next] == DlState.DONE)
            d.text(c, "بعدها: سورة " + Quran.NAMES[next - 1], w / 2f, cy + d.sp(56), Design.T_META, Design.plex, Design.M3, Paint.Align.CENTER, false);
        contentH = 0;
    }

    static String mmss(int ms) {
        int t = ms / 1000, m = t / 60, s = t % 60;
        return m + ":" + (s < 10 ? "0" : "") + s;
    }

    // human size for totals: KB under 1 MB, MB under 1 GB, GB above
    static String fmtSize(float kb) {
        if (kb >= 1024f * 1024f) return String.format(java.util.Locale.US, "%.2f", kb / 1048576f) + " جيجا";
        if (kb >= 10240f) return String.format(java.util.Locale.US, "%.0f", kb / 1024f) + " ميجا";
        if (kb >= 1024f) return String.format(java.util.Locale.US, "%.1f", kb / 1024f) + " ميجا";
        return String.format(java.util.Locale.US, "%.0f", Math.max(1, kb)) + " ك.ب";
    }

    static String sizeLabel(int kb) {
        if (kb >= 1024) return String.format(java.util.Locale.US, "%.1f ميجا", kb / 1024f);
        return kb + " ك.ب";
    }

    void drawDownloads(Canvas c, Store st, float scroll) {
        int r = DlState.reciter;
        float used = 0;
        for (int i = 1; i <= 114; i++) if (DlState.state[i] == DlState.DONE) used += Sizes.KB[r][i - 1];
        float totalKb = 0;
        for (int i = 1; i <= 114; i++) totalKb += Sizes.KB[r][i - 1];
        String usedLabel = fmtSize(used);
        String totalLabel = fmtSize(totalKb);
        String sub = DlState.RECITERS[r] + " · " + totalLabel + " للسور كاملة";
        float y = shell(c, "تنزيل السور", sub, true) + d.sp(Design.S_L);

        // reciter chips: 3 per row, 2 rows
        float gap = d.sp(Design.S_S), chipH = d.sp(44);
        float chipW = (w - 2 * d.sp(Design.S_L) - gap * 2) / 3f;
        for (int i = 0; i < DlState.RECITERS.length; i++) {
            int row = i / 3, col = i % 3;
            float left = w - d.sp(Design.S_L) - (col + 1) * chipW - col * gap;
            RectF rr = new RectF(left, y + row * (chipH + gap), left + chipW, y + row * (chipH + gap) + chipH);
            dlReciters[i] = rr;
            boolean on = i == r;
            d.surface(c, rr, d.sp(Design.R_CHIP), on ? 0x33C8A45C : 0x0EFFFFFF, on ? 0x1AC8A45C : 0x04FFFFFF, on ? 0x8CD6B265 : 0x38C8A45C);
            String nm = DlState.RECITERS[i];
            float fs = Design.T_CHIP_LABEL - 1.5f;
            while (d.textW(nm, fs, Design.kufiB, false) > chipW - d.sp(12) && fs > 7) fs -= 0.5f;
            d.text(c, nm, rr.centerX(), rr.centerY() + d.sp(5), fs, Design.kufiB, on ? 0xFFF5E7C4 : Design.M2, Paint.Align.CENTER, false);
        }
        y += 2 * chipH + gap + d.sp(Design.S_XL);
        d.caption(c, y, "اختر سورة للتنزيل · مستعمل " + usedLabel);

        float rowH = d.sp(48), rgap = d.sp(6);
        float iy = y + d.sp(Design.S_M) - scroll;
        dlRows.clear(); dlActs.clear();
        for (int i = 1; i <= 114; i++) {
            RectF rr = new RectF(d.sp(Design.S_L), iy, w - d.sp(Design.S_L), iy + rowH);
            RectF act = new RectF(rr.left + d.sp(6), rr.centerY() - d.sp(16), rr.left + d.sp(38), rr.centerY() + d.sp(16));
            dlRows.add(rr); dlActs.add(act);
            if (rr.bottom > y - d.sp(Design.S_S) && rr.top < contentBottom() + d.sp(60)) {
                int stt = DlState.state[i];
                d.card(c, rr, stt == DlState.DONE);
                d.text(c, Quran.NAMES[i - 1], rr.right - d.sp(16), rr.centerY() + d.sp(5), Design.T_ROW, Design.kufiB,
                        stt == DlState.DONE ? 0xFFEFD79A : 0xFFDCD5C6, Paint.Align.RIGHT, false);
                String right;
                int col;
                if (stt == DlState.DONE) { right = "محفوظة"; col = 0xFF9BD3A6; }
                else if (stt == DlState.RUNNING) { right = DlState.progress[i] + "%"; col = 0xFFE3C079; }
                else if (stt == DlState.QUEUED) { right = "فالانتظار"; col = Design.M3; }
                else if (stt == DlState.FAILED) { right = "فشل"; col = 0xFFE08A7A; }
                else { right = sizeLabel(Sizes.KB[r][i - 1]); col = Design.M3; }
                d.text(c, right, act.right + d.sp(10), rr.centerY() + d.sp(4.5f), Design.T_META, Design.plex, col, Paint.Align.LEFT, false);
                // action icon: download arrow / cancel / delete
                float cx = act.centerX(), cy = act.centerY();
                d.p.setShader(null);
                if (stt == DlState.NONE || stt == DlState.FAILED) {
                    d.p.setStyle(Paint.Style.STROKE); d.p.setStrokeWidth(d.sp(1.4f)); d.p.setColor(Design.GOLD_LBL);
                    c.drawLine(cx, cy - d.sp(7), cx, cy + d.sp(4), d.p);
                    c.drawLine(cx, cy + d.sp(4), cx - d.sp(4), cy, d.p);
                    c.drawLine(cx, cy + d.sp(4), cx + d.sp(4), cy, d.p);
                    c.drawLine(cx - d.sp(7), cy + d.sp(9), cx + d.sp(7), cy + d.sp(9), d.p);
                } else if (stt == DlState.RUNNING || stt == DlState.QUEUED) {
                    d.p.setStyle(Paint.Style.STROKE); d.p.setStrokeWidth(d.sp(1.4f)); d.p.setColor(Design.M2);
                    c.drawLine(cx - d.sp(5), cy - d.sp(5), cx + d.sp(5), cy + d.sp(5), d.p);
                    c.drawLine(cx + d.sp(5), cy - d.sp(5), cx - d.sp(5), cy + d.sp(5), d.p);
                } else {
                    d.p.setStyle(Paint.Style.STROKE); d.p.setStrokeWidth(d.sp(1.3f)); d.p.setColor(Design.M3);
                    c.drawLine(cx - d.sp(6), cy - d.sp(5), cx + d.sp(6), cy - d.sp(5), d.p);
                    c.drawLine(cx - d.sp(2), cy - d.sp(8), cx + d.sp(2), cy - d.sp(8), d.p);
                    c.drawRect(cx - d.sp(5), cy - d.sp(5), cx + d.sp(5), cy + d.sp(7), d.p);
                    c.drawLine(cx - d.sp(1.5f), cy - d.sp(2), cx - d.sp(1.5f), cy + d.sp(4), d.p);
                    c.drawLine(cx + d.sp(1.5f), cy - d.sp(2), cx + d.sp(1.5f), cy + d.sp(4), d.p);
                }
                d.p.setStyle(Paint.Style.FILL);
            }
            iy += rowH + rgap;
        }
        contentH = iy - y + scroll + d.sp(20);
    }

    void drawRadio(Canvas c, Store st) {
        float y = shell(c, "الراديو", "بث مباشر · " + Radio.NAMES.length + " قراء", true);
        y += d.sp(Design.S_L);

        int idx = Math.max(0, Math.min(Radio.NAMES.length - 1, Radio.index));
        boolean playing = Radio.state == Radio.PLAYING;
        float cardH = Radio.state == Radio.DEAD ? d.sp(176) : d.sp(132);
        RectF card = new RectF(d.sp(Design.S_L), y, w - d.sp(Design.S_L), y + cardH);
        d.surface(c, card, d.sp(Design.R_CHIP), playing ? 0x24C8A45C : 0x0EFFFFFF,
                playing ? 0x1AC8A45C : 0x04FFFFFF, playing ? 0x66D6B265 : 0x38C8A45C);

        d.text(c, Radio.NAMES[idx], card.right - d.sp(16), card.top + d.sp(34), 15, Design.kufiB, 0xFFF3ECDD, Paint.Align.RIGHT, false);
        int stc = (Radio.state == Radio.DEAD || Radio.state == Radio.SILENT) ? 0xFFE08A7A : (playing ? 0xFF9BD3A6 : Design.M2);
        if (!playing) d.text(c, Radio.status(), card.right - d.sp(16), card.top + d.sp(58), Design.T_META, Design.plex, stc, Paint.Align.RIGHT, false);

        // live dot
        float dotX = card.right - d.sp(24), dotY = card.top + d.sp(86);
        if (playing) {
            pCircle(c, dotX, dotY, d.sp(4), 0xFF7ED09A, 0);
            d.text(c, "على الهواء", dotX - d.sp(10), dotY + d.sp(4), Design.T_MICRO, Design.plex, 0xFF9BD3A6, Paint.Align.RIGHT, false);
        } else {
            d.text(c, Radio.state == Radio.DEAD ? "جرّب مرة أخرى" : "اضغط للتشغيل", dotX, dotY + d.sp(4), Design.T_MICRO, Design.plex, Design.M3, Paint.Align.RIGHT, false);
        }

        if (Radio.state == Radio.DEAD) {
            btnRadioRetry.set(card.left + d.sp(16), card.bottom - d.sp(48), card.right - d.sp(16), card.bottom - d.sp(14));
            d.surface(c, btnRadioRetry, d.sp(Design.R_CHIP), 0x2AE08A7A, 0x14E08A7A, 0x8CE08A7A);
            d.text(c, "عاود المحاولة", btnRadioRetry.centerX(), btnRadioRetry.centerY() + d.sp(4.5f),
                    Design.T_META, Design.plexM, 0xFFF6DCD4, Paint.Align.CENTER, false);
        }

        // big play / pause button on the left of the card
        float r = d.sp(30);
        float bx = card.left + d.sp(46), by = card.centerY();
        btnRadioPlay.set(bx - r, by - r, bx + r, by + r);
        pCircle(c, bx, by, r, playing ? 0xFFC8A45C : 0x1FC8A45C, 0);
        d.p.setShader(null); d.p.setStyle(Paint.Style.FILL); d.p.setColor(playing ? 0xFF0B1426 : 0xFFE3C079);
        if (playing) {
            c.drawRect(bx - d.sp(6), by - d.sp(8), bx - d.sp(2), by + d.sp(8), d.p);
            c.drawRect(bx + d.sp(2), by - d.sp(8), bx + d.sp(6), by + d.sp(8), d.p);
        } else {
            Path tri = new Path();
            tri.moveTo(bx - d.sp(5), by - d.sp(9)); tri.lineTo(bx + d.sp(9), by); tri.lineTo(bx - d.sp(5), by + d.sp(9)); tri.close();
            c.drawPath(tri, d.p);
        }
        d.p.setStyle(Paint.Style.FILL);

        y = card.bottom + d.sp(Design.S_XL);
        d.caption(c, y, "اختر القارئ");
        float rowH = d.sp(50), rgap = d.sp(7);
        float iy = y + d.sp(Design.S_M);
        for (int i = 0; i < Radio.NAMES.length; i++) {
            RectF rr = new RectF(d.sp(Design.S_L), iy, w - d.sp(Design.S_L), iy + rowH);
            radioRows[i] = rr;
            boolean act = i == idx && Radio.state != Radio.IDLE;
            d.card(c, rr, act);
            d.text(c, Radio.NAMES[i], rr.right - d.sp(50), rr.centerY() + d.sp(5), Design.T_ROW, Design.kufiB,
                    act ? 0xFFEFD79A : 0xFFDCD5C6, Paint.Align.RIGHT, false);
            if (act && playing) {
                float nm = d.textW(Radio.NAMES[i], Design.T_ROW, Design.kufiB, false);
                d.text(c, "كيشتغل دابا", rr.right - d.sp(58) - nm, rr.centerY() + d.sp(4), Design.T_MICRO, Design.plex,
                        0xFF9BD3A6, Paint.Align.RIGHT, false);
            }
            float px = rr.left + d.sp(24), py = rr.centerY();
            d.p.setShader(null); d.p.setStyle(Paint.Style.FILL);
            if (act && playing) {
                d.p.setColor(0xFFC8A45C);
                float bh = d.sp(5);
                c.drawRect(px - d.sp(7), py - bh, px - d.sp(4), py + bh, d.p);
                c.drawRect(px - d.sp(2), py - bh * 1.6f, px + d.sp(1), py + bh * 1.6f, d.p);
                c.drawRect(px + d.sp(3), py - bh * 0.7f, px + d.sp(6), py + bh * 0.7f, d.p);
            } else {
                d.p.setColor(act ? 0xFFC8A45C : Design.M4);
                d.p.setStyle(Paint.Style.STROKE); d.p.setStrokeWidth(d.sp(1.4f));
                c.drawCircle(px, py, d.sp(8), d.p);
                d.p.setStyle(Paint.Style.FILL);
                Path t2 = new Path();
                t2.moveTo(px - d.sp(3), py - d.sp(4)); t2.lineTo(px + d.sp(5), py); t2.lineTo(px - d.sp(3), py + d.sp(4)); t2.close();
                c.drawPath(t2, d.p);
            }
            iy += rowH + rgap;
        }
        contentH = iy - y + d.sp(40);
        footer(c, Radio.HOSTS[Math.max(0, Math.min(Radio.HOSTS.length - 1, Radio.host))].replace("https://", "").replace("/radio/", "") + " · بث مباشر");
    }

    // ---------- mushaf page ----------
    static class MLine { String[] w; float[] wd; float[] gaps; int ayah; }

    ArrayList<MLine> mLines = new ArrayList<MLine>();
    int mSurah = -1;
    float mTextW = -1, mSize = 0, mLineH = 0;

    static boolean isMark(char ch) {
        return (ch >= 0x0610 && ch <= 0x061A) || (ch >= 0x064B && ch <= 0x065F) || ch == 0x0670
                || (ch >= 0x06D6 && ch <= 0x06ED && ch != 0x06DD);
    }

    static boolean joins(char ch) {
        return "بتثجحخسشصضطظعغفقكلمنهيئى".indexOf(ch) >= 0;
    }

    static String kashidaAt(String w, int at) {
        int j = at + 1;
        while (j < w.length() && isMark(w.charAt(j))) j++;
        return w.substring(0, j) + "\u0640" + w.substring(j);
    }

    ArrayList<Integer> kSpots(String w) {
        ArrayList<Integer> out = new ArrayList<Integer>();
        for (int i = 0; i < w.length() - 1; i++) {
            if (!joins(w.charAt(i))) continue;
            int k = i + 1;
            while (k < w.length() && isMark(w.charAt(k))) k++;
            if (k < w.length() && joins(w.charAt(k))) out.add(i);
        }
        return out;
    }

    void buildMushaf(int s, float textW, float size) {
        if (mSurah == s && Math.abs(mTextW - textW) < 0.5f && Math.abs(mSize - size) < 0.01f && !mLines.isEmpty()) return;
        mLines.clear();
        mSurah = s; mTextW = textW; mSize = size; mLineH = d.sp(size * 1.95f);
        float spaceW = d.textW(" ", size, Design.quran, false);
        ArrayList<String> cur = new ArrayList<String>();
        int curAyah = 1;
        float curW = 0;
        for (int a = 1; a <= Quran.COUNTS[s - 1]; a++) {
            String t = Quran.ayah(s, a);
            if (t == null || t.length() == 0) continue;
            String[] words = t.trim().split(" +");
            for (int i = 0; i < words.length; i++) {
                String tok = words[i];
                if (i == words.length - 1) tok = tok + "\u2009" + Juz.ar(a);
                float tw = d.textW(tok, size, Design.quran, false);
                if (!cur.isEmpty() && curW + spaceW + tw > textW) {
                    mLines.add(justify(cur, curAyah, textW, size, spaceW, true));
                    cur = new ArrayList<String>();
                    curW = 0;
                }
                if (cur.isEmpty()) curAyah = a;
                curW += (cur.size() > 0 ? spaceW : 0) + tw;
                cur.add(tok);
            }
        }
        if (!cur.isEmpty()) mLines.add(justify(cur, curAyah, textW, size, spaceW, false));
    }

    MLine justify(ArrayList<String> words, int ayah, float target, float size, float spaceW, boolean full) {
        MLine ln = new MLine();
        ln.ayah = ayah;
        ln.w = words.toArray(new String[0]);
        int n = ln.w.length;
        ln.wd = new float[n];
        ln.gaps = new float[n];
        for (int i = 0; i < n; i++) ln.wd[i] = d.textW(ln.w[i], size, Design.quran, false);
        if (n == 1) { ln.gaps[0] = 0; return ln; }
        float sum = 0;
        for (int i = 0; i < n; i++) sum += ln.wd[i];
        float deficit = target - (sum + spaceW * (n - 1));
        if (!full || deficit <= 0.5f) {
            for (int i = 0; i < n; i++) ln.gaps[i] = spaceW;
            return ln;
        }
        // a mushaf line fills with kashida, not with wide gaps
        float maxGap = spaceW * 1.5f;
        float kw = Math.max(1f, d.textW("\u0640\u0640", size, Design.quran, false) - d.textW("\u0640", size, Design.quran, false));
        int need = (int) Math.ceil(Math.max(0f, deficit - (n - 1) * (maxGap - spaceW)) / kw);
        int added = 0, guard = 0;
        while (added < need && guard++ < 500) {
            boolean any = false;
            for (int i = 0; i < n && added < need; i++) {
                ArrayList<Integer> sp = kSpots(ln.w[i]);
                if (sp.isEmpty()) continue;
                int pick = sp.get(added % Math.min(sp.size(), 3));
                ln.w[i] = kashidaAt(ln.w[i], pick);
                ln.wd[i] = d.textW(ln.w[i], size, Design.quran, false);
                added++; any = true;
            }
            if (!any) break;
        }
        sum = 0;
        for (int i = 0; i < n; i++) sum += ln.wd[i];
        float gap = (target - sum) / (n - 1);
        if (gap < spaceW) gap = spaceW;
        for (int i = 0; i < n; i++) ln.gaps[i] = gap;
        return ln;
    }

    void cartouche(Canvas c, RectF r, String title, String sub) {
        d.surface(c, r, d.sp(10), 0x14C8A45C, 0x0AFFFFFF, 0x66D6B265);
        float cx = r.centerX();
        d.text(c, title, cx, r.centerY() - d.sp(1), 14, Design.kufiB, 0xFFF5E7C4, Paint.Align.CENTER, false);
        d.text(c, sub, cx, r.centerY() + d.sp(14), Design.T_MICRO, Design.plex, Design.M3, Paint.Align.CENTER, false);
        d.p.setShader(null); d.p.setStyle(Paint.Style.FILL); d.p.setColor(0x8CD6B265);
        for (int side = 0; side < 2; side++) {
            float x = side == 0 ? r.left + d.sp(16) : r.right - d.sp(16);
            Path dm = new Path();
            dm.moveTo(x, r.centerY() - d.sp(5)); dm.lineTo(x + d.sp(5), r.centerY());
            dm.lineTo(x, r.centerY() + d.sp(5)); dm.lineTo(x - d.sp(5), r.centerY()); dm.close();
            c.drawPath(dm, d.p);
            c.drawLine(side == 0 ? r.left + d.sp(26) : r.right - d.sp(26), r.centerY(),
                    side == 0 ? r.left + d.sp(44) : r.right - d.sp(44), r.centerY(), d.p);
        }
    }

    void mushafFrame(Canvas c, RectF r) {
        d.p.setShader(null); d.p.setStyle(Paint.Style.STROKE);
        d.p.setStrokeWidth(d.sp(1.1f)); d.p.setColor(0x66D6B265);
        c.drawRoundRect(r, d.sp(8), d.sp(8), d.p);
        d.p.setStrokeWidth(d.sp(0.6f)); d.p.setColor(0x2ED6B265);
        RectF in = new RectF(r.left + d.sp(5), r.top + d.sp(5), r.right - d.sp(5), r.bottom - d.sp(5));
        c.drawRoundRect(in, d.sp(6), d.sp(6), d.p);
        d.p.setStyle(Paint.Style.FILL); d.p.setColor(0x8CD6B265);
        float[][] cs = {{r.left, r.top}, {r.right, r.top}, {r.left, r.bottom}, {r.right, r.bottom}};
        for (int i = 0; i < 4; i++) {
            float x = cs[i][0], y = cs[i][1];
            Path dm = new Path();
            dm.moveTo(x, y - d.sp(6)); dm.lineTo(x + d.sp(6), y); dm.lineTo(x, y + d.sp(6)); dm.lineTo(x - d.sp(6), y); dm.close();
            c.drawPath(dm, d.p);
        }
    }

    void ornRule(Canvas c, float cx, float y) {
        d.p.setShader(null); d.p.setStyle(Paint.Style.STROKE);
        d.p.setStrokeWidth(d.sp(0.8f)); d.p.setColor(0x59D6B265);
        c.drawLine(cx - d.sp(52), y, cx - d.sp(12), y, d.p);
        c.drawLine(cx + d.sp(12), y, cx + d.sp(52), y, d.p);
        d.p.setStyle(Paint.Style.FILL); d.p.setColor(0x8CD6B265);
        Path dm = new Path();
        dm.moveTo(cx, y - d.sp(4)); dm.lineTo(cx + d.sp(4), y); dm.lineTo(cx, y + d.sp(4)); dm.lineTo(cx - d.sp(4), y); dm.close();
        c.drawPath(dm, d.p);
    }

    void drawReader(Canvas c, Store st, float scroll) {
        int s = Math.max(1, Math.min(Quran.surahCount(), quranSurah));
        shell(c, Quran.NAMES[s - 1], ayahCount(Quran.COUNTS[s - 1]), true);

        if (!Quran.ready()) {
            d.text(c, Quran.failed() ? "تعذّر تحميل نص المصحف" : "جارٍ تحميل النص...", w / 2f, h * 0.4f,
                    Design.T_ROW, Design.kufi, Design.M2, Paint.Align.CENTER, false);
            contentH = 0;
            return;
        }
        float size = 21, padX = d.sp(Design.S_L), fpad = d.sp(13);
        float textW = w - 2 * padX - 2 * fpad;
        buildMushaf(s, textW, size);

        float startY = topPad + d.sp(47) + d.sp(10);
        float cartH = d.sp(46);
        RectF cart = new RectF(padX, startY, w - padX, startY + cartH);
        cartouche(c, cart, "سورة " + Quran.NAMES[s - 1],
                "الجزء " + Juz.ar(Juz.of(s, 1)));

        float pageTop = cart.bottom + d.sp(12) - scroll;
        float basmalaH = (s == 9) ? 0 : d.sp(62);
        float bodyH = basmalaH + mLines.size() * mLineH + d.sp(48);
        float minH = (contentBottom() - pageTop) * 0.4f;
        if (bodyH < minH) bodyH = minH;
        RectF fr = new RectF(padX, pageTop, w - padX, pageTop + bodyH);
        mushafFrame(c, fr);

        float right = w - padX - fpad, left = padX + fpad;
        if (s != 9) {
            float by = pageTop + d.sp(36);
            ornRule(c, (left + right) / 2f, by - d.sp(34));
            d.text(c, "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", (left + right) / 2f, by, 21,
                    Design.quran, 0xFFF3ECDD, Paint.Align.CENTER, false);
            ornRule(c, (left + right) / 2f, by + d.sp(16));
        }
        float ty = pageTop + basmalaH + d.sp(24);
        boolean jumped = false;
        for (int i = 0; i < mLines.size(); i++) {
            MLine ln = mLines.get(i);
            float ly = ty + i * mLineH;
            if (!jumped && pendingAyah > 0 && ln.ayah >= pendingAyah) {
                scrollRequest = ly + scroll - startY - d.sp(20);
                jumped = true;
            }
            if (ly + scroll - startY < d.sp(60)) topAyah = ln.ayah;
            if (ly > contentBottom() + d.sp(120) || ly < startY - d.sp(160)) continue;
            float x = right;
            for (int k = 0; k < ln.w.length; k++) {
                d.text(c, ln.w[k], x, ly, size, Design.quran, 0xFFF3ECDD, Paint.Align.RIGHT, false);
                x -= ln.wd[k] + ln.gaps[k];
            }
        }
        float iy = fr.bottom + d.sp(Design.S_M);

        // bookmark chip under the page
        boolean marked = st.getBookmarkSurah() == s;
        float chipH = d.sp(44), chipW = w - 2 * d.sp(Design.S_L + 14);
        btnBookmark.set(w / 2f - chipW / 2f, iy, w / 2f + chipW / 2f, iy + chipH);
        d.surface(c, btnBookmark, d.sp(Design.R_CHIP), marked ? 0x2AC8A45C : 0x0EFFFFFF,
                marked ? 0x22C8A45C : 0x04FFFFFF, marked ? 0x8CD6B265 : 0x38C8A45C);
        float sx = btnBookmark.right - d.sp(24), sy = btnBookmark.centerY();
        d.p.setShader(null); d.p.setStyle(Paint.Style.STROKE); d.p.setStrokeWidth(d.sp(1.4f));
        d.p.setColor(marked ? 0xFFE3C079 : Design.M4);
        Path star = new Path();
        for (int i = 0; i < 10; i++) {
            double ang = Math.PI / 5 * i - Math.PI / 2;
            float rr = i % 2 == 0 ? d.sp(6.5f) : d.sp(2.8f);
            float px = sx + (float) (rr * Math.cos(ang)), py = sy + (float) (rr * Math.sin(ang));
            if (i == 0) star.moveTo(px, py); else star.lineTo(px, py);
        }
        star.close();
        c.drawPath(star, d.p);
        if (marked) { d.p.setStyle(Paint.Style.FILL); d.p.setColor(0xFFE3C079); c.drawPath(star, d.p); }
        d.p.setStyle(Paint.Style.FILL);
        String label = marked ? "علامة عند الآية " + st.getBookmarkAyah() + " · اضغط للحذف" : "احفظ موضعي في هذه السورة";
        d.text(c, label, btnBookmark.right - d.sp(40), sy + d.sp(4.5f), Design.T_META, Design.plex,
                marked ? 0xFFF5E7C4 : Design.M2, Paint.Align.RIGHT, false);
        iy += chipH + d.sp(Design.S_M);

        float fy = iy + d.sp(Design.S_M);
        d.text(c, Quran.SOURCE, w / 2f, fy, Design.T_META, Design.plex, Design.M4, Paint.Align.CENTER, false);
        contentH = fy - startY + scroll + d.sp(30);
    }

    String[] wrapFont(String text, float maxW, float size, android.graphics.Typeface tf) {
        String[] words = text.split(" ");
        ArrayList<String> lines = new ArrayList<String>();
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            String cand = line.length() == 0 ? words[i] : line + " " + words[i];
            if (d.textW(cand, size, tf, false) > maxW && line.length() > 0) {
                lines.add(line.toString());
                line = new StringBuilder(words[i]);
            } else line = new StringBuilder(cand);
        }
        if (line.length() > 0) lines.add(line.toString());
        return lines.toArray(new String[0]);
    }

    public void drawSources(Canvas c, float scroll) {
        d.background(c);
        d.header(c, "مصادر الأذكار", "");
        btnSrcBack.set(d.sp(Design.S_L) + d.sp(Design.S_XS), topPad, d.sp(Design.S_L) + d.sp(Design.S_XS) + d.sp(34), topPad + d.sp(34));
        String[] srcs = {
                "حصن المسلم - سعيد بن علي بن وهف القحطاني",
                "الأذكار - الإمام يحيى بن شرف النووي",
                "صحيح الأذكار - الشيخ محمد ناصر الدين الألباني",
                "آية الكرسي وسورة الإخلاص والمعوذتين من القرآن الكريم",
        };
        float y = topPad + d.sp(90) - scroll;
        for (int i = 0; i < srcs.length; i++) {
            RectF r = new RectF(d.sp(Design.S_L), y, w - d.sp(Design.S_L), y + d.sp(64));
            d.card(c, r, false);
            d.text(c, srcs[i], r.right - d.sp(14), r.centerY() + d.sp(5), Design.T_BODY, Design.kufi, 0xFFDCD5C6, Paint.Align.RIGHT, false);
            y += d.sp(72);
        }
        contentH = y + d.sp(40);
    }

    String[] wrap(String text, float maxW, float size) {
        String[] words = text.split(" ");
        ArrayList<String> lines = new ArrayList<String>();
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            String cand = line.length() == 0 ? words[i] : line + " " + words[i];
            if (d.textW(cand, size, Design.kufi, false) > maxW && line.length() > 0) {
                lines.add(line.toString());
                line = new StringBuilder(words[i]);
            } else line = new StringBuilder(cand);
        }
        if (line.length() > 0) lines.add(line.toString());
        return lines.toArray(new String[0]);
    }

    public void star(Canvas c, float cx, float cy, float r, int color) {
        if (d == null) d = new Design((int) (cx * 2 + r * 2), (int) (cy * 2 + r * 2));
        d.p.setStyle(Paint.Style.FILL); d.p.setColor(color);
        Path s = new Path();
        for (int i = 0; i < 8; i++) {
            double a = Math.PI / 4 * i - Math.PI / 2;
            float rr = i % 2 == 0 ? r : r * 0.38f;
            float x = cx + (float) (rr * Math.cos(a)), yy = cy + (float) (rr * Math.sin(a));
            if (i == 0) s.moveTo(x, yy); else s.lineTo(x, yy);
        }
        s.close();
        c.drawPath(s, d.p);
    }
}
