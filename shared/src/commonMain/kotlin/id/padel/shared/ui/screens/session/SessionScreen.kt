package id.padel.shared.ui.screens.session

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import id.padel.shared.data.ExerciseCatalog
import id.padel.shared.data.ExerciseNames
import id.padel.shared.data.model.Exercise
import id.padel.shared.data.repo.WorkoutRepository
import id.padel.shared.di.appKoin
import id.padel.shared.domain.EntriesCodec
import id.padel.shared.ui.screens.builder.todayIso
import id.padel.shared.ui.player.PlayerSex
import id.padel.shared.ui.player.ThreeDPlayer
import id.padel.shared.ui.player.toPlayerModel
import id.padel.shared.ui.session.SessionController
import id.padel.shared.ui.strings.Strings
import id.padel.shared.ui.theme.BallLime
import id.padel.shared.ui.theme.LineWhite
import id.padel.shared.ui.theme.MutedText
import id.padel.shared.ui.theme.OnBall
import id.padel.shared.ui.theme.CourtSurface

/**
 * Layar sesi berjalan: SATU latihan 3D penuh di layar dengan tombol
 * "✓ Selesai" (lanjut ke latihan berikutnya) dan "Lewati".
 * Setelah latihan terakhir, sesi ditandai selesai & dicatat ke Progres.
 */
@Composable
fun SessionScreen(exit: () -> Unit) {
    val session by SessionController.current.collectAsState()
    val s = session ?: return
    val catalog = remember { appKoin().get<ExerciseCatalog>() }
    val workouts = remember { appKoin().get<WorkoutRepository>() }

    val index by s.indexFlow.collectAsState()
    val finished by s.finishedFlow.collectAsState()
    var exercise by remember(s.currentExerciseId) { mutableStateOf<Exercise?>(null) }
    LaunchedEffect(s.currentExerciseId) {
        exercise = s.currentExerciseId?.let { catalog.getById(it) }
    }
    // Sesi selesai = latihan terakhir sudah dikerjakan.
    val done = finished || s.isFinished
    // Catat ke Progres tepat sekali ketika sesi selesai, lalu tutup sesi
    // (finishIfDone) supaya layar sesi tidak tertinggal dengan tombol "Lanjut".
    LaunchedEffect(done) {
        if (done) {
            val finishedSession = SessionController.finishIfDone() ?: s
            runCatching {
                workouts.addWorkout(
                    name = finishedSession.name,
                    dateIso = todayIso(),
                    programId = finishedSession.programId,
                    source = "session",
                    entriesJson = EntriesCodec.encode(finishedSession.entries),
                    totalSeconds = finishedSession.totalSeconds,
                )
            }
            exit()
        }
    }
    // Sesi selesai tidak dirender (mencegah frame terakhir menampilkan
    // "Lanjut ▶" pada index == total).
    if (done) return

    val current = s.current
    val ex = exercise
    Box(Modifier.fillMaxSize().background(Color(0xFF0B1420))) {
        if (ex != null) {
            ThreeDPlayer(
                model = remember(ex.id) { ex.toPlayerModel() },
                sex = PlayerSex.MALE,
                playing = true,
                speed = 1f,
                showMistake = null,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Bar atas: keluar sesi + nama + penghitung
        Row(
            Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xCC0B1420), Color.Transparent)))
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = { SessionController.close(); exit() }) {
                Text("✕", style = MaterialTheme.typography.titleLarge, color = LineWhite)
            }
            Column(Modifier.weight(1f)) {
                Text(s.name, style = MaterialTheme.typography.titleMedium, color = LineWhite, maxLines = 1)
                Text(Strings.sessionExerciseOf + " " + Strings.sessionCounter(s.completedCount, s.total),
                    style = MaterialTheme.typography.labelMedium, color = MutedText)
            }
        }

        // Panel bawah: nama latihan + resep + tombol Selesai/Lewati
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(CourtSurface.copy(alpha = 0.96f))
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                ExerciseNames.displayName(current?.exerciseId ?: ""),
                style = MaterialTheme.typography.titleLarge,
                color = LineWhite,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "${current?.sets ?: 0} ${Strings.sessionSets} × ${current?.repsOrSeconds ?: ""} · " +
                    "${current?.restSeconds ?: 0}s ${Strings.sessionRest}",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedText,
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(BallLime)
                        .clickable { SessionController.completeCurrent() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (index == s.total - 1) Strings.sessionFinish else Strings.sessionNext + "  ▶",
                        style = MaterialTheme.typography.titleMedium,
                        color = OnBall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Box(
                    Modifier
                        .weight(0.6f)
                        .height(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable { SessionController.skipCurrent() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        Strings.sessionSkip,
                        style = MaterialTheme.typography.titleSmall,
                        color = LineWhite,
                    )
                }
            }
        }
    }
}
