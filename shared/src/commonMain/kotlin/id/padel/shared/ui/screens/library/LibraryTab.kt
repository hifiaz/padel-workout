package id.padel.shared.ui.screens.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import id.padel.shared.data.model.Exercise
import id.padel.shared.ui.screens.player.PlayerScreen
import id.padel.shared.ui.strings.Strings

/** Tab Pustaka: search + chip kategori + daftar latihan. */
object LibraryTab : Screen {

    @Composable
    override fun Content() = LibraryContent()
}

@Composable
fun LibraryContent() {
    val state = remember { LibraryState() }
    val query by state.query.collectAsState()
    val category by state.category.collectAsState()
    val results by state.results.collectAsState()

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { state.search(it) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(Strings.searchHint) },
            singleLine = true,
        )

        // Chip kategori
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            FilterChip(
                selected = category == null,
                onClick = { state.setCategory(null) },
                label = { Text(Strings.allCategories) },
            )
            Spacer(Modifier.width(8.dp))
            state.categories.forEach { cat ->
                FilterChip(
                    selected = category == cat,
                    onClick = { state.setCategory(cat) },
                    label = { Text(cat) },
                )
                Spacer(Modifier.width(8.dp))
            }
        }

        if (results.isEmpty()) {
            Spacer(Modifier.height(32.dp))
            Text(
                Strings.noResults,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(results, key = { it.id }) { ex ->
                ExerciseCard(
                    exercise = ex,
                    onClick = { state.selected.value = ex.id },
                )
            }
        }
    }

    // Detail sebagai overlay sederhana (menghindari nested navigator di tab)
    val favorites by state.favorites.collectAsState(initial = emptySet())
    val selectedId = state.selected.value
    val playerFor = state.playerFor
    selectedId?.let { id ->
        state.detail(id)?.let { ex ->
            ExerciseDetailOverlay(
                exercise = ex,
                isFavorite = id in favorites,
                onToggleFavorite = { state.toggleFavorite(id) },
                onDismiss = { state.selected.value = null },
                onOpenPlayer = { playerFor.value = ex },
            )
        }
    }

    // Pemain 3D fullscreen di atas tab
    val playerExercise = playerFor.value
    if (playerExercise != null) {
        PlayerScreen(exercise = playerExercise, onClose = { playerFor.value = null })
    }
}

@Composable
fun ExerciseCard(exercise: Exercise, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(exercise.name, fontWeight = FontWeight.SemiBold)
            Text(
                exercise.dominantMuscle ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
