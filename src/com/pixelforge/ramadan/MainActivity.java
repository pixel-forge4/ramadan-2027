package com.pixelforge.ramadan;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.os.Build;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;

public class MainActivity extends Activity {
    RView view;
    EditText goalEdit;

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        Design.loadFonts(this);
        autoCityOnce();
        view = new RView(this);
        view.onSearch = new Runnable() {
            public void run() { openPicker(false); }
        };
        view.onNearest = new Runnable() {
            public void run() { openPicker(true); }
        };
        view.onQuranSearch = new Runnable() {
            public void run() { openQuranSearch(); }
        };
        view.dlUi = new RView.DlUi() {
            public void toggle(int surah) {
                int r = DlState.reciter;
                int stt = DlState.state[surah];
                if (stt == Downloads.DONE || stt == Downloads.RUNNING || stt == Downloads.QUEUED) Downloads.cancel(MainActivity.this, r, surah);
                else Downloads.enqueue(MainActivity.this, r, surah);
                view.invalidate();
            }
            public void open(int surah) {
                java.io.File f = Downloads.fileFor(MainActivity.this, DlState.reciter, surah);
                if (!f.exists()) return;
                Radio.index = DlState.reciter;
                Radio.fileSurah = surah;
                try {
                    Intent i = new Intent(MainActivity.this, RadioService.class)
                            .setAction(RadioService.ACTION_PLAY_FILE)
                            .putExtra(RadioService.EXTRA_PATH, f.getAbsolutePath())
                            .putExtra(RadioService.EXTRA_SURAH, surah)
                            .putExtra(RadioService.EXTRA_INDEX, DlState.reciter);
                    if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
                } catch (Throwable t) {}
                view.invalidate();
            }
            public void seek(int ms) { startRadioSeek(ms); }
            public void setReciter(int r) {
                DlState.reciter = r;
                Downloads.clearStates();
                if (view != null) view.invalidate();
                new Thread(new Runnable() { public void run() {
                    Downloads.refresh(MainActivity.this);
                    if (view != null) view.postInvalidate();
                } }).start();
            }
        };
        view.radioUi = new RView.RadioUi() {
            public void play(int i) { startRadio(RadioService.ACTION_PLAY, i); }
            public void toggle() {
                if (Radio.state == Radio.IDLE || Radio.state == Radio.DEAD || Radio.state == Radio.SILENT) startRadio(RadioService.ACTION_PLAY, Radio.index);
                else startRadio(RadioService.ACTION_TOGGLE, -1);
            }
        };
        buildRoot();
        new Thread(new Runnable() {
            public void run() {
                Quran.load(MainActivity.this);
                view.postInvalidate();
            }
        }).start();
        Reminders.scheduleAll(this);
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            try {
                if (checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0)
                    requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 7);
            } catch (Throwable t) {}
        }
    }

    static final int REQ_SEARCH = 21;

    final BroadcastReceiver radioRx = new BroadcastReceiver() {
        public void onReceive(Context c, Intent i) { if (view != null) view.invalidate(); }
    };

    void startRadioSeek(int ms) {
        try {
            Intent i = new Intent(this, RadioService.class).setAction(RadioService.ACTION_SEEK).putExtra(RadioService.EXTRA_MS, ms);
            startService(i);
        } catch (Throwable t) {}
    }

    // The canvas draws the add-goal sheet; a transparent text field sits on its field so the
    // system keyboard does the typing, and the typed text is drawn by that field.
    void buildRoot() {
        final FrameLayout root = new FrameLayout(this);
        root.addView(view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        final float dp = getResources().getDisplayMetrics().density;
        goalEdit = new EditText(this);
        goalEdit.setBackground(null);
        goalEdit.setTextColor(0xFFF3ECDD);
        goalEdit.setTextSize(13.5f);
        goalEdit.setTypeface(Design.plex);
        goalEdit.setSingleLine(true);
        goalEdit.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        goalEdit.setPadding((int) (12 * dp), 0, (int) (12 * dp), 0);
        goalEdit.setImeOptions(EditorInfo.IME_ACTION_DONE);
        goalEdit.setVisibility(View.GONE);
        root.addView(goalEdit, new FrameLayout.LayoutParams(1, 1));
        setContentView(root);

        view.onGoalOpen = new Runnable() {
            public void run() {
                if (goalEdit == null) return;
                android.graphics.RectF f = view.ren.goalField;
                FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) goalEdit.getLayoutParams();
                lp.width = (int) f.width();
                lp.height = (int) f.height();
                lp.leftMargin = (int) f.left;
                lp.topMargin = (int) f.top;
                goalEdit.setLayoutParams(lp);
                goalEdit.setText("");
                goalEdit.setVisibility(View.VISIBLE);
                goalEdit.requestFocus();
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                if (imm != null) imm.showSoftInput(goalEdit, InputMethodManager.SHOW_IMPLICIT);
            }
        };
        view.onGoalCommit = new Runnable() {
            public void run() {
                if (goalEdit == null || view == null) return;
                String t = goalEdit.getText() == null ? "" : goalEdit.getText().toString();
                if (view.st.addGoal(t)) { view.scrollToBottom(); view.closeGoalAdd(); }
                else view.invalidate();
            }
        };
        view.onGoalClose = new Runnable() {
            public void run() {
                if (goalEdit == null) return;
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                if (imm != null) imm.hideSoftInputFromWindow(goalEdit.getWindowToken(), 0);
                goalEdit.setText("");
                goalEdit.setVisibility(View.GONE);
            }
        };
        goalEdit.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable e) {
                if (view == null) return;
                view.ren.goalDraft = e.toString();
                view.invalidate();
            }
        });
        goalEdit.setOnEditorActionListener(new android.widget.TextView.OnEditorActionListener() {
            public boolean onEditorAction(android.widget.TextView v, int actionId, android.view.KeyEvent ev) {
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    if (view != null && view.onGoalCommit != null) view.onGoalCommit.run();
                    return true;
                }
                return false;
            }
        });
    }

    public void onBackPressed() {
        if (view != null && view.ren.goalAdd) { view.closeGoalAdd(); return; }
        super.onBackPressed();
    }

    void startRadio(String action, int index) {
        try {
            Intent i = new Intent(this, RadioService.class).setAction(action);
            if (index >= 0) i.putExtra(RadioService.EXTRA_INDEX, index);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
        } catch (Throwable t) {
            Radio.state = Radio.DEAD;
            if (view != null) view.invalidate();
        }
    }

    void openQuranSearch() {
        startActivityForResult(new Intent(this, QuranSearchActivity.class), REQ_SEARCH);
    }

    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_SEARCH && res == RESULT_OK && data != null && view != null) {
            view.openAyah(data.getIntExtra("surah", 1), data.getIntExtra("ayah", 1));
        }
    }

    void openPicker(boolean nearest) {
        Intent i = new Intent(this, CityPickerActivity.class);
        i.putExtra("nearest", nearest);
        startActivity(i);
    }

    Thread dlTicker;

    void startDlTicker() {
        if (dlTicker != null) return;
        dlTicker = new Thread(new Runnable() {
            public void run() {
                while (true) {
                    try { Thread.sleep(1500); } catch (Throwable t) { return; }
                    if (view == null) return;
                    if (view.screen == 8) {
                        Downloads.refresh(MainActivity.this);
                        view.postInvalidate();
                    }
                }
            }
        });
        dlTicker.setDaemon(true);
        dlTicker.start();
    }

    protected void onResume() {
        super.onResume();
        startDlTicker();
        try { registerReceiver(radioRx, new IntentFilter("com.pixelforge.ramadan.RADIO")); } catch (Throwable t) {}
        if (view != null) view.invalidate();
        Reminders.scheduleAll(this);
    }

    protected void onPause() {
        try { unregisterReceiver(radioRx); } catch (Throwable t) {}
        super.onPause();
    }

    // First launch only: start on the nearest city when the phone already holds a coarse fix.
    // No permission request and no dialog: if the permission is not granted, or nothing is
    // cached, the stored or default city stands and the picker is one tap away.
    void autoCityOnce() {
        try {
            Store s = new Store(this);
            if (s.sp == null || s.sp.getBoolean("cityAuto", false)) return;
            s.sp.edit().putBoolean("cityAuto", true).apply();
            if (s.sp.contains("city")) return;
            if (checkSelfPermission("android.permission.ACCESS_COARSE_LOCATION")
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) return;
            android.location.LocationManager lm =
                    (android.location.LocationManager) getSystemService(LOCATION_SERVICE);
            if (lm == null) return;
            android.location.Location best = null;
            String[] ps = {android.location.LocationManager.NETWORK_PROVIDER,
                    android.location.LocationManager.GPS_PROVIDER,
                    android.location.LocationManager.PASSIVE_PROVIDER};
            for (int i = 0; i < ps.length; i++) {
                try {
                    android.location.Location l = lm.getLastKnownLocation(ps[i]);
                    if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
                } catch (Throwable t) { }
            }
            if (best != null) s.setCity(Cities.nearest(best.getLatitude(), best.getLongitude()));
        } catch (Throwable t) { }
    }
}
