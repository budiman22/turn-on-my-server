# Turn On My Server — Tutorial Instalasi dari Nol
# Turn On My Server — Installation Tutorial from Scratch

Aplikasi ini menyalakan, mematikan, dan mengecek status server/PC di rumah dari mana saja,
tanpa VPN dan tanpa port forwarding. Cocok untuk internet CGNAT.
*This app turns your home server/PC on and off and checks its status from anywhere,
without a VPN and without port forwarding. It works behind CGNAT.*

Sejak v2.0 aplikasi punya **Panduan Pemasangan** langkah demi langkah di dalamnya:
muncul otomatis saat pertama dipasang, dan bisa dibuka lagi kapan pun dari
**Pengaturan → Panduan Pemasangan**. Tutorial ini mengikuti panduan itu persis.
Kalau aplikasi di-uninstall, pasang lagi dan ikuti panduannya dari awal — selesai.
*Since v2.0 the app has a built-in step-by-step **Setup Guide**: it appears
automatically on first install and can be reopened any time from
**Settings → Setup Guide**. This tutorial follows that guide exactly.
If you uninstall the app, just install it again and follow the guide.*

## Cara kerja / How it works

Sinyal untuk membangunkan komputer (Wake-on-LAN) hanya bisa dikirim dari dalam jaringan
rumah. Karena itu aplikasi ini memakai **HP cadangan yang tinggal di rumah** sebagai
perantara: HP kamu mengirim perintah lewat internet, HP di rumah menerimanya lalu
mengirim sinyal bangun ke server.
*The wake-up signal (Wake-on-LAN) can only be sent from inside the home network.
So this app uses a **spare phone that stays at home** as a relay: your phone sends the
command over the internet, the home phone receives it and wakes the server.*

Yang dibutuhkan / *You need:*
- Server/PC dengan kartu jaringan kabel (Ethernet) yang mendukung Wake-on-LAN
- HP Android cadangan yang selalu di rumah, terhubung Wi-Fi yang sama dengan server, selalu dicas
- HP Android utama yang kamu bawa
- *A server/PC with a wired Ethernet adapter that supports Wake-on-LAN*
- *A spare Android phone that stays at home, on the same Wi-Fi as the server, always charging*
- *Your main Android phone*

> ## ⚠️ Peringatan penting / Important warnings
>
> - **Kata sandi server sekali pakai:** kata sandi yang dimasukkan untuk
>   Temukan Server Otomatis / Pasang Kunci Otomatis hanya dipakai sekali,
>   **tidak disimpan**, dan hanya dikirim ke servermu sendiri. Lakukan hanya
>   di **Wi-Fi rumahmu sendiri** — jangan pernah di Wi-Fi umum.
> - **Kode Pengaturan Lengkap = kata sandi.** Siapa pun yang memegangnya bisa
>   memberi perintah menyalakan/mematikan servermu. Jangan bagikan ke orang
>   lain; kirim hanya ke HP utamamu sendiri.
> - **HP Rumah harus selalu dicas** dan baterai aplikasi diatur
>   **Tidak dibatasi / Unrestricted**, jangan di-swipe dari aplikasi terakhir.
>   Baterai yang dicas terus-menerus bisa menggelembung seiring waktu —
>   periksa sesekali.
> - **Wake-on-LAN butuh dukungan BIOS dan sistem operasi** serta server
>   terhubung **kabel Ethernet**. Wi-Fi pada server umumnya tidak bisa
>   dibangunkan.
> - **Fitur matikan hanya untuk Linux dengan SSH.** Untuk PC Windows,
>   nyalakan + cek status bisa, matikan tidak.
>
> - ***One-time server password:** the password entered for Find Server
>   Automatically / Install Key Automatically is used once, is **not
>   stored**, and is only sent to your own server. Do this only on **your
>   own home Wi-Fi** — never on public Wi-Fi.*
> - ***The Complete Setup Code is a password.** Anyone who has it can turn
>   your server on and off. Never share it with anyone; send it only to
>   your own main phone.*
> - ***The Home Phone must stay charging** with the app battery set to
>   **Unrestricted**, and must not be swiped away from recents. A permanently
>   charging battery can swell over time — check it occasionally.*
> - ***Wake-on-LAN needs BIOS and operating-system support** and the server
>   on a **wired Ethernet** connection. A server on Wi-Fi generally cannot
>   be woken.*
> - ***Shutdown is Linux/SSH only.** For Windows PCs, wake + status work,
>   shutdown does not.*

## Sudah diuji di perangkat ini / Tested on

- HP Rumah / *Home Phone*: Samsung Galaxy A11, Android 12
- HP Saya / *My Phone*: Poco X6 5G, Android 16
- Server: Debian 13, motherboard Intel H61, Intel Core i3-3240

*Perangkat lain umumnya juga bisa, terutama bila Wake-on-LAN didukung.
Other devices generally work too, as long as Wake-on-LAN is supported.*


## Syarat / Requirements

Yang benar-benar dibutuhkan hanya ini:

- **Dua HP Android**: HP Rumah tinggal di rumah, selalu dicas, terhubung
  Wi-Fi/jaringan yang sama dengan server; HP Saya yang kamu bawa.
- **Usahakan sebaik-baiknya Wi-Fi sumber dan server berada dalam satu
  segmen** (misalnya sama-sama 192.168.1.x). Satu segmen adalah susunan
  ideal: HP Rumah dan server saling menjangkau langsung. Bila jaringanmu
  terpaksa beda segmen (misalnya jaringan induk 192.168.100.x dan server
  di belakang router lain 192.168.101.x), aplikasi tetap bisa dipakai,
  tetapi ikuti langkah pengaman segmen di bagian Pemecahan masalah —
  itu jalan keluar untuk keadaan terpaksa, bukan susunan yang dianjurkan.
- **Server terhubung kabel LAN (Ethernet)** dengan **Wake-on-LAN aktif di
  BIOS dan sistem operasi** (lihat Bagian A).
- **Koneksi internet** untuk relay perintah lewat **ntfy.sh** — gratis dan
  **tanpa akun**.
- Khusus **fitur matikan**: server **Linux dengan SSH server terpasang**,
  plus kata sandi user server **sekali pakai** saat pemasangan kunci
  (tidak disimpan).

**TIDAK perlu:**

- ❌ Tailscale atau VPN apa pun
- ❌ Daftar Cloudflare / Cloudflare Tunnel
- ❌ Akun apa pun (tidak ada pendaftaran, tidak ada login)
- ❌ Port forwarding di router
- ❌ IP publik (jalan di internet CGNAT)
- ❌ Root di HP

*What you actually need is only this:*

- ***Two Android phones**: the Home Phone stays at home, always charging,
  on the same Wi-Fi/network as the server; My Phone is the one you carry.*
- ***Keep the source Wi-Fi and the server on one segment if at all
  possible** (for example both on 192.168.1.x). One segment is the ideal
  setup: the Home Phone and the server reach each other directly. If your
  network is unavoidably split across segments (for example a parent
  network on 192.168.100.x and the server behind another router on
  192.168.101.x), the app can still work, but follow the segment
  safeguards in Troubleshooting — they are a workaround for a forced
  situation, not the recommended setup.*
- ***Server on wired LAN (Ethernet)** with **Wake-on-LAN enabled in BIOS
  and OS** (see Part A).*
- ***An internet connection** for command relay via **ntfy.sh** — free and
  **no account needed**.*
- *For the **shutdown feature only**: a **Linux server with an SSH server
  installed**, plus the server user password **once** during key
  installation (not stored).*

***You do NOT need:***

- *❌ Tailscale or any VPN*
- *❌ A Cloudflare account / Cloudflare Tunnel*
- *❌ Any account at all (no sign-up, no login)*
- *❌ Port forwarding on your router*
- *❌ A public IP (works behind CGNAT)*
- *❌ Root on your phone*

---

## Bagian A — Siapkan server (sekali saja)
## Part A — Prepare the server (once)

### A1. Aktifkan Wake-on-LAN di BIOS
### A1. Enable Wake-on-LAN in the BIOS

1. Nyalakan server, masuk BIOS (biasanya tombol **Del** atau **F2** saat layar masih hitam).
2. Cari pengaturan bernama salah satu dari: **Wake on LAN**, **Power On by PCI-E**,
   **PCIE Wake Control**, atau **Wake Up Event**. Aktifkan (**Enabled**).
3. Bila ada **ErP** / **Deep Sleep** / **EuP**, matikan (**Disabled**) — fitur ini memutus
   daya siaga kartu jaringan dan membuat Wake-on-LAN gagal.
4. Simpan dan keluar (biasanya **F10**).

*1. Power on the server and enter the BIOS (usually **Del** or **F2** during the black screen).*
*2. Find a setting named **Wake on LAN**, **Power On by PCI-E**, **PCIE Wake Control**,
or **Wake Up Event**. Set it to **Enabled**.*
*3. If there is **ErP** / **Deep Sleep** / **EuP**, set it to **Disabled** — it cuts standby
power to the network card and breaks Wake-on-LAN.*
*4. Save and exit (usually **F10**).*

### A2. Aktifkan Wake-on-LAN di sistem operasi
### A2. Enable Wake-on-LAN in the operating system

#### Linux (Debian/Ubuntu)

```bash
sudo apt install ethtool
ip link            # cari nama kartu jaringan, mis. enp2s0 / eth0
sudo ethtool -s enp2s0 wol g
sudo ethtool enp2s0 | grep -i wake   # harus menunjukkan: Wake-on: g
```

Setting ini hilang setiap restart. Buat permanen dengan layanan kecil:
*This setting is lost on every restart. Make it permanent with a small service:*

```bash
sudo tee /etc/systemd/system/wol.service > /dev/null <<'EOF'
[Unit]
Description=Enable Wake-on-LAN
After=network.target

[Service]
Type=oneshot
ExecStart=/usr/sbin/ethtool -s enp2s0 wol g

[Install]
WantedBy=multi-user.target
EOF
sudo systemctl daemon-reload
sudo systemctl enable --now wol.service
```

Ganti `enp2s0` dengan nama kartu jaringanmu.
*Replace `enp2s0` with your network interface name.*

#### Windows

1. Device Manager → Network adapters → kartu Ethernet → Properties → Power Management:
   centang **Allow this device to wake the computer** dan
   **Only allow a magic packet to wake the computer**.
2. Tab Advanced: **Wake on Magic Packet** = Enabled.
3. Matikan **Fast Startup** (Control Panel → Power Options), karena Fast Startup
   sering memblokir Wake-on-LAN dari keadaan mati total.

*1. Device Manager → Network adapters → your Ethernet adapter → Properties →
Power Management: check **Allow this device to wake the computer** and
**Only allow a magic packet to wake the computer**.*
*2. Advanced tab: **Wake on Magic Packet** = Enabled.*
*3. Turn off **Fast Startup** (Control Panel → Power Options), as it often blocks
Wake-on-LAN from a full shutdown.*

Catatan: fitur **Matikan Server** saat ini dirancang untuk server Linux (SSH).
Di Windows, tombol nyalakan dan cek status tetap bekerja.
*Note: the **Turn Off** feature is currently designed for Linux servers (SSH).
On Windows, wake and status still work.*

### A3. Catat alamat server (atau biarkan aplikasi mengambilnya)
### A3. Note your server's addresses (or let the app fetch them)

Sejak v2.2 kamu tidak wajib mencatat alamat-alamat ini manual: di Langkah 4
panduan ada tombol **Temukan Server Otomatis** yang memindai Wi-Fi rumah,
lalu membaca MAC, IP, dan broadcast dari dalam server setelah kamu masuk
sekali dengan kata sandi server. Bagian ini tetap berguna sebagai cara manual
dan untuk memeriksa hasil otomatisnya.
*Since v2.2 you do not have to note these addresses manually: Step 4 of the
guide has a **Find Server Automatically** button that scans the home Wi-Fi
and reads the MAC, IP, and broadcast from inside the server after you log in
once with the server password. This section remains useful as the manual way
and for checking the automatic result.*


- **MAC address** kartu jaringan server (Linux: `ip link`, Windows: `ipconfig /all`).
  Contoh format: `AA:BB:CC:DD:EE:FF`
- **IP server** di jaringan rumah, contoh `192.168.1.104`
  (sebaiknya IP tetap / DHCP reservation di router).
- **Broadcast IP**: IP server dengan angka terakhir diganti 255,
  contoh `192.168.1.255`. Di panduan aplikasi, kolom ini terisi otomatis dari IP server.

- ***MAC address** of the server's network card (Linux: `ip link`, Windows: `ipconfig /all`).*
- ***Server IP** on the home network, e.g. `192.168.1.104`
  (a fixed IP / DHCP reservation in the router is recommended).*
- ***Broadcast IP**: the server IP with the last number replaced by 255, e.g. `192.168.1.255`.
  In the app guide this field is filled in automatically from the server IP.*

---

## Bagian B — Ikuti Panduan Pemasangan di aplikasi
## Part B — Follow the in-app Setup Guide

Pasang APK **Turn On My Server** di kedua HP. Saat pertama dibuka, **Panduan
Pemasangan** muncul otomatis. Alur utamanya (sejak v2.4): **atur HP Rumah sampai
selesai → salin satu Kode Pengaturan Lengkap → tempel di HP Saya → uji
terkoneksi**. Di HP Saya tidak ada pengaturan server yang perlu diketik.
Urutan langkahnya:
*Install the **Turn On My Server** APK on both phones. On first launch the
**Setup Guide** appears automatically. The main flow (since v2.4): **set up the
Home Phone completely → copy one Complete Setup Code → paste it on My Phone →
test the connection**. On My Phone there are no server settings to type.
The steps are:*

### Langkah 1 — Pilih bahasa
### Step 1 — Choose your language

Bahasa Indonesia atau English; langsung berlaku dan bisa diganti lagi di Pengaturan.
*Indonesian or English; applies immediately and can be changed later in Settings.*

### Langkah 2 — Peran HP ini
### Step 2 — This phone's role

- **HP Saya** (*My Phone*): HP yang kamu bawa, untuk mengirim perintah.
- **HP Rumah** (*Home Phone*): HP cadangan di rumah, terhubung Wi-Fi yang sama
  dengan server dan selalu dicas, yang menjalankan perintah ke server.

- ***My Phone**: the phone you carry, for sending commands.*
- ***Home Phone**: a spare phone at home, on the same Wi-Fi as the server and
  always charging, which runs the commands on the server.*

![Langkah 2 — pilih peran HP](docs/step1-home-phone.svg)

### Langkah 3 — Samakan kedua HP (Kode Pengaturan Lengkap)
### Step 3 — Match both phones (Complete Setup Code)

Satu kode membawa **semuanya**: pasangan kedua HP plus nama perangkat, MAC
server, IP server, broadcast IP, dan user SSH. Arahnya selalu satu: **kode
disalin dari HP Rumah setelah pengaturannya selesai, ditempel di HP Saya**.
*One code carries **everything**: the phone pairing plus the device name,
server MAC, server IP, broadcast IP, and SSH user. The direction is always
the same: **copy the code from the Home Phone after its setup is finished,
paste it on My Phone**.*

- Di **HP Rumah**: langkah ini hanya pemberitahuan. Selesaikan dulu Langkah 4
  (pengaturan server) dan Langkah 5 (kunci matikan + layanan); di **langkah
  terakhir** ada tombol hijau **Salin Kode Pengaturan Lengkap**. Ketuk tombol
  itu, lalu kirim kodenya ke HP utama (misalnya chat ke diri sendiri).
- Di **HP Saya**: tempel kode itu di kolom **Tempel kode pengaturan lengkap**,
  lalu ketuk **Terapkan Kode**. Nama perangkat, MAC, IP, broadcast, dan user
  SSH terisi sendiri semuanya — Langkah 4 di HP Saya berubah menjadi ringkasan
  konfirmasi, tinggal periksa lalu lanjut ke uji koneksi.
- Langkah ini bisa dilewati dulu di HP Saya, tapi perintah belum akan bekerja
  dan pengaturan server harus diketik sendiri di Langkah 4 (kode bisa ditempel
  menyusul dari **Pengaturan → Samakan Kedua HP**).

- *On the **Home Phone**: this step is just a notice. Finish Step 4 (server
settings) and Step 5 (turn-off key + service) first; at the **final step**
there is a green **Copy Complete Setup Code** button. Tap it and send the code
to your main phone (for example via a chat to yourself).*
- *On **My Phone**: paste the code into **Paste the complete setup code** and
tap **Apply Code**. The device name, MAC, IP, broadcast, and SSH user all fill
in by themselves — Step 4 on My Phone becomes a confirmation summary; just
check it and continue to the connection test.*
- *This step can be skipped for now on My Phone, but commands will not work yet
and the server settings must be typed by hand in Step 4 (the code can be
pasted later from **Settings → Match Both Phones**).*

Kode dilindungi pemeriksaan kesalahan (checksum): bila salin-tempelnya rusak
atau terpotong, aplikasi menolaknya dan memintamu menyalin ulang secara utuh.
Kode pasangan lama dari versi sebelum v2.4 tetap diterima, tapi hanya
menyamakan pasangan kedua HP — pengaturan servernya tetap harus diisi.
Jangan bagikan kode ini ke orang lain — siapa pun yang memilikinya bisa
menyalakan/mematikan servermu. Topik dan kunci rahasia di balik kode itu dibuat
otomatis oleh aplikasi; kamu tidak perlu membuat atau mengingat kata sandi apa pun.
*The code has an error check (checksum): if the copy-paste is damaged or cut
off, the app rejects it and asks you to copy the whole code again. Old pairing
codes from versions before v2.4 are still accepted, but they only match the
phones — the server settings still have to be filled in. Never share this code
— anyone who has it can turn your server on and off. The topic and secret key
behind the code are created automatically by the app; you do not need to create
or remember any password.*

![Langkah 3 — Kode Pengaturan Lengkap](docs/step3-setup-code.svg)

### Langkah 4 — Pengaturan server
### Step 4 — Server settings

Di **HP Saya** yang sudah menempel Kode Pengaturan Lengkap di Langkah 3,
langkah ini hanya **ringkasan konfirmasi**: nama perangkat, MAC, IP, broadcast,
dan user SSH ditampilkan sudah terisi — periksa, lalu ketuk **Lanjut** ke uji
koneksi (tombol **Ubah manual** tersedia bila perlu). Penjelasan di bawah ini
untuk **HP Rumah**, dan untuk HP Saya yang melewati kode.
*On **My Phone** after pasting the Complete Setup Code in Step 3, this step is
just a **confirmation summary**: device name, MAC, IP, broadcast, and SSH user
are shown already filled in — check them and tap **Next** to the connection
test (a **Change manually** button is there if needed). The explanation below
is for the **Home Phone**, and for My Phone if the code was skipped.*

Cara utama — **Temukan Server Otomatis** (sejak v2.2), tanpa mengetik alamat:
*Main way — **Find Server Automatically** (since v2.2), no typing addresses:*

1. Ketuk **Temukan Server Otomatis**. Aplikasi memindai Wi-Fi rumah mencari
   perangkat yang SSH-nya (port 22) terbuka, lalu menampilkan daftarnya
   (IP dan nama perangkat bila diketahui). Ketuk servermu. Bila tidak
   ditemukan, kamu tetap bisa mengetik IP server manual.
2. Masukkan nama user dan kata sandi server sekali, baca keterangan dan
   peringatannya, lalu ketuk **Ambil Sekarang**. Aplikasi masuk ke servermu
   sendiri lewat jaringan rumah dan membaca MAC address, IP, alamat
   broadcast, dan nama server, lalu mengisi kolom-kolomnya untukmu.
   Kata sandi hanya dipakai sekali — tidak disimpan, tidak dikirim ke mana
   pun selain servermu — dan lakukan hanya di Wi-Fi rumahmu sendiri.
3. Di **HP Rumah**, centang **Sekalian pasang kunci matikan sekarang**
   (sudah tercentang) supaya kunci SSH Langkah 5 ikut terpasang dalam sekali
   masuk kata sandi yang sama. Di HP Saya hanya data yang diambil, tanpa
   pasang kunci.

Kenapa MAC diambil lewat login server? Android membatasi aplikasi membaca
MAC address perangkat lain di jaringan, jadi MAC tidak bisa dipindai langsung
dari HP — membacanya dari dalam server adalah cara yang persis dan aman.

*1. Tap **Find Server Automatically**. The app scans the home Wi-Fi for
devices with SSH (port 22) open and lists them (IP and device name when
known). Tap your server. If none is found, you can still type the server IP
manually.
2. Enter your server username and password once, read the explanation and
warning, then tap **Fetch Now**. The app logs in to your own server over your
home network and reads its MAC address, IP, broadcast address, and name, then
fills in the fields for you. The password is used only once — not stored, not
sent anywhere except to your own server — and only do this on your own home
Wi-Fi.
3. On the **Home Phone**, keep **Also install the turn-off key now** checked
so the Step 5 SSH key is installed in the same one-time login. On My Phone
only the data is fetched, no key installation.

Why is the MAC read via a server login? Android restricts apps from reading
other devices' MAC addresses on the network, so the MAC cannot be scanned
directly from the phone — reading it from inside the server is the exact and
safe way.*

Cara manual (alternatif): isi nama perangkat (bebas), MAC server, IP server,
broadcast IP (terisi otomatis dari IP server, tetap bisa diubah), dan user
SSH. Kolom yang belum diatur tampil kosong dengan petunjuk contoh samar
("Contoh: …") — itu hanya contoh, bukan nilai yang sudah terisi. Panduan
memeriksa format MAC dan IP; isian yang salah tidak bisa lanjut. Di HP Saya
yang mengetik manual, pakai nilai yang persis sama dengan di HP Rumah.
*Manual way (alternative): fill in the device name (anything), server MAC,
server IP, broadcast IP (auto-filled from the server IP, still editable), and
SSH user. Fields that are not set yet appear empty with a faint example hint
("Example: …") — that is only an example, not a filled-in value. The guide
checks the MAC and IP formats; invalid values cannot continue. On My Phone
typing manually, use exactly the same values as on the Home Phone.*

![Langkah 4 — Temukan Server Otomatis](docs/step2-find-server.svg)

### Langkah 5 — Persiapan HP Rumah (khusus mode HP Rumah)
### Step 5 — Home Phone preparation (Home Phone mode only)

Di atas ada bagian **Izinkan jalan terus**: ketuk tombol pengecualian hemat
baterai dan izinkan, sampai muncul tanda **✓ Baterai sudah Tidak dibatasi**.
Periksa juga Pengaturan HP → Aplikasi → Turn On My Server → Baterai: pilih
**Tidak dibatasi** (*Unrestricted*). Tanpa ini Android bisa menidurkan layanan
saat layar mati. Jangan swipe-kill aplikasinya.
Lalu dua sub-langkah bernomor, masing-masing bertanda ✓ bila sudah selesai:

1. **Pasang kunci matikan** (server Linux). Bila di Langkah 4 kamu sudah
   memakai **Temukan Server Otomatis** dengan centang pasang kunci, di sini
   sudah ada tanda **✓ Kunci sudah terpasang** — langsung lanjut ke sub-langkah
   2. Bila belum, ketuk tombol hijau **Pasang Kunci Otomatis**, baca keterangan
   dan peringatannya, masukkan nama user dan kata sandi servermu, lalu ketuk
   **Pasang Sekarang**. Aplikasi masuk ke servermu sendiri lewat jaringan rumah
   sekali itu saja, membuat kunci bila belum ada, dan memasang semuanya sendiri:
   public key di `~/.ssh/authorized_keys` dengan pembatas hanya-boleh-poweroff
   (forced command) plus izin poweroff tanpa password lewat sudoers. Kata sandi
   hanya dipakai sekali untuk pemasangan ini — tidak disimpan, tidak dikirim ke
   mana pun selain servermu — dan lakukan hanya di Wi-Fi rumahmu sendiri, jangan
   di Wi-Fi umum. Setelah terpasang aplikasi tidak lagi membutuhkan kata sandi
   itu, dan tanda ✓ muncul (tombolnya berubah jadi **Pasang ulang**, aman
   diulang: kunci yang sudah terpasang tidak akan diduplikat).
   Cara manual tersembunyi di balik bagian tertutup **Cara manual (hanya untuk
   yang paham terminal)** — ketuk untuk membukanya, lalu ketuk **Buat Kunci
   SSH** dan jalankan dua perintah yang ditampilkan di server, masing-masing ada
   tombol **Salin Perintah**: Perintah 1 memasang public key di
   `~/.ssh/authorized_keys` dengan pembatas hanya-boleh-poweroff (forced
   command); Perintah 2 mengizinkan poweroff tanpa password lewat sudoers.
   Dengan pembatas ini kunci di HP rumah hanya bisa mematikan server, tidak bisa
   dipakai masuk atau menjalankan perintah lain. Server Windows: lewati
   sub-langkah ini.
2. **Mulai layanan penerima.** Ketuk **Mulai Layanan Penerima** sampai muncul
   tanda **✓ Layanan penerima sedang jalan**. Notifikasi tetap akan muncul; HP
   rumah siap menerima perintah. Selalu dicas ya.

*At the top is **Allow running continuously**: tap the battery-exemption button
and allow it, until **✓ Battery is already Unrestricted** appears. Also check
phone Settings → Apps → Turn On My Server → Battery: choose **Unrestricted**.
Without this, Android may put the service to sleep when the screen is off. Do
not swipe-kill the app. Then two numbered sub-steps, each marked ✓ when done:*
*1. **Install the turn-off key** (Linux server). If in Step 4 you already used
**Find Server Automatically** with the install-key option checked, you will see
**✓ Key already installed** here — just continue to sub-step 2. Otherwise tap
the green **Install Key Automatically** button, read the explanation and
warning, enter your server username and password, then tap **Install Now**. The
app logs in to your own server over your home network just that once, creates
the key if needed, and installs everything itself: the public key in
`~/.ssh/authorized_keys` restricted to poweroff only (forced command) plus
passwordless poweroff via sudoers. The password is used only once for this
installation — it is not stored and is not sent anywhere except to your own
server — and only do this on your own home Wi-Fi, never on public Wi-Fi. After
installation the app no longer needs that password and the ✓ appears (the
button becomes **Install again**; safe to repeat, an already-installed key is
not duplicated). The manual way is hidden behind the collapsed **Manual way
(only if you know the terminal)** section — tap to open it, then tap **Create
SSH Key** and run the two commands shown on the server, each with a **Copy
Command** button: command 1 installs the public key in `~/.ssh/authorized_keys`
restricted to poweroff only (forced command); command 2 allows passwordless
poweroff via sudoers. With this restriction the key can only power the server
off, nothing else. Windows server: skip this sub-step.*
*2. **Start the receiver service.** Tap **Start Receiver Service** until
**✓ Receiver service is running** appears. A persistent notification appears;
the home phone is ready to receive commands. Keep it charging.*

### Langkah terakhir — Uji koneksi
### Final step — Test the connection

- Di **HP Saya**: ketuk **Cek Status**. Bila HP Rumah membalas (server NYALA atau
  MATI), semuanya terkoneksi dan pemasangan selesai. Bila belum dibalas, panduan
  menampilkan petunjuk pemeriksaan; perbaiki lalu ketuk Cek Status lagi.
- Di **HP Rumah**: panduan menunjukkan layanan berjalan atau belum, dan ada
  bagian **Salin kode untuk HP Saya** dengan tombol hijau **Salin Kode
  Pengaturan Lengkap**. Salin kodenya, kirim ke HP utama, tempel di HP Saya
  (Langkah 3 di sana), lalu uji koneksi dari HP Saya. Kode yang sama juga bisa
  disalin kapan pun dari **Pengaturan → Samakan Kedua HP**.
- Setelah selesai, coba juga: matikan server dari aplikasi, tunggu semenit, lalu
  ketuk tombol power besar untuk menyalakannya lagi. Uji pula saat layar HP rumah
  mati beberapa menit — perintah harus tetap dibalas.

- *On **My Phone**: tap **Check Status**. If the Home Phone replies (server ON or
OFF), everything is connected and setup is complete. If there is no reply yet,
the guide shows what to check; fix it and tap Check Status again.*
- *On the **Home Phone**: the guide shows whether the service is running, plus
a **Copy the code for My Phone** section with a green **Copy Complete Setup
Code** button. Copy the code, send it to your main phone, paste it on My Phone
(Step 3 there), then test the connection from My Phone. The same code can also
be copied any time from **Settings → Match Both Phones**.*
- *Afterwards also try: turn the server off from the app, wait a minute, then tap
the big power button to turn it back on. Also test with the home phone's screen
off for a few minutes — commands should still be answered.*

![Tombol daya — server online](docs/step4-power-button.svg)

---


## Riwayat Aktivitas
## Activity History

Ketuk tombol **Riwayat** di sisi kanan kartu perangkat di layar utama HP Saya
(di HP Rumah tombolnya ada di layar utama, di bawah tombol layanan) untuk
melihat catatan perintah terakhir beserta waktu dan hasilnya: kapan server
dinyalakan atau dimatikan, dan berhasil atau gagal. Di HP Saya yang dicatat
adalah perintah yang kamu kirim (Nyalakan/Matikan/Cek Status) dan balasannya;
di HP Rumah yang dicatat adalah perintah yang diterima dan hasil
pelaksanaannya, termasuk perintah yang ditolak karena tanda tangannya tidak
sah. Catatan tersimpan hanya di HP itu sendiri, maksimal 100 catatan
terakhir, dan tidak memuat rahasia apa pun (tanpa kode pengaturan, kunci,
atau kata sandi). Warna hasilnya mengikuti keadaan akhir server: **hijau**
server NYALA, **merah** server MATI, **oranye** gagal/ditolak/tidak ada
balasan, **abu** belum terkonfirmasi. Tombol **Hapus Riwayat** di bagian
bawah layar riwayat menghapus semua catatan di HP itu.

*Tap the **History** button on the right side of the device card on My
Phone's main screen (on the Home Phone the button is on the main screen,
below the service button) to see a log of recent commands with their time
and result: when the server was turned on or off, and whether it succeeded.
On My Phone it records the commands you send (Turn On/Turn Off/Check Status)
and their replies; on the Home Phone it records commands received and how
they were carried out, including commands rejected for an invalid signature.
Records are stored only on that phone, at most the last 100, and contain no
secrets (no setup code, keys, or passwords). Result colors follow the
server's final state: **green** server ON, **red** server OFF, **orange**
failed/rejected/no reply, **gray** not confirmed yet. The **Clear History**
button at the bottom of the history screen deletes all records on that
phone.*

---

## Pasang ulang / ganti HP
## Reinstalling / changing phones

Uninstall bukan masalah: pasang lagi, ikuti Panduan Pemasangan dari awal.
Dua hal yang perlu diulang persis seperti pemasangan pertama:
*Uninstalling is fine: install again and follow the Setup Guide from the start.
Two things must be redone exactly as on first install:*

1. **Kode Pengaturan Lengkap** — atur HP Rumah sampai selesai, salin kodenya,
   tempel di HP Saya; semua pengaturan terisi lagi dalam sekali tempel.
   Bila HP Rumah yang diganti, kode barunya berasal dari HP Rumah yang baru.
2. **Kunci SSH** (bila HP Rumah di-uninstall/diganti) — ketuk
   **Pasang Kunci Otomatis** lagi di panduan (atau jalankan dua perintah
   manualnya); kunci lama di server boleh dihapus dari `~/.ssh/authorized_keys`.

*1. **Complete Setup Code** — set up the Home Phone completely, copy its code,
paste it on My Phone; all settings fill in again in one paste. If the Home
Phone was replaced, the new code comes from the new Home Phone.*
*2. **SSH key** (if the Home Phone was uninstalled/replaced) — tap
**Install Key Automatically** again in the guide (or run the two manual
commands); the old key can be removed from `~/.ssh/authorized_keys` on the server.*

## Pemecahan masalah / Troubleshooting

- **Cek Status tidak dibalas.** Pastikan layanan di HP rumah berjalan (notifikasi
  tetap ada), kedua HP sudah memakai Kode Pengaturan Lengkap yang sama, dan HP
  rumah terhubung internet.
  *Make sure the home-phone service is running (persistent notification),
  both phones use the same Complete Setup Code, and the home phone is online.*
- **Kode ditolak / tidak valid.** Salin-tempelnya rusak atau terpotong
  (pemeriksaan checksum gagal). Salin ulang kodenya secara utuh dari HP Rumah
  (**Pengaturan → Salin Kode Pengaturan Lengkap**) lalu tempel lagi.
  *The copy-paste is damaged or cut off (checksum check failed). Copy the whole
  code again from the Home Phone (**Settings → Copy Complete Setup Code**) and
  paste it once more.*
- **Perintah terlambat saat layar HP rumah mati.** Baterai aplikasi belum
  "Tidak dibatasi", atau merek HP agresif membunuh aplikasi latar belakang
  (Xiaomi/Oppo/Vivo/dll.: aktifkan juga "Mulai otomatis" / autostart untuk
  aplikasi ini). HP rumah sebaiknya selalu dicas.
  *The app battery setting is not Unrestricted yet, or the phone brand aggressively
  kills background apps (Xiaomi/Oppo/Vivo etc.: also enable autostart for this app).
  Keep the home phone charging.*
- **Server tidak bangun.** Cek lagi Bagian A (BIOS + sistem operasi), pastikan
  MAC dan broadcast benar, HP rumah dan server satu jaringan (bukan beda subnet),
  dan kabel Ethernet server terhubung. Lampu LAN di belakang server yang menyala
  saat mati adalah tanda kartu jaringan mendapat daya siaga.
  *Recheck Part A (BIOS + OS), verify MAC and broadcast, make sure the home phone
  and server are on the same network (not different subnets), and the server's
  Ethernet cable is connected. A lit LAN LED while the server is off means the
  network card has standby power.*
- **Matikan gagal.** Kunci publik belum terpasang dengan benar di server, atau
  izin sudo poweroff belum dibuat (Langkah 5 sub-langkah 1 — coba
  **Pasang Kunci Otomatis** lagi, aman diulang). Lihat log di aplikasi HP rumah.
  *The public key is not installed correctly on the server, or the sudo poweroff
  permission is missing (Step 5 sub-step 1 — try **Install Key Automatically** again,
  it is safe to repeat). Check the log in the home-phone app.*
- **Pasang Kunci Otomatis gagal.** Pesan di dialog menunjukkan sebabnya: kata
  sandi salah, server tidak terjangkau (server mati / beda Wi-Fi / IP salah),
  atau sudo ditolak (user tidak diizinkan sudo — coba user yang bisa sudo atau
  cara manual). Kata sandi tidak pernah disimpan, jadi aman mencoba lagi.
  *The dialog message shows the cause: wrong password, server unreachable
  (server off / different Wi-Fi / wrong IP), or sudo refused (user may not use
  sudo — try a sudo-capable user or the manual way). The password is never
  stored, so retrying is safe.*

- **Temukan Server Otomatis tidak menemukan server.** Pastikan server
  menyala dan SSH di server berjalan (Linux: `sudo systemctl status ssh`),
  dan HP ini terhubung Wi-Fi rumah yang sama dengan server (bukan data
  seluler, bukan Wi-Fi tamu yang terisolasi). Pindaian hanya mencari port SSH
  yang terbuka di subnet Wi-Fi HP ini. Bila tetap tidak ditemukan, ketik IP
  server manual di dialog yang sama, atau isi kolom-kolomnya manual.
  *Make sure the server is on and SSH is running on it (Linux:
  `sudo systemctl status ssh`), and this phone is on the same home Wi-Fi as
  the server (not mobile data, not an isolated guest Wi-Fi). The scan only
  looks for open SSH ports on this phone's Wi-Fi subnet. If it is still not
  found, type the server IP manually in the same dialog, or fill in the
  fields manually.*

## Keamanan / Security

- Perintah ditandatangani digital (HMAC) dan kata sandi tidak pernah dikirim;
  perintah lama tidak bisa diputar ulang.
- Kunci SSH di HP rumah terkunci hanya untuk poweroff.
- Kata sandi server untuk Temukan Server Otomatis / Pasang Kunci Otomatis
  hanya dipakai sekali, tidak disimpan, dan hanya dikirim ke servermu sendiri
  di jaringan rumah.
- Jangan bagikan Kode Pengaturan Lengkap atau kunci apa pun.
- *Commands are digitally signed (HMAC) and the password is never sent;
  old commands cannot be replayed.*
- *The SSH key on the home phone is restricted to poweroff only.*
- *The server password for Find Server Automatically / Install Key
  Automatically is used only once, is not stored, and is only sent to your
  own server on your home network.*
- *Never share your Complete Setup Code or any keys.*

- **HP Rumah pindah ke jaringan lain (v2.8).** Bila HP Rumah otomatis
  pindah ke Wi-Fi lain (segmen berbeda dari server), perintah bisa
  gagal karena paket bangun tidak menyeberangi segmen. Isi sekali
  **Nama WiFi server + kata sandinya** di Pengaturan HP Rumah: aplikasi
  akan menyambung kembali ke WiFi server sendiri saat perintah datang,
  tanpa melupakan jaringan lain. Bila tetap gagal, HP Saya menampilkan
  pesan HP Rumah berada di jaringan yang salah. Android dapat meminta
  persetujuan sekali di awal; fitur ini butuh Android 10 atau lebih baru.
  *If the Home Phone drifts onto another Wi-Fi (a different segment
  than the server), commands can fail because the wake packet does not
  cross segments. Fill in the **server Wi-Fi name + password** once in
  Home Phone Settings: the app rejoins the server Wi-Fi by itself when
  a command arrives, without forgetting other networks. If it still
  fails, My Phone shows that the Home Phone is on the wrong network.
  Android may ask for approval once at the start; this needs Android
  10 or newer.*

- **Mengatur WiFi server tanpa mengetik nama (v2.9).** Di HP Rumah:
  sambungkan HP ke WiFi server seperti biasa, buka Pengaturan, ketuk
  **Pakai Jaringan Saat Ini** — nama WiFi terisi sendiri. Ketik kata
  sandi WiFi sekali (Android tidak mengizinkan aplikasi membaca kata
  sandi tersimpan), ketuk **Uji Sambungan** untuk memastikan benar,
  lalu Simpan. Android mungkin meminta izin sekali untuk membaca nama
  WiFi; izin itu hanya untuk nama jaringan, bukan melacak lokasi.
  *Set up the server Wi-Fi without typing its name (v2.9). On the Home
  Phone: connect the phone to the server Wi-Fi as usual, open
  Settings, tap **Use Current Network** — the Wi-Fi name fills in by
  itself. Type the Wi-Fi password once (Android does not let apps read
  saved Wi-Fi passwords), tap **Test Connection** to make sure it is
  right, then Save. Android may ask once for permission to read the
  Wi-Fi name; that permission is only for the network name, not for
  location tracking.*

- **Melihat jaringan HP Rumah di Riwayat (v2.10).** Buka
  **Riwayat**: di pojok atas ada keterangan jaringan HP Rumah saat
  ini, misalnya "WiFi Server · 192.168.101.x". Titik hijau artinya
  satu segmen dengan server (perintah bisa sampai), oranye artinya
  beda segmen (HP Rumah sedang di jaringan lain), abu artinya belum
  diketahui atau tidak terbaca. Di HP Saya keterangan itu adalah
  jaringan HP Rumah terakhir yang diketahui dari balasan perintah.
  Setiap catatan perintah juga menyebut jaringan HP Rumah saat
  perintah datang, dan bila aplikasi menyambung kembali ke WiFi
  server sendiri, itu tercatat juga.
  *See the Home Phone network in History (v2.10). Open **History**:
  at the top there is a note of the Home Phone's current network,
  for example "WiFi Server · 192.168.101.x". A green dot means the
  same segment as the server (commands can get through), orange
  means a different segment (the Home Phone is on another network),
  grey means not known yet or unreadable. On My Phone the note is
  the Home Phone network last known from a command reply. Each
  command record also names the Home Phone network when the command
  arrived, and if the app rejoined the server Wi-Fi by itself, that
  is recorded too.*

- **HP Rumah kabur ke jaringan beda segmen — sejarah perbaikan
  v2.8–v2.11 dan langkah pastinya.** Ini ditulis runtut dari kejadian
  nyata supaya langkahnya akurat, bukan tebakan.

  *Temuan:* HP Rumah otomatis pindah ke jaringan induk beda segmen
  (misalnya 192.168.100.x) saat sinyal Wi-Fi server (misalnya
  192.168.101.x) lemah. Broadcast Wake-on-LAN tidak menyeberangi
  segmen, jadi perintah gagal 6 kali tanpa sebab yang jelas.

  *Penjelasan segmen:* bila HP Rumah dan server masih satu segmen,
  SSID apa pun di segmen itu tidak masalah. Beda segmen, perintah
  tidak sampai. Segmen menentukan perlu menyambung kembali atau
  tidak; SSID Wi-Fi server yang tersimpan menentukan menyambung ke
  mana. **Susunan ideal tetap satu segmen** (lihat Syarat); langkah
  di bawah adalah jalan keluar bila terpaksa beda segmen.

  *v2.8:* aplikasi mendeteksi segmen HP Rumah, berusaha menyambung
  kembali ke Wi-Fi server saat perintah datang, dan bila tetap gagal
  HP Saya menampilkan pesan jelas "HP Rumah berada di jaringan yang
  salah", tidak diam. *v2.9:* tombol **Pakai Jaringan Saat Ini**
  mengisi nama Wi-Fi otomatis dan **Uji Sambungan** memeriksa kata
  sandi saat pengaturan; kata sandi tetap diketik sekali karena
  Android melarang aplikasi membaca kata sandi Wi-Fi tersimpan.
  *v2.10:* kartu jaringan di pojok atas **Riwayat** (hijau = satu
  segmen, oranye = beda segmen, abu = belum diketahui) dan baris
  jaringan pada tiap catatan perintah.

  *Uji nyata v2.10 gagal:* Android menampilkan dialog "Sambungkan ke
  perangkat? … Batal | Sambung" yang butuh ketukan orang — fatal di
  rumah kosong. Ditemukan juga bug kode: permintaan sambungan masih
  mensyaratkan `NET_CAPABILITY_INTERNET`, padahal jaringan cara ini
  lokal untuk aplikasi saja.

  *v2.11:* syarat internet itu dibuang, dan tombol **Daftarkan
  Jaringan Server** mendaftarkan Wi-Fi server sebagai jaringan saran
  sistem (`WifiNetworkSuggestion`, persetujuan sekali). Uji nyata
  berikutnya: saran saja **tidak cukup kuat** melawan jaringan induk
  yang tersimpan — jaringan tersimpan dinilai Android lebih tinggi
  daripada saran, dan sambungan manual dianggap sudah cukup baik,
  jadi HP Rumah tidak ditarik kembali.

  *Langkah penentu, terbukti berhasil* di Samsung Galaxy A11
  Android 12: di HP Rumah, matikan **Sambung otomatis** khusus untuk
  jaringan induk itu (Pengaturan → Sambungan → Wi-Fi → ketuk jaringan
  induk → matikan Sambung otomatis). Jaringannya **tidak dilupakan**
  dan tetap bisa disambung manual kapan pun; HP Rumah hanya tidak
  kabur sendiri lagi dari Wi-Fi server.

  *Langkah pasti lengkap:*
  1. Pasang versi terbaru di kedua HP (pasang menimpa, pengaturan
     lama tetap).
  2. Sambungkan HP Rumah ke Wi-Fi server.
  3. Di aplikasi HP Rumah → Pengaturan: ketuk **Pakai Jaringan Saat
     Ini**, ketik kata sandi Wi-Fi sekali, **Uji Sambungan** harus
     berhasil, ketuk **Daftarkan Jaringan Server**, setujui
     persetujuan Android sekali bila muncul, lalu Simpan.
  4. Di pengaturan Wi-Fi HP Rumah, matikan **Sambung otomatis**
     khusus jaringan induk/beda segmen yang membuat HP Rumah kabur.
  5. Sambungkan kembali HP Rumah ke Wi-Fi server, buka aplikasi
     sekali supaya layanan penerima jalan, lalu kunci layar.
  6. Kirim perintah dari HP Saya tanpa menyentuh HP Rumah. Berhasil
     tanpa dialog dan tanpa orang di rumah.

  *Home Phone drifting to a different segment — the v2.8–v2.11 fix
  history and the exact steps, written in order from a real case so
  the steps are accurate, not guessed.*

  *Finding: the Home Phone automatically moved to a parent network on
  a different segment (for example 192.168.100.x) when the server
  Wi-Fi signal (for example 192.168.101.x) was weak. Wake-on-LAN
  broadcast does not cross segments, so commands failed 6 times with
  no clear reason.*

  *Segments explained: if the Home Phone and server are still on one
  segment, any SSID on that segment is fine. On different segments,
  commands do not get through. The segment decides whether a rejoin
  is needed; the saved server Wi-Fi SSID decides where to rejoin.
  **One segment remains the ideal setup** (see Requirements); the
  steps below are the workaround when different segments are forced.*

  *v2.8: the app detects the Home Phone segment, tries to rejoin the
  server Wi-Fi when a command arrives, and if that still fails My
  Phone shows a clear "Home Phone is on the wrong network" message
  instead of silence. v2.9: **Use Current Network** fills the Wi-Fi
  name automatically and **Test Connection** checks the password
  during setup; the password is still typed once because Android
  forbids apps from reading saved Wi-Fi passwords. v2.10: a network
  card at the top of **History** (green = same segment, orange =
  different segment, grey = unknown) and a network line on every
  command record.*

  *The real v2.10 test failed: Android showed a "Connect to device?
  … Cancel | Connect" dialog that needs a human tap — fatal in an
  empty house. A code bug was also found: the join request still
  required `NET_CAPABILITY_INTERNET`, while this kind of network is
  local to the app.*

  *v2.11: that internet requirement was removed, and **Register
  Server Network** registers the server Wi-Fi as a system network
  suggestion (`WifiNetworkSuggestion`, approved once). The next real
  test showed a suggestion alone is **not strong enough** against a
  saved parent network — Android ranks saved networks above
  suggestions, and a manual connection counts as good enough, so the
  Home Phone was not pulled back.*

  *The decisive step, proven on a Samsung Galaxy A11, Android 12: on
  the Home Phone, turn off **Auto-connect** for that parent network
  only (Settings → Connections → Wi-Fi → tap the parent network →
  turn off Auto-connect). The network is **not forgotten** and can
  still be joined manually any time; the Home Phone simply stops
  drifting away from the server Wi-Fi by itself.*

  *Complete exact steps:*
  *1. Install the latest version on both phones (install over the
     old one; settings are kept).*
  *2. Connect the Home Phone to the server Wi-Fi.*
  *3. In the app on the Home Phone → Settings: tap **Use Current
     Network**, type the Wi-Fi password once, **Test Connection**
     must succeed, tap **Register Server Network**, approve the
     one-time Android approval if shown, then Save.*
  *4. In the Home Phone Wi-Fi settings, turn off **Auto-connect**
     for the parent/different-segment network that makes the Home
     Phone drift away.*
  *5. Reconnect the Home Phone to the server Wi-Fi, open the app
     once so the receiver service runs, then lock the screen.*
  *6. Send a command from My Phone without touching the Home Phone.
     It succeeds with no dialog and nobody at home.*
