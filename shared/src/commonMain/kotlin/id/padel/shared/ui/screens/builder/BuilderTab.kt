package id.padel.shared.ui.screens.builder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.padel.shared.di.appKoin
import id.padel.shared.domain.EntriesCodec
import id.padel.shared.domain.WorkoutEntry
import id.padel.shared.ui.builder.BuilderDraft
import id.padel.shared.ui.strings.Strings

/**
 * Tab Builder: susun latihan kustom dari draft (diisi dari Library/Program),
 * edit sets/reps/rest per entry, simpan ke repo sebagai workout.
 */
object BuilderTab {

    @Composable
    fun Content() {
        val workouts = remember { appKoin().get<id.padel.shared.data.repo.WorkoutRepository>() }
        val draft by BuilderDraft.state.collectAsState()
        var name by remember(draft.name) { mutableStateOf(draft.name) }
        var dateIso by remember { mutableStateOf(todayIso()) }
        var savedMsg by remember { mutableStateOf(false) }

        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; BuilderDraft.setName(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(Strings.builderName) },
                singleLine = true,
            )
            OutlinedTextField(
                value = dateIso,
                onValueChange = { dateIso = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(Strings.builderDate) },
                singleLine = true,
            )

            if (draft.entries.isEmpty()) {
                Text(
                    Strings.builderEmpty,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(draft.entries, key = { it.exerciseId }) { entry ->
                    Card(Modifier.fillMaxWidth()) {
                        EntryEditor(
                            entry = entry,
                            onChange = { BuilderDraft.addOrUpdate(it) },
                            onRemove = { BuilderDraft.remove(entry.exerciseId) },
                        )
                    }
                }
            }

            Button(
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
            ) { Text(Strings.builderSave) }

            if (savedMsg) {
                TextButton(onClick = { savedMsg = false }) { Text(Strings.builderSaved) }
            }
        }
    }
}

@Composable
private fun EntryEditor(entry: WorkoutEntry, onChange: (WorkoutEntry) -> Unit, onRemove: () -> Unit) {
    var sets by remember(entry.exerciseId) { mutableStateOf(entry.sets.toString()) }
    var reps by remember(entry.exerciseId) { mutableStateOf(entry.repsOrSeconds) }
    var rest by remember(entry.exerciseId) { mutableStateOf(entry.restSeconds.toString()) }

    ListItem(
        headlineContent = { Text(entry.exerciseId) },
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
}

/** Estimasi total detik: sets × (45 dtk latihan + rest). */
internal fun estimateSeconds(entries: List<WorkoutEntry>): Long =
    entries.sumOf { it.sets.toLong() * (45L + it.restSeconds) }
