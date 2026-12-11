package id.ckom.remote;

import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Keamanan perintah: tanda tangan HMAC-SHA256 + nonce + cap waktu,
 * kode pasangan, dan pembangkit topik/kata sandi acak per pemasangan.
 *
 * Format pesan di topik ntfy (kata sandi TIDAK pernah dikirim):
 *   TOMS1 CMD <nonce> <epochDetik> <WAKE|SHUTDOWN|STATUS> <hmacHex>
 *   TOMS1 RPL <nonce> <epochDetik> <HASIL...> <hmacHex>
 * HMAC dihitung dengan kata sandi sebagai kunci atas
 * "TOMS1|<CMD/RPL>|<nonce>|<epochDetik>|<payload>".
 * Balasan membawa nonce perintah asalnya, jadi pengirim hanya menerima
 * balasan yang benar-benar menjawab perintahnya.
 */
public class Crypto {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final long MAX_SKEW_SEC = 300; // 5 menit

    public static class Parsed {
        public String type;    // CMD atau RPL
        public String nonce;
        public long ts;
        public String payload; // perintah atau hasil balasan
        public String sig;
    }

    public static class Signed {
        public String message;
        public String nonce;
    }

    /** Topik acak per pemasangan: turnonmyserver-<24 karakter acak>. */
    public static String randomTopic() {
        return "turnonmyserver-" + randomString(
                "abcdefghijklmnopqrstuvwxyz0123456789", 24);
    }

    /** Kata sandi acak kuat 20 karakter (tanpa karakter membingungkan). */
    public static String randomPassword() {
        return randomString(
                "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789", 20);
    }

    private static String randomString(String alphabet, int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(alphabet.charAt(RANDOM.nextInt(alphabet.length())));
        }
        return sb.toString();
    }

    public static String randomNonce() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return toHex(bytes);
    }

    public static Signed signCommand(String pass, String command) {
        return sign(pass, "CMD", randomNonce(), command);
    }

    public static Signed signReply(String pass, String nonce, String result) {
        return sign(pass, "RPL", nonce, result);
    }

    private static Signed sign(String pass, String type, String nonce, String payload) {
        long ts = System.currentTimeMillis() / 1000;
        String sig = hmacHex(pass, "TOMS1|" + type + "|" + nonce + "|" + ts + "|" + payload);
        Signed s = new Signed();
        s.nonce = nonce;
        s.message = "TOMS1 " + type + " " + nonce + " " + ts + " " + payload + " " + sig;
        return s;
    }

    /** Parse pesan; null bila formatnya bukan format bertanda tangan kita. */
    public static Parsed parse(String message) {
        if (message == null) return null;
        String[] parts = message.trim().split(" ");
        // TOMS1, CMD/RPL, nonce, ts, payload(>=1 kata), sig
        if (parts.length < 6) return null;
        if (!"TOMS1".equals(parts[0])) return null;
        if (!"CMD".equals(parts[1]) && !"RPL".equals(parts[1])) return null;
        Parsed p = new Parsed();
        p.type = parts[1];
        p.nonce = parts[2];
        try {
            p.ts = Long.parseLong(parts[3]);
        } catch (NumberFormatException e) {
            return null;
        }
        p.sig = parts[parts.length - 1];
        StringBuilder payload = new StringBuilder();
        for (int i = 4; i < parts.length - 1; i++) {
            if (payload.length() > 0) payload.append(' ');
            payload.append(parts[i]);
        }
        p.payload = payload.toString();
        if (p.nonce.length() < 16 || p.sig.length() != 64) return null;
        return p;
    }

    /**
     * Verifikasi tanda tangan + kesegaran cap waktu (maks beda 5 menit).
     * Perbandingan tanda tangan memakai MessageDigest.isEqual (konstan waktu).
     */
    public static boolean verify(String pass, Parsed p) {
        if (p == null) return false;
        long now = System.currentTimeMillis() / 1000;
        if (Math.abs(now - p.ts) > MAX_SKEW_SEC) return false;
        String expected = hmacHex(pass,
                "TOMS1|" + p.type + "|" + p.nonce + "|" + p.ts + "|" + p.payload);
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                p.sig.toLowerCase().getBytes(StandardCharsets.UTF_8));
    }

    private static String hmacHex(String key, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return toHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static String sha256Hex(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return toHex(md.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }

    // ---------- kode pasangan / kode pengaturan lengkap ----------

    private static final String PAIR_PREFIX = "TOMS-PAIR1.";
    private static final String SETUP_PREFIX = "TOMS2.";

    /**
     * Isi kode pengaturan lengkap (v2.4): satu teks salin-tempel dari
     * HP Rumah ke HP Saya yang membawa topik, kunci rahasia, DAN semua
     * pengaturan server, supaya HP Saya tidak perlu mengetik apa pun.
     * hasServerSettings false untuk kode lama (hanya topik + kunci)
     * atau kode baru yang pengaturan servernya belum lengkap.
     */
    public static class SetupCode {
        public String topic;
        public String pass;
        public String deviceName = "";
        public String mac = "";
        public String serverIp = "";
        public String broadcast = "";
        public String sshUser = "";
        public boolean hasServerSettings = false;
    }

    /**
     * Kode pengaturan lengkap format TOMS2: tujuh baris (topik, kunci
     * rahasia, nama perangkat, MAC, IP server, broadcast, user SSH)
     * plus baris checksum (8 hex pertama SHA-256 isi), dikodekan
     * Base64 URL-safe. Checksum menangkap kesalahan salin/tempel.
     */
    public static String setupCode(String topic, String pass,
                                   String deviceName, String mac,
                                   String serverIp, String broadcast,
                                   String sshUser) {
        String raw = clean(topic) + "\n" + clean(pass) + "\n"
                + clean(deviceName) + "\n" + clean(mac) + "\n"
                + clean(serverIp) + "\n" + clean(broadcast) + "\n"
                + clean(sshUser);
        String payload = raw + "\n" + sha256Hex(raw).substring(0, 8);
        return SETUP_PREFIX + Base64.encodeToString(
                payload.getBytes(StandardCharsets.UTF_8),
                Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
    }

    private static String clean(String v) {
        return v == null ? "" : v.trim().replace('\n', ' ').replace('\r', ' ');
    }

    /**
     * Uraikan kode pengaturan lengkap (TOMS2) atau kode pasangan lama
     * (TOMS-PAIR1, hanya topik + kunci). Null bila tidak valid,
     * termasuk bila checksum tidak cocok (kode rusak/terpotong).
     */
    public static SetupCode parseSetupCode(String code) {
        if (code == null) return null;
        // Chat sering membungkus teks panjang: buang semua spasi/baris.
        code = code.replaceAll("\\s+", "");
        if (code.startsWith(PAIR_PREFIX)) {
            String[] pair = parsePairingCode(code);
            if (pair == null) return null;
            SetupCode sc = new SetupCode();
            sc.topic = pair[0];
            sc.pass = pair[1];
            sc.hasServerSettings = false;
            return sc;
        }
        if (!code.startsWith(SETUP_PREFIX)) return null;
        String b64 = code.substring(SETUP_PREFIX.length());
        byte[] decoded;
        try {
            decoded = Base64.decode(b64, Base64.URL_SAFE);
        } catch (Exception e) {
            return null;
        }
        String[] parts = new String(decoded, StandardCharsets.UTF_8)
                .split("\n", -1);
        if (parts.length != 8) return null;
        StringBuilder raw = new StringBuilder();
        for (int i = 0; i < 7; i++) {
            if (i > 0) raw.append('\n');
            raw.append(parts[i]);
        }
        if (!sha256Hex(raw.toString()).substring(0, 8)
                .equals(parts[7].trim().toLowerCase())) {
            return null; // checksum tidak cocok: kode rusak
        }
        SetupCode sc = new SetupCode();
        sc.topic = parts[0].trim();
        sc.pass = parts[1].trim();
        sc.deviceName = parts[2].trim();
        sc.mac = parts[3].trim();
        sc.serverIp = parts[4].trim();
        sc.broadcast = parts[5].trim();
        sc.sshUser = parts[6].trim();
        if (!validTopic(sc.topic) || !validPass(sc.pass)) return null;
        // Kolom server yang terisi harus berformat benar; kolom kosong
        // berarti HP sumber belum mengaturnya (kode belum lengkap).
        if (sc.deviceName.length() > 64) return null;
        if (!sc.mac.isEmpty() && !validMac(sc.mac)) return null;
        if (!sc.serverIp.isEmpty() && !validIpv4(sc.serverIp)) return null;
        if (!sc.broadcast.isEmpty() && !validIpv4(sc.broadcast)) return null;
        if (!sc.sshUser.isEmpty()
                && !sc.sshUser.matches("[A-Za-z0-9._-]{1,64}")) return null;
        sc.hasServerSettings = !sc.deviceName.isEmpty()
                && validMac(sc.mac) && !isZeroMac(sc.mac)
                && validIpv4(sc.serverIp) && validIpv4(sc.broadcast)
                && !sc.sshUser.isEmpty();
        return sc;
    }

    private static boolean validTopic(String topic) {
        return topic != null && topic.matches("[A-Za-z0-9_-]{8,64}");
    }

    private static boolean validPass(String pass) {
        return pass != null && pass.length() >= 8 && pass.length() <= 128
                && pass.indexOf(' ') < 0 && pass.indexOf('\n') < 0;
    }

    private static boolean validMac(String mac) {
        return mac != null && mac.trim().matches(
                "^([0-9A-Fa-f]{2}[:-]){5}[0-9A-Fa-f]{2}$");
    }

    private static boolean isZeroMac(String mac) {
        return mac != null && mac.replace(":", "").replace("-", "")
                .equals("000000000000");
    }

    private static boolean validIpv4(String ip) {
        if (ip == null) return false;
        String[] parts = ip.trim().split("\\.");
        if (parts.length != 4) return false;
        for (String part : parts) {
            if (part.isEmpty() || part.length() > 3) return false;
            for (int i = 0; i < part.length(); i++) {
                if (!Character.isDigit(part.charAt(i))) return false;
            }
            if (Integer.parseInt(part) > 255) return false;
        }
        return true;
    }

    /** Kode pasangan lama (v1.8-v2.3): hanya topik + kata sandi. */
    public static String pairingCode(String topic, String pass) {
        String raw = topic + "\n" + pass;
        return PAIR_PREFIX + Base64.encodeToString(
                raw.getBytes(StandardCharsets.UTF_8),
                Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
    }

    /**
     * Uraikan kode pasangan lama menjadi {topik, kata sandi}, atau
     * null bila formatnya tidak valid. Tetap diterima di v2.4.
     */
    public static String[] parsePairingCode(String code) {
        if (code == null) return null;
        code = code.replaceAll("\\s+", "");
        if (!code.startsWith(PAIR_PREFIX)) return null;
        String b64 = code.substring(PAIR_PREFIX.length());
        byte[] decoded;
        try {
            decoded = Base64.decode(b64, Base64.URL_SAFE);
        } catch (Exception e) {
            return null;
        }
        String raw = new String(decoded, StandardCharsets.UTF_8);
        String[] parts = raw.split("\n", -1);
        if (parts.length != 2) return null;
        String topic = parts[0].trim();
        String pass = parts[1].trim();
        if (!validTopic(topic) || !validPass(pass)) return null;
        return new String[]{topic, pass};
    }
}
