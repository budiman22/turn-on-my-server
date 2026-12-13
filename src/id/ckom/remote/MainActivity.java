package id.ckom.remote;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Turn On My Server: kendali jarak jauh server rumah dari HP.
 * Mode "HP Saya" mengirim perintah bertanda tangan HMAC, mode
 * "HP Rumah" menjalankannya di jaringan lokal.
 * v1.8: nama baru, pilihan bahasa Indonesia/English, topik+kata sandi
 * acak per pemasangan dengan kode pasangan (rotasi otomatis untuk
 * pemasangan lama), perintah/balasan bertanda tangan HMAC + nonce +
 * cap waktu, pinning host key SSH (TOFU), teks umum tanpa nama pribadi.
 * v2.0: Panduan Pemasangan (wizard) langkah demi langkah dari awal
 * pasang sampai terkoneksi; muncul otomatis pada pemasangan baru dan
 * bisa dibuka lagi dari Pengaturan. Pemasangan lama yang sudah
 * berpasangan tidak dipaksa mengikuti wizard.
 * v2.2: Temukan Server Otomatis — pindai Wi-Fi mencari port SSH,
 * ambil MAC/IP/broadcast/nama dari dalam server lewat SSH kata sandi
 * sekali pakai (Android membatasi membaca MAC perangkat lain), di
 * HP Rumah sekalian pasang kunci matikan dalam sesi yang sama.
 * v2.3: Langkah 5 wizard disederhanakan jadi sub-langkah bernomor
 * bertanda selesai (1 pasang kunci matikan, 2 mulai layanan; baterai
 * ringkas dengan tanda centang bila sudah tidak dibatasi). Cara
 * manual (kunci publik + dua perintah server) disembunyikan di balik
 * bagian tertutup di wizard, layar utama HP Rumah, dan Pengaturan.
 * v2.4: Kode Pengaturan Lengkap (TOMS2 + checksum) — satu teks
 * salin dari HP Rumah (di akhir wizard / Pengaturan) ditempel di
 * HP Saya mengisi pasangan + nama perangkat/MAC/IP/broadcast/user
 * SSH sekaligus; langkah server HP Saya jadi ringkasan konfirmasi.
 * Kode pasangan lama tetap diterima. Kolom manual tidak lagi terisi
 * nilai contoh palsu: kosong dengan petunjuk contoh yang jelas.
 * v2.6: Riwayat Aktivitas — catatan lokal maks 100 perintah + hasil
 * (terkirim di HP Saya, diterima/ditolak di HP Rumah), tombol Riwayat
 * di kanan kartu perangkat dan di layar utama HP Rumah.
 * v2.7: pewarnaan hasil riwayat mengikuti keadaan akhir server —
 * NYALA hijau, MATI merah, gagal/ditolak/tidak ada balasan oranye,
 * belum terkonfirmasi abu.
 * v2.8: HP Rumah pulang sendiri ke WiFi server bila pindah segmen.
 * v2.9: tombol Pakai Jaringan Saat Ini (SSID terisi otomatis) +
 * Uji Sambungan di pengaturan WiFi server HP Rumah.
 * v2.10: keterangan jaringan HP Rumah di pojok atas Riwayat
 * Aktivitas + baris jaringan per perintah di kedua HP.
 */
public class MainActivity extends Activity {
    // Warna tema gelap gaya Wake On Lan
    private static final int LATAR = 0xFF16181D;
    private static final int KARTU = 0xFF22252C;
    private static final int HIJAU = 0xFF1E9E4A;
    private static final int HIJAU_TERANG = 0xFF3DDC6E;
    private static final int MERAH = 0xFFD32F2F;
    private static final int MERAH_TERANG = 0xFFFF5252;
    private static final int ORANYE = 0xFFEF6C00;
    private static final int ORANYE_TERANG = 0xFFFFA726;
    private static final int ABU = 0xFF616161;
    private static final int ABU_TERANG = 0xFF9AA0AA;
    private static final int BIRU = 0xFF2E6FD8;
    private static final int PUTIH = 0xFFFFFFFF;
    private static final int TEKS = 0xFFF2F2F2;
    private static final int TEKS_REDUP = 0xFF9AA0AA;

    // Keadaan status server (mode HP Saya)
    private static final int ST_BELUM_TAHU = 0;
    private static final int ST_MENGECEK = 1;
    private static final int ST_NYALA = 2;
    private static final int ST_MATI = 3;

    private Prefs prefs;
    private Strings s;
    private View mainView;            // layar utama, dipertahankan saat membuka pengaturan
    private boolean inSettings = false;
    private boolean inHistory = false;
    private TextView statusView;      // teks hasil di bawah tombol
    private TextView logView;
    private TextView pubKeyView;
    private Button serviceButton;
    private volatile boolean sending = false;
    private EditText pendingWifiSsid; // kolom SSID menunggu izin baca nama WiFi (v2.9)
    // Info jaringan HP Rumah dari balasan terakhir (v2.10):
    // {ssid, segment, rejoinedSsid, sameFlag}, null bila belum ada.
    private volatile String[] lastReplyNet;
    private static final int REQ_WIFI_SSID = 42;

    // Komponen kartu perangkat + tombol power mode HP Saya
    private TextView deviceNameView;
    private TextView statusTitle;     // baris status berwarna di kartu
    private TextView statusSubtitle;  // keterangan kecil di kartu
    private TextView deviceIpView;
    private PowerButtonView powerButton;
    private TextView powerHint;
    private Button checkButton;
    private int serverState = ST_BELUM_TAHU;
    private int uiGeneration = 0;

    // Komponen indikator layanan mode HP Rumah
    private View serviceDot;
    private TextView serviceTitle;
    private TextView serviceSubtitle;

    // Keadaan Panduan Pemasangan (wizard v2.0)
    private boolean inWizard = false;
    private boolean wizardFromSettings = false;
    private int wizardStep = 0;
    private String wizardMode = "";
    private boolean wizardPairingDone = false;
    private boolean wizardSetupFromCode = false; // server terisi dari kode
    private boolean wizardEditServer = false;    // ringkasan -> ubah manual
    private boolean wizardTestOk = false;
    private EditText wizEnterPairingField;
    private TextView wizPairingNoteView;
    private EditText wizNameField;
    private EditText wizMacField;
    private EditText wizIpField;
    private EditText wizBroadcastField;
    private EditText wizSshUserField;
    private boolean wizBroadcastTouched = false;
    private boolean wizSettingBroadcast = false;
    private TextView wizPubKeyView;
    private TextView wizCmd1View;
    private TextView wizServiceStatusView;
    private TextView wizTestResultView;

    // Referensi blok pasang kunci + baterai terakhir yang dibangun,
    // untuk menyegarkan tanda selesai tanpa membangun ulang layar.
    private TextView keyStatusView;
    private Button keyInstallButton;
    private TextView batteryStatusView;
    private Button batteryButtonView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Samakan warna status bar + navigation bar dengan latar aplikasi.
        getWindow().setStatusBarColor(LATAR);
        getWindow().setNavigationBarColor(LATAR);
        prefs = new Prefs(this);
        prefs.ensureInitialized();
        s = Strings.of(this);
        requestNotificationPermission();
        showUi();
        if (prefs.rotationNotice()) showRotationDialog();
    }

    /** Pemberitahuan rotasi keamanan: kedua HP harus dipasangkan ulang. */
    private void showRotationDialog() {
        new AlertDialog.Builder(this)
                .setTitle(s.rotationTitle)
                .setMessage(s.rotationMsg)
                .setPositiveButton(s.settingsTitle, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        prefs.clearRotationNotice();
                        openSettings();
                    }
                })
                .setNegativeButton(s.ok, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        prefs.clearRotationNotice();
                    }
                })
                .setCancelable(false)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Prefs.MODE_RUMAH.equals(prefs.mode())) {
            RemoteService.logListener = new RemoteService.LogListener() {
                @Override public void onLog(final String log) {
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (logView != null) logView.setText(log);
                            // v2.10: perintah baru masuk -> segarkan
                            // keterangan jaringan + riwayat bila terbuka.
                            if (inHistory) {
                                setContentView(buildHistoryUi());
                            }
                        }
                    });
                }
            };
            if (logView != null) {
                logView.setText(prefs.log().isEmpty() ? s.logEmpty : prefs.log());
            }
            refreshServiceButton();
        }
        if (inHistory) setContentView(buildHistoryUi());
        refreshKeyInstallBlock();
        refreshBatteryBlock();
        if (inWizard) refreshWizardServiceStatus();
    }

    @Override
    protected void onPause() {
        super.onPause();
        RemoteService.logListener = null;
    }

    @Override
    public void onBackPressed() {
        if (inWizard) {
            wizardBack();
        } else if (inHistory) {
            closeHistory();
        } else if (inSettings) {
            // Kembali tanpa menyimpan: kolom yang diubah dibuang begitu saja.
            closeSettings();
        } else {
            super.onBackPressed();
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    // ---------- WiFi server otomatis (v2.9) ----------

    /**
     * Izin runtime untuk membaca nama WiFi yang sedang tersambung:
     * Android 13+ NEARBY_WIFI_DEVICES, di bawahnya ACCESS_FINE_LOCATION.
     * Hanya untuk membaca nama jaringan, bukan melacak lokasi.
     */
    private String wifiSsidPermission() {
        return Build.VERSION.SDK_INT >= 33
                ? android.Manifest.permission.NEARBY_WIFI_DEVICES
                : android.Manifest.permission.ACCESS_FINE_LOCATION;
    }

    /** Tombol Pakai Jaringan Saat Ini: isi kolom SSID otomatis. */
    private void useCurrentWifi(EditText ssidField) {
        String perm = wifiSsidPermission();
        if (checkSelfPermission(perm) != PackageManager.PERMISSION_GRANTED) {
            pendingWifiSsid = ssidField;
            toast(s.wifiPermissionExplain);
            requestPermissions(new String[]{perm}, REQ_WIFI_SSID);
            return;
        }
        fillCurrentSsid(ssidField);
    }

    private void fillCurrentSsid(EditText ssidField) {
        String ssid = NetworkGuard.currentSsid(this);
        if (ssid == null) {
            toast(s.wifiSsidUnreadable);
            return;
        }
        ssidField.setText(ssid);
        toast(s.wifiSsidFilled(ssid));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
            String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions,
                grantResults);
        if (requestCode != REQ_WIFI_SSID) return;
        EditText field = pendingWifiSsid;
        pendingWifiSsid = null;
        if (field == null) return;
        if (grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            fillCurrentSsid(field);
        } else {
            toast(s.wifiSsidUnreadable);
        }
    }

    /**
     * Tombol Uji Sambungan: coba sambungkan aplikasi ini ke WiFi
     * server yang sedang diisi (nama + kata sandi di kolom, belum
     * perlu disimpan), laporkan berhasil/gagal dengan jelas.
     */
    private void testWifiJoin(final EditText ssidField,
            final EditText passField, final Button button) {
        final String ssid = ssidField.getText().toString().trim();
        if (ssid.isEmpty()) {
            toast(s.wifiTestNeedSsid);
            return;
        }
        final String pass = passField.getText().toString();
        button.setEnabled(false);
        button.setText(s.wifiTesting);
        new Thread(new Runnable() {
            @Override public void run() {
                boolean ok;
                try {
                    NetworkGuard.testJoin(MainActivity.this, ssid, pass);
                    ok = true;
                } catch (Exception e) {
                    ok = false;
                }
                final boolean result = ok;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        button.setEnabled(true);
                        button.setText(s.btnTestWifi);
                        toast(result ? s.wifiTestOk : s.wifiTestFail);
                    }
                });
            }
        }, "turn-on-my-server-wifi-test").start();
    }

    /**
     * Tombol Daftarkan Jaringan Server (v2.11): daftarkan WiFi
     * server sebagai jaringan saran sistem, persetujuan cukup
     * sekali, Android sendiri yang menyambungkan HP kembali
     * tanpa dialog tiap perintah.
     */
    private void registerWifiSuggestion(EditText ssidField,
            EditText passField) {
        String ssid = ssidField.getText().toString().trim();
        if (ssid.isEmpty()) {
            toast(s.wifiTestNeedSsid);
            return;
        }
        int status = NetworkGuard.registerSuggestion(this, ssid,
                passField.getText().toString());
        if (status == android.net.wifi.WifiManager
                .STATUS_NETWORK_SUGGESTIONS_SUCCESS) {
            toast(s.wifiRegisterOk);
        } else if (status == android.net.wifi.WifiManager
                .STATUS_NETWORK_SUGGESTIONS_ERROR_ADD_DUPLICATE) {
            toast(s.wifiRegisterDuplicate);
        } else {
            toast(s.wifiRegisterFail);
        }
    }

    // ---------- UI umum ----------

    private void showUi() {
        s = Strings.of(this);
        uiGeneration++;
        statusView = null; logView = null; pubKeyView = null; serviceButton = null;
        deviceNameView = null;
        statusTitle = null; statusSubtitle = null; deviceIpView = null;
        powerButton = null; powerHint = null; checkButton = null;
        serviceDot = null; serviceTitle = null; serviceSubtitle = null;
        serverState = ST_BELUM_TAHU;
        inSettings = false;
        inHistory = false;
        String mode = prefs.mode();
        if (Prefs.MODE_RUMAH.equals(mode)) mainView = buildRumahUi();
        else if (Prefs.MODE_SAYA.equals(mode)) mainView = buildSayaUi();
        else {
            // Pemasangan baru (belum ada mode tersimpan): langsung
            // Panduan Pemasangan. Pemasangan lama yang sudah berpasangan
            // punya mode tersimpan, jadi tidak pernah dipaksa ke wizard.
            if (!inWizard) initWizardState(false);
            mainView = buildWizardStepUi();
        }
        setContentView(mainView);
    }

    private LinearLayout column() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(LATAR);
        root.setPadding(dp(18), dp(16), dp(18), dp(18));
        return root;
    }

    private ScrollView scroll(View content) {
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(LATAR);
        sv.addView(content);
        return sv;
    }

    /** Scroll yang meregangkan isi setinggi layar (untuk spacer fleksibel). */
    private ScrollView scrollFill(LinearLayout content) {
        content.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(LATAR);
        sv.setFillViewport(true);
        sv.addView(content);
        return sv;
    }

    /** Spacer fleksibel: mengisi sisa ruang vertikal. */
    private View spacer() {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return v;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable roundedBg(int color, int radiusDp) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(radiusDp));
        return bg;
    }

    private TextView title(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(21);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(TEKS);
        t.setPadding(0, 0, 0, dp(10));
        return t;
    }

    private TextView label(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(16);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(TEKS);
        t.setPadding(0, dp(14), 0, dp(4));
        return t;
    }

    private View divider() {
        View v = new View(this);
        v.setBackgroundColor(0xFF33373F);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)));
        lp.setMargins(0, dp(18), 0, dp(2));
        v.setLayoutParams(lp);
        return v;
    }

    /** Tombol besar berwarna dengan sudut membulat. */
    private Button colorButton(String text, int bgColor) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(20);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(PUTIH);
        b.setAllCaps(false);
        b.setBackground(roundedBg(bgColor, 14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(72));
        lp.setMargins(0, dp(6), 0, dp(6));
        b.setLayoutParams(lp);
        return b;
    }

    private void setButtonColor(Button b, int bgColor) {
        if (b != null) b.setBackground(roundedBg(bgColor, 14));
    }

    private Button normalButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setTextColor(TEKS);
        b.setBackground(roundedBg(KARTU, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(4), 0, dp(4));
        b.setLayoutParams(lp);
        return b;
    }

    /**
     * Kartu indikator gelap: titik berwarna + teks besar + keterangan.
     * Mengembalikan kartu; judul/keterangan/titik diisi lewat array keluaran.
     */
    private LinearLayout indicatorCard(TextView[] out, View[] dotOut) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        card.setBackground(roundedBg(KARTU, 14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(4), 0, dp(14));
        card.setLayoutParams(lp);

        View dot = new View(this);
        setDotColor(dot, ABU_TERANG);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        dotLp.setMargins(0, 0, dp(14), 0);
        dot.setLayoutParams(dotLp);
        card.addView(dot);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView big = new TextView(this);
        big.setTextSize(24);
        big.setTypeface(Typeface.DEFAULT_BOLD);
        big.setTextColor(TEKS);
        texts.addView(big);
        TextView small = new TextView(this);
        small.setTextSize(14);
        small.setTextColor(TEKS_REDUP);
        texts.addView(small);
        card.addView(texts);

        out[0] = big;
        out[1] = small;
        if (dotOut != null) dotOut[0] = dot;
        return card;
    }

    private void setDotColor(View dot, int color) {
        if (dot == null) return;
        GradientDrawable oval = new GradientDrawable();
        oval.setShape(GradientDrawable.OVAL);
        oval.setColor(color);
        dot.setBackground(oval);
    }

    /** Baris judul + tombol roda gigi Pengaturan di kanan atas. */
    private LinearLayout headerRow(String titleText) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView t = title(titleText);
        t.setPadding(0, 0, 0, 0);
        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        t.setLayoutParams(tLp);
        row.addView(t);
        Button gear = new Button(this);
        gear.setText("\u2699");
        gear.setAllCaps(false);
        gear.setTextSize(20);
        gear.setTextColor(ABU_TERANG);
        gear.setBackground(roundedBg(KARTU, 12));
        gear.setPadding(0, 0, 0, 0);
        gear.setMinWidth(0);
        gear.setMinimumWidth(0);
        gear.setMinHeight(0);
        gear.setMinimumHeight(0);
        gear.setLayoutParams(new LinearLayout.LayoutParams(dp(42), dp(42)));
        gear.setContentDescription(s.gearDesc);
        gear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openSettings(); }
        });
        row.addView(gear);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.setMargins(0, 0, 0, dp(14));
        row.setLayoutParams(rowLp);
        return row;
    }

    /** Buka layar pengaturan; layar utama dipertahankan apa adanya. */
    private void openSettings() {
        s = Strings.of(this);
        inSettings = true;
        setContentView(buildSettingsScreenUi());
    }

    /** Kembali ke layar utama tanpa membangun ulang (status/log tetap). */
    private void closeSettings() {
        inSettings = false;
        if (mainView != null) setContentView(mainView);
        if (Prefs.MODE_RUMAH.equals(prefs.mode())) {
            if (logView != null) {
                logView.setText(prefs.log().isEmpty() ? s.logEmpty : prefs.log());
            }
            refreshServiceButton();
        }
        if (deviceIpView != null) deviceIpView.setText(serverIpDisplay());
        if (deviceNameView != null) deviceNameView.setText(prefs.deviceName());
    }


    // ---------- Riwayat Aktivitas (v2.6) ----------

    /** Tombol Riwayat kecil untuk sisi kanan kartu perangkat. */
    private Button historyButton() {
        Button b = new Button(this);
        b.setText(s.historyBtn);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(TEKS);
        b.setBackground(roundedBg(LATAR, 12));
        b.setPadding(dp(14), dp(10), dp(14), dp(10));
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(12), 0, 0, 0);
        b.setLayoutParams(lp);
        b.setContentDescription(s.historyDesc);
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openHistory(); }
        });
        return b;
    }

    /** Buka layar Riwayat Aktivitas; layar utama dipertahankan. */
    private void openHistory() {
        s = Strings.of(this);
        inHistory = true;
        setContentView(buildHistoryUi());
    }

    /** Kembali ke layar utama dari Riwayat. */
    private void closeHistory() {
        inHistory = false;
        if (mainView != null) setContentView(mainView);
        if (Prefs.MODE_RUMAH.equals(prefs.mode())) {
            if (logView != null) {
                logView.setText(prefs.log().isEmpty() ? s.logEmpty : prefs.log());
            }
            refreshServiceButton();
        }
    }

    private View buildHistoryUi() {
        LinearLayout root = column();
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        Button back = new Button(this);
        back.setText("\u2190");
        back.setAllCaps(false);
        back.setTextSize(18);
        back.setTextColor(ABU_TERANG);
        back.setBackground(roundedBg(KARTU, 12));
        back.setPadding(0, 0, 0, 0);
        back.setMinWidth(0);
        back.setMinimumWidth(0);
        back.setMinHeight(0);
        back.setMinimumHeight(0);
        back.setLayoutParams(new LinearLayout.LayoutParams(dp(42), dp(42)));
        back.setContentDescription(s.backDesc);
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { closeHistory(); }
        });
        row.addView(back);
        TextView t = title(s.historyTitle);
        t.setPadding(dp(12), 0, 0, 0);
        row.addView(t);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.setMargins(0, 0, 0, dp(6));
        row.setLayoutParams(rowLp);
        root.addView(row);
        root.addView(historyNetHeader());

        TextView hint = new TextView(this);
        hint.setTextColor(TEKS_REDUP);
        hint.setTextSize(13);
        hint.setText(s.historyHint);
        hint.setPadding(0, 0, 0, dp(10));
        root.addView(hint);

        List<ActivityLog.Entry> entries = ActivityLog.list(this);
        if (entries.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setTextColor(TEKS_REDUP);
            empty.setTextSize(15);
            empty.setText(s.historyEmpty);
            empty.setPadding(0, dp(16), 0, 0);
            root.addView(empty);
        } else {
            SimpleDateFormat fmt = new SimpleDateFormat(
                    "d MMM yyyy \u2022 HH:mm",
                    s.en ? Locale.ENGLISH : new Locale("id", "ID"));
            for (ActivityLog.Entry e : entries) {
                root.addView(historyRow(e, fmt));
            }
            Button clear = normalButton(s.btnClearHistory);
            LinearLayout.LayoutParams clearLp =
                    (LinearLayout.LayoutParams) clear.getLayoutParams();
            clearLp.setMargins(0, dp(14), 0, dp(4));
            clear.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle(s.clearHistoryTitle)
                            .setMessage(s.clearHistoryMsg)
                            .setPositiveButton(s.btnClearHistory,
                                    new DialogInterface.OnClickListener() {
                                @Override public void onClick(
                                        DialogInterface d, int w) {
                                    ActivityLog.clear(MainActivity.this);
                                    toast(s.historyCleared);
                                    setContentView(buildHistoryUi());
                                }
                            })
                            .setNegativeButton(s.cancel, null)
                            .show();
                }
            });
            root.addView(clear);
        }
        return scroll(root);
    }

    /**
     * Keterangan jaringan HP Rumah di pojok atas Riwayat (v2.10):
     * nama SSID + segmen, titik hijau bila satu segmen dengan server,
     * oranye bila beda segmen, abu bila belum diketahui/tidak terbaca.
     * Di HP Rumah jaringan HP ini sendiri (langsung); di HP Saya
     * jaringan HP Rumah terakhir yang diketahui dari balasan perintah.
     * Dibangun ulang tiap halaman dibuka dan setelah perintah selesai.
     */
    private View historyNetHeader() {
        String ssid;
        String segment;
        Boolean same;
        boolean lastKnown;
        String text;
        if (Prefs.MODE_RUMAH.equals(prefs.mode())) {
            NetworkGuard.Snapshot snap =
                    NetworkGuard.snapshot(this, prefs.serverIp());
            ssid = snap.ssid;
            segment = snap.segment;
            same = snap.sameSegment;
            lastKnown = false;
            text = ssid == null && segment == null
                    ? s.histNetUnreadable
                    : s.histNetHeader(ssid, segment, same, lastKnown);
        } else {
            ssid = prefs.lastHomeNetSsid();
            segment = prefs.lastHomeNetSegment();
            String flag = prefs.lastHomeNetSame();
            same = "1".equals(flag) ? Boolean.TRUE
                    : "0".equals(flag) ? Boolean.FALSE : null;
            lastKnown = true;
            boolean known = (ssid != null && !ssid.trim().isEmpty())
                    || (segment != null && !segment.trim().isEmpty());
            text = known
                    ? s.histNetHeader(ssid, segment, same, lastKnown)
                    : s.histNetUnknown;
        }
        int color = same == null ? ABU_TERANG
                : same ? HIJAU_TERANG : ORANYE_TERANG;

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(10), dp(14), dp(10));
        card.setBackground(roundedBg(KARTU, 14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(2), 0, dp(10));
        card.setLayoutParams(lp);

        View dot = new View(this);
        dot.setBackground(roundedBg(color, 6));
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(
                dp(12), dp(12));
        dotLp.setMargins(0, 0, dp(10), 0);
        dot.setLayoutParams(dotLp);
        card.addView(dot);

        TextView label = new TextView(this);
        label.setText(text);
        label.setTextSize(13);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setTextColor(color);
        card.addView(label);
        return card;
    }

    /** Satu baris riwayat: waktu, perintah, hasil berwarna. */
    private View historyRow(ActivityLog.Entry e, SimpleDateFormat fmt) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(10), dp(14), dp(10));
        card.setBackground(roundedBg(KARTU, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(3), 0, dp(3));
        card.setLayoutParams(lp);

        TextView when = new TextView(this);
        when.setText(fmt.format(new Date(e.timeMs)));
        when.setTextSize(12);
        when.setTextColor(TEKS_REDUP);
        card.addView(when);

        TextView what = new TextView(this);
        what.setText(s.histCommand(e.command) + " \u2014 "
                + s.histDirection(e.direction));
        what.setTextSize(16);
        what.setTypeface(Typeface.DEFAULT_BOLD);
        what.setTextColor(TEKS);
        what.setPadding(0, dp(2), 0, 0);
        card.addView(what);

        TextView result = new TextView(this);
        result.setText(s.histResult(e.result));
        result.setTextSize(14);
        result.setTextColor(historyResultColor(e.result));
        result.setPadding(0, dp(2), 0, 0);
        card.addView(result);

        // v2.10: jaringan HP Rumah saat perintah datang.
        String netDetail = s.histNetDetail(
                e.netSsid, e.netSegment, e.rejoinedSsid);
        if (netDetail != null) {
            TextView net = new TextView(this);
            net.setText(netDetail);
            net.setTextSize(13);
            net.setTextColor(TEKS_REDUP);
            net.setPadding(0, dp(2), 0, 0);
            card.addView(net);
        }
        return card;
    }

    /**
     * Warna hasil riwayat mengikuti keadaan akhir server (v2.7):
     * hijau = server NYALA (atau paket bangun terkirim di HP Rumah),
     * merah = server MATI (atau perintah matikan dijalankan di HP
     * Rumah), oranye = gagal/ditolak/tidak ada balasan (termasuk
     * balasan yang gagal dikirim), abu = belum terkonfirmasi.
     * Oranye untuk kegagalan supaya tidak tertukar dengan MATI yang
     * berhasil; teksnya tetap menyebut "Gagal"/"Ditolak".
     */
    private int historyResultColor(String result) {
        if (result == null) return ABU_TERANG;
        if (result.contains("FAIL") || "NO_REPLY".equals(result)
                || "REJECTED".equals(result)
                || "UNKNOWN_COMMAND".equals(result)
                || "ERROR".equals(result)) {
            return ORANYE_TERANG;
        }
        if ("STATUS_ON".equals(result) || "WAKE_ON".equals(result)
                || "WAKE_SENT".equals(result)) {
            return HIJAU_TERANG;
        }
        if ("STATUS_OFF".equals(result) || "SHUTDOWN_OFF".equals(result)
                || "SHUTDOWN_SENT".equals(result)) {
            return MERAH_TERANG;
        }
        return ABU_TERANG;
    }

    /** Layar pengaturan tersendiri: semua kolom + Simpan + Ganti Mode. */
    private View buildSettingsScreenUi() {
        LinearLayout root = column();
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        Button back = new Button(this);
        back.setText("\u2190");
        back.setAllCaps(false);
        back.setTextSize(18);
        back.setTextColor(ABU_TERANG);
        back.setBackground(roundedBg(KARTU, 12));
        back.setPadding(0, 0, 0, 0);
        back.setMinWidth(0);
        back.setMinimumWidth(0);
        back.setMinHeight(0);
        back.setMinimumHeight(0);
        back.setLayoutParams(new LinearLayout.LayoutParams(dp(42), dp(42)));
        back.setContentDescription(s.backDesc);
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { closeSettings(); }
        });
        row.addView(back);
        TextView t = title(s.settingsTitle);
        t.setPadding(dp(12), 0, 0, 0);
        row.addView(t);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.setMargins(0, 0, 0, dp(6));
        row.setLayoutParams(rowLp);
        root.addView(row);

        TextView hint = new TextView(this);
        hint.setTextColor(TEKS_REDUP);
        hint.setTextSize(13);
        hint.setText(s.settingsHint);
        root.addView(hint);

        Button wizardBtn = normalButton(s.btnOpenWizard);
        wizardBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openWizard(true); }
        });
        root.addView(wizardBtn);

        root.addView(buildSettingsUi());
        root.addView(divider());
        root.addView(buildSwitchModeButton());
        return scroll(root);
    }

    private View buildModePickerUi() {
        LinearLayout root = column();
        root.addView(title(s.appName));
        TextView info = new TextView(this);
        info.setTextSize(16);
        info.setTextColor(TEKS);
        info.setText(s.modePickerInfo);
        root.addView(info);
        Button saya = colorButton(s.modeSayaBtn, BIRU);
        saya.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.setMode(Prefs.MODE_SAYA);
                showUi();
            }
        });
        root.addView(saya);
        Button rumah = colorButton(s.modeRumahBtn, HIJAU);
        rumah.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.setMode(Prefs.MODE_RUMAH);
                showUi();
            }
        });
        root.addView(rumah);
        return scroll(root);
    }

    // ---------- UI mode HP Saya ----------

    private View buildSayaUi() {
        LinearLayout root = column();
        root.addView(headerRow(s.appName));

        // Kartu perangkat gaya Wake On Lan: teks di kiri, tombol
        // Riwayat di area kanan kartu (v2.6).
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackground(roundedBg(KARTU, 14));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.setMargins(0, 0, 0, dp(8));
        card.setLayoutParams(cardLp);

        LinearLayout cardTexts = new LinearLayout(this);
        cardTexts.setOrientation(LinearLayout.VERTICAL);
        cardTexts.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(cardTexts);

        deviceNameView = new TextView(this);
        deviceNameView.setText(prefs.deviceName());
        deviceNameView.setTextSize(20);
        deviceNameView.setTypeface(Typeface.DEFAULT_BOLD);
        deviceNameView.setLetterSpacing(0.08f);
        deviceNameView.setTextColor(TEKS);
        cardTexts.addView(deviceNameView);

        deviceIpView = new TextView(this);
        deviceIpView.setText(serverIpDisplay());
        deviceIpView.setTextSize(13);
        deviceIpView.setTextColor(TEKS_REDUP);
        deviceIpView.setPadding(0, dp(2), 0, 0);
        cardTexts.addView(deviceIpView);

        statusTitle = new TextView(this);
        statusTitle.setTextSize(14);
        statusTitle.setTypeface(Typeface.DEFAULT_BOLD);
        statusTitle.setPadding(0, dp(10), 0, 0);
        cardTexts.addView(statusTitle);

        statusSubtitle = new TextView(this);
        statusSubtitle.setTextSize(12);
        statusSubtitle.setTextColor(TEKS_REDUP);
        statusSubtitle.setPadding(0, dp(2), 0, 0);
        cardTexts.addView(statusSubtitle);
        card.addView(historyButton());
        root.addView(card);

        // Spacer atas: sisa ruang dibagi rata di atas dan di bawah
        // tombol power, supaya tidak ada celah kosong besar.
        root.addView(spacer());

        // Tombol power lingkaran sangat besar di tengah
        // (~85% lebar layar, maks ~260dp).
        powerButton = new PowerButtonView(this);
        int size = Math.min(dp(260),
                (int) (getResources().getDisplayMetrics().widthPixels * 0.85f));
        LinearLayout.LayoutParams powerLp = new LinearLayout.LayoutParams(size, size);
        powerLp.gravity = Gravity.CENTER_HORIZONTAL;
        powerLp.setMargins(0, dp(6), 0, dp(16));
        powerButton.setLayoutParams(powerLp);
        powerButton.setContentDescription(s.powerDesc);
        powerButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onPowerTapped(); }
        });
        root.addView(powerButton);

        powerHint = new TextView(this);
        powerHint.setTextSize(14);
        powerHint.setTextColor(0xFFC9CED6);
        powerHint.setGravity(Gravity.CENTER);
        root.addView(powerHint);

        // Spacer bawah: pasangan spacer atas, kelompok tombol power
        // berada di tengah sisa ruang; Cek Status di area bawah.
        root.addView(spacer());

        checkButton = colorButton(s.checkStatus, BIRU);
        LinearLayout.LayoutParams checkLp = (LinearLayout.LayoutParams) checkButton.getLayoutParams();
        checkLp.height = dp(54);
        checkLp.setMargins(0, dp(10), 0, 0);
        checkButton.setTextSize(16);
        checkButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { sendCommand("STATUS", true); }
        });
        root.addView(checkButton);

        statusView = new TextView(this);
        statusView.setTextSize(13);
        statusView.setTextColor(TEKS_REDUP);
        statusView.setGravity(Gravity.CENTER);
        statusView.setPadding(dp(8), dp(12), dp(8), 0);
        statusView.setText(s.statusInitial);
        root.addView(statusView);

        applyServerState(ST_BELUM_TAHU, s.checkingServer);

        // Cek status otomatis saat aplikasi dibuka.
        final int gen = uiGeneration;
        root.postDelayed(new Runnable() {
            @Override public void run() {
                if (gen == uiGeneration && !sending) sendCommand("STATUS", false);
            }
        }, 400);
        return scrollFill(root);
    }

    /** Ketuk tombol power: nyalakan bila mati, konfirmasi matikan bila nyala. */
    private void onPowerTapped() {
        if (sending) return;
        if (serverState == ST_NYALA) {
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle(s.shutdownTitle)
                    .setMessage(s.shutdownMsg)
                    .setPositiveButton(s.shutdownYes, new DialogInterface.OnClickListener() {
                        @Override public void onClick(DialogInterface d, int w) {
                            sendCommand("SHUTDOWN", true);
                        }
                    })
                    .setNegativeButton(s.cancel, null)
                    .show();
        } else if (serverState == ST_MATI) {
            sendCommand("WAKE", true);
        } else if (serverState == ST_BELUM_TAHU) {
            sendCommand("STATUS", true);
        }
        // ST_MENGECEK: abaikan, proses sedang berjalan.
    }

    /** Perbarui kartu perangkat + tombol power. Harus di UI thread. */
    private void applyServerState(int state, String subtitle) {
        serverState = state;
        if (statusTitle == null) return;
        int ringColor;
        int brightColor;
        String line;
        String hint;
        switch (state) {
            case ST_NYALA:
                ringColor = HIJAU; brightColor = HIJAU_TERANG;
                line = s.stateOnline;
                hint = s.hintTapOff;
                break;
            case ST_MATI:
                ringColor = MERAH; brightColor = MERAH_TERANG;
                line = s.stateOffline;
                hint = s.hintTapOn;
                break;
            case ST_MENGECEK:
                ringColor = ORANYE; brightColor = ORANYE_TERANG;
                line = s.stateChecking;
                hint = s.hintChecking;
                break;
            default:
                ringColor = ABU; brightColor = ABU_TERANG;
                line = s.stateUnknown;
                hint = s.hintTapCheck;
                break;
        }
        statusTitle.setText(line);
        statusTitle.setTextColor(brightColor);
        statusSubtitle.setText(subtitle != null ? subtitle : "");
        if (powerButton != null) powerButton.setStateColors(ringColor, brightColor);
        if (powerHint != null) powerHint.setText(hint);
    }

    private void setButtonsEnabled(boolean enabled) {
        if (powerButton != null) {
            powerButton.setEnabled(enabled);
            powerButton.setAlpha(enabled ? 1.0f : 0.45f);
        }
        if (checkButton != null) {
            checkButton.setEnabled(enabled);
            checkButton.setAlpha(enabled ? 1.0f : 0.45f);
        }
    }

    /**
     * Tombol power lingkaran gaya Wake On Lan: lingkaran gelap, cincin
     * tebal berwarna status dengan kesan menyala (glow), simbol power
     * digambar dengan Canvas (busur + garis tegak).
     */
    private class PowerButtonView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int ringColor = ABU;
        private int symbolColor = ABU_TERANG;

        PowerButtonView(Context context) {
            super(context);
            setClickable(true);
            setFocusable(true);
        }

        void setStateColors(int ring, int symbol) {
            ringColor = ring;
            symbolColor = symbol;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float r = Math.min(cx, cy);

            // Glow: lingkaran tembus pandang berlapis di belakang cincin
            paint.setStyle(Paint.Style.FILL);
            int[] alphas = {28, 40, 56};
            float[] radii = {r, r * 0.96f, r * 0.92f};
            for (int i = 0; i < alphas.length; i++) {
                paint.setColor((alphas[i] << 24) | (ringColor & 0x00FFFFFF));
                canvas.drawCircle(cx, cy, radii[i], paint);
            }

            // Badan tombol
            paint.setColor(KARTU);
            canvas.drawCircle(cx, cy, r * 0.88f, paint);

            // Cincin tebal berwarna status
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(5));
            paint.setColor(ringColor);
            canvas.drawCircle(cx, cy, r * 0.88f - dp(2), paint);

            // Simbol power: busur terbuka di atas + garis tegak
            float sr = r * 0.42f;
            paint.setStrokeWidth(dp(6));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(symbolColor);
            RectF arc = new RectF(cx - sr, cy - sr + dp(4), cx + sr, cy + sr + dp(4));
            canvas.drawArc(arc, -55f, 290f, false, paint);
            canvas.drawLine(cx, cy - sr - dp(6), cx, cy - dp(2), paint);
        }
    }

    // ---------- UI mode HP Rumah ----------

    private View buildRumahUi() {
        LinearLayout root = column();
        root.addView(headerRow(s.appName + " \u2014 " + s.homePhoneSuffix));

        TextView[] out = new TextView[2];
        View[] dotOut = new View[1];
        root.addView(indicatorCard(out, dotOut));
        serviceTitle = out[0];
        serviceSubtitle = out[1];
        serviceDot = dotOut[0];

        serviceButton = colorButton("", HIJAU);
        serviceButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (RemoteService.running) {
                    prefs.setServiceEnabled(false);
                    stopService(new Intent(MainActivity.this, RemoteService.class));
                } else {
                    prefs.setServiceEnabled(true);
                    startRemoteService();
                }
                // beri waktu status berubah, lalu segarkan indikator
                serviceButton.postDelayed(new Runnable() {
                    @Override public void run() { refreshServiceButton(); }
                }, 600);
            }
        });
        root.addView(serviceButton);
        refreshServiceButton();

        Button historyBtn = normalButton(s.historyBtn);
        historyBtn.setContentDescription(s.historyDesc);
        historyBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openHistory(); }
        });
        root.addView(historyBtn);

        root.addView(batteryBlock(false));

        root.addView(divider());
        root.addView(label(s.sshKeyLabel));
        root.addView(smallText(s.sshKeyInfo));
        root.addView(keyInstallBlock(null, null));
        root.addView(manualKeySection());

        root.addView(divider());
        root.addView(label(s.logLabel));
        logView = new TextView(this);
        logView.setTextSize(13);
        logView.setTextColor(TEKS);
        logView.setText(prefs.log().isEmpty() ? s.logEmpty : prefs.log());
        root.addView(logView);

        return scroll(root);
    }

    private Button buildSwitchModeButton() {
        Button b = normalButton(s.btnSwitchMode);
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.setServiceEnabled(false);
                stopService(new Intent(MainActivity.this, RemoteService.class));
                prefs.setMode("");
                showUi();
            }
        });
        return b;
    }

    /** Teks petunjuk kecil berwarna redup. */
    private TextView smallText(String text) {
        TextView t = new TextView(this);
        t.setTextColor(TEKS_REDUP);
        t.setTextSize(13);
        t.setText(text);
        t.setPadding(0, dp(2), 0, dp(6));
        return t;
    }

    private View buildSettingsUi() {
        final boolean homeMode = Prefs.MODE_RUMAH.equals(prefs.mode());
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);

        // 1) Pilihan bahasa: langsung diterapkan tanpa restart aplikasi.
        box.addView(label(s.labelLanguage));
        LinearLayout langRow = new LinearLayout(this);
        langRow.setOrientation(LinearLayout.HORIZONTAL);
        final Button langId = languageButton("Bahasa Indonesia", !s.en);
        final Button langEn = languageButton("English", s.en);
        langId.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { changeLanguage("id"); }
        });
        langEn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { changeLanguage("en"); }
        });
        langRow.addView(langId);
        langRow.addView(langEn);
        box.addView(langRow);

        TextView note = smallText(s.settingsNote);
        note.setPadding(0, dp(10), 0, 0);
        box.addView(note);

        // 2) Samakan kedua HP. Arah selalu: sumber kode HP Rumah -> HP Saya.
        box.addView(divider());
        box.addView(label(s.labelPairingSection));
        box.addView(smallText(homeMode ? s.pairingStepsHome : s.pairingStepsSaya));

        // Kolom topik/kunci dibuat lebih dulu (di bagian lanjutan) karena
        // tombol Terapkan perlu memperbaruinya; tampilannya ditambah belakangan.
        final LinearLayout advancedBox = new LinearLayout(this);
        advancedBox.setOrientation(LinearLayout.VERTICAL);
        advancedBox.setVisibility(View.GONE);
        final EditText topic = field(advancedBox, s.labelTopic, prefs.topic());
        advancedBox.addView(smallText(s.topicExplain));
        final EditText pass = passwordField(advancedBox, s.labelPass, prefs.pass());
        advancedBox.addView(smallText(s.passExplain));

        // Kolom pengaturan server dibuat lebih dulu (ditampilkan di
        // bagian 3) karena kode pengaturan lengkap dibuat dari nilai
        // kolom saat ini dan menerapkannya mengisi kolom-kolom ini.
        // Belum diatur = kosong + petunjuk contoh, bukan nilai palsu.
        final LinearLayout serverFieldsBox = new LinearLayout(this);
        serverFieldsBox.setOrientation(LinearLayout.VERTICAL);
        final EditText deviceName = field(serverFieldsBox,
                s.labelDeviceName, prefs.deviceName(),
                s.exampleHint("Server"));
        final EditText mac = field(serverFieldsBox, s.labelMac,
                cleanValue(prefs.mac(), Prefs.EXAMPLE_MAC),
                s.exampleHint("AA:BB:CC:DD:EE:FF"));
        final EditText broadcast = field(serverFieldsBox, s.labelBroadcast,
                cleanValue(prefs.broadcast(), Prefs.EXAMPLE_BROADCAST),
                s.exampleHint(Prefs.EXAMPLE_BROADCAST));
        final EditText serverIp = field(serverFieldsBox, s.labelServerIp,
                cleanValue(prefs.serverIp(), Prefs.EXAMPLE_SERVER_IP),
                s.exampleHint("192.168.1.104"));
        final EditText sshUser = field(serverFieldsBox, s.labelSshUser,
                cleanValue(prefs.sshUser(), Prefs.EXAMPLE_SSH_USER),
                s.exampleHint("username"));

        // Blok "salin kode dari HP ini": satu kode membawa pasangan +
        // semua pengaturan server (v2.4).
        final java.util.concurrent.Callable<String> codeFromFields =
                new java.util.concurrent.Callable<String>() {
            @Override public String call() {
                return Crypto.setupCode(
                        topic.getText().toString(),
                        pass.getText().toString(),
                        deviceName.getText().toString(),
                        mac.getText().toString(),
                        serverIp.getText().toString(),
                        broadcast.getText().toString(),
                        sshUser.getText().toString());
            }
        };
        final LinearLayout copyBox = new LinearLayout(this);
        copyBox.setOrientation(LinearLayout.VERTICAL);
        copyBox.addView(label(homeMode
                ? s.labelThisPairingCodeHome : s.labelThisPairingCodeSaya));
        if (!homeMode) copyBox.addView(smallText(s.pairingOwnCodeSayaNote));
        final TextView pairingCodeView = new TextView(this);
        pairingCodeView.setTextSize(12);
        pairingCodeView.setTextColor(TEKS);
        pairingCodeView.setTextIsSelectable(true);
        pairingCodeView.setBackground(roundedBg(KARTU, 10));
        pairingCodeView.setPadding(dp(12), dp(10), dp(12), dp(10));
        try {
            pairingCodeView.setText(codeFromFields.call());
        } catch (Exception ignored) {
        }
        copyBox.addView(pairingCodeView);
        if (homeMode && (mac.getText().toString().trim().isEmpty()
                || serverIp.getText().toString().trim().isEmpty())) {
            copyBox.addView(smallText(s.setupCodeIncompleteNote));
        }
        Button copyPairing = homeMode
                ? colorButton(s.btnCopyPairing, HIJAU)
                : normalButton(s.btnCopyPairing);
        if (homeMode) copyPairing.setTextSize(17);
        copyPairing.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String code;
                try {
                    code = codeFromFields.call();
                } catch (Exception e) {
                    return;
                }
                pairingCodeView.setText(code);
                copyToClipboard("complete setup code", code);
                toast(s.pairingCopied);
            }
        });
        copyBox.addView(copyPairing);

        // Blok "tempel kode dari HP lain".
        final LinearLayout enterBox = new LinearLayout(this);
        enterBox.setOrientation(LinearLayout.VERTICAL);
        final EditText enterPairing = field(enterBox, s.labelEnterPairing, "");
        Button applyPairing = homeMode
                ? normalButton(s.btnApplyPairing)
                : colorButton(s.btnApplyPairing, HIJAU);
        if (!homeMode) applyPairing.setTextSize(17);
        applyPairing.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Crypto.SetupCode sc = Crypto.parseSetupCode(
                        enterPairing.getText().toString());
                if (sc == null) {
                    toast(s.pairingInvalid);
                    return;
                }
                boolean full = prefs.applySetupCode(sc);
                topic.setText(sc.topic);
                pass.setText(sc.pass);
                if (full) {
                    deviceName.setText(sc.deviceName);
                    mac.setText(sc.mac);
                    broadcast.setText(sc.broadcast);
                    serverIp.setText(sc.serverIp);
                    sshUser.setText(sc.sshUser);
                    if (deviceNameView != null) {
                        deviceNameView.setText(sc.deviceName);
                    }
                    if (deviceIpView != null) {
                        deviceIpView.setText(sc.serverIp);
                    }
                }
                try {
                    pairingCodeView.setText(codeFromFields.call());
                } catch (Exception ignored) {
                }
                enterPairing.setText("");
                toast(full ? s.setupAppliedFull : s.pairingApplied);
                restartServiceIfRunning();
            }
        });
        enterBox.addView(applyPairing);

        if (homeMode) {
            // HP Rumah = sumber: salin kode yang ditonjolkan; kolom tempel
            // disembunyikan di balik tombol pindah pasangan.
            box.addView(copyBox);
            final LinearLayout moveBox = new LinearLayout(this);
            moveBox.setOrientation(LinearLayout.VERTICAL);
            moveBox.setVisibility(View.GONE);
            moveBox.addView(smallText(s.movePairingNote));
            moveBox.addView(enterBox);
            final Button moveBtn = normalButton("\u25b8 " + s.btnMovePairing);
            moveBtn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    boolean show = moveBox.getVisibility() != View.VISIBLE;
                    moveBox.setVisibility(show ? View.VISIBLE : View.GONE);
                    moveBtn.setText((show ? "\u25be " : "\u25b8 ") + s.btnMovePairing);
                }
            });
            box.addView(moveBtn);
            box.addView(moveBox);
        } else {
            // HP Saya = tujuan: tempel kode dari HP Rumah yang ditonjolkan;
            // kode milik sendiri tetap bisa disalin sebagai cadangan.
            box.addView(enterBox);
            box.addView(copyBox);
        }

        // 3) Pengaturan server. Cara utama: Temukan Server Otomatis
        // (pindai Wi-Fi + ambil MAC/IP/broadcast lewat SSH sekali kata
        // sandi); kolom manual tetap tersedia sebagai alternatif.
        box.addView(divider());
        box.addView(label(s.labelServerSection));
        box.addView(smallText(s.findInfo));
        Button findServer = colorButton(s.btnFindServer, HIJAU);
        findServer.setTextSize(17);
        findServer.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                showFindServerDialog(homeMode,
                        serverIp.getText().toString().trim(),
                        sshUser.getText().toString().trim(),
                        new FindApply() {
                    @Override public void apply(Actions.ServerInfo info,
                                                String user) {
                        if (!info.hostname.isEmpty()) {
                            deviceName.setText(info.hostname);
                        }
                        mac.setText(info.mac);
                        serverIp.setText(info.ip);
                        if (!info.broadcast.isEmpty()) {
                            broadcast.setText(info.broadcast);
                        }
                        sshUser.setText(user);
                        toast(s.findFilled);
                    }
                });
            }
        });
        box.addView(findServer);
        box.addView(smallText(s.manualServerLabel));
        box.addView(serverFieldsBox);

        // v2.8: WiFi server HP Rumah. Bila HP ini pindah ke jaringan
        // lain, aplikasi menyambung kembali ke WiFi ini sendiri saat
        // perintah datang. Hanya di HP Rumah; tersimpan di HP ini saja.
        final EditText wifiSsid;
        final EditText wifiPass;
        if (homeMode) {
            box.addView(divider());
            box.addView(label(s.labelWifiSection));
            box.addView(smallText(s.wifiExplain));
            // v2.9: jalan utama otomatis — satu ketukan mengisi nama
            // WiFi yang sedang tersambung; kolom manual di bawahnya
            // tetap ada sebagai cadangan.
            final EditText ssidField = field(box, s.labelWifiSsid,
                    prefs.wifiSsid(), s.exampleHint("NamaWiFiRumah"));
            wifiSsid = ssidField;
            Button useCurrent = colorButton(s.btnUseCurrentWifi, HIJAU);
            useCurrent.setTextSize(17);
            useCurrent.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    useCurrentWifi(ssidField);
                }
            });
            box.addView(useCurrent);
            box.addView(smallText(s.wifiCurrentHint));
            final EditText passField = passwordField(box, s.labelWifiPass,
                    prefs.wifiPass());
            wifiPass = passField;
            final Button testWifi = normalButton(s.btnTestWifi);
            testWifi.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    testWifiJoin(ssidField, passField, testWifi);
                }
            });
            box.addView(testWifi);
            // v2.11: daftarkan sebagai jaringan saran sistem agar
            // persetujuan cukup sekali, tanpa dialog tiap perintah.
            final Button registerWifi = normalButton(s.btnRegisterWifi);
            registerWifi.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    registerWifiSuggestion(ssidField, passField);
                }
            });
            box.addView(registerWifi);
            box.addView(smallText(s.wifiRegisterHint));
        } else {
            wifiSsid = null;
            wifiPass = null;
        }

        // Pin host key SSH (TOFU) + reset: tetap terlihat, mudah ditemukan.
        box.addView(label(s.labelHostKeyPin));
        final TextView pinView = new TextView(this);
        pinView.setTextSize(12);
        pinView.setTextColor(TEKS_REDUP);
        pinView.setTextIsSelectable(true);
        pinView.setText(prefs.hostKeyPin().isEmpty()
                ? s.hostKeyNone : prefs.hostKeyPin());
        box.addView(pinView);
        Button resetPin = normalButton(s.btnResetPin);
        resetPin.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle(s.pinResetTitle)
                        .setMessage(s.pinResetMsg)
                        .setPositiveButton(s.btnResetPin,
                                new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface d, int w) {
                                prefs.clearHostKeyPin();
                                pinView.setText(s.hostKeyNone);
                                toast(s.pinResetDone);
                            }
                        })
                        .setNegativeButton(s.cancel, null)
                        .show();
            }
        });
        box.addView(resetPin);

        // Pasang kunci matikan (mode HP Rumah): tombol otomatis
        // menonjol (memakai IP + user yang sedang terisi di kolom di
        // atas, tanpa perlu Simpan dulu), cara manual tertutup.
        if (homeMode) {
            box.addView(label(s.sshKeyLabel));
            box.addView(keyInstallBlock(serverIp, sshUser));
            box.addView(manualKeySection());
        }

        // 4) Pengaturan lanjutan: tertutup secara bawaan.
        box.addView(divider());
        final Button advancedBtn = normalButton("\u25b8 " + s.labelAdvanced);
        advancedBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                boolean show = advancedBox.getVisibility() != View.VISIBLE;
                advancedBox.setVisibility(show ? View.VISIBLE : View.GONE);
                advancedBtn.setText((show ? "\u25be " : "\u25b8 ") + s.labelAdvanced);
            }
        });
        box.addView(advancedBtn);
        advancedBox.addView(smallText(s.advancedHint), 0);
        box.addView(advancedBox);

        Button save = normalButton(s.btnSave);
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.saveSettings(deviceName.getText().toString(),
                        topic.getText().toString(), pass.getText().toString(),
                        mac.getText().toString(), broadcast.getText().toString(),
                        serverIp.getText().toString(), sshUser.getText().toString());
                if (wifiSsid != null) {
                    prefs.saveWifi(wifiSsid.getText().toString(),
                            wifiPass.getText().toString());
                    // v2.11: sekalian daftarkan jaringan saran sistem
                    // (diam bila kosong/duplikat; tombol khusus di
                    // atas melaporkan hasilnya dengan jelas).
                    if (!wifiSsid.getText().toString().trim().isEmpty()) {
                        NetworkGuard.registerSuggestion(
                                MainActivity.this,
                                wifiSsid.getText().toString(),
                                wifiPass.getText().toString());
                    }
                }
                if (deviceIpView != null) deviceIpView.setText(serverIpDisplay());
                if (deviceNameView != null) deviceNameView.setText(prefs.deviceName());
                toast(s.settingsSaved);
                restartServiceIfRunning();
                closeSettings();
            }
        });
        box.addView(save);
        return box;
    }

    private Button languageButton(String text, boolean selected) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        b.setTextColor(selected ? PUTIH : TEKS);
        b.setBackground(roundedBg(selected ? BIRU : KARTU, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(3), dp(4), dp(3), dp(4));
        b.setLayoutParams(lp);
        return b;
    }

    /** Ganti bahasa dan langsung terapkan: bangun ulang UI + kembali ke pengaturan. */
    private void changeLanguage(String lang) {
        if (lang.equals(prefs.language())) return;
        prefs.setLanguage(lang);
        showUi();
        openSettings();
    }

    private void restartServiceIfRunning() {
        if (RemoteService.running) {
            prefs.setServiceEnabled(true);
            stopService(new Intent(MainActivity.this, RemoteService.class));
            startRemoteService();
            toast(s.serviceRestarted);
        }
    }

    /**
     * Nilai untuk ditampilkan di kolom manual: kosong bila belum
     * diatur atau masih nilai contoh lama, supaya tidak terlihat
     * seolah sudah terisi.
     */
    private String cleanValue(String value, String example) {
        if (value == null || value.trim().isEmpty()
                || example.equals(value.trim())) return "";
        return value;
    }

    private String serverIpDisplay() {
        String ip = cleanValue(prefs.serverIp(), Prefs.EXAMPLE_SERVER_IP);
        return ip.isEmpty() ? s.serverIpNotSet : ip;
    }

    /** Kode pengaturan lengkap dari pengaturan tersimpan saat ini. */
    private String currentSetupCode() {
        return Crypto.setupCode(prefs.topic(), prefs.pass(),
                prefs.deviceName(),
                cleanValue(prefs.mac(), Prefs.EXAMPLE_MAC),
                cleanValue(prefs.serverIp(), Prefs.EXAMPLE_SERVER_IP),
                cleanValue(prefs.broadcast(), Prefs.EXAMPLE_BROADCAST),
                cleanValue(prefs.sshUser(), Prefs.EXAMPLE_SSH_USER));
    }

    private EditText field(LinearLayout parent, String labelText, String value) {
        return field(parent, labelText, value, null);
    }

    private EditText field(LinearLayout parent, String labelText,
                           String value, String hint) {
        parent.addView(label(labelText));
        EditText e = new EditText(this);
        e.setText(value);
        if (hint != null) {
            e.setHint(hint);
            e.setHintTextColor(TEKS_REDUP);
        }
        e.setTextColor(TEKS);
        e.setBackground(roundedBg(KARTU, 10));
        e.setPadding(dp(12), dp(10), dp(12), dp(10));
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        parent.addView(e);
        return e;
    }

    /** Kolom kata sandi tersamar (titik-titik). */
    private EditText passwordField(LinearLayout parent, String labelText, String value) {
        EditText e = field(parent, labelText, value);
        e.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_PASSWORD
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        return e;
    }

    private void refreshServiceButton() {
        boolean running = RemoteService.running;
        if (serviceTitle != null) {
            setDotColor(serviceDot, running ? HIJAU_TERANG : MERAH_TERANG);
            serviceTitle.setText(running ? s.serviceActive : s.serviceStopped);
            serviceTitle.setTextColor(running ? HIJAU_TERANG : MERAH_TERANG);
            serviceSubtitle.setText(running ? s.serviceReadySub : s.serviceStoppedSub);
        }
        if (serviceButton != null) {
            serviceButton.setText(running ? s.btnStopService : s.btnStartService);
            setButtonColor(serviceButton, running ? ABU : HIJAU);
        }
    }

    private void startRemoteService() {
        Intent i = new Intent(this, RemoteService.class);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i);
        else startService(i);
    }

    private void requestBatteryExemption() {
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        if (pm.isIgnoringBatteryOptimizations(getPackageName())) {
            toast(s.batteryAlready);
            return;
        }
        try {
            Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            i.setData(Uri.parse("package:" + getPackageName()));
            startActivity(i);
        } catch (Exception e) {
            try {
                startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
            } catch (Exception ignored) {
                toast(s.batteryManual);
            }
        }
    }

    private void confirmGenerateKey() {
        if (Actions.privateKeyFile(this).exists()) {
            new AlertDialog.Builder(this)
                    .setTitle(s.genKeyTitle)
                    .setMessage(s.genKeyMsg)
                    .setPositiveButton(s.genKeyYes, new DialogInterface.OnClickListener() {
                        @Override public void onClick(DialogInterface d, int w) { generateKey(); }
                    })
                    .setNegativeButton(s.cancel, null)
                    .show();
        } else {
            generateKey();
        }
    }

    private void generateKey() {
        toast(s.makingKey);
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    final String pub = Actions.generateKeyPair(MainActivity.this);
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (pubKeyView != null) pubKeyView.setText(pub);
                            if (inWizard) refreshWizardKeyViews();
                            toast(s.keyDone);
                        }
                    });
                } catch (final Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            toast(s.keyFail(e.getMessage()));
                        }
                    });
                }
            }
        }).start();
    }

    // ---------- Pasang kunci otomatis (v2.1) ----------

    /**
     * Dialog Pasang Kunci Otomatis: keterangan + peringatan, kolom user
     * dan kata sandi server (tersamar, sekali pakai, tidak disimpan),
     * lalu laporan langkah demi langkah. Cara manual tetap tersedia.
     */
    private void showAutoInstallDialog(final String ip, String user) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(8), dp(20), dp(4));

        TextView warn = new TextView(this);
        warn.setText(s.autoInstallWarn);
        warn.setTextColor(TEKS);
        warn.setTextSize(14);
        box.addView(warn);

        final EditText userField = field(box, s.labelSshUser,
                cleanValue(user != null && !user.isEmpty()
                        ? user : prefs.sshUser(), Prefs.EXAMPLE_SSH_USER),
                s.exampleHint("username"));
        final EditText passField = passwordField(box, s.autoInstallPassLabel, "");

        final TextView progressView = new TextView(this);
        progressView.setTextColor(TEKS);
        progressView.setTextSize(14);
        progressView.setPadding(0, dp(10), 0, dp(4));
        progressView.setVisibility(View.GONE);
        box.addView(progressView);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(box);

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(s.autoInstallTitle)
                .setView(scroll)
                .setPositiveButton(s.autoInstallNow, null)
                .setNegativeButton(s.cancel, null)
                .create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override public void onShow(DialogInterface d) {
                final Button installBtn =
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE);
                final Button cancelBtn =
                        dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
                installBtn.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        final String enteredUser =
                                userField.getText().toString().trim();
                        final char[] password =
                                passField.getText().toString().toCharArray();
                        passField.setText("");
                        if (password.length == 0) {
                            toast(s.errAutoEmptyPass);
                            return;
                        }
                        installBtn.setEnabled(false);
                        cancelBtn.setEnabled(false);
                        userField.setEnabled(false);
                        passField.setEnabled(false);
                        dialog.setCancelable(false);
                        progressView.setVisibility(View.VISIBLE);
                        progressView.setText("");
                        new Thread(new Runnable() {
                            @Override public void run() {
                                String error = null;
                                try {
                                    Actions.installKeyAutomatically(
                                            MainActivity.this, ip, enteredUser,
                                            password,
                                            new Actions.InstallProgress() {
                                        @Override
                                        public void onStep(final String msg) {
                                            runOnUiThread(new Runnable() {
                                                @Override public void run() {
                                                    String cur = progressView
                                                            .getText().toString();
                                                    progressView.setText(
                                                            (cur.isEmpty() ? ""
                                                                    : cur + "\n")
                                                            + "\u2022 " + msg);
                                                }
                                            });
                                        }
                                    });
                                } catch (Exception e) {
                                    error = e.getMessage();
                                } finally {
                                    java.util.Arrays.fill(password, '\0');
                                }
                                final String err = error;
                                runOnUiThread(new Runnable() {
                                    @Override public void run() {
                                        String cur = progressView.getText()
                                                .toString();
                                        if (err != null) {
                                            progressView.setText(
                                                    (cur.isEmpty() ? ""
                                                            : cur + "\n")
                                                    + s.fail(err));
                                        }
                                        // Catat keberhasilan + segarkan
                                        // tanda "kunci sudah terpasang".
                                        if (err == null) {
                                            prefs.setKeyInstalledPub(
                                                    Actions.readPublicKey(
                                                            MainActivity.this));
                                            refreshKeyInstallBlock();
                                        }
                                        // Segarkan tampilan kunci publik.
                                        String pub = Actions.readPublicKey(
                                                MainActivity.this);
                                        if (pubKeyView != null && pub != null) {
                                            pubKeyView.setText(pub);
                                        }
                                        if (inWizard) refreshWizardKeyViews();
                                        installBtn.setText(s.autoInstallClose);
                                        installBtn.setEnabled(true);
                                        installBtn.setOnClickListener(
                                                new View.OnClickListener() {
                                            @Override
                                            public void onClick(View v) {
                                                dialog.dismiss();
                                            }
                                        });
                                        cancelBtn.setVisibility(View.GONE);
                                        dialog.setCancelable(true);
                                    }
                                });
                            }
                        }).start();
                    }
                });
            }
        });
        dialog.show();
    }

    // ---------- Temukan Server Otomatis (v2.2) ----------

    /** Penerima hasil ambil data server: mengisi kolom-kolom pemanggil. */
    private interface FindApply {
        void apply(Actions.ServerInfo info, String user);
    }

    /**
     * Temukan Server Otomatis: pindai Wi-Fi rumah mencari port SSH
     * terbuka, pengguna memilih servernya (atau ketik IP manual),
     * lalu ambil MAC/IP/broadcast/nama dari dalam server lewat SSH
     * kata sandi sekali pakai. Di mode HP Rumah sekalian ditawarkan
     * pasang kunci matikan dalam sesi yang sama.
     */
    private void showFindServerDialog(final boolean homeMode,
            final String currentIp, final String currentUser,
            final FindApply apply) {
        TextView scanning = new TextView(this);
        scanning.setText(s.findScanning);
        scanning.setTextColor(TEKS);
        scanning.setTextSize(15);
        scanning.setPadding(dp(20), dp(16), dp(20), dp(16));
        final AlertDialog scanDialog = new AlertDialog.Builder(this)
                .setTitle(s.btnFindServer)
                .setView(scanning)
                .setNegativeButton(s.cancel, null)
                .create();
        scanDialog.show();
        new Thread(new Runnable() {
            @Override public void run() {
                java.util.List<Actions.ServerCandidate> found = null;
                String error = null;
                try {
                    found = Actions.scanForServers(MainActivity.this);
                } catch (Exception e) {
                    error = e.getMessage();
                }
                final java.util.List<Actions.ServerCandidate> result = found;
                final String err = error;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (!scanDialog.isShowing()) return; // dibatalkan
                        scanDialog.dismiss();
                        if (err != null) {
                            showFindPickDialog(homeMode, currentIp,
                                    currentUser, apply, null, err);
                        } else {
                            showFindPickDialog(homeMode, currentIp,
                                    currentUser, apply, result, null);
                        }
                    }
                });
            }
        }).start();
    }

    /** Daftar kandidat server hasil pindai + pilihan IP manual. */
    private void showFindPickDialog(final boolean homeMode,
            final String currentIp, final String currentUser,
            final FindApply apply,
            java.util.List<Actions.ServerCandidate> found, String error) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(8), dp(20), dp(4));
        TextView info = new TextView(this);
        info.setTextColor(TEKS);
        info.setTextSize(14);
        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(s.findPickTitle)
                .setView(new ScrollView(this) {{ addView(box); }})
                .setNegativeButton(s.cancel, null)
                .create();
        if (error != null) {
            info.setText(error);
            box.addView(info);
        } else if (found == null || found.isEmpty()) {
            info.setText(s.findNone);
            box.addView(info);
        } else {
            info.setText(s.findPickInfo);
            box.addView(info);
            for (final Actions.ServerCandidate c : found) {
                Button b = colorButton(
                        s.findCandidate(c.ip, c.hostname), BIRU);
                b.setTextSize(16);
                b.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        dialog.dismiss();
                        showFetchServerDialog(homeMode, c.ip,
                                currentUser, apply);
                    }
                });
                box.addView(b);
            }
        }
        Button manual = normalButton(s.findManualIp);
        manual.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
                showFetchServerDialog(homeMode, currentIp,
                        currentUser, apply);
            }
        });
        box.addView(manual);
        dialog.show();
    }

    /**
     * Dialog ambil data server: keterangan + peringatan kata sandi
     * sekali pakai (gaya Pasang Kunci Otomatis), kolom IP/user/kata
     * sandi, pilihan sekalian pasang kunci (HP Rumah), laporan
     * langkah demi langkah. Hasilnya mengisi kolom pemanggil.
     */
    private void showFetchServerDialog(final boolean homeMode, String ip,
            String user, final FindApply apply) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(8), dp(20), dp(4));

        TextView warn = new TextView(this);
        warn.setText(s.findWarn);
        warn.setTextColor(TEKS);
        warn.setTextSize(14);
        box.addView(warn);

        final EditText ipField = field(box, s.labelServerIp,
                cleanValue(ip != null && !ip.isEmpty()
                        ? ip : prefs.serverIp(), Prefs.EXAMPLE_SERVER_IP),
                s.exampleHint("192.168.1.104"));
        final EditText userField = field(box, s.labelSshUser,
                cleanValue(user != null && !user.isEmpty()
                        ? user : prefs.sshUser(), Prefs.EXAMPLE_SSH_USER),
                s.exampleHint("username"));
        final EditText passField = passwordField(box, s.autoInstallPassLabel, "");

        final CheckBox alsoInstall = new CheckBox(this);
        if (homeMode) {
            alsoInstall.setText(s.findAlsoInstall);
            alsoInstall.setTextColor(TEKS);
            alsoInstall.setTextSize(14);
            alsoInstall.setChecked(true);
            box.addView(alsoInstall);
        }

        final TextView progressView = new TextView(this);
        progressView.setTextColor(TEKS);
        progressView.setTextSize(14);
        progressView.setPadding(0, dp(10), 0, dp(4));
        progressView.setVisibility(View.GONE);
        box.addView(progressView);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(box);

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(s.findTitle)
                .setView(scroll)
                .setPositiveButton(s.findNow, null)
                .setNegativeButton(s.cancel, null)
                .create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override public void onShow(DialogInterface d) {
                final Button fetchBtn =
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE);
                final Button cancelBtn =
                        dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
                fetchBtn.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        final String enteredIp =
                                ipField.getText().toString().trim();
                        final String enteredUser =
                                userField.getText().toString().trim();
                        final char[] password =
                                passField.getText().toString().toCharArray();
                        passField.setText("");
                        if (password.length == 0) {
                            toast(s.errAutoEmptyPass);
                            return;
                        }
                        final boolean install = homeMode
                                && alsoInstall.isChecked();
                        fetchBtn.setEnabled(false);
                        cancelBtn.setEnabled(false);
                        ipField.setEnabled(false);
                        userField.setEnabled(false);
                        passField.setEnabled(false);
                        alsoInstall.setEnabled(false);
                        dialog.setCancelable(false);
                        progressView.setVisibility(View.VISIBLE);
                        progressView.setText("");
                        new Thread(new Runnable() {
                            @Override public void run() {
                                Actions.ServerInfo info = null;
                                String error = null;
                                try {
                                    info = Actions.fetchServerInfo(
                                            MainActivity.this, enteredIp,
                                            enteredUser, password, install,
                                            new Actions.InstallProgress() {
                                        @Override
                                        public void onStep(final String msg) {
                                            runOnUiThread(new Runnable() {
                                                @Override public void run() {
                                                    String cur = progressView
                                                            .getText().toString();
                                                    progressView.setText(
                                                            (cur.isEmpty() ? ""
                                                                    : cur + "\n")
                                                            + "\u2022 " + msg);
                                                }
                                            });
                                        }
                                    });
                                } catch (Exception e) {
                                    error = e.getMessage();
                                } finally {
                                    java.util.Arrays.fill(password, '\0');
                                }
                                final Actions.ServerInfo result = info;
                                final String err = error;
                                runOnUiThread(new Runnable() {
                                    @Override public void run() {
                                        String cur = progressView.getText()
                                                .toString();
                                        if (err != null) {
                                            progressView.setText(
                                                    (cur.isEmpty() ? ""
                                                            : cur + "\n")
                                                    + s.fail(err));
                                        } else if (result != null) {
                                            if (install) {
                                                prefs.setKeyInstalledPub(
                                                        Actions.readPublicKey(
                                                                MainActivity.this));
                                                refreshKeyInstallBlock();
                                            }
                                            apply.apply(result, enteredUser);
                                            String pub = Actions.readPublicKey(
                                                    MainActivity.this);
                                            if (pubKeyView != null
                                                    && pub != null) {
                                                pubKeyView.setText(pub);
                                            }
                                            if (inWizard) {
                                                refreshWizardKeyViews();
                                            }
                                        }
                                        fetchBtn.setText(s.autoInstallClose);
                                        fetchBtn.setEnabled(true);
                                        fetchBtn.setOnClickListener(
                                                new View.OnClickListener() {
                                            @Override
                                            public void onClick(View v) {
                                                dialog.dismiss();
                                            }
                                        });
                                        cancelBtn.setVisibility(View.GONE);
                                        dialog.setCancelable(true);
                                    }
                                });
                            }
                        }).start();
                    }
                });
            }
        });
        dialog.show();
    }

    // ---------- Panduan Pemasangan (wizard v2.0) ----------
    // Langkah: 0 bahasa, 1 mode, 2 pasangan, 3 server,
    // 4 persiapan HP Rumah (khusus mode rumah), terakhir uji koneksi.
    // Mode HP Rumah = 6 langkah, mode HP Saya = 5 langkah.

    private void initWizardState(boolean fromSettings) {
        inWizard = true;
        wizardFromSettings = fromSettings;
        wizardStep = 0;
        wizardMode = prefs.mode();
        // Pengguna lama yang membuka wizard dari Pengaturan (atau yang
        // sudah pernah menyelesaikan wizard / punya pengaturan server
        // tersimpan) sudah berpasangan; pemasangan baru belum.
        wizardPairingDone = fromSettings || prefs.wizardDone()
                || prefs.serverConfigured();
        wizardSetupFromCode = false;
        wizardEditServer = false;
        wizardTestOk = false;
    }

    private void openWizard(boolean fromSettings) {
        s = Strings.of(this);
        inSettings = false;
        initWizardState(fromSettings);
        setContentView(buildWizardStepUi());
    }

    private boolean wizardHome() {
        return Prefs.MODE_RUMAH.equals(wizardMode);
    }

    private int wizardTotal() {
        return wizardHome() ? 6 : 5;
    }

    private boolean wizardIsTestStep() {
        return wizardHome() ? wizardStep == 5 : wizardStep == 4;
    }

    private void showWizardStep() {
        s = Strings.of(this);
        setContentView(buildWizardStepUi());
    }

    private View buildWizardStepUi() {
        LinearLayout root = column();
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        TextView t = title(s.wizTitle);
        t.setPadding(0, 0, 0, dp(2));
        root.addView(t);

        TextView indicator = new TextView(this);
        indicator.setText(s.wizStepOf(wizardStep + 1, wizardTotal()));
        indicator.setTextSize(13);
        indicator.setTextColor(TEKS_REDUP);
        root.addView(indicator);

        // Bilah kemajuan bersegmen.
        LinearLayout progress = new LinearLayout(this);
        progress.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams progLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(5));
        progLp.setMargins(0, dp(8), 0, dp(14));
        progress.setLayoutParams(progLp);
        for (int i = 0; i < wizardTotal(); i++) {
            View seg = new View(this);
            seg.setBackground(roundedBg(i <= wizardStep ? BIRU : 0xFF33373F, 3));
            LinearLayout.LayoutParams segLp = new LinearLayout.LayoutParams(0, dp(5), 1f);
            if (i > 0) segLp.setMargins(dp(4), 0, 0, 0);
            seg.setLayoutParams(segLp);
            progress.addView(seg);
        }
        root.addView(progress);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        switch (wizardStep) {
            case 0: buildWizardLanguage(content); break;
            case 1: buildWizardMode(content); break;
            case 2: buildWizardPairing(content); break;
            case 3: buildWizardServer(content); break;
            case 4:
                if (wizardHome()) buildWizardHomeExtras(content);
                else buildWizardTest(content);
                break;
            default: buildWizardTest(content); break;
        }
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(LATAR);
        sv.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        sv.addView(content);
        root.addView(sv);

        // Navigasi bawah: Kembali | (Lewati) | Lanjut/Selesai
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams navLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        navLp.setMargins(0, dp(12), 0, 0);
        nav.setLayoutParams(navLp);

        Button back = normalButton(s.wizBack);
        back.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { wizardBack(); }
        });
        nav.addView(back);

        if (wizardStep == 2 && !wizardHome() && !wizardPairingDone) {
            Button skip = normalButton(s.wizSkip);
            LinearLayout.LayoutParams skipLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            skipLp.setMargins(dp(8), 0, 0, 0);
            skip.setLayoutParams(skipLp);
            skip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { confirmSkipPairing(); }
            });
            nav.addView(skip);
        }

        Button next = new Button(this);
        next.setText(wizardIsTestStep() ? s.wizFinish : s.wizNext);
        next.setAllCaps(false);
        next.setTextSize(16);
        next.setTypeface(Typeface.DEFAULT_BOLD);
        next.setTextColor(PUTIH);
        next.setBackground(roundedBg(BIRU, 12));
        LinearLayout.LayoutParams nextLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        nextLp.setMargins(dp(8), 0, 0, 0);
        next.setLayoutParams(nextLp);
        next.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { wizardNext(); }
        });
        nav.addView(next);
        root.addView(nav);
        return root;
    }

    private TextView wizInfo(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(15);
        t.setTextColor(TEKS);
        t.setPadding(0, dp(4), 0, dp(10));
        return t;
    }

    private void buildWizardLanguage(LinearLayout content) {
        content.addView(wizInfo(s.wizWelcome));
        content.addView(label(s.wizLangTitle));
        content.addView(smallText(s.wizLangInfo));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        Button langId = languageButton("Bahasa Indonesia", !s.en);
        Button langEn = languageButton("English", s.en);
        langId.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { wizardSetLanguage("id"); }
        });
        langEn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { wizardSetLanguage("en"); }
        });
        row.addView(langId);
        row.addView(langEn);
        content.addView(row);
    }

    private void wizardSetLanguage(String lang) {
        if (lang.equals(prefs.language())) return;
        prefs.setLanguage(lang);
        showWizardStep();
    }

    private void buildWizardMode(LinearLayout content) {
        content.addView(label(s.wizModeTitle));
        content.addView(modeCard(Prefs.MODE_SAYA, s.modeSayaBtn,
                s.wizModeSayaDesc, BIRU));
        content.addView(modeCard(Prefs.MODE_RUMAH, s.modeRumahBtn,
                s.wizModeRumahDesc, HIJAU));
    }

    private View modeCard(final String mode, String titleText,
                          String desc, int accent) {
        boolean selected = mode.equals(wizardMode);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = roundedBg(selected ? 0xFF1D2A3D : KARTU, 14);
        bg.setStroke(dp(selected ? 2 : 1), selected ? accent : 0xFF33373F);
        card.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), 0, dp(6));
        card.setLayoutParams(lp);
        TextView t = new TextView(this);
        t.setText((selected ? "\u25cf " : "\u25cb ") + titleText);
        t.setTextSize(18);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(selected ? PUTIH : TEKS);
        card.addView(t);
        TextView d = new TextView(this);
        d.setText(desc);
        d.setTextSize(14);
        d.setTextColor(TEKS_REDUP);
        d.setPadding(0, dp(4), 0, 0);
        card.addView(d);
        card.setClickable(true);
        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                wizardMode = mode;
                showWizardStep();
            }
        });
        return card;
    }

    /**
     * Langkah 3 wizard (v2.4). HP Rumah: kode pengaturan lengkap baru
     * disalin di langkah terakhir setelah pengaturan server selesai
     * (bila sudah terkonfigurasi, tombol salin juga ada di sini).
     * HP Saya: tempel satu kode, semua pengaturan terisi sendiri.
     */
    private void buildWizardPairing(LinearLayout content) {
        content.addView(label(s.wizPairTitle));
        if (wizardHome()) {
            content.addView(wizInfo(s.wizPairHomeInfo));
            if (prefs.serverConfigured()) {
                content.addView(setupCodeCopyBlock());
            } else {
                content.addView(doneText(s.wizPairHomeLater));
            }
        } else {
            content.addView(wizInfo(s.wizPairSayaInfo));
            wizEnterPairingField = field(content, s.labelEnterPairing, "");
            Button apply = colorButton(s.btnApplyPairing, HIJAU);
            apply.setTextSize(16);
            apply.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Crypto.SetupCode sc = Crypto.parseSetupCode(
                            wizEnterPairingField.getText().toString());
                    if (sc == null) {
                        toast(s.pairingInvalid);
                        return;
                    }
                    boolean full = prefs.applySetupCode(sc);
                    wizardPairingDone = true;
                    wizardSetupFromCode = full;
                    wizardEditServer = false;
                    if (wizPairingNoteView != null) {
                        wizPairingNoteView.setText(full
                                ? s.setupAppliedFull : s.pairingApplied);
                    }
                    toast(full ? s.setupAppliedFull : s.pairingApplied);
                }
            });
            content.addView(apply);
            wizPairingNoteView = smallText(wizardSetupFromCode
                    ? s.setupAppliedFull
                    : wizardPairingDone ? s.pairingApplied : "");
            content.addView(wizPairingNoteView);
        }
    }

    /**
     * Blok salin Kode Pengaturan Lengkap: teks kode + tombol hijau
     * besar. Dipakai di langkah pasangan (bila sudah terkonfigurasi)
     * dan menonjol di langkah terakhir wizard HP Rumah.
     */
    private LinearLayout setupCodeCopyBlock() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        final TextView code = new TextView(this);
        code.setTextSize(12);
        code.setTextColor(TEKS);
        code.setTextIsSelectable(true);
        code.setBackground(roundedBg(KARTU, 10));
        code.setPadding(dp(12), dp(10), dp(12), dp(10));
        code.setText(currentSetupCode());
        box.addView(code);
        Button copy = colorButton(s.btnCopyPairing, HIJAU);
        copy.setTextSize(17);
        copy.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                code.setText(currentSetupCode());
                copyToClipboard("complete setup code", currentSetupCode());
                toast(s.pairingCopied);
            }
        });
        box.addView(copy);
        return box;
    }

    private void confirmSkipPairing() {
        new AlertDialog.Builder(this)
                .setTitle(s.wizPairSkipTitle)
                .setMessage(s.wizPairSkipMsg)
                .setPositiveButton(s.wizSkip, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        wizardStep = 3;
                        showWizardStep();
                    }
                })
                .setNegativeButton(s.cancel, null)
                .show();
    }

    private void buildWizardServer(LinearLayout content) {
        // HP Saya yang baru menempel kode pengaturan lengkap: langkah
        // ini jadi ringkasan konfirmasi, bukan formulir ketik.
        if (!wizardHome() && wizardSetupFromCode && !wizardEditServer) {
            buildWizardServerSummary(content);
            return;
        }
        content.addView(label(s.wizServerTitle));
        content.addView(wizInfo(s.wizServerInfo));
        if (!wizardHome()) content.addView(smallText(s.wizServerSameNote));
        // Cara utama: Temukan Server Otomatis mengisi kolom-kolom di
        // bawah; cara manual tetap tersedia sebagai alternatif.
        content.addView(smallText(s.findInfo));
        Button findServer = colorButton(s.btnFindServer, HIJAU);
        findServer.setTextSize(17);
        findServer.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                showFindServerDialog(wizardHome(),
                        wizIpField.getText().toString().trim(),
                        wizSshUserField.getText().toString().trim(),
                        new FindApply() {
                    @Override public void apply(Actions.ServerInfo info,
                                                String user) {
                        if (!info.hostname.isEmpty()) {
                            wizNameField.setText(info.hostname);
                        }
                        wizMacField.setText(info.mac);
                        wizIpField.setText(info.ip);
                        if (!info.broadcast.isEmpty()) {
                            wizSettingBroadcast = true;
                            wizBroadcastField.setText(info.broadcast);
                            wizSettingBroadcast = false;
                            wizBroadcastTouched = true;
                        }
                        wizSshUserField.setText(user);
                        toast(s.findFilled);
                    }
                });
            }
        });
        content.addView(findServer);
        content.addView(smallText(s.manualServerLabel));
        wizNameField = field(content, s.labelDeviceName,
                prefs.deviceName(), s.exampleHint("Server"));
        content.addView(smallText(s.wizDeviceNameHint));
        wizMacField = field(content, s.labelMac,
                cleanValue(prefs.mac(), Prefs.EXAMPLE_MAC),
                s.exampleHint("AA:BB:CC:DD:EE:FF"));
        content.addView(smallText(s.wizMacHint));
        wizIpField = field(content, s.labelServerIp,
                cleanValue(prefs.serverIp(), Prefs.EXAMPLE_SERVER_IP),
                s.exampleHint("192.168.1.104"));
        content.addView(smallText(s.wizIpHint));
        wizBroadcastField = field(content, s.labelBroadcast,
                cleanValue(prefs.broadcast(), Prefs.EXAMPLE_BROADCAST),
                s.exampleHint(Prefs.EXAMPLE_BROADCAST));
        content.addView(smallText(s.wizBroadcastHint));
        wizSshUserField = field(content, s.labelSshUser,
                cleanValue(prefs.sshUser(), Prefs.EXAMPLE_SSH_USER),
                s.exampleHint("username"));
        content.addView(smallText(s.wizSshUserHint));

        // Broadcast disarankan otomatis dari IP server selama pengguna
        // belum mengubahnya sendiri.
        String curBroadcast = wizBroadcastField.getText().toString();
        wizBroadcastTouched = !curBroadcast.isEmpty()
                && !curBroadcast.equals(suggestBroadcast(
                        wizIpField.getText().toString().trim()));
        wizIpField.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence c, int a, int b, int n) {}
            @Override public void onTextChanged(CharSequence c, int a, int b, int n) {}
            @Override public void afterTextChanged(Editable e) {
                if (wizBroadcastTouched) return;
                String sug = suggestBroadcast(e.toString().trim());
                if (sug != null && !sug.equals(
                        wizBroadcastField.getText().toString())) {
                    wizSettingBroadcast = true;
                    wizBroadcastField.setText(sug);
                    wizSettingBroadcast = false;
                }
            }
        });
        wizBroadcastField.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence c, int a, int b, int n) {}
            @Override public void onTextChanged(CharSequence c, int a, int b, int n) {}
            @Override public void afterTextChanged(Editable e) {
                if (!wizSettingBroadcast) wizBroadcastTouched = true;
            }
        });
    }

    /**
     * Ringkasan konfirmasi pengaturan server hasil kode pengaturan
     * lengkap di HP Saya: nilai ditampilkan ringkas, tombol Ubah
     * manual bila perlu. Lanjut langsung ke uji koneksi.
     */
    private void buildWizardServerSummary(LinearLayout content) {
        content.addView(label(s.wizSummaryTitle));
        content.addView(doneText(s.wizSummaryInfo));
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(12), dp(16), dp(12));
        card.setBackground(roundedBg(KARTU, 14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), 0, dp(6));
        card.setLayoutParams(lp);
        card.addView(summaryLine(s.labelDeviceName, prefs.deviceName()));
        card.addView(summaryLine(s.labelMac, prefs.mac()));
        card.addView(summaryLine(s.labelServerIp, prefs.serverIp()));
        card.addView(summaryLine(s.labelBroadcast, prefs.broadcast()));
        card.addView(summaryLine(s.labelSshUser, prefs.sshUser()));
        content.addView(card);
        Button edit = normalButton(s.btnEditSettings);
        edit.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                wizardEditServer = true;
                showWizardStep();
            }
        });
        content.addView(edit);
    }

    private TextView summaryLine(String labelText, String value) {
        TextView t = new TextView(this);
        t.setText(labelText + ": " + value);
        t.setTextSize(15);
        t.setTextColor(TEKS);
        t.setPadding(0, dp(3), 0, dp(3));
        return t;
    }

    /** Saran broadcast: IP dengan angka terakhir diganti 255, atau null. */
    private String suggestBroadcast(String ip) {
        if (!validIpv4(ip)) return null;
        return ip.substring(0, ip.lastIndexOf('.') + 1) + "255";
    }

    private boolean validIpv4(String ip) {
        if (ip == null) return false;
        String[] parts = ip.trim().split("\\.");
        if (parts.length != 4) return false;
        for (String p : parts) {
            if (p.isEmpty() || p.length() > 3) return false;
            for (int i = 0; i < p.length(); i++) {
                if (!Character.isDigit(p.charAt(i))) return false;
            }
            int v = Integer.parseInt(p);
            if (v < 0 || v > 255) return false;
        }
        return true;
    }

    private boolean validMac(String mac) {
        return mac != null && mac.trim().matches(
                "^([0-9A-Fa-f]{2}[:-]){5}[0-9A-Fa-f]{2}$");
    }

    /** Validasi + simpan langkah server. false bila ada isian salah. */
    private boolean wizardSaveServer() {
        if (!wizardHome() && wizardSetupFromCode && !wizardEditServer) {
            return true; // ringkasan: sudah tersimpan dari kode
        }
        String name = wizNameField.getText().toString().trim();
        String mac = wizMacField.getText().toString().trim();
        String ip = wizIpField.getText().toString().trim();
        String broadcast = wizBroadcastField.getText().toString().trim();
        String user = wizSshUserField.getText().toString().trim();
        if (name.isEmpty()) { toast(s.errFieldEmpty(s.labelDeviceName)); return false; }
        if (!validMac(mac)
                || mac.replace(":", "").replace("-", "")
                        .equals("000000000000")) {
            toast(s.errMacInvalid);
            return false;
        }
        if (!validIpv4(ip)) { toast(s.errIpInvalid); return false; }
        if (!validIpv4(broadcast)) { toast(s.errBroadcastInvalid); return false; }
        if (user.isEmpty()) { toast(s.errFieldEmpty(s.labelSshUser)); return false; }
        prefs.saveSettings(name, prefs.topic(), prefs.pass(),
                mac, broadcast, ip, user);
        restartServiceIfRunning();
        return true;
    }


    // ---------- Blok kunci matikan + baterai (v2.3) ----------

    private boolean isBatteryExempt() {
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        return pm.isIgnoringBatteryOptimizations(getPackageName());
    }

    /** Kunci saat ini pernah berhasil dipasang otomatis ke server. */
    private boolean isKeyInstalled() {
        String pub = Actions.readPublicKey(this);
        return pub != null && pub.equals(prefs.keyInstalledPub());
    }

    /** Teks tanda selesai hijau tebal. */
    private TextView doneText(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(15);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(HIJAU_TERANG);
        t.setPadding(0, dp(4), 0, dp(4));
        return t;
    }

    /**
     * Blok izin baterai ringkas: tanda centang bila sudah tidak
     * dibatasi, tombol izin bila belum. withInfo menambah penjelasan
     * singkat (dipakai di wizard).
     */
    private LinearLayout batteryBlock(boolean withInfo) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        if (withInfo) box.addView(smallText(s.wizBatteryInfo));
        batteryStatusView = doneText(s.wizBatteryDone);
        box.addView(batteryStatusView);
        batteryButtonView = normalButton(s.batteryBtn);
        batteryButtonView.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { requestBatteryExemption(); }
        });
        box.addView(batteryButtonView);
        refreshBatteryBlock();
        return box;
    }

    private void refreshBatteryBlock() {
        if (batteryStatusView == null || batteryButtonView == null) return;
        boolean exempt = isBatteryExempt();
        batteryStatusView.setVisibility(exempt ? View.VISIBLE : View.GONE);
        batteryButtonView.setVisibility(exempt ? View.GONE : View.VISIBLE);
    }

    /**
     * Blok pasang kunci matikan: tombol hijau besar Pasang Kunci
     * Otomatis, atau tanda centang "Kunci sudah terpasang" + tombol
     * sekunder Pasang ulang bila pemasangan otomatis pernah sukses.
     * ipField/userField boleh null (pakai nilai tersimpan); di
     * Pengaturan memakai kolom yang sedang terisi.
     */
    private LinearLayout keyInstallBlock(final EditText ipField,
                                         final EditText userField) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        keyStatusView = doneText(s.keyInstalledDone);
        box.addView(keyStatusView);
        keyInstallButton = colorButton(s.btnAutoInstall, HIJAU);
        keyInstallButton.setTextSize(17);
        keyInstallButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                showAutoInstallDialog(
                        ipField != null
                                ? ipField.getText().toString().trim()
                                : cleanValue(prefs.serverIp(),
                                        Prefs.EXAMPLE_SERVER_IP),
                        userField != null
                                ? userField.getText().toString().trim()
                                : cleanValue(prefs.sshUser(),
                                        Prefs.EXAMPLE_SSH_USER));
            }
        });
        box.addView(keyInstallButton);
        refreshKeyInstallBlock();
        return box;
    }

    private void refreshKeyInstallBlock() {
        if (keyStatusView == null || keyInstallButton == null) return;
        boolean installed = isKeyInstalled();
        keyStatusView.setVisibility(installed ? View.VISIBLE : View.GONE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                installed ? ViewGroup.LayoutParams.WRAP_CONTENT : dp(72));
        lp.setMargins(0, dp(6), 0, dp(6));
        keyInstallButton.setLayoutParams(lp);
        if (installed) {
            // Sudah selesai: tombol jadi pilihan sekunder yang tenang.
            keyInstallButton.setText(s.btnReinstallKey);
            keyInstallButton.setTextSize(15);
            keyInstallButton.setTypeface(Typeface.DEFAULT);
            keyInstallButton.setTextColor(TEKS);
            keyInstallButton.setBackground(roundedBg(KARTU, 12));
            keyInstallButton.setPadding(0, dp(10), 0, dp(10));
        } else {
            keyInstallButton.setText(s.btnAutoInstall);
            keyInstallButton.setTextSize(17);
            keyInstallButton.setTypeface(Typeface.DEFAULT_BOLD);
            keyInstallButton.setTextColor(PUTIH);
            keyInstallButton.setBackground(roundedBg(HIJAU, 14));
            keyInstallButton.setPadding(0, 0, 0, 0);
        }
    }

    /**
     * Cara manual memasang kunci, tertutup secara bawaan: dinding teks
     * kunci publik + dua perintah server hanya muncul setelah bagian
     * ini dibuka. Dipakai di wizard, layar utama HP Rumah, Pengaturan.
     */
    private LinearLayout manualKeySection() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        final LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setVisibility(View.GONE);

        body.addView(smallText(s.manualInstallLabel));
        Button genKey = normalButton(s.btnGenKey);
        genKey.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { confirmGenerateKey(); }
        });
        body.addView(genKey);

        // Kunci publik: kotak kecil mono yang bisa digulir, bukan
        // dinding teks memenuhi layar.
        pubKeyView = new TextView(this);
        pubKeyView.setTextSize(11);
        pubKeyView.setTypeface(Typeface.MONOSPACE);
        pubKeyView.setTextColor(TEKS_REDUP);
        pubKeyView.setTextIsSelectable(true);
        pubKeyView.setBackground(roundedBg(KARTU, 10));
        pubKeyView.setPadding(dp(12), dp(10), dp(12), dp(10));
        String existing = Actions.readPublicKey(this);
        pubKeyView.setText(existing != null ? existing : s.keyNotCreated);
        ScrollView keyScroll = new ScrollView(this);
        keyScroll.setNestedScrollingEnabled(true);
        keyScroll.addView(pubKeyView);
        LinearLayout.LayoutParams keyLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(110));
        keyLp.setMargins(0, dp(4), 0, dp(4));
        keyScroll.setLayoutParams(keyLp);
        body.addView(keyScroll);
        wizPubKeyView = pubKeyView;

        Button copyKey = normalButton(s.btnCopyKey);
        copyKey.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String key = Actions.readPublicKey(MainActivity.this);
                if (key == null) {
                    toast(s.keyNotCreated);
                    return;
                }
                copyToClipboard("public key", key);
                toast(s.keyCopied);
            }
        });
        body.addView(copyKey);

        body.addView(label(s.wizCmd1Label));
        wizCmd1View = commandView();
        body.addView(wizCmd1View);
        Button copy1 = normalButton(s.wizBtnCopyCmd + " 1");
        copy1.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (Actions.readPublicKey(MainActivity.this) == null) {
                    toast(s.wizKeyFirst);
                    return;
                }
                copyToClipboard("server command 1", wizardCmd1Text());
                toast(s.wizCmdCopied);
            }
        });
        body.addView(copy1);

        body.addView(label(s.wizCmd2Label));
        TextView cmd2 = commandView();
        cmd2.setText(wizardCmd2Text());
        body.addView(cmd2);
        Button copy2 = normalButton(s.wizBtnCopyCmd + " 2");
        copy2.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                copyToClipboard("server command 2", wizardCmd2Text());
                toast(s.wizCmdCopied);
            }
        });
        body.addView(copy2);
        refreshWizardKeyViews();

        final Button toggle = normalButton("\u25b8 " + s.manualKeyToggle);
        toggle.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                boolean show = body.getVisibility() != View.VISIBLE;
                body.setVisibility(show ? View.VISIBLE : View.GONE);
                toggle.setText((show ? "\u25be " : "\u25b8 ")
                        + s.manualKeyToggle);
            }
        });
        wrap.addView(toggle);
        wrap.addView(body);
        return wrap;
    }

    /**
     * Langkah 5 wizard (HP Rumah), v2.3: sub-langkah bernomor yang
     * jelas dengan tanda selesai. Baterai ringkas di atas, lalu
     * 1) pasang kunci matikan, 2) mulai layanan penerima. Cara
     * manual tertutup secara bawaan.
     */
    private void buildWizardHomeExtras(LinearLayout content) {
        content.addView(label(s.wizHomeTitle));

        content.addView(label(s.wizBatteryTitle));
        content.addView(batteryBlock(true));

        content.addView(divider());
        content.addView(label(s.wizKeyStepTitle));
        content.addView(smallText(s.wizKeyStepInfo));
        content.addView(keyInstallBlock(null, null));
        content.addView(manualKeySection());

        content.addView(divider());
        content.addView(label(s.wizServiceStepTitle));
        content.addView(smallText(s.wizServiceStepInfo));
        wizServiceStatusView = new TextView(this);
        wizServiceStatusView.setTextSize(15);
        wizServiceStatusView.setTypeface(Typeface.DEFAULT_BOLD);
        content.addView(wizServiceStatusView);
        Button start = colorButton(s.btnStartService, HIJAU);
        start.setTextSize(16);
        start.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.setServiceEnabled(true);
                startRemoteService();
                refreshWizardServiceStatusDelayed();
            }
        });
        content.addView(start);
        refreshWizardServiceStatus();
    }

    private TextView commandView() {
        TextView t = new TextView(this);
        t.setTextSize(12);
        t.setTypeface(Typeface.MONOSPACE);
        t.setTextColor(TEKS);
        t.setTextIsSelectable(true);
        t.setBackground(roundedBg(KARTU, 10));
        t.setPadding(dp(12), dp(10), dp(12), dp(10));
        return t;
    }

    private String wizardCmd1Text() {
        String pub = Actions.readPublicKey(this);
        if (pub == null) return s.wizKeyFirst;
        return "echo 'command=\"sudo -n /usr/bin/systemctl poweroff\","
                + "no-port-forwarding,no-X11-forwarding,no-agent-forwarding,"
                + "no-pty " + pub + "' >> ~/.ssh/authorized_keys";
    }

    private String wizardCmd2Text() {
        return "printf '%s\\n' \"$USER ALL=(root) NOPASSWD: "
                + "/usr/bin/systemctl poweroff\" | sudo tee "
                + "/etc/sudoers.d/turn-on-my-server && sudo chmod 440 "
                + "/etc/sudoers.d/turn-on-my-server && sudo visudo -cf "
                + "/etc/sudoers.d/turn-on-my-server";
    }

    private void refreshWizardKeyViews() {
        String pub = Actions.readPublicKey(this);
        if (wizPubKeyView != null) {
            wizPubKeyView.setText(pub != null ? pub : s.keyNotCreated);
        }
        if (wizCmd1View != null) wizCmd1View.setText(wizardCmd1Text());
    }

    private void refreshWizardServiceStatus() {
        if (wizServiceStatusView == null) return;
        boolean running = RemoteService.running;
        wizServiceStatusView.setText(running
                ? s.wizServiceRunning : s.wizServiceNotRunning);
        wizServiceStatusView.setTextColor(running ? HIJAU_TERANG : ORANYE_TERANG);
    }

    private void refreshWizardServiceStatusDelayed() {
        if (wizServiceStatusView == null) return;
        wizServiceStatusView.postDelayed(new Runnable() {
            @Override public void run() { refreshWizardServiceStatus(); }
        }, 800);
    }

    private void copyToClipboard(String labelText, String text) {
        ClipboardManager cm = (ClipboardManager)
                getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText(labelText, text));
    }

    private void buildWizardTest(LinearLayout content) {
        content.addView(label(s.wizTestTitle));
        if (wizardHome()) {
            content.addView(wizInfo(s.wizTestHomeInfo));
            wizServiceStatusView = new TextView(this);
            wizServiceStatusView.setTextSize(15);
            wizServiceStatusView.setTypeface(Typeface.DEFAULT_BOLD);
            content.addView(wizServiceStatusView);
            refreshWizardServiceStatus();
            if (!RemoteService.running) {
                Button start = colorButton(s.btnStartService, HIJAU);
                start.setTextSize(16);
                start.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        prefs.setServiceEnabled(true);
                        startRemoteService();
                        refreshWizardServiceStatusDelayed();
                    }
                });
                content.addView(start);
            }
            content.addView(smallText(RemoteService.running
                    ? s.wizHomeReady : s.wizHomeNotReady));
            content.addView(divider());
            content.addView(label(s.labelCopySetupFinal));
            content.addView(wizInfo(s.copySetupFinalInfo));
            content.addView(setupCodeCopyBlock());
            content.addView(smallText(s.wizDoneInfo));
        } else {
            content.addView(wizInfo(s.wizTestSayaInfo));
            final Button check = colorButton(s.checkStatus, BIRU);
            check.setTextSize(16);
            wizTestResultView = new TextView(this);
            wizTestResultView.setTextSize(15);
            wizTestResultView.setTextColor(TEKS);
            wizTestResultView.setPadding(0, dp(10), 0, dp(6));
            check.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    check.setEnabled(false);
                    check.setAlpha(0.45f);
                    wizTestResultView.setText(s.checkingServer);
                    new Thread(new Runnable() {
                        @Override public void run() {
                            String reply = null;
                            String error = null;
                            try {
                                reply = doSendCommand("STATUS", 60000);
                            } catch (Exception e) {
                                error = e.getMessage();
                            }
                            recordSent("STATUS", error != null ? "ERROR"
                                    : reply == null ? "NO_REPLY" : reply,
                                    reply == null ? null : lastReplyNet);
                            final String r = reply;
                            final String err = error;
                            runOnUiThread(new Runnable() {
                                @Override public void run() {
                                    check.setEnabled(true);
                                    check.setAlpha(1.0f);
                                    if ("STATUS_ON".equals(r)) {
                                        wizardTestOk = true;
                                        wizTestResultView.setText(s.wizTestOkOn);
                                    } else if ("STATUS_OFF".equals(r)) {
                                        wizardTestOk = true;
                                        wizTestResultView.setText(s.wizTestOkOff);
                                    } else {
                                        wizardTestOk = false;
                                        wizTestResultView.setText(err != null
                                                ? s.wizTestFail + "\n" + s.fail(err)
                                                : s.wizTestFail);
                                    }
                                }
                            });
                        }
                    }).start();
                }
            });
            content.addView(check);
            content.addView(wizTestResultView);
            content.addView(smallText(s.wizDoneInfo));
        }
    }

    private void wizardNext() {
        switch (wizardStep) {
            case 0:
                wizardStep = 1;
                showWizardStep();
                break;
            case 1:
                if (wizardMode == null || wizardMode.isEmpty()) {
                    toast(s.wizModeRequired);
                    return;
                }
                if (!wizardMode.equals(prefs.mode())) {
                    if (Prefs.MODE_RUMAH.equals(prefs.mode())) {
                        // Beralih dari HP Rumah: hentikan layanan penerima.
                        prefs.setServiceEnabled(false);
                        stopService(new Intent(this, RemoteService.class));
                    }
                    prefs.setMode(wizardMode);
                }
                wizardStep = 2;
                showWizardStep();
                break;
            case 2:
                if (wizardHome() || wizardPairingDone) {
                    wizardStep = 3;
                    showWizardStep();
                } else if (wizEnterPairingField != null
                        && !wizEnterPairingField.getText().toString().trim().isEmpty()) {
                    toast(s.wizPairApplyFirst);
                } else {
                    confirmSkipPairing();
                }
                break;
            case 3:
                if (!wizardSaveServer()) return;
                wizardStep = 4;
                showWizardStep();
                break;
            case 4:
                if (wizardHome()) {
                    wizardStep = 5;
                    showWizardStep();
                } else {
                    finishWizard();
                }
                break;
            default:
                finishWizard();
                break;
        }
    }

    private void wizardBack() {
        if (wizardStep > 0) {
            wizardStep--;
            showWizardStep();
        } else if (wizardFromSettings) {
            inWizard = false;
            openSettings();
        } else {
            // Keluar dari panduan pemasangan baru: tampilkan pemilih
            // mode lama sebagai jalan keluar.
            inWizard = false;
            mainView = buildModePickerUi();
            setContentView(mainView);
        }
    }

    private void finishWizard() {
        prefs.setWizardDone(true);
        inWizard = false;
        wizardFromSettings = false;
        showUi();
    }

    // ---------- kirim perintah (mode HP Saya) ----------

    /**
     * Kirim perintah dari HP Saya. record=true untuk perintah yang
     * ditekan pengguna (dicatat di Riwayat Aktivitas); cek status
     * otomatis saat aplikasi dibuka tidak dicatat agar riwayat tidak
     * penuh oleh cek rutin.
     */
    private void sendCommand(final String command, final boolean record) {
        if (sending) {
            toast(s.waitPrevious);
            return;
        }
        sending = true;
        final int gen = uiGeneration;
        setButtonsEnabled(false);
        if ("STATUS".equals(command)) {
            applyServerState(ST_MENGECEK, s.askingHome);
            setStatus(s.checkingServer);
        } else if ("WAKE".equals(command)) {
            applyServerState(ST_MENGECEK, s.sendingWake);
            setStatus(s.sendingWake);
        } else if ("SHUTDOWN".equals(command)) {
            applyServerState(ST_MENGECEK, s.sendingShutdown);
            setStatus(s.sendingShutdown);
        }
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    runCommandFlow(gen, command, record);
                } catch (final Exception e) {
                    if (record) recordSent(command, "ERROR");
                    ui(gen, new Runnable() {
                        @Override public void run() {
                            applyServerState(ST_BELUM_TAHU, s.fail(e.getMessage()));
                            setStatus(s.fail(e.getMessage()));
                        }
                    });
                } finally {
                    sending = false;
                    ui(gen, new Runnable() {
                        @Override public void run() {
                            setButtonsEnabled(true);
                            // v2.10: segarkan keterangan jaringan
                            // Riwayat setelah perintah selesai.
                            if (inHistory) {
                                setContentView(buildHistoryUi());
                            }
                        }
                    });
                }
            }
        }).start();
    }

    /** Jalankan UI update hanya bila tampilan belum berganti. */
    private void ui(final int gen, final Runnable r) {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                if (gen == uiGeneration) r.run();
            }
        });
    }

    /** Catat perintah terkirim + hasilnya di Riwayat Aktivitas. */
    private void recordSent(String command, String result) {
        recordSent(command, result, null);
    }

    /** Sama, beserta jaringan HP Rumah dari balasan perintah (v2.10). */
    private void recordSent(String command, String result, String[] net) {
        ActivityLog.add(this, ActivityLog.SENT, command, result,
                net == null ? null : net[0],
                net == null ? null : net[1],
                net == null ? null : net[2]);
    }

    private void runCommandFlow(final int gen, String command,
                                boolean record) throws Exception {
        if ("STATUS".equals(command)) {
            String reply = doSendCommand("STATUS", 60000);
            if (record) {
                recordSent("STATUS", reply == null ? "NO_REPLY" : reply,
                        reply == null ? null : lastReplyNet);
            }
            if (reply == null) {
                ui(gen, new Runnable() {
                    @Override public void run() {
                        applyServerState(ST_MATI, s.notConnected);
                        setStatus(s.noReply);
                    }
                });
            } else if ("STATUS_ON".equals(reply)) {
                ui(gen, new Runnable() {
                    @Override public void run() {
                        applyServerState(ST_NYALA, s.connectedRunning);
                        setStatus(s.serverOn);
                    }
                });
            } else if ("STATUS_OFF".equals(reply)) {
                ui(gen, new Runnable() {
                    @Override public void run() {
                        applyServerState(ST_MATI, s.serverOffReady);
                        setStatus(s.serverOff);
                    }
                });
            } else {
                final String text = translateReply(reply);
                ui(gen, new Runnable() {
                    @Override public void run() {
                        applyServerState(ST_BELUM_TAHU, text);
                        setStatus(text);
                    }
                });
            }
            return;
        }

        if ("WAKE".equals(command)) {
            String reply = doSendCommand("WAKE", 60000);
            final String[] wakeNet = lastReplyNet;
            if (reply == null) {
                if (record) recordSent("WAKE", "NO_REPLY");
                ui(gen, new Runnable() {
                    @Override public void run() {
                        applyServerState(ST_MATI, s.notConnected);
                        setStatus(s.noReply);
                    }
                });
                return;
            }
            if (!"WAKE_SENT".equals(reply)) {
                if (record) recordSent("WAKE",
                        reply.endsWith("_FAIL_WRONG_NETWORK")
                                ? "WAKE_FAIL_WRONG_NETWORK"
                                : reply.startsWith("WAKE_FAIL")
                                        ? "WAKE_FAIL" : "ERROR", wakeNet);
                final String text = translateReply(reply);
                ui(gen, new Runnable() {
                    @Override public void run() {
                        applyServerState(ST_BELUM_TAHU, text);
                        setStatus(text);
                    }
                });
                return;
            }
            ui(gen, new Runnable() {
                @Override public void run() {
                    applyServerState(ST_MENGECEK, s.wakeSentWaiting);
                    setStatus(s.wakeSentBooting);
                }
            });
            boolean confirmedOn = pollUntil(gen, true);
            if (record) recordSent("WAKE",
                    confirmedOn ? "WAKE_ON" : "WAKE_UNCONFIRMED", wakeNet);
            return;
        }

        if ("SHUTDOWN".equals(command)) {
            String reply = doSendCommand("SHUTDOWN", 60000);
            final String[] shutdownNet = lastReplyNet;
            if (reply == null) {
                if (record) recordSent("SHUTDOWN", "NO_REPLY");
                ui(gen, new Runnable() {
                    @Override public void run() {
                        applyServerState(ST_MATI, s.notConnected);
                        setStatus(s.noReply);
                    }
                });
                return;
            }
            if (!"SHUTDOWN_SENT".equals(reply)) {
                if (record) recordSent("SHUTDOWN",
                        reply.endsWith("_FAIL_WRONG_NETWORK")
                                ? "SHUTDOWN_FAIL_WRONG_NETWORK"
                                : reply.startsWith("SHUTDOWN_FAIL")
                                        ? "SHUTDOWN_FAIL" : "ERROR",
                        shutdownNet);
                final String text = translateReply(reply);
                ui(gen, new Runnable() {
                    @Override public void run() {
                        applyServerState(ST_BELUM_TAHU, text);
                        setStatus(text);
                    }
                });
                return;
            }
            ui(gen, new Runnable() {
                @Override public void run() {
                    applyServerState(ST_MENGECEK, s.shutdownSentWaiting);
                    setStatus(s.shutdownSentWaiting);
                }
            });
            boolean confirmedOff = pollUntil(gen, false);
            if (record) recordSent("SHUTDOWN",
                    confirmedOff ? "SHUTDOWN_OFF" : "SHUTDOWN_UNCONFIRMED",
                    shutdownNet);
        }
    }

    /**
     * Setelah WAKE/SHUTDOWN: cek status ulang tiap 10 detik, maks 6 kali,
     * sampai keadaan yang diharapkan tercapai.
     */
    private boolean pollUntil(final int gen, final boolean wantOn) throws Exception {
        for (int i = 1; i <= 6; i++) {
            Thread.sleep(10000);
            final int attempt = i;
            ui(gen, new Runnable() {
                @Override public void run() {
                    applyServerState(ST_MENGECEK, wantOn
                            ? s.pollWaitingOn(attempt)
                            : s.pollWaitingOff(attempt));
                }
            });
            String reply = doSendCommand("STATUS", 12000);
            if (wantOn && "STATUS_ON".equals(reply)) {
                ui(gen, new Runnable() {
                    @Override public void run() {
                        applyServerState(ST_NYALA, s.connectedRunning);
                        setStatus(s.alreadyOn);
                    }
                });
                return true;
            }
            if (!wantOn && "STATUS_OFF".equals(reply)) {
                ui(gen, new Runnable() {
                    @Override public void run() {
                        applyServerState(ST_MATI, s.serverOffReady);
                        setStatus(s.alreadyOff);
                    }
                });
                return true;
            }
        }
        ui(gen, new Runnable() {
            @Override public void run() {
                if (wantOn) {
                    applyServerState(ST_MATI, s.notDetectedOn);
                    setStatus(s.notDetectedOnText());
                } else {
                    applyServerState(ST_BELUM_TAHU, s.notConfirmedOff);
                    setStatus(s.notConfirmedOffText());
                }
            }
        });
        return false;
    }

    /**
     * Buka stream balasan dulu, kirim perintah bertanda tangan HMAC,
     * tunggu balasan bertanda tangan dengan nonce yang sama.
     * Mengembalikan isi balasan atau null bila tidak ada balasan sah
     * sampai batas waktu.
     */
    private String doSendCommand(final String command, final long timeoutMs) throws Exception {
        final String topic = prefs.topic();
        final String pass = prefs.pass();
        final Crypto.Signed signed = Crypto.signCommand(pass, command);
        final String[] reply = new String[1];
        final long[] replyAtMs = new long[1];
        lastReplyNet = null;
        final Exception[] error = new Exception[1];
        final boolean[] connected = new boolean[1];
        final long since = System.currentTimeMillis() / 1000;
        final long deadline = System.currentTimeMillis() + timeoutMs;

        Thread listener = new Thread(new Runnable() {
            @Override public void run() {
                try {
                    Ntfy.listen(topic, since, deadline, new Ntfy.MessageListener() {
                        @Override public void onConnected() {
                            synchronized (connected) {
                                connected[0] = true;
                                connected.notifyAll();
                            }
                        }
                        @Override public void onActivity() {}
                        @Override public boolean onMessage(String id, long time, String message) {
                            Crypto.Parsed parsed = Crypto.parse(message);
                            if (parsed != null && "RPL".equals(parsed.type)
                                    && signed.nonce.equals(parsed.nonce)
                                    && Crypto.verify(pass, parsed)) {
                                // v2.10: pesan kedua NETINFO membawa
                                // jaringan HP Rumah; balasan pokok
                                // tetap seperti versi lama.
                                String[] net = NetworkGuard.parseNetInfo(
                                        parsed.payload);
                                if (net != null) {
                                    lastReplyNet = net;
                                    prefs.saveLastHomeNet(
                                            net[0], net[1], net[3]);
                                    return reply[0] == null;
                                }
                                reply[0] = parsed.payload;
                                replyAtMs[0] = System.currentTimeMillis();
                                return lastReplyNet == null;
                            }
                            return true;
                        }
                    });
                } catch (Exception e) {
                    error[0] = e;
                    synchronized (connected) { connected.notifyAll(); }
                }
            }
        });
        listener.setDaemon(true);
        listener.start();

        synchronized (connected) {
            long waitUntil = System.currentTimeMillis() + Math.min(15000, timeoutMs);
            while (!connected[0] && error[0] == null
                    && System.currentTimeMillis() < waitUntil) {
                connected.wait(1000);
            }
        }
        if (error[0] != null) throw error[0];
        if (!connected[0]) throw new Exception(s.ntfyConnectFail);

        Ntfy.post(topic, signed.message);
        // Tunggu balasan pokok; sesudahnya beri tenggang singkat
        // untuk pesan NETINFO (v2.10). HP Rumah versi lama tidak
        // mengirimnya, jadi jangan menunggu sampai batas penuh.
        long waitDeadline = System.currentTimeMillis() + timeoutMs + 5000;
        while (listener.isAlive()
                && System.currentTimeMillis() < waitDeadline) {
            if (reply[0] != null && lastReplyNet != null) break;
            if (reply[0] != null && replyAtMs[0] > 0
                    && System.currentTimeMillis() - replyAtMs[0] > 2500) {
                break;
            }
            listener.join(100);
        }
        return reply[0];
    }

    private String translateReply(String reply) {
        if ("WAKE_SENT".equals(reply)) return s.wakeSentText;
        if ("SHUTDOWN_SENT".equals(reply)) return s.shutdownSentText;
        if ("STATUS_ON".equals(reply)) return s.serverOn;
        if ("STATUS_OFF".equals(reply)) return s.serverOff;
        if (reply.endsWith("_FAIL_WRONG_NETWORK")) return s.wrongNetworkText;
        if (reply.startsWith("SHUTDOWN_FAIL")) {
            return s.shutdownFail(reply.substring("SHUTDOWN_FAIL".length()).trim());
        }
        if (reply.startsWith("WAKE_FAIL")) {
            return s.wakeFail(reply.substring("WAKE_FAIL".length()).trim());
        }
        return s.replyFromHome(reply);
    }

    private void setStatus(String text) {
        if (statusView != null) statusView.setText(text);
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }
}
