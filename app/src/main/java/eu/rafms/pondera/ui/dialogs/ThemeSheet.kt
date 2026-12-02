package eu.rafms.pondera.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import eu.rafms.pondera.ui.components.FormSheet
import eu.rafms.pondera.ui.theme.ThemePalette

/** Previews each swatch and applies the selected colors without leaving the picker. */
@Composable
internal fun ThemeSheet(
    selected: ThemePalette,
    onSelect: (ThemePalette) -> Unit,
    onDismiss: () -> Unit
) {
    FormSheet("Color theme", onDismiss) {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ThemePalette.entries.chunked(2).forEach { palettes ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    palettes.forEach { palette ->
                        ThemeSwatch(palette, palette == selected, { onSelect(palette) }, Modifier.weight(1f))
                    }
                    if (palettes.size == 1) Box(Modifier.weight(1f))
                }
            }
        }
        TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) { Text("Done") }
    }
}

/** Previews all three palette colors and exposes the selection state to accessibility services. */
@Composable
private fun ThemeSwatch(palette: ThemePalette, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier.heightIn(min = 76.dp)
            .background(colors.surfaceContainer, shape)
            .border(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(Modifier.fillMaxWidth().height(28.dp).clip(RoundedCornerShape(8.dp))) {
            Box(Modifier.weight(2f).fillMaxHeight().background(palette.swatch))
            Box(Modifier.weight(1f).fillMaxHeight().background(palette.secondarySwatch))
            Box(Modifier.weight(1f).fillMaxHeight().background(palette.tertiarySwatch))
        }
        Text(palette.label, color = colors.onSurface, style = MaterialTheme.typography.labelLarge)
    }
}
