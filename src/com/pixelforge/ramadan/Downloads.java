package com.pixelforge.ramadan;

import android.app.DownloadManager;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;

import java.io.File;

// Per-surah audio downloads through the system DownloadManager.
public class Downloads {
    public static final String[] RECITERS = DlState.RECITERS;
    public static final String[] BASES = DlState.BASES;
    public static final int NONE = DlState.NONE, QUEUED = DlState.QUEUED, RUNNING = DlState.RUNNING,
            DONE = DlState.DONE, FAILED = DlState.FAILED;
    public static int[] state = DlState.state;
    public static int[] progress = DlState.progress;

    static String file(int r, int s) { return "s" + (s < 10 ? "00" : s < 100 ? "0" : "") + s + "_r" + r + ".mp3"; }

    public static File dir(Context c) {
        File d = new File(c.getExternalFilesDir(Environment.DIRECTORY_MUSIC), "quran");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public static File fileFor(Context c, int r, int s) { return new File(dir(c), file(r, s)); }

    static String key(int r, int s) { return "dl_" + r + "_" + s; }

    public static long enqueue(Context c, int r, int s) {
        try {
            DownloadManager dm = (DownloadManager) c.getSystemService(Context.DOWNLOAD_SERVICE);
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(BASES[r] + surahFile(s)));
            req.setTitle("سورة " + Quran.NAMES[s - 1]);
            req.setDescription(RECITERS[r]);
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            req.setDestinationUri(Uri.fromFile(fileFor(c, r, s)));
            long id = dm.enqueue(req);
            Store.get(c).setDownloadId(r, s, id);
            state[s] = QUEUED;
            return id;
        } catch (Throwable t) {
            state[s] = FAILED;
            return -1;
        }
    }

    static String surahFile(int s) {
        return (s < 10 ? "00" : s < 100 ? "0" : "") + s + ".mp3";
    }

    public static void cancel(Context c, int r, int s) {
        try {
            long id = Store.get(c).downloadId(r, s);
            if (id > 0) ((DownloadManager) c.getSystemService(Context.DOWNLOAD_SERVICE)).remove(id);
        } catch (Throwable t) {}
        Store.get(c).clearDownloadId(r, s);
        state[s] = NONE;
        progress[s] = 0;
    }

    // the state array always belongs to DlState.reciter; wipe it when the reciter changes
    public static void clearStates() {
        for (int s = 1; s <= 114; s++) { state[s] = NONE; progress[s] = 0; }
    }

    public static void refresh(Context c) {
        int r = DlState.reciter;
        try {
            DownloadManager dm = (DownloadManager) c.getSystemService(Context.DOWNLOAD_SERVICE);
            for (int s = 1; s <= 114; s++) {
                File f = fileFor(c, r, s);
                long id = Store.get(c).downloadId(r, s);
                if (f.exists() && f.length() > 10000) { state[s] = DONE; progress[s] = 100; continue; }
                if (id <= 0) { state[s] = NONE; progress[s] = 0; continue; }
                Cursor q = null;
                try {
                    q = dm.query(new DownloadManager.Query().setFilterById(id));
                    if (q != null && q.moveToFirst()) {
                        int st = q.getInt(q.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                        long got = q.getLong(q.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                        long tot = q.getLong(q.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                        if (st == DownloadManager.STATUS_SUCCESSFUL) { state[s] = DONE; progress[s] = 100; }
                        else if (st == DownloadManager.STATUS_FAILED) { state[s] = FAILED; }
                        else { state[s] = RUNNING; progress[s] = tot > 0 ? (int) (got * 100 / tot) : 0; }
                    } else state[s] = NONE;
                } finally {
                    if (q != null) q.close();
                }
            }
        } catch (Throwable t) {}
    }
}
