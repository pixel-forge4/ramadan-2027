package com.pixelforge.ramadan;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.IBinder;

// Plays one of the live streams in the background and retries the fallback host.
public class RadioService extends Service {
    public static final String ACTION_PLAY = "com.pixelforge.ramadan.action.PLAY";
    public static final String ACTION_TOGGLE = "com.pixelforge.ramadan.action.TOGGLE";
    public static final String ACTION_STOP = "com.pixelforge.ramadan.action.STOP";
    public static final String EXTRA_INDEX = "index";
    public static final String ACTION_PLAY_FILE = "com.pixelforge.ramadan.action.PLAY_FILE";
    public static final String ACTION_SEEK = "com.pixelforge.ramadan.action.SEEK";
    public static final String EXTRA_PATH = "path";
    public static final String EXTRA_SURAH = "surah";
    public static final String EXTRA_MS = "ms";
    static final String CHAN = "radio";
    static final int NID = 42;

    MediaPlayer mp;
    AudioManager am;
    MediaSession session;
    int index = 0, host = 0, tries = 0;
    int mode = Radio.MODE_NONE, surah = 0;
    String path;
    final android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
    final Runnable retry = new Runnable() { public void run() { open(); } };
    int silentTries = 0;
    final Runnable silentCheck = new Runnable() {
        public void run() {
            if (mp == null) return;
            int pos = -1;
            try { pos = mp.getCurrentPosition(); } catch (Throwable t) {}
            if (pos > 600) {
                if (Radio.state == Radio.SILENT) { Radio.state = Radio.PLAYING; notifyState(); }
                return;
            }
            if (Radio.state == Radio.PLAYING) {
                Radio.state = Radio.SILENT;
                silentTries = 0;
                notifyState();
                h.postDelayed(this, 3000);
            } else if (Radio.state == Radio.SILENT && silentTries++ < 3) {
                h.postDelayed(this, 3000);
            }
        }
    };
    boolean paused = false;

    public IBinder onBind(Intent i) { return null; }

    public void onCreate() {
        super.onCreate();
        am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        session = new MediaSession(this, "rafiq-radio");
        session.setCallback(new MediaSession.Callback() {
            public void onPlay() { resume(); }
            public void onPause() { pause(); }
            public void onStop() { stopAll(); }
        });
        session.setActive(true);
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CHAN, "الراديو", NotificationManager.IMPORTANCE_LOW);
            ch.setShowBadge(false);
            ((NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE)).createNotificationChannel(ch);
        }
    }

    public int onStartCommand(Intent intent, int flags, int startId) {
        String a = intent == null ? null : intent.getAction();
        if (a == null) a = ACTION_PLAY;
        if (ACTION_SEEK.equals(a)) {
            try { if (mp != null) mp.seekTo(intent.getIntExtra(EXTRA_MS, 0)); } catch (Throwable t) {}
            return START_STICKY;
        }
        if (ACTION_PLAY_FILE.equals(a)) {
            path = intent.getStringExtra(EXTRA_PATH);
            surah = intent.getIntExtra(EXTRA_SURAH, 0);
            index = intent.getIntExtra(EXTRA_INDEX, Radio.index);
            mode = Radio.MODE_FILE;
            openFile();
            return START_STICKY;
        }
        if (ACTION_STOP.equals(a)) { stopAll(); return START_NOT_STICKY; }
        if (ACTION_TOGGLE.equals(a)) { if (Radio.state == Radio.PLAYING) pause(); else if (paused) resume(); else open(); return START_STICKY; }

        mode = Radio.MODE_STREAM;
        int want = intent.getIntExtra(EXTRA_INDEX, Radio.index);
        if (want < 0 || want >= Radio.NAMES.length) want = 0;
        if (mp != null && want == index && Radio.state == Radio.PLAYING) { notifyState(); return START_STICKY; }
        index = want;
        host = 0;
        tries = 0;
        open();
        return START_STICKY;
    }

    void open() {
        release();
        Radio.index = index;
        Radio.host = host;
        Radio.state = Radio.CONNECTING;
        notifyState();
        try {
            mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
            mp.setDataSource(Radio.url(index, host));
            mp.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                public void onPrepared(MediaPlayer p) {
                    if (!requestFocus()) { Radio.state = Radio.PAUSED; notifyState(); return; }
                    paused = false;
                    tries = 0;
                    p.start();
                    h.removeCallbacks(silentCheck);
                    h.postDelayed(silentCheck, 6000);
                    Radio.state = Radio.PLAYING;
                    notifyState();
                }
            });
            mp.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                public boolean onError(MediaPlayer p, int what, int extra) { return failed(); }
            });
            mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                public void onCompletion(MediaPlayer p) { failed(); }
            });
            mp.prepareAsync();
        } catch (Throwable t) {
            failed();
        }
    }

    void openFile() {
        release();
        Radio.mode = Radio.MODE_FILE;
        Radio.fileSurah = surah;
        Radio.index = index;
        Radio.posMs = 0;
        Radio.durMs = 0;
        Radio.state = Radio.CONNECTING;
        notifyState();
        try {
            mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
            mp.setDataSource(path);
            mp.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                public void onPrepared(MediaPlayer p) {
                    if (!requestFocus()) { Radio.state = Radio.PAUSED; notifyState(); return; }
                    paused = false;
                    p.start();
                    try { Radio.durMs = p.getDuration(); } catch (Throwable t) {}
                    Radio.state = Radio.PLAYING;
                    notifyState();
                    tick();
                }
            });
            mp.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                public boolean onError(MediaPlayer p, int what, int extra) { nextOrStop(); return true; }
            });
            mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                public void onCompletion(MediaPlayer p) { nextOrStop(); }
            });
            mp.prepare();
        } catch (Throwable t) {
            nextOrStop();
        }
    }

    // play the next surah if it is downloaded for the same reciter, otherwise stop
    void nextOrStop() {
        int r = Radio.index;
        int next = surah + 1;
        if (next <= 114) {
            java.io.File f = Downloads.fileFor(this, r, next);
            if (f.exists() && f.length() > 10000) {
                surah = next;
                path = f.getAbsolutePath();
                openFile();
                return;
            }
        }
        stopAll();
    }

    void tick() {
        if (mp == null || Radio.state != Radio.PLAYING) return;
        try {
            Radio.posMs = mp.getCurrentPosition();
            Radio.durMs = mp.getDuration();
        } catch (Throwable t) {}
        sendBroadcast(new Intent("com.pixelforge.ramadan.RADIO").setPackage(getPackageName()));
        h.postDelayed(ticker, 700);
    }

    final Runnable ticker = new Runnable() { public void run() { tick(); } };

    // a stream failed: 3 retries 2s apart, then the fallback host, then give up
    boolean failed() {
        release();
        if (mode == Radio.MODE_FILE) { nextOrStop(); return true; }
        if (tries < 3) {
            tries++;
            Radio.state = Radio.CONNECTING;
            notifyState();
            h.removeCallbacks(retry);
            h.postDelayed(retry, 2000);
            return true;
        }
        tries = 0;
        if (host + 1 < Radio.HOSTS.length) { host++; open(); return true; }
        Radio.state = Radio.DEAD;
        notifyState();
        stopForegroundCompat();
        stopSelf();
        return true;
    }

    boolean requestFocus() {
        if (am == null) return true;
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                AudioFocusRequest r = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                        .setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                        .build();
                return am.requestAudioFocus(r) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
            }
            return am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
                    == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        } catch (Throwable t) { return true; }
    }

    void pause() {
        h.removeCallbacks(silentCheck);
        paused = true;
        if (mp != null) { try { mp.pause(); } catch (Throwable t) {} }
        Radio.state = Radio.PAUSED;
        notifyState();
    }

    void resume() {
        if (mp != null && paused) {
            paused = false;
            try { mp.start(); Radio.state = Radio.PLAYING; } catch (Throwable t) { open(); return; }
            notifyState();
        } else if (mp == null) open();
    }

    void stopAll() {
        h.removeCallbacks(ticker);
        Radio.mode = Radio.MODE_NONE;
        Radio.posMs = 0;
        Radio.durMs = 0;
        release();
        Radio.state = Radio.IDLE;
        notifyState();
        stopForegroundCompat();
        stopSelf();
    }

    void release() {
        h.removeCallbacks(silentCheck);
        h.removeCallbacks(ticker);
        if (mp != null) { try { mp.reset(); mp.release(); } catch (Throwable t) {} mp = null; }
        paused = false;
    }

    void notifyState() {
        if (session != null) {
            PlaybackState.Builder b = new PlaybackState.Builder()
                    .setActions(PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE | PlaybackState.ACTION_STOP);
            b.setState(Radio.state == Radio.PLAYING ? PlaybackState.STATE_PLAYING
                    : Radio.state == Radio.PAUSED ? PlaybackState.STATE_PAUSED : PlaybackState.STATE_CONNECTING, 0, 1f);
            session.setPlaybackState(b.build());
            session.setMetadata(new android.media.MediaMetadata.Builder()
                    .putString(android.media.MediaMetadata.METADATA_KEY_TITLE,
                            Radio.mode == Radio.MODE_FILE && Radio.fileSurah > 0 ? "سورة " + Quran.NAMES[Radio.fileSurah - 1] : Radio.NAMES[index])
                    .putString(android.media.MediaMetadata.METADATA_KEY_ARTIST, "رفيق رمضان · راديو").build());
        }
        if (Radio.state == Radio.IDLE || Radio.state == Radio.DEAD) {
            sendBroadcast(new Intent("com.pixelforge.ramadan.RADIO").setPackage(getPackageName()));
            return;
        }
        Notification n = build();
        try {
            if (Build.VERSION.SDK_INT >= 29)
                startForeground(NID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
            else startForeground(NID, n);
        } catch (Throwable t) {
            startForeground(NID, n);
        }
        sendBroadcast(new Intent("com.pixelforge.ramadan.RADIO").setPackage(getPackageName()));
    }

    Notification build() {
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(this, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
        boolean playing = Radio.state == Radio.PLAYING;
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CHAN) : new Notification.Builder(this);
        b.setSmallIcon(android.R.drawable.ic_media_play)
                .setContentTitle(Radio.mode == Radio.MODE_FILE && surah > 0 ? "سورة " + Quran.NAMES[surah - 1] : Radio.NAMES[index])
                .setContentText(Radio.status())
                .setOngoing(playing)
                .setContentIntent(pi)
                .setVisibility(Notification.VISIBILITY_PUBLIC);
        b.addAction(new Notification.Action.Builder(android.R.drawable.ic_media_play,
                playing ? "إيقاف مؤقت" : "تشغيل",
                PendingIntent.getService(this, 1, new Intent(this, RadioService.class).setAction(ACTION_TOGGLE),
                        PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0))).build());
        b.addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel, "إغلاق",
                PendingIntent.getService(this, 2, new Intent(this, RadioService.class).setAction(ACTION_STOP),
                        PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0))).build());
        Notification.MediaStyle st = new Notification.MediaStyle();
        if (session != null) st.setMediaSession(session.getSessionToken());
        b.setStyle(st);
        return b.build();
    }

    void stopForegroundCompat() {
        try { stopForeground(true); } catch (Throwable t) {}
    }

    public void onDestroy() {
        h.removeCallbacks(retry);
        release();
        if (session != null) { session.setActive(false); session.release(); }
        super.onDestroy();
    }
}
