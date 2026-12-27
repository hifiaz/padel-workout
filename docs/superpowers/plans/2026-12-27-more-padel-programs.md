# Lebih Banyak Program Padel — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Dari 5 program padel menjadi 17 program terkurasi, dengan halaman Program berfilter level dan Beranda yang tetap ringkas.

**Architecture:** Semua program tetap hardcoded di `PadelPrograms.kt` (data murni, tanpa DB/remote). Tambah helper murni `programsOfLevel(level)` dan `PROGRAM_LEVELS`, filter level di `ProgramsTab` memakai `SingleChoiceSegmentedButtonRow` (pola sama seperti `SettingsScreen`), dan Beranda menampilkan 3 program pertama + "Lihat semua →".

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform, kotlin.test (jvmTest), Material 3.

**Spec:** `docs/superpowers/specs/2026-12-27-more-padel-programs-design.md`

## Global Constraints

- Semua `exerciseId` wajib ada di katalog asli 680 latihan (`shared/src/jvmTest/resources/catalog.json`).
- Tiap program: `nameId = nameEn` (sama), `descId`/`descEn` berbeda bahasa, `level` ∈ {"Pemula", "Menengah", "Lanjut"}, `sessions` 1–2 sesi, tiap sesi 4–8 latihan, `sets` 2–4, `restSeconds` 20–90.
- Nama sesi: "Sesi A — ..." (Indonesia) dan "Session A — ..." (English), dua sesi maksimal per program.
- Bilingual ID/EN, default Indonesia. `Strings.id(en, idn)` — argumen pertama ENGLISH.
- Semua 17 ID program unik; 5 ID lama tidak boleh berubah.
- Tiap level (Pemula/Menengah/Lanjut) punya minimal 2 program.
- Build/test: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"` lalu `./gradlew :shared:jvmTest`. iOS compile: `./gradlew :shared:compileKotlinIosSimulatorArm64`.
- TDD wajib: test RED dulu, lalu implementasi GREEN.
- Komunikasi CLI/commit: Bahasa Indonesia atau convention repo (`feat:`, `fix:`, `docs:`).

## Review Focus

- **ID latihan typo / tidak ada di katalog** → `everyExerciseIdExistsInRealCatalog` gagal; semua ID di bawah sudah dicek ada.
- **Program dengan `level` di luar tiga nilai** → `everyProgramHasLevelAndName` gagal.
- **Filter level tidak menyaring saat dipilih** → test pure `programsOfLevel` mengunci hasil; UI memakai fungsi yang sama.
- **Beranda terlalu panjang setelah program jadi 17** → test/assert bahwa Beranda memakai `padelPrograms().take(3)` (tidak ada test UI, jadi dicek di review kode).
- **Duplikasi nama program / id** → test id unik + nama unik.
- **Level tanpa program** → test tiap level ≥2 program.

---

### Task 1: Data 17 program + test spec

**Files:**
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/data/PadelPrograms.kt`
- Test: `shared/src/jvmTest/kotlin/id/padel/shared/data/PadelProgramsTest.kt`

**Interfaces:**
- Consumes: `ProgramEntry(exerciseId, sets, repsOrSeconds, restSeconds)`, `ProgramSession(nameId, nameEn, exercises)`, `PadelProgram(id, nameId, nameEn, descId, descEn, level, icon, sessions)` (sudah ada).
- Produces: `padelPrograms(): List<PadelProgram>` dengan 17 item; `PROGRAM_LEVELS: List<String> = listOf("Pemula", "Menengah", "Lanjut")`; `fun programsOfLevel(level: String): List<PadelProgram>`; `fun programById(id: String): PadelProgram?`.

- [ ] **Step 1: Update `PadelProgramsTest.kt` (RED)**

Ganti `thereAreExactly5Programs` dan `programIdsMatchSpec`, tambah test level/keunikan:

```kotlin
@Test
fun thereAreSeventeenPrograms() {
    assertEquals(17, padelPrograms().size)
}

@Test
fun programIdsMatchSpec() {
    val ids = padelPrograms().map { it.id }.toSet()
    assertEquals(
        setOf(
            "lower-body-power-lateral", "core-rotation-stability", "shoulder-health",
            "full-body-strength", "warmup-mobility",
            "speed-agility", "grip-wrist-forearm", "rotator-cuff-smash",
            "knee-ankle-resilience", "hip-mobility-deep", "conditioning-court",
            "anti-extension-core", "glute-hip-power", "explosive-upper-body",
            "posterior-chain", "balance-proprioception", "recovery-desk-reset",
        ),
        ids,
    )
}

@Test
fun everyIdIsUniqueAndEveryLevelHasAtLeastTwo() {
    val programs = padelPrograms()
    assertEquals(programs.size, programs.map { it.id }.toSet().size)
    assertEquals(programs.size, programs.map { it.nameEn }.toSet().size)
    PROGRAM_LEVELS.forEach { level ->
        assertTrue(programsOfLevel(level).size >= 2, "level $level kurang dari 2 program")
    }
}

@Test
fun lookupByIdWorks() {
    assertEquals("speed-agility", programById("speed-agility")!!.id)
    assertEquals(5, programById("does-not-exist")?.let { 1 } ?: 5)
}
```

- [ ] **Step 2: Run test to see RED**

Run: `./gradlew :shared:jvmTest --tests 'id.padel.shared.data.PadelProgramsTest'`
Expected: FAIL — `thereAreSeventeenPrograms` (actual 5), unresolved `PROGRAM_LEVELS`/`programsOfLevel`/`programById`.

- [ ] **Step 3: Tambah helper di `PadelPrograms.kt`**

```kotlin
val PROGRAM_LEVELS: List<String> = listOf("Pemula", "Menengah", "Lanjut")

fun programsOfLevel(level: String): List<PadelProgram> =
    padelPrograms().filter { it.level == level }

fun programById(id: String): PadelProgram? =
    padelPrograms().firstOrNull { it.id == id }
```

- [ ] **Step 4: Tambah 12 program baru di `padelPrograms()`**

Tambahkan setelah program `warmup-mobility` (urutan deklarasi, id & level persis seperti tabel spec). Nama=`nameEn`=`nameId`, `icon` bebas string baru. Pakai isi sesi berikut (semua ID sudah dicek ada di katalog dan belum dipakai 5 program lama, kecuali ditandai):

1. `speed-agility` — **Speed & Agility**, level **Menengah**, icon `"speed"`, descId "Akselerasi, deselerasi, dan gerak lateral cepat untuk mengejar bola." / descEn "Acceleration, deceleration and fast lateral movement to chase the ball."
   - Sesi A — "Sesi A — Sprint & Lateral" / "Session A — Sprint & Lateral": `lunge-sprint` 3×6/sisi 75; `skater-bound` 3×8/sisi 60; `high-knees-running` 3×30 detik 45; `running-intervals` 3×30 detik 90; `suspension-sprinter-start` 3×6 60; `timed-side-hop-test` 3×20 detik 45; `jump-rope` 2×60 detik 30
   - Sesi B — "Sesi B — Lompat & Bound" / "Session B — Jump & Bound": `bounds` 3×8/sisi 60; `single-leg-bound` 3×6/sisi 60; `vertical-jump` 3×5 75; `tuck-jump` 3×5 75; `snap-down-landing` 3×6 45; `broad-jump` 3×5 75; `2-to-1-landing` 2×6/sisi 45

2. `grip-wrist-forearm` — **Grip, Wrist & Forearm**, level **Pemula**, icon `"grip"`, descId "Pegangan raket lebih kuat dan cedera tennis elbow dicegah." / descEn "Stronger racket grip and tennis-elbow prevention."
   - Sesi A — "Sesi A — Kekuatan Pergelangan" / "Session A — Wrist Strength": `barbell-wrist-curl` 3×12 45; `dumbbell-wrist-extension` 3×12 45; `cable-wrist-curl` 3×12 45; `controlled-forearm-pronation-supination` 3×12 30; `wrist-roller` 2×30 detik 30; `plate-pinch` 3×20 detik 30
   - Sesi B — "Sesi B — Cengkeraman & Tarik" / "Session B — Grip & Hang": `dead-hang` 3×20 detik 60; `towel-hang` 3×15 detik 60; `loaded-wrist-flexor-eccentric` 2×10 30; `loaded-wrist-extensor-eccentric` 2×10 30

3. `rotator-cuff-smash` — **Rotator Cuff & Smash Power**, level **Menengah**, icon `"shoulder"`, descId "Bahu eksplosif untuk smash dan bandeja yang lebih keras." / descEn "Explosive shoulder for harder smashes and bandejas."
   - Sesi A — "Sesi A — Rotasi & Kontrol Bahu" / "Session A — Rotation & Shoulder Control": `cuban-press` 3×10 60; `landmine-press` 3×8/sisi 60; `single-arm-landmine-press` 3×8/sisi 60; `cable-external-rotation` 3×12/sisi 45; `band-shoulder-dislocates` 2×12 30; `broomstick-pass-throughs` 2×12 30; `prone-y-t-raises` 3×10 45
   - Sesi B — "Sesi B — Power Overhead" / "Session B — Overhead Power": `single-arm-dumbbell-snatch` 3×6/sisi 75; `dumbbell-halo` 2×8/sisi 30; `kettlebell-halo` 2×8/sisi 30; `arm-circles-front-back` 2×15 20; `cable-rope-face-pulls` 3×15 45

4. `knee-ankle-resilience` — **Knee & Ankle Resilience**, level **Pemula**, icon `"legs"`, descId "Kekuatan lutut dan pergelangan kaki untuk pijakan yang berubah arah." / descEn "Knee and ankle strength for changing-direction footwork."
   - Sesi A — "Sesi A — Tibialis & Kaki" / "Session A — Tibialis & Foot": `tibialis-raise` 3×15 30; `banded-eccentric-tibialis-raise` 3×12 30; `dumbbell-tibialis-raise` 3×12 30; `seated-ankle-circles` 2×10/sisi 20; `banded-ankle-dorsiflexion-mobilization` 2×10/sisi 20
   - Sesi B — "Sesi B — Calf & Keseimbangan" / "Session B — Calf & Balance": `eccentric-calf-lowers` 3×12 30; `single-leg-standing-calf-raise` 3×12/sisi 30; `kettlebell-calf-raise` 3×12 30; `bodyweight-donkey-calf-raise` 2×15 30; `knee-to-wall-ankle-dorsiflexion-test` 2×10/sisi 20; `heel-and-toe-walks` 2×20 langkah 20

5. `hip-mobility-deep` — **Hip Mobility Deep**, level **Pemula**, icon `"mobility"`, descId "Pinggul dan thoracal untuk split-step dan rotasi yang lebih dalam." / descEn "Hips and thoracal for deeper split-steps and rotation."
   - Sesi A — "Sesi A — Pinggul & Thoracal" / "Session A — Hip & Thoracal": `cat-camel` 2×10 20; `prone-press-up-spinal-extension` 2×8 20; `thoracic-extension-over-foam-roller` 2×8 20; `frog-rock-backs` 2×8 20; `half-kneeling-hip-flexor-rock` 2×8/sisi 20; `pilates-mermaid` 2×8/sisi 20
   - Sesi B — "Sesi B — Rotasi & Rentang" / "Session B — Rotation & Range": `walking-knee-hugs` 2×8/sisi 20; `thomas-test-hip-extension` 2×8/sisi 20; `seated-hip-rotation-range-test` 2×8/sisi 20; `seated-thoracic-extension-chest-opener` 2×8/sisi 20

6. `conditioning-court` — **Conditioning for the Court**, level **Lanjut**, icon `"cardio"`, descId "Ketahanan cardio untuk set ketiga yang panjang." / descEn "Cardio endurance for long third sets."
   - Sesi A — "Sesi A — Interval Berat" / "Session A — Heavy Intervals": `battle-ropes` 3×30 detik 60; `sled-push-pull` 3×40 m 75; `rowing-intervals` 3×60 detik 60; `assault-bike` 3×30 detik 60; `ski-erg` 3×30 detik 60
   - Sesi B — "Sesi B — Ketahanan & Pendinginan" / "Session B — Endurance & Cooldown": `sled-pull` 3×40 m 60; `rowing-sprint` 3×30 detik 60; `shadow-boxing` 3×30 detik 45; `stair-climber` 3×60 detik 45; `versaclimber` 2×45 detik 45; `running-cooldown` 1×120 detik 30

7. `anti-extension-core` — **Anti-Extension Core**, level **Menengah**, icon `"core"`, descId "Core anti-ekstensi untuk punggung bawah yang terlindungi." / descEn "Anti-extension core to protect the lower back."
   - Sesi A — "Sesi A — Anti-Ekstensi" / "Session A — Anti-Extension": `dead-bug` 3×10/sisi 30; `dead-bug-weighted` 3×8/sisi 30; `bird-dog` 3×10/sisi 30; `body-saw` 3×8 30; `hand-plank` 3×30 detik 30
   - Sesi B — "Sesi B — Lateral & Adductor" / "Session B — Lateral & Adductor": `copenhagen-plank` 3×20 detik/sisi 30; `side-plank-lateral-raise` 3×10/sisi 30; `mountain-climber` 3×30 detik 30; `bear-crawl` 3×20 detik 45

8. `glute-hip-power` — **Glute & Hip Power**, level **Menengah**, icon `"glutes"`, descId "Hip thrust, abduksi, dan ekstensi pinggul untuk power langkah." / descEn "Hip thrusts, abduction and hip extension for a powerful first step."
   - Sesi A — "Sesi A — Hip Thrust" / "Session A — Hip Thrust": `barbell-hip-thrust` 4×8 75; `single-leg-hip-thrust` 3×8/sisi 60; `kettlebell-hip-thrust` 3×10 60; `single-leg-glute-bridge` 3×10/sisi 45; `dumbbell-feet-elevated-glute-bridge` 3×12 45
   - Sesi B — "Sesi B — Abduksi & Adduksi" / "Session B — Abduction & Adduction": `barbell-glute-bridge` 3×10 60; `b-stance-hip-thrust` 3×10/sisi 60; `glute-kickback-machine` 3×12/sisi 45; `cable-hip-abduction` 3×12/sisi 45; `band-hip-abduction` 3×15/sisi 30; `slider-adductor-slide` 3×10/sisi 45

9. `explosive-upper-body` — **Explosive Upper Body**, level **Lanjut**, icon `"power"`, descId "Press eksplosif dan stabilitas bahu untuk pukulan atas." / descEn "Explosive press and shoulder stability for overhead shots."
   - Sesi A — "Sesi A — Push Eksplosif" / "Session A — Explosive Push": `push-jerk` 4×5 90; `split-jerk` 3×5/sisi 90; `dumbbell-overhead-squat` 3×10 75; `wall-ball` 3×12 60; `landmine-press` 3×8/sisi 60
   - Sesi B — "Sesi B — Power & Kontrol" / "Session B — Power & Control": `single-arm-dumbbell-snatch` 3×6/sisi 75; `kettlebell-turkish-get-up` 3×3/sisi 75; `dumbbell-windmill` 3×6/sisi 60; `cable-bar-face-pull` 3×15 45; `band-high-face-pull` 3×15 45

10. `posterior-chain` — **Posterior Chain Strength**, level **Lanjut**, icon `"posterior"`, descId "Hinge, hamstring, dan punggung bawah untuk kekuatan ledak." / descEn "Hinge, hamstrings and lower back for explosive strength."
    - Sesi A — "Sesi A — Hinge Berat" / "Session A — Heavy Hinge": `sumo-deadlift` 4×6 90; `barbell-romanian-deadlift` 4×8 90; `hip-hinge-speed-romanian-deadlift` 3×8 75; `deficit-barbell-romanian-deadlift` 3×8 75; `back-extension` 3×12 60; `good-mornings` 3×10 75
    - Sesi B — "Sesi B — Hamstring & Lunge" / "Session B — Hamstring & Lunge": `barbell-stiff-leg-deadlifts` 3×10 75; `dumbbell-stiff-leg-deadlift` 3×10/sisi 60; `deficit-dumbbell-romanian-deadlift` 3×8/sisi 60; `dumbbell-good-morning` 3×10 60; `dumbbell-lateral-lunge` 3×8/sisi 60; `bodyweight-alternating-lateral-lunge` 3×10/sisi 45

11. `balance-proprioception` — **Balance & Proprioception**, level **Pemula**, icon `"balance"`, descId "Keseimbangan satu kaki dan kontrol tubuh untuk gerak di lapangan." / descEn "Single-leg balance and body control for on-court movement."
    - Sesi A — "Sesi A — Dasar Keseimbangan" / "Session A — Balance Basics": `single-leg-balance` 3×30 detik/sisi 30; `single-leg-balance-reach` 3×8/sisi 30; `bodyweight-step-up` 3×8/sisi 30; `dumbbell-step-up-high` 2×8/sisi 45; `step-up-with-knee-drive` 3×8/sisi 45
    - Sesi B — "Sesi B — Lateral & Kuat" / "Session B — Lateral & Strong": `standing-cable-hip-abduction` 3×12/sisi 45; `band-hip-abduction` 3×15/sisi 30; `dumbbell-lateral-lunge` 3×8/sisi 45; `bodyweight-alternating-reverse-lunges` 3×10/sisi 45; `dumbbell-goblet-bulgarian-split-squat` 2×8/sisi 60

12. `recovery-desk-reset` — **Recovery & Desk Reset**, level **Pemula**, icon `"recovery"`, descId "Peregangan leher, punggung, dan pergelangan untuk pemulihan harian." / descEn "Neck, back and wrist stretches for daily recovery."
    - Sesi A — "Sesi A — Leher & Bahu" / "Session A — Neck & Shoulders": `seated-chin-tuck-neck-retraction` 2×10 15; `seated-lateral-neck-flexion-hold` 2×20 detik/sisi 15; `neck-curl` 2×10 15; `neck-extension` 2×10 15; `seated-shoulder-rolls-scapular-retraction` 2×10 15; `arm-circles-front-back` 2×10/sisi 15
    - Sesi B — "Sesi B — Punggung & Pergelangan" / "Session B — Back & Wrists": `seated-pelvic-tilt-anterior-posterior` 2×10 15; `seated-thoracic-extension-chest-opener` 2×8/sisi 15; `seated-wrist-extensor-stretch` 2×20 detik/sisi 15; `seated-wrist-flexor-stretch` 2×20 detik/sisi 15; `abdominals-stretch-variation-one` 2×20 detik 15; `abdominals-stretch-variation-two` 2×20 detik 15

Catatan: beberapa ID di atas mungkin sudah dipakai program lain (mis. `arm-circles-front-back`, `dumbbell-lateral-lunge`, `band-hip-abduction`) — pakai saja, tidak ada larangan ID dipakai ulang antar program.

- [ ] **Step 5: Run test to see GREEN**

Run: `./gradlew :shared:jvmTest`
Expected: 17 test pass, 0 fail (semua `PadelProgramsTest` + test lain).

- [ ] **Step 6: Commit**

```bash
git add shared/src/commonMain/kotlin/id/padel/shared/data/PadelPrograms.kt shared/src/jvmTest/kotlin/id/padel/shared/data/PadelProgramsTest.kt
git commit -m "feat(programs): 17 curated padel programs (12 new) with level helpers"
```

---

### Task 2: Filter level di halaman Program

**Files:**
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/programs/ProgramsTab.kt`
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/strings/Strings.kt`

**Interfaces:**
- Consumes: `PROGRAM_LEVELS`, `programsOfLevel(level)` dari Task 1.
- Produces: `ProgramsList` menampilkan `SingleChoiceSegmentedButtonRow` filter: `Semua` + tiap `PROGRAM_LEVELS`, `var filter by remember { mutableStateOf<String?>(null) }`, daftar = `if (filter == null) padelPrograms() else programsOfLevel(filter!!)`.

- [ ] **Step 1: Tambah string**

Di `Strings.kt` bagian Programs:

```kotlin
val programsFilterAll: String get() = id("All", "Semua")
```

- [ ] **Step 2: Implementasi filter di `ProgramsList`**

Ganti `ProgramsList(onOpen: (PadelProgram) -> Unit)` dengan state `filter`. Di atas `LazyColumn` tambahkan:

```kotlin
var filter by remember { mutableStateOf<String?>(null) }
val options = listOf<String?>(null) + PROGRAM_LEVELS
SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
    options.forEachIndexed { i, lv ->
        SegmentedButton(
            selected = filter == lv,
            onClick = { filter = lv },
            shape = SegmentedButtonDefaults.itemShape(i, options.size),
            label = { Text(if (lv == null) Strings.programsFilterAll else lv) },
        )
    }
}
Spacer(Modifier.height(12.dp))
```

dan `items(if (filter == null) padelPrograms() else programsOfLevel(filter!!), key = { it.id })`.
Import `androidx.compose.material3.SegmentedButton`, `SegmentedButtonDefaults`, `SingleChoiceSegmentedButtonRow`, `id.padel.shared.data.PROGRAM_LEVELS`, `id.padel.shared.data.programsOfLevel`.

- [ ] **Step 3: Compile & test**

Run: `./gradlew :shared:jvmTest :shared:compileKotlinIosSimulatorArm64`
Expected: Sukses, 0 fail.

- [ ] **Step 4: Commit**

```bash
git add shared/src/commonMain/kotlin/id/padel/shared/ui/screens/programs/ProgramsTab.kt shared/src/commonMain/kotlin/id/padel/shared/ui/strings/Strings.kt
git commit -m "feat(programs): level filter on Programs page"
```

---

### Task 3: Beranda ringkas (3 program + Lihat semua)

**Files:**
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/home/HomeTab.kt`

**Interfaces:**
- Consumes: `padelPrograms()`, `PadelTabs.programs`, `ProgramsNav.open(id)` (sudah ada).
- Produces: section "Program Padel" di Beranda: `padelPrograms().take(3).forEach { ProgramRow(...) }` + baris "Lihat semua →" (`Strings.viewAll` atau `Strings.seeAllPrograms`) yang menavigasi ke `PadelTabs.programs`.

- [ ] **Step 1: Ubah daftar di `HomeContent`**

Ganti:

```kotlin
SectionHeader(Strings.programsTitle)
padelPrograms().forEach { p ->
    ProgramRow(p, onClick = { ProgramsNav.open(p.id); navigator.current = PadelTabs.programs })
}
```

menjadi:

```kotlin
SectionHeader(Strings.programsTitle)
padelPrograms().take(3).forEach { p ->
    ProgramRow(p, onClick = { ProgramsNav.open(p.id); navigator.current = PadelTabs.programs })
}
Text(
    Strings.seeAllPrograms,
    style = MaterialTheme.typography.labelLarge,
    color = BallLime,
    fontWeight = FontWeight.Bold,
    modifier = Modifier.clickable { navigator.current = PadelTabs.programs },
)
```

Bila perlu import `clickable`.

- [ ] **Step 2: Compile**

Run: `./gradlew :shared:jvmTest :shared:compileKotlinIosSimulatorArm64`
Expected: Sukses.

- [ ] **Step 3: Commit**

```bash
git add shared/src/commonMain/kotlin/id/padel/shared/ui/screens/home/HomeTab.kt
git commit -m "feat(home): show top 3 programs with see-all"
```

---

### Task 4: Verifikasi akhir

- [ ] **Step 1: Semua test**

Run: `./gradlew :shared:jvmTest`
Expected: semua pass.

- [ ] **Step 2: Android debug build**

Run: `./gradlew :androidApp:assembleDebug`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 3: iOS compile**

Run: `./gradlew :shared:compileKotlinIosSimulatorArm64`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Emulator E2E (device-5554)**

`adb install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk` → buka tab Program → pastikan filter Semua/Pemula/Menengah/Lanjut ada dan menyaring (mis. Menengah menampilkan 5 program) → buka Beranda, pastikan hanya 3 Program Row + "Lihat semua →" → ketuk "Lihat semua →" pindah ke tab Program.

- [ ] **Step 5: Commit ledger (opsional) & push**

```bash
git push origin feature/padel-workout-kmp
```
