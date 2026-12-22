package com.pixelforge.ramadan;

import android.content.Context;
import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.View;

public class RView extends View {
    Store st;
    RRenderer ren = new RRenderer();
    int screen = 0;
    boolean sabah = true;
    boolean showSources = false;
    float scroll = 0;
    float downX, downY, startScroll;
    boolean movedFinger;
    public Runnable onSearch, onNearest, onQuranSearch, onGoalOpen, onGoalCommit, onGoalClose;

    public interface RadioUi { void play(int i); void toggle(); }
    public RadioUi radioUi;

    public interface DlUi { void toggle(int surah); void setReciter(int r); void open(int surah); void seek(int ms); }
    public DlUi dlUi;

    public RView(Context ctx) {
        super(ctx);
        Design.loadFonts(ctx);
        st = new Store(ctx);
    }

    protected void onSizeChanged(int w, int h, int ow, int oh) {
        ren.compute(w, h);
    }

    public void openAyah(int surah, int ayah) {
        ren.quranSurah = surah;
        ren.pendingAyah = ayah;
        screen = 6;
        scroll = 0;
        invalidate();
    }

    protected void onDraw(Canvas c) {
        clampScroll();
        if (showSources) ren.drawSources(c, scroll);
        else ren.draw(c, st, screen, scroll, sabah, System.currentTimeMillis());
        if (ren.scrollRequest >= 0) {
            scroll = ren.scrollRequest;
            ren.scrollRequest = -1;
            ren.pendingAyah = -1;
            clampScroll();
            postInvalidate();
        }
    }

    void clampScroll() {
        float max = ren.scrollMax >= 0 ? ren.scrollMax
                : Math.max(0, ren.contentH - (ren.contentBottom() - ren.topPad - ren.h * 0.07f));
        if (scroll < 0) scroll = 0;
        if (scroll > max) scroll = max;
    }

    public boolean onTouchEvent(MotionEvent e) {
        float x = e.getX(), y = e.getY();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = x; downY = y; startScroll = scroll; movedFinger = false;
                return true;
            case MotionEvent.ACTION_MOVE:
                if (Math.abs(y - downY) > 12 || Math.abs(x - downX) > 12) movedFinger = true;
                if (movedFinger && !ren.goalAdd && (screen == 3 || screen == 4 || screen == 5 || screen == 6 || showSources)) {
                    scroll = startScroll - (y - downY);
                    clampScroll();
                    invalidate();
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (movedFinger) return true;
                tap(x, y);
                return true;
        }
        return super.onTouchEvent(e);
    }

    public void scrollToBottom() { ren.scrollRequest = 1000000f; postInvalidate(); }

    public void closeGoalAdd() {
        ren.goalAdd = false;
        ren.goalDraft = "";
        if (onGoalClose != null) onGoalClose.run();
        invalidate();
    }

    void tap(float x, float y) {
        if (ren.goalAdd) {
            if (ren.goalOk.contains(x, y)) { if (onGoalCommit != null) onGoalCommit.run(); return; }
            if (ren.goalCancel.contains(x, y) || !ren.goalCard.contains(x, y)) closeGoalAdd();
            return;
        }
        boolean inNav = y > ren.contentBottom();
        // tabs
        for (int i = 0; i < 5; i++)
            if (ren.tabs[i].contains(x, y)) {
                screen = i; scroll = 0; showSources = false;
                invalidate();
                return;
            }
        if (showSources) {
            if (ren.btnSrcBack.contains(x, y)) { showSources = false; scroll = 0; invalidate(); }
            return;
        }
        if (screen == 1) {
            if (ren.btnCityPrev.contains(x, y) || ren.btnCityName.contains(x, y)) {
                if (onSearch != null) onSearch.run();
                return;
            }
            if (ren.btnCityNext.contains(x, y)) {
                if (onNearest != null) onNearest.run();
                return;
            }
            if (ren.btnMethod.contains(x, y)) {
                int next = st.getMethodId() + 1;
                if (next >= Method.ALL.length) next = -1;
                st.setMethodId(next);
            }
            invalidate();
            return;
        }
        if (screen == 2) {
            if (ren.btnDlOpen.contains(x, y)) { screen = 8; scroll = 0; invalidate(); return; }
            if (ren.btnSurahOpen.contains(x, y)) { screen = 5; scroll = 0; invalidate(); return; }
            if (ren.btnResume.contains(x, y)) { ren.quranSurah = st.lastSurah(); screen = 6; scroll = 0; invalidate(); return; }
            if (ren.btnP1.contains(x, y)) st.addPages(1);
            else if (ren.btnP5.contains(x, y)) st.addPages(5);
            else if (ren.btnP20.contains(x, y)) st.addPages(20);
            else if (ren.btnReset.contains(x, y)) st.resetPages();
            else if (ren.btnK1.contains(x, y)) st.setKhatmas(1);
            else if (ren.btnK2.contains(x, y)) st.setKhatmas(2);
            invalidate();
            return;
        }
        if (screen == 5) {
            if (inNav) return;
            if (ren.btnBack.contains(x, y)) { screen = 2; scroll = 0; invalidate(); return; }
            if (ren.btnCityPrev.contains(x, y)) { if (onQuranSearch != null) onQuranSearch.run(); return; }
            for (int i = 0; i < ren.items.size(); i++)
                if (ren.items.get(i).contains(x, y)) {
                    ren.quranSurah = i + 1;
                    st.setLastSurah(i + 1);
                    screen = 6; scroll = 0; invalidate(); return;
                }
            return;
        }
        if (screen == 8) {
            if (inNav) return;
            if (ren.btnBack.contains(x, y)) { screen = 2; scroll = 0; invalidate(); return; }
            for (int i = 0; i < ren.dlReciters.length; i++)
                if (ren.dlReciters[i] != null && ren.dlReciters[i].contains(x, y)) {
                    if (dlUi != null) dlUi.setReciter(i);
                    invalidate();
                    return;
                }
            for (int i = 0; i < ren.dlActs.size() && i < ren.dlRows.size(); i++) {
                if (ren.dlActs.get(i).contains(x, y)) { if (dlUi != null) dlUi.toggle(i + 1); invalidate(); return; }
            }
            for (int i = 0; i < ren.dlRows.size(); i++) {
                if (ren.dlRows.get(i).contains(x, y)) {
                    if (DlState.state[i + 1] == DlState.DONE) {
                        if (dlUi != null) dlUi.open(i + 1);
                        screen = 9;
                        scroll = 0;
                    } else if (dlUi != null) dlUi.toggle(i + 1);
                    invalidate();
                    return;
                }
            }
            return;
        }
        if (screen == 9) {
            if (ren.btnBack.contains(x, y)) { screen = 8; scroll = 0; invalidate(); return; }
            if (ren.btnPlPlay.contains(x, y)) { if (radioUi != null) radioUi.toggle(); return; }
            if (ren.btnPlPrev.contains(x, y)) { if (dlUi != null) dlUi.open(Math.max(1, Radio.fileSurah - 1)); return; }
            if (ren.btnPlNext.contains(x, y)) { if (dlUi != null) dlUi.open(Math.min(114, Radio.fileSurah + 1)); return; }
            if (ren.btnPlSeek.contains(x, y)) {
                float f = (x - ren.btnPlSeek.left) / Math.max(1, ren.btnPlSeek.width());
                if (dlUi != null) dlUi.seek((int) (Math.max(0, Math.min(1, f)) * Radio.durMs));
                return;
            }
            return;
        }
        if (screen == 7) {
            if (inNav) return;
            if (ren.btnBack.contains(x, y)) { screen = 0; scroll = 0; invalidate(); return; }
            if (ren.btnRadioPlay.contains(x, y)) { if (radioUi != null) radioUi.toggle(); return; }
            if (ren.btnRadioRetry.contains(x, y)) { if (radioUi != null) radioUi.play(Radio.index); return; }
            for (int i = 0; i < ren.radioRows.length; i++)
                if (ren.radioRows[i] != null && ren.radioRows[i].contains(x, y)) {
                    if (radioUi != null) radioUi.play(i);
                    return;
                }
            return;
        }
        if (screen == 0) {
            if (ren.btnRadioOpen.contains(x, y)) { screen = 7; scroll = 0; invalidate(); return; }
        }
        if (screen == 6) {
            if (ren.btnBack.contains(x, y)) { screen = 5; scroll = 0; invalidate(); return; }
            if (ren.btnBookmark.contains(x, y)) {
                if (st.getBookmarkSurah() == ren.quranSurah) st.clearBookmark();
                else st.setBookmark(ren.quranSurah, Math.max(1, ren.topAyah));
                invalidate();
            }
            return;
        }
        if (screen == 3) {
            if (inNav) return;
            if (ren.btnSources.contains(x, y)) { showSources = true; scroll = 0; invalidate(); return; }
            if (ren.btnSabah.contains(x, y)) { sabah = true; scroll = 0; invalidate(); return; }
            if (ren.btnMasaa.contains(x, y)) { sabah = false; scroll = 0; invalidate(); return; }
            String[][] list = sabah ? Adhkar.SABAH : Adhkar.MASAA;
            for (int i = 0; i < ren.items.size() && i < list.length; i++)
                if (ren.items.get(i).contains(x, y)) {
                    st.tapDhikr(sabah, i, Integer.parseInt(list[i][1]));
                    invalidate();
                    return;
                }
            return;
        }
        if (screen == 4) {
            if (inNav) return;
            if (ren.btnAddGoal.contains(x, y)) {
                ren.goalAdd = true;
                ren.goalDraft = "";
                ren.layoutGoalSheet();
                invalidate();
                if (onGoalOpen != null) onGoalOpen.run();
                return;
            }
            for (int i = 0; i < ren.items.size() && i < st.goalCount(); i++)
                if (ren.items.get(i).contains(x, y)) {
                    st.toggleGoal(i);
                    invalidate();
                    return;
                }
        }
    }
}
