package id.padel.shared.ui.screens.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.padel.shared.data.model.Exercise
import id.padel.shared.ui.platform.UrlPending
import id.padel.shared.ui.player.PlayerSex
import id.padel.shared.ui.player.ThreeDPlayer
import id.padel.shared.ui.player.toPlayerModel
import id.padel.shared.ui.strings.Strings
import id.padel.shared.ui.theme.BallLime
import id.padel.shared.ui.theme.OnBall

/**
 * Layar pemain 3D gaya "theater": kanvas 3D memenuhi layar, kontrol
 * mengambang di atasnya — dirancang agar TIDAK menutupi model:
 * - bar atas ringkas (scrim tipis)
 * - tombol putar/jeda bulat kecil mengambang di kiri-bawah, di luar
 *   siluet figure (yang berada di tengah kanvas)
 * - sex, kecepatan & mistake dalam panel kaca di bawah, tanpa tumpang tindih
 */
@Composable
fun PlayerScreen(exercise: Exercise, onClose: () -> Unit) {
    val model = remember(exercise.id) { exercise.toPlayerModel() }
    var sex by remember { mutableStateOf(PlayerSex.MALE) }
    var playing by remember { mutableStateOf(true) } // autoplay: langsung jalan
    var speed by remember { mutableFloatStateOf(1f) }
    var mistake by remember { mutableStateOf<id.padel.shared.ui.player.PlayerMistake?>(null) }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Kanvas 3D full-bleed
        ThreeDPlayer(
            model = model,
            sex = sex,
            playing = playing,
            speed = speed,
            showMistake = mistake,
            modifier = Modifier.fillMaxSize(),
        )

        // ===== Bar atas: tutup + nama (scrim tipis) =====
        Row(
            Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xB30B1420), Color.Transparent)))
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Text("✕", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            }
            Column(Modifier.weight(1f)) {
                Text(exercise.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text(
                    Strings.playerTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = {
                UrlPending.open(id.padel.shared.ui.player.PlayerModel.webUrl(model, sex))
            }) { Text(Strings.viewOnWeb) }
        }

        // ===== Tombol putar/jeda bulat mengambang: kiri-bawah, terpisah dari panel =====
        PlayPauseBubble(
            playing = playing,
            onClick = { playing = !playing },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 20.dp, bottom = 170.dp),
        )

        // ===== Panel kontrol bawah: model + kecepatan + mistake =====
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xF20B1420))))
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Baris 1: pilih model + kecepatan berdampingan, sama tinggi, tak bertabrakan
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Pilih model: pria / wanita
                Row(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    SexButton("♂ " + Strings.playerModelMale, sex == PlayerSex.MALE, Modifier.weight(1f)) {
                        sex = PlayerSex.MALE
                    }
                    SexButton("♀ " + Strings.playerModelFemale, sex == PlayerSex.FEMALE, Modifier.weight(1f)) {
                        sex = PlayerSex.FEMALE
                    }
                }

                // Kecepatan: preset dalam pill kaca
                Row(
                    Modifier
                        .weight(1.35f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    SpeedChip("0.5×", speed == 0.5f) { speed = 0.5f }
                    SpeedChip("1×", speed == 1f) { speed = 1f }
                    SpeedChip("1.5×", speed == 1.5f) { speed = 1.5f }
                    SpeedChip("2×", speed == 2f) { speed = 2f }
                }
            }

            // Baris 2: sorot mistake (opsional, scroll horizontal)
            if (model.mistakes.isNotEmpty()) {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    model.mistakes.forEach { m ->
                        FilterChip(
                            selected = mistake?.id == m.id,
                            onClick = { mistake = if (mistake?.id == m.id) null else m },
                            label = { Text(m.label) },
                        )
                    }
                }
            }
        }
    }
}

/**
 * Tombol bulat 56dp putar/jeda. Saat pause: warna bola penuh (ajakan menonton);
 * saat playing: kaca gelap kecil — tidak mengganggu pandangan ke model.
 */
@Composable
private fun PlayPauseBubble(playing: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(
                if (playing) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                else BallLime,
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            if (playing) "❚❚" else "▶",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (playing) MaterialTheme.colorScheme.onSurface else OnBall,
        )
    }
}

@Composable
private fun SexButton(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun SpeedChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        )
    }
}
