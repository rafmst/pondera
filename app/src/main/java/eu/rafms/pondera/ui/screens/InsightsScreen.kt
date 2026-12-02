@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package eu.rafms.pondera.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import eu.rafms.pondera.domain.Journal
import eu.rafms.pondera.domain.bmi
import eu.rafms.pondera.ui.components.Panel
import eu.rafms.pondera.ui.format.changeLabel
import eu.rafms.pondera.ui.format.number

/** Summarizes BMI, goal progress, and the recorded weights. */
@Composable
internal fun Insights(journal: Journal) {
    val data = journal.ordered
    val current = data.lastOrNull()?.kg
    val goal = journal.goalProgress()
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Insights", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        Panel(colors.primaryContainer, colors.onPrimaryContainer) {
            Text("Goal weight", style = MaterialTheme.typography.titleMedium)
            Text("${number(journal.goalKg)} kg", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
            if (goal != null) {
                LinearWavyProgressIndicator(progress = { goal.fraction }, modifier = Modifier.fillMaxWidth())
                Text(if (goal.reached) "Goal reached" else "${number(goal.remainingKg)} kg to goal")
            }
        }
        Panel(colors.secondaryContainer, colors.onSecondaryContainer) {
            Text("Current BMI", style = MaterialTheme.typography.titleMedium)
            Text(current?.let { number(bmi(it, journal.heightCm)) } ?: "—",
                style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text("Height  ${number(journal.heightCm)} cm")
        }
        Panel(colors.tertiaryContainer, colors.onTertiaryContainer) {
            Text("Weigh-in summary", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Entries  ${data.size}")
            if (data.isNotEmpty()) {
                Text("First  ${number(data.first().kg)} kg")
                Text("Lowest  ${number(data.minOf { it.kg })} kg")
                Text("Average  ${number(data.map { it.kg }.average())} kg")
                Text("Overall change  ${changeLabel(journal.change)}")
            }
        }
    }
}
