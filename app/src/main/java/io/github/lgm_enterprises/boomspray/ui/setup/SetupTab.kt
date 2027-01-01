package io.github.lgm_enterprises.boomspray.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.DropletSpec
import io.github.lgm_enterprises.boomspray.ui.JobForm
import io.github.lgm_enterprises.boomspray.ui.SetupField
import io.github.lgm_enterprises.boomspray.ui.common.NumberField
import io.github.lgm_enterprises.boomspray.ui.common.SectionCard
import io.github.lgm_enterprises.boomspray.ui.common.readableWidth
import io.github.lgm_enterprises.boomspray.ui.parsePositive

private data class FieldInfo(val field: SetupField, val label: String, val unit: String, val help: String)

private val FIELDS = listOf(
    FieldInfo(SetupField.TANK, "Tank capacity", "L", "From the tank manufacturer's specifications"),
    FieldInfo(
        SetupField.WIDTH, "Effective spray width", "m",
        "Distance between the outside nozzles plus the distance between two adjacent nozzles",
    ),
    FieldInfo(SetupField.CHEM_RATE, "Chemical application rate", "L/ha", "From the chemical manufacturer's guidelines"),
    FieldInfo(SetupField.AREA, "Paddock size", "ha", "Measure with the Google Earth 'measure' tool"),
    FieldInfo(SetupField.SPEED, "Speed of travel", "km/h", "Usually 5 to 10 km/h. Check with a GPS speedometer app"),
)

/** Callbacks for the Setup tab, apart from the additives list. */
data class SetupActions(
    val onFieldChange: (SetupField, String) -> Unit,
    val onBoomChange: (BoomSpec) -> Unit,
    val onDropletsChange: (DropletSpec) -> Unit,
)

/** Tab 2: sprayer and paddock values, boom height, the optional droplet check and additives. */
@Composable
fun SetupTab(
    form: JobForm,
    result: CalcResult?,
    actions: SetupActions,
    additives: AdditiveActions,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxHeight().readableWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SectionCard("Sprayer and paddock") {
                FIELDS.forEach { info -> SetupInput(info, form.setupText(info.field), actions.onFieldChange) }
            }
        }
        item { BoomHeightCard(form.boom, result?.boomHeight, actions.onBoomChange) }
        item { DropletCard(form.droplets, form.nozzleSpec.toSpec(), result?.droplets, actions.onDropletsChange) }
        item { AdditivesEditor(form.additives, additives) }
    }
}

@Composable
private fun SetupInput(info: FieldInfo, text: String, onFieldChange: (SetupField, String) -> Unit) {
    val invalid = text.isNotBlank() && parsePositive(text) == null
    NumberField(
        value = text,
        onValueChange = { onFieldChange(info.field, it) },
        label = info.label,
        modifier = Modifier.fillMaxWidth(),
        unit = info.unit,
        help = info.help,
        error = if (invalid) "Enter a number greater than 0" else null,
    )
}
