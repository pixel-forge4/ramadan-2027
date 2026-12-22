package com.pixelforge.ramadan;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

// Search the Quran text; a hit returns surah and ayah to the reader.
public class QuranSearchActivity extends Activity {
    EditText search;
    ListView list;
    TextView status;
    int[] hits = new int[0];
    final Handler ui = new Handler(Looper.getMainLooper());
    final ExecutorService worker = Executors.newSingleThreadExecutor();
    int seq = 0;
    Runnable pending;

    static GradientDrawable box(int fill, int border, float radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(radius);
        if (border != 0) g.setStroke(2, border);
        return g;
    }

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Design.loadFonts(this);
        Quran.load(this);
        final float dp = getResources().getDisplayMetrics().density;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF070D1C);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setPadding((int) (18 * dp), (int) (28 * dp), (int) (18 * dp), (int) (14 * dp));

        TextView title = new TextView(this);
        title.setText("البحث في المصحف");
        title.setTextColor(0xFFF3ECDD);
        title.setTextSize(17);
        title.setTypeface(Design.kufiB);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("اكتب كلمة أو جزءاً من آية، البحث يتجاهل التشكيل");
        sub.setTextColor(0xFF93A0BA);
        sub.setTextSize(10.5f);
        sub.setTypeface(Design.plex);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, (int) (6 * dp), 0, (int) (14 * dp));
        root.addView(sub);

        search = new EditText(this);
        search.setHint("كلمة من الآية");
        search.setHintTextColor(0x88A9B5CC);
        search.setTextColor(0xFFF3ECDD);
        search.setTextSize(13.5f);
        search.setTypeface(Design.plex);
        search.setSingleLine(true);
        search.setPadding((int) (14 * dp), (int) (12 * dp), (int) (14 * dp), (int) (12 * dp));
        search.setBackground(box(0x14FFFFFF, 0x38C8A45C, 13 * dp));
        root.addView(search);

        status = new TextView(this);
        status.setTextColor(0xFF8C99B4);
        status.setTextSize(10.5f);
        status.setTypeface(Design.plex);
        status.setPadding(0, (int) (10 * dp), 0, (int) (6 * dp));
        root.addView(status);

        list = new ListView(this);
        list.setDivider(null);
        list.setDividerHeight(0);
        list.setCacheColorHint(0);
        list.setBackgroundColor(0x00000000);
        list.setAdapter(new HitAdapter());
        root.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);

        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable e) { run(e.toString()); }
        });

        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                int code = hits[pos];
                Intent out = new Intent();
                out.putExtra("surah", code / 10000);
                out.putExtra("ayah", code % 10000);
                setResult(RESULT_OK, out);
                finish();
            }
        });

        status.setText(Quran.ready() ? "اكتب حرفين على الأقل" : "جارٍ تحميل النص...");
    }

    void run(final String q) {
        if (!Quran.ready()) return;
        final int my = ++seq;
        if (pending != null) ui.removeCallbacks(pending);
        if (q == null || q.trim().length() < 2) {
            hits = new int[0];
            status.setText("اكتب حرفين على الأقل");
            ((BaseAdapter) list.getAdapter()).notifyDataSetChanged();
            return;
        }
        status.setText("جارٍ البحث...");
        pending = new Runnable() {
            public void run() {
                worker.execute(new Runnable() {
                    public void run() {
                        final int[] found = Quran.search(q, 200);
                        ui.post(new Runnable() {
                            public void run() {
                                if (my != seq) return;
                                hits = found;
                                status.setText(hits.length == 0 ? "لا نتائج"
                                        : hits.length + " نتيجة" + (hits.length >= 200 ? " (أول 200)" : ""));
                                ((BaseAdapter) list.getAdapter()).notifyDataSetChanged();
                            }
                        });
                    }
                });
            }
        };
        ui.postDelayed(pending, 280);
    }

    protected void onDestroy() {
        seq++;
        worker.shutdownNow();
        super.onDestroy();
    }

    class HitAdapter extends BaseAdapter {
        public int getCount() { return hits.length; }
        public Object getItem(int i) { return hits[i]; }
        public long getItemId(int i) { return hits[i]; }
        public View getView(int pos, View convert, ViewGroup parent) {
            float dp = getResources().getDisplayMetrics().density;
            LinearLayout row = new LinearLayout(QuranSearchActivity.this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            row.setPadding((int) (14 * dp), (int) (10 * dp), (int) (14 * dp), (int) (12 * dp));
            row.setBackground(box(0x0AFFFFFF, 0x14FFFFFF, 11 * dp));

            int code = hits[pos];
            int s = code / 10000, a = code % 10000;
            TextView head = new TextView(QuranSearchActivity.this);
            head.setText("سورة " + Quran.NAMES[s - 1] + " · آية " + a);
            head.setTextColor(0xFFC8A45C);
            head.setTextSize(11);
            head.setTypeface(Design.kufiB);

            TextView body = new TextView(QuranSearchActivity.this);
            String text = Quran.ayah(s, a);
            if (text.length() > 160) text = text.substring(0, 160) + "…";
            body.setText(text);
            body.setTextColor(0xFFDCD5C6);
            body.setTextSize(17);
            body.setTypeface(Design.quran);
            body.setPadding(0, (int) (6 * dp), 0, 0);

            row.addView(head);
            row.addView(body);

            LinearLayout wrap = new LinearLayout(QuranSearchActivity.this);
            wrap.setPadding(0, (int) (3 * dp), 0, (int) (3 * dp));
            wrap.addView(row);
            return wrap;
        }
    }
}
