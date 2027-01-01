package io.github.lgm_enterprises.boomspray.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.ui.JobForm
import io.github.lgm_enterprises.boomspray.ui.SetupField
import io.github.lgm_enterprises.boomspray.ui.common.CHANGE_UNIT_TIP
import io.github.lgm_enterprises.boomspray.ui.common.HelpText
import io.github.lgm_enterprises.boomspray.ui.common.LocalUnitSystem
import io.github.lgm_enterprises.boomspray.ui.common.NumberField
import io.github.lgm_enterprises.boomspray.ui.common.SectionCard
import io.github.lgm_enterprises.boomspray.ui.common.isLargeText
import io.github.lgm_enterprises.boomspray.ui.parsePositive

private data class FieldInfo(
    val field: SetupField,
    val label: String,
    val help: String,
    /** Null to use the unit for what the field measures. */
    val unit: String? = null,
    /** Makes the unit a button. */
    val onUnitClick: (() -> Unit)? = null,
)

private val TANK = FieldInfo(SetupField.TANK, "Tank capacity", "From the tank manufacturer's specifications.")
private val WIDTH = FieldInfo(
    SetupField.WIDTH, "Spray width",
    "Spray width: the distance between the outside nozzles plus the distance between two adjacent nozzles.",
)
private val SPEED =
    FieldInfo(SetupField.SPEED, "Speed of travel", "Usually 5 to 10 km/h (3 to 6 mph). Check with a GPS speedometer app.")
private val AREA = FieldInfo(SetupField.AREA, "Paddock size", "Measure with the Google Earth 'measure' tool.")
private val CHEM_RATE =
    FieldInfo(SetupField.CHEM_RATE, "Chemical rate", "From the chemical manufacturer's guidelines.")

/** The five values every job needs. */
@Composable
fun SetupFields(form: JobForm, onChange: (SetupField, String) -> Unit, onAreaUnit: () -> Unit) {
    val area = AREA.copy(unit = form.area.unit.label, onUnitClick = onAreaUnit)
    SectionCard("Sprayer") {
        FieldGroup(listOf(TANK, WIDTH), form, onChange)
        FieldGroup(listOf(SPEED), form, onChange)
    }
    SectionCard("Paddock and chemical") {
        FieldGroup(listOf(area, CHEM_RATE), form, onChange)
        HelpText(CHANGE_UNIT_TIP)
    }
}

/** Boxes side by side, or one under another at large text sizes. Help shows only for the box being typed in. */
@Composable
private fun FieldGroup(fields: List<FieldInfo>, form: JobForm, onChange: (SetupField, String) -> Unit) {
    var focused by remember { mutableStateOf<SetupField?>(null) }
    val box = @Composable { info: FieldInfo, modifier: Modifier ->
        val watched = modifier.onFocusChanged {
            if (it.isFocused) focused = info.field else if (focused == info.field) focused = null
        }
        SetupInput(info, form.setupText(info.field), watched, onChange)
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (isLargeText()) {
            fields.forEach { box(it, Modifier.fillMaxWidth()) }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                fields.forEach { box(it, Modifier.weight(1f)) }
            }
        }
        fields.firstOrNull { it.field == focused }?.let { HelpText(it.help) }
    }
}

@Composable
private fun SetupInput(info: FieldInfo, text: String, modifier: Modifier, onChange: (SetupField, String) -> Unit) {
    val invalid = text.isNotBlank() && parsePositive(text) == null
    NumberField(
        value = text,
        onValueChange = { onChange(info.field, it) },
        label = info.label,
        modifier = modifier,
        unit = info.unit ?: info.field.measure?.unit(LocalUnitSystem.current)?.label,
        error = if (invalid) "Must be more than 0" else null,
        onUnitClick = info.onUnitClick,
    )
}
