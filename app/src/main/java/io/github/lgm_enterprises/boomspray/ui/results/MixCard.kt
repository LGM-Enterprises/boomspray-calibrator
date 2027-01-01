package io.github.lgm_enterprises.boomspray.ui.results

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.ui.Format
import io.github.lgm_enterprises.boomspray.ui.common.SectionCard
import io.github.lgm_enterprises.boomspray.ui.common.ValueRow

/** What goes into one tank. Amounts are held in litres, additives in ml. */
data class TankMix(
    val waterL: Double?,
    val herbicideL: Double?,
    val additivesMl: List<Pair<String, Double?>>,
)

/**
 * Tank mix with water and herbicide in large type.
 * [primary] uses the largest size, for the tank the operator fills most often.
 */
@Composable
fun MixCard(title: String, mix: TankMix, primary: Boolean) {
    val style = if (primary) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge
    SectionCard(title) {
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            BigAmount("Water", Format.num(mix.waterL, 1) + " L", style)
            BigAmount("Herbicide", Format.herbicide(mix.herbicideL), style)
        }
        mix.additivesMl.forEach { (name, ml) -> ValueRow(name, Format.num(ml, 0), "ml") }
    }
}

@Composable
private fun BigAmount(label: String, value: String, style: TextStyle) {
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(value, style = style)
    }
}
