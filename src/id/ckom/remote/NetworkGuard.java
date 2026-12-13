package id.ckom.remote;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.net.wifi.WifiNetworkSpecifier;
import android.net.wifi.WifiNetworkSuggestion;

import java.util.Collections;
import android.os.Build;

import java.io.UnsupportedEncodingException;
import java.net.Inet4Address;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Penjaga segmen jaringan HP Rumah (v2.8).
 *
 * Masalah nyata: HP Rumah kadang otomatis pindah ke jaringan induk
 * (segmen lain) saat sinyal WiFi server melemah. Broadcast
 * Wake-on-LAN tidak menyeberangi segmen/NAT, jadi perintah gagal
 * berulang tanpa ada orang di rumah.
 *
 * Cara kerja: sebelum perintah dijalankan, periksa apakah HP ini
 * punya alamat IPv4 satu segmen /24 dengan IP server. Bila tidak,
 * minta Android menyambungkan APLIKASI INI ke WiFi server yang
 * sudah diisi pengguna (WifiNetworkSpecifier, Android 10+), lalu
 * ikat hanya soket perintah ke jaringan itu (Network.bindSocket).
 * HP pengguna tidak dipaksa: jaringan lain tidak dilupakan, tidak
 * ada pengaturan yang dikunci, lalu lintas aplikasi lain tidak
 * diubah. Bila WiFi server belum diisi atau tidak terjangkau,
 * lempar WrongNetworkException agar kegagalan dilaporkan jelas ke
 * HP Saya, bukan diam.
 */
public class NetworkGuard {

    /** HP Rumah berada di segmen lain dan tidak bisa kembali. */
    public static class WrongNetworkException extends Exception {
        WrongNetworkException(String msg) { super(msg); }
    }

    /** Pegangan jaringan server; tutup setelah perintah selesai. */
    public static class Handle {
        public final Network network; // null = pakai jaringan bawaan
        private final ConnectivityManager cm;
        private final ConnectivityManager.NetworkCallback callback;

        Handle(Network network, ConnectivityManager cm,
               ConnectivityManager.NetworkCallback callback) {
            this.network = network;
            this.cm = cm;
            this.callback = callback;
        }

        public void close() {
            if (cm != null && callback != null) {
                try { cm.unregisterNetworkCallback(callback); }
                catch (Exception ignored) {}
            }
        }
    }

    private static final Handle DEFAULT = new Handle(null, null, null);

    /**
     * Potret jaringan HP Rumah saat perintah datang (v2.10), untuk
     * keterangan di Riwayat Aktivitas kedua HP. ssid/segment null
     * bila tidak terbaca; sameSegment null bila tidak bisa dinilai
     * (mis. IP server belum diisi) — jangan mengarang.
     */
    public static class Snapshot {
        public final String ssid;
        public final String segment; // mis. "192.168.101.x"
        public final Boolean sameSegment;
        Snapshot(String ssid, String segment, Boolean sameSegment) {
            this.ssid = ssid;
            this.segment = segment;
            this.sameSegment = sameSegment;
        }
    }

    /** Potret jaringan WiFi HP ini sekarang terhadap IP server. */
    public static Snapshot snapshot(Context ctx, String serverIp) {
        String segment = currentSegment(ctx);
        Boolean same = null;
        int[] server = serverIp == null ? null : parseIpv4(serverIp.trim());
        if (segment != null && server != null) {
            String[] p = segment.split("\\.");
            same = Integer.parseInt(p[0]) == server[0]
                    && Integer.parseInt(p[1]) == server[1]
                    && Integer.parseInt(p[2]) == server[2];
        }
        return new Snapshot(currentSsid(ctx), segment, same);
    }

    /** Segmen /24 WiFi aktif HP ini ("a.b.c.x"), null bila bukan WiFi/tidak ada IPv4. */
    public static String currentSegment(Context ctx) {
        try {
            ConnectivityManager cm = (ConnectivityManager)
                    ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return null;
            Network active = cm.getActiveNetwork();
            if (active == null) return null;
            NetworkCapabilities caps = cm.getNetworkCapabilities(active);
            if (caps == null || !caps.hasTransport(
                    NetworkCapabilities.TRANSPORT_WIFI)) {
                return null; // data seluler bukan segmen rumah
            }
            LinkProperties lp = cm.getLinkProperties(active);
            if (lp != null) {
                for (LinkAddress la : lp.getLinkAddresses()) {
                    InetAddress a = la.getAddress();
                    if (a instanceof Inet4Address) {
                        byte[] b = a.getAddress();
                        return (b[0] & 0xFF) + "." + (b[1] & 0xFF) + "."
                                + (b[2] & 0xFF) + ".x";
                    }
                }
            }
        } catch (Exception ignored) {}
        return null;
    }

    /**
     * Info jaringan untuk balasan perintah (v2.10), dikirim sebagai
     * pesan balasan KEDUA bertanda tangan dengan nonce yang sama,
     * sesudah balasan pokok. Balasan pokok tidak berubah sama
     * sekali, jadi HP Saya versi lama tetap membaca hasil pokoknya
     * persis seperti sebelumnya dan mengabaikan pesan kedua ini.
     * Format: NETINFO <ssid|-> <segment|-> <rejoinedSsid|-> <1|0|->
     * (nama di-URL-encode agar spasi aman).
     */
    public static String encodeNetInfo(Snapshot snap, String rejoinedSsid) {
        return "NETINFO " + enc(snap == null ? null : snap.ssid)
                + " " + (snap == null || snap.segment == null
                        ? "-" : snap.segment)
                + " " + enc(rejoinedSsid)
                + " " + (snap == null || snap.sameSegment == null ? "-"
                        : snap.sameSegment ? "1" : "0");
    }

    /** Urai NETINFO; kembalikan {ssid, segment, rejoined, sameFlag} atau null. */
    public static String[] parseNetInfo(String payload) {
        if (payload == null || !payload.startsWith("NETINFO ")) return null;
        String[] p = payload.trim().split(" ");
        if (p.length != 5) return null;
        return new String[]{dec(p[1]), "-".equals(p[2]) ? null : p[2],
                dec(p[3]), p[4]};
    }

    private static String enc(String v) {
        if (v == null || v.trim().isEmpty()) return "-";
        try {
            return URLEncoder.encode(v.trim(), "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return "-";
        }
    }

    private static String dec(String v) {
        if (v == null || "-".equals(v)) return null;
        try {
            String s = URLDecoder.decode(v, "UTF-8").trim();
            return s.isEmpty() || "<unknown ssid>".equals(s) ? null : s;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Pastikan jalur ke segmen server tersedia. Kembalikan Handle
     * (network null bila HP sudah di segmen server). Blokir sampai
     * jaringan server tersambung atau timeout; panggil dari utas
     * latar saja.
     */
    public static Handle acquire(Context ctx, Prefs prefs)
            throws WrongNetworkException {
        String serverIp = prefs.serverIp() == null
                ? "" : prefs.serverIp().trim();
        if (serverIp.isEmpty() || isOnServerSegment(ctx, serverIp)) {
            return DEFAULT;
        }
        String ssid = prefs.wifiSsid() == null ? "" : prefs.wifiSsid().trim();
        if (ssid.isEmpty()) {
            throw new WrongNetworkException(
                    "home phone on another network segment, "
                    + "server Wi-Fi not set");
        }
        if (Build.VERSION.SDK_INT < 29) {
            // WifiNetworkSpecifier baru ada di Android 10. Di bawah
            // itu aplikasi tidak boleh menyambung WiFi sendiri;
            // laporkan jelas, jangan diam.
            throw new WrongNetworkException(
                    "home phone on another network segment, "
                    + "Android below 10 cannot auto-join server Wi-Fi");
        }
        return requestServerNetwork(ctx, ssid, prefs.wifiPass());
    }

    /**
     * Nama WiFi yang sedang tersambung ke HP ini (v2.9), untuk tombol
     * "Pakai Jaringan Saat Ini" — pengguna tidak perlu mengetik SSID.
     * Kembalikan null bila tidak tersambung WiFi atau namanya tidak
     * terbaca (<unknown ssid>, izin ditolak). Kata sandi WiFi tersimpan
     * TIDAK bisa dibaca aplikasi (dikunci Android) dan tidak dicoba.
     */
    public static String currentSsid(Context ctx) {
        try {
            ConnectivityManager cm = (ConnectivityManager)
                    ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) {
                Network active = cm.getActiveNetwork();
                NetworkCapabilities caps = active == null ? null
                        : cm.getNetworkCapabilities(active);
                if (caps == null || !caps.hasTransport(
                        NetworkCapabilities.TRANSPORT_WIFI)) {
                    return null;
                }
                if (Build.VERSION.SDK_INT >= 29
                        && caps.getTransportInfo() instanceof WifiInfo) {
                    String ssid = cleanSsid(
                            ((WifiInfo) caps.getTransportInfo()).getSSID());
                    if (ssid != null) return ssid;
                }
            }
        } catch (Exception ignored) {}
        try {
            WifiManager wm = (WifiManager) ctx.getApplicationContext()
                    .getSystemService(Context.WIFI_SERVICE);
            if (wm == null || !wm.isWifiEnabled()) return null;
            WifiInfo info = wm.getConnectionInfo();
            if (info == null || info.getNetworkId() == -1) return null;
            return cleanSsid(info.getSSID());
        } catch (Exception ignored) {
            return null;
        }
    }

    private static String cleanSsid(String ssid) {
        if (ssid == null) return null;
        ssid = ssid.trim();
        if (ssid.length() >= 2 && ssid.startsWith("\"")
                && ssid.endsWith("\"")) {
            ssid = ssid.substring(1, ssid.length() - 1);
        }
        if (ssid.isEmpty() || "<unknown ssid>".equals(ssid)) return null;
        return ssid;
    }

    /**
     * Uji sambungan WiFi server dari Pengaturan (v2.9): minta Android
     * menyambungkan aplikasi ini ke SSID+kata sandi yang sedang diisi,
     * lalu lepas lagi. Blokir sampai tersambung/timeout; panggil dari
     * utas latar saja. Lempar WrongNetworkException bila gagal.
     */
    public static void testJoin(Context ctx, String ssid, String pass)
            throws WrongNetworkException {
        if (ssid == null || ssid.trim().isEmpty()) {
            throw new WrongNetworkException("server Wi-Fi name is empty");
        }
        if (Build.VERSION.SDK_INT < 29) {
            throw new WrongNetworkException(
                    "Android below 10 cannot auto-join server Wi-Fi");
        }
        Handle h = requestServerNetwork(ctx, ssid.trim(), pass);
        h.close();
    }

    /** true bila HP ini punya alamat IPv4 satu /24 dengan server. */
    static boolean isOnServerSegment(Context ctx, String serverIp) {
        int[] server = parseIpv4(serverIp);
        if (server == null) return true; // tidak bisa dinilai, jangan ganggu
        try {
            ConnectivityManager cm = (ConnectivityManager)
                    ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) {
                for (Network n : cm.getAllNetworks()) {
                    LinkProperties lp = cm.getLinkProperties(n);
                    if (lp == null) continue;
                    for (LinkAddress la : lp.getLinkAddresses()) {
                        InetAddress a = la.getAddress();
                        if (a instanceof Inet4Address
                                && sameSegment(a.getAddress(), server)) {
                            return true;
                        }
                    }
                }
            }
        } catch (Exception ignored) {}
        // Cadangan: antarmuka jaringan langsung.
        try {
            Enumeration<NetworkInterface> ifaces =
                    NetworkInterface.getNetworkInterfaces();
            while (ifaces != null && ifaces.hasMoreElements()) {
                NetworkInterface ni = ifaces.nextElement();
                if (!ni.isUp() || ni.isLoopback()) continue;
                Enumeration<InetAddress> addrs = ni.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress a = addrs.nextElement();
                    if (a instanceof Inet4Address
                            && sameSegment(a.getAddress(), server)) {
                        return true;
                    }
                }
            }
        } catch (Exception ignored) {}
        return false;
    }

    private static boolean sameSegment(byte[] addr, int[] server) {
        return addr != null && addr.length == 4
                && (addr[0] & 0xFF) == server[0]
                && (addr[1] & 0xFF) == server[1]
                && (addr[2] & 0xFF) == server[2];
    }

    private static int[] parseIpv4(String ip) {
        try {
            String[] parts = ip.trim().split("\\.");
            if (parts.length != 4) return null;
            int[] out = new int[4];
            for (int i = 0; i < 4; i++) {
                out[i] = Integer.parseInt(parts[i]);
                if (out[i] < 0 || out[i] > 255) return null;
            }
            return out;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Daftarkan WiFi server sebagai jaringan saran ke sistem
     * (WifiNetworkSuggestion, Android 10+, v2.11). Persetujuan
     * pengguna cukup sekali lewat notifikasi/pengaturan sistem;
     * sesudah disetujui Android sendiri yang menyambungkan HP ke
     * jaringan ini saat terjangkau, tanpa dialog tiap perintah.
     * Sistem yang memutuskan kapan pindah — saran tidak menjamin
     * pindah seketika saat perintah datang, jadi jalur specifier
     * di bawah tetap dipakai saat perintah datang. Kembalikan
     * status WifiManager.STATUS_NETWORK_SUGGESTIONS_*.
     */
    public static int registerSuggestion(Context ctx, String ssid,
            String pass) {
        if (Build.VERSION.SDK_INT < 29 || ssid == null
                || ssid.trim().isEmpty()) {
            return WifiManager.STATUS_NETWORK_SUGGESTIONS_ERROR_ADD_INVALID;
        }
        WifiManager wm = (WifiManager) ctx.getApplicationContext()
                .getSystemService(Context.WIFI_SERVICE);
        if (wm == null) {
            return WifiManager.STATUS_NETWORK_SUGGESTIONS_ERROR_INTERNAL;
        }
        WifiNetworkSuggestion.Builder b =
                new WifiNetworkSuggestion.Builder()
                        .setSsid(ssid.trim())
                        .setIsAppInteractionRequired(false);
        if (pass != null && !pass.isEmpty()) {
            b.setWpa2Passphrase(pass);
        }
        if (Build.VERSION.SDK_INT >= 31) {
            // Prioritas tinggi di antara saran aplikasi ini dan
            // tanpa interaksi pengguna saat menyambung (API 31+).
            b.setPriority(Integer.MAX_VALUE);
            b.setIsUserInteractionRequired(false);
        }
        try {
            return wm.addNetworkSuggestions(
                    Collections.singletonList(b.build()));
        } catch (Exception e) {
            return WifiManager.STATUS_NETWORK_SUGGESTIONS_ERROR_INTERNAL;
        }
    }

    /**
     * Minta Android menyambungkan aplikasi ini ke WiFi server.
     * Android dapat menampilkan dialog persetujuan untuk jaringan
     * ini; bila tidak ada orang yang mengetuk, permintaan gagal
     * dan kegagalan dilaporkan jelas (jalur saran di atas yang
     * menjaga HP tetap di jaringan server tanpa dialog).
     * Timeout 25 detik.
     */
    private static Handle requestServerNetwork(Context ctx, String ssid,
            String pass) throws WrongNetworkException {
        final ConnectivityManager cm = (ConnectivityManager)
                ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) {
            throw new WrongNetworkException("no connectivity service");
        }
        WifiNetworkSpecifier.Builder spec =
                new WifiNetworkSpecifier.Builder().setSsid(ssid);
        if (pass != null && !pass.isEmpty()) {
            spec.setWpa2Passphrase(pass);
        }
        // v2.11: buang NET_CAPABILITY_INTERNET. Builder bawaan
        // mensyaratkannya, padahal jaringan specifier bersifat
        // lokal per-aplikasi dan contoh resmi Android membuang
        // capability itu; tanpa ini Android bisa menolak terus
        // walau nama dan kata sandi WiFi sudah benar.
        NetworkRequest request = new NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .removeCapability(
                        NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .setNetworkSpecifier(spec.build())
                .build();
        final Network[] found = new Network[1];
        final CountDownLatch latch = new CountDownLatch(1);
        ConnectivityManager.NetworkCallback callback =
                new ConnectivityManager.NetworkCallback() {
            @Override public void onAvailable(Network network) {
                found[0] = network;
                latch.countDown();
            }
            @Override public void onUnavailable() {
                latch.countDown();
            }
        };
        try {
            cm.requestNetwork(request, callback, 25000);
            latch.await(26, TimeUnit.SECONDS);
        } catch (Exception e) {
            try { cm.unregisterNetworkCallback(callback); }
            catch (Exception ignored) {}
            throw new WrongNetworkException(
                    "could not join server Wi-Fi: " + e.getClass().getSimpleName());
        }
        if (found[0] == null) {
            try { cm.unregisterNetworkCallback(callback); }
            catch (Exception ignored) {}
            throw new WrongNetworkException(
                    "server Wi-Fi not reachable from home phone");
        }
        // Beri DHCP sesaat menyelesaikan alamat sebelum soket diikat.
        try { Thread.sleep(800); } catch (InterruptedException ignored) {}
        return new Handle(found[0], cm, callback);
    }
}
