# Beranda Baru + Pengaturan + Hapus Tab Buat — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Bottom bar 4 tab (Beranda · Pustaka · Program · Progres), Beranda baru yang fokus "latihan hari ini" dengan ikon gerigi ke halaman Pengaturan penuh, dan isi Builder pindah ke tab Progres.

**Architecture:** Semua di `commonMain` (Compose Multiplatform). `AppRoot` menyimpan state `showSettings` agar halaman Pengaturan menutupi bottom bar; `HomeTab` ditulis ulang dan menerima `onOpenSettings` serta callback pindah tab; `ProgressTab` mendapat blok "Latihan Saya" + editor Builder (dipisah dari `BuilderTab.kt` menjadi `BuilderEditor`); `ProgramsTab` membuka detail berdasarkan `ProgramsNav.pendingId` yang diisi Beranda. Logika murni (rekomendasi program, riwayat terakhir, navigasi program) diuji di `commonTest`.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform, Voyager TabNavigator, Koin, SQLDelight, JUnit (jvmTest/commonTest). Build: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew :shared:jvmTest`.

**Spec:** `docs/superpowers/specs/2026-12-27-home-redesign-settings-design.md`

## Global Constraints
- Bahasa Indonesia default + English; semua teks baru lewat `Strings.id(en, idn)` — argumen pertama ENGLISH, kedua INDONESIAN (konvensi `Strings.kt` baris 12–13).
- Tema Night Court: BallLime `#E0FF4F`, latar gelap, sudut kartu 16–20dp, `BallButton` untuk CTA lime, `CourtCard`/`SectionHeader` dari `ui/components/CourtComponents.kt`.
- `Strings.language` disinkronkan dari `SettingsRepository` (sudah di `AppRoot`).
- Nama latihan di UI = `ExerciseNames.displayName` (Title Case).
- `canPlay3d` adalah `@Composable expect fun` — panggil hanya di scope composable.
- `versionName` saat ini "1.1.0" (`androidApp/build.gradle.kts` baris 18).
- URL dibuka lewat `UrlPending.open(url)` (diproses `LaunchedUrlWatcher`), bukan `openUrl` langsung dari callback klik.
- Jangan ubah skema SQLDelight, `WorkoutRepository`, `SessionController`, `PlayerController`.

## Review Focus
- Riwayat kosong → kartu "Lanjutkan" tidak tampil (jangan error `first()` pada list kosong).
- Draft Builder yang sedang diedit lalu user pindah tab / buka Pengaturan → draft tidak hilang (state di `BuilderDraft` singleton, editor memulihkan dari draft).
- Menekan "＋ Buat latihan baru" saat draft sudah berisi entry (dari "Tambah dari Pustaka" di detail) → editor menampilkan entry tersebut, bukan kosong.
- Bahasa diganti di Pengaturan → seluruh tab (termasuk Beranda yang sedang tampil) langsung berganti teks; `Strings.language` di-set di `AppRoot`.
- Program di Beranda di-tap setelah `ProgramsTab` pernah membuka detail lain → `pendingId` dikosongkan setelah dibaca sehingga tidak membuka ulang detail di kunjungan berikutnya.

---

### Task 1: Strings + konstanta versi + ikon Settings

**Files:**
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/strings/Strings.kt`
- Create: `shared/src/commonMain/kotlin/id/padel/shared/AppInfo.kt`
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/navigation/PadelIcons.kt`
- Test: `shared/src/commonTest/kotlin/id/padel/shared/ui/strings/StringsTest.kt` (baru, jika belum ada)

**Interfaces:**
- Produces: `Strings.settingsTitle`, `settingsLanguageSection`, `settingsLevelSection`, `settingsAboutTitle`, `settingsPrivacy`, `settingsSource`, `appVersionLabel`, `todayWorkout`, `resumeTitle`, `resumeLast(name)`, `seeAllPrograms`, `quickLibrary`, `quickLibrarySub(count)`, `quickPrograms`, `quickProgramsSub(count)`, `myWorkoutsTitle`, `newWorkout`, `builderEditorTitle`, `addedToMyWorkouts`; `AppInfo.VERSION: String = "1.1.0"`; `PadelIcons.Settings: ImageVector`.

- [ ] **Step 1: Write the failing test** — `StringsTest.kt`:
```kotlin
package id.padel.shared.ui.strings

import id.padel.shared.data.repo.AppLanguage
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class StringsTest {
    @AfterTest fun reset() { Strings.language = AppLanguage.INDONESIAN }

    @Test fun settingsTitleBilingual() {
        Strings.language = AppLanguage.INDONESIAN
        assertEquals("Pengaturan", Strings.settingsTitle)
        Strings.language = AppLanguage.ENGLISH
        assertEquals("Settings", Strings.settingsTitle)
    }

    @Test fun resumeLastIncludesName() {
        Strings.language = AppLanguage.INDONESIAN
        assertEquals("Terakhir: Sesi A", Strings.resumeLast("Sesi A"))
        Strings.language = AppLanguage.ENGLISH
        assertEquals("Last: Sesi A", Strings.resumeLast("Sesi A"))
    }

    @Test fun quickCountsFormatted() {
        Strings.language = AppLanguage.INDONESIAN
        assertEquals("680 latihan", Strings.quickLibrarySub(680))
        assertEquals("5 program", Strings.quickProgramsSub(5))
        Strings.language = AppLanguage.ENGLISH
        assertEquals("680 exercises", Strings.quickLibrarySub(680))
        assertEquals("5 programs", Strings.quickProgramsSub(5))
    }
}
```
- [ ] **Step 2: Run test to verify it fails** — `./gradlew :shared:jvmTest --tests "id.padel.shared.ui.strings.StringsTest"` → FAIL compile (properti belum ada).
- [ ] **Step 3: Implement** — tambah di `Strings.kt` (bagian akhir, sebelum `}`):
```kotlin
// Pengaturan
val settingsTitle: String get() = id("Settings", "Pengaturan")
val settingsLanguageSection: String get() = id("Language", "Bahasa")
val settingsLevelSection: String get() = id("Your level", "Level kamu")
val settingsAboutTitle: String get() = id("About", "Tentang aplikasi")
val settingsPrivacy: String get() = id("Privacy policy", "Kebijakan privasi")
val settingsSource: String get() = id("Source code on GitHub", "Kode sumber di GitHub")
fun appVersionLabel(version: String): String = id("Version $version", "Versi $version")

// Beranda baru
val todayWorkout: String get() = id("Today's workout", "Latihan hari ini")
val resumeTitle: String get() = id("Continue", "Lanjutkan")
fun resumeLast(name: String): String = id("Last: $name", "Terakhir: $name")
val seeAllPrograms: String get() = id("See all →", "Lihat semua →")
val quickLibrary: String get() = id("Library", "Pustaka")
val quickPrograms: String get() = id("Programs", "Program")
fun quickLibrarySub(n: Int): String = id("$n exercises", "$n latihan")
fun quickProgramsSub(n: Int): String = id("$n programs", "$n program")

// Latihan Saya (Progres)
val myWorkoutsTitle: String get() = id("My workouts", "Latihan Saya")
val newWorkout: String get() = id("＋  New workout", "＋  Buat latihan baru")
val builderEditorTitle: String get() = id("Edit workout", "Susun latihan")
val addedToMyWorkouts: String get() = id("Added to My workouts · see Progress", "Ditambahkan ke Latihan Saya · lihat di Progres")
```
Buat `AppInfo.kt`:
```kotlin
package id.padel.shared

/** Info aplikasi statis untuk bagian Tentang di Pengaturan. */
object AppInfo {
    const val VERSION = "1.1.0"
    const val PRIVACY_URL = "https://hifiaz.github.io/padel-workout/privacy-policy.html"
    const val SOURCE_URL = "https://github.com/hifiaz/padel-workout"
}
```
Tambah ikon `Settings` di `PadelIcons.kt` — gerigi sederhana memakai `path` (fill SolidColor(Color.Black)): lingkaran luar bergerigi 8 gigi + lubang tengah (pakai PathFillType.EvenOdd agar lubang transparan):
```kotlin
val Settings: ImageVector by lazy {
    builder("Settings") {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            // lingkar luar 8 gigi (perkiraan poligon bintang) + lingkar dalam
            moveTo(12f, 2f); lineTo(14f, 2f); lineTo(14.6f, 4.4f); lineTo(16.6f, 5.2f);
            lineTo(18.6f, 4.2f); lineTo(20.6f, 6.2f); lineTo(19.6f, 8.2f); lineTo(20.4f, 10.2f);
            lineTo(22f, 11f); lineTo(22f, 13f); lineTo(20.4f, 13.8f); lineTo(19.6f, 15.8f);
            lineTo(20.6f, 17.8f); lineTo(18.6f, 19.8f); lineTo(16.6f, 18.8f); lineTo(14.6f, 19.6f);
            lineTo(14f, 22f); lineTo(12f, 22f); lineTo(10f, 22f); lineTo(9.4f, 19.6f);
            lineTo(7.4f, 18.8f); lineTo(5.4f, 19.8f); lineTo(3.4f, 17.8f); lineTo(4.4f, 15.8f);
            lineTo(3.6f, 13.8f); lineTo(2f, 13f); lineTo(2f, 11f); lineTo(3.6f, 10.2f);
            lineTo(4.4f, 8.2f); lineTo(3.4f, 6.2f); lineTo(5.4f, 4.2f); lineTo(7.4f, 5.2f);
            lineTo(9.4f, 4.4f); close()
            // lubang tengah
            moveTo(12f, 9f); lineTo(15f, 12f); lineTo(12f, 15f); lineTo(9f, 12f); close()
        }
    }
}
```
(Catatan: path gigi hanya perlu tampak seperti gerigi; tidak ada test visual.)

- [ ] **Step 4: Run test to verify it passes** — `./gradlew :shared:jvmTest --tests "id.padel.shared.ui.strings.StringsTest"` → PASS.
- [ ] **Step 5: Commit** — `git add -A && git commit -m "feat(strings): settings + home strings, app info, settings icon"`

---

### Task 2: Logika murni Beranda + navigasi program ke detail

**Files:**
- Create: `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/home/HomeLogic.kt`
- Create: `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/programs/ProgramsNav.kt`
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/programs/ProgramsTab.kt`
- Test: `shared/src/commonTest/kotlin/id/padel/shared/ui/screens/home/HomeLogicTest.kt`

**Interfaces:**
- Produces: `HomeLogic.recommendedFor(level: PlayerLevel): PadelProgram`; `HomeLogic.latestWorkout(records: List<WorkoutRecord>): WorkoutRecord?` (records sudah terurut terbaru-dulu dari repo; ambil `firstOrNull()`); `ProgramsNav.pendingId: StateFlow<String?>`, `ProgramsNav.open(programId: String)`, `ProgramsNav.consume(): String?` (ambil & null-kan).
- Consumes: `RepsSpec`/`ProgramEntry`? tidak — cukup `PadelProgram`, `PlayerLevel`, `WorkoutRecord`.

- [ ] **Step 1: Write the failing test** — `HomeLogicTest.kt`:
```kotlin
package id.padel.shared.ui.screens.home

import id.padel.shared.data.PadelProgram
import id.padel.shared.data.ProgramEntry
import id.padel.shared.data.ProgramSession
import id.padel.shared.data.padelPrograms
import id.padel.shared.data.repo.PlayerLevel
import id.padel.shared.data.repo.WorkoutRecord
import id.padel.shared.ui.screens.programs.ProgramsNav
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HomeLogicTest {
    @Test fun recommendedMatchesLevel() {
        assertEquals("Pemula", HomeLogic.recommendedFor(PlayerLevel.BEGINNER).level)
        assertEquals("Menengah", HomeLogic.recommendedFor(PlayerLevel.INTERMEDIATE).level)
        assertEquals("Lanjut", HomeLogic.recommendedFor(PlayerLevel.ADVANCED).level)
    }

    @Test fun latestWorkoutNullWhenEmpty() {
        assertNull(HomeLogic.latestWorkout(emptyList()))
    }

    @Test fun latestWorkoutTakesFirst() {
        val a = record(1L, "A"); val b = record(2L, "B")
        assertEquals("A", HomeLogic.latestWorkout(listOf(a, b))?.name)
    }

    @Test fun programsNavOpenThenConsumeOnce() {
        ProgramsNav.open("p1")
        assertEquals("p1", ProgramsNav.consume())
        assertNull(ProgramsNav.consume())
    }

    private fun record(id: Long, name: String) = WorkoutRecord(
        id = id, name = name, date = "2026-12-27", programId = null,
        source = "session", entriesJson = "[]", totalSeconds = 60,
    )
}
```
(Cek signature `WorkoutRecord` di `WorkoutRepository.kt` sebelum menulis test; nama field harus persis.)

- [ ] **Step 2: Run test to verify it fails** — `./gradlew :shared:jvmTest --tests "id.padel.shared.ui.screens.home.HomeLogicTest"` → FAIL compile.
- [ ] **Step 3: Implement** —
`HomeLogic.kt`:
```kotlin
package id.padel.shared.ui.screens.home

import id.padel.shared.data.PadelProgram
import id.padel.shared.data.padelPrograms
import id.padel.shared.data.repo.PlayerLevel
import id.padel.shared.data.repo.WorkoutRecord

/** Logika murni Beranda (mudah diuji). */
object HomeLogic {
    private val levelIds = mapOf(
        PlayerLevel.BEGINNER to "Pemula",
        PlayerLevel.INTERMEDIATE to "Menengah",
        PlayerLevel.ADVANCED to "Lanjut",
    )

    fun recommendedFor(level: PlayerLevel): PadelProgram =
        padelPrograms().firstOrNull { it.level == levelIds[level] } ?: padelPrograms().first()

    fun latestWorkout(records: List<WorkoutRecord>): WorkoutRecord? = records.firstOrNull()
}
```
`ProgramsNav.kt`:
```kotlin
package id.padel.shared.ui.screens.programs

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Permintaan dari Beranda agar ProgramsTab langsung membuka detail program ini. */
object ProgramsNav {
    private val _pendingId = MutableStateFlow<String?>(null)
    val pendingId: StateFlow<String?> = _pendingId

    fun open(programId: String) { _pendingId.value = programId }

    fun consume(): String? { val v = _pendingId.value; _pendingId.value = null; return v }
}
```
`ProgramsTab.kt` — di `ProgramsTab.Content()` tambahkan pembaca `pendingId`:
```kotlin
@Composable
fun Content() {
    val pending by ProgramsNav.pendingId.collectAsState()
    var open by remember { mutableStateOf<PadelProgram?>(null) }
    LaunchedEffect(pending) {
        if (pending != null) {
            val id = ProgramsNav.consume()
            open = padelPrograms().firstOrNull { it.id == id }
        }
    }
    open?.let { program ->
        ProgramDetail(program, onBack = { open = null })
    } ?: ProgramsList(onOpen = { open = it })
}
```
(Cek import `collectAsState`, `LaunchedEffect`, `mutableStateOf`, `getValue`, `setValue` sudah ada di file; tambahkan yang belum.)

- [ ] **Step 4: Run test to verify it passes** — `./gradlew :shared:jvmTest --tests "id.padel.shared.ui.screens.home.HomeLogicTest"` → PASS.
- [ ] **Step 5: Commit** — `git add -A && git commit -m "feat(home): pure home logic + program deep-open nav"`

---

### Task 3: Halaman Pengaturan (`SettingsScreen`)

**Files:**
- Create: `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/settings/SettingsScreen.kt`
- Test: verifikasi kompilasi (tidak ada test UI) — `./gradlew :shared:compileKotlinIosSimulatorArm64` + `:shared:jvmTest`.

**Interfaces:**
- Produces: `@Composable fun SettingsScreen(onBack: () -> Unit)` — layar penuh dengan `statusBarsPadding`, tombol "← Baca: Strings.back" di atas, heading `Strings.settingsTitle`, tiga seksi: Bahasa (segmented `AppLanguage` via `SettingsRepository.setLanguage`), Level (segmented `PlayerLevel` via `settings.setLevel`), Tentang (versi `Strings.appVersionLabel(AppInfo.VERSION)`, baris klik `Strings.settingsPrivacy` → `UrlPending.open(AppInfo.PRIVACY_URL)`, `Strings.settingsSource` → `UrlPending.open(AppInfo.SOURCE_URL)`).
- Consumes: `AppInfo`, `Strings.*` (Task 1), `SettingsRepository` (via `appGet`), `UrlPending`.

- [ ] **Step 1: Implement `SettingsScreen.kt`** — struktur sama dengan `HomeTab` lama untuk segmented button (`SingleChoiceSegmentedButtonRow` + `SegmentedButton`, `SegmentedButtonDefaults.itemShape`), `Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().verticalScroll(...).padding(16.dp))`, judul → seksi dengan `SectionHeader(...)`. Tombol kembali: `Text("←  " + Strings.back, Modifier.clickable(onClick = onBack).padding(vertical = 8.dp))`. Baris Tentang memakai `CourtCard` dengan `Text` clickable.
- [ ] **Step 2: Verifikasi kompilasi** — `./gradlew :shared:compileKotlinIosSimulatorArm64` → BUILD SUCCESSFUL.
- [ ] **Step 3: Commit** — `git add -A && git commit -m "feat(settings): full-screen settings page"`

---

### Task 4: Beranda baru

**Files:**
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/home/HomeTab.kt` (tulis ulang `HomeContent` dan internal composables; pertahankan `greetingForToday`, `nowHour24` expect, `programName`, `levelLabel` internal yang dipakai modul lain)
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/AppRoot.kt` (state `showSettings`, callback ke Home)
- Test: `./gradlew :shared:jvmTest` (semua test, termasuk `HomeLogicTest` dari Task 2) + kompilasi iOS.

**Interfaces:**
- `HomeTab.Content(onOpenSettings: () -> Unit)` — `onOpenSettings` diteruskan ke `HomeContent`.
- `HomeTab.Content()` tidak punya parameter (Voyager Tab). **Keputusan:** state pengaturan di object modul `HomeNav`:
```kotlin
object HomeNav {
    var openSettings by mutableStateOf(false)
}
```
(import `androidx.compose.runtime.getValue/setValue/mutableStateOf`).
`HomeTab.Content()` → `HomeContent(onOpenSettings = { HomeNav.openSettings = true })`.
`AppRoot` (di `TabNavigator(PadelTabs.home)`):
```kotlin
val settingsOpen = HomeNav.openSettings
Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    bottomBar = { if (!settingsOpen) PadelBottomBar(navigator) },
) { innerPadding ->
    Box(Modifier.padding(innerPadding)) {
        if (settingsOpen) SettingsScreen(onBack = { HomeNav.openSettings = false })
        else with(navigator.current) { Content() }
    }
}
```
- HomeContent memakai `HomeLogic.recommendedFor(level)`, `HomeLogic.latestWorkout(records)`, `ProgramsNav.open(program.id)` untuk tap program, `SessionController.start(...)` untuk "▶ Mulai sekarang" dan kartu "Lanjutkan" (`EntriesCodec.decode(record.entriesJson)`), `navigator.current = PadelTab(...)` untuk Pustaka/Program — atau lebih sederhana: `LocalTabNavigator.current` dengan tab objects yang sama dengan `PadelBottomBar`. **Keputusan:** buat object tab bersama di `ui/navigation/PadelTabs.kt`:
```kotlin
object PadelTabs {
    val home = PadelTab({ Strings.tabHome }, PadelIcons.Home) { HomeTab.Content() }
    val library = PadelTab({ Strings.tabLibrary }, PadelIcons.Library) { LibraryTab.Content() }
    val programs = PadelTab({ Strings.tabPrograms }, PadelIcons.Dumbbell) { ProgramsTab.Content() }
    val progress = PadelTab({ Strings.tabProgress }, PadelIcons.Chart) { ProgressTab.Content() }
    val all = listOf(home, library, programs, progress)
}
```
dan `PadelBottomBar` memakai `PadelTabs.all`; `AppRoot` `TabNavigator(PadelTabs.home)`; `HomeContent` navigasi via `LocalTabNavigator.current.current = PadelTabs.library` dst. Hapus `PadelTab` buat jenis tab untuk Builder.
- Layout `HomeContent` (scroll vertical, padding 16dp, spacing 16dp):
  1. Row: judul sapaan (`greetingForToday()`) + `Text(Strings.appName, color = BallLime)` di kiri (weight 1f); ikon gerigi `Icon(PadelIcons.Settings, contentDescription = Strings.settingsTitle, Modifier.clip(CircleShape).clickable(onOpenSettings).padding(8.dp))`.
  2. `SectionHeader(Strings.todayWorkout)` → `CourtCard` (border/aksen lime untuk highlighted — pakai `Card(containerColor = primaryContainer)` seperti `ProgramCard` lama): nama program (`programName(recommended)`), "`N` sesi · level", `Row`: `BallButton("▶ " + Strings.startNow, onClick = { SessionController.start(...) })` + `TextButton(Strings.seeAllPrograms) { navigator.current = PadelTabs.programs }`.
  3. Jika `records.isNotEmpty()`: `SectionHeader(Strings.resumeTitle)` → `Card` clickable `SessionController.start(record.name, EntriesCodec.decode(record.entriesJson))` berisi `Strings.resumeLast(record.name)` (bold), `record.date + " · " + entries.size + " " + Strings.exercisesCount`, dan panah ▶.
  4. Row 2 kartu akses cepat (masing-masing `Modifier.weight(1f)` `CourtCard` clickable): Pustaka (`Strings.quickLibrary` + `Strings.quickLibrarySub(680)`) → tab library; Program (`Strings.quickPrograms` + `Strings.quickProgramsSub(5)`) → tab programs.
  5. `SectionHeader(Strings.programsTitle)` → daftar vertikal 5 program: `Card` clickable { navigator.current = PadelTabs.programs; ProgramsNav.open(p.id) } berisi nama + "`sessions` sesi · level".
- Segitmen bahasa & level dihapus dari Beranda.
- `SessionController.start` signature: `start(name: String, entries: List<WorkoutEntry>)` — cek `SessionController.kt`. Nama sesi untuk program: `programName(program) + " — " + (if (ID) session.nameId else session.nameEn)` (untuk sesi pertama) sama seperti `ProgramsTab` baris 156–165; untuk kartu lanjutkan cukup `record.name`.

- [ ] **Step 1: Rewrite `HomeTab.kt`** sesuai layout di atas (+ object `HomeNav` di file ini).
- [ ] **Step 2: Update `AppRoot.kt`** — `PadelTabs.all` (buang tab Builder), `HomeNav.openSettings` → `SettingsScreen`, bottom bar 4 tab. `TabNavigator(PadelTabs.home)`.
- [ ] **Step 3: Compile & test** — `./gradlew :shared:jvmTest` (86+ tests PASS) dan `./gradlew :shared:compileKotlinIosSimulatorArm64` BUILD SUCCESSFUL; `:androidApp:assembleDebug` OK.
- [ ] **Step 4: Commit** — `git add -A && git commit -m "feat(home): redesigned home, settings gear, 4-tab bar"`

---

### Task 5: Progres — "Latihan Saya" + editor Builder

**Files:**
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/builder/BuilderTab.kt` → pisahkan menjadi `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/builder/BuilderEditor.kt` (`@Composable fun BuilderEditor(onClose: () -> Unit, onSaved: () -> Unit)`), hapus `object BuilderTab` dan `BuilderTab.Content()` (tidak dipakai lagi).
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/progress/ProgressTab.kt` — tambah blok "Latihan Saya" (di atas Riwayat, di dalam `LazyColumn` yang sama atau scroll column):
  - Header `Strings.myWorkoutsTitle` + `BallButton(Strings.newWorkout) { editorOpen = true }`.
  - Daftar `SavedWorkoutCard` (pindahkan composable + `startSaved` (tidak dipakai → hapus) ke `BuilderEditor.kt` atau file `SavedWorkoutCards.kt`) dengan aksi ▶ (SessionController.start), Ubah (`BuilderDraft.edit(...)` + `editorOpen = true`), Hapus.
  - Jika kosong: `Strings.builderSavedEmpty`.
  - Saat `editorOpen` → render `BuilderEditor(onClose = { editorOpen = false }, onSaved = { editorOpen = false })` menggantikan seluruh isi tab (layar penuh di dalam tab), dengan tombol "← Kembali" di atas.
  - Setelah Kembali, `BuilderPicker.stop()` dipanggil agar mode pilih Pustaka tidak menggantung.
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/library/LibraryTab.kt` — saat `picking` dan tombol "Selesai" ditekan: `BuilderPicker.stop()` lalu ??? — maupun: tambahkan di header pick-mode: teks yang sama seperti sekarang; setelah Selesai user kembali manual ke Progres lewat tab bottom bar. Tidak perlu navigasi otomatis.
- Test: `./gradlew :shared:jvmTest` + kompilasi; `BuilderDraftTest`/`SessionControllerTest` tetap hijau.

**Interfaces:**
- `BuilderEditor(onClose: () -> Unit, onSaved: () -> Unit)` — isi `BuilderTab.Content()` lama minus header tab: judul `Strings.builderEditorTitle` + tombol `← Strings.back` (memanggil `onClose`), field nama & tanggal, `Strings.builderHelp`, `BallButton(Strings.builderAddFromLibrary) { BuilderPicker.start(); navigator.current = PadelTabs.library }`, daftar `EntryEditor`, tombol `BallButton(Strings.builderSave)` (simpan → `workouts.addWorkout/updateWorkout`, `BuilderDraft.clear()`, panggil `onSaved()`).
- Catatan: `BuilderTab.Content` lama punya daftar "Latihan tersimpan" di LazyColumn — itu **pindah ke Progres**, editor hanya draft.

- [ ] **Step 1: Pindahkan editor** ke `BuilderEditor.kt` (copy isi lama, buang header tab + daftar tersimpan + `savedMsg` jadi panggil `onSaved`).
- [ ] **Step 2: Update `ProgressTab.kt`** — blok "Latihan Saya" + state `editorOpen` + import yang perlu.
- [ ] **Step 3: Hapus `object BuilderTab`** dan import yang tak terpakai di `AppRoot.kt` (jika ada).
- [ ] **Step 4: Compile & test** — `./gradlew :shared:jvmTest`, `:shared:compileKotlinIosSimulatorArm64`, `:androidApp:assembleDebug` semua SUCCESS.
- [ ] **Step 5: Commit** — `git add -A && git commit -m "feat(progress): My workouts + builder editor moved from removed Builder tab"`

---

### Task 6: Umpan balik "Tambah dari Pustaka" di detail latihan

**Files:**
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/library/ExerciseDetailOverlay.kt` — setelah `BuilderDraft.addOrUpdate(...)` jangan hanya `onDismiss()`; tampilkan pesan singkat. Implementasi minimal: tambah parameter `onAddedToWorkout: (() -> Unit)? = null` (default null) — pemanggil di `LibraryTab.kt` & `FavoritesScreen.kt` meneruskan callback yang men-set state toast di layar pemanggil; TAMPILKAN teks `Strings.addedToMyWorkouts` di bawah kolom pencarian Pustaka (state `addedNotice: String?` di `LibraryContent`, dihapus setelah 3 dtk via `LaunchedEffect`), atau di `FavoritesScreen` serupa. Sederhana: `LibraryTab` sudah punya `addedIds`; set juga `var notice by remember { mutableStateOf(false) }` → `LaunchedEffect(notice) { if (notice) { delay(3000); notice = false } }`, tampilkan `Text(Strings.addedToMyWorkouts, color = BallLime)` di bawah header pick-mode saat `notice`.
- Test: kompilasi + jvmTest.

- [ ] **Step 1: Edit `ExerciseDetailOverlay.kt`** — tambah param `onAddedToMyWorkouts: () -> Unit = {}` dan panggil setelah `BuilderDraft.addOrUpdate(...)` sebelum `onDismiss()`.
- [ ] **Step 2: Edit `LibraryTab.kt`** — state `notice` + tampilkan teks; di pemanggilan `ExerciseDetailOverlay` berikan `onAddedToMyWorkouts = { notice = true }`.
- [ ] **Step 3: Edit `FavoritesScreen.kt`** — pemanggilan `ExerciseDetailOverlay` (ada di file ini) berikan `onAddedToMyWorkouts` serupa bila ada state; minimal biarkan default.
- [ ] **Step 4: Compile & test** — jvmTest + compile iOS + assembleDebug.
- [ ] **Step 5: Commit** — `git add -A && git commit -m "feat(library): feedback after adding exercise to My workouts"`

---

### Task 7: Verifikasi akhir + buang sisa tab Buat

**Files:** grep seluruh repo untuk `tabBuilder`, `BuilderTab`, `BuilderTab.Content`.

- [ ] **Step 1:** `rg -n "BuilderTab|tabBuilder" shared/` → pastikan tidak ada referensi kompilasi; hapus `Strings.tabBuilder` bila tidak dipakai.
- [ ] **Step 2:** `./gradlew :shared:jvmTest` → semua PASS; `./gradlew :shared:compileKotlinIosSimulatorArm64` → OK; `./gradlew :androidApp:assembleDebug` → OK.
- [ ] **Step 3:** (opsional, bila emulator tersedia) Install APK debug, verifikasi `uiautomator dump` untuk Beranda (teks "Latihan hari ini", "Pustaka", "Program", gerigi) dan bottom bar hanya 4 tab.
- [ ] **Step 4: Commit** — `git add -A && git commit -m "chore: remove Builder tab leftovers"`

