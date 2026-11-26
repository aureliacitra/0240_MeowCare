# MeowCare

Aplikasi Android untuk membantu pemilik usaha penitipan kucing mengelola pelanggan, hewan, layanan, reservasi, dan catatan perawatan harian dari satu ponsel. Project akhir mata kuliah Pengembangan Aplikasi Mobile 2026 (individu).

| | |
|---|---|
| **Nama** | Aurelia Citra Pangukir |
| **NIM** | 20240140240 |
| **Kampus** | Universitas Muhammadiyah Yogyakarta (UMY) |
| **Mata kuliah** | Pengembangan Aplikasi Mobile 2026 |
| **Repository** | `0240_MeowCare` |

## Teknologi

- **Aplikasi:** Kotlin, Jetpack Compose (Material 3), Navigation Compose, arsitektur MVVM
- **Backend:** Node.js + Express.js (REST API), dijalankan lokal
- **Database:** Supabase (PostgreSQL)
- **Autentikasi:** JWT (access token) dan refresh token
- **Penyimpanan lokal:** foto hewan dan catatan perawatan (file JSON) di ponsel

## Status Fitur

Status: ⬜ Belum · 🟨 Sedang dikerjakan · ✅ Selesai

| No | Fitur | Rincian | Status | Update terakhir |
|---|---|---|---|---|
| 1 | Autentikasi Admin | Register, login, JWT, refresh token, logout | ⬜ Belum | - |
| 2 | Manajemen Pelanggan | Create, Read, Update, Delete, Search | ⬜ Belum | - |
| 3 | Manajemen Hewan | CRUDS + foto disimpan lokal | ⬜ Belum | - |
| 4 | Manajemen Layanan | CRUDS + layanan paket | ⬜ Belum | - |
| 5 | Manajemen Reservasi | CRUDS + total biaya otomatis + tombol Bayar | ⬜ Belum | - |
| 6 | Catatan Perawatan Harian | CRUDS, disimpan ke file lokal | ⬜ Belum | - |

### Persyaratan teknis (Pedoman Project Akhir)

| Persyaratan | Status |
|---|---|
| Login dan register, JWT, refresh token | ⬜ Belum |
| Otorisasi: satu peran (admin) | ⬜ Belum |
| Navigasi hanya dengan Navigation Compose | ⬜ Belum |
| State management dengan MVVM | ⬜ Belum |
| Minimal 4 entitas saling terhubung | ⬜ Belum |
| Minimal 5 fitur CRUDS | ⬜ Belum |
| REST API (request dan parsing JSON) | ⬜ Belum |
| Database Supabase (Postgres), tanpa Room | ⬜ Belum |
| File storage (simpan dan baca file lokal) | ⬜ Belum |
| UI/UX dengan Jetpack Compose | ⬜ Belum |

## Progress Mingguan

> Tulis satu bagian baru **setiap minggu** (yang terbaru di paling atas), lalu commit.
> Contoh pesan commit: `docs: update progress minggu 2`

### Minggu 2 (isi tanggal, misalnya 03/12/2026 - 09/12/2026)

- **Yang dikerjakan:** (isi, misalnya: membuat tabel di Supabase dan endpoint register/login)
- **Fitur yang berubah statusnya:** (isi, misalnya: Autentikasi Admin → 🟨 Sedang dikerjakan)
- **Kendala:** (isi, atau tulis "tidak ada")
- **Rencana minggu depan:** (isi)

### Minggu 1 (isi tanggal, misalnya 26/11/2026 - 02/12/2026)

- **Yang dikerjakan:** Menentukan ide MeowCare, menyusun dokumen SRS (use case, flowchart, activity diagram, ERD, dan RAT), serta merancang entitas dan fitur.
- **Fitur yang berubah statusnya:** belum ada (masih tahap perancangan).
- **Kendala:** tidak ada.
- **Rencana minggu depan:** menyiapkan repository, membuat tabel di Supabase, dan mulai backend (autentikasi).

## Cara Menjalankan

> Bagian ini diisi setelah backend dan aplikasi mulai berjalan.

**Backend (dijalankan lokal)**

1. (isi: langkah instalasi dan menjalankan server)
2. Isi file `.env` (kunci rahasia JWT dan kredensial Supabase). File ini **tidak** di-commit.

**Aplikasi Android**

1. Buka folder aplikasi di Android Studio.
2. Emulator memakai alamat `http://10.0.2.2:<port>`; HP fisik memakai IP komputer di jaringan Wi-Fi yang sama.

## Struktur Repository

> Rencana awal, sesuaikan dengan kondisi sebenarnya.

```
0240_MeowCare/
├── android/    # aplikasi Android (Jetpack Compose)
├── backend/    # REST API Express.js
├── docs/       # SRS dan diagram
└── README.md
```

## Dokumentasi

- SRS MeowCare (folder `docs/`)
- Diagram: use case, flowchart, activity diagram, ERD, dan RAT (folder `docs/`)
