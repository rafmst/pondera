package eu.rafms.pondera.domain

import java.time.LocalDate
import java.util.UUID

/** A single weight and its local calendar date. The ID stays stable when the reading is edited. */
internal data class WeighIn(val id: String, val date: LocalDate, val kg: Double)

/** The profile and all weigh-ins stored together on this device. */
internal data class Journal(val heightCm: Double, val goalKg: Double, val entries: List<WeighIn>) {
    // Stable sorting preserves entry order for readings recorded on the same date.
    val ordered = entries.sortedBy { it.date }
    val change get() = ordered.lastOrNull()?.let { it.kg - ordered.first().kg }

    /** Measures progress from the first reading toward the goal in either direction. */
    fun goalProgress(): GoalProgress? {
        val start = ordered.firstOrNull()?.kg ?: return null
        val current = ordered.last().kg
        val reached = if (start < goalKg) current >= goalKg else current <= goalKg
        val fraction = when {
            reached -> 1f
            start == goalKg -> 0f
            else -> ((current - start) / (goalKg - start)).toFloat().coerceIn(0f, 1f)
        }
        return GoalProgress(fraction, kotlin.math.abs(current - goalKg), reached)
    }

    /** Adds a reading when the ID is absent or replaces the reading with the given ID. */
    fun put(id: String?, date: LocalDate, kg: Double): Journal {
        val reading = WeighIn(id ?: UUID.randomUUID().toString(), date, kg)
        return copy(entries = if (id == null) entries + reading else entries.map {
            if (it.id == id) reading else it
        })
    }
}
