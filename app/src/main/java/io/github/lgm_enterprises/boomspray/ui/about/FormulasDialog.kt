package io.github.lgm_enterprises.boomspray.ui.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import io.github.lgm_enterprises.boomspray.ui.common.LocalUnitSystem

private const val US_NOTE = "The app works in metric and converts what you type and see. " +
    "1 US gallon = 3.785 L, 1 US fl oz = 29.57 ml, 1 acre = 0.4047 ha, 1 ft = 0.3048 m, 1 mile = 1.609 km, " +
    "14.5 psi = 1 bar."

/** Scrolling list of the app's formulas, each with links to where it was published. */
@Composable
fun FormulasDialog(onDismiss: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Formulas and sources") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                if (LocalUnitSystem.current == UnitSystem.US) Text(US_NOTE)
                FORMULA_REFERENCES.forEach { FormulaEntry(it, uriHandler::openUri) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

@Composable
private fun FormulaEntry(entry: FormulaReference, openUrl: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(entry.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(entry.formula, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        entry.note?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        if (entry.sources.isEmpty()) {
            Text("Source: the app's own arithmetic", style = MaterialTheme.typography.bodyMedium)
        }
        entry.sources.forEach { source ->
            TextButton(onClick = { openUrl(source.url) }) { Text(source.name) }
        }
    }
}
