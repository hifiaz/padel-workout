package id.padel.shared.ui.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
 * Overlay detail latihan ( fullscreen dalam window activity): nama, otot (bar share),
 * mistakes, aksi: Mulai (pemain 3D via callback), Favorit, Lihat di Web, Tambah ke Workout.
 * Memakai Box manual alih-alih AlertDialog agar sentuhan test (adb input) andal.
 */
@Composable
fun ExerciseDetailOverlay(
    exercise: Exercise,
    isFavorite: Boolean,
    playable3d: Boolean,
    onToggleFavorite: () -> Unit,
    onDismiss: () -> Unit,
    onOpenPlayer: () -> Unit,
    onAddedToMyWorkouts: () -> Unit = {},
) {
    val noRipple = remember { MutableInteractionSource() }
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f))
            .clickable(interactionSource = noRipple, indication = null) { onDismiss() },
    ) {
        Column(
            Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(24.dp)
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surface)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    exercise.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "✕",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss)
                        .padding(8.dp),
                )
            }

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

                Spacer(Modifier.height(16.dp))
                // Aksi utama: tombol bola — buka pemain 3D hanya bila klip tersedia
                if (playable3d) {
                    Button(
                        onClick = onOpenPlayer,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) {
                        Text(
                            "▶  " + Strings.playerTapToWatch,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                } else {
                    Text(
                        Strings.player3dUnavailable,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onToggleFavorite) {
                        Text(if (isFavorite) Strings.removeFavorite else Strings.addFavorite)
                    }
                    TextButton(onClick = {
                        UrlPending.open(PlayerModel.webUrl(exercise.toPlayerModel(), PlayerSex.MALE))
                    }) {
                        Text(Strings.viewOnWeb)
                    }
                }
                // Aksi sekunder: tambahkan latihan ini ke draft latihan kustom.
                Button(
                    onClick = {
                        BuilderDraft.addOrUpdate(
                            WorkoutEntry(
                                exerciseId = exercise.id,
                                sets = 3,
                                repsOrSeconds = "10",
                                restSeconds = 60,
                            ),
                        )
                        onAddedToMyWorkouts()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                    Text(
                        Strings.builderAddFromLibrary,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
