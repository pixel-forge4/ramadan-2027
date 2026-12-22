package com.pixelforge.ramadan;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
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
import android.widget.Toast;

import java.util.Calendar;

// City search in the app's own language: navy, gold, Kufi.
public class CityPickerActivity extends Activity {
    static final int REQ_LOCATION = 11;

    EditText search;
    ListView list;
    TextView status, nearestBtn;
    Store store;
    int[] results = new int[0];
    LocationManager lm;
    LocationListener listener;

    static GradientDrawable box(int fill, int border, float radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(radius);
        if (border != 0) g.setStroke(2, border);
        return g;
    }

    static GradientDrawable goldBox(float radius) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFFE3C079, 0xFFC29A45});
        g.setCornerRadius(radius);
        return g;
    }

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        Design.loadFonts(this);
        float dp = getResources().getDisplayMetrics().density;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF070D1C);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setPadding((int) (18 * dp), (int) (28 * dp), (int) (18 * dp), (int) (14 * dp));

        TextView title = new TextView(this);
        title.setText("اختر المدينة");
        title.setTextColor(0xFFF3ECDD);
        title.setTextSize(17);
        title.setTypeface(Design.kufi);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("ابحث بالعربية أو باللاتينية، أو استخدم موقعك لاختيار أقرب مدينة");
        sub.setTextColor(0xFF93A0BA);
        sub.setTextSize(10.5f);
        sub.setTypeface(Design.plex);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, (int) (6 * dp), 0, (int) (16 * dp));
        root.addView(sub);

        search = new EditText(this);
        search.setHint("اسم المدينة");
        search.setHintTextColor(0x88A9B5CC);
        search.setTextColor(0xFFF3ECDD);
        search.setTextSize(13.5f);
        search.setTypeface(Design.kufi);
        search.setSingleLine(true);
        search.setPadding((int) (14 * dp), (int) (12 * dp), (int) (14 * dp), (int) (12 * dp));
        search.setBackground(box(0x14FFFFFF, 0x38C8A45C, 13 * dp));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        root.addView(search, lp);

        nearestBtn = new TextView(this);
        nearestBtn.setText("أقرب مدينة إليّ (GPS)");
        nearestBtn.setTextColor(0xFF0B1426);
        nearestBtn.setTextSize(13);
        nearestBtn.setTypeface(Design.kufi);
        nearestBtn.setGravity(Gravity.CENTER);
        nearestBtn.setPadding(0, (int) (13 * dp), 0, (int) (13 * dp));
        nearestBtn.setBackground(goldBox(13 * dp));
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp2.topMargin = (int) (10 * dp);
        root.addView(nearestBtn, lp2);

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
        list.setAdapter(new CityAdapter());
        root.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);

        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable e) { refresh(e.toString()); }
        });

        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> p, View v, int pos, long id) { choose(results[pos]); }
        });

        nearestBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { pickNearest(); }
        });

        refresh("");
        if (getIntent().getBooleanExtra("nearest", false)) pickNearest();
    }

    void refresh(String q) {
        if (q == null || q.trim().length() == 0) {
            results = new int[Math.min(60, Cities.ALL.length)];
            for (int i = 0; i < results.length; i++) results[i] = i;
            status.setText("أول " + results.length + " مدينة — اكتب الاسم للبحث عن مدينة أخرى");
        } else {
            results = Cities.search(q, 60);
            status.setText(results.length == 0 ? "لم نجد هذه المدينة" : results.length + " نتيجة");
        }
        ((BaseAdapter) list.getAdapter()).notifyDataSetChanged();
    }

    void choose(int index) {
        store.setCity(index);
        WidgetProvider.refresh(this);
        setResult(RESULT_OK, new Intent());
        finish();
    }

    void pickNearest() {
        if (checkSelfPermission("android.permission.ACCESS_COARSE_LOCATION") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.ACCESS_COARSE_LOCATION"}, REQ_LOCATION);
            return;
        }
        status.setText("جارٍ تحديد موقعك...");
        lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        Location best = null;
        try {
            for (String p : lm.getProviders(true)) {
                Location l = lm.getLastKnownLocation(p);
                if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
            }
        } catch (Throwable t) {}
        if (best != null && System.currentTimeMillis() - best.getTime() < 6 * 3600 * 1000L) {
            useLocation(best);
            return;
        }
        try {
            listener = new LocationListener() {
                public void onLocationChanged(Location l) { useLocation(l); stopUpdates(); }
                public void onStatusChanged(String p, int s, Bundle e) {}
                public void onProviderEnabled(String p) {}
                public void onProviderDisabled(String p) {}
            };
            lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0, listener);
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, listener);
        } catch (Throwable t) {
            status.setText("تعذّر الوصول إلى GPS. اختر المدينة يدوياً.");
        }
    }

    void stopUpdates() {
        try { if (lm != null && listener != null) lm.removeUpdates(listener); } catch (Throwable t) {}
        listener = null;
    }

    void useLocation(Location l) {
        int i = Cities.nearest(l.getLatitude(), l.getLongitude());
        double km = Cities.dist(l.getLatitude(), l.getLongitude(), Cities.ALL[i].lat, Cities.ALL[i].lng);
        String msg = "أقرب مدينة: " + Cities.ALL[i].name(true) + " (" + Math.round(km) + " كم)";
        status.setText(msg);
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
        choose(i);
    }

    public void onRequestPermissionsResult(int req, String[] perms, int[] granted) {
        if (req == REQ_LOCATION) {
            if (granted.length > 0 && granted[0] == PackageManager.PERMISSION_GRANTED) pickNearest();
            else status.setText("بلا إذن الموقع لا يمكن تحديد أقرب مدينة. اخترها يدوياً.");
        }
    }

    protected void onDestroy() { stopUpdates(); super.onDestroy(); }

    class CityAdapter extends BaseAdapter {
        public int getCount() { return results.length; }
        public Object getItem(int i) { return results[i]; }
        public long getItemId(int i) { return results[i]; }

        public View getView(int pos, View convert, ViewGroup parent) {
            float dp = getResources().getDisplayMetrics().density;
            LinearLayout row = new LinearLayout(CityPickerActivity.this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding((int) (14 * dp), (int) (13 * dp), (int) (14 * dp), (int) (13 * dp));

            boolean current = results[pos] == store.getCity();
            row.setBackground(box(current ? 0x33C8A45C : 0x0AFFFFFF, current ? 0x8CD6B265 : 0x14FFFFFF, 11 * dp));

            City c = Cities.ALL[results[pos]];
            Calendar now = PrayTimes.now(c);
            double off = PrayTimes.offsetHours(c, now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1,
                    now.get(Calendar.DAY_OF_MONTH));

            TextView name = new TextView(CityPickerActivity.this);
            name.setText(c.name(true));
            name.setTextColor(current ? 0xFFF5E7C4 : 0xFFDCD5C6);
            name.setTextSize(13.5f);
            name.setTypeface(Design.kufi);
            name.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView zone = new TextView(CityPickerActivity.this);
            zone.setText(PrayTimes.offsetLabel(off));
            zone.setTextColor(current ? 0xFFC8A45C : 0xFF79859D);
            zone.setTextSize(10.5f);
            zone.setTypeface(Design.plex);
            zone.setGravity(Gravity.LEFT);

            row.addView(name);
            row.addView(zone);

            LinearLayout wrap = new LinearLayout(CityPickerActivity.this);
            wrap.setPadding(0, (int) (3 * dp), 0, (int) (3 * dp));
            wrap.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            return wrap;
        }
    }
}
