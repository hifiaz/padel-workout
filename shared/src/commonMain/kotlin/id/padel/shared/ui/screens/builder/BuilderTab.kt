package id.padel.shared.ui.screens.builder

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.padel.shared.di.appKoin
import id.padel.shared.domain.EntriesCodec
import id.padel.shared.domain.WorkoutEntry
import id.padel.shared.ui.builder.BuilderDraft
import id.padel.shared.ui.components.BallButton
import id.padel.shared.ui.player.canPlay3d
import id.padel.shared.ui.screens.player.PlayerScreen
import id.padel.shared.ui.strings.Strings
import id.padel.shared.ui.theme.BallLime
import id.padel.shared.ui.theme.NetLine

/**
 * Tab Builder: susun latihan kustom dari draft (diisi dari Library/Program),
 * edit sets/reps/rest per entry, simpan ke repo sebagai workout.
 * Setiap entry punya tombol "3D ▶" untuk menonton bentuk latihan.
 */
object BuilderTab {

    @Composable
    fun Content() {
        val workouts = remember { appKoin().get<id.padel.shared.data.repo.WorkoutRepository>() }
        val draft by BuilderDraft.state.collectAsState()
        var name by remember(draft.name) { mutableStateOf(draft.name) }
        var dateIso by remember { mutableStateOf(todayIso()) }
        var savedMsg by remember { mutableStateOf(false) }

        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Spacer(Modifier.height(8.dp))
                Text(Strings.tabBuilder, style = MaterialTheme.typography.headlineMedium)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; BuilderDraft.setName(it) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(Strings.builderName) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BallLime,
                        unfocusedBorderColor = NetLine,
                    ),
                )
                OutlinedTextField(
                    value = dateIso,
                    onValueChange = { dateIso = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(Strings.builderDate) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BallLime,
                        unfocusedBorderColor = NetLine,
                    ),
                )

                if (draft.entries.isEmpty()) {
                    Text(
                        Strings.builderEmpty,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            LazyColumn(
                Modifier.weight(1f).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(draft.entries, key = { it.exerciseId }) { entry ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        EntryEditor(
                            entry = entry,
                            onChange = { BuilderDraft.addOrUpdate(it) },
                            onRemove = { BuilderDraft.remove(entry.exerciseId) },
                        )
                    }
                }
            }

            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BallButton(
                    label = Strings.builderSave,
                    onClick = {
                        if (draft.entries.isNotEmpty()) {
                            workouts.addWorkout(
                                name = name.ifBlank { Strings.builderDefaultName },
                                dateIso = dateIso,
                                programId = null,
                                source = "builder",
                                entriesJson = EntriesCodec.encode(draft.entries),
                                totalSeconds = estimateSeconds(draft.entries),
                            )
                            BuilderDraft.clear()
                            name = ""
                            savedMsg = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                if (savedMsg) {
                    Text(
                        Strings.builderSaved,
                        style = MaterialTheme.typography.labelLarge,
                        color = BallLime,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun EntryEditor(entry: WorkoutEntry, onChange: (WorkoutEntry) -> Unit, onRemove: () -> Unit) {
    var sets by remember(entry.exerciseId) { mutableStateOf(entry.sets.toString()) }
    var reps by remember(entry.exerciseId) { mutableStateOf(entry.repsOrSeconds) }
    var rest by remember(entry.exerciseId) { mutableStateOf(entry.restSeconds.toString()) }
    var watch by remember { mutableStateOf<String?>(null) }
    val playable = canPlay3d(entry.exerciseId)

    ListItem(
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        headlineContent = {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text(entry.exerciseId, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                if (playable) {
                    Text(
                        "3D ▶",
                        style = MaterialTheme.typography.labelSmall,
                        color = BallLime,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { watch = entry.exerciseId }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        },
        supportingContent = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = sets,
                    onValueChange = {
                        sets = it.filter { c -> c.isDigit() }.take(3)
                        onChange(entry.copy(sets = sets.toIntOrNull() ?: entry.sets))
                    },
                    label = { Text(Strings.builderSets) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = reps,
                    onValueChange = {
                        reps = it
                        onChange(entry.copy(repsOrSeconds = it))
                    },
                    label = { Text(Strings.builderReps) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = rest,
                    onValueChange = {
                        rest = it.filter { c -> c.isDigit() }.take(4)
                        onChange(entry.copy(restSeconds = rest.toIntOrNull() ?: entry.restSeconds))
                    },
                    label = { Text(Strings.builderRest) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
            }
        },
        trailingContent = {
            TextButton(onClick = onRemove) { Text(Strings.builderRemove) }
        },
    )

    val watchId = watch
    if (watchId != null) {
        val catalog = remember { appKoin().get<id.padel.shared.data.ExerciseCatalog>() }
        var exercise by remember(watchId) { mutableStateOf<id.padel.shared.data.model.Exercise?>(null) }
        androidx.compose.runtime.LaunchedEffect(watchId) {
            exercise = catalog.getById(watchId)
        }
        exercise?.let { ex ->
            androidx.compose.runtime.LaunchedEffect(ex) {
                id.padel.shared.ui.player.PlayerController.open(ex)
            }
            watch = null
        }
    }
}

/** Estimasi total detik: sets × (45 dtk latihan + rest). */
internal fun estimateSeconds(entries: List<WorkoutEntry>): Long =
    entries.sumOf { it.sets.toLong() * (45L + it.restSeconds) }
