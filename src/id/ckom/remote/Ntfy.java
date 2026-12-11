package id.ckom.remote;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import org.json.JSONObject;

/** Klien ntfy.sh sederhana: kirim pesan (POST) dan dengarkan stream JSON. */
public class Ntfy {
    public static final String BASE = "https://ntfy.sh/";

    /** Kirim satu pesan teks ke topik. Melempar Exception bila gagal. */
    public static void post(String topic, String message) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE + topic).openConnection();
        c.setRequestMethod("POST");
        c.setConnectTimeout(15000);
        c.setReadTimeout(15000);
        c.setDoOutput(true);
        byte[] body = message.getBytes(StandardCharsets.UTF_8);
        c.setRequestProperty("Content-Type", "text/plain; charset=utf-8");
        OutputStream os = c.getOutputStream();
        os.write(body);
        os.close();
        int code = c.getResponseCode();
        c.disconnect();
        if (code < 200 || code >= 300) {
            throw new Exception("ntfy menjawab HTTP " + code);
        }
    }

    public interface MessageListener {
        /** Dipanggil untuk setiap pesan; kembalikan false untuk berhenti mendengarkan. */
        boolean onMessage(String id, long time, String message);
        void onConnected();
        /** Dipanggil setiap ada baris masuk (termasuk keepalive). */
        void onActivity();
    }

    /** Batas diam stream sebelum dianggap mati: keepalive ntfy ±45 detik. */
    private static final long SILENCE_LIMIT_MS = 70000;

    /**
     * Dengarkan stream JSON topik sejak waktu {@code sinceEpochSec}.
     * Berhenti bila listener mengembalikan false, koneksi putus, atau
     * {@code deadlineMillis} tercapai (0 = tanpa batas).
     *
     * Pemeriksaan keaktifan: ntfy mengirim event keepalive berkala, jadi
     * koneksi sehat tidak pernah diam lama. Bila tidak ada baris apa pun
     * (termasuk keepalive/open) selama lebih dari 70 detik, koneksi
     * dianggap mati diam-diam (mis. timeout NAT / Wi-Fi tidur / layar
     * HP mati) dan Exception dilempar agar pemanggil reconnect. Untuk
     * penantian berdeadline pendek (<= 70 detik, mis. pengirim menunggu balasan),
     * pemeriksaan diam ini tidak memutus penantian sebelum deadline.
     */
    public static void listen(String topic, long sinceEpochSec, long deadlineMillis,
                              MessageListener listener) throws Exception {
        final long startMillis = System.currentTimeMillis();
        final boolean silenceCheck = deadlineMillis <= 0
                || deadlineMillis - startMillis > SILENCE_LIMIT_MS;
        String url = BASE + topic + "/json?since=" + sinceEpochSec;
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(20000);
        c.setReadTimeout(30000);
        c.setRequestProperty("Accept", "application/x-ndjson");
        int code = c.getResponseCode();
        if (code != 200) {
            c.disconnect();
            throw new Exception("ntfy stream HTTP " + code);
        }
        listener.onConnected();
        listener.onActivity();
        long lastActivityMillis = System.currentTimeMillis();
        BufferedReader br = new BufferedReader(
                new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8));
        try {
            while (true) {
                if (deadlineMillis > 0 && System.currentTimeMillis() > deadlineMillis) return;
                String line;
                try {
                    line = br.readLine();
                } catch (java.net.SocketTimeoutException e) {
                    long now = System.currentTimeMillis();
                    if (deadlineMillis > 0 && now > deadlineMillis) return;
                    if (silenceCheck && now - lastActivityMillis > SILENCE_LIMIT_MS) {
                        throw new Exception(
                                "koneksi diam terlalu lama (>70 detik), dianggap mati");
                    }
                    continue; // masih dalam batas diam, tetap menunggu
                }
                if (line == null) return; // koneksi ditutup server
                lastActivityMillis = System.currentTimeMillis();
                listener.onActivity();
                line = line.trim();
                if (line.isEmpty()) continue;
                try {
                    JSONObject o = new JSONObject(line);
                    if (!"message".equals(o.optString("event"))) continue;
                    String msg = o.optString("message", "");
                    if (!listener.onMessage(o.optString("id", ""), o.optLong("time", 0), msg)) {
                        return;
                    }
                } catch (Exception ignored) {
                    // baris bukan JSON pesan, abaikan
                }
            }
        } finally {
            try { br.close(); } catch (Exception ignored) {}
            c.disconnect();
        }
    }

    /**
     * Ambil pesan tersimpan sejak {@code sinceEpochSec} sekali jalan
     * (poll=1, tidak membuka stream). Dipakai polling cadangan layanan
     * penerima untuk menangkap perintah yang terlewat saat stream mati
     * diam-diam, mis. ketika layar HP admin mati. Mengembalikan jumlah
     * pesan yang diteruskan ke listener.
     */
    public static int poll(String topic, long sinceEpochSec,
                           MessageListener listener) throws Exception {
        String url = BASE + topic + "/json?poll=1&since=" + sinceEpochSec;
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(15000);
        c.setRequestProperty("Accept", "application/x-ndjson");
        int code = c.getResponseCode();
        if (code != 200) {
            c.disconnect();
            throw new Exception("ntfy poll HTTP " + code);
        }
        int count = 0;
        BufferedReader br = new BufferedReader(
                new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8));
        try {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                try {
                    JSONObject o = new JSONObject(line);
                    if (!"message".equals(o.optString("event"))) continue;
                    count++;
                    if (!listener.onMessage(o.optString("id", ""),
                            o.optLong("time", 0), o.optString("message", ""))) {
                        break;
                    }
                } catch (Exception ignored) {
                    // baris bukan JSON pesan, abaikan
                }
            }
        } finally {
            try { br.close(); } catch (Exception ignored) {}
            c.disconnect();
        }
        return count;
    }
}
