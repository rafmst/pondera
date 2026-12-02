@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package eu.rafms.pondera.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import eu.rafms.pondera.ui.format.measurement
import eu.rafms.pondera.ui.format.number

private val panelShape = RoundedCornerShape(32.dp, 32.dp, 32.dp, 12.dp)

/** Provides the same logging action on Journey and History. */
@Composable
internal fun AddButton(onAdd: () -> Unit) {
    Button(
        onClick = onAdd, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        shapes = ButtonDefaults.shapes()
    ) {
        Icon(Icons.Default.Add, null)
        Spacer(Modifier.width(8.dp))
        Text("Log weigh-in", style = MaterialTheme.typography.titleMedium)
    }
}

/** Provides a scrollable form that can expand above the keyboard. */
@Composable
internal fun FormSheet(title: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

/** Groups related content with a shared shape, spacing, and foreground color. */
@Composable
internal fun Panel(background: Color, foreground: Color, content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = panelShape, color = background, contentColor = foreground) {
        Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

/** Shows the measurement unit and validates the input against its permitted range. */
@Composable
internal fun MeasureField(value: String, onChange: (String) -> Unit, label: String, unit: String, max: Double) {
    val error = value.isNotBlank() && value.measurement(max) == null
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text("$label ($unit)") },
        isError = error, supportingText = if (error) {
            { Text("Enter a value from 1 to ${number(max)} $unit.") }
        } else null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()
    )
}
