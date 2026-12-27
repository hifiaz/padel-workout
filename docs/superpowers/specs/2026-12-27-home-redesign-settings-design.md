# Desain (singkat): Beranda baru, halaman Pengaturan, tab Buat dihapus

Tanggal: 2026-12-27 · Status: disetujui user

## Intent
- Bottom bar terlalu penuh (5 tab) dan tab "Buat" membingungkan (isinya draft builder + latihan tersimpan + riwayat).
- Beranda saat ini bercampur dengan formulir pengaturan (bahasa & level).
- Tujuan: Beranda menjawab "hari ini latihan apa?"; pengaturan punya tempat sendiri; latihan kustom tetap bisa dibuat lewat Progres.

## Goals
- Bottom bar 4 tab: Beranda · Pustaka · Program · Progres.
- Isi Builder pindah ke Progres: blok "Latihan Saya" (daftar tersimpan + "＋ Buat latihan baru" yang membuka editor sebagai layar penuh di dalam tab Progres) di atas blok "Riwayat".
- Beranda baru: sapaan + ikon gerigi (→ Pengaturan), kartu "Latihan hari ini" (program rekomendasi, tombol lime ▶ Mulai sekarang langsung membuka sesi berjalan, tautan "Lihat semua" → tab Program), kartu "Lanjutkan" (riwayat terakhir bila ada; ▶ memulai sesi berjalan dengan isi riwayat itu), 2 kartu akses cepat (Pustaka 680 latihan, Program 5 program), daftar vertikal Program Padel.
- Halaman Pengaturan penuh (dibuka dari gerigi): Bahasa (segmented), Level (segmented), Tentang aplikasi (versi, Kebijakan privasi → GitHub Pages, Kode sumber → GitHub). Semua tersimpan lewat SettingsRepository.
- Bilingual ID/EN untuk semua teks baru (`Strings.id(en, idn)` — argumen pertama Indonesian).

## Non-goals
- Tidak ada perubahan pada player 3D, sesi berjalan, katalog, atau program.
- Tidak ada tab atau ikon pengaturan di tab lain.
- Tidak mengubah skema SQLDelight atau repository.

## Anti-goals (kegagalan walau "jalan")
- Karakter Night Court hilang (warna BallLime #E0FF4F, latar gelap, Space Grotesk, kartu sudut 16–20dp).
- Teks teknis/developer-facing di UI orang awam.
- Segitmen bahasa/level masih muncul di Beranda.

## Keputusan yang ditetapkan
- Bottom bar 4 tab (Buat dihapus).
- Builder di Progres (opsi A), bukan tab baru.
- Gerigi hanya di Beranda.
- Kartu "Lanjutkan" memakai riwayat terakhir (`WorkoutRepository.workouts().firstOrNull()`), bukan draft Builder.
- Editor Builder = panel penuh di dalam tab Progres dengan "← Kembali"; setelah Simpan/Hapus/Edit kembali ke daftar; draft yang sedang diedit bisa dibuka lagi lewat tombol "＋ Buat latihan baru" (jika ada draft entries → tombol berubah label? tidak: tombol selalu membuka editor dengan draft saat ini).
- Tombol "＋ Tambah dari Pustaka" di detail latihan tetap menambah ke draft; ditambah pesan singkat "Ditambahkan ke Latihan Saya · lihat di Progres".
- Mode pilih di Pustaka tidak berubah (tombol "Selesai" memanggil BuilderPicker.stop()).
- Pengaturan: versi dari konstanta `APP_VERSION` (shared) = "1.1.0" (disamakan dengan build.gradle.nama); tautan privasi & GitHub via `UrlPending.open` (sudah ada).
- Program di Beranda: 5 kartu vertikal; tap → tab Program lalu buka detail? Sederhana: tab Program, layar daftar (nilai open di ProgramsTab lokal). Agar langsung membuka detail, Beranda dapat menyimpan `programToOpen` di singleton kecil (mis. `ProgramsNav.pendingId: StateFlow<String?>`), dibaca & dikosongkan oleh ProgramsTab.

## Bagian yang disentuh
- `AppRoot.kt` — bottom bar 4 tab; state halaman Pengaturan (full-screen overlay) di level AppRoot atau di HomeTab (direkomendasikan: di AppRoot agar menutupi bottom bar, dengan `SettingsController` kecil atau `remember` + callback). Sederhana: state `showSettings` di AppRoot, HomeContent(onOpenSettings).
- `HomeTab.kt` — tulis ulang.
- `SettingsScreen.kt` (baru) di `ui/screens/settings/`.
- `ProgressTab.kt` — tambah blok "Latihan Saya" + tombol buat baru; state `editorOpen` lokal; render `BuilderEditor` saat terbuka.
- `BuilderTab.kt` — pisahkan editor menjadi `BuilderEditor(onClose)` yang bisa dipanggil dari Progres; hapus object BuilderTab (atau sisakan tipis) bila tak dipakai lagi.
- `ProgramsTab.kt` — baca `ProgramsNav.pendingId` untuk membuka detail dari Beranda.
- `ExerciseDetailOverlay.kt` — tambah pesan umpan balik singkat setelah menambah.
- `PadelIcons.kt` — tambah ikon `Settings` (gerigi).
- `Strings.kt` — kunci baru bilingual.
- Test: `StringsTest`/unit untuk helper murni (mis. pemilihan program rekomendasi & riwayat terakhir), `ProgramsNavTest` bila ada logika, serta verifikasi build + test yang ada tetap hijau.

## Yang diserahkan ke pelaksana
- Detail layout persis (spacing, ukuran ikon), nama komponen, dan teks persis di Strings.
