# Kebiasaan Harian: Streak, Pengingat, Lanjut Hari ke-N, Tips

Tanggal: 2026-12-27
Status: dipilih user (pendekatan A, semua lokal)

## Maksud & Kenapa

Pengguna membuka app hanya saat ingat. Agar dibuka tiap hari, kita tambah
loop kebiasaan yang murah dan bekerja offline: streak + kalender, pengingat
harian lokal, tombol "Lanjut hari ke-N" di Beranda, dan kartu tips harian.
Tidak ada server, akun, atau data keluar dari perangkat.

## Tujuan

1. **Streak & kalender** — streak dihitung dari `WorkoutRecord.date` (hari
   dengan ≥1 sesi). Kartu streak kecil di Beranda ("🔥 X hari berturut-turut")
   + kalender 30 hari di tab Progres di atas "Latihan Saya".
2. **Pengingat harian** — toggle + jam (default 16.30) di Pengaturan; notifikasi
   lokal harian di Android (AlarmManager + BroadcastReceiver) dan iOS
   (UNUserNotificationCenter). Izin diminta saat toggle dinyalakan.
3. **Lanjut hari ke-N** — tombol kartu "Latihan hari ini" di Beranda menjadi
   "Lanjut hari ke-N ▶" bila ada riwayat untuk program rekomendasi tersebut,
   dan "Mulai ▶" bila belum. `SessionController.start` menyimpan `programId`
   sehingga sesi tercatat terhubung ke programnya.
4. **Tips harian** — 30 teks statis bilingual di kartu kecil Beranda, dipilih
   dari tanggal (hari-ke-N mod 30).
5. **Friction** — "Mulai" langsung membuka sesi; onboarding dan izin tidak
   diminta di awal; app tetap 100% offline.

## Non-tujuan

- Tidak ada backend, akun, login, atau push notification.
- Tidak ada challenge 30 hari / badge (ditunda sampai streak terbukti).
- Tidak mengubah katalog, program, builder, atau player.

## Anti-tujuan

- Notifikasi yang memaksa (tanpa toggle) atau izin diminta di onboarding.
- Streak yang "dibeli" dengan paksa latihan saat sakit (streak tetap positif
  bila hari ini belum latihan dan kemarin ada latihan).

## Pendekatan

- **A. Semua lokal, satu rilis (DIPILIH)** — semua fitur di atas. Nol backend,
  offline, murah, testable.
- **B. Lokal + challenge 30 hari & badge** — ditunda; belum terbukti.
- **C. Backend akun + push** — butuh login/privasi/biaya, bertentangan dengan
  keputusan "tanpa login/backend".

## Desain

### Streak & kalender

- Logika murni `StreakLogic` (`domain/StreakLogic.kt`):
  - input `dates: List<String>` (YYYY-MM-DD, boleh duplikat & tak urut),
    `todayIso: String`, `days: Int = 30`
  - aturan: kumpulkan hari unik; streak saat ini = hitung mundur dari hari ini
    (atau kemarin bila hari ini belum ada latihan) selama tiap tanggal ada
    latihan; putus pada hari kosong pertama.
  - durasi terpanjang `longest`; `didToday: Boolean`; `heat: List<DayState>`
    panjang `days` (terakhir hari ini) dengan `trained: Boolean` dan `date`.
  - Hitung tanggal dengan kotlinx-datetime (`LocalDate.parse`), aman lintas platform.
- UI: `StreakCard` di Beranda dekat header; `StreakHeatmap` (grid 6×5 kotak,
  lime = latihan, abu = kosong) di Progres item sebelum "Latihan Saya".

### Pengingat harian

- Preferensi di `SettingsRepository`: `reminderEnabled: StateFlow<Boolean>`,
  `reminderHourMinute: StateFlow<Pair<Int, Int>>` (default 16:30), disimpan
  di tabel `settings` kunci `reminder_enabled`, `reminder_hour`, `reminder_minute`.
- `expect class DailyReminder(platformContext)`:
  `fun schedule(hour: Int, minute: Int)`, `fun cancel()`, `fun requestPermission()`
  (Android): `AlarmManager.setRepeating(RTC_WAKEUP)` → BroadcastReceiver
  `ReminderReceiver` yang membangun NotificationCompat channel "padel_reminder"
  "Pengingat harian" dengan teks "Waktunya latihan padel — 4 menit". Izin
  POST_NOTIFICATIONS (31+) diminta saat toggle ON. Manifest: `<receiver>` +
  `<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />`.
  (iOS): `UNUserNotificationCenter` `UNCalendarNotificationTrigger(hour:, minute:, repeats: true)`
  + `requestAuthorization(options: [.alert, .sound])` saat toggle ON.
- UI Pengaturan: seksi "Pengingat harian" — toggle + baris jam (`HH:mm`,
  tombol "Ubah" membuka dialog jam sederhana: 2 stepper/jam). Saat toggle ON
  panggil `requestPermission()` lalu `schedule(hour, minute)`; OFF → `cancel()`.

### Lanjut hari ke-N

- `SessionController.start(name, entries, programId: String? = null)` menyimpan
  `programId` di `RunningSession`; `SessionScreen` mencatat `programId` itu.
- `HomeLogic.nextSession(program, records)`: hitung berapa sesi selesai dengan
  `programId == program.id` (fallback: nama sesi cocok salah satu nama sesi
  program); `index = n mod program.sessions.size`; hasil
  `NextSession(dayNumber = n + 1, sessionIndex = index, session = program.sessions[index])`.
  Bila `n == 0` → tombol "Mulai ▶"; bila `n > 0` → "Lanjut hari ke-${n+1} ▶".
- Beranda: `TodayCard` terima `next: NextSession` dan menekan tombol memulai
  sesi yang sesuai (bukan selalu sesi pertama program).

### Tips harian

- `data/DailyTips.kt`: 30 pasang (en, id) konstanta, `fun tipFor(dateIso: String): DailyTip`
  (indeks = hari-since-epoch mod 30, diturunkan dari `LocalDate.toEpochDays()`).
- Kartu kecil `TipCard` di Beranda di bawah header: label "TIP HARI INI" +
  isi teks.

### Bilingual

Semua label lewat `Strings.id(en, idn)` (argumen 1 = English, 2 = Indonesian).
Tips punya bentuk `DailyTip(en, id)` dan UI memilih sesuai `Strings.language`.

## Constraints

- KMP `commonMain` untuk logika murni; Android/iOS actual untuk reminder.
- jvmTest/iosTest tetap jalan (jvm actual reminder = no-op).
- Tanpa dependency baru selain yang sudah ada (kotlinx-datetime).
- Test TDD: `StreakLogicTest`, `HomeLogicNextSessionTest`, `DailyTipsTest`,
  `ReminderPrefsTest` (SettingsRepository) di commonTest/jvmTest.
