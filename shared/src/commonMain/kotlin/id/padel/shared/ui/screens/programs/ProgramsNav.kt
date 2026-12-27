package id.padel.shared.ui.screens.programs

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Permintaan dari Beranda agar ProgramsTab langsung membuka detail program ini. */
object ProgramsNav {
    private val _pendingId = MutableStateFlow<String?>(null)
    val pendingId: StateFlow<String?> = _pendingId

    fun open(programId: String) { _pendingId.value = programId }

    fun consume(): String? {
        val v = _pendingId.value
        _pendingId.value = null
        return v
    }
}
