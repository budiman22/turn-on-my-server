package id.ckom.remote;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.SystemClock;

/**
 * Pengawas layanan penerima: alarm berulang tiap 5 menit yang memastikan
 * RemoteService tetap hidup selama mode HP Rumah dan layanan terakhir
 * diaktifkan pengguna. Ini jaring pengaman bila Android/OEM mematikan
 * layanan saat layar HP admin mati lama.
 *
 * Catatan: memulai foreground service dari background dibatasi Android
 * 12+; kegagalan ditangkap dan dicatat ke log aplikasi.
 */
public class WatchdogReceiver extends BroadcastReceiver {
    private static final long INTERVAL_MS = 5 * 60 * 1000L;
    private static final int REQUEST_CODE = 42;

    /** Jadwalkan alarm pengawas berikutnya (5 menit dari sekarang). */
    public static void schedule(Context context) {
        try {
            AlarmManager am = (AlarmManager)
                    context.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            Intent intent = new Intent(context, WatchdogReceiver.class);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
            PendingIntent pi = PendingIntent.getBroadcast(
                    context, REQUEST_CODE, intent, flags);
            long triggerAt = SystemClock.elapsedRealtime() + INTERVAL_MS;
            if (Build.VERSION.SDK_INT >= 23) {
                am.setAndAllowWhileIdle(
                        AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pi);
            } else {
                am.set(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pi);
            }
        } catch (Exception ignored) {
            // Pengawas gagal dijadwalkan; stream + polling tetap jalan.
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        Prefs prefs = new Prefs(context);
        prefs.ensureInitialized();
        if (!Prefs.MODE_RUMAH.equals(prefs.mode()) || !prefs.serviceEnabled()) {
            return; // pengguna memang mematikan layanan; rantai alarm berhenti
        }
        // Jadwalkan pemeriksaan berikutnya apa pun hasil kali ini.
        schedule(context);
        if (RemoteService.running) return;
        try {
            Intent service = new Intent(context, RemoteService.class);
            if (Build.VERSION.SDK_INT >= 26) {
                context.startForegroundService(service);
            } else {
                context.startService(service);
            }
            RemoteService.appendLog(context, Strings.of(context).watchdogRevived);
        } catch (Exception e) {
            String m = e.getMessage();
            if (m == null || m.isEmpty()) m = e.getClass().getSimpleName();
            RemoteService.appendLog(context, Strings.of(context).watchdogFail(m));
        }
    }
}
