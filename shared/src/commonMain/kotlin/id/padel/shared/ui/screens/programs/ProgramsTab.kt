package id.padel.shared.ui.screens.programs

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions

/** Tab Programs (placeholder - isi nyata Task 9-11). */
object ProgramsTab : Tab {

    override val options: TabOptions
        @Composable get() = TabOptions(index = 0u, title = "Programs")

    @Composable
    override fun Content() {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Programs")
        }
    }
}
