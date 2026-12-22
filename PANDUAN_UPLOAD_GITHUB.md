# Panduan Build APK di GitHub Actions (Tanpa Android Studio)

Ikuti langkah ini pelan-pelan dari browser:

## 1. Buat Repository Baru di GitHub
1. Buka https://github.com dan login.
2. Klik tanda **+** di pojok kanan atas → **New repository**.
3. Isi nama: `wallpaper-islami`.
4. Pilih **Public** (agar kuota build gratis lebih lega).
5. Klik **Create repository**.

## 2. Upload Isi Zip Ini
1. Ekstrak file `wallpaper-islami-android.zip` di laptop.
2. Di halaman repository GitHub yang baru dibuat, klik tautan **uploading an existing file**.
3. **PENTING:** Seret seluruh isi folder (termasuk folder `.github`, `app`, `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`) ke halaman upload.
   - *Catatan:* di Windows/Mac, folder `.github` kadang tersembunyi. Aktifkan *Show hidden files* (Windows: View → Show → Hidden items; Mac: `Cmd + Shift + .`).
4. Klik tombol hijau **Commit changes**.

## 3. Tunggu Build & Unduh APK
1. Klik tab **Actions** di atas repository.
2. Kamu akan melihat proses **Build Android APK** sedang berjalan (ikon kuning berputar). Tunggu ±3–5 menit sampai berubah jadi **centang hijau**.
3. Klik hasil build tersebut → gulir ke bawah ke bagian **Artifacts** → klik **WallpaperIslami-APK** untuk mengunduh.
4. Ekstrak file hasil unduhan di HP/laptop, pindahkan `app-debug.apk` ke HP Android, lalu ketuk untuk menginstal (izinkan *Sumber tidak dikenal / Unknown sources* jika diminta).

## 4. Cara Mengaktifkan Mode Charge di HP
1. Buka aplikasi **Wallpaper Islami** → ketuk **Atur Screen Saver Saat Di-Charge**.
2. Pilih **Mode Charge Islami**.
3. Atur waktu aktif ke **Saat mengisi daya**.
