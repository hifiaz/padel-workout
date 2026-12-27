package id.padel.shared.data

import kotlinx.datetime.LocalDate

/** Satu tips harian dwibahasa. */
data class DailyTip(val en: String, val id: String)

/** 30 tips padel pendek yang berputar tiap hari (stabil per tanggal). */
object DailyTips {
    val all: List<DailyTip> = listOf(
        DailyTip("Warm up 5 minutes before stepping onto the court.", "Pemanasan 5 menit sebelum masuk lapangan."),
        DailyTip("Drink water before you feel thirsty.", "Minum air sebelum haus."),
        DailyTip("Split step as your opponent hits — not after.", "Lakukan split step saat lawan memukul — bukan sesudahnya."),
        DailyTip("Watch the ball, not your opponent's racket.", "Pantau bolanya, bukan raket lawan."),
        DailyTip("Keep your grip pressure light (3/10) until impact.", "Tekan grip dengan ringan (3/10) sampai bola mengenai."),
        DailyTip("Recover to the middle after every shot.", "Kembali ke tengah setelah setiap pukulan."),
        DailyTip("Finish your serve motion toward the target.", "Arahkan gerakan akhir servis ke sasaran."),
        DailyTip("Bend your knees, not your back, to reach low balls.", "Tekuk lutut, bukan punggung, untuk bola rendah."),
        DailyTip("Breathe out when you hit the ball.", "Buang napas saat memukul bola."),
        DailyTip("Move your feet before the shot, not during it.", "Gerakkan kaki sebelum pukulan, bukan saat memukul."),
        DailyTip("Stretch your wrists after the session.", "Lakukan peregangan pergelangan tangan setelah sesi."),
        DailyTip("Sleep is part of training — aim for 7+ hours.", "Tidur bagian dari latihan — usahakan 7+ jam."),
        DailyTip("Practice the bandeja with a slow, smooth swing.", "Latih bandeja dengan ayunan lambat dan mulus."),
        DailyTip("Call your shots early with your partner.", "Sebut pukulanmu lebih awal ke rekan."),
        DailyTip("Aim for depth, not power: deep balls win rallies.", "Bidik kedalaman, bukan tenaga: bola dalam memenangkan reli."),
        DailyTip("Rest 60 seconds between sets — do not rush.", "Istirahat 60 detik antar set — jangan terburu-buru."),
        DailyTip("Strengthen your core twice a week.", "Latih kekuatan inti dua kali seminggu."),
        DailyTip("Keep your head still at impact.", "Tahan kepalamu diam saat bola mengenai."),
        DailyTip("Play the ball in front of your body.", "Mainkan bola di depan badanmu."),
        DailyTip("Use the wall as a partner for 5 minutes.", "Gunakan dinding sebagai teman latihan 5 menit."),
        DailyTip("Warm up your shoulders with circles and bands.", "Panaskan bahu dengan putaran dan tali elastis."),
        DailyTip("One point at a time: reset your focus after mistakes.", "Satu poin setiap kali: kembalikan fokus setelah kesalahan."),
        DailyTip("Change shoes when the grip is worn out.", "Ganti sepatu bila solnya sudah aus."),
        DailyTip("Practice your smash with a soft toss first.", "Latih smash dengan lemparan pelan dulu."),
        DailyTip("Keep your non-hitting arm up for balance.", "Angkat lengan non-pukul untuk keseimbangan."),
        DailyTip("Eat a light snack 1–2 hours before playing.", "Makan camilan ringan 1–2 jam sebelum bermain."),
        DailyTip("Do a 2-minute cooldown and deep breaths after.", "Pendinginan 2 menit dan napas dalam setelah latihan."),
        DailyTip("Watch your partner's body language for positioning.", "Perhatikan bahasa tubuh rekan untuk penempatan."),
        DailyTip("Log today's session — consistency beats intensity.", "Catat sesi hari ini — konsistensi lebih penting dari intensitas."),
        DailyTip("Take a day off when you are sore; recovery is progress.", "Ambil hari istirahat saat pegal; pemulihan adalah kemajuan."),
    )

    fun tipFor(dateIso: String): DailyTip {
        val epochDays = runCatching { LocalDate.parse(dateIso).toEpochDays() }.getOrDefault(0L)
        val idx = (((epochDays % all.size) + all.size) % all.size).toInt()
        return all[idx]
    }
}
