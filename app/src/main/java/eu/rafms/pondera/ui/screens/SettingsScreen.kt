package eu.rafms.pondera.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import eu.rafms.pondera.domain.Journal
import eu.rafms.pondera.ui.Pondera
import eu.rafms.pondera.ui.components.Panel
import eu.rafms.pondera.ui.format.number
import eu.rafms.pondera.ui.dialogs.ThemeSheet
import eu.rafms.pondera.ui.theme.ThemePalette

private enum class ResetAction(val label: String, val consequence: String) {
    History("Clear weigh-in history", "Every weigh-in will be permanently deleted. Your height and goal weight will be kept."),
    App("Reset Pondera", "Every weigh-in, your height, and your goal weight will be permanently deleted. The default theme will be restored. Pondera will return to first-time setup.")
}

/** Edits the profile and requires two explicit confirmations for either reset. */
@Composable
internal fun SettingsScreen(
    journal: Journal,
    palette: ThemePalette,
    onPaletteChange: (ThemePalette) -> Unit,
    onProfile: () -> Unit,
    onClearHistory: () -> Unit,
    onResetApp: () -> Unit
) {
    var choosingTheme by rememberSaveable { mutableStateOf(false) }
    var pendingReset by rememberSaveable { mutableStateOf<ResetAction?>(null) }
    var finalConfirmation by rememberSaveable { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    /** Discards the pending reset and its confirmation state. */
    fun dismissReset() {
        pendingReset = null
        finalConfirmation = false
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        Panel(colors.primaryContainer, colors.onPrimaryContainer) {
            Text("Height and goal", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Height  ${number(journal.heightCm)} cm")
            Text("Goal weight  ${number(journal.goalKg)} kg")
            FilledTonalButton(onClick = onProfile, modifier = Modifier.fillMaxWidth()) {
                Text("Edit height and goal")
            }
        }
        Panel(colors.secondaryContainer, colors.onSecondaryContainer) {
            Text("Appearance", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Current theme  ${palette.label}")
            FilledTonalButton(onClick = { choosingTheme = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Change theme")
            }
        }
        Panel(colors.surfaceContainer, colors.onSurfaceVariant) {
            Text("Reset options", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Clear your weigh-ins or start over with a new height and goal.")
            OutlinedButton(
                onClick = { pendingReset = ResetAction.History },
                enabled = journal.entries.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) { Text(ResetAction.History.label) }
            OutlinedButton(
                onClick = { pendingReset = ResetAction.App },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error)
            ) { Text(ResetAction.App.label) }
        }
    }

    if (choosingTheme) ThemeSheet(palette, onPaletteChange) { choosingTheme = false }

    pendingReset?.let { action ->
        AlertDialog(
            onDismissRequest = ::dismissReset,
            title = { Text(if (finalConfirmation) "Confirm permanent reset" else "${action.label}?") },
            text = { Text(action.consequence) },
            dismissButton = { TextButton(onClick = ::dismissReset) { Text("Cancel") } },
            confirmButton = {
                if (finalConfirmation) {
                    TextButton(onClick = {
                        dismissReset()
                        when (action) {
                            ResetAction.History -> onClearHistory()
                            ResetAction.App -> onResetApp()
                        }
                    }) { Text(action.label, color = colors.error) }
                } else {
                    TextButton(onClick = { finalConfirmation = true }) { Text("Continue") }
                }
            }
        )
    }
}
