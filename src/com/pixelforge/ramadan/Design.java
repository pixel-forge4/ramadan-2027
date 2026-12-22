package com.pixelforge.ramadan;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

// The app's visual language: dark navy, gold, Kufi headings, Plex numerals.
public class Design {
    public static final int TEXT = 0xFFF3ECDD, GOLD = 0xFFC8A45C, GOLD_LBL = 0xFFD7B871,
            GOLD_TOP = 0xFFE3C079, GOLD_BOT = 0xFFC29A45,
            M1 = 0xFF93A0BA, M2 = 0xFFA9B5CC, M3 = 0xFF8C99B4, M4 = 0xFF79859D, M5 = 0xFF7E8AA0,
            NAVY0 = 0xFF16274A, NAVY2 = 0xFF070D1C, DARK = 0xFF0B1426;

    // one type scale for the whole app
    public static final float T_DISPLAY = 44, T_TITLE = 17, T_ROW = 13.5f, T_VALUE = 16,
            T_CHIP_LABEL = 11.5f, T_CHIP_VALUE = 16, T_CAPTION = 11, T_META = 10.5f, T_MICRO = 9.5f,
            T_BODY = 12.5f;
    // one spacing scale
    public static final float S_XS = 6, S_S = 10, S_M = 14, S_L = 18, S_XL = 26;
    // one radius set
    public static final float R_ROW = 11, R_CHIP = 13, R_BUTTON = 13, R_NAV = 20;

    public static Typeface kufi, kufiB, plex, plexM, plexS, quran;

    public static void loadFonts(Context c) {
        if (kufi != null || c == null) return;
        try {
            kufi = Typeface.createFromAsset(c.getAssets(), "fonts/NotoKufiArabic-Regular.ttf");
            kufiB = Typeface.createFromAsset(c.getAssets(), "fonts/NotoKufiArabic-SemiBold.ttf");
            plex = Typeface.createFromAsset(c.getAssets(), "fonts/PlexArabic-Regular.ttf");
            plexM = Typeface.createFromAsset(c.getAssets(), "fonts/PlexArabic-Medium.ttf");
            plexS = Typeface.createFromAsset(c.getAssets(), "fonts/PlexArabic-SemiBold.ttf");
            quran = Typeface.createFromAsset(c.getAssets(), "fonts/KFGQPCUthmanicHafs.otf");
        } catch (Throwable t) {
            kufi = Typeface.DEFAULT; kufiB = Typeface.DEFAULT; plex = Typeface.DEFAULT; plexM = Typeface.DEFAULT; plexS = Typeface.DEFAULT; quran = Typeface.DEFAULT;
        }
    }

    public final float w, h, s;
    public final Paint p = new Paint();

    public Design(int W, int H) {
        w = W; h = H; s = Math.min(W / 390f, H / 844f);
        p.setAntiAlias(true);
        p.setSubpixelText(true);
    }

    public float sp(float v) { return v * s; }

    public void text(Canvas c, String t, float x, float y, float size, Typeface tf, int color,
                     Paint.Align al, boolean bold) {
        if (bold && tf == kufi && kufiB != null) { tf = kufiB; bold = false; }
        p.setShader(null); p.setStyle(Paint.Style.FILL);
        p.setColor(color); p.setTextSize(sp(size)); p.setTypeface(tf); p.setFakeBoldText(bold);
        p.setTextAlign(al); c.drawText(t, x, y, p);
        p.setFakeBoldText(false); p.setTextAlign(Paint.Align.LEFT);
    }

    public float textW(String t, float size, Typeface tf, boolean bold) {
        p.setTextSize(sp(size)); p.setTypeface(tf); p.setFakeBoldText(bold);
        float v = p.measureText(t);
        p.setFakeBoldText(false);
        return v;
    }

    public void fill(Canvas c, RectF r, float radius, int color) {
        p.setShader(null); p.setStyle(Paint.Style.FILL); p.setColor(color);
        c.drawRoundRect(r, radius, radius, p);
    }

    public void surface(Canvas c, RectF r, float radius, int top, int bottom, int border) {
        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(0, r.top, 0, r.bottom, top, bottom, Shader.TileMode.CLAMP));
        c.drawRoundRect(r, radius, radius, p);
        p.setShader(null);
        if (border != 0) {
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(sp(1)); p.setColor(border);
            c.drawRoundRect(r, radius, radius, p);
            p.setStyle(Paint.Style.FILL);
        }
    }

    // --- background: navy wash, gold glow, star pattern ---
    public void background(Canvas c) {
        p.setShader(null); p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(0, 0, 0, h, NAVY0, NAVY2, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);
        float gx = w / 2f, gy = h * 0.26f;
        for (int i = 14; i >= 1; i--) {
            p.setColor(0x03C8A45C);
            c.drawCircle(gx, gy, sp(18) * i, p);
        }
        pattern(c);
    }

    void pattern(Canvas c) {
        float tile = sp(60);
        p.setShader(null); p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(sp(1)); p.setColor(0x0CD9B978);
        Path path = new Path();
        for (float y = -tile; y < h + tile; y += tile) {
            for (float x = -tile; x < w + tile; x += tile) {
                float cx = x + tile / 2, cy = y + tile / 2;
                diamond(path, cx, cy, tile * 0.233f);
                diamond(path, cx, cy, tile * 0.133f);
            }
        }
        c.drawPath(path, p);
        p.setStyle(Paint.Style.FILL);
    }

    void diamond(Path path, float cx, float cy, float r) {
        path.moveTo(cx, cy - r); path.lineTo(cx + r, cy); path.lineTo(cx, cy + r); path.lineTo(cx - r, cy); path.close();
    }

    // --- header ---
    public void header(Canvas c, String city, String subtitle) { header(c, city, subtitle, 0); }

    public void header(Canvas c, String city, String subtitle, int leftIcon) {
        float pad = sp(26), side = sp(6);
        float btn = sp(34), top = pad;
        circleButton(c, w - sp(18) - side - btn, top, btn, 1);
        circleButton(c, sp(18) + side, top, btn, leftIcon);
        float cx = w / 2f;
        float ornY = top + sp(8);
        p.setShader(null); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(sp(1));
        p.setColor(0x66C8A45C);
        c.drawLine(cx - sp(48), ornY, cx - sp(12), ornY, p);
        c.drawLine(cx + sp(12), ornY, cx + sp(48), ornY, p);
        p.setStyle(Paint.Style.FILL); p.setColor(GOLD);
        Path sq = new Path();
        float d = sp(3.2f);
        sq.moveTo(cx, ornY - d); sq.lineTo(cx + d, ornY); sq.lineTo(cx, ornY + d); sq.lineTo(cx - d, ornY); sq.close();
        c.drawPath(sq, p);
        text(c, city, cx, top + sp(29), 16.5f, kufiB, TEXT, Paint.Align.CENTER, false);
        text(c, subtitle, cx, top + sp(47), 10.5f, plex, M1, Paint.Align.CENTER, false);
    }

    void circleButton(Canvas c, float x, float y, float size, boolean search) {
        circleButton(c, x, y, size, search ? 1 : 0);
    }

    void circleButton(Canvas c, float x, float y, float size, int icon) {
        RectF r = new RectF(x, y, x + size, y + size);
        fill(c, r, size / 2, 0x0FC8A45C);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(sp(1)); p.setColor(0x47C8A45C);
        c.drawCircle(x + size / 2, y + size / 2, size / 2, p);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(sp(1.6f)); p.setColor(GOLD_LBL);
        float cx = x + size / 2, cy = y + size / 2, rr = sp(6);
        if (icon == 1) {
            c.drawCircle(cx - sp(1), cy - sp(1), rr, p);
            c.drawLine(cx + rr * 0.6f, cy + rr * 0.6f, cx + rr * 1.5f, cy + rr * 1.5f, p);
        } else if (icon == 2) {
            c.drawLine(cx + rr * 0.45f, cy - rr, cx - rr * 0.5f, cy, p);
            c.drawLine(cx - rr * 0.5f, cy, cx + rr * 0.45f, cy + rr, p);
        } else {
            c.drawCircle(cx, cy - sp(2), rr * 0.8f, p);
            c.drawLine(cx - rr, cy + rr * 0.9f, cx + rr, cy + rr * 0.9f, p);
        }
        p.setStyle(Paint.Style.FILL);
    }

    // --- progress ring ---
    public void ring(Canvas c, float cx, float cy, float R, float frac, String name, String time,
                     String cdLabel, String cdValue) {
        p.setShader(null); p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(sp(3)); p.setColor(0x38C8A45C);
        c.drawCircle(cx, cy, R, p);

        // bead track
        p.setStrokeWidth(sp(1)); p.setColor(0x59C8A45C);
        int beads = 38;
        for (int i = 0; i < beads; i++) {
            double a = Math.PI * 2 * i / beads - Math.PI / 2;
            float bx = cx + (float) Math.cos(a) * R, by = cy + (float) Math.sin(a) * R;
            c.drawPoint(bx, by, p);
        }

        if (frac > 0.001f) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(sp(3.4f));
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setShader(new LinearGradient(cx - R, cy - R, cx + R, cy + R,
                    new int[]{0xFF8E6B2A, 0xFFE3C079, 0xFFF6E4B4}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
            RectF box = new RectF(cx - R, cy - R, cx + R, cy + R);
            c.drawArc(box, -90, 360f * Math.min(1f, frac), false, p);
            p.setShader(null);
            p.setStrokeCap(Paint.Cap.BUTT);
            // a lit head so a small fraction still reads as progress, not as an empty ring
            double ha = Math.toRadians(-90 + 360.0 * Math.min(1f, frac));
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFFF6E4B4);
            c.drawCircle(cx + (float) Math.cos(ha) * R, cy + (float) Math.sin(ha) * R, sp(3.4f), p);
        }
        p.setStyle(Paint.Style.FILL);

        text(c, name, cx, cy - sp(14), 15, kufi, GOLD_LBL, Paint.Align.CENTER, false);
        text(c, time, cx, cy + sp(26), 44, plexS, TEXT, Paint.Align.CENTER, true);
        float lw = textW(cdLabel, 10, plex, false), vw = textW(cdValue, 12.5f, plexM, false);
        float total = lw + sp(5) + vw;
        float x0 = cx - total / 2;
        text(c, cdLabel, x0 + lw, cy + sp(50), 10, plex, M3, Paint.Align.RIGHT, false);
        text(c, cdValue, x0 + lw + sp(5), cy + sp(50), 12.5f, plexM, GOLD, Paint.Align.LEFT, false);
    }

    public void card(Canvas c, RectF r, boolean active) {
        if (active) surface(c, r, sp(R_ROW), 0x33C8A45C, 0x0DC8A45C, 0x8CD6B265);
        else surface(c, r, sp(R_ROW), 0x0AFFFFFF, 0x03FFFFFF, 0x14FFFFFF);
    }

    public void button(Canvas c, RectF r, boolean gold) {
        if (gold) {
            p.setStyle(Paint.Style.FILL);
            p.setShader(new LinearGradient(0, r.top, 0, r.bottom, GOLD_TOP, GOLD_BOT, Shader.TileMode.CLAMP));
            c.drawRoundRect(r, sp(R_BUTTON), sp(R_BUTTON), p);
            p.setShader(null);
        } else {
            surface(c, r, sp(R_BUTTON), 0x14C8A45C, 0x08C8A45C, 0x47C8A45C);
        }
    }

    // --- chips ---
    public void chip(Canvas c, RectF r, String label, String value) {
        surface(c, r, sp(13), 0x0EFFFFFF, 0x04FFFFFF, 0x38C8A45C);
        text(c, label, r.right - sp(13), r.centerY() + sp(4), 11.5f, kufi, M2, Paint.Align.RIGHT, false);
        text(c, value, r.left + sp(13), r.centerY() + sp(6), 16, plexM, 0xFFF1E8D6, Paint.Align.LEFT, false);
    }

    // --- section caption with hairlines ---
    public void caption(Canvas c, float y, String t) {
        float tw = textW(t, 11, kufi, false);
        float cx = w / 2f;
        text(c, t, cx, y, 11, kufi, 0xB3C8A45C, Paint.Align.CENTER, false);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(sp(1)); p.setColor(0x2EC8A45C);
        c.drawLine(sp(18), y - sp(4), cx - tw / 2 - sp(12), y - sp(4), p);
        c.drawLine(cx + tw / 2 + sp(12), y - sp(4), w - sp(18), y - sp(4), p);
        p.setStyle(Paint.Style.FILL);
    }

    // --- prayer row ---
    public void row(Canvas c, RectF r, String name, String value, boolean active) {
        if (active) {
            p.setStyle(Paint.Style.FILL);
            p.setShader(new LinearGradient(r.right, 0, r.left, 0, 0x33C8A45C, 0x0DC8A45C, Shader.TileMode.CLAMP));
            c.drawRoundRect(r, sp(11), sp(11), p);
            p.setShader(null);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(sp(1)); p.setColor(0x8CD6B265);
            c.drawRoundRect(r, sp(11), sp(11), p);
            p.setStyle(Paint.Style.FILL);
        } else {
            surface(c, r, sp(11), 0x0AFFFFFF, 0x03FFFFFF, 0x0EFFFFFF);
        }
        text(c, name, r.right - sp(14), r.centerY() + sp(5), 13.5f, kufi,
                active ? 0xFFEFD79A : 0xFFDCD5C6, Paint.Align.RIGHT, false);
        text(c, value, r.left + sp(14), r.centerY() + sp(6), 16, plexM,
                active ? 0xFFF5E7C4 : 0xFFBFC8D9, Paint.Align.LEFT, false);
    }

    // --- bottom nav ---
    public void nav(Canvas c, int active, String[] labels) {
        // scrim so scrolling content fades out above the bar instead of showing through it
        p.setShader(null); p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(0, h - sp(170), 0, h - sp(95), 0x00070D1C, 0xFF070D1C, Shader.TileMode.CLAMP));
        c.drawRect(0, h - sp(170), w, h - sp(95), p);
        p.setShader(null);
        p.setColor(0xFF070D1C);
        c.drawRect(0, h - sp(95), w, h, p);
        float bh = sp(64), m = sp(-4);
        RectF r = new RectF(sp(18) + m, h - sp(14) - bh, w - sp(18) - m, h - sp(14));
        surface(c, r, sp(20), 0x12FFFFFF, 0x06FFFFFF, 0x14FFFFFF);
        float gap = sp(4);
        float iw = (r.width() - gap * 6) / 5f;
        for (int i = 0; i < 5; i++) {
            float right = r.right - gap - i * (iw + gap);
            RectF ir = new RectF(right - iw, r.top + sp(6), right, r.bottom - sp(6));
            boolean on = i == active;
            if (on) {
                p.setStyle(Paint.Style.FILL);
                p.setShader(new LinearGradient(0, ir.top, 0, ir.bottom, GOLD_TOP, GOLD_BOT, Shader.TileMode.CLAMP));
                c.drawRoundRect(ir, sp(15), sp(15), p);
                p.setShader(null);
            }
            navIcon(c, ir.centerX(), ir.top + sp(14), i, on ? DARK : M5);
            text(c, labels[i], ir.centerX(), ir.bottom - sp(8), 10.5f, kufi, on ? DARK : M5,
                    Paint.Align.CENTER, on);
        }
    }

    void navIcon(Canvas c, float cx, float cy, int i, int color) {
        p.setShader(null); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(sp(1.5f)); p.setColor(color);
        float r = sp(6);
        if (i == 0) { // home
            Path ph = new Path();
            ph.moveTo(cx - r, cy); ph.lineTo(cx, cy - r * 0.9f); ph.lineTo(cx + r, cy);
            c.drawPath(ph, p);
            c.drawRect(cx - r * 0.65f, cy, cx + r * 0.65f, cy + r * 0.85f, p);
        } else if (i == 1) { // clock
            c.drawCircle(cx, cy, r, p);
            c.drawLine(cx, cy - r * 0.55f, cx, cy, p);
            c.drawLine(cx, cy, cx + r * 0.45f, cy + r * 0.2f, p);
        } else if (i == 2) { // mushaf: book with spine
            c.drawRoundRect(new RectF(cx - r, cy - r * 0.85f, cx + r, cy + r * 0.85f), r * 0.25f, r * 0.25f, p);
            c.drawLine(cx + r * 0.45f, cy - r * 0.85f, cx + r * 0.45f, cy + r * 0.85f, p);
            c.drawLine(cx - r * 0.62f, cy - r * 0.35f, cx + r * 0.1f, cy - r * 0.35f, p);
            c.drawLine(cx - r * 0.62f, cy + r * 0.1f, cx + r * 0.1f, cy + r * 0.1f, p);
        } else if (i == 3) { // raised hand (dua)
            c.drawRoundRect(new RectF(cx - r * 0.72f, cy - r * 0.15f, cx + r * 0.72f, cy + r), r * 0.5f, r * 0.5f, p);
            c.drawLine(cx - r * 0.45f, cy - r * 0.15f, cx - r * 0.45f, cy - r * 0.85f, p);
            c.drawLine(cx, cy - r * 0.15f, cx, cy - r, p);
            c.drawLine(cx + r * 0.45f, cy - r * 0.15f, cx + r * 0.45f, cy - r * 0.75f, p);
        } else { // target
            c.drawCircle(cx, cy, r, p);
            c.drawCircle(cx, cy, r * 0.4f, p);
        }
        p.setStyle(Paint.Style.FILL);
    }
}
