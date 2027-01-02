package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.NozzleModel
import io.github.lgm_enterprises.boomspray.domain.model.NozzleType
import io.github.lgm_enterprises.boomspray.ui.common.compactHeight

/** Menu of nozzle types. Tapping one opens its makes and models, with a choice for any that isn't listed. */
@Composable
fun NozzleTypePicker(type: NozzleType?, model: NozzleModel?, onPick: (NozzleType, NozzleModel?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    var unfolded by remember { mutableStateOf<NozzleType?>(null) }
    Box {
        OutlinedButton(
            onClick = {
                unfolded = type
                open = true
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = compactHeight()),
        ) {
            Text(model?.label ?: type?.label ?: "Nozzle type")
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            NozzleType.entries.forEach { choice ->
                TypeRow(choice, unfolded == choice) { unfolded = choice.takeIf { unfolded != choice } }
                if (unfolded == choice) ModelRows(choice) {
                    open = false
                    onPick(choice, it)
                }
            }
        }
    }
}

@Composable
private fun TypeRow(type: NozzleType, unfolded: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(type.label, fontWeight = FontWeight.Bold) },
        onClick = onClick,
        modifier = Modifier.semantics { stateDescription = if (unfolded) "Open" else "Closed" },
        trailingIcon = {
            Icon(if (unfolded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, contentDescription = null)
        },
    )
}

@Composable
private fun ModelRows(type: NozzleType, onPick: (NozzleModel?) -> Unit) {
    (NozzleModel.ofType(type) + null).forEach { model ->
        DropdownMenuItem(
            text = { Text(model?.label ?: "Another make or model", Modifier.padding(start = 16.dp)) },
            onClick = { onPick(model) },
        )
    }
}
