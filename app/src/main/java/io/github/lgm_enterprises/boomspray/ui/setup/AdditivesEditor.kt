package io.github.lgm_enterprises.boomspray.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.ui.AdditiveForm
import io.github.lgm_enterprises.boomspray.ui.common.NumberField
import io.github.lgm_enterprises.boomspray.ui.common.SectionCard
import io.github.lgm_enterprises.boomspray.ui.parseNonNegative

/** Callbacks for editing the additives list. */
data class AdditiveActions(
    val onAdd: () -> Unit,
    val onNameChange: (Int, String) -> Unit,
    val onMlChange: (Int, String) -> Unit,
    val onRemove: (Int) -> Unit,
)

@Composable
fun AdditivesEditor(additives: List<AdditiveForm>, actions: AdditiveActions) {
    SectionCard("Additives (dose per 100 L of spray)") {
        if (additives.isEmpty()) Text("No additives. Tap Add additive to include a dye or wetting agent.")
        additives.forEachIndexed { i, additive -> AdditiveRow(i, additive, actions) }
        TextButton(onClick = actions.onAdd) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text("Add additive")
        }
    }
}

@Composable
private fun AdditiveRow(index: Int, additive: AdditiveForm, actions: AdditiveActions) {
    val invalid = additive.ml.isNotBlank() && parseNonNegative(additive.ml) == null
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = additive.name,
            onValueChange = { actions.onNameChange(index, it) },
            modifier = Modifier.weight(1.2f),
            label = { Text("Name") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        )
        NumberField(
            value = additive.ml,
            onValueChange = { actions.onMlChange(index, it) },
            label = "Dose",
            modifier = Modifier.weight(1f),
            unit = "ml",
            error = if (invalid) "Number" else null,
        )
        IconButton(onClick = { actions.onRemove(index) }) {
            Icon(Icons.Filled.Delete, contentDescription = "Remove ${additive.name}")
        }
    }
}
