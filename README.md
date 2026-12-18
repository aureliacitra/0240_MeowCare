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

- **Aplikasi:** Kotlin, Jetpack Compose (Material 3), Navigation Compose, arsitektur MVVM.
- **Backend:** Node.js + Express (REST API), dijalankan lokal. Kodenya ada di repository terpisah: [0240_API_MeowCare](https://github.com/aureliacitra/0240_API_MeowCare).
- **Database:** PostgreSQL di Supabase.
- **Autentikasi:** JWT (access token) dan refresh token.
- **Penyimpanan lokal:** foto hewan dan catatan perawatan (JSON) di penyimpanan internal aplikasi.

## Status Fitur

Status: Belum, Sedang dikerjakan, Selesai. Kolom status menunjukkan status implementasi. Desain (SRS dan diagram) untuk setiap fitur sudah dikerjakan.

| No | Fitur | Rincian | Status | Update terakhir |
|---|---|---|---|---|
| 1 | Autentikasi Admin | Register, login, token, logout, ubah profil | Sedang dikerjakan (backend selesai, aplikasi belum) | 17 Des 2026 |
| 2 | Manajemen Pelanggan | CRUDS, search | Sedang dikerjakan (backend selesai, aplikasi belum) | 17 Des 2026 |
| 3 | Manajemen Hewan | CRUDS + foto disimpan lokal | Sedang dikerjakan (backend selesai, aplikasi belum) | 17 Des 2026 |
| 4 | Manajemen Layanan | CRUDS, satuan per hari atau per sesi | Sedang dikerjakan (backend selesai, aplikasi belum) | 17 Des 2026 |
| 5 | Manajemen Reservasi | CRUDS, total biaya otomatis, tombol Bayar | Sedang dikerjakan (backend selesai, aplikasi belum) | 17 Des 2026 |
| 6 | Catatan Perawatan Harian | CRUDS, disimpan sebagai file lokal JSON | Belum (desain selesai) | 5 Des 2026 |

## Pernyataan Teknis (Pedoman Project Akhir)

| Ketentuan | Status |
|---|---|
| Login dan register dengan JWT dan refresh token | Sedang dikerjakan (backend selesai) |
| Arsitektur MVVM | Belum |
| Navigasi dengan Navigation Compose | Belum |
| Minimal 4 entitas yang saling terhubung | Selesai (ERD dan tabel database) |
| Minimal 5 fitur CRUDS | Sedang dikerjakan (backend selesai) |
| REST API (request dan parsing JSON) | Sedang dikerjakan (API selesai, aplikasi belum) |
| Database Supabase (PostgreSQL) | Selesai |
| File lokal (baca dan simpan) | Belum |
| UI dengan Jetpack Compose dan Material 3 | Belum |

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

## Cara Menjalankan

**Backend:** lihat README di repository [0240_API_MeowCare](https://github.com/aureliacitra/0240_API_MeowCare).

**Aplikasi Android:** belum tersedia. Akan diisi setelah aplikasi selesai dibuat.

## Struktur Repository

```
0240_MeowCare/
├── android/    (belum dibuat)
├── docs/       (SRS, diagram, ERD)
└── README.md
```

## Dokumentasi

- SRS MeowCare (revisi 9): `docs/`
- Diagram use case dan activity diagram (PlantUML): `docs/`
- ERD: `docs/`

---
