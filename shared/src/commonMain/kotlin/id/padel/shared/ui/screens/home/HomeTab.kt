package id.padel.shared.ui.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.TabOptions
import id.padel.shared.data.PadelProgram
import id.padel.shared.data.padelPrograms
import id.padel.shared.data.repo.PlayerLevel
import id.padel.shared.data.repo.SettingsRepository
import id.padel.shared.domain.WorkoutEntry
import id.padel.shared.ui.builder.BuilderDraft
import id.padel.shared.ui.navigation.PadelIcons
import id.padel.shared.ui.navigation.PadelTab
import id.padel.shared.ui.screens.builder.BuilderTab
import id.padel.shared.ui.strings.Strings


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
    val scroll = rememberScrollState()

    Column(
        Modifier.fillMaxSize().verticalScroll(scroll).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = Strings.greetingMorning,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )

        // Akses cepat latihan hari ini = program rekomendasi sesuai level
        Text(Strings.recommendedProgram, style = MaterialTheme.typography.titleMedium)
        val recommended = remember(level) {
            val lvId = when (level) {
                PlayerLevel.BEGINNER -> "Pemula"
                PlayerLevel.INTERMEDIATE -> "Menengah"
                PlayerLevel.ADVANCED -> "Lanjut"
            }
            padelPrograms().firstOrNull { it.level == lvId }
                ?: padelPrograms().first()
        }
        ProgramCard(recommended, onClick = {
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

        // Pilih level
        Text(Strings.chooseLevel, style = MaterialTheme.typography.titleMedium)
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

        Text(Strings.programsTitle, style = MaterialTheme.typography.titleMedium)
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
private fun ProgramCard(program: PadelProgram, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    Card(
        modifier = modifier.fillMaxWidth().let { m -> if (onClick != null) m.clickable { onClick() } else m },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(programName(program), fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "${program.sessions.size} ${Strings.sessions} · ${program.level}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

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
