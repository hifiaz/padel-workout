# Padel Workout KMP Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Aplikasi mobile Android+iOS latihan khusus padel dengan 680 latihan 3D TalktoFit (player native Android / WebView iOS), program padel siap pakai, workout builder, progress tracking.

**Architecture:** KMP dengan UI terbagi penuh (Compose Multiplatform). `ThreeDPlayer` expect/actual: Android memakai AAR resmi, iOS memakai WKWebView ke web player GitHub Pages. Data katalog di-bundle; lapisan mapping padel menambah kategori/tag yang tidak ada di data mentah.

**Tech Stack:** Kotlin 2.5.0, AGP 9.5.3, Gradle 9.9.4, Compose Multiplatform 1.13.0, Voyager 2.2.21-1.10.3, Koin 4.2.2, SQLDelight 2.4.1, kotlinx-serialization 1.13.0, kotlinx-datetime 0.9.1-0.6.x-compat, activity-compose 1.12.0, compileSdk 36, minSdk 26, jvmTarget 17.

**Spec:** docs/superpowers/specs/2026-12-26-padel-workout-kmp-design.md

## Global Constraints
- Bahasa UI: Indonesia default + English (strings via `Strings` object + `AppLanguage` enum).
- Dark mode default, Material 3.
- minSdk 26; Android player native butuh API 31+ → fallback WebView di bawah itu.
- Semua id latihan di program hardcoded HARUS ada di catalog.json (diuji).
- AAR: `shared/android/libs/exercise-player.aar` v2.0.0 dari rilis GitHub.
- Assets: `catalog.json` utuh + clip subset (±34 latihan × 2 kelamin) + rigs + equipment di `androidApp/src/main/assets/data`.
- jvmTarget/toolchain 17; JDK build = JBR Android Studio (`/Applications/Android Studio.app/Contents/jbr`).
- Tidak memakai material-icons-extended & Ktor.

## Review Focus
1. Id latihan program salah ketik → test katalog (Task 4).
2. Parser catalog vs data asli 680 item → test dari /tmp/catalog.json (Task 2).
3. Klik "Tambah ke Workout" di layar tanpa builder aktif → dialog pilih workout, tidak crash (Task 9).
4. Android < 31 atau onError player → WebView fallback tampil, bukan layar hitam (Task 7).
5. SQLDelight query tanggal (riwayat per hari) konsisten ISO `yyyy-MM-dd` UTC (Task 5).

---

### Task 1: Scaffolding Gradle + versi catalog
**Files:** `settings.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `build.gradle.kts` (root), `shared/build.gradle.kts`, `shared/src/commonMain/kotlin/id/padel/shared/di/VersionProbe.kt`, `shared/src/commonTest/kotlin/id/padel/shared/VersionProbeTest.kt`, gradle wrapper.
**Interfaces:** Produces: workspace Gradle yang `./gradlew :shared:compileKotlinIosSimulator` sukses.
- [ ] Tulis version catalog + root build (baca-saja) + settings + gradle.properties (kotlin.mpl, iosSimulatorArm64).
- [ ] `shared/build.gradle.kts`: androidLibrary plugin `com.android.library` v9.5.3 (namespace `id.padel.shared`, compileSdk 36, minSdk 26), kotlin android/jvm targets, compose plugin, SQLDelight plugin + DB `PadelDb` (shared/src/commonMain/sqldelight/id/padel/db), voyager/koin/coroutines/datetime deps, `api(files("libs/exercise-player.aar"))` di androidMain deps.
- [ ] `VersionProbe.kt` + test sederhana.
- [ ] `gradle wrapper --gradle-version 9.9.4`; verifikasi: `./gradlew projects` exit 0.
- [ ] Download AAR v2.0.0 ke `shared/android/libs/`.
- [ ] Commit.

### Task 2: Model data + parser katalog (TDD)
**Files:** `shared/src/commonMain/kotlin/id/padel/shared/data/model/Models.kt`, `shared/src/commonMain/kotlin/id/padel/shared/data/CatalogParser.kt`, test `shared/src/commonTest/kotlin/id/padel/shared/data/CatalogParserTest.kt`.
**Interfaces:** Produces: `Exercise(id, name, muscles, mistakes, frames, fps, set)`, `MuscleRef(name, share)`, `Mistake(id, label, region)`, `CatalogParser.parse(json: String): List<Exercise>`, `Exercise.muscleNames`, `Exercise.dominantMuscle`.
- [ ] Test: parse sampel (Bodyweight Squat dari katalog asli, /tmp/catalog.json index pertama) → id, 4 otot, 3 mistakes, fps 30.
- [ ] Test: `muscleNames`, `dominantMuscle` == "Quads".
- [ ] `CatalogParser` via kotlinx.serialization.
- [ ] Run test commonMain → pass. Commit.

### Task 3: Mapping padel + data source platform
**Files:** `shared/src/commonMain/kotlin/id/padel/shared/data/PadelMapper.kt`, `data/LocalizedText.kt`, `data/source/CatalogDataSource.kt` (expect), `shared/src/androidMain/.../AssetCatalogDataSource.kt`, `shared/src/iosMain/.../BundleCatalogDataSource.kt`, `shared/src/commonMain/kotlin/id/padel/shared/data/ExerciseCatalog.kt` (repository in-memory), test `PadelMapperTest.kt`.
**Interfaces:** Produces: `ExerciseCatalog(catalog: CatalogDataSource)`: `suspend fun getAll(): List<Exercise>`, `getById(id): Exercise?`, `search(query)`, `byCategory(cat)`, `categories: List<String>`; `PadelMapper.categoryOf(exercise): String`, `tagsOf(exercise): Set<PadelTag>`, `equipmentOf(exercise): String`; `expect class CatalogDataSource { suspend fun loadJson(): String }`.
- [ ] Test mapping: `bodyweight-alternating-lateral-lunge` → Lateral+lateral+bodyweight; `pallof-press` → Core+rotational; `box-jump` → Power+explosive; `copenhagen-plank` → Core+injury-prevention; `worlds-greatest-stretch` → Mobility.
- [ ] Test `ExerciseCatalog.getById` + `search("squat")` non-kosong.
- [ ] Implementasi mapper (keyword id/name + otot) + catalog repository + actual data source.
- [ ] Run test → pass. Commit.

### Task 4: Program padel + validasi katalog (TDD)
**Files:** `shared/src/commonMain/kotlin/id/padel/shared/data/PadelPrograms.kt`, test `PadelProgramsTest.kt`.
**Interfaces:** Produces: `PadelProgram(id, nameId/nameEn, descId/descEn, level, icon, sessions: List<ProgramSession>)`, `ProgramSession(name, exercises: List<ProgramEntry>)`, `ProgramEntry(exerciseId, sets, repsOrSeconds, restSeconds)`, `fun padelPrograms(catalog): List<PadelProgram>` — 5 program sesuai spec.
- [ ] Test: 5 program; tiap `exerciseId` ada di katalog; level ter-set.
- [ ] Implementasi 5 program (id dari /tmp/catalog.json).
- [ ] Run test → pass. Commit.

### Task 5: SQLDelight database + repository
**Files:** `shared/src/commonMain/sqldelight/id/padel/db/Padel.sq`, `data/repo/WorkoutRepository.kt`, `data/repo/SettingsRepository.kt`, `data/db/DriverFactory.kt` (expect), `shared/src/androidMain/.../DriverFactory.kt`, `shared/src/iosMain/.../DriverFactory.kt`, test `WorkoutRepositoryTest.jvm.kt` (jvm test via driver SQLite JVM).
**Interfaces:** Produces: `WorkoutRepository(driver)`: `addWorkout(name, dateIso, programId?, source, entriesJson, totalSeconds): Long`, `workouts(): Flow<List<WorkoutRecord>>`, `workoutCount(): Flow<Int>`, `totalVolumeSeconds(): Flow<Long?>`, `deleteWorkout(id)`; `SettingsRepository`: `language: Flow<AppLanguage>`, `setLanguage`, `level: Flow<String?>`, `setLevel`; `expect class DriverFactory(driverName): createDriver(): SqlDriver`.
- [ ] `.sq` tabel `workout` (id, name, date, programId, source, entriesJson, totalSeconds) + tabel `settings` (key, value) + query.
- [ ] Test JVM: insert 2 → flow count == 2, totalVolume benar, settings roundtrip.
- [ ] DriverFactory actual (Android `AndroidSqliteDriver`, iOS `NativeSqliteDriver`).
- [ ] Run `jvmTest` → pass. Commit.

### Task 6: Koin modules + domain use cases
**Files:** `shared/src/commonMain/kotlin/id/padel/shared/domain/UseCases.kt`, `data/AppDatabase.kt`, `di/SharedKoin.kt`, `shared/src/androidMain/kotlin/id/padel/shared/di/PlatformKoin.android.kt`, `shared/src/iosMain/kotlin/id/padel/shared/di/PlatformKoin.ios.kt`.
**Interfaces:** Produces: `use case GetExercises`, `SearchExercises`, `GetExerciseDetail`, `GetPrograms`, `GetHomeSummary` (struct `HomeSummary(greeting, todayWorkout, programs, recommended, stats)`); `fun sharedKoinModules(): List<Module>` — semua bind; `fun platformModule(): Module` (expect, per platform).
- [ ] `AppDatabase` (driverFactory + queries), `UseCases` thin di atas repo/catalog.
- [ ] Koin modules; `verify()` check.
- [ ] Commit.

### Task 7: Player adapter expect/actual
**Files:** `shared/src/commonMain/kotlin/id/padel/shared/ui/player/PlayerAdapter.kt`, `shared/src/androidMain/kotlin/id/padel/shared/ui/player/PlayerAdapter.android.kt`, `shared/src/iosMain/kotlin/id/padel/shared/ui/player/PlayerAdapter.ios.kt`.
**Interfaces:** Produces: `expect fun ThreeDPlayer(exercise, sex, speed, onNeedWeb: () -> Unit): @Composable UI` — Android actual: `ExercisePlayer` AAR (library dari `ExerciseLibrary(assets,"data")` singleton, API 31+ else WebView composable); iOS actual: `UIKitView` + WKWebView hash `#id/sex` (cache by id+sex).
- [ ] Android: adapter + WebView fallback composable.
- [ ] iOS: adapter WebView.
- [ ] Commit. (Verifikasi visual dilakukan saat Task 12/13.)

### Task 8: L10n + theme + navigation
**Files:** `shared/src/commonMain/kotlin/id/padel/shared/ui/theme/Theme.kt`, `ui/strings/Strings.kt`, `ui/navigation/AppNavigator.kt`, `ui/AppRoot.kt`.
**Interfaces:** Produces: `AppTheme` (dark M3), `Strings` (objek dengan var language: AppLanguage; semua string UI ID/EN), `AppRoot()` composable (Voyager Navigator + tab Home/Library/Programs/Progress/Builder + TabBar bawah kustom).
- [ ] Theme dark default + palet padel (hijau lapangan + oranye bola).
- [ ] Strings ID/EN lengkap (~60 kunci).
- [ ] AppRoot: 5 tab, `TabOptions`, tint warna.
- [ ] Commit.

### Task 9: Screen Home + ExerciseList + ExerciseDetail
**Files:** `shared/src/commonMain/kotlin/id/padel/shared/ui/home/HomeScreen.kt` (+ScreenModel), `ui/library/ExerciseListScreen.kt` (+ScreenModel), `ui/detail/ExerciseDetailScreen.kt` (+ScreenModel).
**Interfaces:** Consumes: Task 2/3/6. Produces: `HomeScreen`, `ExerciseListScreen`, `ExerciseDetailScreen(exerciseId)` — komponen `ExerciseCard`, `CategoryChipRow`, `FilterSheet` (kategori/otot/peralatan/tag); "Lihat 3D" → PlayerScreen; "Tambah ke Workout" → dialog pilih draft builder / buat baru.
- [ ] Home: greeting, progress card (workoutCount, totalVolumeSeconds), quick access (Latihan Hari Ini→program rekomendasi, Program Padel, Favorit), rekomendasi per level.
- [ ] Library: search + chip kategori + filter sheet (otot/peralatan/tag) + LazyColumn kartu latihan.
- [ ] Detail: nama, otot bar-share, mistakes list, tombol Lihat 3D / Tambah ke Workout / Favorit / Lihat di Web.
- [ ] Commit.

### Task 10: PlayerScreen + FavoritesScreen
**Files:** `shared/src/commonMain/kotlin/id/padel/shared/ui/player/PlayerScreen.kt` (+ScreenModel), `ui/favorites/FavoritesScreen.kt`.
**Interfaces:** Consumes: ThreeDPlayer (Task 7), repo favorit (Task 5). Produces: `PlayerScreen(exerciseId)` — kontrol sex toggle, playing/pause, speed slider, frame seek, pilih mistake (correct-form toggle), muscle select; web fallback tombol. `FavoritesScreen`: daftar favorit, klik → detail.
- [ ] PlayerScreen lengkap + state ScreenModel.
- [ ] FavoritesScreen.
- [ ] Commit.

### Task 11: Programs + WorkoutBuilder + Progress
**Files:** `shared/src/commonMain/kotlin/id/padel/shared/ui/programs/ProgramsScreen.kt` (+ProgramDetailScreen), `ui/builder/WorkoutBuilderScreen.kt`, `ui/progress/ProgressScreen.kt`.
**Interfaces:** Consumes: Task 4/5/9. Produces: `ProgramsScreen` (5 kartu program → detail sesi → "Mulai" isi builder), `WorkoutBuilderScreen(workoutId?)` (list entry, edit sets/reps/rest, tambah dari library, simpan→repo, jadwal hari `dateIso`), `ProgressScreen` (riwayat dari repo, statistik sederhana, hapus).
- [ ] Programs + detail + "Mulai" → builder terisi.
- [ ] Builder: CRUD entry + simpan + jadwal.
- [ ] Progress: riwayat + statistik + favorit tab.
- [ ] Commit.

### Task 12: Android app
**Files:** `androidApp/build.gradle.kts`, `androidApp/src/main/AndroidManifest.xml`, `src/main/kotlin/id/padel/android/MainActivity.kt`, `src/main/res/...` (icon adaptive, themes), `src/main/assets/data/**` (catalog + subset clips/rigs/equipment/skins).
**Interfaces:** Consumes: AppRoot + platformModule. Produces: APK ter-install & jalan.
- [ ] Manifest (INTERNET untuk WebView), MainActivity (setContent { AppRoot() } + Koin start).
- [ ] Script `scripts/prepare_assets.py` download catalog+subset dari GitHub raw ke assets.
- [ ] `./gradlew :androidApp:assembleDebug` sukses → install ke emulator/device bila ada.
- [ ] Commit.

### Task 13: iOS app
**Files:** `iosApp/project.yml` (xcodegen), `iosApp/Config.xcconfig`, `src/main.rs`... (SwiftUI App, ContentView, Info.plist via xcodegen).
**Interfaces:** Consumes: shared framework + AppRoot. Produces: iOS app jalan di simulator.
- [ ] `shared` export framework `PadelFramework` (baseName) + `embedAndSignAppleFrameworkForXcode` sudah bawaan KMP.
- [ ] project.yml: target iOS 17 (WKWebView ok), Swift code: `ComposeViewController` + Koin init.
- [ ] `xcodegen generate` + `xcodebuild -scheme iosApp -destination 'platform=iOS Simulator,name=...' build` sukses.
- [ ] Commit.

### Task 14: E2E verification + README
**Files:** `README.md`, `.gitignore`, screenshot bila emulator ada.
- [ ] `./gradlew build` (semua test) pass.
- [ ] Android: boot emulator bila tersedia → install → screenshot Home/Detail/Player → verifikasi player 3D jalan.
- [ ] iOS: build + boot simulator iPhone 17 Pro → screenshot.
- [ ] README: cara build, kredit TalktoFit (MIT), struktur.
- [ ] Commit final.
