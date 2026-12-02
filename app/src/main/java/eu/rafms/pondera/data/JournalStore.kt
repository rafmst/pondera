package eu.rafms.pondera.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import eu.rafms.pondera.domain.Journal
import eu.rafms.pondera.domain.WeighIn
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject

/** Persists the journal as one record and exposes the current snapshot to Compose. */
internal class JournalStore(context: Context) {
    private val preferences = context.getSharedPreferences("journal", Context.MODE_PRIVATE)

    var journal by mutableStateOf(load())
        private set

    /** Stores the full profile and history together before publishing the updated snapshot. */
    fun save(value: Journal) {
        val entries = JSONArray()
        value.entries.forEach {
            entries.put(JSONObject().put("id", it.id).put("date", it.date.toString()).put("kg", it.kg))
        }
        val data = JSONObject().put("height", value.heightCm).put("goal", value.goalKg)
            .put("entries", entries)
        preferences.edit().putString("data", data.toString()).apply()
        journal = value
    }

    /** Removes the saved profile and history, returning the app to first-time setup. */
    fun reset() {
        preferences.edit().remove("data").apply()
        journal = null
    }

    /** Restores the journal or returns null when setup has yet to run. */
    private fun load(): Journal? {
        val data = preferences.getString("data", null)?.let(::JSONObject) ?: return null
        val entries = data.getJSONArray("entries")
        return Journal(data.getDouble("height"), data.getDouble("goal"), List(entries.length()) {
            val entry = entries.getJSONObject(it)
            WeighIn(entry.getString("id"), LocalDate.parse(entry.getString("date")), entry.getDouble("kg"))
        })
    }
}
