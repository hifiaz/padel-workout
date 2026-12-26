package id.padel.shared.ui.screens.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.padel.shared.data.model.Exercise
import id.padel.shared.di.appKoin
import id.padel.shared.ui.screens.library.ExerciseCard
import id.padel.shared.ui.screens.library.ExerciseDetailOverlay
import id.padel.shared.ui.strings.Strings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Layar favorit: daftar latihan favorit (dari repo), klik → detail overlay.
 */
@Composable
fun FavoritesScreen(onClose: () -> Unit) {
    val workouts = remember { appKoin().get<id.padel.shared.data.repo.WorkoutRepository>() }
    val catalog = remember { appKoin().get<id.padel.shared.data.ExerciseCatalog>() }
    val scope = remember { CoroutineScope(SupervisorJob() + Dispatchers.Main) }

    var all by remember { mutableStateOf<List<Exercise>>(emptyList()) }
    var selected by remember { mutableStateOf<String?>(null) }

    val favorites = workouts.favoriteIds()
        .map { ids -> ids.mapNotNull { id -> all.firstOrNull { it.id == id } } }
        .stateIn(scope, SharingStarted.Lazily, emptyList())
    val favs by favorites.collectAsState()

    // Muat katalog sekali untuk memetakan id → Exercise
    remember {
        scope.launch { all = catalog.getAll() }
        true
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onClose) { Text(Strings.ok) }
        if (favs.isEmpty()) {
            Text(
                Strings.noResults,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(favs, key = { it.id }) { ex ->
                ExerciseCard(exercise = ex, onClick = { selected = ex.id })
            }
        }
    }

    selected?.let { selId ->
        all.firstOrNull { it.id == selId }?.let { ex ->
            ExerciseDetailOverlay(
                exercise = ex,
                isFavorite = true,
                playable3d = id.padel.shared.ui.player.canPlay3d(ex.id),
                onToggleFavorite = { workouts.toggleFavorite(selId) },
                onDismiss = { selected = null },
                onOpenPlayer = {
                    selected = null
                    id.padel.shared.ui.player.PlayerController.open(ex)
                },
            )
        }
    }
}
