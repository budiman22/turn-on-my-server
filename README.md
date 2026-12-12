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
- **Activity History**: the last 100 commands and their results (when the
  server was turned on/off, success or failure), stored only on each phone,
  with no secrets recorded. Result colors follow the server's final state:
  green = ON, red = OFF, orange = failed/rejected/no reply, gray = not
  confirmed yet. Tap **History** on the device card (My Phone) or
  on the main screen (Home Phone). / *Riwayat Aktivitas: 100 perintah
  terakhir beserta hasilnya (kapan server dinyalakan/dimatikan, berhasil
  atau gagal), tersimpan hanya di tiap HP, tanpa rahasia yang dicatat.
  Warna hasil mengikuti keadaan akhir server: hijau = NYALA, merah = MATI,
  oranye = gagal/ditolak/tidak ada balasan, abu = belum terkonfirmasi.
  Ketuk **Riwayat** di kartu perangkat (HP Saya) atau di layar utama
  (HP Rumah).*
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
