package id.padel.shared.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions

/**
 * Tab Voyager dengan ikon vektor kustom + label dinamis (Strings).
 * TabOptions.icon bertipe Painter (bukan ImageVector) di Voyager 1.10.3,
 * jadi ikon disimpan di field [iconVector] dan dipakai NavigationBar langsung.
 */
class PadelTab(
    private val title: () -> String,
    val iconVector: ImageVector,
    private val content: @Composable () -> Unit,
) : Tab {
    override val options: TabOptions
        @Composable get() = TabOptions(index = 0u, title = title())

    @Composable
    override fun Content() = content()
}
