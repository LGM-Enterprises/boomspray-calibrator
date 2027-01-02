package io.github.lgm_enterprises.boomspray.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.Measure
import io.github.lgm_enterprises.boomspray.ui.AdditiveForm
import io.github.lgm_enterprises.boomspray.ui.common.FoldSection
import io.github.lgm_enterprises.boomspray.ui.common.LocalUnitSystem
import io.github.lgm_enterprises.boomspray.ui.common.NumberField
import io.github.lgm_enterprises.boomspray.ui.common.isLargeText
import io.github.lgm_enterprises.boomspray.ui.common.skippedByKeyboard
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
    val system = LocalUnitSystem.current
    FoldSection("Additives", SetupSummaries.additives(additives, system)) {
        Text("Dose per ${SetupSummaries.doseVolume(system)} of spray")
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
    // At large text sizes the name no longer fits beside the dose, so the dose moves to its own line.
    val stacked = isLargeText()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NameField(additive.name, Modifier.weight(1.2f)) { actions.onNameChange(index, it) }
            if (!stacked) DoseField(additive.ml, Modifier.weight(1f)) { actions.onMlChange(index, it) }
            IconButton(onClick = { actions.onRemove(index) }, modifier = Modifier.skippedByKeyboard()) {
                val name = additive.name.ifBlank { "additive ${index + 1}" }
                Icon(Icons.Filled.Delete, contentDescription = "Remove $name")
            }
        }
        if (stacked) DoseField(additive.ml, Modifier.fillMaxWidth()) { actions.onMlChange(index, it) }
    }
}

@Composable
private fun NameField(name: String, modifier: Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = name,
        onValueChange = onChange,
        modifier = modifier,
        label = { Text("Name") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
    )
}

@Composable
private fun DoseField(ml: String, modifier: Modifier, onChange: (String) -> Unit) {
    val invalid = ml.isNotBlank() && parseNonNegative(ml) == null
    val unit = Measure.DOSE.unit(LocalUnitSystem.current).label
    NumberField(ml, onChange, "Dose", modifier, unit = unit, error = if (invalid) "Number" else null)
}
