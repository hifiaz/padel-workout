package id.padel.shared.ui.navigation

import id.padel.shared.ui.screens.home.HomeTab
import id.padel.shared.ui.screens.library.LibraryTab
import id.padel.shared.ui.screens.programs.ProgramsTab
import id.padel.shared.ui.screens.progress.ProgressTab
import id.padel.shared.ui.strings.Strings

/**
 * Daftar tab bottom bar (4 tab). Objek sama dipakai bottom bar dan navigasi
 * programatik dari Beranda (tab Pustaka/Program).
 */
object PadelTabs {
    val home = PadelTab({ Strings.tabHome }, PadelIcons.Home) { HomeTab.Content() }
    val library = PadelTab({ Strings.tabLibrary }, PadelIcons.Library) { LibraryTab.Content() }
    val programs = PadelTab({ Strings.tabPrograms }, PadelIcons.Dumbbell) { ProgramsTab.Content() }
    val progress = PadelTab({ Strings.tabProgress }, PadelIcons.Chart) { ProgressTab.Content() }

    val all = listOf(home, library, programs, progress)
}
