package id.padel.shared.ui.builder

import id.padel.shared.domain.WorkoutEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/** Draft latihan kustom antar-screen (belum tersimpan di DB). */
data class BuilderDraftState(
    val name: String = "",
    val entries: List<WorkoutEntry> = emptyList(),
    /** Tanggal (YYYY-MM-DD) draft — ikut di-autosave. */
    val dateIso: String = "",
    /** Id workout yang sedang diedit di Builder; null = draft baru. */
    val editingId: Long? = null,
)

/**
 * Singleton draft builder: "Tambah ke Workout" dari library/detail/program
 * mengisi draft ini; WorkoutBuilderScreen membaca & menyimpannya ke repo.
 */
object BuilderDraft {
    private val _state = MutableStateFlow(BuilderDraftState())
    val state: StateFlow<BuilderDraftState> = _state

    fun setName(name: String) = _state.update { it.copy(name = name) }

    fun setDate(dateIso: String) = _state.update { it.copy(dateIso = dateIso) }

    /** Mulai mengedit workout tersimpan: isi draft dengan isinya, simpan id-nya. */
    fun edit(
        id: Long,
        name: String,
        dateIso: String,
        entries: List<WorkoutEntry>,
    ) = _state.update {
        BuilderDraftState(
            name = name,
            entries = entries,
            dateIso = dateIso,
            editingId = id,
        )
    }

    /** Hapus penanda editing; isi draft disisakan supaya bisa disimpan sebagai baru. */
    fun finishEdit() = _state.update { it.copy(editingId = null) }

    fun addOrUpdate(entry: WorkoutEntry) = _state.update { draft ->
        val existing = draft.entries.firstOrNull { it.exerciseId == entry.exerciseId }
        val next = if (existing == null) {
            draft.entries + entry
        } else {
            draft.entries.map { if (it.exerciseId == entry.exerciseId) entry else it }
        }
        draft.copy(entries = next)
    }

    fun remove(exerciseId: String) = _state.update { draft ->
        draft.copy(entries = draft.entries.filterNot { it.exerciseId == exerciseId })
    }

    /** Geser entry satu posisi ke atas (no-op bila sudah paling atas). */
    fun moveUp(exerciseId: String) = swap(exerciseId, -1)

    /** Geser entry satu posisi ke bawah (no-op bila sudah paling bawah). */
    fun moveDown(exerciseId: String) = swap(exerciseId, +1)

    private fun swap(exerciseId: String, delta: Int) = _state.update { draft ->
        val index = draft.entries.indexOfFirst { it.exerciseId == exerciseId }
        val target = index + delta
        if (index < 0 || target !in draft.entries.indices) {
            draft
        } else {
            val list = draft.entries.toMutableList()
            val item = list.removeAt(index)
            list.add(target, item)
            draft.copy(entries = list)
        }
    }

    fun clear() = _state.update { it.copy(name = "", entries = emptyList(), dateIso = "", editingId = null) }
}
