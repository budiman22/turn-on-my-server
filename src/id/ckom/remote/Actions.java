package id.ckom.remote;

import android.content.Context;
import android.net.Network;
import android.util.Base64;

import com.jcraft.jsch.ChannelExec;
import com.jcraft.jsch.HostKey;
import com.jcraft.jsch.HostKeyRepository;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.KeyPair;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.SocketFactory;
import com.jcraft.jsch.UIKeyboardInteractive;
import com.jcraft.jsch.UserInfo;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/** Aksi lokal di jaringan rumah: Wake-on-LAN, cek status, SSH shutdown, kunci SSH. */
public class Actions {

    public static File privateKeyFile(Context ctx) {
        return new File(ctx.getFilesDir(), "id_rsa_ckom");
    }

    public static File publicKeyFile(Context ctx) {
        return new File(ctx.getFilesDir(), "id_rsa_ckom.pub");
    }

    public static void wakeOnLan(Context ctx, String mac, String broadcast)
            throws Exception {
        wakeOnLan(ctx, mac, broadcast, null);
    }

    /**
     * Kirim magic packet 3 kali ke alamat broadcast dan 255.255.255.255,
     * port 9. Bila network diisi (v2.8, HP Rumah baru menyambung kembali
     * ke WiFi server), soket diikat ke jaringan itu saja.
     */
    public static void wakeOnLan(Context ctx, String mac, String broadcast,
                                 Network network) throws Exception {
        byte[] macBytes = parseMac(ctx, mac);
        byte[] packet = new byte[6 + 16 * 6];
        for (int i = 0; i < 6; i++) packet[i] = (byte) 0xFF;
        for (int i = 0; i < 16; i++) {
            System.arraycopy(macBytes, 0, packet, 6 + i * 6, 6);
        }
        DatagramSocket socket = new DatagramSocket();
        try {
            if (network != null) network.bindSocket(socket);
            socket.setBroadcast(true);
            InetAddress[] targets = new InetAddress[] {
                InetAddress.getByName(broadcast),
                InetAddress.getByName("255.255.255.255")
            };
            for (int n = 0; n < 3; n++) {
                for (InetAddress target : targets) {
                    socket.send(new DatagramPacket(packet, packet.length, target, 9));
                }
                Thread.sleep(150);
            }
        } finally {
            socket.close();
        }
    }

    private static byte[] parseMac(Context ctx, String mac) throws Exception {
        String[] parts = mac.trim().split("[:\\-]");
        if (parts.length != 6) {
            throw new Exception(Strings.of(ctx).errMacFormat(mac));
        }
        byte[] out = new byte[6];
        for (int i = 0; i < 6; i++) {
            out[i] = (byte) Integer.parseInt(parts[i], 16);
        }
        return out;
    }

    /** true bila port SSH server bisa dihubungi dalam 2 detik. */
    public static boolean serverOnline(String ip) {
        return serverOnline(ip, null);
    }

    /** Seperti serverOnline, soket diikat ke jaringan server bila diisi. */
    public static boolean serverOnline(String ip, Network network) {
        Socket s = new Socket();
        try {
            if (network != null) network.bindSocket(s);
            s.connect(new InetSocketAddress(ip, 22), 2000);
            return true;
        } catch (Exception e) {
            return false;
        } finally {
            try { s.close(); } catch (Exception ignored) {}
        }
    }

    /**
     * SSH ke server dan jalankan perintah apa saja; di server, kunci ini
     * dipasang dengan forced command poweroff, jadi perintah apa pun yang
     * dikirim akan mematikan server.
     *
     * Host key server di-pin (TOFU): sidik jari disimpan pada koneksi
     * pertama, koneksi berikutnya ditolak bila sidik jarinya berubah.
     */
    public static void sshShutdown(Context ctx, String ip, String user)
            throws Exception {
        sshShutdown(ctx, ip, user, null);
    }

    /** Seperti sshShutdown, soket SSH diikat ke jaringan server bila diisi. */
    public static void sshShutdown(Context ctx, String ip, String user,
                                   final Network network) throws Exception {
        Strings s = Strings.of(ctx);
        File key = privateKeyFile(ctx);
        if (!key.exists()) {
            throw new Exception(s.errKeyNotCreated);
        }
        final Prefs prefs = new Prefs(ctx);
        final boolean[] hostKeyChanged = new boolean[1];
        JSch jsch = new JSch();
        jsch.addIdentity(key.getAbsolutePath());
        jsch.setHostKeyRepository(pinnedHostKeyRepository(prefs, hostKeyChanged));
        Session session = jsch.getSession(user, ip, 22);
        if (network != null) session.setSocketFactory(boundSocketFactory(network));
        session.setConfig("StrictHostKeyChecking", "yes");
        session.setTimeout(10000);
        try {
            session.connect(10000);
        } catch (Exception e) {
            if (hostKeyChanged[0]) throw new Exception(s.errHostKeyChanged);
            throw e;
        }
        try {
            ChannelExec channel = (ChannelExec) session.openChannel("exec");
            channel.setCommand("poweroff");
            channel.setInputStream(null);
            InputStream in = channel.getInputStream();
            channel.connect(10000);
            // Baca keluaran sebentar; server mungkin mati di tengah jalan.
            byte[] buf = new byte[512];
            long deadline = System.currentTimeMillis() + 8000;
            while (System.currentTimeMillis() < deadline) {
                while (in.available() > 0) {
                    if (in.read(buf) < 0) break;
                }
                if (channel.isClosed()) break;
                Thread.sleep(200);
            }
            channel.disconnect();
        } finally {
            session.disconnect();
        }
    }

    /** Pabrik soket JSch yang mengikat soket ke satu jaringan (v2.8). */
    private static SocketFactory boundSocketFactory(final Network network) {
        return new SocketFactory() {
            @Override public Socket createSocket(String host, int port)
                    throws java.io.IOException {
                Socket s = new Socket();
                network.bindSocket(s);
                s.connect(new InetSocketAddress(host, port), 10000);
                return s;
            }
            @Override public InputStream getInputStream(Socket socket)
                    throws java.io.IOException {
                return socket.getInputStream();
            }
            @Override public OutputStream getOutputStream(Socket socket)
                    throws java.io.IOException {
                return socket.getOutputStream();
            }
        };
    }

    /**
     * Repository host key dengan pinning TOFU: sidik jari disimpan pada
     * koneksi pertama, koneksi berikutnya ditolak bila berubah
     * (hostKeyChanged[0] disetel agar pemanggil bisa memberi pesan jelas).
     */
    private static HostKeyRepository pinnedHostKeyRepository(
            final Prefs prefs, final boolean[] hostKeyChanged) {
        return new HostKeyRepository() {
            @Override
            public int check(String host, byte[] key) {
                String fingerprint = fingerprint(key);
                String pinned = prefs.hostKeyPin();
                if (pinned.isEmpty()) {
                    prefs.setHostKeyPin(fingerprint); // TOFU: pin pertama
                    return OK;
                }
                if (pinned.equals(fingerprint)) return OK;
                hostKeyChanged[0] = true;
                return CHANGED;
            }
            @Override public void add(HostKey hostkey, UserInfo ui) {}
            @Override public void remove(String host, String type) {}
            @Override public void remove(String host, String type, byte[] key) {}
            @Override public String getKnownHostsRepositoryID() { return "pinned"; }
            @Override public HostKey[] getHostKey() { return new HostKey[0]; }
            @Override public HostKey[] getHostKey(String host, String type) {
                return new HostKey[0];
            }
        };
    }

    /** UserInfo sekali pakai untuk auth kata sandi + keyboard-interactive. */
    private static class PasswordUserInfo implements UserInfo, UIKeyboardInteractive {
        private final String password;
        PasswordUserInfo(String password) { this.password = password; }
        @Override public String getPassphrase() { return null; }
        @Override public String getPassword() { return password; }
        @Override public boolean promptPassword(String message) { return true; }
        @Override public boolean promptPassphrase(String message) { return false; }
        @Override public boolean promptYesNo(String message) { return false; }
        @Override public void showMessage(String message) {}
        @Override
        public String[] promptKeyboardInteractive(String destination,
                String name, String instruction, String[] prompt,
                boolean[] echo) {
            String[] answers = new String[prompt.length];
            for (int i = 0; i < prompt.length; i++) answers[i] = password;
            return answers;
        }
    }

    /** Laporan kemajuan pemasangan kunci otomatis, langkah demi langkah. */
    public interface InstallProgress {
        void onStep(String message);
    }

    private static class ExecResult {
        int exitCode;
        String stdout = "";
        String stderr = "";
    }

    /** Jalankan satu perintah SSH, kirim stdin bila ada, tangkap keluarannya. */
    private static ExecResult exec(Session session, String command,
                                   byte[] stdin) throws Exception {
        ChannelExec channel = (ChannelExec) session.openChannel("exec");
        channel.setCommand(command);
        if (stdin != null) {
            channel.setInputStream(new ByteArrayInputStream(stdin));
        } else {
            channel.setInputStream(null);
        }
        ByteArrayOutputStream errBuf = new ByteArrayOutputStream();
        channel.setErrStream(errBuf);
        InputStream in = channel.getInputStream();
        ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
        channel.connect(10000);
        byte[] buf = new byte[1024];
        long deadline = System.currentTimeMillis() + 30000;
        while (System.currentTimeMillis() < deadline) {
            while (in.available() > 0) {
                int n = in.read(buf);
                if (n < 0) break;
                outBuf.write(buf, 0, n);
            }
            if (channel.isClosed()) break;
            Thread.sleep(100);
        }
        // Sisa keluaran setelah channel tertutup.
        while (in.available() > 0) {
            int n = in.read(buf);
            if (n < 0) break;
            outBuf.write(buf, 0, n);
        }
        ExecResult r = new ExecResult();
        r.exitCode = channel.getExitStatus();
        r.stdout = outBuf.toString("UTF-8");
        r.stderr = errBuf.toString("UTF-8");
        channel.disconnect();
        return r;
    }

    /** Sambungkan SSH kata sandi sekali pakai dengan pinning TOFU. */
    private static Session connectWithPassword(Context ctx, String ip,
            String user, char[] password) throws Exception {
        Strings s = Strings.of(ctx);
        if (user == null || !user.trim().matches("[A-Za-z_][A-Za-z0-9_-]*")) {
            throw new Exception(s.errAutoInvalidUser);
        }
        final Prefs prefs = new Prefs(ctx);
        final boolean[] hostKeyChanged = new boolean[1];
        JSch jsch = new JSch();
        jsch.setHostKeyRepository(pinnedHostKeyRepository(prefs, hostKeyChanged));
        Session session = jsch.getSession(user.trim(), ip, 22);
        final String passwordText = new String(password);
        session.setPassword(passwordText);
        // Sebagian sshd memakai keyboard-interactive; jawab dengan
        // kata sandi yang sama (sekali pakai, tidak disimpan).
        session.setUserInfo(new PasswordUserInfo(passwordText));
        session.setConfig("StrictHostKeyChecking", "yes");
        session.setConfig("PreferredAuthentications",
                "password,keyboard-interactive");
        session.setTimeout(10000);
        try {
            session.connect(10000);
        } catch (Exception e) {
            if (hostKeyChanged[0]) throw new Exception(s.errHostKeyChanged);
            String m = String.valueOf(e.getMessage());
            if (m.contains("Auth fail") || m.contains("auth")) {
                throw new Exception(s.errAutoWrongPass);
            }
            throw new Exception(s.errAutoUnreachable);
        }
        return session;
    }

    /**
     * Pasang kunci matikan di dalam sesi SSH yang sudah terhubung:
     * authorized_keys forced-command (idempoten) + sudoers poweroff.
     * Kata sandi hanya dipakai untuk sudo -S lewat stdin.
     */
    private static void installKeyInSession(Context ctx, Session session,
            String user, char[] password, InstallProgress progress)
            throws Exception {
        Strings s = Strings.of(ctx);
        user = user.trim();
        // Kunci aplikasi: buat otomatis bila belum ada.
        String pub = readPublicKey(ctx);
        if (pub == null || !privateKeyFile(ctx).exists()) {
            pub = generateKeyPair(ctx);
        }
        String authLine = "command=\"sudo -n /usr/bin/systemctl poweroff\","
                + "no-port-forwarding,no-X11-forwarding,"
                + "no-agent-forwarding,no-pty " + pub;
        if (authLine.indexOf('\'') >= 0 || authLine.indexOf('\n') >= 0) {
            throw new Exception(s.errAutoInvalidUser);
        }

        // 1) authorized_keys forced-command, idempoten.
        String keyCmd = "umask 077; mkdir -p ~/.ssh && chmod 700 ~/.ssh"
                + " && touch ~/.ssh/authorized_keys"
                + " && chmod 600 ~/.ssh/authorized_keys"
                + " && if grep -qxF '" + authLine
                + "' ~/.ssh/authorized_keys; then echo KEY_EXISTS;"
                + " else printf '%s\\n' '" + authLine
                + "' >> ~/.ssh/authorized_keys && echo KEY_INSTALLED; fi";
        ExecResult keyResult = exec(session, keyCmd, null);
        if (keyResult.exitCode != 0) {
            throw new Exception(s.fail(shortDetail(keyResult)));
        }
        progress.onStep(keyResult.stdout.contains("KEY_EXISTS")
                ? s.autoStepKeyExists : s.autoStepKeyInstalled);

        // 2) sudoers poweroff (root tidak perlu).
        if ("root".equals(user)) {
            progress.onStep(s.autoStepSudoRoot);
        } else {
            String sudoersLine = user
                    + " ALL=(root) NOPASSWD: /usr/bin/systemctl poweroff";
            String inner = "printf \"%s\\n\" \"" + sudoersLine + "\""
                    + " > /etc/sudoers.d/turn-on-my-server"
                    + " && chmod 440 /etc/sudoers.d/turn-on-my-server"
                    + " && visudo -cf /etc/sudoers.d/turn-on-my-server"
                    + " || { rm -f /etc/sudoers.d/turn-on-my-server;"
                    + " exit 1; }";
            // Coba tanpa kata sandi dulu (sudo NOPASSWD), lalu
            // sudo -S dengan kata sandi lewat stdin.
            ExecResult sudoResult = exec(session,
                    "sudo -n sh -c '" + inner + "'", null);
            if (sudoResult.exitCode != 0) {
                byte[] pwStdin = (new String(password) + "\n")
                        .getBytes("UTF-8");
                try {
                    sudoResult = exec(session,
                            "sudo -S -p '' sh -c '" + inner + "'",
                            pwStdin);
                } finally {
                    java.util.Arrays.fill(pwStdin, (byte) 0);
                }
            }
            if (sudoResult.exitCode != 0) {
                String detail = (sudoResult.stderr + " "
                        + sudoResult.stdout).toLowerCase();
                if (detail.contains("not in the sudoers")
                        || detail.contains("a password is required")
                        || detail.contains("incorrect password")
                        || detail.contains("sorry, try again")
                        || detail.contains("sudo:")) {
                    throw new Exception(s.errAutoSudoDenied);
                }
                throw new Exception(s.fail(shortDetail(sudoResult)));
            }
            progress.onStep(s.autoStepSudoInstalled);
        }
    }

    /**
     * Pasang kunci matikan ke server secara otomatis (v2.1): SSH memakai
     * nama user + kata sandi server pengguna (sekali pakai, tidak
     * disimpan, tidak dicatat di log). Host key tetap di-pin TOFU.
     * Kata sandi dibersihkan dari array pemanggil setelah selesai.
     */
    public static void installKeyAutomatically(Context ctx, String ip,
            String user, char[] password, InstallProgress progress)
            throws Exception {
        Strings s = Strings.of(ctx);
        try {
            progress.onStep(s.autoStepConnecting);
            Session session = connectWithPassword(ctx, ip, user, password);
            try {
                progress.onStep(s.autoStepConnected);
                installKeyInSession(ctx, session, user, password, progress);
                progress.onStep(s.autoStepDone);
            } finally {
                session.disconnect();
            }
        } finally {
            if (password != null) java.util.Arrays.fill(password, '\0');
        }
    }

    // ---------- Temukan Server Otomatis (v2.2) ----------

    /** Kandidat server hasil pindai jaringan: IP + hostname bila diketahui. */
    public static class ServerCandidate {
        public final String ip;
        public final String hostname;
        ServerCandidate(String ip, String hostname) {
            this.ip = ip;
            this.hostname = hostname;
        }
    }

    /** Data server yang dibaca dari dalam server lewat SSH. */
    public static class ServerInfo {
        public String hostname = "";
        public String mac = "";
        public String ip = "";
        public String broadcast = "";
    }

    /**
     * Pindai subnet Wi-Fi HP ini mencari perangkat dengan port SSH (22)
     * terbuka. Paralel terbatas (32 utas, timeout 350 ms per alamat)
     * agar cepat dan sopan. Hanya subnet sendiri yang dipindai; bila
     * prefix jaringan lebih besar dari /24, pindai /24 di sekitar IP HP
     * ini saja. Melempar Exception bila HP tidak di jaringan lokal.
     */
    public static List<ServerCandidate> scanForServers(Context ctx)
            throws Exception {
        Strings s = Strings.of(ctx);
        InetAddress own = null;
        short prefix = 24;
        Enumeration<NetworkInterface> ifaces =
                NetworkInterface.getNetworkInterfaces();
        while (ifaces != null && ifaces.hasMoreElements()) {
            NetworkInterface ni = ifaces.nextElement();
            if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;
            for (java.net.InterfaceAddress ia : ni.getInterfaceAddresses()) {
                InetAddress a = ia.getAddress();
                if (a != null && a.isSiteLocalAddress()
                        && a.getAddress().length == 4) {
                    own = a;
                    prefix = ia.getNetworkPrefixLength();
                    // Utamakan Wi-Fi (wlan) bila ada.
                    if (ni.getName().startsWith("wlan")) break;
                }
            }
            if (own != null && ni.getName().startsWith("wlan")) break;
        }
        if (own == null) throw new Exception(s.errFindNoNetwork);

        byte[] ownBytes = own.getAddress();
        int ownInt = ((ownBytes[0] & 0xFF) << 24) | ((ownBytes[1] & 0xFF) << 16)
                | ((ownBytes[2] & 0xFF) << 8) | (ownBytes[3] & 0xFF);
        int scanPrefix = Math.max((int) prefix, 24);
        int mask = scanPrefix == 0 ? 0 : (int) (0xFFFFFFFFL << (32 - scanPrefix));
        int network = ownInt & mask;
        int hostCount = (1 << (32 - scanPrefix)) - 2;

        ExecutorService pool = Executors.newFixedThreadPool(32);
        try {
            List<Future<String>> futures = new ArrayList<Future<String>>();
            for (int i = 1; i <= hostCount; i++) {
                final int target = network + i;
                if (target == ownInt) continue;
                final String ip = ((target >> 24) & 0xFF) + "."
                        + ((target >> 16) & 0xFF) + "."
                        + ((target >> 8) & 0xFF) + "." + (target & 0xFF);
                futures.add(pool.submit(new Callable<String>() {
                    @Override public String call() {
                        Socket sock = new Socket();
                        try {
                            sock.connect(new InetSocketAddress(ip, 22), 350);
                            return ip;
                        } catch (Exception e) {
                            return null;
                        } finally {
                            try { sock.close(); } catch (Exception ignored) {}
                        }
                    }
                }));
            }
            List<String> found = new ArrayList<String>();
            for (Future<String> f : futures) {
                try {
                    String ip = f.get(20, TimeUnit.SECONDS);
                    if (ip != null) found.add(ip);
                } catch (Exception ignored) {}
            }
            Collections.sort(found);

            // Hostname seadanya (reverse lookup), dibatasi waktu.
            List<ServerCandidate> out = new ArrayList<ServerCandidate>();
            for (final String ip : found) {
                String hostname = "";
                Future<String> hf = pool.submit(new Callable<String>() {
                    @Override public String call() {
                        try {
                            String h = InetAddress.getByName(ip)
                                    .getCanonicalHostName();
                            return h == null || h.equals(ip) ? "" : h;
                        } catch (Exception e) {
                            return "";
                        }
                    }
                });
                try {
                    hostname = hf.get(900, TimeUnit.MILLISECONDS);
                } catch (Exception ignored) {
                    hf.cancel(true);
                }
                out.add(new ServerCandidate(ip, hostname));
            }
            return out;
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * Ambil data server otomatis (v2.2): SSH kata sandi sekali pakai
     * (tidak disimpan, pinning TOFU sama), baca dari dalam server MAC
     * kartu jaringan pemilik IP ini, IP + broadcast-nya, dan hostname.
     * Android membatasi aplikasi membaca MAC perangkat lain, jadi MAC
     * memang harus dibaca dari dalam server. Bila installKey true
     * (mode HP Rumah), sekalian pasang kunci matikan dalam sesi yang
     * sama — satu kali masuk kata sandi untuk semuanya.
     */
    public static ServerInfo fetchServerInfo(Context ctx, String ip,
            String user, char[] password, boolean installKey,
            InstallProgress progress) throws Exception {
        Strings s = Strings.of(ctx);
        try {
            if (ip == null || !ip.trim().matches(
                    "\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}")) {
                throw new Exception(s.errAutoUnreachable);
            }
            ip = ip.trim();
            progress.onStep(s.autoStepConnecting);
            Session session = connectWithPassword(ctx, ip, user, password);
            try {
                progress.onStep(s.autoStepConnected);
                progress.onStep(s.findStepFetching);
                // Interface pemilik IP ini; fallback interface default route.
                String script = "IP='" + ip + "'; "
                        + "line=$(ip -o -4 addr show 2>/dev/null | awk -v ip=\"$IP\" "
                        + "'{split($4,a,\"/\"); if (a[1]==ip) {print $2\" \"$4; exit}}'); "
                        + "if [ -z \"$line\" ]; then "
                        + "iface=$(ip route show default 2>/dev/null | awk '{print $5; exit}'); "
                        + "line=$(ip -o -4 addr show dev \"$iface\" 2>/dev/null "
                        + "| awk '{print $2\" \"$4; exit}'); fi; "
                        + "iface=$(echo \"$line\" | awk '{print $1}'); "
                        + "cidr=$(echo \"$line\" | awk '{print $2}'); "
                        + "brd=$(ip -o -4 addr show dev \"$iface\" 2>/dev/null "
                        + "| awk '{for(i=1;i<=NF;i++) if($i==\"brd\") {print $(i+1); exit}}'); "
                        + "echo \"HOSTNAME=$(hostname 2>/dev/null)\"; "
                        + "echo \"IFACE=$iface\"; "
                        + "echo \"CIDR=$cidr\"; "
                        + "echo \"BRD=$brd\"; "
                        + "echo \"MAC=$(cat /sys/class/net/$iface/address 2>/dev/null)\"";
                ExecResult r = exec(session, script, null);
                ServerInfo info = new ServerInfo();
                info.ip = ip;
                String cidr = "";
                for (String ln : r.stdout.split("\n")) {
                    int eq = ln.indexOf('=');
                    if (eq < 0) continue;
                    String k = ln.substring(0, eq).trim();
                    String v = ln.substring(eq + 1).trim();
                    if ("HOSTNAME".equals(k)) info.hostname = v;
                    else if ("MAC".equals(k)) info.mac = v.toUpperCase();
                    else if ("CIDR".equals(k)) cidr = v;
                    else if ("BRD".equals(k)) info.broadcast = v;
                }
                if (info.broadcast.isEmpty() && cidr.contains("/")) {
                    info.broadcast = broadcastFromCidr(cidr);
                }
                if (!info.mac.matches("([0-9A-F]{2}:){5}[0-9A-F]{2}")) {
                    throw new Exception(s.errFindNoData);
                }
                progress.onStep(s.findStepFetched);
                if (installKey) {
                    installKeyInSession(ctx, session, user, password, progress);
                }
                progress.onStep(s.findDone);
                return info;
            } finally {
                session.disconnect();
            }
        } finally {
            if (password != null) java.util.Arrays.fill(password, '\0');
        }
    }

    /** Hitung alamat broadcast dari CIDR, mis. 192.168.1.104/24. */
    private static String broadcastFromCidr(String cidr) {
        try {
            String[] parts = cidr.split("/");
            String[] octets = parts[0].split("\\.");
            int prefix = Integer.parseInt(parts[1]);
            int ip = 0;
            for (String o : octets) ip = (ip << 8) | Integer.parseInt(o);
            int mask = prefix == 0 ? 0 : (int) (0xFFFFFFFFL << (32 - prefix));
            int brd = (ip & mask) | ~mask;
            return ((brd >> 24) & 0xFF) + "." + ((brd >> 16) & 0xFF) + "."
                    + ((brd >> 8) & 0xFF) + "." + (brd & 0xFF);
        } catch (Exception e) {
            return "";
        }
    }

    /** Detail kegagalan singkat dari keluaran perintah (tanpa kata sandi). */
    private static String shortDetail(ExecResult r) {
        String detail = (r.stderr + " " + r.stdout).trim()
                .replaceAll("\\s+", " ");
        if (detail.isEmpty()) detail = "exit " + r.exitCode;
        return detail.length() > 160 ? detail.substring(0, 160) : detail;
    }

    /** Sidik jari host key gaya OpenSSH: SHA256:<base64 tanpa padding>. */
    static String fingerprint(byte[] keyBlob) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String b64 = Base64.encodeToString(md.digest(keyBlob),
                    Base64.NO_WRAP);
            while (b64.endsWith("=")) b64 = b64.substring(0, b64.length() - 1);
            return "SHA256:" + b64;
        } catch (Exception e) {
            return "";
        }
    }

    /** Buat pasangan kunci RSA 2048, simpan di penyimpanan internal, kembalikan public key OpenSSH. */
    public static String generateKeyPair(Context ctx) throws Exception {
        JSch jsch = new JSch();
        KeyPair kp = KeyPair.genKeyPair(jsch, KeyPair.RSA, 2048);
        try {
            FileOutputStream priv = new FileOutputStream(privateKeyFile(ctx));
            kp.writePrivateKey(priv);
            priv.close();

            ByteArrayOutputStream pub = new ByteArrayOutputStream();
            kp.writePublicKey(pub, "turn-on-my-server@home-phone");
            String pubText = pub.toString("UTF-8").trim();
            FileOutputStream pubFile = new FileOutputStream(publicKeyFile(ctx));
            pubFile.write((pubText + "\n").getBytes("UTF-8"));
            pubFile.close();
            return pubText;
        } finally {
            kp.dispose();
        }
    }

    public static String readPublicKey(Context ctx) {
        try {
            File f = publicKeyFile(ctx);
            if (!f.exists()) return null;
            byte[] data = new byte[(int) f.length()];
            java.io.FileInputStream in = new java.io.FileInputStream(f);
            int read = in.read(data);
            in.close();
            if (read <= 0) return null;
            return new String(data, 0, read, "UTF-8").trim();
        } catch (Exception e) {
            return null;
        }
    }
}
