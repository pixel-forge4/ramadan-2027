package com.pixelforge.ramadan;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import java.util.Calendar;

public class WidgetProvider extends AppWidgetProvider {
    // Ask every placed widget to redraw, e.g. after the city changed.
    public static void refresh(android.content.Context ctx) {
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            int[] ids = mgr.getAppWidgetIds(new android.content.ComponentName(ctx, WidgetProvider.class));
            if (ids != null && ids.length > 0) {
                android.content.Intent in = new android.content.Intent(ctx, WidgetProvider.class);
                in.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
                in.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
                ctx.sendBroadcast(in);
            }
        } catch (Throwable t) {}
    }

    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        try {
            Store st = new Store(ctx);
            City city = st.city();
            Method m = st.method();
            Calendar d = PrayTimes.now(city);
            double[] t = PrayTimes.compute(city, m, d.get(Calendar.YEAR),
                    d.get(Calendar.MONTH) + 1, d.get(Calendar.DAY_OF_MONTH));
            for (int i = 0; i < ids.length; i++) {
                RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget_main);
                v.setTextViewText(R.id.wCity, city.name(true));
                v.setTextViewText(R.id.wSuhoor, "الإمساك " + PrayTimes.fmt(t[PrayTimes.IMSAK]));
                v.setTextViewText(R.id.wIftar, "الإفطار " + PrayTimes.fmt(t[PrayTimes.MAGHRIB]));
                PendingIntent pi = PendingIntent.getActivity(ctx, 0,
                        new Intent(ctx, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
                v.setOnClickPendingIntent(R.id.wRoot, pi);
                mgr.updateAppWidget(ids[i], v);
            }
        } catch (Throwable t) {}
    }
}
