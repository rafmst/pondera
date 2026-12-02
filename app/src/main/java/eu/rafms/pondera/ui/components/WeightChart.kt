package eu.rafms.pondera.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import eu.rafms.pondera.domain.WeighIn
import eu.rafms.pondera.ui.format.changeLabel
import eu.rafms.pondera.ui.format.dateLabel
import eu.rafms.pondera.ui.format.number

/** Plots weights against calendar time, using entry order when all readings share one date. */
@Composable
internal fun WeightChart(entries: List<WeighIn>, ink: Color) {
    val min = entries.minOf { it.kg }
    val max = entries.maxOf { it.kg }
    val margin = ((max - min) * 0.12).coerceAtLeast(0.5)
    val low = min - margin
    val high = max + margin
    val first = entries.first().date
    val last = entries.last().date
    val days = last.toEpochDay() - first.toEpochDay()
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.height(150.dp), verticalArrangement = Arrangement.SpaceBetween) {
            listOf(high, (high + low) / 2, low).forEach {
                Text(number(it), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End)
            }
        }
        Canvas(
            Modifier.weight(1f).height(150.dp).semantics {
                contentDescription = "Weight chart in kilograms. ${changeLabel(entries.last().kg - entries.first().kg)}."
            }
        ) {
            val inset = 6.dp.toPx()
            val width = (size.width - inset * 2).coerceAtLeast(0f)
            val height = size.height - inset * 2
            val points = entries.mapIndexed { index, entry ->
                val fraction = when {
                    entries.size == 1 -> 0.5f
                    days == 0L -> index.toFloat() / entries.lastIndex
                    else -> (entry.date.toEpochDay() - first.toEpochDay()).toFloat() / days
                }
                Offset(inset + width * fraction, inset + height * ((high - entry.kg) / (high - low)).toFloat())
            }
            repeat(3) { index ->
                val y = inset + height * index / 2
                drawLine(ink.copy(alpha = 0.19f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
            }
            val line = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
            }
            if (points.size > 1) {
                val area = Path().apply {
                    addPath(line)
                    lineTo(points.last().x, size.height - inset)
                    lineTo(points.first().x, size.height - inset)
                    close()
                }
                drawPath(area, Brush.verticalGradient(listOf(ink.copy(alpha = 0.24f), Color.Transparent)))
                drawPath(line, ink, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            drawCircle(ink, 4.dp.toPx(), points.last())
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(dateLabel(first), style = MaterialTheme.typography.labelMedium)
        if (last != first) Text(dateLabel(last), style = MaterialTheme.typography.labelMedium)
    }
}
