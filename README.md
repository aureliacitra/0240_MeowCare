# MeowCare

Aplikasi Android untuk mencatat data pelanggan, hewan, layanan, reservasi, dan catatan perawatan harian di usaha penitipan kucing.

| | |
|---|---|
| **Nama** | Aurelia Citra Pangukir |
| **NIM** | 20240140240 |
| **Mata kuliah** | Pengembangan Aplikasi Mobile 2026 |
| **Repository mobile** | 0240_MeowCare (repository ini) |
| **Repository API** | [0240_API_MeowCare](https://github.com/aureliacitra/0240_API_MeowCare) |

## Teknologi

- **Aplikasi:** Kotlin, Jetpack Compose (Material 3), Navigation Compose, arsitektur MVVM dengan StateFlow.
- **Jaringan:** Retrofit + OkHttp (Gson), Coil untuk menampilkan foto, DataStore untuk menyimpan token.
- **Backend:** Node.js + Express (REST API), dijalankan lokal. Kodenya ada di repository terpisah: [0240_API_MeowCare](https://github.com/aureliacitra/0240_API_MeowCare).
- **Database:** PostgreSQL di Supabase.
- **Autentikasi:** JWT (access token 15 menit) dan refresh token (7 hari). Token diperbarui otomatis saat server membalas 401.
- **Penyimpanan lokal:** foto hewan (`filesDir/foto_hewan/`) dan catatan perawatan (`catatan_perawatan.json`, ditulis atomik) di penyimpanan internal aplikasi. Room dan SQLite tidak dipakai.

## Status Fitur

Status: Belum, Sedang dikerjakan, Selesai.

| No | Fitur | Rincian | Status | Update terakhir |
|---|---|---|---|---|
| 1 | Autentikasi Admin | Register, login, token otomatis diperbarui, logout, ubah profil (nama dan email) | Selesai | 30 Des 2026 |
| 2 | Manajemen Pelanggan | CRUDS, search, detail pelanggan beserta daftar hewannya | Selesai | 30 Des 2026 |
| 3 | Manajemen Hewan | CRUDS, search, foto disimpan lokal, hapus hewan ikut menghapus foto dan catatannya | Selesai | 30 Des 2026 |
| 4 | Manajemen Layanan | CRUDS, satuan per hari atau per sesi | Selesai | 30 Des 2026 |
| 5 | Manajemen Reservasi | CRUDS, total biaya otomatis, tombol Bayar di halaman detail, peringatan saat mengubah reservasi selesai atau dibatalkan | Selesai | 30 Des 2026 |
| 6 | Catatan Perawatan Harian | CRUDS, disimpan sebagai file lokal JSON, bisa dibuka dari Beranda atau dari detail hewan | Selesai | 30 Des 2026 |
| 7 | Buku Panduan Admin (PDF) | Langkah penggunaan, tangkapan layar, dan pemecahan masalah | Sedang dikerjakan | 30 Des 2026 |

## Pernyataan Teknis (Pedoman Project Akhir)

| Ketentuan | Status |
|---|---|
| Login dan register dengan JWT dan refresh token | Selesai |
| Arsitektur MVVM | Selesai |
| Navigasi dengan Navigation Compose | Selesai |
| Minimal 4 entitas yang saling terhubung | Selesai (pelanggan, hewan, layanan, reservasi) |
| Minimal 5 fitur CRUDS | Selesai (pelanggan, hewan, layanan, reservasi, catatan perawatan) |
| REST API (request dan parsing JSON) | Selesai |
| Database Supabase (PostgreSQL) | Selesai |
| File lokal (baca dan simpan) | Selesai (foto hewan dan catatan perawatan) |
| UI dengan Jetpack Compose dan Material 3 | Selesai |

## Arsitektur (MVVM)

Setiap fitur punya pola yang sama:

- **Screen** (Composable): hanya menampilkan state dan meneruskan aksi pengguna.
- **ViewModel**: menyimpan state di `StateFlow` dan menjalankan logika layar.
- **Repository**: mengambil data dari API (Retrofit) atau dari file lokal.
- **Model**: bentuk data yang dikirim dan diterima.

Alurnya: Screen memanggil ViewModel, ViewModel memanggil Repository, Repository mengambil data, lalu state diperbarui dan Screen otomatis menampilkan hasilnya.

## Progress Mingguan

### Minggu 1 (21/11/2026 – 26/11/2026)

- **Yang dikerjakan:** SRS versi pertama, use case diagram, flowchart, activity diagram per fitur, ERD awal, dan RAT. Pencatatan metode pembayaran ditambahkan pada reservasi.
- **Kendala:** -
- **Rencana minggu depan:** Revisi SRS sesuai catatan asdos.

### Minggu 2 (27/11/2026 – 05/12/2026)

- **Yang dikerjakan:** Revisi ERD (reservasi sebagai relasi, admin sebagai entitas, tabel refresh_tokens). Revisi use case (include/extend, Kelola Profil, Cabut Token). Activity diagram dipisah per operasi (tambah, lihat, ubah, hapus) dengan satu titik akhir. Diagram PlantUML untuk use case dan activity diagram. Menghapus diagram arsitektur dan RAT. Daftar Isi disesuaikan. SRS revisi 9.
- **Kendala:** Menunggu keputusan dosen atau asdos tentang reservasi sebagai relasi dan catatan perawatan sebagai entitas putus-putus.
- **Rencana minggu depan:** Mulai implementasi backend (Express dan Supabase, autentikasi) dan project Android (Compose dan MVVM).

### Minggu 3 (06/12/2026 – 17/12/2026)

- **Yang dikerjakan:** Backend selesai di repository [0240_API_MeowCare](https://github.com/aureliacitra/0240_API_MeowCare): project Express, skema database di Supabase, autentikasi JWT dengan refresh token, dan CRUDS pelanggan, hewan, layanan, serta reservasi (total biaya otomatis). Seluruh endpoint sudah diuji lewat Postman. Detail commit ada di README repository API.
- **Kendala:** Batas project gratis Supabase sehingga project database dibuat di organisasi yang sudah ada.
- **Rencana minggu depan:** Membuat project Android (Compose, Navigation, MVVM), halaman register dan login, lalu fitur pelanggan, hewan, layanan, dan reservasi.

### Minggu 4 (18/12/2026 – 30/12/2026)

- **Yang dikerjakan:** Aplikasi Android selesai: autentikasi dengan pembaruan token otomatis, CRUDS pelanggan, hewan, layanan, dan reservasi, catatan perawatan sebagai file lokal, profil, beranda, dan navigasi. Tampilan disatukan dengan pola daftar ringkas, halaman detail, dan form layar penuh.
- **Kendala:** Pola tampilan awal terlalu banyak langkah, sehingga daftar, detail, dan form dirancang ulang. Pengerjaan dilakukan di komputer lokal dan baru diunggah ke GitHub bertahap pada 30 Desember 2026, sehingga seluruh commit aplikasi bertanggal 30 Desember.
- **Rencana minggu depan:** Buku Panduan Admin (PDF), pengujian akhir, dan perbaikan kecil.

**Commit Minggu 4:**

| Bagian | Commit |
|---|---|
| Fondasi | `5a5cee0` struktur MVVM, `7bf7a5e` konfigurasi Gradle, `09a0b5d` util dan konstanta, `a56c43d` model data |
| Data | `6ecfbca` klien jaringan dan penyimpanan lokal, `f28a8b6` AuthRepository, `4b8726e` LayananRepository, `111b0d0` PelangganRepository, `28dea6a` HewanRepository, `0463f96` ReservasiRepository, `20dc681` CatatanRepository, `2bab886` repository lainnya |
| Tampilan umum | `615c2e8` tema, `42aa56f` pencarian, `3dcb1c1` loading, `647fe92` dialog konfirmasi, `cb45183` aksi card, `edb56b5` komponen form dan detail, `c8eef6d` resource string |
| Autentikasi | `33a7f2f` AuthViewModel, `3ebd8d5` login dan register |
| Layanan | `2340570` LayananViewModel, `6168d23` layar layanan |
| Pelanggan | `dea6d38` PelangganViewModel, `1b3257a` layar pelanggan dan detail |
| Hewan | `c52e918` HewanViewModel, `74cb45e` layar hewan dan detail |
| Reservasi | `a582eee` ReservasiViewModel, `a3aa805` layar reservasi, detail, dan form |
| Catatan | `0fd4a35` CatatanViewModel, `13dba2d` layar catatan |
| Lainnya | `0b04b78` profil, `d3fe565` beranda, `2602888` navigasi |

## Cara Menjalankan

**Backend:** lihat README di repository [0240_API_MeowCare](https://github.com/aureliacitra/0240_API_MeowCare). Server harus berjalan sebelum aplikasi dipakai.

**Aplikasi Android:**

1. Buka folder repository ini di Android Studio, lalu tunggu sinkronisasi Gradle selesai.
2. Atur alamat server API di berkas konfigurasi lokal sesuai jaringan yang dipakai (emulator atau perangkat fisik). Berkas `local.properties` tidak disertakan di repository.
3. Jalankan aplikasi di emulator atau perangkat (Android 8.0 / API 26 ke atas).
4. Daftar akun admin di halaman Register, lalu login.

## Struktur Repository

```
0240_MeowCare/
├── app/        (kode aplikasi Android: data, ui, util)
├── gradle/
├── docs/       (SRS, diagram, ERD)
└── README.md
```

Isi `app/src/main/java/com/example/meowcare/`: `data` (model, remote, local, repository), `ui` (auth, pelanggan, hewan, layanan, reservasi, catatan, profil, home, navigation, theme, components), dan `util`.

## Dokumentasi

- SRS MeowCare: `docs/`
- Diagram use case dan activity diagram (PlantUML): `docs/`
- ERD: `docs/`
- Buku Panduan Admin (PDF): sedang dikerjakan.

---
