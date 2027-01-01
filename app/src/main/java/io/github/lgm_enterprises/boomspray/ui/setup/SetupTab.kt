package io.github.lgm_enterprises.boomspray.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.DropletSpec
import io.github.lgm_enterprises.boomspray.ui.JobForm
import io.github.lgm_enterprises.boomspray.ui.SetupField
import io.github.lgm_enterprises.boomspray.ui.common.TitledCard
import io.github.lgm_enterprises.boomspray.ui.common.readableWidth
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialTarget
import io.github.lgm_enterprises.boomspray.ui.tutorial.tutorialTarget

/** Callbacks for the Setup tab, apart from the additives list. */
data class SetupActions(
    val onFieldChange: (SetupField, String) -> Unit,
    val onAreaUnit: () -> Unit,
    val onBoomChange: (BoomSpec) -> Unit,
    val onDropletsChange: (DropletSpec) -> Unit,
    val onSeeResults: () -> Unit,
)

/** Tab 2: sprayer and paddock values, then the optional extras folded to one line each. */
@Composable
fun SetupTab(
    form: JobForm,
    result: CalcResult,
    actions: SetupActions,
    additives: AdditiveActions,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).readableWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.tutorialTarget(TutorialTarget.SETUP_FIELDS),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) { SetupFields(form, actions.onFieldChange, actions.onAreaUnit) }
            TitledCard("Optional") {
                AdditivesEditor(form.additives, additives)
                HorizontalDivider()
                BoomHeightSection(form.boom, result.boomHeight, actions.onBoomChange)
                HorizontalDivider()
                DropletSection(form.droplets, form.nozzleSpec.toSpec(), result.droplets, actions.onDropletsChange)
            }
        }
        SetupBar(form, result, actions.onSeeResults)
    }
}
