# Broom (Sapu) — Proyek Android Kotlin + Room + GitHub Actions

Paket lengkap siap kompilasi di GitHub Actions untuk menghasilkan APK debug **Broom (Sapu)** (`Broom-Sapu-Debug-APK`), dilengkapi arsitektur Kotlin & Room, skrip konten TikTok/IG, serta template kartu share.

## Struktur Proyek
- `.github/workflows/build-apk.yml` — Workflow GitHub Actions otomatis (`./gradlew assembleDebug`) tanpa perlu keystore signing lokal.
- `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties` — Konfigurasi Gradle & Kotlin 2.0 + Compose + Room KSP.
- `app/build.gradle.kts` & `app/src/main/AndroidManifest.xml` — Konfigurasi modul Android (`com.broom.sapu`), izin penyimpanan aman, `FileProvider`, dan komponen utama.
- `app/src/main/java/com/broom/sapu/` — Kode sumber Kotlin:
  - `MainActivity.kt` — UI Jetpack Compose bertema terang (putih bersih, biru muda, hijau mint) dengan Donut Chart, tombol **SAPU BERSIH**, dan tombol bagikan kartu hasil.
  - `data/local/BroomRoomDatabase.kt` — Entity, DAO, dan `BroomDatabase` (riwayat sapu, kandidat file aman, whitelist folder, streak).
  - `data/scanner/SafeCleanerEngine.kt` — Pemindai file sementara/log aman, video besar via `MediaStore`, dan deteksi aplikasi jarang dibuka via `UsageStatsManager`.
  - `ui/components/ShareCardRenderer.kt` — Desain kartu hasil sapu `1080x1920` px & ekspor PNG via Android Share Sheet.
- `marketing-scripts/tiktok-ig-scripts.md` — Naskah konten TikTok & Instagram Reels/Story.
- `share-cards/share-card-templates.md` & `share-cards/share_card_preview.svg` — Variasi copy & tata letak kartu share.
