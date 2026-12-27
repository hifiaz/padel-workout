package id.padel.shared.ui.screens.progress

import androidx.compose.foundation.background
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.padel.shared.data.repo.WorkoutRecord
import id.padel.shared.data.repo.WorkoutRepository
import id.padel.shared.di.appKoin
import id.padel.shared.domain.EntriesCodec
import id.padel.shared.ui.builder.BuilderDraft
import id.padel.shared.ui.builder.BuilderPicker
import id.padel.shared.ui.components.BallButton
import id.padel.shared.ui.components.StatTile
import id.padel.shared.ui.screens.builder.BuilderEditor
import id.padel.shared.ui.screens.builder.SavedWorkoutCard
import id.padel.shared.ui.session.SessionController
import id.padel.shared.domain.StreakLogic
import id.padel.shared.ui.components.StreakHeatmap
import id.padel.shared.ui.screens.builder.todayIso
import id.padel.shared.ui.strings.Strings
import kotlinx.coroutines.flow.combine

/**
 * Tab Progres: "Latihan Saya" (latihan kustom tersimpan + editor Builder)
 * di atas riwayat sesi + statistik papan skor.
 */
object ProgressTab {

    @Composable
    fun Content() {
        val workouts = remember { appKoin().get<WorkoutRepository>() }
        val catalog = remember { appKoin().get<id.padel.shared.data.ExerciseCatalog>() }
        val history by remember {
            combine(workouts.workouts(), workouts.totalVolumeSeconds()) { list, total ->
                list to (total ?: 0L)
            }
        }.collectAsState(initial = emptyList<WorkoutRecord>() to 0L)
        val (records, totalSeconds) = history

        // Editor Builder: layar penuh di dalam tab Progres
        var editorOpen by remember { mutableStateOf(false) }
        if (editorOpen) {
            BuilderEditor(
                onClose = { editorOpen = false },
                onSaved = { editorOpen = false },
            )
            return
        }

        val myWorkouts = records.filter { it.source == "builder" }
        val historyRecords = records.filter { it.source != "builder" }

        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            LazyColumn(
                Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp),
            ) {
                item(key = "header") {
                    Spacer(Modifier.height(8.dp))
                    Text(Strings.tabProgress, style = MaterialTheme.typography.headlineMedium)
                }

                // Papan skor
                item(key = "stats") {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant).padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        StatTile(records.size.toString(), Strings.progressWorkouts)
                        StatTile(formatMinutes(totalSeconds), Strings.progressMinutes)
                    }
                }

                // Kalender streak 30 hari
                item(key = "streak") {
                    val today = todayIso()
                    val summary = remember(records, today) { StreakLogic.summarize(records.map { it.date }, today) }
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant).padding(16.dp),
                    ) {
                        StreakHeatmap(summary)
                    }
                }

                // Latihan Saya
                item(key = "my-header") {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        Strings.myWorkoutsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(8.dp))
                    BallButton(
                        label = Strings.newWorkout,
                        onClick = { editorOpen = true },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (myWorkouts.isEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            Strings.builderSavedEmpty,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(myWorkouts, key = { it.id }) { record ->
                    val entries = remember(record.entriesJson) { EntriesCodec.decode(record.entriesJson) }
                    SavedWorkoutCard(
                        record = record,
                        catalog = catalog,
                        onStart = { SessionController.start(record.name, entries) },
                        onEdit = {
                            BuilderDraft.edit(
                                id = record.id,
                                name = record.name,
                                dateIso = record.date,
                                entries = EntriesCodec.decode(record.entriesJson),
                            )
                            editorOpen = true
                        },
                        onDelete = { workouts.deleteWorkout(record.id) },
                    )
                }

                // Riwayat sesi
                item(key = "history-header") {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        Strings.progressHistoryTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    if (historyRecords.isEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            Strings.progressEmpty,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(historyRecords, key = { it.id }) { record ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        ListItem(
                            colors = ListItemDefaults.colors(
                                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                            ),
                            headlineContent = { Text(record.name, fontWeight = FontWeight.SemiBold) },
                            supportingContent = {
                                Text(
                                    record.date + " · " +
                                        EntriesCodec.decode(record.entriesJson).size + " " +
                                        Strings.exercisesCount,
                                )
                            },
                            trailingContent = {
                                TextButton(onClick = { workouts.deleteWorkout(record.id) }) {
                                    Text(Strings.builderRemove, color = MaterialTheme.colorScheme.error)
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

internal fun formatMinutes(totalSeconds: Long): String {
    val minutes = totalSeconds / 60
    return if (minutes >= 60) "${minutes / 60}h ${minutes % 60}m" else "${minutes}m"
}
