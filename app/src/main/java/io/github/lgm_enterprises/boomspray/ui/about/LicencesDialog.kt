package io.github.lgm_enterprises.boomspray.ui.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.dp

/** The app's licence and those of the work it includes, in full. Apache 2.0 requires a copy to come with the app. */
@Composable
fun LicencesDialog(onDismiss: () -> Unit) {
    val resources = LocalResources.current
    val notices = remember(resources) { LICENCE_NOTICES.map { it to readLicence(resources, it) } }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Licences") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                notices.forEach { (notice, paragraphs) -> licence(notice, paragraphs) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

private fun LazyListScope.licence(notice: LicenceNotice, paragraphs: List<String>) {
    item {
        Text(notice.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
    }
    items(notice.covers) { Text(it, style = MaterialTheme.typography.bodyMedium) }
    items(paragraphs) { Text(it, style = MaterialTheme.typography.bodySmall) }
}
