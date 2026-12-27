package id.padel.shared.ui.screens.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import id.padel.shared.ui.theme.CourtGlass
import id.padel.shared.ui.theme.CourtSurface
import id.padel.shared.ui.theme.LineWhite
import id.padel.shared.ui.theme.MutedText
import id.padel.shared.ui.theme.OnBall

/**
 * Layar pemain 3D gaya "theater": kanvas 3D memenuhi layar.
 * Kontrol = kartu panel solid di bawah (bukan tombol melayang) sehingga:
 * - semua tombol kontras tinggi & mudah dihitt
 * - tidak ada yang menutupi figur 3D di tengah kanvas
 * Susunan: [Putar/Jeda + Pria/Wanita] → [kecepatan 0.5-2x] → [mistake opsional]
 */
@Composable
fun PlayerScreen(exercise: Exercise, onClose: () -> Unit) {
    val model = remember(exercise.id) { exercise.toPlayerModel() }
    var sex by remember { mutableStateOf(PlayerSex.MALE) }
    val femaleAvailable = id.padel.shared.ui.player.canPlaySex(exercise.id, PlayerSex.FEMALE)
    var playing by remember { mutableStateOf(true) } // autoplay: langsung jalan
    var speed by remember { mutableFloatStateOf(1f) }
    var mistake by remember { mutableStateOf<id.padel.shared.ui.player.PlayerMistake?>(null) }
    // Kontrol default TERSembunyi (lihat full model 3D); tap handle → bottom sheet.
    var controlsVisible by remember { mutableStateOf(false) }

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

        // ===== Bar atas ringkas: tutup + nama =====
        Row(
            Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xCC0B1420), Color.Transparent)))
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Text("✕", style = MaterialTheme.typography.titleLarge, color = LineWhite)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = LineWhite,
                    maxLines = 1,
                )
                Text(
                    Strings.playerTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedText,
                )
            }
            TextButton(onClick = {
                UrlPending.open(id.padel.shared.ui.player.PlayerModel.webUrl(model, sex))
            }) { Text(Strings.viewOnWeb, color = BallLime) }
        }

        // ===== Panel kontrol: BOTTOM SHEET — default tersembunyi =====
        // Saat tertutup, hanya handle kecil "Kontrol" yang terlihat di bawah,
        // sehingga model 3D terlihat penuh. Tap handle → panel meluncur naik.
        AnimatedVisibility(
            visible = controlsVisible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(280)),
            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(220)),
        ) {
            PlayerControlPanel(
                playing = playing,
                onTogglePlay = { playing = !playing },
                sex = sex,
                onSex = { sex = it },
                speed = speed,
                onSpeed = { speed = it },
                mistakes = model.mistakes,
                mistake = mistake,
                onMistake = { mistake = it },
                onHide = { controlsVisible = false },
                femaleAvailable = femaleAvailable,
            )
        }

        // Handle kecil di bawah (selalu terlihat saat panel tertutup)
        if (!controlsVisible) {
            Row(
                Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(CourtSurface.copy(alpha = 0.85f))
                    .clickable {
                        // tap kanvas juga bisa membuka panel via handle; di sini toggle saja
                        controlsVisible = true
                    }
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .width(36.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(LineWhite.copy(alpha = 0.5f)),
                )
                Text(
                    Strings.playerControls,
                    style = MaterialTheme.typography.labelLarge,
                    color = LineWhite,
                    fontWeight = FontWeight.SemiBold,
                )
                Text("▲", style = MaterialTheme.typography.labelLarge, color = BallLime)
            }
        }
    }
}

/** Panel kontrol bottom sheet: putar/jeda, model, kecepatan, mistake. */
@Composable
private fun PlayerControlPanel(
    playing: Boolean,
    onTogglePlay: () -> Unit,
    sex: PlayerSex,
    onSex: (PlayerSex) -> Unit,
    speed: Float,
    onSpeed: (Float) -> Unit,
    mistakes: List<id.padel.shared.ui.player.PlayerMistake>,
    mistake: id.padel.shared.ui.player.PlayerMistake?,
    onMistake: (id.padel.shared.ui.player.PlayerMistake?) -> Unit,
    onHide: () -> Unit,
    femaleAvailable: Boolean = true,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(CourtSurface.copy(alpha = 0.97f))
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Handle + tombol sembunyikan
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(LineWhite.copy(alpha = 0.5f)),
            )
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onHide) {
                Text(Strings.playerHideControls, color = BallLime)
            }
        }

        // Baris 1: tombol putar/jeda + pilih model
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .weight(1.1f)
                    .height(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(BallLime)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onTogglePlay() },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (playing) "❚❚  " + Strings.playerPause else "▶  " + Strings.playerPlay,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OnBall,
                    maxLines = 1,
                )
            }

            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SegmentChip(
                    "♂ " + Strings.playerModelMale,
                    selected = sex == PlayerSex.MALE,
                    selectedBg = CourtGlass.copy(alpha = 0.35f),
                    selectedFg = LineWhite,
                    modifier = Modifier.weight(1f),
                ) { onSex(PlayerSex.MALE) }
                if (femaleAvailable) {
                    SegmentChip(
                        "♀ " + Strings.playerModelFemale,
                        selected = sex == PlayerSex.FEMALE,
                        selectedBg = CourtGlass.copy(alpha = 0.35f),
                        selectedFg = LineWhite,
                        modifier = Modifier.weight(1f),
                    ) { onSex(PlayerSex.FEMALE) }
                }
            }
        }

        // Baris 2: kecepatan — 4 segmen sama lebar
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(0.5f to "0.5×", 1f to "1×", 1.5f to "1.5×", 2f to "2×").forEach { (v, label) ->
                SegmentChip(
                    label,
                    selected = speed == v,
                    selectedBg = BallLime,
                    selectedFg = OnBall,
                    modifier = Modifier.weight(1f),
                ) { onSpeed(v) }
            }
        }

        // Baris 3: sorot mistake (opsional, scroll horizontal)
        if (mistakes.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                mistakes.forEach { m ->
                    val selected = mistake?.id == m.id
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.error.copy(alpha = 0.25f)
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                            )
                            .clickable { onMistake(if (selected) null else m) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            m.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.error else MutedText,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/** Segmen pill: selected = latar warna aksi + teks kontras; else = teks abu terang. */
@Composable
private fun SegmentChip(
    label: String,
    selected: Boolean,
    selectedBg: Color,
    selectedFg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) selectedBg else Color.Transparent)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) selectedFg else MutedText,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

/**
 * Pembungkus fullscreen: [PlayerScreen] ditumpuk di atas SEMUA konten
 * (termasuk bottom bar) memakai Surface penuh — bukan hanya area konten Scaffold.
 */
@Composable
fun PlayerOverlay(exercise: Exercise, onClose: () -> Unit) {
    androidx.compose.material3.Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        PlayerScreen(exercise = exercise, onClose = onClose)
    }
}
