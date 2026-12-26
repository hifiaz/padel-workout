package id.padel.shared.ui.screens.player

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.padel.shared.data.model.Exercise
import id.padel.shared.ui.platform.UrlPending
import id.padel.shared.ui.player.PlayerSex
import id.padel.shared.ui.player.ThreeDPlayer
import id.padel.shared.ui.player.toPlayerModel
import id.padel.shared.ui.strings.Strings

/**
 * Layar pemain 3D: kanvas ThreeDPlayer + kontrol (sex, play/pause,
 * kecepatan, sorot mistake), fallback web bila perlu.
 */
@Composable
fun PlayerScreen(exercise: Exercise, onClose: () -> Unit) {
    val model = remember(exercise.id) { exercise.toPlayerModel() }
    var sex by remember { mutableStateOf(PlayerSex.MALE) }
    var playing by remember { mutableStateOf(true) }
    var speed by remember { mutableFloatStateOf(1f) }
    var mistake by remember { mutableStateOf<id.padel.shared.ui.player.PlayerMistake?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(exercise.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            TextButton(onClick = onClose) { Text(Strings.ok) }
        }

        // Kanvas 3D (bobot besar)
        androidx.compose.foundation.layout.Box(
            Modifier.fillMaxWidth().weight(1f, fill = true),
        ) {
            ThreeDPlayer(
                model = model,
                sex = sex,
                speed = speed,
                showMistake = mistake,
                modifier = Modifier.fillMaxSize(),
            )
        }
        // Kontrol sex
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = sex == PlayerSex.MALE, onClick = { sex = PlayerSex.MALE }, label = { Text("♂") })
            FilterChip(selected = sex == PlayerSex.FEMALE, onClick = { sex = PlayerSex.FEMALE }, label = { Text("♀") })

            OutlinedButton(onClick = { playing = !playing }) {
                Text(if (playing) Strings.playerPause else Strings.playerPlay)
            }

            if (model.mistakes.isNotEmpty()) {
                AssistChip(onClick = {
                    UrlPending.open(id.padel.shared.ui.player.PlayerModel.webUrl(model, sex))
                }, label = { Text(Strings.viewOnWeb) })
            }
        }

        // Kecepatan
        Text(
            Strings.playerSpeed + ": " + (kotlin.math.round(speed * 10) / 10) + "x",
            style = MaterialTheme.typography.bodySmall,
        )
        Slider(value = speed, onValueChange = { speed = it }, valueRange = 0.25f..2f, steps = 6)

        // Sorot mistake (correct-form toggle)
        if (model.mistakes.isNotEmpty()) {
            Text(Strings.mistakes, style = MaterialTheme.typography.titleSmall)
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
