package id.padel.shared.ui.screens.builder

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions

/** Tab Builder (placeholder - isi nyata Task 9-11). */
object BuilderTab : Tab {

    override val options: TabOptions
        @Composable get() = TabOptions(index = 0u, title = "Builder")

    @Composable
    override fun Content() {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Builder")
        }
    }
}
