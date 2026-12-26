# Padel Workout KMP — Design

**Tanggal:** 2026-12-26
**Status:** Disetujui (user: "ok, mulai bangun")

## Intent & Why
Aplikasi mobile (Android + iOS) latihan khusus pemain padel — kekuatan, power, gerakan lateral, core rotation, pencegahan cedera — memanfaatkan 680 latihan 3D open-source TalktoFit (`cihataykas/talktofit-3d-exercises`). UI satu codebase (Compose Multiplatform), player 3D native per platform.

## Temuan Kunci dari Repo TalktoFit (recon)
- `data/catalog.json`: array 680 latihan. Skema: `id, name, muscles[{name, share}], mistakes[{id, label, region}], frames, fps, set`. **Tidak ada kategori/tag/peralatan** → lapisan mapping padel dibuat di app.
- Android player: AAR v2.0.0 (rilis terbaru), API: `ExerciseLibrary(assets, "data")`, `Exercise.list(json)`, `ExercisePlayer(exercise, library, modifier, sex, playing, speed, frame, mistake, wrong, muscle, theme, onMuscle, onFrame, onError)`. Butuh Android 12+ & GLES3, Compose.
- iOS: Swift Package resmi butuh iOS 18 (RealityKit) → **WebView** lebih longgar; web player mendukung deep-link hash `#<id>/<sex>`.
- Folder `data/` = **287 MB** (clips 211 MB) → tidak di-bundle utuh. Rigs 9.8 MB, equipment 65 MB, skins 1.4 MB.

## Keputusan
1. **Strategi data**: bundle `catalog.json` utuh (±1.3 MB) + **subset ±34 latihan paling relevan padel** (clip male+female ≈ 11 MB, rigs, equipment terkait) di Android assets. Latihan di luar subset → tombol fallback "Lihat di Web" (deep-link). iOS tidak butuh clip (WebView).
2. **Player**: expect/actual `ThreeDPlayer` di shared. Android actual = AAR (`api(files("libs/exercise-player.aar"))` di `shared/androidMain`); jika `onError`/Android < 31 → WebView fallback. iOS actual = `UIKitView` + `WKWebView` ke GitHub Pages dengan hash `#id/sex`. Keterbatasan iOS MVP: toggle correct-vs-mistake & pilih otot tidak bisa dikontrol via URL (dilakukan di UI halaman web).
3. **Navigation**: Voyager 2.2.21-1.10.3 (screen + ScreenModel, paling mulus dengan CMP). **DI**: Koin 4.2.2 (+ koin-compose, voyager-koin). **Storage**: SQLDelight 2.4.1. **Serialization**: kotlinx 1.13.0. **Tanggal**: kotlinx-datetime 0.9.1-0.6.x-compat.
4. **Versi stabil** (dicek ke Maven Central): Kotlin 2.5.0, AGP 9.5.3, Compose Multiplatform 1.13.0, Gradle 9.9.4, compileSdk/target 36, minSdk 26, jvmTarget 17, activity-compose 1.12.0. **Ktor tidak dipakai** (tidak ada network di MVP; spec bilang "jika perlu").
5. **Icons**: tidak pakai `material-icons-extended` (belum ada build 1.13) — pakai icon core bawaan material3 + simbol teks.
6. **Mapping padel** (di `data/PadelMapper`): kategori {Lower Body, Core, Shoulder, Power, Lateral, Mobility, Upper Body} + tag {lateral, rotational, single-leg, explosive, injury-prevention} + peralatan {bodyweight, dumbbell, kettlebell, cable, band, barbell, machine, suspension, medicine-ball, other} — aturan keyword atas `id`/`name` + otot dominan.
7. **5 program padel hardcoded** (Lower Body Power & Lateral, Core Rotation & Stability, Shoulder Health, Full Body Strength for Padel, Warm-up & Mobility), tiap program 1–2 sesi berisi sets/reps/rest, semua id latihan divalidasi terhadap katalog via test.
8. **Bahasa**: ID default + EN, tersimpan di tabel `settings`. Dark mode default (Material 3).
9. **Level** (Pemula/Menengah/Lanjut) dipilih di Home, menyimpan rekomendasi program.

## Non-goals (MVP)
Download-on-demand clip via Ktor, integrasi Swift Package iOS (butuh iOS 18), light theme, onboarding multi-halaman, akun/cloud.

## Struktur
```
shared/
  commonMain/kotlin/id/padel/shared/
    data/ (models, mapper, repository, sqldelight DAO, Koin)
    domain/ (use cases)
    ui/ (theme, l10n, navigation, screens)
  androidMain/  (CatalogDataSource assets, ThreeDPlayer AAR, Koin)
  iosMain/      (CatalogDataSource NSBundle, ThreeDPlayer WKWebView, Koin)
androidApp/     (MainActivity, App, Koin root, assets/data)
iosApp/         (xcodegen, SwiftUI hosting ComposeUIViewController)
```

## Risiko & Mitigasi
- AAR file-dep di library module: diverifikasi saat build; fallback = pindahkan adapter AAR ke androidApp.
- Equipment subset tebak dari scan string biner clip: salah tebak → `onError` → auto WebView fallback (aman).
- JDK 25 toolchain: AGP 9 & Gradle 9.9.4 mendukung; jvmTarget 17.
