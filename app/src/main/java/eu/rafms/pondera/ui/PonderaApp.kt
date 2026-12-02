@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package eu.rafms.pondera.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.rafms.pondera.data.JournalStore
import eu.rafms.pondera.domain.Journal
import eu.rafms.pondera.ui.dialogs.EntrySheet
import eu.rafms.pondera.ui.dialogs.ProfileSheet
import eu.rafms.pondera.ui.screens.History
import eu.rafms.pondera.ui.screens.Insights
import eu.rafms.pondera.ui.screens.Journey
import eu.rafms.pondera.ui.screens.SettingsScreen
import eu.rafms.pondera.ui.screens.Setup
import eu.rafms.pondera.ui.theme.ThemePalette
import java.time.LocalDate

private enum class Page(val label: String) { Journey("Journey"), History("History"), Insights("Insights"), Settings("Settings") }

/** Routes between setup and the journal screens and owns their modal state. */
@Composable
internal fun Pondera(
    store: JournalStore,
    palette: ThemePalette,
    onPaletteChange: (ThemePalette) -> Unit,
    onResetAppearance: () -> Unit
) {
    val journal = store.journal
    var page by rememberSaveable { mutableStateOf(Page.Journey) }
    var editId by rememberSaveable { mutableStateOf<String?>(null) }
    var adding by rememberSaveable { mutableStateOf(false) }
    var profile by rememberSaveable { mutableStateOf(false) }

    BackHandler(journal != null && page != Page.Journey) { page = Page.Journey }
    val colors = MaterialTheme.colorScheme
    Scaffold(
        containerColor = colors.background,
        contentColor = colors.onBackground,
        bottomBar = {
            if (journal != null) {
                ShortNavigationBar {
                    Page.entries.forEach { item ->
                        ShortNavigationBarItem(
                            selected = page == item,
                            onClick = { page = item },
                            icon = {
                                Icon(when (item) {
                                    Page.Journey -> Icons.Default.Home
                                    Page.History -> Icons.Default.DateRange
                                    Page.Insights -> Icons.Default.Info
                                    Page.Settings -> Icons.Default.Settings
                                }, null)
                            },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            if (journal == null) {
                Setup { height, start, goal ->
                    store.save(Journal(height, goal, emptyList()).put(null, LocalDate.now(), start))
                }
            } else {
                AnimatedContent(page, modifier = Modifier.widthIn(max = 660.dp).fillMaxSize(), label = "Screen") { screen ->
                    when (screen) {
                        Page.Journey -> Journey(journal) { adding = true }
                        Page.History -> History(journal, { adding = true }) { editId = it.id }
                        Page.Insights -> Insights(journal)
                        Page.Settings -> SettingsScreen(
                            journal = journal,
                            palette = palette,
                            onPaletteChange = onPaletteChange,
                            onProfile = { profile = true },
                            onClearHistory = { store.save(journal.copy(entries = emptyList())) },
                            onResetApp = {
                                store.reset()
                                onResetAppearance()
                                page = Page.Journey
                            }
                        )
                    }
                }
            }
        }
    }

    if (journal != null) {
        val editing = journal.entries.firstOrNull { it.id == editId }
        if (adding || editing != null) {
            EntrySheet(
                editing,
                onDismiss = { adding = false; editId = null },
                onSave = { date, kg ->
                    store.save(journal.put(editing?.id, date, kg))
                    adding = false
                    editId = null
                },
                onDelete = {
                    store.save(journal.copy(entries = journal.entries.filterNot { it.id == editId }))
                    editId = null
                }
            )
        }
        if (profile) {
            ProfileSheet(journal, { profile = false }) { height, goal ->
                store.save(journal.copy(heightCm = height, goalKg = goal))
                profile = false
            }
        }
    }
}
