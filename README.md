# Rahasia Browser

Browser private Android yang ringan (Java + XML native, universal
armeabi-v7a + arm64-v8a) dengan klien VPN WireGuard open source dan mode Tor
lewat Orbot. Tata letaknya mengikuti pola browser modern: bilah alamat
membulat dengan ikon gembok, ikon tab berangka, tab switcher, menu titik
tiga, dan halaman beranda dengan kotak pencarian + pintasan situs. Nama,
logo, dan ikon adalah milik aplikasi ini sendiri.

## Fitur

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
[Lucide Icons](https://lucide.dev) berlisensi ISC. Library tunnel WireGuard
dan AndroidX berlisensi Apache License 2.0. Rincian atribusi ada di LICENSE.
