package io.github.lgm_enterprises.boomspray.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.BoomHeightResult
import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.domain.model.FanAngle
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import io.github.lgm_enterprises.boomspray.ui.BoomText
import io.github.lgm_enterprises.boomspray.ui.common.CheckboxRow
import io.github.lgm_enterprises.boomspray.ui.common.FoldSection
import io.github.lgm_enterprises.boomspray.ui.common.LocalUnitSystem
import io.github.lgm_enterprises.boomspray.ui.common.ValueRow

/** Fan angle and PWM choices, with the boom height they give. */
@Composable
fun BoomHeightSection(spec: BoomSpec, result: BoomHeightResult?, onChange: (BoomSpec) -> Unit) {
    val system = LocalUnitSystem.current
    FoldSection("Boom height", SetupSummaries.boomHeight(spec, result, system)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Fan angle")
            FanAngle.entries.forEach { angle ->
                FilterChip(
                    selected = angle == spec.fanAngle,
                    onClick = { onChange(spec.copy(fanAngle = angle)) },
                    label = { Text("${angle.degrees}°") },
                )
            }
        }
        CheckboxRow("PWM (pulsing nozzles)", spec.pwm) { onChange(spec.copy(pwm = it)) }
        if (result == null) {
            Text("Choose the fan angle and enter the spray width to see the height.")
        } else {
            BoomHeightRows(result, system)
        }
    }
}

@Composable
private fun BoomHeightRows(result: BoomHeightResult, system: UnitSystem) {
    ValueRow("Calculated minimum above target", BoomText.height(result.minimumM, system))
    result.publishedM?.let { ValueRow(BoomText.publishedLabel(result), BoomText.height(it, system)) }
    Text(BoomText.heightNote(result))
}
