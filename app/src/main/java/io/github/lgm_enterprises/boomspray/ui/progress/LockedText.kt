package io.github.lgm_enterprises.boomspray.ui.progress

import io.github.lgm_enterprises.boomspray.ui.JobForm

/** Says what to do to open a locked [step], or null when it is already open. */
fun lockedText(step: Step, form: JobForm): String? {
    val firstBlank = form.firstBlankReading()
    return when {
        step == Step.NOZZLES -> null
        firstBlank != null -> "${nozzlesToEnter(form, firstBlank)} to open ${stepTitle(step)}."
        step == Step.RESULTS -> when (val missing = StepProgress.missingSetupFields(form).size) {
            0 -> null
            1 -> "Fill in 1 more box in Setup to open Results."
            else -> "Fill in $missing more boxes in Setup to open Results."
        }
        else -> null
    }
}

private fun nozzlesToEnter(form: JobForm, firstBlank: Int): String {
    val left = form.nozzleCount - form.enteredReadings()
    return when {
        left == 1 -> "Enter nozzle ${firstBlank + 1}"
        left == form.nozzleCount -> "Enter all $left nozzles"
        else -> "Enter the other $left nozzles"
    }
}

fun stepTitle(step: Step): String = when (step) {
    Step.NOZZLES -> "Nozzles"
    Step.SETUP -> "Setup"
    Step.RESULTS -> "Results"
}
