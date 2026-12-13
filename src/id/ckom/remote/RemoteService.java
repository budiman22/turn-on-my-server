package id.ckom.remote;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Layanan latar mode HP Rumah: mendengarkan perintah bertanda tangan
 * HMAC dari ntfy.sh dan menjalankannya di jaringan lokal
 * (WAKE / SHUTDOWN / STATUS). Perintah tanpa tanda tangan sah, dengan
 * cap waktu basi (>5 menit), atau nonce yang sudah dipakai ditolak.
 */
public class RemoteService extends Service {
    public interface LogListener { void onLog(String log); }
    public static volatile LogListener logListener;
    public static volatile boolean running = false;

    private static final String CHANNEL_ID = "turn_on_my_server";
    private static final String OLD_CHANNEL_ID = "ckom_remote";
    private static final int NOTIF_ID = 1;

    private volatile boolean stop = false;
    private volatile boolean streamConnected = false;
    private volatile long lastStreamActivityMs = 0;
    private Thread worker;
    private Thread poller;
    private ExecutorService executor;
    private PowerManager.WakeLock wakeLock;
    private WifiManager.WifiLock wifiLock;
    private volatile long sinceEpochSec;

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onCreate() {
        super.onCreate();
        running = true;
        executor = Executors.newSingleThreadExecutor();
        sinceEpochSec = System.currentTimeMillis() / 1000;
        boolean rotated = new Prefs(this).ensureInitialized();
        startForegroundWithNotification();
        acquireLocks();
        worker = new Thread(new Runnable() {
            @Override public void run() { listenLoop(); }
        }, "turn-on-my-server-listener");
        worker.start();
        poller = new Thread(new Runnable() {
            @Override public void run() { pollLoop(); }
        }, "turn-on-my-server-polling");
        poller.start();
        WatchdogReceiver.schedule(this);
        log(Strings.of(this).logServiceStarted);
        if (rotated) log(Strings.of(this).logRotation);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        stop = true;
        running = false;
        streamConnected = false;
        if (worker != null) worker.interrupt();
        if (poller != null) poller.interrupt();
        if (executor != null) executor.shutdownNow();
        releaseLocks();
        log(Strings.of(this).logServiceStopped);
        super.onDestroy();
    }

    private void startForegroundWithNotification() {
        Strings s = Strings.of(this);
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            nm.deleteNotificationChannel(OLD_CHANNEL_ID);
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, s.appName, NotificationManager.IMPORTANCE_LOW);
            ch.setDescription(s.channelDesc);
            nm.createNotificationChannel(ch);
        }
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(this, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);
        Notification n = b.setContentTitle(s.notifTitle)
                .setContentText(s.notifText)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentIntent(pi)
                .setOngoing(true)
                .build();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIF_ID, n,
                    android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NOTIF_ID, n);
        }
    }

    private void acquireLocks() {
        try {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,
                    "turn-on-my-server:listener");
            wakeLock.setReferenceCounted(false);
            wakeLock.acquire();
        } catch (Exception ignored) {}
        try {
            WifiManager wm = (WifiManager) getApplicationContext()
                    .getSystemService(Context.WIFI_SERVICE);
            int wifiMode = Build.VERSION.SDK_INT >= 29
                    ? WifiManager.WIFI_MODE_FULL_LOW_LATENCY
                    : WifiManager.WIFI_MODE_FULL;
            wifiLock = wm.createWifiLock(wifiMode, "turn-on-my-server:wifi");
            wifiLock.setReferenceCounted(false);
            wifiLock.acquire();
        } catch (Exception ignored) {}
    }

    private void releaseLocks() {
        try { if (wakeLock != null && wakeLock.isHeld()) wakeLock.release(); } catch (Exception ignored) {}
        try { if (wifiLock != null && wifiLock.isHeld()) wifiLock.release(); } catch (Exception ignored) {}
    }

    private void listenLoop() {
        long backoffMs = 2000;
        boolean pernahTerhubung = false;
        while (!stop) {
            final Prefs prefs = new Prefs(this);
            streamConnected = false;
            try {
                final boolean reconnect = pernahTerhubung;
                Ntfy.listen(prefs.topic(), sinceEpochSec, 0, new Ntfy.MessageListener() {
                    @Override public void onConnected() {
                        streamConnected = true;
                        lastStreamActivityMs = System.currentTimeMillis();
                        Strings s = Strings.of(RemoteService.this);
                        log(reconnect ? s.logReconnected : s.logConnected);
                    }
                    @Override public void onActivity() {
                        lastStreamActivityMs = System.currentTimeMillis();
                    }
                    @Override public boolean onMessage(String id, long time, String message) {
                        if (stop) return false;
                        if (time > sinceEpochSec) sinceEpochSec = time;
                        handleMessage(prefs, message);
                        return !stop;
                    }
                });
                pernahTerhubung = true;
                backoffMs = 2000;
            } catch (Exception e) {
                pernahTerhubung = true;
                if (!stop) log(Strings.of(this).logConnLost(shortMsg(e)));
            }
            streamConnected = false;
            if (stop) break;
            try { Thread.sleep(backoffMs); } catch (InterruptedException e) { break; }
            backoffMs = Math.min(backoffMs * 2, 15000);
        }
    }

    /**
     * Polling cadangan tiap 45 detik: bila stream tidak terhubung atau
     * diam (tidak ada aktivitas >30 detik, keepalive normal ±45 detik),
     * ambil pesan tersimpan sekali jalan agar perintah yang masuk saat
     * stream mati diam-diam — mis. layar HP mati — tetap tertangkap.
     * Cache nonce persisten mencegah perintah dobel/replay.
     */
    private void pollLoop() {
        while (!stop) {
            try { Thread.sleep(45000); } catch (InterruptedException e) { break; }
            if (stop) break;
            long diamMs = System.currentTimeMillis() - lastStreamActivityMs;
            if (streamConnected && diamMs <= 30000) continue;
            final Prefs prefs = new Prefs(this);
            final int[] ditemukan = new int[1];
            try {
                Ntfy.poll(prefs.topic(), sinceEpochSec, new Ntfy.MessageListener() {
                    @Override public void onConnected() {}
                    @Override public void onActivity() {}
                    @Override public boolean onMessage(String id, long time, String message) {
                        if (stop) return false;
                        if (time > sinceEpochSec) sinceEpochSec = time;
                        if (handleMessage(prefs, message)) ditemukan[0]++;
                        return !stop;
                    }
                });
                if (ditemukan[0] > 0) {
                    log(Strings.of(this).logPollFound(ditemukan[0]));
                }
            } catch (Exception e) {
                if (!stop) log(Strings.of(this).logPollFail(shortMsg(e)));
            }
        }
    }

    /**
     * Periksa dan teruskan satu pesan. Hanya perintah bertanda tangan
     * sah, segar, dan nonce-nya belum pernah dipakai yang dijalankan.
     * Kembalikan true bila perintah baru diteruskan.
     */
    private boolean handleMessage(final Prefs prefs, String message) {
        Crypto.Parsed parsed = Crypto.parse(message);
        if (parsed == null || !"CMD".equals(parsed.type)) return false;
        if (!Crypto.verify(prefs.pass(), parsed)) {
            // Riwayat Aktivitas: catat penolakan tanpa isi rahasia
            // (hanya nama perintah bila dikenal, selain itu UNKNOWN).
            ActivityLog.addRejected(this, parsed.payload,
                    "REJECTED", parsed.nonce);
            return false;
        }
        final String command = parsed.payload;
        if (!"WAKE".equals(command) && !"SHUTDOWN".equals(command)
                && !"STATUS".equals(command)) {
            log(Strings.of(this).logUnknownCmd(command));
            ActivityLog.addRejected(this, command,
                    "UNKNOWN_COMMAND", parsed.nonce);
            return false;
        }
        if (!prefs.rememberNonce(parsed.nonce, parsed.ts)) {
            return false; // replay / perintah yang sama sudah diproses
        }
        final String nonce = parsed.nonce;
        try {
            executor.execute(new Runnable() {
                @Override public void run() { executeCommand(prefs, command, nonce); }
            });
        } catch (Exception e) {
            return false; // layanan sedang berhenti
        }
        return true;
    }

    private void executeCommand(Prefs prefs, String command, String nonce) {
        Strings s = Strings.of(this);
        String reply;
        // v2.8: HP Rumah bisa terdampar di segmen jaringan lain.
        // Pastikan jalur ke segmen server dulu (menyambung kembali ke
        // WiFi server bila perlu); bila tidak bisa, balas berkode
        // khusus *_FAIL_WRONG_NETWORK agar HP Saya tahu sebabnya.
        // v2.10: potret jaringan HP Rumah saat perintah datang,
        // untuk keterangan di Riwayat Aktivitas kedua HP.
        NetworkGuard.Snapshot snap =
                NetworkGuard.snapshot(this, prefs.serverIp());
        String rejoinedSsid = null;
        NetworkGuard.Handle guard = null;
        try {
            guard = NetworkGuard.acquire(this, prefs);
        } catch (NetworkGuard.WrongNetworkException e) {
            log(s.logWrongNetwork);
            reply = command + "_FAIL_WRONG_NETWORK";
            sendReply(prefs, command, nonce, reply, snap, null);
            return;
        }
        try {
            android.net.Network net = guard == null ? null : guard.network;
            if (net != null) {
                log(s.logRejoinedWifi);
                rejoinedSsid = prefs.wifiSsid();
            }
            if ("WAKE".equals(command)) {
                log(s.logCmdWake);
                try {
                    Actions.wakeOnLan(this, prefs.mac(), prefs.broadcast(), net);
                    reply = "WAKE_SENT";
                    log(s.logWakeSent(prefs.mac()));
                } catch (Exception e) {
                    reply = "WAKE_FAIL " + shortMsg(e);
                    log(s.logWakeFail(shortMsg(e)));
                }
            } else if ("SHUTDOWN".equals(command)) {
                log(s.logCmdShutdown);
                try {
                    Actions.sshShutdown(this, prefs.serverIp(),
                            prefs.sshUser(), net);
                    reply = "SHUTDOWN_SENT";
                    log(s.logShutdownSent);
                } catch (Exception e) {
                    reply = "SHUTDOWN_FAIL " + shortMsg(e);
                    log(s.logShutdownFail(shortMsg(e)));
                }
            } else { // STATUS
                boolean on = Actions.serverOnline(prefs.serverIp(), net);
                reply = on ? "STATUS_ON" : "STATUS_OFF";
                log(on ? s.logStatusOn : s.logStatusOff);
            }
        } finally {
            if (guard != null) guard.close();
        }
        sendReply(prefs, command, nonce, reply, snap, rejoinedSsid);
    }

    /** Kirim balasan bertanda tangan + catat Riwayat Aktivitas. */
    private void sendReply(Prefs prefs, String command, String nonce,
                           String reply, NetworkGuard.Snapshot snap,
                           String rejoinedSsid) {
        Strings s = Strings.of(this);
        boolean replySent = true;
        try {
            Ntfy.post(prefs.topic(),
                    Crypto.signReply(prefs.pass(), nonce, reply).message);
            // v2.10: info jaringan sebagai balasan kedua dengan nonce
            // sama, sesudah balasan pokok. Balasan pokok tidak
            // berubah, jadi HP Saya versi lama tetap membacanya
            // persis seperti sebelumnya. Gagalnya pesan kedua ini
            // tidak menggagalkan balasan pokok.
            try {
                Ntfy.post(prefs.topic(), Crypto.signReply(prefs.pass(),
                        nonce, NetworkGuard.encodeNetInfo(
                                snap, rejoinedSsid)).message);
            } catch (Exception ignored) {}
        } catch (Exception e) {
            replySent = false;
            log(s.logReplyFail(shortMsg(e)));
        }
        // Riwayat Aktivitas: hasil pelaksanaan perintah yang diterima.
        // Balasan gagal (mis. "WAKE_FAIL ...") dicatat kode dasarnya
        // saja, tanpa rincian kesalahan.
        String result = reply;
        int sp = result.indexOf(' ');
        if (sp > 0) result = result.substring(0, sp);
        if (!replySent) result = result + "_REPLY_FAIL";
        ActivityLog.add(this, ActivityLog.RECEIVED, command, result,
                snap == null ? null : snap.ssid,
                snap == null ? null : snap.segment, rejoinedSsid);
    }

    private static String shortMsg(Exception e) {
        String m = e.getMessage();
        if (m == null || m.isEmpty()) m = e.getClass().getSimpleName();
        return m.length() > 120 ? m.substring(0, 120) : m;
    }

    /** Tambah baris log (tersimpan, maks ~60 baris) dan beri tahu UI bila terbuka. */
    public void log(String line) {
        String log = appendLog(this, line);
        LogListener l = logListener;
        if (l != null) l.onLog(log);
    }

    /** Tambah baris log tersimpan; kembalikan isi log terbaru. */
    public static String appendLog(Context context, String line) {
        String stamp = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        Prefs prefs = new Prefs(context);
        String log = prefs.log();
        log = (log.isEmpty() ? "" : log + "\n") + stamp + "  " + line;
        String[] lines = log.split("\n");
        if (lines.length > 60) {
            StringBuilder sb = new StringBuilder();
            for (int i = lines.length - 60; i < lines.length; i++) {
                if (sb.length() > 0) sb.append("\n");
                sb.append(lines[i]);
            }
            log = sb.toString();
        }
        prefs.setLog(log);
        return log;
    }
}
