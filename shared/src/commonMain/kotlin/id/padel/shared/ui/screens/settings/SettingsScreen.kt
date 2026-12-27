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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import id.padel.shared.ui.platform.UrlPending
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
