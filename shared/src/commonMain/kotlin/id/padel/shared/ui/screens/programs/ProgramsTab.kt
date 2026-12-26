package id.padel.shared.ui.screens.programs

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.padel.shared.data.ExerciseNames
import id.padel.shared.data.PadelProgram
import id.padel.shared.data.ProgramEntry
import id.padel.shared.data.padelPrograms
import id.padel.shared.ui.builder.BuilderDraft
import id.padel.shared.ui.components.BallButton
import id.padel.shared.domain.WorkoutEntry
import id.padel.shared.ui.screens.home.programName
import id.padel.shared.ui.screens.player.PlayerScreen
import id.padel.shared.ui.player.canPlay3d
import id.padel.shared.ui.strings.Strings
import id.padel.shared.ui.theme.BallLime
import id.padel.shared.ui.theme.NetLine

/**
 * Tab Program: 5 program padel hard-coded → detail sesi → "Mulai"
 * mengisi BuilderDraft untuk dilanjutkan di Builder.
 */
object ProgramsTab {

    @Composable
    fun Content() {
        var open by remember { mutableStateOf<PadelProgram?>(null) }
        open?.let { program ->
            ProgramDetail(program, onBack = { open = null })
        } ?: ProgramsList(onOpen = { open = it })
    }
}

@Composable
private fun ProgramsList(onOpen: (PadelProgram) -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(8.dp))
            Text(Strings.tabPrograms, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(12.dp))
        }
        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(padelPrograms(), key = { it.id }) { program ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onOpen(program) }
                        .padding(16.dp),
                ) {
                    Text(programName(program), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (Strings.language == id.padel.shared.data.repo.AppLanguage.INDONESIAN) {
                            program.descId
                        } else {
                            program.descEn
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${program.sessions.size} ${Strings.sessions} · ${program.level}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BallLime,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgramDetail(program: PadelProgram, onBack: () -> Unit) {
    val navigator = cafe.adriel.voyager.navigator.tab.LocalTabNavigator.current
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    "← " + Strings.back,
                    style = MaterialTheme.typography.labelLarge,
                    color = BallLime,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onBack)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                )
                Text(programName(program), style = MaterialTheme.typography.headlineMedium)
            }
            items(program.sessions) { session ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(16.dp),
                ) {
                    Text(
                        if (Strings.language == id.padel.shared.data.repo.AppLanguage.INDONESIAN) {
                            session.nameId
                        } else {
                            session.nameEn
                        },
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        "${session.exercises.size} ${Strings.exercisesCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    // Setiap latihan bisa langsung ditonton 3D: ketuk baris → pemain.
                    session.exercises.forEach { entry ->
                        ExerciseRow(entry = entry)
                        Spacer(Modifier.height(2.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    BallButton(label = "▶  " + Strings.startSession, onClick = {
                        BuilderDraft.setName(programName(program))
                        session.exercises.forEach {
                            BuilderDraft.addOrUpdate(
                                WorkoutEntry(
                                    exerciseId = it.exerciseId,
                                    sets = it.sets,
                                    repsOrSeconds = it.repsOrSeconds,
                                    restSeconds = it.restSeconds,
                                ),
                            )
                        }
                        // Langsung buka tab Builder agar user bisa edit & simpan
                        navigator.current = id.padel.shared.ui.navigation.PadelTab(
                            { Strings.tabBuilder },
                            id.padel.shared.ui.navigation.PadelIcons.Plus,
                        ) { id.padel.shared.ui.screens.builder.BuilderTab.Content() }
                    })
                }
            }
        }
    }
}

/** Baris latihan dalam sesi: ketuk → pemain 3D langsung terbuka (bila klip ada). */
@Composable
private fun ExerciseRow(entry: ProgramEntry) {
    var watch by remember { mutableStateOf<String?>(null) }
    val playable = canPlay3d(entry.exerciseId)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable { watch = entry.exerciseId }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(ExerciseNames.displayName(entry.exerciseId), style = MaterialTheme.typography.bodyMedium)
            Text(
                "${entry.sets} × ${entry.repsOrSeconds} · ${entry.restSeconds}s",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (playable) {
            Text(
                "3D ▶",
                style = MaterialTheme.typography.labelSmall,
                color = BallLime,
                fontWeight = FontWeight.Bold,
            )
        }
    }
    // hanya bisa dibuka bila klip tersedia
    if (!playable) return

    val watchId = watch
    if (watchId != null) {
        val catalog = remember { id.padel.shared.di.appGet<id.padel.shared.data.ExerciseCatalog>() }
        var exercise by remember(watchId) { mutableStateOf<id.padel.shared.data.model.Exercise?>(null) }
        androidx.compose.runtime.LaunchedEffect(watchId) {
            exercise = catalog.getById(watchId)
        }
        androidx.compose.runtime.LaunchedEffect(exercise) {
            exercise?.let { id.padel.shared.ui.player.PlayerController.open(it) }
        }
        watch = null
    }
}