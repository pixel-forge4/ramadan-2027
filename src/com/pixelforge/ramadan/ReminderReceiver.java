package com.pixelforge.ramadan;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {
    public static final String EXTRA_KIND = "kind"; // 0 suhoor, 1 iftar

    public void onReceive(Context ctx, Intent in) {
        int kind = in.getIntExtra(EXTRA_KIND, 0);
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (android.os.Build.VERSION.SDK_INT >= 26)
                nm.createNotificationChannel(new NotificationChannel("ramadan",
                        "تذكيرات رمضان", NotificationManager.IMPORTANCE_DEFAULT));
            PendingIntent pi = PendingIntent.getActivity(ctx, 0,
                    new Intent(ctx, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
            Notification.Builder b = android.os.Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(ctx, "ramadan") : new Notification.Builder(ctx);
            Notification n = b.setContentTitle("رفيق رمضان")
                    .setContentText(kind == 0 ? "اقترب وقت الإمساك، تجهز للسحور" : "اقترب وقت الإفطار، تقبل الله صيامكم")
                    .setSmallIcon(R.drawable.icon)
                    .setContentIntent(pi)
                    .setAutoCancel(true)
                    .build();
            nm.notify(kind + 1, n);
        } catch (Throwable t) {}
        Reminders.scheduleNext(ctx, kind);
    }
}
