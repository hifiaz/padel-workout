package id.padel.shared.ui.screens.builder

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.padel.shared.data.ExerciseNames
import id.padel.shared.di.appKoin
import id.padel.shared.domain.EntriesCodec
import id.padel.shared.domain.WorkoutEntry
import id.padel.shared.ui.builder.BuilderDraft
import id.padel.shared.ui.components.BallButton
import id.padel.shared.domain.RepsSpec
import id.padel.shared.domain.RepsSpecCodec
import id.padel.shared.ui.theme.OnBall
import id.padel.shared.ui.player.canPlay3d
import id.padel.shared.ui.screens.player.PlayerScreen
import id.padel.shared.ui.strings.Strings
import id.padel.shared.ui.theme.BallLime
import id.padel.shared.ui.theme.NetLine

/**
 * Tab Builder: susun latihan kustom dari draft (diisi dari Library/Program),
 * edit sets/reps/rest per entry, simpan ke repo sebagai workout.
 * Setiap entry punya tombol "3D ▶" untuk menonton bentuk latihan.
 */
object BuilderTab {

    @Composable
    fun Content() {
        val workouts = remember { appKoin().get<id.padel.shared.data.repo.WorkoutRepository>() }
        val draft by BuilderDraft.state.collectAsState()
        var name by remember(draft.name) { mutableStateOf(draft.name) }
        var dateIso by remember { mutableStateOf(todayIso()) }
        var savedMsg by remember { mutableStateOf(false) }

        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Spacer(Modifier.height(8.dp))
                Text(Strings.tabBuilder, style = MaterialTheme.typography.headlineMedium)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; BuilderDraft.setName(it) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(Strings.builderName) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BallLime,
                        unfocusedBorderColor = NetLine,
                    ),
                )
                OutlinedTextField(
                    value = dateIso,
                    onValueChange = { dateIso = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(Strings.builderDate) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BallLime,
                        unfocusedBorderColor = NetLine,
                    ),
                )

                Text(
                    Strings.builderHelp,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (draft.entries.isEmpty()) {
                    Text(
                        Strings.builderEmpty,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            LazyColumn(
                Modifier.weight(1f).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(draft.entries, key = { it.exerciseId }) { entry ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        EntryEditor(
                            entry = entry,
                            onChange = { BuilderDraft.addOrUpdate(it) },
                            onRemove = { BuilderDraft.remove(entry.exerciseId) },
                        )
                    }
                }
            }

            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BallButton(
                    label = Strings.builderSave,
                    onClick = {
                        if (draft.entries.isNotEmpty()) {
                            workouts.addWorkout(
                                name = name.ifBlank { Strings.builderDefaultName },
                                dateIso = dateIso,
                                programId = null,
                                source = "builder",
                                entriesJson = EntriesCodec.encode(draft.entries),
                                totalSeconds = estimateSeconds(draft.entries),
                            )
                            BuilderDraft.clear()
                            name = ""
                            savedMsg = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                if (savedMsg) {
                    Text(
                        Strings.builderSaved,
                        style = MaterialTheme.typography.labelLarge,
                        color = BallLime,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun EntryEditor(entry: WorkoutEntry, onChange: (WorkoutEntry) -> Unit, onRemove: () -> Unit) {
    var watch by remember { mutableStateOf<String?>(null) }
    val playable = canPlay3d(entry.exerciseId)
    val indonesian = Strings.language == id.padel.shared.data.repo.AppLanguage.INDONESIAN

    val spec = remember(entry.exerciseId, entry.repsOrSeconds) { RepsSpecCodec.parse(entry.repsOrSeconds) }

    fun update(spec: RepsSpec, sets: Int, rest: Int) {
        onChange(
            entry.copy(
                sets = sets.coerceIn(1, 10),
                repsOrSeconds = RepsSpecCodec.format(spec, indonesian),
                restSeconds = rest.coerceIn(0, 300),
            ),
        )
    }

    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Baris judul: nama + tombol 3D + hapus
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                ExerciseNames.displayName(entry.exerciseId),
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            if (playable) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { watch = entry.exerciseId }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text("3D ▶", style = MaterialTheme.typography.labelSmall, color = BallLime, fontWeight = FontWeight.Bold)
                }
            }
            TextButton(onClick = onRemove) { Text(Strings.builderRemove) }
        }

        // 1) Berapa set?
        StepperRow(
            question = Strings.builderSetsQuestion,
            hint = Strings.builderSetsHint,
            value = entry.sets,
            onValue = { update(spec, it, entry.restSeconds) },
            min = 1, max = 10, step = 1,
        )

        // 2) Hitungan atau waktu + jumlah + per sisi
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ModeChip(Strings.builderModeCount, selected = !spec.timed) { update(spec.copy(timed = false), entry.sets, entry.restSeconds) }
            ModeChip(Strings.builderModeTimed, selected = spec.timed) { update(spec.copy(timed = true), entry.sets, entry.restSeconds) }
            ModeChip(Strings.builderPerSide, selected = spec.perSide) { update(spec.copy(perSide = !spec.perSide), entry.sets, entry.restSeconds) }
        }
        StepperRow(
            question = if (spec.timed) Strings.builderTimeQuestion else Strings.builderCountQuestion,
            value = spec.amount,
            onValue = { update(spec.copy(amount = it), entry.sets, entry.restSeconds) },
            min = 1, max = 120, step = 1,
            unit = RepsSpecCodec.unitLabel(spec, indonesian),
        )

        // 3) Istirahat antar set
        StepperRow(
            question = Strings.builderRestQuestion,
            hint = Strings.builderRestHint,
            value = entry.restSeconds,
            onValue = { update(spec, entry.sets, it) },
            min = 0, max = 300, step = 15,
            unit = if (indonesian) "detik" else "sec",
        )

        // Ringkasan awam, satu kalimat
        Text(
            Strings.builderSummary(entry.sets, spec.amount, spec.timed, entry.restSeconds),
            style = MaterialTheme.typography.labelLarge,
            color = BallLime,
            fontWeight = FontWeight.SemiBold,
        )
    }

    val watchId = watch
    if (watchId != null) {
        val catalog = remember { appKoin().get<id.padel.shared.data.ExerciseCatalog>() }
        var exercise by remember(watchId) { mutableStateOf<id.padel.shared.data.model.Exercise?>(null) }
        androidx.compose.runtime.LaunchedEffect(watchId) {
            exercise = catalog.getById(watchId)
        }
        exercise?.let { ex ->
            androidx.compose.runtime.LaunchedEffect(ex) {
                id.padel.shared.ui.player.PlayerController.open(ex)
            }
            watch = null
        }
    }
}

/** Baris stepper: pertanyaan + hint + tombol − / nilai / +. */
@Composable
private fun StepperRow(
    question: String,
    value: Int,
    onValue: (Int) -> Unit,
    min: Int,
    max: Int,
    step: Int,
    hint: String? = null,
    unit: String? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        if (hint != null) {
            Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StepButton("−", enabled = value > min) { onValue((value - step).coerceAtLeast(min)) }
            Box(
                Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (unit != null) "$value $unit" else value.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            StepButton("+", enabled = value < max) { onValue((value + step).coerceAtMost(max)) }
        }
    }
}

@Composable
private fun StepButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (enabled) BallLime else MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = if (enabled) OnBall else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ModeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) BallLime else MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = if (selected) OnBall else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Estimasi total detik: sets × (45 dtk latihan + rest). */
internal fun estimateSeconds(entries: List<WorkoutEntry>): Long =
    entries.sumOf { it.sets.toLong() * (45L + it.restSeconds) }
