package id.ckom.remote;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/**
 * Memulai layanan penerima otomatis setelah HP rumah restart, bila mode
 * tersimpan = HP Rumah dan pengguna terakhir mengaktifkan layanan.
 * BOOT_COMPLETED termasuk pengecualian Android 12+ untuk memulai
 * foreground service dari background.
 */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }
        Prefs prefs = new Prefs(context);
        prefs.ensureInitialized();
        if (!Prefs.MODE_RUMAH.equals(prefs.mode()) || !prefs.serviceEnabled()) {
            return;
        }
        try {
            Intent service = new Intent(context, RemoteService.class);
            if (Build.VERSION.SDK_INT >= 26) {
                context.startForegroundService(service);
            } else {
                context.startService(service);
            }
            RemoteService.appendLog(context, Strings.of(context).bootStarted);
        } catch (Exception e) {
            String m = e.getMessage();
            if (m == null || m.isEmpty()) m = e.getClass().getSimpleName();
            RemoteService.appendLog(context, Strings.of(context).bootFail(m));
        }
    }
}
