package id.padel.shared.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.padel.shared.AppInfo
import id.padel.shared.data.repo.AppLanguage
import id.padel.shared.data.repo.PlayerLevel
import id.padel.shared.data.repo.SettingsRepository
import id.padel.shared.di.appGet
import id.padel.shared.ui.components.CourtCard
import id.padel.shared.ui.components.SectionHeader
import id.padel.shared.ui.platform.DailyReminder
import id.padel.shared.ui.platform.UrlPending
import androidx.compose.foundation.layout.Row
import id.padel.shared.ui.strings.Strings

/**
 * Halaman Pengaturan penuh: bahasa, level, tentang aplikasi.
 * Dibuka dari ikon gerigi di Beranda; menutupi bottom bar.
 */
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val settings = remember { appGet<SettingsRepository>() }
    val language by settings.language.collectAsState()
    val level by settings.level.collectAsState()
    val reminderOn by settings.reminderEnabled.collectAsState()
    val (reminderHour, reminderMinute) = settings.reminderHourMinute.collectAsState().value
    var editingTime by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(scroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            "←  " + Strings.back,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.clickable(onClick = onBack).padding(vertical = 4.dp),
        )
        Text(Strings.settingsTitle, style = MaterialTheme.typography.headlineMedium)

        // Bahasa
        SectionHeader(Strings.settingsLanguageSection)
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

        // Level
        SectionHeader(Strings.settingsLevelSection)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            PlayerLevel.entries.forEachIndexed { i, lv ->
                SegmentedButton(
                    selected = level == lv,
                    onClick = { settings.setLevel(lv) },
                    shape = SegmentedButtonDefaults.itemShape(i, PlayerLevel.entries.size),
                    label = { Text(levelLabelFor(lv)) },
                )
            }
        }

        // Pengingat harian (lokal, tanpa server)
        SectionHeader(Strings.reminderSection)
        CourtCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    Strings.reminderEnable,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = reminderOn,
                    onCheckedChange = { on ->
                        if (on) {
                            DailyReminder.requestPermission { granted ->
                                if (granted) {
                                    settings.setReminder(true, reminderHour, reminderMinute)
                                    DailyReminder.schedule(reminderHour, reminderMinute)
                                }
                            }
                        } else {
                            settings.setReminder(false, reminderHour, reminderMinute)
                            DailyReminder.cancel()
                        }
                    },
                )
            }
            if (reminderOn) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${Strings.reminderTimeLabel}: ${Strings.reminderAt(reminderHour, reminderMinute)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { editingTime = true }) {
                        Text(Strings.settingsTimeChange)
                    }
                }
            }
        }
        if (editingTime) {
            TimePickerDialog(
                hour = reminderHour,
                minute = reminderMinute,
                onDismiss = { editingTime = false },
                onConfirm = { h, m ->
                    settings.setReminder(reminderOn, h, m)
                    if (reminderOn) DailyReminder.schedule(h, m)
                    editingTime = false
                },
            )
        }

        // Tentang
        SectionHeader(Strings.settingsAboutTitle)
        CourtCard {
            Text(
                Strings.appName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                Strings.appVersionLabel(AppInfo.VERSION),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                Strings.settingsPrivacy,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { UrlPending.open(AppInfo.PRIVACY_URL) }
                    .padding(vertical = 8.dp),
            )
            Text(
                Strings.settingsSource,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { UrlPending.open(AppInfo.SOURCE_URL) }
                    .padding(vertical = 8.dp),
            )
        }
    }
}

private fun levelLabelFor(level: PlayerLevel): String = when (level) {
    PlayerLevel.BEGINNER -> Strings.levelBeginner
    PlayerLevel.INTERMEDIATE -> Strings.levelIntermediate
    PlayerLevel.ADVANCED -> Strings.levelAdvanced
}


@Composable
private fun TimePickerDialog(
    hour: Int,
    minute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
) {
    var h by remember { mutableStateOf(hour.coerceIn(0, 23)) }
    var m by remember { mutableStateOf(minute.coerceIn(0, 59)) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(Strings.reminderTimeLabel) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Strings.settingsHour, Modifier.weight(1f))
                    TextButton(onClick = { h = (h + 23) % 24 }) { Text("−") }
                    Text(
                        if (h < 10) "0$h" else "$h",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = { h = (h + 1) % 24 }) { Text("+") }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Strings.settingsMinute, Modifier.weight(1f))
                    TextButton(onClick = { m = (m + 55) % 60 }) { Text("−") }
                    Text(
                        if (m < 10) "0$m" else "$m",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = { m = (m + 5) % 60 }) { Text("+") }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(h, m) }) { Text(Strings.settingsOk) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(Strings.back) }
        },
    )
}
