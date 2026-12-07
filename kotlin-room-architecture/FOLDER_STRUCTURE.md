# Susunan Arsitektur Folder — Broom (Sapu)

Menggunakan pendekatan **Clean Architecture + MVVM** dengan **Kotlin**, **Jetpack Compose**, **Room**, **DataStore**, **WorkManager**, **Lottie**, dan **SoundPool**.

```text
app/src/main/java/com/broom/sapu/
├── BroomApplication.kt                  # Inisialisasi Room, DataStore, WorkManager, SoundPool
├── MainActivity.kt                      # Entry point Compose + edge-to-edge UI
├── di/
│   └── AppContainer.kt                  # Manual dependency injection ringan (mudah dirawat)
├── data/
│   ├── local/
│   │   ├── BroomDatabase.kt             # Room Database v1
│   │   ├── CleanHistoryDao.kt           # DAO riwayat pembersihan & total GB tersapu
│   │   ├── CandidateItemDao.kt          # DAO daftar file/foto/app kandidat aman
│   │   ├── WhitelistDao.kt              # DAO folder/path yang dilindungi user
│   │   ├── StreakDao.kt                 # DAO streak mingguan & badge pencapaian
│   │   └── Entities.kt                  # @Entity untuk CleanHistory, CandidateItem, WhitelistEntry, StreakState
│   ├── preferences/
│   │   └── UserPreferencesStore.kt      # DataStore (tema terang/mint, ASMR on/off, batas ukuran file besar)
│   ├── scanner/
│   │   ├── SafeFileScanner.kt           # Scan file .tmp, .log, cache publik non-sistem
│   │   ├── MediaGalleryScanner.kt       # Query MediaStore (screenshot, video besar, kandidat kembar)
│   │   └── AppUsageInspector.kt         # UsageStatsManager + intent ke App Details (App Hibernation helper)
│   └── repository/
│       └── BroomRepository.kt           # Koordinasi scan, review sebelum hapus, eksekusi sapu & catat riwayat
├── domain/
│   └── model/
│       └── CleanModels.kt               # CleanCategory, ScanSummary, ShareCardData, SwipePhotoItem
├── ui/
│   ├── theme/
│   │   ├── Color.kt                     # Putih bersih, biru muda, hijau mint, aksen lembut
│   │   ├── Type.kt                      # Tipografi angka besar & label ringkas
│   │   └── Theme.kt                     # Material 3 Light Theme (anti gelap menyeramkan)
│   ├── components/
│   │   ├── DonutStorageChart.kt         # Grafik donat total ruang/sampah (Canvas/Vico)
│   │   ├── SweepActionButton.kt         # Tombol besar "SAPU BERSIH" + animasi sapu Lottie & ASMR
│   │   └── ShareCardView.kt             # Kartu hasil pembersihan siap ekspor/share ke TikTok & IG
│   ├── screens/
│   │   ├── dashboard/
│   │   │   ├── DashboardScreen.kt       # Donut Chart, tombol SAPU BERSIH, ringkasan fitur
│   │   │   └── DashboardViewModel.kt    # StateFlow alur scan -> review -> sapu -> kartu share
│   │   ├── photoSwipe/
│   │   │   ├── PhotoSwipeScreen.kt      # Swipe kiri (hapus) / kanan (simpan) + kuota rewarded
│   │   │   └── PhotoSwipeViewModel.kt   # Manajemen antrean foto & undo/konfirmasi
│   │   ├── appHibernate/
│   │   │   ├── AppHibernateScreen.kt    # Daftar app jarang dibuka & pintasan tidurkan/pengaturan
│   │   │   └── AppHibernateViewModel.kt # Sinkronisasi data penggunaan aplikasi
│   │   └── shareResult/
│   │       └── ShareResultScreen.kt     # Pratinjau kartu share + tombol kirim ke TikTok/IG/WA
│   └── navigation/
│       └── BroomNavHost.kt              # Navigasi antar layar utama
└── worker/
    └── WeeklyScanWorker.kt              # WorkManager pemindaian berkala ringan tanpa mengganggu baterai
```

### Catatan Keamanan & Kebijakan Android
1. **Review sebelum hapus:** Semua item yang terdeteksi masuk ke daftar tinjauan (`CandidateItem`) terlebih dahulu; pengguna dapat mencentang/menghapus centang sebelum menekan **SAPU BERSIH**.
2. **Whitelist bawaan:** Folder penting seperti `DCIM/Camera` (kecuali foto yang dipilih manual di mode *Swipe*), `Documents`, dan folder yang di-*pin* pengguna dapat masuk *whitelist*.
3. **Transparansi fitur:** Fitur *App Hibernation* membantu mengidentifikasi aplikasi yang jarang dibuka dan mengarahkan pengguna ke halaman pengaturan aplikasi sistem untuk menghentikan paksa/menidurkan aplikasi secara aman di perangkat non-root.
