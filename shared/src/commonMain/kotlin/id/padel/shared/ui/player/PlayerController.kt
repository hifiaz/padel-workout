package id.padel.shared.ui.player

import id.padel.shared.data.model.Exercise
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Pengatur layar pemain 3D global: layar mana pun bisa membuka player,
 * dan AppRoot merendernya DI ATAS Scaffold (menutupi bottom bar).
 */
object PlayerController {
    private val _current = MutableStateFlow<Exercise?>(null)
    val current: StateFlow<Exercise?> = _current.asStateFlow()

    fun open(exercise: Exercise) { _current.value = exercise }

    fun close() { _current.value = null }
}
