package io.github.lgm_enterprises.boomspray.ui.progress

import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.DropletStatus
import io.github.lgm_enterprises.boomspray.ui.JobForm
import io.github.lgm_enterprises.boomspray.ui.SetupField
import io.github.lgm_enterprises.boomspray.ui.parsePositive

/** The three steps of a calibration, in order. */
enum class Step { NOZZLES, SETUP, RESULTS }

/** Indicator shown under a step's tab name. */
enum class StepMark { NONE, DONE, WARNING }

data class StepState(val step: Step, val mark: StepMark)

/**
 * Rules for which steps are shown and how they are marked.
 * Nozzles is only ticked once the readings have been checked against a nozzle size and pressure.
 * A nozzle outside its limit puts a warning on both Nozzles and Results.
 * Setup appears once every nozzle has a reading; Results appears once Setup is complete too.
 */
object StepProgress {

    fun nozzlesComplete(form: JobForm): Boolean = form.firstBlankReading() == null

    fun missingSetupFields(form: JobForm): List<SetupField> =
        SetupField.entries.filter { parsePositive(form.setupText(it)) == null }

    fun setupComplete(form: JobForm): Boolean = missingSetupFields(form).isEmpty()

    /** The steps to show as tabs, each with its indicator. Nozzles is always shown. */
    fun visibleSteps(form: JobForm, result: CalcResult?): List<StepState> {
        val nozzlesDone = nozzlesComplete(form)
        val setupDone = setupComplete(form)
        return buildList {
            add(StepState(Step.NOZZLES, nozzlesMark(nozzlesDone, result)))
            if (nozzlesDone) add(StepState(Step.SETUP, setupMark(setupDone, result)))
            if (nozzlesDone && setupDone) add(StepState(Step.RESULTS, resultsMark(result)))
        }
    }

    private fun nozzlesMark(complete: Boolean, result: CalcResult?): StepMark {
        return when {
            nozzlesOutside(result) -> StepMark.WARNING
            complete && result?.nozzles?.ratedMlMin != null -> StepMark.DONE
            else -> StepMark.NONE
        }
    }

    private fun setupMark(complete: Boolean, result: CalcResult?): StepMark = when {
        dropletsNeedAction(result) -> StepMark.WARNING
        complete -> StepMark.DONE
        else -> StepMark.NONE
    }

    private fun resultsMark(result: CalcResult?): StepMark {
        val plan = result?.plan ?: return StepMark.NONE
        val warning = plan.ratesConflict || nozzlesOutside(result) || dropletsNeedAction(result)
        return if (warning) StepMark.WARNING else StepMark.DONE
    }

    private fun nozzlesOutside(result: CalcResult?): Boolean = (result?.nozzles?.outsideCount ?: 0) > 0

    private fun dropletsNeedAction(result: CalcResult?): Boolean =
        result?.droplets?.status.let { it == DropletStatus.TOO_FINE || it == DropletStatus.RECHECK }
}
