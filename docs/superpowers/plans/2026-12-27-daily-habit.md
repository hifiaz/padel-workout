# Daily Habit Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Tambah loop kebiasaan harian yang 100% lokal — streak + kalender, pengingat lokal, "Lanjut hari ke-N", dan tips harian.

**Architecture:** Logika murni di `domain/` (StreakLogic, HomeLogic, DailyTips) diuji di `commonTest`; UI di `commonMain`; hanya `DailyReminder` yang punya implementasi platform (Android AlarmManager, iOS UNUserNotificationCenter, JVM no-op).

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform, kotlinx-datetime, SQLDelight, Koin, kotlin.test.

**Spec:** `docs/superpowers/specs/2026-12-27-daily-habit-design.md`

## Global Constraints

- Tanpa backend/login/push; semua data di perangkat (`settings` table + `workout` table).
- `Strings.id(en, idn)` — argumen pertama ENGLISH, kedua INDONESIAN.
- Semua tanggal `YYYY-MM-DD`; hari dihitung via kotlinx-datetime `LocalDate`.
- Build: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew :shared:jvmTest :shared:compileKotlinIosSimulatorArm64 :androidApp:assembleDebug`
- Test sekarang: 98 test, 0 gagal. Jangan tambah dependency baru.
- Notifikasi izin diminta hanya saat toggle ON; tidak di onboarding.

## Review Focus

- Dua latihan di hari yang sama dihitung satu hari (bukan 2 streak) — `StreakLogicTest.deduplicatesSameDay`.
- Hari ini belum latihan + kemarin latihan → streak tidak putus — `StreakLogicTest.todayNotYetDoneKeepsStreakFromYesterday`.
- Riwayat dengan tanggal masa depan / tak urut tidak merusak streak — `StreakLogicTest.ignoresFutureAndUnsorted`.
- Program dengan nama sesi berbeda bahasa (ID/EN) tetap cocok untuk hitung hari ke-N — `HomeLogicNextSessionTest.fallsBackToSessionNameMatch`.
- Reminder OFF setelah ON → `cancel()` dipanggil & notifikasi tidak muncul; setting tersimpan melewati restart — `ReminderPrefsTest`.

---

### Task 1: StreakLogic (murni)

**Files:**
- Create: `shared/src/commonMain/kotlin/id/padel/shared/domain/StreakLogic.kt`
- Test: `shared/src/commonTest/kotlin/id/padel/shared/domain/StreakLogicTest.kt`

**Interfaces:**
- Produces:
```kotlin
data class StreakDay(val date: String, val trained: Boolean)
data class StreakSummary(val current: Int, val longest: Int, val didToday: Boolean, val heat: List<StreakDay>)
object StreakLogic {
    fun summarize(dates: List<String>, todayIso: String, days: Int = 30): StreakSummary
}
```

- [ ] **Step 1: Write the failing test** `StreakLogicTest.kt`:
```kotlin
class StreakLogicTest {
    @Test fun emptyIsZero() {
        val s = StreakLogic.summarize(emptyList(), "2026-12-27")
        assertEquals(0, s.current); assertEquals(0, s.longest); assertFalse(s.didToday)
        assertEquals(30, s.heat.size); assertTrue(s.heat.none { it.trained })
    }
    @Test fun todayTrainedCounts() {
        val s = StreakLogic.summarize(listOf("2026-12-27"), "2026-12-27")
        assertEquals(1, s.current); assertTrue(s.didToday)
        assertTrue(s.heat.last().trained); assertEquals("2026-12-27", s.heat.last().date)
    }
    @Test fun todayNotYetDoneKeepsStreakFromYesterday() {
        val s = StreakLogic.summarize(listOf("2026-12-25", "2026-12-26"), "2026-12-27")
        assertEquals(2, s.current); assertEquals(2, s.longest); assertFalse(s.didToday)
    }
    @Test fun gapBreaksStreak() {
        val s = StreakLogic.summarize(listOf("2026-12-24", "2026-12-25", "2026-12-27"), "2026-12-27")
        assertEquals(1, s.current); assertEquals(2, s.longest)
    }
    @Test fun deduplicatesSameDay() {
        val s = StreakLogic.summarize(listOf("2026-12-26", "2026-12-26", "2026-12-27"), "2026-12-27")
        assertEquals(2, s.current)
    }
    @Test fun ignoresFutureAndUnsorted() {
        val s = StreakLogic.summarize(listOf("2026-12-30", "2026-12-27", "2026-12-25", "2026-12-26"), "2026-12-27")
        assertEquals(3, s.current); assertEquals(3, s.longest)
        assertEquals(30, s.heat.size)
    }
    @Test fun heatCoversLastNDaysEndingToday() {
        val s = StreakLogic.summarize(listOf("2026-12-27", "2026-12-10"), "2026-12-27", days = 7)
        assertEquals(7, s.heat.size)
        assertEquals("2026-12-21", s.heat.first().date)
        assertEquals("2026-12-27", s.heat.last().date)
        assertTrue(s.heat.last().trained)
        assertTrue(s.heat.none { it.date == "2026-12-20" })
    }
}
```
- [ ] **Step 2: Run test to verify it fails**: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew :shared:jvmTest --tests "id.padel.shared.domain.StreakLogicTest"` → FAIL `Unresolved reference 'StreakLogic'`.
- [ ] **Step 3: Implement** `StreakLogic.kt`: parse tanggal dengan `LocalDate.parse` (kotlinx-datetime); buang tanggal `> today`; set hari unik; `current`: mulai `cursor = today`, bila `today` tidak ada di set → `cursor = today.minus(1, DateTimeUnit.DAY)`; hitung mundur selama `cursor in set`; `longest`: urutkan set lalu hitung run berurutan (selisih 1 hari); `didToday = today in set`; `heat` = `days` elemen terakhir berakhir di `today` (i dari `days-1` downTo 0 → `today.minus(i.toLong(), DateTimeUnit.DAY)`).
- [ ] **Step 4: Run test** → PASS (semua 7 test baru + 98 lama).
- [ ] **Step 5: Commit** `git add -A shared/src && git commit -m "feat(streak): pure StreakLogic with current/longest/30-day heat"`

### Task 2: DailyTips (murni)

**Files:**
- Create: `shared/src/commonMain/kotlin/id/padel/shared/data/DailyTips.kt`
- Test: `shared/src/commonTest/kotlin/id/padel/shared/data/DailyTipsTest.kt`

**Interfaces:**
- Produces:
```kotlin
data class DailyTip(val en: String, val id: String)
object DailyTips {
    val all: List<DailyTip>   // 30 item, en & id tidak blank
    fun tipFor(dateIso: String): DailyTip
}
```
- [ ] **Step 1: Failing test**: `allHasThirty` (size 30, none blank), `sameDaySameTip` (`tipFor("2026-12-27") == tipFor("2026-12-27")`), `consecutiveDaysDiffer` (`tipFor("2026-12-27") != tipFor("2026-12-28")`), `wrapsAfterThirty` (`tipFor("2026-12-27") == tipFor("2027-01-26")`).
- [ ] **Step 2: Run** → FAIL unresolved `DailyTips`.
- [ ] **Step 3: Implement**: 30 tips padel pendek (teknik, recovery, pemanasan, mental, taktik — mis. "Pemanasan 5 menit sebelum masuk lapangan", "Minum air sebelum haus", "Fokus ke split step, bukan lari"). `tipFor`: `val idx = LocalDate.parse(dateIso).toEpochDays().mod(all.size)` (int).
- [ ] **Step 4: Run** → PASS.
- [ ] **Step 5: Commit** `git commit -m "feat(tips): 30 bilingual daily padel tips"`

### Task 3: SettingsRepository reminder prefs

**Files:**
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/data/repo/SettingsRepository.kt`
- Test: `shared/src/jvmTest/kotlin/id/padel/shared/data/repo/ReminderPrefsTest.kt`

**Interfaces:**
- Produces on `SettingsRepository`:
```kotlin
val reminderEnabled: StateFlow<Boolean>       // default false
val reminderHourMinute: StateFlow<Pair<Int, Int>>  // default 16 to 30
fun setReminder(enabled: Boolean, hour: Int, minute: Int)
```
Keys: `reminder_enabled` ("1"/"0"), `reminder_hour`, `reminder_minute`. Default 16:30 bila key belum ada.
- [ ] **Step 1: Failing test** `ReminderPrefsTest` (pakai `WorkoutRepository` in-memory seperti `WorkoutRepositoryTest`, buat `PadelDb.Schema.create(driver)`): default disabled & 16:30; `setReminder(true, 7, 5)` → flows update + repo baru (simulasi restart) membaca enabled=true, 7 to 5; `setReminder(false, 7, 5)` → enabled false, jam tetap 7:5.
- [ ] **Step 2: Run** `./gradlew :shared:jvmTest --tests "id.padel.shared.data.repo.ReminderPrefsTest"` → FAIL unresolved.
- [ ] **Step 3: Implement** di `SettingsRepository`: `MutableStateFlow` dari `repo.getSetting(KEY_REMINDER_ENABLED) == "1"`, `hour = getSetting(KEY_REMINDER_HOUR)?.toIntOrNull()?.coerceIn(0,23) ?: 16`, `minute = ... ?: 30`; `setReminder` simpan 3 key lalu update kedua flow.
- [ ] **Step 4: Run** → PASS.
- [ ] **Step 5: Commit** `git commit -m "feat(settings): reminder enabled + hour/minute prefs"`

### Task 4: HomeLogic next session + running session programId

**Files:**
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/domain/RunningSession.kt` (constructor `programId: String? = null`)
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/session/SessionController.kt` (`start(name, entries, programId: String? = null)`)
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/session/SessionScreen.kt` (`programId = finishedSession.programId`)
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/programs/ProgramsTab.kt` (pass `programId = program.id`)
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/home/HomeTab.kt` (pass `programId` di `startFirstSession`/`startWorkoutRecord`)
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/home/HomeLogic.kt`
- Test: `shared/src/commonTest/kotlin/id/padel/shared/ui/screens/home/HomeLogicNextSessionTest.kt`

**Interfaces:**
- Produces:
```kotlin
data class NextSession(val dayNumber: Int, val sessionIndex: Int, val programId: String)
object HomeLogic {
    fun nextSession(program: PadelProgram, records: List<WorkoutRecord>): NextSession
}
```
`dayNumber = n + 1` (n = jumlah sesi selesai untuk program ini; 0 → "Mulai", n>0 → "Lanjut hari ke-(n+1)"). `sessionIndex = n % program.sessions.size`.
Match record: `record.programId == program.id` OR (`record.programId == null` && `record.name` endsWith `" — " + sessionNameId` atau `" — " + sessionNameEn`).
- [ ] **Step 1: Failing test** `HomeLogicNextSessionTest`: program dari `padelPrograms().first()`; (a) records kosong → `dayNumber=1, sessionIndex=0`; (b) satu record dengan `programId == id` → `dayNumber=2, sessionIndex=1` (untuk program 2 sesi); (c) dua record → `dayNumber=3, sessionIndex=0` (wrap); (d) record program lain tidak dihitung; (e) record `programId=null` bernama `"${program.nameEn} — ${sessions[0].nameEn}"` dihitung → `dayNumber=2`.
- [ ] **Step 2: Run** → FAIL unresolved `nextSession`.
- [ ] **Step 3: Implement** `RunningSession` field + `SessionController.start(..., programId)` + `SessionScreen` mencatat `finishedSession.programId` + `HomeLogic.nextSession`. `ProgramsTab` pass `programId = program.id`.
- [ ] **Step 4: Run** full `:shared:jvmTest` → PASS.
- [ ] **Step 5: Commit** `git commit -m "feat(programs): track programId on sessions + nextSession day-N logic"`

### Task 5: DailyReminder expect/actual

**Files:**
- Create: `shared/src/commonMain/kotlin/id/padel/shared/ui/platform/DailyReminder.kt`
- Create: `shared/src/androidMain/kotlin/id/padel/shared/ui/platform/DailyReminder.android.kt`
- Create: `shared/src/iosMain/kotlin/id/padel/shared/ui/platform/DailyReminder.ios.kt`
- Create: `shared/src/jvmMain/kotlin/id/padel/shared/ui/platform/DailyReminder.jvm.kt`
- Modify: `androidApp/src/main/AndroidManifest.xml` (permission `POST_NOTIFICATIONS` + receiver)
- Modify: `androidApp/src/main/kotlin/id/padel/android/MainActivity.kt` (minta izin bila toggle ON via callback)
- Modify: `androidApp/src/main/kotlin/id/padel/android/PadelApplication.kt` (init context)

**Interfaces:**
```kotlin
expect object DailyReminder {
    fun schedule(hour: Int, minute: Int)
    fun cancel()
    /** Minta izin notifikasi (Android 13+ / iOS). true bila boleh menjadwalkan. */
    fun requestPermission(onResult: (Boolean) -> Unit)
}
```
- Android: `initReminder(context: Context)` di `PadelApplication.onCreate` (pakai `applicationContext`). `schedule`: `AlarmManager.setInexactRepeating(RTC_WAKEUP, triggerAtMillis, 24h, PendingIntent.getBroadcast(..., FLAG_UPDATE_CURRENT or FLAG_IMMUTABLE))` target `ReminderReceiver` (BroadcastReceiver di file yang sama; `intent.putExtra("hour", h)`, `minute`); receiver membangun `NotificationChannel("padel_reminder", "Pengingat harian", IMPORTANCE_DEFAULT)` dan `Notification.Builder(context, "padel_reminder").setContentTitle(Strings.reminderNotifTitle).setContentText(Strings.reminderNotifBody).setSmallIcon(android.R.drawable.ic_menu_agenda).setContentIntent(PendingIntent ke MainActivity)`; `cancel` = `alarmManager.cancel(pendingIntent)`. `requestPermission`: jika SDK < 33 atau sudah punya izin → `onResult(true)`; selain itu `MainActivity` tetap jalan → `onResult(true)` sementara (permission UI E2E manual) — tidak perlu dependency baru.
- iOS: `UNUserNotificationCenter.currentNotificationCenter()`; `requestPermission`: `requestAuthorizationWithOptions((UNAuthorizationOptionAlert or UNAuthorizationOptionSound).toULong()) { granted, _ -> onResult(granted) }`; `schedule`: `UNMutableNotificationContent` (title/body dari `Strings.reminderNotifTitle/Body`), `UNCalendarNotificationTrigger(NSDateComponents().apply { hour = h; minute = m }, repeats = true)`, id `"padel_daily_reminder"`, `removePendingNotificationRequestsWithIdentifiers` dulu.
- JVM: semua no-op, `requestPermission` → `onResult(false)`.
- iOS: `UNUserNotificationCenter.currentNotificationCenter()`, `requestAuthorizationWithOptions(UNAuthorizationOptionAlert or UNAuthorizationOptionSound)`; `UNMutableNotificationContent` + `UNCalendarNotificationTrigger(dateMatchingComponents = NSDateComponents().apply { hour = ...; minute = ... }, repeats = true)` id "padel_daily_reminder"; `cancel` = `removePendingNotificationRequestsWithIdentifiers(listOf("padel_daily_reminder"))`.
- JVM: no-op (`isAvailable() = false`).
- [ ] **Step 1**: tulis expect + semua actual + manifest (`<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />`, `<receiver android:name="id.padel.shared.ui.platform.ReminderReceiver" android:exported="false" />`).
- [ ] **Step 2**: compile `:shared:compileKotlinIosSimulatorArm64 :androidApp:assembleDebug` → BUILD SUCCESSFUL.
- [ ] **Step 3: Commit** `git commit -m "feat(reminder): expect/actual DailyReminder (Android alarm, iOS notification, jvm noop)"`

### Task 6: Settings UI reminder section

**Files:**
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/settings/SettingsScreen.kt`
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/strings/Strings.kt`

**Strings** (ID/EN): `reminderSection` ("Daily reminder"/"Pengingat harian"), `reminderEnable` ("Remind me every day"/"Ingatkan saya setiap hari"), `reminderTimeLabel` ("Time"/"Jam"), `reminderNotifTitle` ("Time to train"/"Waktunya latihan"), `reminderNotifBody` ("Your padel workout is ready — 4 minutes."/"Latihan padelmu siap — 4 menit."), `reminderAt(h: Int, m: Int)` ("At %02d:%02d"/"Pukul %02d:%02d").
- [ ] **Step 1**: UI: `SectionHeader(Strings.reminderSection)`; `CourtCard` berisi Row Switch (M3 `Switch`) + Text; bila ON: row jam (`Strings.reminderAt(hour, minute)`) + tombol "Ubah" (TextButton) yang membuka `AlertDialog` dengan dua `SegmentedButton` jam (0..23, tampil 2 kolom `LazyRow`? gunakan `Row` + tombol `−`/`+` untuk jam & menit, tombol "OK"). Saat toggle ON: `DailyReminder.requestPermission { granted -> if (granted) { settings.setReminder(true, h, m); DailyReminder.schedule(h, m) } }`; OFF: `settings.setReminder(false, h, m); DailyReminder.cancel()`. Di `AppRoot` (setelah onboarded) `LaunchedEffect(enabled, hour, minute)` → bila enabled `DailyReminder.schedule(hour, minute)` agar alarm terpasang ulang setelah restart.
- [ ] **Step 2**: compile `:shared:compileKotlinIosSimulatorArm64 :androidApp:assembleDebug` → SUCCESS.
- [ ] **Step 3: Commit** `git commit -m "feat(settings): daily reminder toggle + time picker"`

### Task 7: Streak + tip + "Lanjut hari ke-N" UI (Beranda & Progres)

**Files:**
- Create: `shared/src/commonMain/kotlin/id/padel/shared/ui/components/HabitComponents.kt` (StreakCard, TipCard, StreakHeatmap)
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/home/HomeTab.kt`
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/screens/progress/ProgressTab.kt`
- Modify: `shared/src/commonMain/kotlin/id/padel/shared/ui/strings/Strings.kt`

**Strings**: `streakDays(n)` ("%d-day streak"/"%d hari berturut-turut"), `streakStart` ("Start today"/"Mulai hari ini"), `streakNoHistory` ("Train today to start a streak"/"Latihan hari ini untuk mulai streak"), `tipToday` ("TODAY'S TIP"/"TIP HARI INI"), `continueDay(n)` ("Continue day %d"/"Lanjut hari ke-%d"), `streakHeatTitle` ("Last 30 days"/"30 hari terakhir"), `streakLongest(n)` ("Longest: %d days"/"Terpanjang: %d hari").
- [ ] **Step 1**: Beranda: setelah header, `StreakCard(StreakLogic.summarize(records.map { it.date }, todayIso()))`; `TipCard(tip = DailyTips.tipFor(todayIso()))` memilih `id`/`en` dari `Strings.language`. `TodayCard` menerima `next: NextSession`; label: bila `next.dayNumber == 1` → `"▶ " + Strings.startNow`; else `"▶ " + Strings.continueDay(next.dayNumber)`; `onStart` memanggil `startProgramSession(recommended, next.sessionIndex)` (ganti `startFirstSession`).
- [ ] **Step 2**: Progres: item "streak" sebelum "Latihan Saya": `StreakHeatmap(summary)` (6 baris × 5 kolom kotak 12dp; trained → BallLime, kosong → surfaceVariant; text `streakLongest`).
- [ ] **Step 3**: compile + jvmTest → PASS.
- [ ] **Step 4**: Commit `git commit -m "feat(habit): streak card/heatmap, daily tip, continue day-N on home"`

### Task 8: Verifikasi akhir

- [ ] `:shared:jvmTest --rerun-tasks` → semua lulus (≥ 98 + baru).
- [ ] `:androidApp:assembleDebug :shared:compileKotlinIosSimulatorArm64` → BUILD SUCCESSFUL.
- [ ] E2E emulator-5554: streak card tampil, tip tampil, buka Pengaturan → toggle pengingat (jam default 16.30) → ubah jam → kembali; Progres menampilkan heatmap; Beranda setelah 1 sesi program selesai menampilkan "Lanjut hari ke-2".
- [ ] Commit / push (langkah rilis terpisah, tidak otomatis).
