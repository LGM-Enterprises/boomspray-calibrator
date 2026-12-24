package io.github.lgm_enterprises.boomspray.ui.jobs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.JobSummary
import java.text.DateFormat
import java.util.Date

/** Callbacks for the saved jobs list. */
data class JobActions(
    val onOpen: (Long) -> Unit,
    val onNew: () -> Unit,
    val onRename: (Long, String) -> Unit,
    val onDelete: (Long) -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobsSheet(jobs: List<JobSummary>, currentId: Long, actions: JobActions, onDismiss: () -> Unit) {
    // Saved as ids so an open dialog survives rotating or folding the phone.
    var renamingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletingId by rememberSaveable { mutableStateOf<Long?>(null) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Saved jobs", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            FilledTonalButton(onClick = { actions.onNew(); onDismiss() }) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text("New job")
            }
        }
        LazyColumn(Modifier.padding(bottom = 24.dp)) {
            items(jobs, key = { it.id }) { job ->
                JobRow(job, job.id == currentId, { actions.onOpen(job.id); onDismiss() }, { renamingId = job.id }, { deletingId = job.id })
            }
        }
    }
    jobs.find { it.id == renamingId }?.let { job ->
        RenameDialog(job.name, { actions.onRename(job.id, it); renamingId = null }, { renamingId = null })
    }
    jobs.find { it.id == deletingId }?.let { job ->
        DeleteDialog(job.name, { actions.onDelete(job.id); deletingId = null }, { deletingId = null })
    }
}

@Composable
private fun JobRow(job: JobSummary, current: Boolean, onOpen: () -> Unit, onRename: () -> Unit, onDelete: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onOpen),
        supportingContent = { Text("Changed " + DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(job.updatedAt))) },
        leadingContent = { if (current) Icon(Icons.Filled.Check, contentDescription = "Open now") },
        trailingContent = {
            Row {
                IconButton(onClick = onRename) { Icon(Icons.Filled.Edit, contentDescription = "Rename ${job.name}") }
                IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "Delete ${job.name}") }
            }
        },
    ) {
        Text(job.name)
    }
}

@Composable
private fun RenameDialog(current: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename job") },
        text = { OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true, label = { Text("Name") }) },
        confirmButton = { TextButton(onClick = { onConfirm(text) }, enabled = text.isNotBlank()) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun DeleteDialog(name: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete job?") },
        text = { Text("\"$name\" will be deleted. This cannot be undone.") },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Delete") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
