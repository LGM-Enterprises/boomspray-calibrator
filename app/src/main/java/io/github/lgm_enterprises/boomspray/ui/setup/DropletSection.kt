package io.github.lgm_enterprises.boomspray.ui.setup

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.lgm_enterprises.boomspray.domain.model.DropletResult
import io.github.lgm_enterprises.boomspray.domain.model.DropletSize
import io.github.lgm_enterprises.boomspray.domain.model.DropletSpec
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSpec
import io.github.lgm_enterprises.boomspray.ui.BoomText
import io.github.lgm_enterprises.boomspray.ui.common.CheckboxRow
import io.github.lgm_enterprises.boomspray.ui.common.FoldSection

/** Optional check of the nozzle's droplet size against the product label. The tickbox unlocks the choices. */
@Composable
fun DropletSection(droplets: DropletSpec, nozzles: NozzleSpec, result: DropletResult?, onChange: (DropletSpec) -> Unit) {
    FoldSection("Droplet size", SetupSummaries.droplets(result)) {
        CheckboxRow("Check droplet size", droplets.enabled) { onChange(droplets.copy(enabled = it)) }
        DropletPicker("From the nozzle maker's chart", droplets.nozzle, droplets.enabled) {
            onChange(droplets.withNozzle(it, nozzles))
        }
        DropletPicker("Smallest allowed on the product label", droplets.labelMinimum, droplets.enabled) {
            onChange(droplets.copy(labelMinimum = it))
        }
        result?.let { Text(BoomText.dropletVerdict(it)) }
    }
}

@Composable
private fun DropletPicker(label: String, chosen: DropletSize?, enabled: Boolean, onPick: (DropletSize) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val value = chosen?.let(::sizeText) ?: "Choose droplet size"
    Column {
        Text(label)
        Box {
            OutlinedButton(
                onClick = { open = true },
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = "$label: $value" },
                enabled = enabled,
            ) { Text(value) }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                DropletSize.entries.forEach { size ->
                    DropdownMenuItem(
                        text = { Text(sizeText(size)) },
                        onClick = {
                            open = false
                            onPick(size)
                        },
                    )
                }
            }
        }
    }
}

private fun sizeText(size: DropletSize): String = "${size.label} (${size.symbol})"
