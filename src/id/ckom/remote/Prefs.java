package id.ckom.remote;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

/**
 * Pengaturan aplikasi, tersimpan di SharedPreferences.
 *
 * v1.8 (persiapan publik): tidak ada lagi topik/kata sandi default
 * tertanam. Pemasangan baru membuat topik + kata sandi acak sendiri;
 * pemasangan lama yang masih memakai nilai default lama tertanam
 * dirotasi otomatis ke nilai acak baru (nilai lama dianggap bocor),
 * lalu pengguna menyamakan kedua HP dengan kode pasangan.
 */
public class Prefs {
    public static final String MODE_RUMAH = "rumah";
    public static final String MODE_SAYA = "saya";

    // Hash SHA-256 nilai default lama tertanam (v1.0-v1.7), hanya untuk
    // mendeteksi pemasangan lama yang wajib dirotasi. Nilainya sendiri
    // tidak lagi ditulis di kode.
    private static final String LEGACY_TOPIC_SHA256 =
            "74d5ebb4d6e7dfff571ada47673e0aaec822fe13ac0b6c609a4490d632d3913c";
    private static final String LEGACY_PASS_SHA256 =
            "348cd7b8b679e62497f0bf57b16b77f9850657fd839d8b8238e03d67081cb47e";

    // Contoh umum untuk pemasangan baru (bukan nilai pribadi siapa pun).
    public static final String EXAMPLE_MAC = "00:00:00:00:00:00";
    public static final String EXAMPLE_BROADCAST = "192.168.1.255";
    public static final String EXAMPLE_SERVER_IP = "192.168.1.100";
    public static final String EXAMPLE_SSH_USER = "user";
    public static final String DEFAULT_DEVICE_NAME = "Server";

    private static final Object INIT_LOCK = new Object();

    private final SharedPreferences sp;

    public Prefs(Context ctx) {
        sp = ctx.getSharedPreferences("ckom_remote", Context.MODE_PRIVATE);
    }

    /**
     * Inisialisasi/migrasi sekali jalan. Aman dipanggil dari mana saja
     * (Activity, layanan, receiver) dan berkali-kali.
     *
     * Mengembalikan true bila rotasi topik/kata sandi baru saja terjadi.
     */
    public boolean ensureInitialized() {
        synchronized (INIT_LOCK) {
            if (sp.getBoolean("v18_initialized", false)) return false;
            boolean oldInstall = sp.contains("mode") || sp.contains("topic")
                    || sp.contains("pass") || sp.contains("log")
                    || sp.contains("service_enabled") || sp.contains("mac")
                    || sp.contains("server_ip");
            SharedPreferences.Editor e = sp.edit();
            boolean rotated = false;
            if (!oldInstall) {
                // Pemasangan baru: identitas acak sendiri + bahasa sistem.
                e.putString("topic", Crypto.randomTopic());
                e.putString("pass", Crypto.randomPassword());
                e.putString("language",
                        "en".equals(Locale.getDefault().getLanguage()) ? "en" : "id");
            } else {
                // Pemasangan lama: bahasa mulai Indonesia sampai diubah.
                if (!sp.contains("language")) e.putString("language", "id");
                String topic = sp.getString("topic", null);
                String pass = sp.getString("pass", null);
                boolean legacy = topic == null || pass == null
                        || LEGACY_TOPIC_SHA256.equals(Crypto.sha256Hex(topic))
                        || LEGACY_PASS_SHA256.equals(Crypto.sha256Hex(pass));
                if (legacy) {
                    e.putString("topic", Crypto.randomTopic());
                    e.putString("pass", Crypto.randomPassword());
                    e.putBoolean("rotation_notice", true);
                    rotated = true;
                }
            }
            if (!sp.contains("device_name")) {
                e.putString("device_name", DEFAULT_DEVICE_NAME);
            }
            e.putBoolean("v18_initialized", true);
            e.apply();
            return rotated;
        }
    }

    public String mode() { return sp.getString("mode", ""); }
    public void setMode(String m) { sp.edit().putString("mode", m).apply(); }

    public String language() { return sp.getString("language", "id"); }
    public void setLanguage(String lang) {
        sp.edit().putString("language", lang).apply();
    }

    public String topic() { return sp.getString("topic", ""); }
    public String pass() { return sp.getString("pass", ""); }
    public String deviceName() {
        return sp.getString("device_name", DEFAULT_DEVICE_NAME);
    }
    // v2.4: belum diatur = kosong. Nilai contoh palsu tidak lagi
    // ditampilkan seolah sudah terisi (membingungkan pengguna awam);
    // contoh hanya muncul sebagai teks petunjuk samar di kolom.
    public String mac() { return sp.getString("mac", ""); }
    public String broadcast() { return sp.getString("broadcast", ""); }
    public String serverIp() { return sp.getString("server_ip", ""); }
    public String sshUser() { return sp.getString("ssh_user", ""); }

    // v2.8: WiFi server untuk HP Rumah. Diisi sekali oleh pengguna,
    // dipakai aplikasi menyambung kembali ke segmen server bila HP
    // Rumah otomatis pindah ke jaringan lain. Tersimpan privat di HP
    // ini saja, tidak ikut kode pengaturan lengkap.
    public String wifiSsid() { return sp.getString("wifi_ssid", ""); }
    public String wifiPass() { return sp.getString("wifi_pass", ""); }
    public void saveWifi(String ssid, String pass) {
        sp.edit()
            .putString("wifi_ssid", ssid == null ? "" : ssid.trim())
            .putString("wifi_pass", pass == null ? "" : pass)
            .apply();
    }

    /** Pengaturan server sudah diisi sungguhan (bukan kosong/contoh). */
    public boolean serverConfigured() {
        return !mac().isEmpty() && !EXAMPLE_MAC.equals(mac())
                && !serverIp().isEmpty()
                && !EXAMPLE_SERVER_IP.equals(serverIp());
    }

    public void saveSettings(String deviceName, String topic, String pass, String mac,
                             String broadcast, String serverIp, String sshUser) {
        sp.edit()
            .putString("device_name", deviceName.trim())
            .putString("topic", topic.trim())
            .putString("pass", pass.trim())
            .putString("mac", mac.trim())
            .putString("broadcast", broadcast.trim())
            .putString("server_ip", serverIp.trim())
            .putString("ssh_user", sshUser.trim())
            .apply();
    }

    /** Terapkan kode pasangan lama: hanya topik + kata sandi berubah. */
    public void applyPairing(String topic, String pass) {
        sp.edit().putString("topic", topic).putString("pass", pass).apply();
    }

    /**
     * Terapkan kode pengaturan lengkap (v2.4): topik + kunci rahasia
     * selalu; nama perangkat/MAC/IP/broadcast/user SSH hanya bila
     * kode memuat pengaturan server yang lengkap. Mengembalikan true
     * bila pengaturan server ikut terisi.
     */
    public boolean applySetupCode(Crypto.SetupCode sc) {
        if (sc.hasServerSettings) {
            saveSettings(sc.deviceName, sc.topic, sc.pass, sc.mac,
                    sc.broadcast, sc.serverIp, sc.sshUser);
            return true;
        }
        applyPairing(sc.topic, sc.pass);
        return false;
    }

    public boolean rotationNotice() {
        return sp.getBoolean("rotation_notice", false);
    }
    public void clearRotationNotice() {
        sp.edit().remove("rotation_notice").apply();
    }

    // ---------- pin host key SSH (TOFU) ----------

    public String hostKeyPin() { return sp.getString("ssh_hostkey_pin", ""); }
    public void setHostKeyPin(String fingerprint) {
        sp.edit().putString("ssh_hostkey_pin", fingerprint).apply();
    }
    public void clearHostKeyPin() {
        sp.edit().remove("ssh_hostkey_pin").apply();
    }

    // ---------- cache nonce anti-replay (persisten, terbatas) ----------

    /**
     * Catat nonce perintah yang sudah diterima. Mengembalikan false bila
     * nonce ini sudah pernah dipakai (replay) — perintah harus ditolak.
     * Cache disimpan persisten agar restart layanan tidak membuka celah
     * replay, dan dibersihkan dari entri lebih tua dari 10 menit.
     */
    public synchronized boolean rememberNonce(String nonce, long ts) {
        long cutoff = System.currentTimeMillis() / 1000 - 600;
        String stored = sp.getString("nonce_cache", "");
        StringBuilder kept = new StringBuilder();
        boolean seen = false;
        int count = 0;
        if (!stored.isEmpty()) {
            for (String line : stored.split("\n")) {
                String[] parts = line.split(" ");
                if (parts.length != 2) continue;
                long t;
                try { t = Long.parseLong(parts[1]); } catch (Exception e) { continue; }
                if (t < cutoff) continue;
                if (parts[0].equals(nonce)) seen = true;
                if (count < 200) {
                    if (kept.length() > 0) kept.append('\n');
                    kept.append(parts[0]).append(' ').append(t);
                    count++;
                }
            }
        }
        if (!seen) {
            if (kept.length() > 0) kept.append('\n');
            kept.append(nonce).append(' ').append(ts);
        }
        sp.edit().putString("nonce_cache", kept.toString()).apply();
        return !seen;
    }

    // v2.10: jaringan HP Rumah terakhir yang diketahui HP Saya dari
    // balasan perintah (nama + segmen + satu segmen dengan server?),
    // untuk keterangan di pojok atas Riwayat Aktivitas. Kosong =
    // belum pernah ada balasan, tampilkan "belum diketahui".
    public String lastHomeNetSsid() {
        return sp.getString("last_home_net_ssid", "");
    }
    public String lastHomeNetSegment() {
        return sp.getString("last_home_net_segment", "");
    }
    /** "1" satu segmen, "0" beda segmen, "" belum diketahui. */
    public String lastHomeNetSame() {
        return sp.getString("last_home_net_same", "");
    }
    public void saveLastHomeNet(String ssid, String segment, String same) {
        sp.edit()
            .putString("last_home_net_ssid", ssid == null ? "" : ssid)
            .putString("last_home_net_segment",
                    segment == null ? "" : segment)
            .putString("last_home_net_same", same == null ? "" : same)
            .apply();
    }

    public String log() { return sp.getString("log", ""); }
    public void setLog(String log) { sp.edit().putString("log", log).apply(); }

    /** Keadaan terakhir tombol layanan: true bila pengguna terakhir mengaktifkan. */
    public boolean serviceEnabled() { return sp.getBoolean("service_enabled", false); }
    public void setServiceEnabled(boolean enabled) {
        sp.edit().putBoolean("service_enabled", enabled).apply();
    }

    /**
     * Public key yang terakhir berhasil dipasang otomatis ke server
     * (v2.3, untuk tanda "kunci sudah terpasang"). Menyimpan public
     * key-nya, bukan sekadar bendera: bila kunci dibuat ulang, public
     * key berubah dan tanda selesai otomatis hilang.
     */
    public String keyInstalledPub() {
        return sp.getString("key_installed_pub", "");
    }
    public void setKeyInstalledPub(String pub) {
        sp.edit().putString("key_installed_pub", pub == null ? "" : pub).apply();
    }

    /** Panduan pemasangan (wizard) pernah diselesaikan di HP ini. */
    public boolean wizardDone() { return sp.getBoolean("wizard_done", false); }
    public void setWizardDone(boolean done) {
        sp.edit().putBoolean("wizard_done", done).apply();
    }
}
