package id.padel.shared.data

/**
 * Ubah id katalog "box-jump" / "rkc-plank" menjadi nama tampilan "Box Jump" / "RKC Plank"
 * agar semua UI menunjukkan nama latihan, bukan slug mentah.
 */
object ExerciseNames {

    /** Akronim yang tidak boleh dijadikan huruf kapital biasa. */
    private val acronyms = setOf("rkc", "db", "kb")

    fun displayName(exerciseId: String): String =
        exerciseId.split('-').joinToString(" ") { part ->
            when {
                part.isBlank() -> part
                acronyms.contains(part.lowercase()) -> part.uppercase()
                else -> part.replaceFirstChar { it.uppercaseChar() }
            }
        }
}
