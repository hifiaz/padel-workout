package id.padel.shared.ui.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import id.padel.shared.data.model.Exercise
import id.padel.shared.ui.screens.player.PlayerScreen
import id.padel.shared.ui.player.canPlay3d
import id.padel.shared.ui.strings.Strings
import id.padel.shared.ui.theme.BallLime
import id.padel.shared.ui.theme.NetLine

/** Tab Pustaka: search + chip kategori + daftar latihan dengan badge 3D. */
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

    // Mode pilih: dipicu "＋ Tambah dari Pustaka" di Builder.
    val picking by id.padel.shared.ui.builder.BuilderPicker.active.collectAsState()
    var addedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var addedNotice by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(addedNotice) {
        if (addedNotice) {
            kotlinx.coroutines.delay(3000)
            addedNotice = false
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                Strings.tabLibrary,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f),
            )
            if (picking) {
                androidx.compose.foundation.layout.Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(BallLime)
                        .clickable {
                            addedIds = emptySet()
                            id.padel.shared.ui.builder.BuilderPicker.stop()
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(
                        Strings.builderPickDone,
                        style = MaterialTheme.typography.labelLarge,
                        color = id.padel.shared.ui.theme.OnBall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        if (addedNotice) {
            Text(
                Strings.addedToMyWorkouts,
                style = MaterialTheme.typography.labelMedium,
                color = BallLime,
                fontWeight = FontWeight.Bold,
            )
        }
        if (picking) {
            Text(
                Strings.builderPickMode + " · " + Strings.builderAddFromLibraryHint,
                style = MaterialTheme.typography.labelMedium,
                color = BallLime,
                fontWeight = FontWeight.Bold,
            )
        }
        OutlinedTextField(
            value = query,
            onValueChange = { state.search(it) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(Strings.searchHint) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BallLime,
                unfocusedBorderColor = NetLine,
            ),
        )

        // Chip kategori
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CategoryChip(
                label = Strings.allCategories,
                selected = category == null,
                onClick = { state.setCategory(null) },
            )
            state.categories.forEach { cat ->
                CategoryChip(
                    label = cat,
                    selected = category == cat,
                    onClick = { state.setCategory(cat) },
                )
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
                    onClick = {
                        if (picking) {
                            id.padel.shared.ui.builder.BuilderPicker.add(ex.id)
                            addedIds = addedIds + ex.id
                        } else {
                            state.selected.value = ex.id
                        }
                    },
                    added = ex.id in addedIds,
                )
            }
        }
    }

    // Detail sebagai overlay sederhana (menghindari nested navigator di tab)
    val favorites by state.favorites.collectAsState(initial = emptySet())
    val selectedId = state.selected.value
    val playerFor = state.playerFor
    if (!picking) {
        selectedId?.let { id ->
            state.detail(id)?.let { ex ->
                ExerciseDetailOverlay(
                    exercise = ex,
                    isFavorite = id in favorites,
                    playable3d = canPlay3d(ex.id),
                    onToggleFavorite = { state.toggleFavorite(id) },
                    onDismiss = { state.selected.value = null },
                    onOpenPlayer = { playerFor.value = ex },
                    onAddedToMyWorkouts = { addedNotice = true },
                )
            }
        }
    }

    // Pemain 3D fullscreen di atas tab
    LaunchedEffect(playerFor.value) {
        playerFor.value?.let { id.padel.shared.ui.player.PlayerController.open(it) }
    }
}

@Composable
private fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) BallLime else MaterialTheme.colorScheme.surfaceVariant,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) id.padel.shared.ui.theme.OnBall else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

@Composable
fun ExerciseCard(exercise: Exercise, onClick: () -> Unit, added: Boolean = false) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Monogram bulat: inisial latihan
        Box(
            Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                exercise.name.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = BallLime,
                fontWeight = FontWeight.Bold,
            )
        }
        Column(Modifier.weight(1f)) {
            Text(exercise.name, fontWeight = FontWeight.SemiBold)
            Text(
                exercise.muscles.firstOrNull()?.name ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // Badge 3D hanya bila klip benar-benar bisa dimainkan offline
        if (added) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    "✓",
                    style = MaterialTheme.typography.labelSmall,
                    color = id.padel.shared.ui.theme.OnBall,
                    fontWeight = FontWeight.Bold,
                )
            }
        } else if (canPlay3d(exercise.id)) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    "3D ▶",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
