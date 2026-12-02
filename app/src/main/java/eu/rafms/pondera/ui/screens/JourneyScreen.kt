package eu.rafms.pondera.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import eu.rafms.pondera.domain.Journal
import eu.rafms.pondera.ui.components.AddButton
import eu.rafms.pondera.ui.components.Panel
import eu.rafms.pondera.ui.components.WeightChart
import eu.rafms.pondera.ui.format.changeLabel
import eu.rafms.pondera.ui.format.dateLabel
import eu.rafms.pondera.ui.format.number

/** Shows the latest reading, the weight trend, and the primary logging action. */
@Composable
internal fun Journey(journal: Journal, onAdd: () -> Unit) {
    val readings = journal.ordered
    val latest = readings.lastOrNull()
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Your journey", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        Panel(colors.primaryContainer, colors.onPrimaryContainer) {
            Text("Latest weight", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                Text(latest?.let { number(it.kg) } ?: "—", style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold)
                Text("kg", Modifier.padding(bottom = 8.dp), style = MaterialTheme.typography.titleLarge)
            }
            if (latest != null) Text(dateLabel(latest.date), style = MaterialTheme.typography.bodyMedium)
        }
        AddButton(onAdd)
        Panel(colors.secondaryContainer, colors.onSecondaryContainer) {
            Text("Weight trend", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (readings.isEmpty()) {
                Text("Add a weigh-in to start your chart.")
            } else {
                WeightChart(readings, colors.onSecondaryContainer)
                if (readings.size == 1) Text("Add another weigh-in to see your trend.")
            }
        }
        Panel(colors.tertiaryContainer, colors.onTertiaryContainer) {
            Text("Change since first weigh-in", style = MaterialTheme.typography.titleMedium)
            Text(changeLabel(journal.change), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}
