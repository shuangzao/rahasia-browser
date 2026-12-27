# PBrowser

Browser private Android yang ringan (Java + XML native, universal
armeabi-v7a + arm64-v8a) dengan klien VPN WireGuard open source dan mode Tor
lewat Orbot. Tata letaknya mengikuti pola browser modern: bilah alamat
membulat dengan ikon gembok, ikon tab berangka, tab switcher, menu titik
tiga, dan halaman beranda dengan kotak pencarian + pintasan situs. Nama,
logo, dan ikon adalah milik aplikasi ini sendiri.

## Fitur

- **v5.0 — setara Chrome sejauh WebView mampu**: upload file dari situs
  (file picker sistem, banyak file, tipe accept dari situs), unduhan lewat
  DownloadManager dengan notifikasi progres, bookmark, riwayat sesi
  (hilang saat keluar), cari di halaman, bagikan, salin tautan, situs
  desktop, ukuran teks, mode gelap situs, pintasan layar utama,
  terjemahkan halaman, mode baca, long-press tautan/gambar, izin situs
  kamera/mikrofon/lokasi, dialog JS, video layar penuh, saran omnibox
  dari bookmark/riwayat sesi, dan Pengaturan. Tidak ada sinkronisasi
  akun Google dan tidak ada ekstensi — WebView Android tidak mendukung
  keduanya.

- **Mode rahasia selalu aktif**: riwayat tidak disimpan, cookie pihak ketiga
  ditolak, cache dimatikan, data dibersihkan saat keluar atau lewat menu
  "Bersihkan sekarang".
- **Tab**: tab baru, pindah tab lewat tab switcher kartu (ketuk kartu untuk
  membuka, × untuk menutup), angka jumlah tab selalu terlihat.
- **Bilah alamat + pencarian** (DuckDuckGo), info situs dari ikon gembok
  (berubah warna untuk HTTPS/HTTP/beranda), ikon perisai ke halaman VPN,
  bilah bawah kembali/maju/beranda/muat ulang/VPN, dan menu titik tiga
  model daftar dengan status tiap fitur.
- **Tampilan dasar hitam + satu aksen**: sistem desain v3.0 dengan token
  warna terpusat (dasar hitam, permukaan netral, satu aksen mint, violet
  hanya untuk Tor), spasi kelipatan 4/8dp, radius konsisten, dan menu
  model daftar seperti browser modern. Tanpa bar status yang mengganggu —
  mode rahasia tetap aktif di belakang.
- **Ikon Lucide** (https://lucide.dev, lisensi ISC): semua ikon satu
  keluarga gaya garis (stroke 2, ujung membulat), ukuran seragam.
- **Ad blocker + pemblokir pelacak**: daftar host iklan/pelacak bawaan
  yang tertanam di aplikasi (lebih dari 900 host unik jaringan iklan,
  analitik, widget sosial, dan jaringan pop/push, dikurasi manual dari
  pengetahuan daftar publik EasyList/EasyPrivacy/AdGuard; tanpa unduhan
  diam-diam) plus pola URL iklan umum yang aman (mis. `/pagead/`,
  `/ads/`, `adsbygoogle`, `prebid`) untuk subresource saja — halaman
  utama tidak pernah diblokir. Pencarian host memakai HashSet + cek
  subdomain, ringan di HP 32-bit. Diblokir di `shouldInterceptRequest`. Jumlah yang diblokir sesi ini terlihat di menu
  titik tiga dan info situs, dan ada tombol nyala/mati ad blocker di menu.
  Jujur: ini pemblokiran berbasis host/pola URL — iklan yang disajikan dari domain
  yang sama dengan halamannya (first-party) bisa tetap lolos, jadi tidak
  semua iklan pasti hilang.
- **Perlindungan pop-up/pop-under** (nyala secara bawaan, ada toggle di
  menu): `window.open` tanpa ketukan pengguna yang jelas diblokir,
  redirect otomatis halaman utama ke host iklan diblokir sehingga halaman
  yang sedang dibaca tidak terganggu, klik `target=_blank` ke host iklan
  diblokir, dan overlay iklan layar penuh yang jelas dibersihkan sebisa
  mungkin. Tab baru yang sah dari ketukan pengguna ke situs normal tetap
  jalan. Setiap pop-up/redirect yang diblokir dihitung dan ditampilkan
  di banner kecil, menu, dan info situs.
- **Ekstraksi & pemutar video bebas iklan**: video yang dikirim situs ke
  browser sebagai file/stream biasa terdeteksi otomatis dari request
  WebView dan elemen `<video>` di halaman — file langsung (MP4, WebM,
  MOV) serta streaming HLS (`.m3u8`) dan DASH (`.mpd`). Ikon clapperboard
  di bilah atas menampilkan badge jumlah video di halaman ini; ketuk untuk
  daftarnya (jenis, host, ukuran file bila diketahui dari header), lalu
  putar di pemutar bawaan Media3 ExoPlayer (Apache-2.0) tanpa iklan
  situs, dengan kontrol play/jeda, seek, kecepatan 0,5x–2x, dan layar
  penuh. Header sesi halaman (User-Agent, Referer, cookie) diteruskan
  hanya untuk video yang dipilih sendiri agar video yang butuh sesi tetap
  jalan. Unduh tersedia untuk file langsung lewat DownloadManager;
  HLS/DASH adalah streaming segmen sehingga hanya bisa diputar, bukan
  diunduh sebagai satu file. Stream iklan disaring memakai daftar ad
  blocker yang sama.
- **File manager bawaan aplikasi**: memilih file/folder tidak memakai
  file picker bawaan Android, melainkan library open source
  [TutorialsAndroid FilePicker](https://github.com/TutorialsAndroid/FilePicker)
  (Apache-2.0, Maven Central `io.github.tutorialsandroid:filepicker:9.2.5` — versi 10.x
  menuntut compileSdk 37 sehingga dipin 9.2.5 untuk compileSdk 35 —
  AAR ±36 KB, minSdk 19, Java-compatible) yang ditema hitam + mint sesuai
  desain aplikasi. Dipakai untuk impor konfigurasi WireGuard `.conf` dan
  memilih folder unduhan. Menu **Unduhan & file** menampilkan isi folder
  unduhan (nama, ukuran, tanggal) dengan aksi buka, bagikan, info, dan
  hapus; unduhan video ditulis ke folder pilihan itu dengan notifikasi
  progres. Izin penyimpanan diminta seperlunya dan selalu dijelaskan
  dulu: Android 11+ butuh "Akses semua file" untuk menjelajah
  penyimpanan bersama, dan tanpa izin itu tersedia fallback folder
  khusus aplikasi yang tidak butuh izin apa pun.
- **VPN WireGuard** memakai library resmi open source
  `com.wireguard.android:tunnel` (Apache-2.0). Halaman VPN interaktif:
  tombol daya besar yang berubah warna saat aktif, pil
  status AKTIF/MATI, kartu konfigurasi (impor/hapus), panduan yang bisa
  dibuka-tutup, tombol ke Proton VPN/Windscribe, dan kartu Tor dengan
  tombol buka/pasang Orbot. Nyala/mati lewat VpnService resmi Android.
- **Mode Tor** lewat Orbot (SOCKS5 127.0.0.1:9050) bila Orbot terpasang dan
  Tor berjalan; status ditampilkan jujur bila belum terpasang/belum jalan.

## Cara dapat VPN gratis yang aman

Tidak ada server VPN yang dibundel di aplikasi ini, karena server VPN gratis
tanpa batas yang aman dan sah tidak ada — VPN gratis abal-abal biasanya
menjual data penggunanya. Cara gratis yang benar:

1. Buat akun gratis di [Proton VPN](https://protonvpn.com) atau
   [Windscribe](https://windscribe.com).
2. Di situsnya, buka menu unduhan/konfigurasi WireGuard, pilih server
   gratis, lalu unduh file `.conf`.
3. Di aplikasi ini, buka menu titik tiga → **VPN WireGuard** →
   **Impor file konfigurasi (.conf)**, pilih file itu.
4. Ketuk tombol daya besar (atau **Nyalakan VPN**). Android akan meminta izin VPN — itu izin resmi
   sistem, setujui saja.
5. Status berubah menjadi **Aktif**, lalu buka situs yang ingin dikunjungi.

Panduan yang sama juga ada di dalam aplikasi pada layar VPN. File `.conf`
berisi kunci pribadi — jangan bagikan ke siapa pun.

## Batas jujur

- Tidak ada VPN yang bisa menjamin semua situs terblokir pasti tembus.
  Kalau satu server tidak tembus, coba server/negara lain dari penyedia
  yang sama.
- **Video**: tidak semua situs bisa diekstrak, dan tidak ada jaminan
  "semua situs". Yang didukung hanya video yang memang dikirim situs ke
  browser sebagai file/stream biasa. Video ber-DRM (Netflix, Disney+,
  dll.), video terenkripsi/diobfuscasi berat, dan video di balik paywall
  atau login berbayar tidak bisa diekstrak dan tidak diakali — aplikasi
  ini tidak membypass DRM maupun paywall.
- Mode Tor butuh Orbot terpasang dan Tor berjalan di Orbot; aplikasi ini
  tidak membundel Tor.
- DNS over HTTPS tidak diklaim: WebView Android tidak menyediakan API DoH
  yang bisa diterapkan aplikasi ini dengan benar. Saat VPN WireGuard aktif,
  DNS mengikuti konfigurasi `.conf` penyedia.

## Build

Build resmi lewat GitHub Actions (`.github/workflows/build-apk.yml`):
JDK 17 + cache Gradle, satu job, `gradle assembleDebug`, lalu verifikasi APK
universal (lib armeabi-v7a + arm64-v8a), `aapt dump badging`, dan
`apksigner verify`. Artefak hasil: `rahasia-browser.apk` (debug-signed).
Min SDK 24, target SDK 35, tanpa Kotlin/Compose agar build cepat dan APK
ringan di HP 32-bit.

## Lisensi

Kode aplikasi ini berlisensi [MIT](LICENSE). Ikon antarmuka memakai
[Lucide Icons](https://lucide.dev) berlisensi ISC. Library tunnel WireGuard,
Media3 ExoPlayer, FilePicker, dan AndroidX berlisensi Apache License 2.0. Rincian atribusi ada di LICENSE.


## v4.1

Perbaikan file manager: setelah memberi izin "Akses semua file" di Pengaturan Android dan kembali ke aplikasi, file manager sekarang langsung terbuka sendiri (sebelumnya diam saja). Kalau izin ditolak atau dialog gagal dibuat, aplikasi menampilkan pesan jelas dan menawarkan folder aplikasi tanpa izin.
