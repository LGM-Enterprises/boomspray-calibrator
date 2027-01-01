package io.github.lgm_enterprises.boomspray.ui.results

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import io.github.lgm_enterprises.boomspray.ui.Amount
import io.github.lgm_enterprises.boomspray.ui.common.LocalUnitSystem
import io.github.lgm_enterprises.boomspray.ui.common.PlainCard
import io.github.lgm_enterprises.boomspray.ui.common.SectionTitle

/** What goes into one tank, in the order it is listed. Water and herbicide come first. */
data class TankMix(val title: String, val note: String, val lines: List<MixLine>)

data class MixLine(val name: String, val amount: Amount, val main: Boolean = false)

/**
 * Tank mix with one line per product and the amounts lined up on the right.
 * [primary] uses the largest numbers, for the tank the operator fills most often.
 */
@Composable
fun MixCard(mix: TankMix, primary: Boolean) {
    val type = MaterialTheme.typography
    val large = if (primary) type.headlineLarge else type.headlineSmall
    val small = if (primary) type.headlineSmall else type.titleLarge
    PlainCard {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
                SectionTitle(mix.title, Modifier.weight(1f).alignByBaseline())
                Text(mix.note, Modifier.alignByBaseline(), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            mix.lines.forEachIndexed { i, line ->
                if (i > 0) HorizontalDivider()
                MixRow(line, if (line.main) large else small)
            }
        }
    }
}

@Composable
private fun MixRow(line: MixLine, style: TextStyle) {
    val unitWidth = if (LocalUnitSystem.current == UnitSystem.US) 40.dp else 24.dp
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(line.name, Modifier.weight(1f).alignByBaseline(), style = MaterialTheme.typography.bodyLarge)
        Text(line.amount.value, Modifier.alignByBaseline(), style = style, fontWeight = FontWeight.Bold)
        // A fixed width, so the numbers line up whichever unit each is in.
        Text(line.amount.unit, Modifier.alignByBaseline().widthIn(min = unitWidth))
    }
}
