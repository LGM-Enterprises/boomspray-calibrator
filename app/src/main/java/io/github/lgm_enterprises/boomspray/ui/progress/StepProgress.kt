package io.github.lgm_enterprises.boomspray.ui.progress

import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.DropletStatus
import io.github.lgm_enterprises.boomspray.ui.JobForm
import io.github.lgm_enterprises.boomspray.ui.SetupField
import io.github.lgm_enterprises.boomspray.ui.parsePositive

/** The three steps of a calibration, in order. */
enum class Step { NOZZLES, SETUP, RESULTS }

/** Indicator shown with a step's tab name. LOCKED steps can't be opened yet. */
enum class StepMark { NONE, DONE, WARNING, LOCKED }

data class StepState(val step: Step, val mark: StepMark)

/**
 * Rules for which steps can be opened and how they are marked.
 * Nozzles is only ticked once the readings have been checked against a nozzle size and pressure.
 * A nozzle outside its limit puts a warning on both Nozzles and Results.
 * Setup opens once every nozzle has a reading; Results opens once Setup is complete too.
 */
object StepProgress {

    fun nozzlesComplete(form: JobForm): Boolean = form.firstBlankReading() == null

    fun missingSetupFields(form: JobForm): List<SetupField> =
        SetupField.entries.filter { parsePositive(form.setupText(it)) == null }

    fun setupComplete(form: JobForm): Boolean = missingSetupFields(form).isEmpty()

    /** Every step for the tab bar, with the ones that can't be opened yet marked as locked. */
    fun allSteps(form: JobForm, result: CalcResult?): List<StepState> {
        val open = visibleSteps(form, result)
        return Step.entries.map { step -> open.firstOrNull { it.step == step } ?: StepState(step, StepMark.LOCKED) }
    }

    /** The steps that can be opened, each with its indicator. Nozzles is always open. */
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
        val warning = result.mixImpossible || nozzlesOutside(result) || dropletsNeedAction(result)
        return if (warning) StepMark.WARNING else StepMark.DONE
    }

    private fun nozzlesOutside(result: CalcResult?): Boolean = (result?.nozzles?.outsideCount ?: 0) > 0

    private fun dropletsNeedAction(result: CalcResult?): Boolean =
        result?.droplets?.status.let { it == DropletStatus.TOO_FINE || it == DropletStatus.RECHECK }
}
