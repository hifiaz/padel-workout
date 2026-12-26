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

    val language: StateFlow<AppLanguage> = languageFlow
    val level: StateFlow<PlayerLevel> = levelFlow

    fun setLanguage(language: AppLanguage) {
        repo.setSetting(KEY_LANGUAGE, language.code)
        languageFlow.value = language
    }

    fun setLevel(level: PlayerLevel) {
        repo.setSetting(KEY_LEVEL, level.id)
        levelFlow.value = level
    }

    companion object {
        const val KEY_LANGUAGE = "language"
        const val KEY_LEVEL = "level"
    }
}
