package id.padel.shared.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import app.talktofit.exerciseplayer.ExerciseLibrary
import app.talktofit.exerciseplayer.ExercisePlayer
import app.talktofit.exerciseplayer.ExerciseSex
import app.talktofit.exerciseplayer.ExerciseTheme
import app.talktofit.exerciseplayer.Exercise

/**
 * Pemain 3D Android: composable [ExercisePlayer] dari AAR TalktoFit.
 * Butuh API 31+ & GLES3; di bawah itu (atau saat onError) jatuh ke WebView.
 */
@Composable
actual fun ThreeDPlayer(
    model: PlayerModel,
    sex: PlayerSex,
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
        playing = true,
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

@Composable
private fun WebPlayerFallback(model: PlayerModel, sex: PlayerSex, modifier: Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Web fallback: ${PlayerModel.webUrl(model, sex)}")
    }
}
