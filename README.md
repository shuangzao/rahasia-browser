# Rahasia Browser

Browser private Android (Java + XML, ringan, universal armeabi-v7a + arm64-v8a)
dengan klien VPN WireGuard open source dan mode Tor lewat Orbot.

## Fitur

- Mode rahasia selalu aktif: riwayat tidak disimpan, cookie pihak ketiga
  ditolak, cache dimatikan, data dibersihkan saat keluar atau lewat menu
  "Bersihkan sekarang".
- Bilah alamat + pencarian (DuckDuckGo), kembali/maju/muat ulang/beranda.
- Pemblokir pelacak/iklan dari daftar host bawaan tertanam di aplikasi.
- VPN WireGuard memakai library resmi open source
  `com.wireguard.android:tunnel` (Apache-2.0). Impor file konfigurasi `.conf`
  sendiri, nyala/mati lewat VpnService resmi Android.
- Mode Tor lewat Orbot (SOCKS5 127.0.0.1:9050) bila Orbot terpasang dan Tor
  berjalan; status ditampilkan jujur bila belum.

## VPN gratis yang aman

Tidak ada server VPN yang dibundel. Buat akun gratis di Proton VPN atau
Windscribe, unduh konfigurasi WireGuard `.conf` dari situsnya, impor di
aplikasi ini (panduan lengkap ada di layar VPN). Tidak ada jaminan semua
situs terblokir pasti tembus; coba server lain bila satu server gagal.

## Build

GitHub Actions (`.github/workflows/build-apk.yml`): JDK 17 + Gradle cache,
`assembleDebug`, lalu verifikasi APK universal (lib armeabi-v7a + arm64-v8a),
`aapt dump badging`, dan `apksigner verify`. Artefak: `rahasia-browser.apk`
(debug-signed).
