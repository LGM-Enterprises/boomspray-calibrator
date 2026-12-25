package io.github.lgm_enterprises.boomspray.ui.about

import io.github.lgm_enterprises.boomspray.domain.NozzleCheck

/** Home page of the Grains Research and Development Corporation (GRDC) spray manual. */
const val GRDC_MANUAL_URL =
    "https://grdc.com.au/resources-and-publications/grownotes/technical-manuals/spray-application-manual"

/** A published page that a formula was checked against. */
data class FormulaSource(val name: String, val url: String)

/** One calculation the app does. With no [sources] it is shown as the app's own arithmetic. */
data class FormulaReference(
    val title: String,
    val formula: String,
    val note: String? = null,
    val sources: List<FormulaSource> = emptyList(),
)

private val WA_HANDBOOK = FormulaSource(
    "WA Department of Agriculture, Declared Plant Control Handbook (2002), section 3.5",
    "https://library.dbca.wa.gov.au/FullTextFiles/135508-2002.pdf",
)

private val AWRI_NOTES = FormulaSource(
    "Australian Wine Research Institute, Calculating chemical rates",
    "https://www.awri.com.au/wp-content/uploads/2015/09/calculating-chemical-rates-viti-notes.pdf",
)

private const val GRDC_MODULE_8 = "$GRDC_MANUAL_URL/preparing-for-spraying/module-8-calibration-of-the-spray-system"

private val GRDC_WIDTH = FormulaSource(
    "GRDC Spray Application Manual, section 8.3 (nozzle spacing)",
    "$GRDC_MODULE_8/8.3-section-widths-and-nozzle-spacing",
)

private val GRDC_NOZZLES = FormulaSource(
    "GRDC Spray Application Manual, section 8.4 (nozzle outputs)",
    "$GRDC_MODULE_8/8.4-pressure-at-the-nozzle-and-nozzle-outputs",
)

private val GRDC_RATE = FormulaSource(
    "GRDC Spray Application Manual, section 8.9 (L/ha formula)",
    "$GRDC_MODULE_8/8.9-fenceline-nozzles-and-other-banded-applications",
)

/** The app's formulas, in the order they are used. Keep in step with SprayCalculator and NozzleCheck. */
val FORMULA_REFERENCES: List<FormulaReference> = listOf(
    FormulaReference(
        title = "Nozzle check",
        formula = "Average = total of all nozzles ÷ nozzles tested\nLimits = average ± ${NozzleCheck.LIMIT_PERCENT}%",
        sources = listOf(GRDC_NOZZLES, WA_HANDBOOK),
    ),
    FormulaReference(
        title = "Effective spray width",
        formula = "Width (m) = number of nozzles × nozzle spacing (m)",
        note = "Same as the distance between the outside nozzles plus one nozzle spacing. " +
            "Example: 30 nozzles × 0.5 m = 15 m.",
        sources = listOf(GRDC_WIDTH, WA_HANDBOOK),
    ),
    FormulaReference(
        title = "Spray application rate",
        formula = "L/ha = 600 × total nozzle output (L/min) ÷ (width (m) × speed (km/h))",
        note = "Example: 600 × 12.75 ÷ (15 × 10) = 51 L/ha.",
        sources = listOf(GRDC_RATE, WA_HANDBOOK),
    ),
    FormulaReference(
        title = "Herbicide in each full tank",
        formula = "Litres = tank capacity (L) × chemical rate (L/ha) ÷ spray application rate (L/ha)",
        note = "Water = tank capacity - herbicide.",
        sources = listOf(WA_HANDBOOK),
    ),
    FormulaReference(
        title = "Paddock totals and final part tank",
        formula = "Total mix (L) = paddock size (ha) × spray application rate (L/ha)\n" +
            "Total herbicide (L) = paddock size (ha) × chemical rate (L/ha)\n" +
            "Full tanks = total mix ÷ tank capacity, rounded down",
        note = "The final part tank is whatever is left after the full tanks.",
    ),
    FormulaReference(
        title = "Additives",
        formula = "ml = dose (ml per 100 L) × litres of mix in the tank ÷ 100",
        sources = listOf(AWRI_NOTES),
    ),
)
