# MBWA Hybrid Project

> Nama aplikasi final: belum ditentukan  
> Target versi proyek: **v3.4.4**  
> Status: perencanaan integrasi fitur

Proyek ini direncanakan sebagai aplikasi Android dengan pendekatan hybrid: satu versi utama menjadi basis, sementara versi donor menjadi referensi untuk satu fitur tambahan yang dipilih.

## Rencana versi

| Peran | Versi | Penggunaan |
|---|---|---|
| Main base | **MBWA v3.4.3** | Fondasi utama proyek |
| Feature donor | **MBWA v2.8.0f** | Referensi untuk satu fitur blur chat |
| Target hybrid | **v3.4.4** | Versi proyek setelah integrasi dan pengujian |

Versi target **v3.4.4** mengikuti target yang ditetapkan untuk proyek ini. Target versi hybrid adalah v3.4.4, satu kenaikan patch dari main base v3.4.3.

## Fitur yang direncanakan

### Blur background saat satu pesan di-long press

Perilaku yang diinginkan:

1. Pengguna menekan dan menahan **satu pesan** di dalam chat.
2. Latar belakang di belakang pesan dibuat blur.
3. Fokus visual tetap pada pesan yang sedang dipilih.
4. Saat mode tekan lama berakhir atau pilihan dibatalkan, tampilan kembali normal.

**Cakupan donor dibatasi hanya fitur ini.** Tidak ada rencana mengambil seluruh tampilan, menu, atau kumpulan fitur MBWA v2.8.0f.

## Prinsip arsitektur

1. Pertahankan MBWA v3.4.3 sebagai baseline utama.
2. Pelajari perilaku blur chat pada MBWA v2.8.0f sebagai referensi fitur.
3. Implementasikan hanya perilaku yang disebutkan di atas, sepanjang kode/komponen yang diperlukan memang boleh digunakan.
4. Jangan menimpa struktur utama atau fitur lain dari main base.
5. Periksa kompatibilitas, performa, aksesibilitas, dan perilaku pada berbagai ukuran layar.
6. Lakukan pengujian sebelum menaikkan status fitur menjadi selesai.

## Status pengembangan

| Bagian | Status |
|---|---|
| Main base v3.4.3 | Ditentukan |
| Donor v2.8.0f | Ditentukan |
| Batas donor: satu fitur blur chat | Ditentukan |
| Target versi v3.4.4 | Ditentukan |
| Pemeriksaan hak penggunaan komponen | Belum dilakukan |
| Analisis implementasi yang diizinkan | Belum dimulai |
| Prototipe Kotlin blur mandiri | Ditambahkan; belum terintegrasi |
| Integrasi ke aplikasi MBWA | Belum dilakukan |\n| Build dan pengujian | Belum dimulai |

Belum ada klaim bahwa fitur sudah berhasil dipindahkan atau bahwa build hybrid sudah tersedia.

## Sumber, atribusi, dan lisensi

MBWA, WhatsApp, serta komponen pihak ketiga tetap memiliki pemilik dan ketentuan masing-masing. Nama baru, perubahan versi, atau perubahan tampilan tidak menghapus hak cipta sumber.

Sebelum menyalin, mengubah, atau mendistribusikan kode, aset, maupun komponen dari APK, pastikan izin dan ketentuan lisensinya memang memperbolehkan tindakan tersebut. Jangan menganggap dekompilasi APK sebagai izin untuk memakai atau mendistribusikan kode hasilnya. Bila izin untuk memakai kode donor tidak tersedia, gunakan perilaku visualnya sebagai referensi dan implementasikan ulang secara independen pada kode yang memang boleh dimodifikasi.

Repository ini belum memberikan lisensi kepada siapa pun untuk komponen pihak ketiga. Tidak adanya file LICENSE bukan bukti bahwa komponen tersebut bebas digunakan.

WhatsApp adalah layanan milik pihak ketiga; proyek ini bukan proyek resmi atau afiliasi WhatsApp.

## Catatan kontribusi

Setiap perubahan perlu mencatat sumber versi, bagian yang berubah, alasan teknis, status izin, serta hasil pengujian. Pertahankan fitur main base yang tidak terkait dengan perubahan ini.


## Prototipe kode blur mandiri

Implementasi Kotlin original untuk efek background blur saat satu pesan di-long press tersedia di
[feature/message-blur](feature/message-blur/README.md). Kode ini merupakan helper UI generik,
bukan hasil ekstraksi dari APK donor dan belum dipasang ke MBWA v3.4.3.

Integrasi memerlukan pemeriksaan layout chat dan alur pemilihan pesan pada project aplikasi yang
memang boleh dimodifikasi. Belum ada APK v3.4.4 yang dibangun atau diuji.
