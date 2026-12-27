package id.padel.shared.data.repo

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Bahasa UI yang didukung. */
enum class AppLanguage(val code: String) {
    INDONESIAN("id"),
    ENGLISH("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: INDONESIAN
    }
}

/** Level pemain untuk rekomendasi program. */
enum class PlayerLevel(val id: String) {
    BEGINNER("Pemula"),
    INTERMEDIATE("Menengah"),
    ADVANCED("Lanjut");

    companion object {
        fun fromId(id: String?): PlayerLevel = entries.firstOrNull { it.id == id } ?: BEGINNER
    }
}

/**
 * Wrapper settings (bahasa, level) di atas tabel settings.
 * StateFlow agar UI langsung reaktif; nilai awal dibaca dari DB.
 */
class SettingsRepository(private val repo: WorkoutRepository) {

    private val languageFlow = MutableStateFlow(AppLanguage.fromCode(repo.getSetting(KEY_LANGUAGE)))
    private val levelFlow = MutableStateFlow(PlayerLevel.fromId(repo.getSetting(KEY_LEVEL)))
    private val onboardedFlow = MutableStateFlow(repo.getSetting(KEY_ONBOARDED) == "1")
    private val reminderEnabledFlow = MutableStateFlow(repo.getSetting(KEY_REMINDER_ENABLED) == "1")
    private val reminderHourMinuteFlow = MutableStateFlow(initialReminderTime())

    val language: StateFlow<AppLanguage> = languageFlow
    val level: StateFlow<PlayerLevel> = levelFlow

    /** Pengingat harian lokal: aktif/tidak & jam (default 16:30). */
    val reminderEnabled: StateFlow<Boolean> = reminderEnabledFlow
    val reminderHourMinute: StateFlow<Pair<Int, Int>> = reminderHourMinuteFlow

    /** true setelah user menyelesaikan (atau melewati) onboarding. */
    val onboarded: StateFlow<Boolean> = onboardedFlow

    fun setOnboarded() {
        repo.setSetting(KEY_ONBOARDED, "1")
        onboardedFlow.value = true
    }

    fun setLanguage(language: AppLanguage) {
        repo.setSetting(KEY_LANGUAGE, language.code)
        languageFlow.value = language
    }

    fun setLevel(level: PlayerLevel) {
        repo.setSetting(KEY_LEVEL, level.id)
        levelFlow.value = level
    }

    fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        val h = hour.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)
        repo.setSetting(KEY_REMINDER_ENABLED, if (enabled) "1" else "0")
        repo.setSetting(KEY_REMINDER_HOUR, h.toString())
        repo.setSetting(KEY_REMINDER_MINUTE, m.toString())
        reminderEnabledFlow.value = enabled
        reminderHourMinuteFlow.value = h to m
    }

    private fun initialReminderTime(): Pair<Int, Int> {
        val hour = repo.getSetting(KEY_REMINDER_HOUR)?.toIntOrNull()?.coerceIn(0, 23) ?: 16
        val minute = repo.getSetting(KEY_REMINDER_MINUTE)?.toIntOrNull()?.coerceIn(0, 59) ?: 30
        return hour to minute
    }

    companion object {
        const val KEY_LANGUAGE = "language"
        const val KEY_LEVEL = "level"
        const val KEY_ONBOARDED = "onboarded"
        const val KEY_REMINDER_ENABLED = "reminder_enabled"
        const val KEY_REMINDER_HOUR = "reminder_hour"
        const val KEY_REMINDER_MINUTE = "reminder_minute"
    }
}
