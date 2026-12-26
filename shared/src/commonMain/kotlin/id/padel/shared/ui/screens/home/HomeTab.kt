package id.padel.shared.ui.screens.home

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.TabOptions
import id.padel.shared.data.PadelProgram
import id.padel.shared.data.padelPrograms
import id.padel.shared.data.repo.AppLanguage
import id.padel.shared.data.repo.PlayerLevel
import id.padel.shared.data.repo.SettingsRepository
import id.padel.shared.domain.WorkoutEntry
import id.padel.shared.ui.builder.BuilderDraft
import id.padel.shared.ui.components.SectionHeader
import id.padel.shared.ui.navigation.PadelIcons
import id.padel.shared.ui.navigation.PadelTab
import id.padel.shared.ui.screens.builder.BuilderTab
import id.padel.shared.ui.strings.Strings
import id.padel.shared.ui.theme.BallLime
import id.padel.shared.ui.theme.OnBall


/** Tab Home: dashboard progres, level, akses cepat, rekomendasi. */
object HomeTab : Tab {

    override val options: TabOptions
        @Composable get() = TabOptions(index = 0u, title = "Home")
    @Composable
    override fun Content() = HomeContent()
}

@Composable
fun HomeContent() {
    val settings = remember { id.padel.shared.di.appGet<SettingsRepository>() }
    val navigator = LocalTabNavigator.current
    val builderTab = PadelTab({ Strings.tabBuilder }, PadelIcons.Plus) { BuilderTab.Content() }
    val level by settings.level.collectAsState()
    val language by settings.language.collectAsState()
    // Sinkronkan Strings dengan pilihan bahasa yang tersimpan
    LaunchedEffect(language) { Strings.language = language }
    val scroll = rememberScrollState()

    Column(
        Modifier.fillMaxSize().verticalScroll(scroll).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Identitas: sapaan besar + subjudul net
        Column {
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

        // Akses cepat latihan hari ini = program rekomendasi sesuai level
        SectionHeader(Strings.recommendedProgram)
        val recommended = remember(level) {
            val lvId = when (level) {
                PlayerLevel.BEGINNER -> "Pemula"
                PlayerLevel.INTERMEDIATE -> "Menengah"
                PlayerLevel.ADVANCED -> "Lanjut"
            }
            padelPrograms().firstOrNull { it.level == lvId }
                ?: padelPrograms().first()
        }
        ProgramCard(recommended, highlighted = true, onClick = {
            BuilderDraft.setName(programName(recommended))
            recommended.sessions.firstOrNull()?.exercises?.forEach {
                BuilderDraft.addOrUpdate(
                    WorkoutEntry(
                        exerciseId = it.exerciseId,
                        sets = it.sets,
                        repsOrSeconds = it.repsOrSeconds,
                        restSeconds = it.restSeconds,
                    ),
                )
            }
            navigator.current = builderTab
        })

        // Pilih bahasa (Indonesia / English)
        SectionHeader(Strings.languageSetting)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf(AppLanguage.INDONESIAN, AppLanguage.ENGLISH).forEachIndexed { i, lang ->
                SegmentedButton(
                    selected = language == lang,
                    onClick = { settings.setLanguage(lang) },
                    shape = SegmentedButtonDefaults.itemShape(i, 2),
                    label = { Text(if (lang == AppLanguage.INDONESIAN) Strings.languageId else Strings.languageEn) },
                )
            }
        }

        // Pilih level
        SectionHeader(Strings.chooseLevel)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            PlayerLevel.entries.forEachIndexed { i, lv ->
                SegmentedButton(
                    selected = level == lv,
                    onClick = { settings.setLevel(lv) },
                    shape = SegmentedButtonDefaults.itemShape(i, PlayerLevel.entries.size),
                    label = { Text(levelLabel(lv)) },
                )
            }
        }

        SectionHeader(Strings.programsTitle)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(padelPrograms()) { p ->
                ProgramCard(p, Modifier.width(280.dp), onClick = {
                    BuilderDraft.setName(programName(p))
                    p.sessions.firstOrNull()?.exercises?.forEach {
                        BuilderDraft.addOrUpdate(
                            WorkoutEntry(
                                exerciseId = it.exerciseId,
                                sets = it.sets,
                                repsOrSeconds = it.repsOrSeconds,
                                restSeconds = it.restSeconds,
                            ),
                        )
                    }
                    navigator.current = builderTab
                })
            }
        }
    }
}

@Composable
private fun ProgramCard(
    program: PadelProgram,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    Card(
        modifier = modifier.fillMaxWidth().let { m -> if (onClick != null) m.clickable { onClick() } else m },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(programName(program), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "${program.sessions.size} ${Strings.sessions} · ${program.level}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (highlighted) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(BallLime)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    ) {
                        Text(
                            "▶ " + Strings.startNow,
                            style = MaterialTheme.typography.labelMedium,
                            color = OnBall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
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
