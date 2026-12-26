package id.padel.shared.ui.screens.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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

/**
 * Layar pemain 3D gaya "theater": kanvas 3D memenuhi layar, kontrol
 * mengambang di atasnya. Didesain agar gampang di-play:
 * - autoplay saat dibuka
 * - satu tombol besar warna bola untuk putar/jeda
 * - sex & kecepatan preset dalam satu bar kaca
 * - chip mistake opsional di bawah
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

        // Bar atas: nama + tombol tutup
        Row(
            Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xCC0B1420), Color.Transparent)))
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Text("✕", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            }
            Column(Modifier.weight(1f)) {
                Text(exercise.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    Strings.playerTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (model.mistakes.isNotEmpty()) {
                TextButton(onClick = {
                    UrlPending.open(id.padel.shared.ui.player.PlayerModel.webUrl(model, sex))
                }) { Text(Strings.viewOnWeb) }
            }
        }

        // Panel kontrol bawah: putar/jeda besar + sex + preset kecepatan
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xF20B1420))))
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Tombol aksi utama: warna bola, gampang dihitt
                Button(
                    onClick = { playing = !playing },
                    modifier = Modifier.height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text(
                        if (playing) "❚❚  " + Strings.playerPause else "▶  " + Strings.playerPlay,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                // Pilih model: pria / wanita
                Row(
                    Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    SexButton("♂ " + Strings.playerModelMale, sex == PlayerSex.MALE) { sex = PlayerSex.MALE }
                    SexButton("♀ " + Strings.playerModelFemale, sex == PlayerSex.FEMALE) { sex = PlayerSex.FEMALE }
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    Strings.playerSpeed,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SpeedChip("0.5×", speed == 0.5f) { speed = 0.5f }
                SpeedChip("1×", speed == 1f) { speed = 1f }
                SpeedChip("1.5×", speed == 1.5f) { speed = 1.5f }
                SpeedChip("2×", speed == 2f) { speed = 2f }
            }

            // Sorot mistake (correct-form toggle)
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

@Composable
private fun SexButton(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

@Composable
private fun SpeedChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
    )
}
