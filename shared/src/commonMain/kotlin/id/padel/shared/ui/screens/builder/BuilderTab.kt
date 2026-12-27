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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import id.padel.shared.data.ExerciseNames
import id.padel.shared.data.repo.WorkoutRecord
import id.padel.shared.di.appKoin
import id.padel.shared.domain.EntriesCodec
import id.padel.shared.domain.WorkoutEntry
import id.padel.shared.ui.builder.BuilderDraft
import id.padel.shared.ui.builder.BuilderPicker
import id.padel.shared.ui.components.BallButton
import id.padel.shared.domain.RepsSpec
import id.padel.shared.domain.RepsSpecCodec
import id.padel.shared.ui.navigation.PadelIcons
import id.padel.shared.ui.navigation.PadelTab
import id.padel.shared.ui.theme.OnBall
import id.padel.shared.ui.player.canPlay3d
import id.padel.shared.ui.strings.Strings
import id.padel.shared.ui.theme.BallLime
import id.padel.shared.ui.theme.NetLine
import kotlinx.coroutines.launch

/**
 * Tab Builder: susun latihan kustom dari draft (diisi dari Pustaka/Program),
 * edit sets/reps/rest per entry, simpan ke repo sebagai workout.
 * Setiap entry punya tombol "3D ▶" untuk menonton bentuk latihan.
 *
 * Alur (pola Hevy/Strong):
 *  - "＋ Tambah dari Pustaka" → pindah ke tab Pustaka dalam mode pilih.
 *  - Daftar "Latihan tersimpan": ▶ Mulai (play berurutan), Ubah, Hapus.
 *  - Baris draft bisa digeser ↑↓ untuk mengubah urutan.
 */
object BuilderTab {

    @Composable
    fun Content() {
        val workouts = remember { appKoin().get<id.padel.shared.data.repo.WorkoutRepository>() }
        val catalog = remember { appKoin().get<id.padel.shared.data.ExerciseCatalog>() }
        val navigator = LocalTabNavigator.current
        val libraryTab = PadelTab({ Strings.tabLibrary }, PadelIcons.Library) {
            id.padel.shared.ui.screens.library.LibraryTab.Content()
        }

        val draft by BuilderDraft.state.collectAsState()
        var name by remember { mutableStateOf(draft.name) }
        var dateIso by remember { mutableStateOf(draft.dateIso.ifBlank { todayIso() }) }
        var savedMsg by remember { mutableStateOf(false) }

        val scope = androidx.compose.runtime.rememberCoroutineScope()
        val records by remember { workouts.workouts() }.collectAsState(initial = emptyList())

        // Sinkronkan field teks saat draft diubah dari luar (Program / edit tersimpan).
        LaunchedEffect(draft.name) { if (draft.name != name) name = draft.name }
        LaunchedEffect(draft.dateIso) {
            if (draft.dateIso.isNotBlank() && draft.dateIso != dateIso) dateIso = draft.dateIso
        }

        val editingId = draft.editingId

        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        Strings.tabBuilder,
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.weight(1f),
                    )
                    if (editingId != null) {
                        Text(
                            "✕",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    BuilderDraft.clear()
                                    name = ""
                                    dateIso = todayIso()
                                    savedMsg = false
                                }
                                .padding(8.dp),
                        )
                    }
                }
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
                    onValueChange = { dateIso = it; BuilderDraft.setDate(it) },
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

                // CTA utama — selalu ada, baik saat draft kosong maupun berisi.
                BallButton(
                    label = Strings.builderAddFromLibrary,
                    onClick = {
                        BuilderPicker.start()
                        navigator.current = libraryTab
                    },
                    modifier = Modifier.fillMaxWidth(),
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
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp),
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
                            index = draft.entries.indexOfFirst { it.exerciseId == entry.exerciseId },
                            count = draft.entries.size,
                            onChange = { BuilderDraft.addOrUpdate(it) },
                            onRemove = { BuilderDraft.remove(entry.exerciseId) },
                            catalog = catalog,
                            onMoveUp = { BuilderDraft.moveUp(entry.exerciseId) },
                            onMoveDown = { BuilderDraft.moveDown(entry.exerciseId) },
                        )
                    }
                }

                // Daftar latihan tersimpan — hasil simpan terlihat & bisa diputar ulang.
                item(key = "saved-header") {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        Strings.builderSavedTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                }
                if (records.isEmpty()) {
                    item(key = "saved-empty") {
                        Text(
                            Strings.builderSavedEmpty,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    items(records, key = { it.id }) { record ->
                        val entries = remember(record.entriesJson) { EntriesCodec.decode(record.entriesJson) }
                        SavedWorkoutCard(
                            record = record,
                            catalog = catalog,
                            onStart = {
                                // Mulai sesi berjalan: latihan satu per satu.
                                id.padel.shared.ui.session.SessionController.start(record.name, entries)
                            },
                            onEdit = {
                                BuilderDraft.edit(
                                    id = record.id,
                                    name = record.name,
                                    dateIso = record.date,
                                    entries = EntriesCodec.decode(record.entriesJson),
                                )
                                savedMsg = false
                            },
                            onDelete = { workouts.deleteWorkout(record.id) },
                        )
                    }
                }
            }

            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BallButton(
                    label = Strings.builderSave,
                    onClick = {
                        if (draft.entries.isNotEmpty()) {
                            val entriesJson = EntriesCodec.encode(draft.entries)
                            val total = estimateSeconds(draft.entries)
                            val resolvedName = name.ifBlank { Strings.builderDefaultName }
                            if (editingId != null) {
                                workouts.updateWorkout(
                                    id = editingId,
                                    name = resolvedName,
                                    dateIso = dateIso,
                                    entriesJson = entriesJson,
                                    totalSeconds = total,
                                )
                            } else {
                                workouts.addWorkout(
                                    name = resolvedName,
                                    dateIso = dateIso,
                                    programId = null,
                                    source = "builder",
                                    entriesJson = entriesJson,
                                    totalSeconds = total,
                                )
                            }
                            BuilderDraft.clear()
                            name = ""
                            dateIso = todayIso()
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

/**
 * Buka latihan pertama yang klip 3D-nya tersedia dari workout tersimpan.
 * [playableId] = id latihan pertama yang lolos gate canPlay3d (dipilih di composable).
 */
private suspend fun startSaved(
    playableId: String?,
    catalog: id.padel.shared.data.ExerciseCatalog,
) {
    val firstId = playableId ?: return
    val exercise = catalog.getById(firstId) ?: return
    id.padel.shared.ui.player.PlayerController.open(exercise)
}

/** Kartu latihan tersimpan: ringkasan + ▶ Mulai / Ubah / Hapus. */
@Composable
private fun SavedWorkoutCard(
    record: WorkoutRecord,
    catalog: id.padel.shared.data.ExerciseCatalog,
    onStart: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val entryCount = remember(record.entriesJson) { EntriesCodec.decode(record.entriesJson).size }
    val minutes = remember(record.totalSeconds) { maxOf(1L, record.totalSeconds / 60) }

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            record.name,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            "${record.date} · " + Strings.builderSummaryLine(entryCount, minutes),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(BallLime)
                    .clickable(onClick = onStart)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    Strings.builderStart,
                    style = MaterialTheme.typography.labelLarge,
                    color = OnBall,
                    fontWeight = FontWeight.Bold,
                )
            }
            TextButton(onClick = onEdit) { Text(Strings.builderEdit) }
            TextButton(onClick = onDelete) {
                Text(Strings.builderDelete, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun EntryEditor(
    entry: WorkoutEntry,
    index: Int,
    count: Int,
    onChange: (WorkoutEntry) -> Unit,
    onRemove: () -> Unit,
    catalog: id.padel.shared.data.ExerciseCatalog,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
) {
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
        // Baris judul: urutan + nama + tombol 3D + geser ↑↓ + hapus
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
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            OrderButton("↑", enabled = index > 0, onClick = onMoveUp)
            OrderButton("↓", enabled = index < count - 1, onClick = onMoveDown)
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

/** Tombol kecil bulat untuk menggeser urutan entry (↑ / ↓). */
@Composable
private fun OrderButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(if (enabled) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
        )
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
