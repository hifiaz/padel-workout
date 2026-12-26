package id.padel.shared.ui.builder

import id.padel.shared.domain.WorkoutEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/** Draft latihan kustom antar-screen (belum tersimpan di DB). */
data class BuilderDraftState(
    val name: String = "",
    val entries: List<WorkoutEntry> = emptyList(),
)

/**
 * Singleton draft builder: "Tambah ke Workout" dari library/detail/program
 * mengisi draft ini; WorkoutBuilderScreen membaca & menyimpannya ke repo.
 */
object BuilderDraft {
    private val _state = MutableStateFlow(BuilderDraftState())
    val state: StateFlow<BuilderDraftState> = _state

    fun setName(name: String) = _state.update { it.copy(name = name) }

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

    fun clear() = _state.update { BuilderDraftState() }
}
