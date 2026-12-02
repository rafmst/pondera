package eu.rafms.pondera.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Keeps the appearance preference separate from the weigh-in journal. */
internal class AppearanceStore(context: Context) {
    private val preferences = context.getSharedPreferences("appearance", Context.MODE_PRIVATE)

    var paletteName by mutableStateOf(preferences.getString("palette", null))
        private set

    /** Applies a palette immediately and remembers it across app launches. */
    fun select(name: String) {
        preferences.edit().putString("palette", name).apply()
        paletteName = name
    }

    /** Restores the default appearance as part of a full app reset. */
    fun reset() {
        preferences.edit().remove("palette").apply()
        paletteName = null
    }
}
