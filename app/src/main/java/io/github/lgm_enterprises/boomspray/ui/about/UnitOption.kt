package io.github.lgm_enterprises.boomspray.ui.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import io.github.lgm_enterprises.boomspray.ui.common.LocalUnitSystem
import io.github.lgm_enterprises.boomspray.ui.common.SectionTitle

/** Changes every unit in the app at once. */
@Composable
fun UnitOption(onChange: (UnitSystem) -> Unit) {
    val chosen = LocalUnitSystem.current
    SectionTitle("Units")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        UnitSystem.entries.forEach { system ->
            FilterChip(selected = system == chosen, onClick = { onChange(system) }, label = { Text(system.label) })
        }
    }
    Text(
        "Changes every unit. Pressure and paddock size can also be changed by tapping their unit. " +
            "US gallons and fluid ounces are used, not imperial.",
        style = MaterialTheme.typography.bodyMedium,
    )
}
