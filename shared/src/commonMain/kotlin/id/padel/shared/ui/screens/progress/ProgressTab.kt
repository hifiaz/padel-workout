package id.padel.shared.ui.screens.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.padel.shared.di.appKoin
import id.padel.shared.domain.EntriesCodec
import id.padel.shared.ui.strings.Strings
import kotlinx.coroutines.flow.combine

/**
 * Tab Progres: riwayat workout tersimpan + statistik ringkas + hapus.
 */
object ProgressTab {

    @Composable
    fun Content() {
        val workouts = remember { appKoin().get<id.padel.shared.data.repo.WorkoutRepository>() }
        val history by remember {
            combine(workouts.workouts(), workouts.totalVolumeSeconds()) { list, total ->
                list to (total ?: 0L)
            }
        }.collectAsState(initial = emptyList<id.padel.shared.data.repo.WorkoutRecord>() to 0L)
        val (records, totalSeconds) = history

        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(records.size.toString(), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall)
                        Text(Strings.progressWorkouts, style = MaterialTheme.typography.bodySmall)
                    }
                    Column {
                        Text(formatMinutes(totalSeconds), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall)
                        Text(Strings.progressMinutes, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            if (records.isEmpty()) {
                Text(
                    Strings.progressEmpty,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(records, key = { it.id }) { record ->
                    Card(Modifier.fillMaxWidth()) {
                        ListItem(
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
                                    Text(Strings.builderRemove)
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
