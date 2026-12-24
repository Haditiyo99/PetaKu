# PetaKu — Aplikasi Android Google Maps (Kotlin + Jetpack Compose)

Prototipe aplikasi Android yang **layar utamanya adalah Google Maps**, dibangun dengan
**Kotlin + Jetpack Compose** dan pola arsitektur **MVVM**, siap dikembangkan menjadi
aplikasi nyata.

## Fitur

| Fitur | Penjelasan |
| --- | --- |
| Peta layar penuh | Google Maps sebagai satu-satunya layar utama aplikasi |
| Kamera otomatis ke lokasi | Saat izin lokasi diberikan, kamera langsung berpindah ke posisi GPS pengguna |
| Tombol "lokasi saya" | FAB di kanan bawah: minta lokasi terbaru dan pindahkan kamera |
| Ganti jenis peta | Chip Normal / Satelit / Terrain / Hybrid di bagian bawah |
| Marker custom | Pin lingkaran berwarna + ikon per kategori (Wisata, Kuliner, Sejarah, Belanja), dirender penuh dengan Compose |
| Pencarian tempat | Kolom pencarian di atas: autocomplete Places API, pilih saran → kamera melompat + marker baru muncul |
| Kartu detail + rute | Tap marker → kartu info (nama, alamat, kategori) + tombol "Buka Rute di Google Maps" |

## Teknologi & Versi (stabil per Desember 2026)

| Komponen | Versi |
| --- | --- |
| Kotlin | 2.4.21 |
| Jetpack Compose (BOM) | 2026.12.00 |
| Android Gradle Plugin | 8.13.0 |
| Gradle (wrapper) | 8.14.9 |
| maps-compose (Google Maps untuk Compose) | 10.1.0 |
| Places SDK for Android | 6.1.0 |
| play-services-location | 21.3.0 |
| minSdk / targetSdk | 24 / 36 |

## Struktur Proyek (MVVM)

```
PetaKu/
├── app/src/main/java/id/petaku/maps/
│   ├── PetaKuApplication.kt        # Inisialisasi PlacesClient sekali di awal
│   ├── MainActivity.kt             # Activity tunggal, menampilkan MapScreen
│   ├── data/
│   │   ├── DemoPlaces.kt           # 6 tempat contoh di Jakarta (ganti dgn data asli)
│   │   ├── PlacesRepository.kt     # Pembungkus Places API (autocomplete + fetchPlace)
│   │   └── model/MapPlace.kt       # Model data: MapPlace, PlaceCategory, MapTypeOption
│   └── ui/
│       ├── components/             # Komponen UI reusable
│       │   ├── SearchBarWithSuggestions.kt
│       │   ├── MapTypeChips.kt
│       │   ├── PlaceInfoCard.kt
│       │   └── PlaceVisuals.kt     # Pemetaan kategori -> warna & ikon
│       ├── map/
│       │   ├── MapScreen.kt        # LAYAR UTAMA: GoogleMap + semua overlay
│       │   ├── MapViewModel.kt     # Logika: izin, lokasi, kamera, pencarian
│       │   ├── MapUiState.kt       # State UI dalam satu data class
│       │   └── MarkerContent.kt    # Pin marker custom (MarkerComposable)
│       └── theme/                  # Warna & tema Material 3
└── app/src/main/res/               # strings, tema, ikon launcher
```

Alur data: `MapScreen (UI)` → memanggil fungsi `MapViewModel` → ViewModel mengubah
`MapUiState` (StateFlow) → UI otomatis ikut berubah. Tidak ada logika di UI.

---

## Prasyarat

1. **Android Studio** versi terbaru (Ladybug 2024.2 ke atas; versi 2025/2026 juga bisa).
   Unduh: https://developer.android.com/studio
2. JDK 17 (sudah dibundel di Android Studio — tidak perlu install terpisah).
3. Emulator Android dengan **system image bertanda Google Play**, atau ponsel Android
   fisik versi 6.0 (API 24) ke atas yang terpasang **Google Play Services**.
4. Akun Google (untuk Google Cloud Console).

> **Tanpa Android Studio?** Android Studio hanya salah satu cara. APK juga bisa
> dibangun sepenuhnya di cloud lewat **GitHub Actions** — lihat bagian
> "Membangun APK lewat GitHub (tanpa Android Studio)" di bawah.

---

## Menambahkan API Key (WAJIB — tanpa ini peta tampil kosong)

Aplikasi membutuhkan **satu API key** yang mengaktifkan dua layanan:
**Maps SDK for Android** dan **Places API (New)**. Ikuti langkah berikut:

### 1. Buat proyek di Google Cloud Console

1. Buka https://console.cloud.google.com dan login dengan akun Google.
2. Di bar atas, klik dropdown proyek → **New Project**.
3. Nama proyek bebas, misal `PetaKu`. Klik **Create**.
4. Pastikan proyek baru itu yang sedang dipilih di dropdown.

### 2. Aktifkan dua API

1. Menu ☰ → **APIs & Services** → **Library**.
2. Cari **"Maps SDK for Android"** → klik → tombol **Enable**.
3. Kembali ke Library, cari **"Places API (New)"** → klik → **Enable**.
   (Pencarian tempat tidak akan jalan tanpa yang ini.)

### 3. Buat API key

1. Menu **APIs & Services** → **Credentials**.
2. Klik **+ Create Credentials** → **API key**.
3. Salin key yang muncul (mulai dengan `AIza...`).

### 4. (Disarankan) Batasi key agar aman

1. Di halaman Credentials, klik API key yang baru dibuat.
2. Bagian **Application restrictions** → pilih **Android apps**.
3. Klik **Add**, isi:
   - **Package name**: `id.petaku.maps`
   - **SHA-1 certificate fingerprint**: fingerprint debug Anda (lihat cara di bawah).
4. Bagian **API restrictions** → **Restrict key** → centang
   `Maps SDK for Android` dan `Places API (New)` → **Save**.

**Cara mendapatkan SHA-1 debug:** di Android Studio buka panel **Gradle**
(kanan) → `PetaKu` → Tasks → android → double-click **`signingReport`**, lalu lihat
baris `SHA1:` pada varian `debug`. Atau lewat terminal di root proyek:

```
./gradlew signingReport
```

### 5. Tempel API key ke proyek

1. Di root proyek, buka/ganti isi file `local.properties`
   (kalau belum ada, salin dari `local.properties.example`).
2. Tambahkan baris (ganti dengan key Anda):

```
MAPS_API_KEY=AIzaSyContohGantiDenganKeyAnda
```

3. Klik **Sync Now** di banner atas Android Studio.
4. Build ulang (`Build > Rebuild Project`) — API key dibaca saat build,
   jadi perubahan key selalu perlu build ulang.

> Catatan: `local.properties` sengaja tidak ikut ter-commit ke Git (lihat `.gitignore`)
> agar API key tidak bocor. Untuk CI/CD, sediakan key lewat environment/secret manager.

### 6. Tentang biaya

Google Maps Platform memberi **kredit gratis bulanan** untuk setiap layanan
(jumlahkuota berubah sewaktu-waktu — cek https://mapsplatform.google.com/pricing/).
Untuk prototipe dan testing, umumnya tetap gratis; Google meminta kartu kredit saat
membuat proyek billing baru, tetapi tidak otomatis menagih melewati kuota gratis
tanpa konfirmasi upgrade.

---

## Menjalankan Aplikasi

1. **Buka proyek**: Android Studio → `File > Open` → pilih folder `PetaKu`.
2. Tunggu **Gradle Sync** selesai (unduh dependency pertama kali butuh internet).
3. Pilih device:
   - **Emulator**: Device Manager → Create Device → pilih model (mis. Pixel 8) →
     pilih system image **dengan ikon Google Play** (mis. API 35) → Finish.
   - **Ponsel fisik**: aktifkan *Developer Options* + *USB Debugging*, sambungkan kabel.
4. Klik **Run ▶** (Shift+F10).

Saat pertama dibuka, dialog izin lokasi muncul → pilih **While using the app**
agar kamera otomatis pindah ke posisi Anda dan titik biru (my location) tampil.

## Cara Menggunakan Fitur

- **Cari tempat**: ketik minimal 3 huruf di kolom atas (mis. `Bandung` atau `Monas`),
  tap salah satu saran → marker biru muncul dan kamera melompat ke lokasinya.
- **Marker contoh**: 6 marker berwarna di Jakarta. Tap marker → kartu info muncul
  di bawah → tombol **Buka Rute di Google Maps** memulai navigasi.
- **Ganti jenis peta**: chip `Normal / Satelit / Terrain / Hybrid` di bawah.
- **Lokasi saya**: FAB hijau kanan bawah — mengambil posisi terbaru dan
  memusatkan kamera (meminta izin dulu bila izin belum diberikan).

---

## Membangun APK lewat GitHub (tanpa Android Studio)

Proyek ini sudah dilengkapi workflow GitHub Actions di
`.github/workflows/build-apk.yml`, sehingga **kompilasi APK dilakukan server
GitHub** dan Anda cukup mengunduh hasilnya dari browser.

### Langkah singkat

1. **Buat repository baru** di https://github.com/new (bisa *Private*),
   jangan centang "Add a README".
2. **Upload proyek**: di halaman repository kosong klik
   *"uploading an existing file"*, lalu **tarik seluruh isi folder `PetaKu`**
   (semua file dan subfolder sekaligus) ke area upload → **Commit changes**.
3. **Periksa folder tersembunyi**: pastikan file `.github/workflows/build-apk.yml`
   ikut ter-upload — nama folder berawalan titik sehingga mudah terlewat.
   Kalau tidak ada, di halaman repository klik *Add file > Create new file*,
   ketik `.github/workflows/build-apk.yml` sebagai nama, salin isi file
   tersebut dari salinan lokal Anda, lalu Commit.
4. **Simpan API key sebagai Secret**: *Settings > Secrets and variables >
   Actions > New repository secret* → Name: `MAPS_API_KEY`, Secret: API key
   Google Maps Anda (yang dibuat di bagian "Menambahkan API Key").
   Secret tidak tampil di log dan tidak ikut ter-commit, jadi aman.
5. **Jalankan build**: tab *Actions* → pilih workflow **Build APK PetaKu** →
   tombol **Run workflow** → **Run workflow**. Build pertama ± 8–12 menit
   (unduh Gradle + dependency), build berikutnya ± 3–5 menit berkat cache.
6. **Unduh APK**: buka run yang selesai (ikon centang hijau) → gulir ke
   bagian **Artifacts** → unduh `PetaKu-debug-APK` → ekstrak ZIP-nya →
   file `app-debug.apk` siap dipasang.
7. **Pasang di ponsel**: salin APK ke ponsel (kabel/WA/Drive), buka file itu,
   izinkan "install unknown apps" bila diminta. APK debug ditandatangani
   kunci debug sehingga langsung bisa diinstal untuk pengujian.

Sejak commit pertama, setiap **push baru ke branch `main`/`master` otomatis
memicu build APK baru** — tidak perlu menekan tombol apa pun.

### Catatan biaya & batasan GitHub Actions

- Repository **publik**: menit Actions gratis tanpa batas.
- Repository **privat**: 2.000 menit/bulan untuk akun gratis — prototipe ini
  memakai ±5 menit per build, jadi sangat cukup.
- Artefak tersimpan 30 hari (dapat diubah di `retention-days`).
- Kalau secret `MAPS_API_KEY` belum diatur, build tetap berhasil dan APK tetap
  bisa dipasang, hanya peta/pencarian yang kosong — jangan lupa pasang secret.

---

## Mengganti Nama Aplikasi / Package

1. **Nama tampilan**: `app/src/main/res/values/strings.xml` → ubah `app_name`.
2. **Package & applicationId**: ganti semua `id.petaku.maps` (nama folder Java ikut
   diubah, plus baris `namespace` dan `applicationId` di `app/build.gradle.kts`).
   Jika Anda membatasi API key per package (langkah 4 di atas), update juga
   package name di Google Cloud Console.
3. **Icon launcher**: klik kanan folder `res` → **New > Image Asset**.

## Mengganti Marker Contoh dengan Data Asli

Semua marker contoh ada di `data/DemoPlaces.kt`. ViewModel mengambilnya lewat
`MapUiState.demoPlaces` — cukup ganti sumber `List<MapPlace>` (misal dari Room
atau REST API) tanpa menyentuh UI.

## Pengembangan Lanjutan (ide berikutnya)

- **Clustering** saat marker banyak: library `maps-compose-utils` menyediakan
  `Clustering` composable.
- **Directions API** untuk menggambar rute di dalam aplikasi sendiri.
- **Simpan tempat favorit** dengan Room database + tampilkan sebagai kategori baru.
- **Tema peta gelap** dengan *Cloud-based map styling* di Google Cloud Console.

## Troubleshooting

| Gejala | Kemungkinan penyebab & solusi |
| --- | --- |
| Peta abu-abu kosong, grid saja | `MAPS_API_KEY` salah/kosong → cek `local.properties`, build ulang. SDK belum diaktifkan → aktifkan *Maps SDK for Android*. Key dibatasi Android tapi SHA-1/package salah → cocokkan dengan `signingReport`. |
| Pencarian selalu gagal / error | *Places API (New)* belum di-Enable di Cloud Console, atau API restrictions tidak mencantumkannya. Cek juga billing proyek aktif. |
| Peta jalan tapi titik lokasi tidak muncul | Izin lokasi ditolak → tekan FAB untuk minta ulang, atau berikan izin manual di Settings > Apps > PetaKu > Permissions. Di emulator: aktifkan lokasi (Extended Controls > Location). |
| Kamera tidak pindah ke lokasi | GPS emulator belum di-set → buka **... (More) > Location** di emulator, set titik lalu *Set Location*. Ponsel: keluar ruangan / nyalakan GPS akurasi tinggi. |
| Build gagal di fase Kotlin | Pastikan memakai Android Studio yang membundel JDK 17; coba `File > Invalidate Caches / Restart`. |
| `Unsupported class file major version` | Gradle/JDK lama — update Android Studio; proyek ini butuh Gradle 8.14+ (sudah diatur wrapper). |
| Build GitHub Actions gagal | Buka tab Actions → klik run yang merah → baca langkah yang gagal. Kasus umum: lupa secret `MAPS_API_KEY` (build jalan tapi peta kosong), file `.github/workflows/build-apk.yml` tidak ter-upload, atau versi Gradle ter-cache rusak (hapus cache via Actions > Caches). |

---

Semua versi library di file `gradle/libs.versions.toml` — untuk upgrade di masa depan,
cukup ubah angka versi di satu tempat itu.
