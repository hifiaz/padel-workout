package id.padel.shared.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.talktofit.exerciseplayer.ExerciseLibrary
import app.talktofit.exerciseplayer.ExercisePlayer
import app.talktofit.exerciseplayer.ExerciseSex
import app.talktofit.exerciseplayer.ExerciseTheme
import app.talktofit.exerciseplayer.Exercise
import id.padel.shared.ui.platform.UrlPending

/**
 * Pemain 3D Android: composable [ExercisePlayer] dari AAR TalktoFit.
 * Butuh API 31+ & GLES3; di bawah itu (atau saat onError) jatuh ke WebView.
 */
@Composable
actual fun ThreeDPlayer(
    model: PlayerModel,
    sex: PlayerSex,
    playing: Boolean,
    speed: Float,
    showMistake: PlayerMistake?,
    modifier: Modifier,
) {
    val context = LocalContext.current
    var useWeb by remember { mutableStateOf(Build.VERSION.SDK_INT < 31) }
    var webSex by remember { mutableStateOf(sex) }

    if (useWeb) {
        WebPlayerFallback(model, webSex, modifier)
        return
    }

    val library = remember { ExerciseLibrary(context.assets, "data") }
    val aarExercise = remember(model.id) {
        runCatching { library.exercises() }.getOrNull()
            ?.firstOrNull { it.id == model.id }
    }
    if (aarExercise == null) {
        // Klip tidak di-bundle -> tawarkan versi web
        Box(modifier, contentAlignment = Alignment.Center) {
            WebPlayerFallback(model, webSex, Modifier)
        }
        return
    }

    ExercisePlayer(
        exercise = aarExercise,
        library = library,
        modifier = modifier,
        sex = when (sex) {
            PlayerSex.MALE -> ExerciseSex.MALE
            PlayerSex.FEMALE -> ExerciseSex.FEMALE
        },
        playing = playing,
        speed = speed,
        frame = null,
        mistake = showMistake?.let { Exercise.Mistake(it.id, it.label, it.region) },
        wrong = showMistake != null,
        muscle = null,
        theme = ExerciseTheme.DARK,
        accent = Color(0xFF3DDC84),
        onMuscle = {},
        onFrame = {},
        onError = { useWeb = true },
    )
}

/**
 * Android: klip 3D tersedia bila file <id>-<sex>.bin ada di assets/data.
 * Cek berdasar nama file (murah, tanpa load klip).
 */
@Composable
actual fun canPlay3d(exerciseId: String): Boolean {
    val context = LocalContext.current
    return remember(exerciseId) {
        if (Build.VERSION.SDK_INT < 31) return@remember false
        runCatching {
            context.assets.list("data/clips")?.contains("$exerciseId-male.bin") == true ||
                context.assets.list("data/clips")?.contains("$exerciseId-female.bin") == true
        }.getOrDefault(false)
    }
}

/** Klip kelamin tersedia di assets? (female hanya subset) */
@Composable
actual fun canPlaySex(exerciseId: String, sex: PlayerSex): Boolean {
    val context = LocalContext.current
    return remember(exerciseId, sex) {
        if (Build.VERSION.SDK_INT < 31) return@remember false
        val suffix = if (sex == PlayerSex.FEMALE) "female" else "male"
        runCatching {
            context.assets.list("data/clips")?.contains("$exerciseId-$suffix.bin") == true
        }.getOrDefault(false)
    }
}

@Composable
private fun WebPlayerFallback(model: PlayerModel, sex: PlayerSex, modifier: Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "Preview 3D latihan ini tersedia di web",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = {
                UrlPending.open(PlayerModel.webUrl(model, sex))
            }) {
                Text("Buka di browser")
            }
        }
    }
}
