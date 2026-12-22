package com.pixelforge.ramadan;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import java.util.Calendar;

public class Reminders {
    // schedule the next suhoor (imsak-30min) or iftar (maghrib-15min) reminder
    public static void scheduleNext(Context ctx, int kind) {
        try {
            Store st = new Store(ctx);
            City city = st.city();
            Method m = st.method();
            Calendar now = PrayTimes.now(city);
            for (int add = 0; add < 3; add++) {
                Calendar d = (Calendar) now.clone();
                d.add(Calendar.DAY_OF_YEAR, add);
                double[] t = PrayTimes.compute(city, m, d.get(Calendar.YEAR),
                        d.get(Calendar.MONTH) + 1, d.get(Calendar.DAY_OF_MONTH));
                double mins = kind == 0 ? t[PrayTimes.IMSAK] - 30 : t[PrayTimes.MAGHRIB] - 15;
                Calendar fire = (Calendar) d.clone();
                fire.set(Calendar.HOUR_OF_DAY, 0);
                fire.set(Calendar.MINUTE, 0);
                fire.set(Calendar.SECOND, 0);
                fire.add(Calendar.MINUTE, (int) Math.round(mins));
                if (fire.after(now)) {
                    Intent in = new Intent(ctx, ReminderReceiver.class);
                    in.putExtra(ReminderReceiver.EXTRA_KIND, kind);
                    PendingIntent pi = PendingIntent.getBroadcast(ctx, kind, in,
                            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                    AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, fire.getTimeInMillis(), pi);
                    return;
                }
            }
        } catch (Throwable t) {}
    }

    public static void scheduleAll(Context ctx) {
        scheduleNext(ctx, 0);
        scheduleNext(ctx, 1);
    }
}
