# Hybrid Chat

Aplikasi pesan Android mandiri yang sedang dikembangkan dari awal dengan Kotlin dan Jetpack Compose.

> Nama aplikasi masih sementara: **Hybrid Chat**  
> Target identitas versi proyek: **3.4.4-dev**  
> Status: **prototipe UI Android; belum menjadi layanan pesan online**

## Tujuan proyek

Membangun aplikasi chat orisinal dengan struktur, tampilan, dan implementasi sendiri. Referensi MBWA v3.4.3 dan MBWA v2.8.0f hanya menjadi konteks riset fitur/perilaku; repository ini tidak menyalin kode proprietary dari APK tersebut maupun kode internal WhatsApp.

Aplikasi ini bukan produk resmi, bukan afiliasi WhatsApp, dan tidak menggunakan nama atau layanan WhatsApp sebagai identitas aplikasinya.

## Fitur yang sudah ada di prototipe

- Beranda daftar percakapan dengan pencarian lokal.
- Daftar kontak contoh dan pintasan untuk membuka percakapan.
- Layar percakapan dengan gelembung pesan masuk/keluar.
- Input dan pengiriman pesan lokal selama aplikasi berjalan.
- Indikator waktu serta status terkirim/terbaca untuk data demo.
- Pengaturan lokal sederhana.
- Efek blur pada latar chat ketika satu pesan di-long press; pesan terpilih ditampilkan kembali dengan fokus yang jelas.

Semua data percakapan saat ini adalah data contoh dan state sementara di memori aplikasi. Pesan yang diketik bukan dikirim ke pengguna lain dan belum disimpan permanen.

## Yang belum tersedia

- Registrasi, login, dan verifikasi akun.
- Backend, server, sinkronisasi, serta pengiriman pesan antarperangkat.
- Penyimpanan pesan permanen dan pencadangan.
- Enkripsi end-to-end dan manajemen kunci.
- Pengiriman foto, video, dokumen, lokasi, dan pesan suara.
- Notifikasi push, panggilan suara/video, grup, serta status.
- Pengujian pada perangkat fisik dan rilis APK.

Jangan gunakan prototipe ini untuk mengirim atau menyimpan informasi pribadi. Jangan menganggap efek blur sebagai fitur penyamaran atau perlindungan data.

## Teknologi

| Komponen | Versi / konfigurasi |
|---|---|
| Bahasa | Kotlin (Android built-in Kotlin pada AGP 9) |
| UI | Jetpack Compose + Material 3 |
| Android Gradle Plugin | 9.4.0 |
| Gradle | 9.6.0 |
| Compose BOM | 2026.09.00 |
| Activity Compose | 1.13.0 |
| JDK | 17 |
| Compile SDK | 37 |
| Minimum SDK | 24 |
| Target SDK | 35 |

## Build

Build otomatis tersedia melalui GitHub Actions: tab **Actions** → workflow **Android CI**. Jika workflow sukses, APK debug akan diunggah sebagai artifact bernama `hybrid-chat-debug`.

Build lokal memerlukan JDK 17, Android SDK Platform 37, Build Tools 36.0.0, dan Gradle 9.6.0:

```bash
gradle --no-daemon :app:assembleDebug
```

Output debug, jika build sukses:

`app/build/outputs/apk/debug/app-debug.apk`

## Struktur repository

```text
.
├── app/
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/dev/hybrid/chat/MainActivity.kt
│       └── res/values/strings.xml
├── feature/message-blur/
│   ├── README.md
│   └── src/main/java/dev/hybrid/chat/blur/
├── docs/
│   └── ARCHITECTURE.md
├── .github/workflows/android.yml
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## Sumber dan lisensi

Kode aplikasi orisinal di repository ini ditulis untuk proyek Hybrid Chat. Lisensi proyek belum ditetapkan. Komponen pihak ketiga tetap tunduk pada lisensinya masing-masing.

MBWA dan WhatsApp merupakan produk/merek pihak lain. APK yang diunggah pada Releases adalah file referensi yang terpisah, bukan source project dan bukan bukti bahwa kode di dalamnya boleh disalin, dimodifikasi, atau didistribusikan. Tidak ada kode proprietary MBWA/WhatsApp yang dinyatakan sebagai bagian dari implementasi orisinal ini.

Lihat [dokumentasi arsitektur dan roadmap](docs/ARCHITECTURE.md) untuk status pekerjaan berikutnya.
