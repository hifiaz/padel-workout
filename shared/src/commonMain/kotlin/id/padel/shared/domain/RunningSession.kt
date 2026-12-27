package id.padel.shared.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Sesi latihan berjalan: latihan ditampilkan SATU per SATU.
 * User menekan "Selesai" (atau "Lewati") untuk lanjut ke latihan berikutnya;
 * setelah latihan terakhir sesi ditandai selesai dan bisa dicatat ke Progres.
 *
 * State dapat diobservasi (StateFlow) agar UI langsung ikut berubah.
 */
class RunningSession(
    val name: String,
    val entries: List<WorkoutEntry>,
    val programId: String? = null,
) {
    private val _index = MutableStateFlow(0)
    private val _completed = MutableStateFlow(0)
    private val _seconds = MutableStateFlow(0L)
    private val _finished = MutableStateFlow(false)

    val index: Int get() = _index.value
    val completedCount: Int get() = _completed.value
    val total: Int get() = entries.size
    val totalSeconds: Long get() = _seconds.value
    val isFinished: Boolean get() = _finished.value

    val current: WorkoutEntry? get() = entries.getOrNull(index)
    val currentExerciseId: String? get() = current?.exerciseId

    /** Index teramati (untuk Compose collectAsState). */
    val indexFlow: StateFlow<Int> = _index.asStateFlow()

    /** Status selesai teramati (untuk Compose collectAsState). */
    val finishedFlow: StateFlow<Boolean> = _finished.asStateFlow()

    fun completeCurrent() = advance()
    fun skipCurrent() = advance()

    private fun advance() {
        if (_finished.value) return
        val e = current ?: return
        _seconds.value += estimateSeconds(e)
        _completed.value += 1
        val next = _index.value + 1
        if (next >= entries.size) {
            _finished.value = true
            _index.value = entries.size
        } else {
            _index.value = next
        }
    }

    private fun estimateSeconds(e: WorkoutEntry): Long {
        val spec = RepsSpecCodec.parse(e.repsOrSeconds)
        // latihan berbasis waktu: durasi = jumlah detik; berbasis rep: ±3 dtk/rep
        val perSet = (if (spec.timed) spec.amount.toLong() else spec.amount * 3L).coerceAtLeast(10L)
        val work = perSet * e.sets
        val rest = e.restSeconds.toLong() * (e.sets - 1).coerceAtLeast(0)
        return work + rest
    }
}
