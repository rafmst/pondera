@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package eu.rafms.pondera.ui.dialogs

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.rafms.pondera.domain.Journal
import eu.rafms.pondera.ui.components.FormSheet
import eu.rafms.pondera.ui.components.MeasureField
import eu.rafms.pondera.ui.format.inputNumber
import eu.rafms.pondera.ui.format.measurement

/** Edits height and goal without changing the recorded weights. */
@Composable
internal fun ProfileSheet(journal: Journal, onDismiss: () -> Unit, onSave: (Double, Double) -> Unit) {
    var height by rememberSaveable { mutableStateOf(inputNumber(journal.heightCm)) }
    var goal by rememberSaveable { mutableStateOf(inputNumber(journal.goalKg)) }
    val cm = height.measurement(300.0)
    val kg = goal.measurement(1000.0)
    FormSheet("Height and goal", onDismiss) {
        MeasureField(height, { height = it }, "Height", "cm", 300.0)
        MeasureField(goal, { goal = it }, "Goal weight", "kg", 1000.0)
        Button(
            onClick = { if (cm != null && kg != null) onSave(cm, kg) },
            enabled = cm != null && kg != null,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shapes = ButtonDefaults.shapes()
        ) { Text("Save changes") }
    }
}
