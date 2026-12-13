# Turn On My Server

Turn your home server or PC on and off from anywhere — no VPN, no port
forwarding, works behind CGNAT.

*Nyalakan dan matikan server/PC di rumah dari mana saja — tanpa VPN, tanpa
port forwarding, jalan di internet CGNAT.*

## How it works / Cara kerja

Wake-on-LAN only works inside the home network, so a spare Android phone
that stays at home acts as the relay:

```
Your phone (anywhere) --ntfy.sh--> Home phone (relay) --Wake-on-LAN / SSH--> Server
```

- **My Phone / HP Saya** — the phone you carry. One big power button:
  wake, shut down, or check status.
- **Home Phone / HP Rumah** — a spare phone at home on the same Wi-Fi as
  the server, always charging. It receives commands and sends the
  Wake-on-LAN magic packet, or shuts the server down over SSH.

Features:

- Built-in step-by-step **Setup Guide** (Indonesian / English) from first
  install to connected — uninstalling is fine, just run the guide again.
- **Find Server Automatically**: scans the home network; the server's MAC,
  IP and broadcast are filled in for you.
- **Install Key Automatically**: enter the server password once (never
  stored) and the app installs a shutdown-only SSH key plus the required
  permission on the server. No terminal needed. Manual setup is still
  available for people who prefer it.
- **Complete Setup Code**: one copy-paste code carries every setting from
  the home phone to your phone.
- **Activity History**: the last 100 commands and their results, stored
  only on each phone, with no secrets recorded. Result colors follow the
  server's final state: green = ON, red = OFF, orange = failed/rejected/
  no reply, gray = not confirmed yet. / *Riwayat Aktivitas: 100 perintah
  terakhir beserta hasilnya, tersimpan hanya di tiap HP, tanpa rahasia.
  Hijau = NYALA, merah = MATI, oranye = gagal/ditolak/tidak ada balasan,
  abu = belum terkonfirmasi.*
- **Segment guard (v2.8–v2.11)**: the Home Phone detects whether it is
  still on the server's network segment, tries to rejoin the server Wi-Fi
  by itself, and reports clearly when it is on the wrong network. See
  "One segment is the ideal setup" below. / *Penjaga segmen: HP Rumah
  mendeteksi apakah ia masih satu segmen dengan server, berusaha
  menyambung kembali ke Wi-Fi server sendiri, dan melaporkan dengan jelas
  bila ia berada di jaringan yang salah.*
- Commands are HMAC-SHA256 signed with a random per-install secret, nonce
  and timestamp. The secret is never sent. There are no shared defaults:
  every installation generates its own random channel and secret.
- The SSH key on the home phone can only power the server off — the server
  enforces this with a forced command in `authorized_keys`.

![Setup guide steps](docs/step1-home-phone.svg)

![Find Server Automatically](docs/step2-find-server.svg)

![Complete Setup Code](docs/step3-setup-code.svg)

![Power button](docs/step4-power-button.svg)

*Illustrations with example data only. / Ilustrasi dengan data contoh saja.*

## One segment is the ideal setup / Satu segmen adalah susunan ideal

**Keep the source Wi-Fi and the server on one segment if at all possible**
(for example both on 192.168.1.x). One segment is the ideal setup: the
Home Phone and the server reach each other directly, and any SSID on that
segment is fine.

If your network is unavoidably split across segments — for example a
parent network on 192.168.100.x and the server behind another router on
192.168.101.x — the app can still work, but you need the segment
safeguards below. They are a workaround for a forced situation, not the
recommended setup. On different segments Wake-on-LAN broadcast does not
get through: the segment decides whether a rejoin is needed, and the
saved server Wi-Fi SSID decides where to rejoin.

***Usahakan sebaik-baiknya Wi-Fi sumber dan server berada dalam satu
segmen** (misalnya sama-sama 192.168.1.x). Satu segmen adalah susunan
ideal: HP Rumah dan server saling menjangkau langsung, dan SSID apa pun
di segmen itu tidak masalah.*

*Bila jaringanmu terpaksa beda segmen — misalnya jaringan induk
192.168.100.x dan server di belakang router lain 192.168.101.x —
aplikasi tetap bisa dipakai, tetapi perlu pengaman segmen di bawah ini.
Itu jalan keluar untuk keadaan terpaksa, bukan susunan yang dianjurkan.
Di segmen berbeda broadcast Wake-on-LAN tidak sampai: segmen menentukan
perlu menyambung kembali atau tidak, SSID Wi-Fi server yang tersimpan
menentukan menyambung ke mana.*

### How the segment fix evolved (v2.8–v2.11) / Sejarah perbaikan segmen

Written in order from a real case, so the steps are accurate:

1. **Finding.** The Home Phone automatically moved to a parent network on
   a different segment (192.168.100.x) when the server Wi-Fi signal
   (192.168.101.x) was weak. Commands failed 6 times with no clear reason.
2. **v2.8** added segment detection, an automatic rejoin attempt when a
   command arrives, and a clear "Home Phone is on the wrong network"
   failure message instead of silence.
3. **v2.9** made setup practical: **Use Current Network** fills the Wi-Fi
   name automatically, **Test Connection** checks the password during
   setup. The password is still typed once — Android forbids apps from
   reading saved Wi-Fi passwords.
4. **v2.10** added a network card at the top of **History** (green = same
   segment, orange = different segment, grey = unknown) and a network
   line on every command record.
5. **The real v2.10 test failed.** Android showed a "Connect to device?
   … Cancel | Connect" dialog that needs a human tap — fatal in an empty
   house. A code bug was also found: the join request still required
   `NET_CAPABILITY_INTERNET`, while this kind of network is local to the
   app.
6. **v2.11** removed that internet requirement and added **Register
   Server Network** (`WifiNetworkSuggestion`, approved once). The next
   real test showed a suggestion alone is **not strong enough** against a
   saved parent network: Android ranks saved networks above suggestions,
   and a manual connection counts as good enough, so the Home Phone was
   not pulled back.
7. **The decisive step**, proven on a Samsung Galaxy A11 (Android 12):
   turn off **Auto-connect** for that parent network only, on the Home
   Phone. The network is not forgotten and can still be joined manually;
   the Home Phone simply stops drifting away by itself.

*Ditulis runtut dari kejadian nyata supaya langkahnya akurat:*

1. *Temuan: HP Rumah otomatis pindah ke jaringan induk beda segmen
   (192.168.100.x) saat sinyal Wi-Fi server (192.168.101.x) lemah.
   Perintah gagal 6 kali tanpa sebab yang jelas.*
2. *v2.8: deteksi segmen, usaha menyambung kembali saat perintah datang,
   dan pesan gagal jelas "HP Rumah berada di jaringan yang salah".*
3. *v2.9: **Pakai Jaringan Saat Ini** mengisi nama Wi-Fi otomatis,
   **Uji Sambungan** memeriksa kata sandi saat pengaturan. Kata sandi
   tetap diketik sekali — Android melarang aplikasi membaca kata sandi
   Wi-Fi tersimpan.*
4. *v2.10: kartu jaringan di pojok atas **Riwayat** (hijau = satu
   segmen, oranye = beda segmen, abu = belum diketahui) dan baris
   jaringan pada tiap catatan perintah.*
5. *Uji nyata v2.10 gagal: dialog Android "Sambungkan ke perangkat? …
   Batal | Sambung" butuh ketukan orang — fatal di rumah kosong.
   Ditemukan juga bug kode: permintaan sambungan masih mensyaratkan
   `NET_CAPABILITY_INTERNET`, padahal jaringan cara ini lokal untuk
   aplikasi saja.*
6. *v2.11: syarat internet itu dibuang dan ada **Daftarkan Jaringan
   Server** (`WifiNetworkSuggestion`, persetujuan sekali). Uji nyata
   berikutnya: saran saja **tidak cukup kuat** melawan jaringan induk
   tersimpan — jaringan tersimpan dinilai Android lebih tinggi daripada
   saran, dan sambungan manual dianggap sudah cukup baik.*
7. *Langkah penentu, terbukti di Samsung Galaxy A11 (Android 12):
   matikan **Sambung otomatis** khusus jaringan induk itu di HP Rumah.
   Jaringannya tidak dilupakan dan tetap bisa disambung manual; HP Rumah
   hanya tidak kabur sendiri lagi.*

### Exact steps if your network is split / Langkah pasti bila beda segmen

1. Install the latest version on both phones (install over the old one;
   settings are kept).
2. Connect the Home Phone to the server Wi-Fi.
3. In the app on the Home Phone → Settings: tap **Use Current Network**,
   type the Wi-Fi password once, **Test Connection** must succeed, tap
   **Register Server Network**, approve the one-time Android approval if
   shown, then Save.
4. In the Home Phone Wi-Fi settings (Settings → Connections → Wi-Fi),
   tap the parent/different-segment network and turn off
   **Auto-connect** for that network only. Do not forget it.
5. Reconnect the Home Phone to the server Wi-Fi, open the app once so
   the receiver service runs, then lock the screen.
6. Send a command from My Phone without touching the Home Phone. It
   succeeds with no dialog and nobody at home.

1. *Pasang versi terbaru di kedua HP (pasang menimpa, pengaturan lama
   tetap).*
2. *Sambungkan HP Rumah ke Wi-Fi server.*
3. *Di aplikasi HP Rumah → Pengaturan: ketuk **Pakai Jaringan Saat Ini**,
   ketik kata sandi Wi-Fi sekali, **Uji Sambungan** harus berhasil,
   ketuk **Daftarkan Jaringan Server**, setujui persetujuan Android
   sekali bila muncul, lalu Simpan.*
4. *Di pengaturan Wi-Fi HP Rumah (Pengaturan → Sambungan → Wi-Fi), ketuk
   jaringan induk/beda segmen dan matikan **Sambung otomatis** khusus
   jaringan itu. Jangan lupakan jaringannya.*
5. *Sambungkan kembali HP Rumah ke Wi-Fi server, buka aplikasi sekali
   supaya layanan penerima jalan, lalu kunci layar.*
6. *Kirim perintah dari HP Saya tanpa menyentuh HP Rumah. Berhasil tanpa
   dialog dan tanpa orang di rumah.*

## ⚠️ Important warnings / Peringatan penting

- **One-time server password:** used once, **not stored**, sent only to
  your own server. Do this only on **your own home Wi-Fi** — never on
  public Wi-Fi. / *Kata sandi server sekali pakai, tidak disimpan, hanya
  ke servermu sendiri, hanya di Wi-Fi rumahmu sendiri.*
- **The Complete Setup Code is a password:** anyone who has it can turn
  your server on and off. Never share it. / *Kode Pengaturan Lengkap =
  kata sandi; siapa pun yang memegangnya bisa memberi perintah. Jangan
  dibagikan.*
- **Home Phone must stay charging**, battery **Unrestricted**, not swiped
  away. A permanently charging battery can swell — check it occasionally.
  / *HP Rumah harus selalu dicas, baterai Tidak dibatasi.*
- **Wake-on-LAN needs BIOS + OS support** and **wired Ethernet**.
  / *Wake-on-LAN butuh dukungan BIOS/OS dan kabel Ethernet.*
- **Shutdown is Linux/SSH only** (Windows: wake + status only).
  / *Fitur matikan hanya Linux/SSH.*

## Tested on / Sudah diuji di perangkat ini

- Home Phone / *HP Rumah*: Samsung Galaxy A11, Android 12
- My Phone / *HP Saya*: Poco X6 5G, Android 16
- Server: Debian 13, Intel H61 motherboard, Intel Core i3-3240

## Requirements / Yang dibutuhkan

- Server/PC with wired Ethernet that supports Wake-on-LAN
- Spare Android phone (7.0+) that stays at home, same Wi-Fi as the server,
  always charging, battery set to Unrestricted
- Your main Android phone (7.0+)
- Shutdown feature: Linux server with SSH. Wake/status also work for
  Windows PCs (see the tutorial).

## Requirements in detail / Syarat lengkap

Actually needed / *Yang benar-benar dibutuhkan*:

- **Two Android phones** — Home Phone stays at home, always charging, on
  the same Wi-Fi/network as the server; My Phone is the one you carry.
  / *Dua HP Android — HP Rumah tinggal di rumah, selalu dicas, Wi-Fi yang
  sama dengan server; HP Saya yang kamu bawa.*
- **One segment if at all possible** — keep the source Wi-Fi and the
  server on the same segment (see above). / *Satu segmen bila bisa —
  usahakan Wi-Fi sumber dan server satu segmen (lihat di atas).*
- **Server on wired LAN (Ethernet)** with **Wake-on-LAN enabled in BIOS
  and OS**. / *Server kabel LAN, Wake-on-LAN aktif di BIOS + OS.*
- **Internet connection** for relay via **ntfy.sh** — free, **no account**.
  / *Internet untuk relay ntfy.sh, gratis tanpa akun.*
- Shutdown only: **Linux server with SSH server installed** + server user
  password **once** during key installation (not stored).
  / *Khusus matikan: Linux + SSH server, kata sandi sekali pakai.*

**You do NOT need / TIDAK perlu:**

- ❌ Tailscale or any VPN / *Tailscale atau VPN apa pun*
- ❌ Cloudflare account or Tunnel / *Daftar Cloudflare*
- ❌ Any account at all / *Akun apa pun*
- ❌ Port forwarding
- ❌ Public IP (works behind CGNAT) / *IP publik*
- ❌ Root on your phone / *Root di HP*

## Install / Pasang

Download the APK from **Releases**, install it on both phones, and follow
the in-app Setup Guide: home phone first, then your phone.

Full from-scratch tutorial (Indonesian + English): [TUTORIAL.md](TUTORIAL.md)

## Build from source / Bangun dari source

No Gradle. You need JDK 17 and the Android SDK (platform android-34,
build-tools 35.0.0 — build-tools 34's d8 crashes on the JSch jar).

`build.sh` downloads JSch 0.2.26 from Maven Central and verifies its
SHA-256 before building.

```sh
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk
./build.sh
```

The first build creates a local signing keystore under `keystore/`
(git-ignored, never commit it) and writes its password to
`keystore/README.txt` on your machine only.

## Security notes / Catatan keamanan

- Treat the Complete Setup Code like a password: anyone who has it can
  control your server. Send it only to your own phone.
- The server password typed into "Install Key Automatically" is used once
  over your home network and is not stored. Do this only on your own Wi-Fi.
- Keep the home phone charging; a permanently charging battery can swell
  over time — check it occasionally.
- Some phone brands aggressively kill background apps. Set the home
  phone's battery for this app to Unrestricted and do not swipe it away.

## License / Lisensi

MIT — see [LICENSE](LICENSE). Bundled third-party library: JSch
(mwiede fork), BSD-3-Clause — see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
