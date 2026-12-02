@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package eu.rafms.pondera.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import eu.rafms.pondera.R
import eu.rafms.pondera.domain.bmi
import eu.rafms.pondera.ui.components.MeasureField
import eu.rafms.pondera.ui.components.Panel
import eu.rafms.pondera.ui.format.measurement
import eu.rafms.pondera.ui.format.number

/** Collects the profile and starting weight before creating the first weigh-in. */
@Composable
internal fun Setup(onSave: (Double, Double, Double) -> Unit) {
    var height by rememberSaveable { mutableStateOf("") }
    var start by rememberSaveable { mutableStateOf("") }
    var goal by rememberSaveable { mutableStateOf("") }
    val cm = height.measurement(300.0)
    val initial = start.measurement(1000.0)
    val target = goal.measurement(1000.0)

    Column(
        Modifier.widthIn(max = 560.dp).fillMaxWidth().verticalScroll(rememberScrollState())
            .imePadding().padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Panel(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer) {
            Image(
                painterResource(R.drawable.pondera_mark),
                contentDescription = null,
                modifier = Modifier.size(80.dp)
                    .background(colorResource(R.color.launcher_background), RoundedCornerShape(19.dp))
                    .padding(16.dp)
            )
            Text("Start your journey", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
            Text("Set your starting point and choose a goal weight.")
        }
        MeasureField(height, { height = it }, "Height", "cm", 300.0)
        MeasureField(start, { start = it }, "Starting weight", "kg", 1000.0)
        MeasureField(goal, { goal = it }, "Goal weight", "kg", 1000.0)
        if (cm != null && initial != null) {
            Text("Starting BMI  ${number(bmi(initial, cm))}", style = MaterialTheme.typography.titleMedium)
        }
        Button(
            onClick = { if (cm != null && initial != null && target != null) onSave(cm, initial, target) },
            enabled = cm != null && initial != null && target != null,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            shapes = ButtonDefaults.shapes()
        ) { Text("Start tracking") }
    }
}
