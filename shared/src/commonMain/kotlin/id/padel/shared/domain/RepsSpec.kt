package id.padel.shared.domain

/**
 * Terjemahan awam untuk `repsOrSeconds` yang bebas format:
 * "8" → 8 kali; "10/sisi" → 10 kali per sisi; "20 detik" → 20 detik;
 * "20 langkah" → 20 langkah (diperlakukan hitungan); "30 m/sisi" → 30 m/sisi.
 * [format] menulis ulang dalam format kanonis berdasarkan bahasa UI,
 * sehingga string lama tetap bisa dibaca & diedit lewat stepper.
 */
data class RepsSpec(
    val amount: Int,
    val timed: Boolean,
    val perSide: Boolean,
    /** Label satuan bebas ("langkah", "m") bila bukan kali/detik. */
    val unitLabel: String? = null,
)

object RepsSpecCodec {

    fun parse(raw: String): RepsSpec {
        val perSide = raw.contains("/sisi", ignoreCase = true) ||
            raw.contains("/side", ignoreCase = true)
        val timed = raw.contains("detik", ignoreCase = true) ||
            raw.contains("sec", ignoreCase = true) ||
            raw.contains("second", ignoreCase = true)
        val amount = Regex("""\d+""").find(raw)?.value?.toIntOrNull() ?: 0
        val hasNumber = amount > 0
        val unitLabel = when {
            !hasNumber -> null
            timed -> null
            raw.contains("langkah", ignoreCase = true) ||
                raw.contains("step", ignoreCase = true) -> "langkah"
            raw.contains(" m", ignoreCase = true) || raw.contains("m/") -> "m"
            else -> null
        }
        return RepsSpec(amount, timed = timed && unitLabel == null, perSide = perSide, unitLabel = unitLabel)
    }

    fun format(spec: RepsSpec, indonesian: Boolean): String = buildString {
        append(spec.amount)
        append(" ")
        val unit = when {
            spec.timed -> if (indonesian) "detik" else "sec"
            spec.unitLabel != null -> spec.unitLabel
            else -> null
        }
        if (unit != null) append("$unit ")
        if (spec.perSide) append(if (indonesian) "/sisi" else "/side")
    }.trim()

    /** Satuan awam untuk ringkasan, mengikuti bahasa UI. */
    fun unitLabel(spec: RepsSpec, indonesian: Boolean): String = when {
        spec.timed -> if (indonesian) "detik" else "seconds"
        spec.unitLabel != null -> spec.unitLabel
        else -> if (indonesian) "kali" else "reps"
    }
}
