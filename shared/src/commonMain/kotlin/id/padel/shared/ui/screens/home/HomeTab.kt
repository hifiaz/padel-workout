package id.padel.shared.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import id.padel.shared.data.DailyTips
import id.padel.shared.data.PadelProgram
import id.padel.shared.data.padelPrograms
import id.padel.shared.data.repo.AppLanguage
import id.padel.shared.data.repo.PlayerLevel
import id.padel.shared.data.repo.SettingsRepository
import id.padel.shared.data.repo.WorkoutRepository
import id.padel.shared.data.repo.WorkoutRecord
import id.padel.shared.di.appGet
import id.padel.shared.domain.EntriesCodec
import id.padel.shared.domain.WorkoutEntry
import id.padel.shared.ui.components.BallButton
import id.padel.shared.ui.components.CourtCard
import id.padel.shared.ui.components.SectionHeader
import id.padel.shared.ui.navigation.PadelIcons
import id.padel.shared.ui.navigation.PadelTabs
import id.padel.shared.ui.screens.programs.ProgramsNav
import id.padel.shared.ui.session.SessionController
import id.padel.shared.domain.StreakLogic
import id.padel.shared.ui.components.StreakCard
import id.padel.shared.ui.components.TipCard
import id.padel.shared.ui.screens.builder.todayIso
import id.padel.shared.ui.strings.Strings
import id.padel.shared.ui.theme.BallLime
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * State navigasi Beranda yang harus terbaca dari AppRoot
 * (halaman Pengaturan menutupi bottom bar, jadi state-nya di luar tab).
 */
object HomeNav {
    private val _settingsOpen = MutableStateFlow(false)
    val settingsOpen = _settingsOpen

    fun openSettings() { _settingsOpen.value = true }
    fun closeSettings() { _settingsOpen.value = false }
}

/** Tab Beranda: latihan hari ini, lanjutkan, akses cepat, daftar program. */
object HomeTab : Tab {

    override val options: TabOptions
        @Composable get() = TabOptions(index = 0u, title = "Home")

    @Composable
    override fun Content() = HomeContent(onOpenSettings = { HomeNav.openSettings() })
}

@Composable
fun HomeContent(onOpenSettings: () -> Unit = { HomeNav.openSettings() }) {
    val settings = remember { appGet<SettingsRepository>() }
    val workouts = remember { appGet<WorkoutRepository>() }
    val navigator = LocalTabNavigator.current
    val level by settings.level.collectAsState()
    val language by settings.language.collectAsState()
    val records by workouts.workouts().collectAsState(initial = emptyList())
    // Sinkronkan Strings dengan pilihan bahasa yang tersimpan
    LaunchedEffect(language) { Strings.language = language }
    val scroll = rememberScrollState()

    Column(
        Modifier.fillMaxSize().verticalScroll(scroll).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header: sapaan + nama app; gerigi → Pengaturan
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = greetingForToday(),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = Strings.appName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BallLime,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenSettings),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    PadelIcons.Settings,
                    contentDescription = Strings.settingsTitle,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(26.dp),
                )
            }
        }

        // Streak harian
        val today = todayIso()
        val streak = remember(records, today) { StreakLogic.summarize(records.map { it.date }, today) }
        StreakCard(streak, Modifier.padding(bottom = 4.dp))

        // Latihan hari ini = program rekomendasi sesuai level; ▶ lanjut hari ke-N
        SectionHeader(Strings.todayWorkout)
        val recommended = remember(level) { HomeLogic.recommendedFor(level) }
        val next = remember(recommended, records) { HomeLogic.nextSession(recommended, records) }
        TodayCard(
            program = recommended,
            next = next,
            onStart = { startProgramSession(recommended, next.sessionIndex) },
            onSeeAll = { navigator.current = PadelTabs.programs },
        )

        // Kartu Lanjutkan: riwayat terakhir bila ada
        val latest = HomeLogic.latestWorkout(records)
        if (latest != null) {
            SectionHeader(Strings.resumeTitle)
            ResumeCard(record = latest, onClick = { startWorkoutRecord(latest) })
        }

        // Tips harian
        TipCard(
            tip = DailyTips.tipFor(today),
            indonesian = Strings.language == AppLanguage.INDONESIAN,
            modifier = Modifier.padding(bottom = 12.dp),
        )

        // Akses cepat: Pustaka & Program
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickCard(
                title = Strings.quickLibrary,
                subtitle = Strings.quickLibrarySub(LIBRARY_COUNT),
                modifier = Modifier.weight(1f),
                onClick = { navigator.current = PadelTabs.library },
            )
            QuickCard(
                title = Strings.quickPrograms,
                subtitle = Strings.quickProgramsSub(padelPrograms().size),
                modifier = Modifier.weight(1f),
                onClick = { navigator.current = PadelTabs.programs },
            )
        }

        // Program Padel: 3 teratas, sisanya lewat tab Program
        SectionHeader(Strings.programsTitle)
        padelPrograms().take(3).forEach { p ->
            ProgramRow(p, onClick = {
                ProgramsNav.open(p.id)
                navigator.current = PadelTabs.programs
            })
        }
        Text(
            Strings.seeAllPrograms,
            style = MaterialTheme.typography.labelLarge,
            color = BallLime,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable { navigator.current = PadelTabs.programs }
                .padding(horizontal = 8.dp, vertical = 6.dp),
        )
    }
}

private const val LIBRARY_COUNT = 680

private fun startProgramSession(program: PadelProgram, sessionIndex: Int = 0) {
    val session = program.sessions.getOrNull(sessionIndex) ?: program.sessions.firstOrNull() ?: return
    val sessionName = if (Strings.language == AppLanguage.INDONESIAN) session.nameId else session.nameEn
    SessionController.start(
        name = programName(program) + " — " + sessionName,
        entries = session.exercises.map {
            WorkoutEntry(
                exerciseId = it.exerciseId,
                sets = it.sets,
                repsOrSeconds = it.repsOrSeconds,
                restSeconds = it.restSeconds,
            )
        },
        programId = program.id,
    )
}

private fun startWorkoutRecord(record: WorkoutRecord) {
    val entries = EntriesCodec.decode(record.entriesJson)
    if (entries.isNotEmpty()) SessionController.start(record.name, entries, record.programId)
}

@Composable
private fun TodayCard(program: PadelProgram, next: NextSession, onStart: () -> Unit, onSeeAll: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(programName(program), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "${program.sessions.size} ${Strings.sessions} · ${program.level}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val startLabel = if (next.dayNumber <= 1) Strings.startNow else Strings.continueDay(next.dayNumber)
                BallButton(label = "▶ " + startLabel, onClick = onStart)
                Spacer(Modifier.width(4.dp))
                TextButton(onClick = onSeeAll) { Text(Strings.seeAllPrograms) }
            }
        }
    }
}

@Composable
private fun ResumeCard(record: WorkoutRecord, onClick: () -> Unit) {
    val count = remember(record.entriesJson) { EntriesCodec.decode(record.entriesJson).size }
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    Strings.resumeLast(record.name),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "${record.date} · $count ${Strings.exercisesCount}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(BallLime),
                contentAlignment = Alignment.Center,
            ) {
                Text("▶", color = id.padel.shared.ui.theme.OnBall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun QuickCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    CourtCard(modifier.clickable(onClick = onClick)) {
        Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = BallLime)
        Spacer(Modifier.height(2.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ProgramRow(program: PadelProgram, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(programName(program), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "${program.sessions.size} ${Strings.sessions} · ${program.level}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text("›", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

internal fun greetingForToday(): String {
    val hour = nowHour24()
    return when (hour) {
        in 4..10 -> Strings.greetingMorning
        in 11..14 -> Strings.greetingAfternoon
        else -> Strings.greetingEvening
    }
}

/** Jam saat ini (0-23), implementasi per-platform. */
internal expect fun nowHour24(): Int

internal fun programName(program: PadelProgram): String =
    if (Strings.language == id.padel.shared.data.repo.AppLanguage.INDONESIAN) {
        program.nameId
    } else {
        program.nameEn
    }

internal fun levelLabel(level: PlayerLevel): String = when (level) {
    PlayerLevel.BEGINNER -> Strings.levelBeginner
    PlayerLevel.INTERMEDIATE -> Strings.levelIntermediate
    PlayerLevel.ADVANCED -> Strings.levelAdvanced
}
