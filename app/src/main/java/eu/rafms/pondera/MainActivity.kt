package eu.rafms.pondera

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import eu.rafms.pondera.data.AppearanceStore
import eu.rafms.pondera.data.JournalStore
import eu.rafms.pondera.ui.Pondera
import eu.rafms.pondera.ui.theme.PonderaTheme
import eu.rafms.pondera.ui.theme.ThemePalette

class MainActivity : ComponentActivity() {
    /** Enables edge-to-edge rendering and opens the journal stored on this device. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (BuildConfig.DEBUG) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val store = JournalStore(applicationContext)
        val appearance = AppearanceStore(applicationContext)
        setContent {
            val palette = ThemePalette.entries.firstOrNull { it.name == appearance.paletteName }
                ?: ThemePalette.Original
            PonderaTheme(palette) {
                Pondera(store, palette, { appearance.select(it.name) }, appearance::reset)
            }
        }
    }
}
