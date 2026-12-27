package id.padel.shared.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.TabNavigator
import id.padel.shared.di.appKoin
import id.padel.shared.data.repo.SettingsRepository
import id.padel.shared.ui.navigation.PadelIcons
import id.padel.shared.ui.navigation.PadelTab
import id.padel.shared.ui.navigation.PadelTabs
import id.padel.shared.ui.platform.LaunchedUrlWatcher
import id.padel.shared.ui.player.PlayerController
import id.padel.shared.ui.screens.player.PlayerOverlay
import id.padel.shared.ui.screens.home.HomeNav
import id.padel.shared.ui.screens.home.HomeTab
import id.padel.shared.ui.screens.settings.SettingsScreen
import id.padel.shared.ui.screens.library.LibraryTab
import id.padel.shared.ui.screens.onboarding.OnboardingScreen
import id.padel.shared.ui.screens.progress.ProgressTab
import id.padel.shared.ui.screens.programs.ProgramsTab
import id.padel.shared.ui.strings.Strings

/**
 * Root aplikasi: onboarding sekali di awal, lalu TabNavigator Voyager dengan
 * 4 tab (Home/Library/Programs/Progress) + bottom bar polos
 * (ikon + label, tanpa pill indikator).
 */
@Composable
fun AppRoot() {
    val settings = remember { appKoin().get<SettingsRepository>() }
    val language by settings.language.collectAsState()
    androidx.compose.runtime.LaunchedEffect(language) { Strings.language = language }
    val onboarded by settings.onboarded.collectAsState()
    val reminderOn by settings.reminderEnabled.collectAsState()
    val reminderTime by settings.reminderHourMinute.collectAsState()
    // Pasang ulang pengingat harian setelah app dibuka (alarm hilang saat reboot).
    androidx.compose.runtime.LaunchedEffect(onboarded, reminderOn, reminderTime) {
        if (onboarded && reminderOn) {
            id.padel.shared.ui.platform.DailyReminder.schedule(reminderTime.first, reminderTime.second)
        }
    }

    if (!onboarded) {
        OnboardingScreen(onDone = { settings.setOnboarded() })
        return
    }

    TabNavigator(PadelTabs.home) { navigator ->
        LaunchedUrlWatcher()
        val settingsOpen by HomeNav.settingsOpen.collectAsState()
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = { if (!settingsOpen) PadelBottomBar(navigator) },
        ) { innerPadding ->
            // Konten tab aktif; padding Scaffold diterapkan manual.
            androidx.compose.foundation.layout.Box(Modifier.padding(innerPadding)) {
                if (settingsOpen) {
                    SettingsScreen(onBack = { HomeNav.closeSettings() })
                } else {
                    with(navigator.current) { Content() }
                }
            }
        }

        // Sesi berjalan: latihan 3D satu per satu (menutupi seluruh layar).
        val session by id.padel.shared.ui.session.SessionController.current.collectAsState()
        val playerExercise by PlayerController.current.collectAsState()
        if (session != null) {
            id.padel.shared.ui.screens.session.SessionScreen(exit = {})
        } else playerExercise?.let { ex ->
            PlayerOverlay(exercise = ex, onClose = { PlayerController.close() })
        }
    }
}

/**
 * Bottom bar polos gaya Night Court: kolom ikon + label, state aktif
 * ditandai warna bola lime + bobot teks (tanpa pill/indikator).
 */
@Composable
private fun PadelBottomBar(navigator: cafe.adriel.voyager.navigator.tab.TabNavigator) {
    val tabs = PadelTabs.all
    val noRipple = remember { MutableInteractionSource() }

    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        // garis "net" tipis di atas bar
        Spacer(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant),
        )
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 10.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            tabs.forEach { tab ->
                val selected = navigator.current.key == tab.key
                val tint = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant
                Column(
                    Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = noRipple,
                            indication = null,
                        ) { navigator.current = tab }
                        .padding(vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(tab.iconVector, contentDescription = tab.options.title, tint = tint)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        tab.options.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = tint,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}
