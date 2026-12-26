package id.padel.shared.ui.screens.programs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.padel.shared.data.PadelProgram
import id.padel.shared.data.padelPrograms
import id.padel.shared.ui.builder.BuilderDraft
import id.padel.shared.domain.WorkoutEntry
import id.padel.shared.ui.screens.home.programName
import id.padel.shared.ui.strings.Strings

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
    LazyColumn(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(padelPrograms(), key = { it.id }) { program ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpen(program) },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(programName(program), fontWeight = FontWeight.Bold)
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
                    Text(
                        "${program.sessions.size} ${Strings.sessions} · ${program.level}",
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgramDetail(program: PadelProgram, onBack: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            TextButton(onClick = onBack) { Text("← ${Strings.programsTitle}") }
            Text(programName(program), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        items(program.sessions) { session ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        if (Strings.language == id.padel.shared.data.repo.AppLanguage.INDONESIAN) {
                            session.nameId
                        } else {
                            session.nameEn
                        },
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "${session.exercises.size} ${Strings.exercisesCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    session.exercises.forEach { entry ->
                        ListItem(
                            headlineContent = { Text(entry.exerciseId) },
                            supportingContent = {
                                Text("${entry.sets} × ${entry.repsOrSeconds} · ${entry.restSeconds}s")
                            },
                        )
                    }
                    TextButton(onClick = {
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
                        onBack()
                    }) { Text(Strings.startSession) }
                }
            }
        }
    }
}
