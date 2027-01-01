package io.github.lgm_enterprises.boomspray.ui.results

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.DropletStatus
import io.github.lgm_enterprises.boomspray.ui.BoomText
import io.github.lgm_enterprises.boomspray.ui.common.SectionCard
import io.github.lgm_enterprises.boomspray.ui.setup.BoomHeightRows

/** Boom height and droplet size, for whichever of the two has been filled in. */
@Composable
fun BoomCard(result: CalcResult) {
    val droplets = result.droplets?.takeIf { it.status != DropletStatus.INCOMPLETE }
    if (result.boomHeight == null && droplets == null) return
    SectionCard("Boom height and droplets") {
        result.boomHeight?.let { BoomHeightRows(it) }
        droplets?.let { Text("Droplet size: " + BoomText.dropletVerdict(it)) }
    }
}
