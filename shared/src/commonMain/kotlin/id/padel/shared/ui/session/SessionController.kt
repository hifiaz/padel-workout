package id.padel.shared.ui.session

import id.padel.shared.domain.RunningSession
import id.padel.shared.domain.WorkoutEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Controller global sesi berjalan (dibagi Program & Builder).
 * Layar sesi dirender AppRoot di atas Scaffold selagi ada sesi aktif.
 */
object SessionController {
    private val _current = MutableStateFlow<RunningSession?>(null)
    val current: StateFlow<RunningSession?> = _current.asStateFlow()

    /** true durante sesi berjalan (ada sesi & belum ditutup). */
    val activeFlow: StateFlow<RunningSession?> get() = current

    fun isActive(): Boolean = _current.value != null

    /** Mulai sesi baru dari daftar entry (Program / workout tersimpan). */
    fun start(name: String, entries: List<WorkoutEntry>) {
        if (entries.isEmpty()) return
        _current.value = RunningSession(name, entries)
    }

    fun completeCurrent() { _current.value?.completeCurrent() }
    fun skipCurrent() { _current.value?.skipCurrent() }
    fun close() { _current.value = null }

    /** Hanya untuk test. */
    fun reset() { _current.value = null }
}
