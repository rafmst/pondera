@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package eu.rafms.pondera.ui.dialogs

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.rafms.pondera.domain.WeighIn
import eu.rafms.pondera.ui.components.FormSheet
import eu.rafms.pondera.ui.components.MeasureField
import eu.rafms.pondera.ui.format.dateLabel
import eu.rafms.pondera.ui.format.inputNumber
import eu.rafms.pondera.ui.format.measurement
import eu.rafms.pondera.ui.format.number
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Adds or edits a weigh-in and confirms deletion of existing readings. */
@Composable
internal fun EntrySheet(
    entry: WeighIn?,
    onDismiss: () -> Unit,
    onSave: (LocalDate, Double) -> Unit,
    onDelete: () -> Unit
) {
    var weight by rememberSaveable { mutableStateOf(entry?.let { inputNumber(it.kg) }.orEmpty()) }
    var epochDay by rememberSaveable { mutableLongStateOf((entry?.date ?: LocalDate.now()).toEpochDay()) }
    var datePicker by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val date = LocalDate.ofEpochDay(epochDay)
    val kg = weight.measurement(1000.0)

    FormSheet(if (entry == null) "Log weigh-in" else "Edit weigh-in", onDismiss) {
        MeasureField(weight, { weight = it }, "Weight", "kg", 1000.0)
        FilledTonalButton(onClick = { datePicker = true }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.DateRange, null)
            Spacer(Modifier.width(8.dp))
            Text(dateLabel(date))
        }
        Button(
            onClick = { kg?.let { onSave(date, it) } }, enabled = kg != null,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shapes = ButtonDefaults.shapes()
        ) { Text("Save weigh-in") }
        if (entry != null) {
            TextButton(onClick = { confirmDelete = true }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Delete weigh-in", color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (datePicker) {
        // The picker uses UTC milliseconds. Convert through UTC to preserve the chosen calendar date.
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
            yearRange = 1900..(LocalDate.now().year + 1)
        )
        DatePickerDialog(
            onDismissRequest = { datePicker = false },
            confirmButton = {
                TextButton(
                    enabled = state.selectedDateMillis != null,
                    onClick = {
                        state.selectedDateMillis?.let {
                            epochDay = Instant.ofEpochMilli(it).atOffset(ZoneOffset.UTC).toLocalDate().toEpochDay()
                        }
                        datePicker = false
                    }
                ) { Text("Use date") }
            },
            dismissButton = { TextButton(onClick = { datePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state, modifier = Modifier.verticalScroll(rememberScrollState())) }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this weigh-in?") },
            text = { Text("${number(entry?.kg ?: 0.0)} kg on ${dateLabel(entry?.date ?: date)} will be removed from your journal.") },
            confirmButton = { TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}
