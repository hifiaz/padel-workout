# Padel Workout

Aplikasi mobile latihan khusus pemain **padel** — Android & iOS — dibangun dengan
**Kotlin Multiplatform (KMP)** + **Compose Multiplatform**, memakai pemain latihan 3D
dari proyek open-source [TalktoFit 3D Exercises](https://github.com/cihataykas/talktofit-3d-exercises) (MIT).

## Fitur

- **Home** — sapaan, kartu rekomendasi program sesuai level (Pemula/Menengah/Lanjut), pilih level.
- **Pustaka** — 680 latihan 3D; pencarian lokal, filter kategori, kartu otot dominan.
- **Detail Latihan** — bar share otot, kesalahan form umum, tombol:
  **Mulai** (pemain 3D), **Tambah favorit**, **Tambah latihan** (ke draft builder), **Lihat di web**.
- **Pemain 3D** — Android: komponen AAR TalktoFit (API 31+, fallback WebView/web di bawah itu);
  iOS: WKWebView ke web player (deep-link `#id/sex`). Kontrol: kelamin model, play/pause, kecepatan, sorot mistake.
- **Program Padel** — 5 program hard-coded (validasi id terhadap katalog asli): pemanasan & mobilitas,
  rotasi core & stabilitas, daya tungkai & lateral, kekuatan upper-body, sesi lapangan penuh.
- **Builder Latihan Kustom** — susun sesimu: nama, tanggal, sets/reps/istirahat per latihan, simpan ke DB.
- **Progres** — riwayat workout tersimpan, statistik ringkas (jumlah sesi, total menit), hapus.
- **Favorit** — tersimpan lokal via SQLDelight.
- Bilingual: **Bahasa Indonesia** (default) + English; dark mode default; Material 3.

## Teknologi

| Lapis      | Pilihan                                                        |
|------------|----------------------------------------------------------------|
| UI         | Compose Multiplatform 1.13 + Voyager (navigasi tab)            |
| DI         | Koin 4.x (`KoinPlatform.getKoin()`)                            |
| Storage    | SQLDelight (SQLite)                                            |
| Pemain 3D  | AAR TalktoFit (Android) / WKWebView (iOS) / web fallback       |
| Build      | Gradle 9.9 + AGP 9 (compileSdk 37.1), Xcode 27                 |

## Struktur

```
shared/                  KMP module (targets: android, iosArm64, iosSimulatorArm64, jvm)
  commonMain/            model, parser katalog, PadelMapper, repo, use case,
                         UI Compose (theme, strings ID/EN, navigation, screens)
  androidMain/           driver SQLDelight, pemain AAR, OpenUrl (Intent)
  iosMain/               driver SQLDelight, pemain WKWebView, MainViewController
  jvmMain/               stub JVM untuk test
androidApp/              APK Android (MainActivity, Koin start, assets)
iosApp/                  project Xcode via xcodegen (SwiftUI + ComposeUIViewController)
scripts/prepare_assets.py  unduh catalog.json + klip 3D ke assets
```

## Cara Build

### Prasyarat
- JDK 17 (mis. JBR Android Studio: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"`)
- Android SDK (`ANDROID_HOME`), platform android-37.1 ter-install
- Xcode 27 + runtime simulator iOS (untuk app iOS)

### Android

```bash
# 1. Unduh aset (catalog.json + 104 klip curated ±18 MB; opsi --all ≈ 246 latihan/±80 MB)
python3 scripts/prepare_assets.py

# 2. Build & install
./gradlew :androidApp:assembleDebug
adb install androidApp/build/outputs/apk/debug/androidApp-debug.apk
```

### iOS

```bash
# 1. Build framework debug untuk simulator
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64

# 2. Generate project & build
cd iosApp && xcodegen generate && cd ..
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp \
  -destination 'generic/platform=iOS Simulator' build
```

Catatan: `project.yml` mereferensikan framework release path
`shared/build/bin/iosSimulatorArm64/releaseFramework/` — build release framework
(`:shared:linkReleaseFrameworkIosSimulatorArm64`) bila memakai konfigurasi Release.

### Test

```bash
./gradlew :shared:jvmTest          # 61 unit test (parser, mapper, program, repo, use case)
./gradlew :shared:allTests         # + test iOS simulator (butuh runtime iOS ter-install)
```

## Kredit

- [TalktoFit 3D Exercises](https://github.com/cihataykas/talktofit-3d-exercises) oleh Cihat Aykaş —
  katalog 680 latihan, klip 3D, dan komponen pemain (lisensi MIT).
- Klip 3D di-bundle hanya untuk ±52 latihan inti program; latihan lainnya otomatis
  memakai fallback "Lihat di web".
