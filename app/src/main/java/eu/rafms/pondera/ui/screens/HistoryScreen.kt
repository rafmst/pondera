package eu.rafms.pondera.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import eu.rafms.pondera.domain.Journal
import eu.rafms.pondera.domain.WeighIn
import eu.rafms.pondera.ui.components.AddButton
import eu.rafms.pondera.ui.format.dateLabel
import eu.rafms.pondera.ui.format.number

/** Lists readings newest first and opens the selected reading for editing. */
@Composable
internal fun History(journal: Journal, onAdd: () -> Unit, onEdit: (WeighIn) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Weigh-in history", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        }
        item { AddButton(onAdd) }
        if (journal.entries.isEmpty()) item { Text("Your logged weights will appear here.") }
        items(journal.ordered.asReversed(), key = { it.id }) { entry ->
            Surface(
                onClick = { onEdit(entry) }, shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("${number(entry.kg)} kg", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(dateLabel(entry.date), style = MaterialTheme.typography.bodyMedium)
                    }
                    Icon(Icons.Default.Edit, "Edit weigh-in")
                }
            }
        }
    }
}
