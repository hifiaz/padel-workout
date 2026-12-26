package id.padel.shared.ui.builder

import id.padel.shared.domain.WorkoutEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/**
 * Mode "pilih latihan dari Pustaka" untuk Builder: saat aktif, tap kartu
 * di Pustaka menambahkan latihan ke draft (bukan membuka detail).
 * Dipicu oleh tombol "＋ Tambah dari Pustaka" di Builder.
 */
object BuilderPicker {
    private val _active = MutableStateFlow(false)
    val active: StateFlow<Boolean> = _active

    fun start() { _active.value = true }
    fun stop() { _active.value = false }

    /** Entry default untuk latihan yang baru dipilih dari pustaka. */
    fun defaultEntry(exerciseId: String): WorkoutEntry = WorkoutEntry(
        exerciseId = exerciseId,
        sets = 3,
        repsOrSeconds = "10",
        restSeconds = 60,
    )

    fun add(exerciseId: String) {
        BuilderDraft.addOrUpdate(defaultEntry(exerciseId))
    }
}
