# Broom (Sapu) — Paket Arsitektur Kotlin & Room, Skrip Konten TikTok/IG, serta Kartu Share

Paket ini berisi struktur arsitektur Android (Kotlin + Jetpack Compose + Room Database), contoh implementasi inti yang aman untuk Android modern, naskah konten TikTok & Instagram Reels/Story, serta spesifikasi/template Kartu Share siap pakai untuk aplikasi **Broom (Sapu)**.

## Isi Paket
1. `kotlin-room-architecture/FOLDER_STRUCTURE.md` — Susunan folder dan tanggung jawab tiap layer (`data`, `domain`, `ui`, `worker`).
2. `kotlin-room-architecture/BroomRoomDatabase.kt` — Entity, DAO, dan `RoomDatabase` untuk riwayat sapu, kandidat file aman, whitelist folder, dan streak/pencapaian.
3. `kotlin-room-architecture/SafeCleanerEngine.kt` — Alur pemindaian aman (file sementara/log publik, media duplikat/besar via `MediaStore`, serta bantuan *App Hibernation* via `UsageStatsManager` & pengaturan aplikasi tanpa menghapus file sistem berbahaya).
4. `kotlin-room-architecture/ShareCardRenderer.kt` — Komponen Compose untuk merender kartu hasil sapu (`1080x1920` px / rasio Story & TikTok) dan mengirimkannya lewat Android Share Sheet.
5. `marketing-scripts/tiktok-ig-scripts.md` — Naskah video TikTok & Instagram (Reels/Story) dengan hook, visual cue, audio ASMR, dan CTA.
6. `share-cards/share-card-templates.md` & `share-cards/share_card_preview.svg` — Copy kartu share, variasi angka/pencapaian, dan contoh tata letak visual.
