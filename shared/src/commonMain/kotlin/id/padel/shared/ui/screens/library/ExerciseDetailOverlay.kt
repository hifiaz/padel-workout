package id.padel.shared.ui.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.padel.shared.data.model.Exercise
import id.padel.shared.domain.WorkoutEntry
import id.padel.shared.ui.builder.BuilderDraft
import id.padel.shared.ui.platform.UrlPending
import id.padel.shared.ui.player.PlayerModel
import id.padel.shared.ui.player.PlayerSex
import id.padel.shared.ui.player.toPlayerModel
import id.padel.shared.ui.strings.Strings

/**
 * Overlay detail latihan: nama, otot (bar share), mistakes, aksi:
 * Lihat 3D (→ pemain via callback), Tambah ke Workout (draft builder),
 * Favorit, Lihat di Web.
 */
@Composable
fun ExerciseDetailOverlay(
    exercise: Exercise,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onDismiss: () -> Unit,
    onOpenPlayer: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = onOpenPlayer) { Text(Strings.startExercise) }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onToggleFavorite) {
                    Text(if (isFavorite) Strings.removeFavorite else Strings.addFavorite)
                }
                TextButton(onClick = onDismiss) { Text(Strings.ok) }
            }
        },
        title = { Text(exercise.name, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                // Otot dengan bar share
                Text(Strings.muscles, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                exercise.muscles.sortedByDescending { it.share }.forEach { m ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(m.name, Modifier.width(110.dp), style = MaterialTheme.typography.bodySmall)
                        Box(
                            Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth(fraction = m.share.toFloat())
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary),
                            )
                        }
                    }
                }

                if (exercise.mistakes.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text(Strings.mistakes, style = MaterialTheme.typography.titleSmall)
                    exercise.mistakes.forEach { mistake ->
                        Text(
                            "• ${mistake.label}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(vertical = 2.dp),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                TextButton(onClick = {
                    UrlPending.open(PlayerModel.webUrl(exercise.toPlayerModel(), PlayerSex.MALE))
                }) {
                    Text(Strings.viewOnWeb)
                }
                TextButton(onClick = {
                    BuilderDraft.addOrUpdate(
                        WorkoutEntry(
                            exerciseId = exercise.id,
                            sets = 3,
                            repsOrSeconds = "10",
                            restSeconds = 60,
                        ),
                    )
                    onDismiss()
                }) {
                    Text(Strings.builderAdd)
                }
            }
        },
    )
}