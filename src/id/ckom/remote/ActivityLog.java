package id.ckom.remote;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

/**
 * Riwayat Aktivitas (v2.6): catatan lokal perintah dan hasilnya,
 * maksimal 100 catatan terakhir, persisten di SharedPreferences
 * tersendiri sehingga melewati restart aplikasi/HP.
 *
 * Yang dicatat hanya waktu, arah (terkirim/diterima/ditolak), nama
 * perintah (WAKE/SHUTDOWN/STATUS), kode hasil, dan sejak v2.10 nama
 * + segmen jaringan HP Rumah saat perintah datang (bukan rahasia).
 * TIDAK PERNAH ada
 * data rahasia di catatan: tanpa topik, kunci rahasia, kode
 * pasangan/pengaturan, kata sandi, nonce, atau isi pesan mentah.
 * Perintah tak dikenal dari pengirim asing dicatat sebagai UNKNOWN,
 * bukan teks kirimannya.
 */
public class ActivityLog {
    public static final String SENT = "SENT";         // dikirim HP Saya
    public static final String RECEIVED = "RECEIVED"; // diterima HP Rumah
    public static final String REJECTED = "REJECTED"; // ditolak HP Rumah

    private static final int MAX_ENTRIES = 100;
    private static final int MAX_REJECTED_HASHES = 50;
    private static final Object LOCK = new Object();

    public static class Entry {
        public long timeMs;
        public String direction;
        public String command;
        public String result;
        // v2.10: jaringan HP Rumah saat perintah datang (boleh null).
        public String netSsid;
        public String netSegment;
        public String rejoinedSsid;
    }

    private static SharedPreferences sp(Context ctx) {
        return ctx.getSharedPreferences("activity_log", Context.MODE_PRIVATE);
    }

    /** Catat satu aktivitas; catatan tertua dibuang melewati 100. */
    public static void add(Context ctx, String direction,
                           String command, String result) {
        add(ctx, direction, command, result, null, null, null);
    }

    /** Catat aktivitas beserta jaringan HP Rumah saat itu (v2.10). */
    public static void add(Context ctx, String direction,
                           String command, String result,
                           String netSsid, String netSegment,
                           String rejoinedSsid) {
        synchronized (LOCK) {
            SharedPreferences sp = sp(ctx);
            String stored = sp.getString("entries", "");
            String line = System.currentTimeMillis() + "|"
                    + clean(direction) + "|" + cleanCommand(command)
                    + "|" + clean(result)
                    + "|" + cleanNet(netSsid) + "|" + cleanNet(netSegment)
                    + "|" + cleanNet(rejoinedSsid);
            String all = stored.isEmpty() ? line : stored + "\n" + line;
            String[] lines = all.split("\n");
            if (lines.length > MAX_ENTRIES) {
                StringBuilder sb = new StringBuilder();
                for (int i = lines.length - MAX_ENTRIES; i < lines.length; i++) {
                    if (sb.length() > 0) sb.append('\n');
                    sb.append(lines[i]);
                }
                all = sb.toString();
            }
            sp.edit().putString("entries", all).apply();
        }
    }

    /**
     * Catat perintah yang ditolak (tanda tangan tidak sah / basi /
     * perintah tak dikenal), sekali per nonce. Hash nonce dipakai
     * hanya untuk mencegah catatan ganda bila pesan yang sama
     * terkirim dua kali (stream + polling cadangan); nonce-nya
     * sendiri tidak disimpan.
     */
    public static void addRejected(Context ctx, String command,
                                   String result, String nonce) {
        synchronized (LOCK) {
            SharedPreferences sp = sp(ctx);
            String hash = Crypto.sha256Hex(nonce == null ? "" : nonce)
                    .substring(0, 16);
            String stored = sp.getString("rejected_hashes", "");
            for (String h : stored.split("\n")) {
                if (h.equals(hash)) return; // sudah dicatat
            }
            String all = stored.isEmpty() ? hash : stored + "\n" + hash;
            String[] lines = all.split("\n");
            if (lines.length > MAX_REJECTED_HASHES) {
                StringBuilder sb = new StringBuilder();
                for (int i = lines.length - MAX_REJECTED_HASHES;
                     i < lines.length; i++) {
                    if (sb.length() > 0) sb.append('\n');
                    sb.append(lines[i]);
                }
                all = sb.toString();
            }
            sp.edit().putString("rejected_hashes", all).apply();
        }
        add(ctx, REJECTED, command, result);
    }

    /** Semua catatan, terbaru di atas. */
    public static List<Entry> list(Context ctx) {
        List<Entry> out = new ArrayList<Entry>();
        String stored;
        synchronized (LOCK) {
            stored = sp(ctx).getString("entries", "");
        }
        if (stored.isEmpty()) return out;
        String[] lines = stored.split("\n");
        for (int i = lines.length - 1; i >= 0; i--) {
            String[] p = lines[i].split("\\|", -1);
            // Format lama 4 kolom tetap terbaca; v2.10 menambah 3 kolom.
            if (p.length != 4 && p.length != 7) continue;
            Entry e = new Entry();
            try {
                e.timeMs = Long.parseLong(p[0]);
            } catch (NumberFormatException ex) {
                continue;
            }
            e.direction = p[1];
            e.command = p[2];
            e.result = p[3];
            if (p.length == 7) {
                e.netSsid = emptyToNull(p[4]);
                e.netSegment = emptyToNull(p[5]);
                e.rejoinedSsid = emptyToNull(p[6]);
            }
            out.add(e);
        }
        return out;
    }

    /** Hapus semua catatan riwayat. */
    public static void clear(Context ctx) {
        synchronized (LOCK) {
            sp(ctx).edit().remove("entries").remove("rejected_hashes").apply();
        }
    }

    /** Hanya nama perintah yang dikenal yang dicatat apa adanya. */
    private static String cleanCommand(String command) {
        if ("WAKE".equals(command) || "SHUTDOWN".equals(command)
                || "STATUS".equals(command)) {
            return command;
        }
        return "UNKNOWN";
    }

    /** Nama/segmen jaringan: tanpa pemisah kolom/baris, dibatasi panjang. */
    private static String cleanNet(String v) {
        if (v == null) return "";
        String c = v.replace('|', ' ').replace('\n', ' ')
                .replace('\r', ' ').trim();
        if ("<unknown ssid>".equals(c)) return "";
        return c.length() > 64 ? c.substring(0, 64) : c;
    }

    private static String emptyToNull(String v) {
        return v == null || v.trim().isEmpty() ? null : v.trim();
    }

    /** Kode internal saja (huruf besar + garis bawah). */
    private static String clean(String code) {
        if (code == null) return "UNKNOWN";
        String c = code.trim().toUpperCase(java.util.Locale.US);
        return c.matches("[A-Z_]{1,40}") ? c : "UNKNOWN";
    }
}
