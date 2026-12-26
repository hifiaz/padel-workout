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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.padel.shared.di.appKoin
import id.padel.shared.domain.EntriesCodec
import id.padel.shared.ui.components.StatTile
import id.padel.shared.ui.strings.Strings
import id.padel.shared.ui.theme.BallLime
import kotlinx.coroutines.flow.combine

/**
 * Tab Progres: riwayat workout tersimpan + statistik ringkas + hapus.
 * Gaya papan skor: dua angka besar warna bola di atas riwayat.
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

        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(8.dp))
                Text(Strings.tabProgress, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(12.dp))
                // Papan skor
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant).padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    StatTile(records.size.toString(), Strings.progressWorkouts)
                    StatTile(formatMinutes(totalSeconds), Strings.progressMinutes)
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    Strings.progressHistoryTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(12.dp))
            }

            if (records.isEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    Strings.progressEmpty,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            LazyColumn(
                Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp),
            ) {
                items(records, key = { it.id }) { record ->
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
