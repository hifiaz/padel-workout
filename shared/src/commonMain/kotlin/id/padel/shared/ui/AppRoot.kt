package id.padel.shared.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.TabNavigator
import id.padel.shared.ui.navigation.PadelIcons
import id.padel.shared.ui.navigation.PadelTab
import id.padel.shared.ui.platform.LaunchedUrlWatcher
import id.padel.shared.ui.screens.builder.BuilderTab
import id.padel.shared.ui.screens.home.HomeTab
import id.padel.shared.ui.screens.library.LibraryTab
import id.padel.shared.ui.screens.progress.ProgressTab
import id.padel.shared.ui.screens.programs.ProgramsTab
import id.padel.shared.ui.strings.Strings

/**
 * Root aplikasi: TabNavigator Voyager dengan 5 tab
 * (Home/Library/Programs/Progress/Builder) + NavigationBar bawah.
 */
@Composable
fun AppRoot() {
    TabNavigator(HomeTab) { navigator ->
        LaunchedUrlWatcher()
        Scaffold(
            bottomBar = { PadelBottomBar() },
        ) { innerPadding ->
            // Konten tab aktif; padding Scaffold diterapkan manual.
            androidx.compose.foundation.layout.Box(Modifier.padding(innerPadding)) {
                with(navigator.current) { Content() }
            }
        }
    }
}

@Composable
private fun PadelBottomBar() {
    val navigator = LocalTabNavigator.current
    val tabs = listOf(
        PadelTab({ Strings.tabHome }, PadelIcons.Home) { HomeTab.Content() },
        PadelTab({ Strings.tabLibrary }, PadelIcons.Library) { LibraryTab.Content() },
        PadelTab({ Strings.tabPrograms }, PadelIcons.Dumbbell) { ProgramsTab.Content() },
        PadelTab({ Strings.tabProgress }, PadelIcons.Chart) { ProgressTab.Content() },
        PadelTab({ Strings.tabBuilder }, PadelIcons.Plus) { BuilderTab.Content() },
    )
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
        tabs.forEach { tab ->
            val selected = navigator.current.key == tab.key
            NavigationBarItem(
                selected = selected,
                onClick = { navigator.current = tab },
                icon = { Icon(tab.iconVector, contentDescription = tab.options.title) },
                label = { Text(tab.options.title) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.secondary,
                    selectedTextColor = MaterialTheme.colorScheme.secondary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            )
        }
    }
}
