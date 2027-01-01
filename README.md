# 0097_CekFakta (Aplikasi Android)

0097_CekFakta adalah aplikasi Android klien API untuk pelaporan klaim berita, moderasi berbasis peran (RBAC), penyimpanan bookmark edukasi secara persisten, dan penyediaan fitur analisis serta edukasi cek fakta berbasis AI (dengan mekanisme *fallback* lokal). Dibuat dengan Kotlin dan Jetpack Compose memakai arsitektur MVVM, serta terhubung ke backend REST API di Vercel.

- Mahasiswa: Rayhan Fatih Ramadhani (NIM 0097)
- Repositori Mobile (Android): 0097_CekFakta
- Backend API: [0097_API_CekFakta](https://github.com/RayhanFatihR/0097_API_CekFakta.git)

## 1. Ringkasan Fitur

| No | Fitur | Yang dapat dilakukan |
| --- | --- | --- |
| 1 | Autentikasi & Sesi | Masuk, mengelola token, menangani respons `401` dengan *auto-refresh*, serta persistensi sesi saat *cold start* dan *logout* |
| 2 | Pelaporan & Daftar Klaim | Melihat daftar klaim, kategori, detail klaim, dan mengajukan klaim baru beserta *screenshot* via *multipart upload* |
| 3 | Moderasi Berbasis Peran (RBAC) | Membatasi rute/aksi admin (`ADMIN` vs `USER`) dan memperbarui status/verdict klaim (`PATCH /api/claims/{id}/status`) |
| 4 | Detail & Edukasi AI | Menampilkan *badge verdict*, skor validasi AI, konteks *sourceUrl*, *red flags* beserta dampak risikonya, langkah cek mandiri, rujukan terverifikasi, validasi URL eksternal, dan pemicu `POST /api/claims/{id}/analyze` |
| 5 | Bookmark Edukasi Offline | Menyimpan *snapshot* klaim beserta hasil analisis AI, *override* (`analysis_overrides_json`), dan rujukan secara persisten di perangkat lintas *refresh* maupun *cold start* |
| 6 | Jejak Error & Fallback | Mencatat `Log.d`/`Log.e` terstruktur, menjaga *verdict* asli server, dan memakai `LOCAL_FALLBACK` (heuristik *phishing*/OTP/APK/BLT vs institusi resmi) jika respons AI server belum tersedia/gagal |

## Teknologi

| Kebutuhan | Library / Stack |
| --- | --- |
| Antarmuka | Jetpack Compose, Material 3 |
| Navigasi | Navigation Compose (`AppNavGraph.kt`) |
| State | MVVM, ViewModel |
| Koneksi API | OkHttp (Interceptor `401` & Auto-Refresh), Retrofit/Converter |
| Penyimpanan lokal | `SharedPreferences` (`BookmarkManager` + `analysis_overrides_json`) & Token Manager |
| AI & Backend | Proxy Gemini melalui backend Vercel (`0097-cek-fakta-pws.vercel.app`) + `LOCAL_FALLBACK` |

## 2. Status Pengembangan

Legenda: ✅ Selesai | 🚧 Sedang dikerjakan / Batas Teknis | ⬜ Belum dimulai

| Modul / Komponen | Status | Catatan |
| --- | --- | --- |
| Navigasi & rute | ✅ | `AppNavGraph.kt`, termasuk `AppRoute.DetailClaim` dengan argumen `claimId` |
| Koneksi API & token | ✅ | Interceptor `401`, *auto-refresh*, dan *cold start* sesi |
| Pelaporan klaim (`Multipart`) | ✅ | `POST /api/claims`, `GET /api/claims`, `GET /api/categories` |
| RBAC & moderasi admin | ✅ | Guard `USER` vs `ADMIN` dan `PATCH /api/claims/{id}/status` |
| Detail klaim & validasi URL | ✅ | `ClaimDetailScreen.kt` dengan validasi `http(s)` dan `Snackbar` untuk URL kosong/tidak valid |
| Analisis & edukasi AI | ✅ | Trigger `POST /api/claims/{id}/analyze` siap; saat respons *live* belum tersedia, aktif `LOCAL_FALLBACK` berlabel **Hasil Analisis AI (Lokal - Belum Verifikasi Admin)** dengan edukasi kontekstual |
| Bookmark edukasi offline | ✅ | `BookmarkManager.kt` dengan `saveBookmark` (anti-overwrite), `analysis_overrides_json`, dan sinkronisasi *snapshot* |
| Logging & ketahanan error | ✅ | `Log.d`/`Log.e` pada `AuthViewModel`, `ClaimViewModel`, `ClaimDetailScreen`, `ManageCategoryScreen`, dan `ManageUsersScreen` |

## 3. Progress Mingguan

Ringkasan tahapan pengembangan berdasarkan progres sesi dan *build* terakhir:

- **Tahap 1–2 (Minggu 10–12 — Fondasi Sesi & Transport, 19 November 2026 - 27 November 2026)**: Setup autentikasi, `AuthInterceptor`, penanganan `401` & *auto-refresh*, *multipart* `createClaim`, serta persistensi sesi (*cold start*).
- **Tahap 3–4 (Minggu 13–14 — RBAC, Kategori & Vertical Slice, 2 Desember 2026 – 24 Desember 2026, *milestone* awal hingga akhir Desember 2026)**: Implementasi guard `ADMIN`, manajemen kategori, `BookmarkScreen` persisten, dan *vertical slice* `ClaimDetailScreen` (verdict, *red flags*, langkah cek mandiri, rujukan).
- **Tahap 5 & Final Bug-Fix Pass (26 — 1 Januari 2027)**:
  - Penambahan `POST /api/claims/{id}/analyze`, *badge* asal data (`SERVER_AI` vs `LOCAL_FALLBACK`), dan logging `Log.d`/`Log.e`.
  - Perbaikan `claimId` fallback, state `isAnalyzing`, perlindungan *verdict* server saat *fallback*, dan `saveBookmark` agar tidak menghapus *bookmark* saat *update*/*analyze*.
  - Validasi URL eksternal pada **Buka Rujukan Lengkap** serta sinkronisasi `selectedClaim`, `claims`, `myClaims`, dan *snapshot* `BookmarkManager`.
  - Klasifikasi heuristik dua arah di `LOCAL_FALLBACK` (`HOAKS` untuk indikasi *phishing*/OTP/APK/BLT/hadiah palsu; `FAKTA` untuk rujukan institusi/kanal resmi), persistensi otomatis ke `BookmarkManager.saveAnalysisOverride()` (`analysis_overrides_json`), serta edukasi kontekstual di `ClaimViewModel.kt` & `ClaimDto.kt` (*Ringkasan Alasan* dengan pemicu & status `sourceUrl`, *Red Flags* beserta dampak risikonya, dan *Langkah Cek Mandiri*).
  - Verifikasi *build* akhir: `./gradlew clean app:assembleDebug` (`BUILD SUCCESSFUL`).

## 4. Cara Menjalankan

### Prasyarat
- Android Studio dengan Android SDK & JDK yang sesuai konfigurasi proyek.
- Emulator atau HP Android (diuji pada perangkat fisik/emulator dengan `app:assembleDebug`).
- Koneksi internet ke backend `https://0097-cek-fakta-pws.vercel.app/`.

### Menjalankan Aplikasi
1. Buka folder proyek `0097_CekFakta` di Android Studio dan tunggu Gradle Sync selesai.
2. Sambungkan HP/emulator dengan USB debugging aktif (atau jalankan emulator).
3. Jalankan *build* / *Run* (`app:assembleDebug` atau `./gradlew clean app:assembleDebug`).
4. Masuk menggunakan akun terdaftar, uji alur klaim, **Detail & Edukasi CekFakta**, serta **Bookmark Edukasi**.

## 5. Struktur Repositori

```text
0097_CekFakta/
├── app/src/main/java/com/example/a0097_cekfakta/
│   ├── data/local/      # BookmarkManager.kt (termasuk analysis_overrides_json), penyimpanan lokal & token
│   ├── data/remote/     # ApiClient.kt, ApiService.kt, AuthInterceptor.kt, ClaimDto.kt
│   ├── navigation/      # AppNavGraph.kt, AppRoute.kt
│   ├── ui/screens/      # HomeScreen.kt, ClaimDetailScreen.kt, BookmarkScreen.kt, layar admin
│   ├── viewmodel/       # AuthViewModel.kt, ClaimViewModel.kt
│   └── MainActivity.kt
├── app/src/main/res/
└── gradle/libs.versions.toml
