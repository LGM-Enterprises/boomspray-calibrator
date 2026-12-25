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
