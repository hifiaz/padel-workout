package id.padel.shared.ui.strings

import id.padel.shared.data.repo.AppLanguage

/**
 * String UI ID/EN. Default Indonesia; [language] di-set dari SettingsRepository
 * saat aplikasi start dan di-update saat user ganti bahasa.
 */
object Strings {
    var language: AppLanguage = AppLanguage.INDONESIAN

    private fun id(en: String, idn: String): String =
        if (language == AppLanguage.INDONESIAN) idn else en

    // Tab
    val tabHome: String get() = id("Home", "Beranda")
    val tabLibrary: String get() = id("Library", "Pustaka")
    val tabPrograms: String get() = id("Programs", "Program")
    val tabProgress: String get() = id("Progress", "Progres")

    // Home
    val appName: String get() = id("Padel Workout", "Padel Workout")
    val greetingMorning: String get() = id("Good morning", "Selamat pagi")
    val greetingAfternoon: String get() = id("Good afternoon", "Selamat siang")
    val greetingEvening: String get() = id("Good evening", "Selamat malam")
    val recommendedProgram: String get() = id("Recommended for you", "Rekomendasi untukmu")
    val yourLevel: String get() = id("Your level", "Level kamu")
    val levelBeginner: String get() = id("Beginner", "Pemula")
    val levelIntermediate: String get() = id("Intermediate", "Menengah")
    val levelAdvanced: String get() = id("Advanced", "Lanjut")
    val chooseLevel: String get() = id("Choose level", "Pilih level")
    val workoutsDone: String get() = id("Workouts done", "Latihan selesai")
    val totalMinutes: String get() = id("Total minutes", "Total menit")
    val favorites: String get() = id("Favorites", "Favorit")
    val startNow: String get() = id("Start now", "Mulai sekarang")
    val viewAll: String get() = id("View all", "Lihat semua")

    // Library
    val searchHint: String get() = id("Search exercise...", "Cari latihan...")
    val allCategories: String get() = id("All", "Semua")
    val noResults: String get() = id("No exercises found", "Tidak ada latihan")
    val category: String get() = id("Category", "Kategori")
    val muscles: String get() = id("Muscles", "Otot")
    val equipment: String get() = id("Equipment", "Peralatan")
    val mistakes: String get() = id("Common mistakes", "Kesalahan umum")
    val startExercise: String get() = id("Start", "Mulai")
    val addFavorite: String get() = id("Add to favorites", "Tambah favorit")
    val removeFavorite: String get() = id("Remove from favorites", "Hapus favorit")
    val viewOnWeb: String get() = id("View on web", "Lihat di web")

    // Player
    val playerTitle: String get() = id("3D Preview", "Pratinjau 3D")
    val playerWatch: String get() = id("Watch 3D", "Tonton 3D")
    val playerTapToWatch: String get() = id("Tap to watch 3D", "Ketuk untuk 3D")
    val player3dUnavailable: String get() = id(
        "3D preview needs Android 12 or newer. Use View on web to watch it.",
        "Pratinjau 3D butuh Android 12 ke atas. Pakai Lihat di web untuk menontonnya.",
    )

    // Onboarding
    val onb1Title: String get() = id("600+ exercises in 3D", "600+ latihan dalam 3D")
    val onb1Body: String get() = id(
        "Watch correct padel-specific movement from every angle — rotate, slow it down, replay until it clicks.",
        "Lihat gerakan khusus padel dari segala sudut — putar, perlambat, tonton berulang sampai paham.",
    )
    val onb2Title: String get() = id("Programs built for padel", "Program khusus padel")
    val onb2Body: String get() = id(
        "Strength, rotation and injury-prevention sessions designed for what the court demands.",
        "Sesi kekuatan, rotasi, dan pencegahan cedera yang dirancang untuk kebutuhan di lapangan.",
    )
    val onb3Title: String get() = id("Track your progress", "Lacak progresmu")
    val onb3Body: String get() = id(
        "Save custom workouts and watch your total minutes grow week after week.",
        "Simpan latihan buatanmu dan lihat total menitmu tumbuh dari minggu ke minggu.",
    )
    val onbNext: String get() = id("Next", "Lanjut")
    val onbDone: String get() = id("Start training", "Mulai latihan")
    val onbSkip: String get() = id("Skip", "Lewati")
    val playerSpeed: String get() = id("Speed", "Kecepatan")
    val playerPlay: String get() = id("Play", "Putar")
    val playerPause: String get() = id("Pause", "Jeda")
    val playerModelMale: String get() = id("Male", "Pria")
    val playerModelFemale: String get() = id("Female", "Wanita")
    val showMistake: String get() = id("Show mistake", "Tunjukkan kesalahan")
    val correctForm: String get() = id("Correct form", "Form yang benar")

    // Programs
    val programsTitle: String get() = id("Padel Programs", "Program Padel")
    val programsFilterAll: String get() = id("All", "Semua")
    val sessions: String get() = id("sessions", "sesi")
    val exercises: String get() = id("exercises", "latihan")
    val startSession: String get() = id("Start session", "Mulai sesi")
    val programDescLowerBody: String
        get() = id("Power and lateral speed for explosive court movement", "Daya dan kecepatan lateral untuk gerakan eksplosif di lapangan")
    val programDescCore: String
        get() = id("Rotational strength and stability for smashes and bandejas", "Kekuatan rotasi dan stabilitas untuk smash dan bandeja")
    val programDescShoulder: String
        get() = id("Shoulder health and injury prevention for overhead shots", "Kesehatan bahu dan pencegahan cedera untuk pukulan overhead")
    val programDescFullBody: String
        get() = id("Complete strength base for padel players", "Fondasi kekuatan lengkap untuk pemain padel")
    val programDescWarmup: String
        get() = id("Mobility and warm-up routine before playing", "Rutinitas mobilitas dan pemanasan sebelum bermain")

    // Builder
    val builderTitle: String get() = id("Custom Workout", "Latihan Kustom")
    val builderName: String get() = id("Workout name", "Nama latihan")
    val builderAdd: String get() = id("Add exercise", "Tambah latihan")
    val builderEmpty: String get() = id("No exercises yet. Add from the library.", "Belum ada latihan. Tambahkan dari pustaka.")
    val builderSave: String get() = id("Save workout", "Simpan latihan")
    val builderSets: String get() = id("Sets", "Set")
    val builderReps: String get() = id("Reps / seconds", "Reps / detik")
    val builderRest: String get() = id("Rest (sec)", "Istirahat (detik)")
    val builderRemove: String get() = id("Remove", "Hapus")
    val builderSaved: String get() = id("Workout saved", "Latihan tersimpan")
    val builderDate: String get() = id("Date (YYYY-MM-DD)", "Tanggal (YYYY-MM-DD)")
    val builderDefaultName: String get() = id("My workout", "Latihanku")

    // Builder — bahasa awam
    val builderSetsQuestion: String get() = id("How many sets?", "Berapa set?")
    val builderSetsHint: String get() = id(
        "One set = one round. 3 sets = do the exercise 3 times.",
        "Satu set = satu putaran. 3 set artinya kerjakan latihannya 3 kali.",
    )
    val builderCountQuestion: String get() = id("How many times?", "Berapa kali?")
    val builderTimeQuestion: String get() = id("How many seconds?", "Berapa detik?")
    val builderCountUnit: String get() = id("reps", "kali")
    val builderTimeUnit: String get() = id("seconds", "detik")
    val builderModeCount: String get() = id("Count", "Hitungan")
    val builderModeTimed: String get() = id("Timed", "Waktu")
    val builderPerSide: String get() = id("Per side", "Per sisi")
    val builderRestQuestion: String get() = id("Rest between sets", "Istirahat antar set")
    val builderRestHint: String get() = id(
        "Rest time between sets, in seconds.",
        "Waktu jeda antar set, dalam detik.",
    )
    /** Ringkasan awam satu entry, mis. "3 set × 10 kali · istirahat 60 dtk". */
    fun builderSummary(sets: Int, amount: Int, timed: Boolean, rest: Int): String =
        if (language == AppLanguage.INDONESIAN)
            "$sets set × $amount ${if (timed) builderTimeUnit else builderCountUnit} · istirahat $rest dtk"
        else
            "$sets sets × $amount ${if (timed) builderTimeUnit else builderCountUnit} · rest $rest sec"
    val builderHelp: String get() = id(
        "Set = how many rounds. Reps = how many times per round. Rest = pause between rounds.",
        "Set = jumlah putaran. Kali/detik = berapa gerakan per putaran. Istirahat = jeda antar putaran.",
    )

    // Player sheet
    val playerControls: String get() = id("Controls", "Kontrol")
    val playerHideControls: String get() = id("Hide", "Sembunyikan")

    // Bahasa
    val languageId: String get() = "Indonesia"
    val languageEn: String get() = "English"

    // Progress
    val progressTitle: String get() = id("Your Progress", "Progres Kamu")
    val progressEmpty: String get() = id("No workouts yet. Finish your first session!", "Belum ada latihan. Selesaikan sesi pertamamu!")
    val progressHistoryTitle: String get() = id("History", "Riwayat")
    val progressThisWeek: String get() = id("This week", "Minggu ini")
    val progressHistory: String get() = id("History", "Riwayat")
    val progressMinutes: String get() = id("min", "mnt")
    val progressDelete: String get() = id("Delete", "Hapus")
    val progressWorkouts: String get() = id("workouts", "latihan")
    val exercisesCount: String get() = id("exercises", "latihan")

    // Finish
    val finishTitle: String get() = id("Session complete!", "Sesi selesai!")
    val finishDuration: String get() = id("Duration", "Durasi")
    val finishSave: String get() = id("Save session", "Simpan sesi")
    val finishDiscard: String get() = id("Discard", "Buang")

    // Misc
    val back: String get() = id("Back", "Kembali")
    val languageSetting: String get() = id("Language", "Bahasa")
    val cancel: String get() = id("Cancel", "Batal")
    val ok: String get() = id("OK", "OK")

    // Builder — sambungan alur (tambah dari pustaka, tersimpan, mulai)
    val builderAddFromLibrary: String get() = id("＋  Add from Library", "＋  Tambah dari Pustaka")
    val builderAddFromLibraryHint: String get() = id(
        "Pick exercises to add to this workout. Every exercise has a 3D preview.",
        "Pilih latihan untuk ditambahkan ke latihan ini. Setiap latihan punya pratinjau 3D.",
    )
    val builderPickMode: String get() = id("Add to workout", "Tambah ke latihan")
    val builderPickDone: String get() = id("Done", "Selesai")
    val builderSavedTitle: String get() = id("Saved workouts", "Latihan tersimpan")
    val builderSavedEmpty: String get() = id(
        "Nothing saved yet. Build a workout above and hit Save.",
        "Belum ada yang tersimpan. Susun latihan di atas lalu tekan Simpan.",
    )
    val builderStart: String get() = id("▶  Start", "▶  Mulai")
    val builderEdit: String get() = id("Edit", "Ubah")
    val builderDelete: String get() = id("Delete", "Hapus")
    val builderMoveUp: String get() = id("Move up", "Naikkan")
    val builderMoveDown: String get() = id("Move down", "Turunkan")
    val builderAdded: String get() = id("Added to workout", "Ditambahkan ke latihan")
    val builderView: String get() = id("View", "Lihat")
    fun builderSummaryLine(exercises: Int, minutes: Long): String =
        if (language == AppLanguage.INDONESIAN) "$exercises latihan · ±$minutes mnt"
        else "$exercises exercises · ~$minutes min"
    val progressStart: String get() = id("▶  Start", "▶  Mulai")

    // Sesi berjalan
    val sessionExerciseOf: String get() = id("Exercise", "Latihan")
    val sessionFinish: String get() = id("✓  Done", "✓  Selesai")
    val sessionSkip: String get() = id("Skip", "Lewati")
    val sessionNext: String get() = id("Next", "Lanjut")
    val sessionQuit: String get() = id("Quit session", "Keluar sesi")
    val sessionComplete: String get() = id("Session complete", "Sesi selesai")
    val sessionCompleteBody: String get() = id(
        "Great work! Your session was saved to Progress.",
        "Kerja bagus! Sesi ini tersimpan di Progres.",
    )
    val sessionSets: String get() = id("sets", "set")
    val sessionRest: String get() = id("rest", "istirahat")
    val sessionDone: String get() = id("Close", "Tutup")
    fun sessionCounter(done: Int, total: Int): String = "$done / $total"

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

    // Pengingat harian & kebiasaan
    val reminderSection: String get() = id("Daily reminder", "Pengingat harian")
    val reminderEnable: String get() = id("Remind me every day", "Ingatkan saya setiap hari")
    val reminderTimeLabel: String get() = id("Time", "Jam")
    val reminderNotifTitle: String get() = id("Time to train", "Waktunya latihan")
    val reminderNotifBody: String get() = id("Your padel workout is ready — 4 minutes.", "Latihan padelmu siap — 4 menit.")
    private fun pad2(n: Int): String = if (n < 10) "0$n" else "$n"
    fun reminderAt(hour: Int, minute: Int): String =
        id("At " + pad2(hour) + ":" + pad2(minute), "Pukul " + pad2(hour) + ":" + pad2(minute))
    val settingsTimeChange: String get() = id("Change", "Ubah")
    val settingsHour: String get() = id("Hour", "Jam")
    val settingsMinute: String get() = id("Minute", "Menit")
    val settingsOk: String get() = id("OK", "OK")
    fun streakDays(n: Int): String = id("$n-day streak", "$n hari berturut-turut")
    val streakStart: String get() = id("Start today", "Mulai hari ini")
    val streakDayDone: String get() = id("Today's session is done — nice!", "Sesi hari ini sudah selesai — mantap!")
    val streakKeepGoing: String get() = id("Train today to keep it going.", "Latihan hari ini agar tetap berlanjut.")
    val streakNoHistory: String get() = id("Train today to start a streak", "Latihan hari ini untuk mulai streak")
    val tipToday: String get() = id("TODAY'S TIP", "TIP HARI INI")
    fun continueDay(n: Int): String = id("Continue day $n", "Lanjut hari ke-$n")
    val streakHeatTitle: String get() = id("Last 30 days", "30 hari terakhir")
    fun streakLongest(n: Int): String = id("Longest: $n days", "Terpanjang: $n hari")

    // Latihan Saya (Progres)
    val myWorkoutsTitle: String get() = id("My workouts", "Latihan Saya")
    val newWorkout: String get() = id("＋  New workout", "＋  Buat latihan baru")
    val builderEditorTitle: String get() = id("Edit workout", "Susun latihan")
    val addedToMyWorkouts: String get() = id("Added to My workouts · see Progress", "Ditambahkan ke Latihan Saya · lihat di Progres")
}
