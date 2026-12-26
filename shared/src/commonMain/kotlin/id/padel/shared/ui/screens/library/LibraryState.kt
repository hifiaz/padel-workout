package id.padel.shared.ui.screens.library

import androidx.compose.runtime.mutableStateOf
import id.padel.shared.data.ExerciseCatalog
import id.padel.shared.data.model.Exercise
import id.padel.shared.data.repo.WorkoutRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * State Pustaka: query pencarian, kategori terpilih, hasil, detail terpilih,
 * favorit (dari repo). Katalog dimuat sekali (suspend) lalu difilter lokal.
 */
class LibraryState {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val koin = id.padel.shared.di.appKoin()
    private val catalog: ExerciseCatalog by lazy { koin.get() }
    private val workouts: WorkoutRepository by lazy { koin.get() }

    val query = MutableStateFlow("")
    val category = MutableStateFlow<String?>(null)
    val selected = mutableStateOf<String?>(null)
    val playerFor = mutableStateOf<Exercise?>(null)

    val categories: List<String> = id.padel.shared.data.PadelMapper.CATEGORIES

    private val _results = MutableStateFlow<List<Exercise>>(emptyList())
    val results: StateFlow<List<Exercise>> = _results

    private var all: List<Exercise> = emptyList()

    val favorites: Flow<Set<String>> get() = workouts.favoriteIds()

    init {
        scope.launch {
            all = catalog.getAll()
            combine(query, category) { q, cat -> q to cat }.collect { (q, cat) ->
                val byQuery = if (q.isBlank()) all else {
                    all.filter {
                        it.name.contains(q, ignoreCase = true) ||
                            it.id.contains(q, ignoreCase = true)
                    }
                }
                _results.value = if (cat == null) {
                    byQuery
                } else {
                    byQuery.filter {
                        id.padel.shared.data.PadelMapper.categoryOf(it) == cat
                    }
                }
            }
        }
    }

    fun search(q: String) {
        query.value = q
    }

    fun setCategory(cat: String?) {
        category.value = cat
    }

    fun toggleFavorite(exerciseId: String) {
        workouts.toggleFavorite(exerciseId)
    }

    fun detail(exerciseId: String): Exercise? = all.firstOrNull { it.id == exerciseId }
}
