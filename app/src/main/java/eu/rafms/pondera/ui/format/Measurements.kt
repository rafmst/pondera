package eu.rafms.pondera.ui.format

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Accepts a decimal point or comma and rejects values outside the supported range. */
internal fun String.measurement(max: Double) =
    trim().replace(',', '.').toDoubleOrNull()?.takeIf { it in 1.0..max }

/** Formats a value for display using the device locale. */
internal fun number(value: Double): String = NumberFormat.getNumberInstance().apply {
    maximumFractionDigits = 2
}.format(value)

/** Formats an editable value without grouping or loss of stored precision. */
internal fun inputNumber(value: Double): String = java.math.BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()

/** Formats a calendar date for the device locale. */
internal fun dateLabel(date: LocalDate) = date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

/** Describes the signed difference as weight lost or gained. */
internal fun changeLabel(change: Double?): String = when {
    change == null -> "—"
    kotlin.math.abs(change) < 0.005 -> "0 kg change"
    change < 0 -> "${number(-change)} kg lost"
    else -> "${number(change)} kg gained"
}
