package io.github.lgm_enterprises.boomspray.ui.about

import io.github.lgm_enterprises.boomspray.domain.model.NozzleLimit
import io.github.lgm_enterprises.boomspray.domain.model.NozzleType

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

private val GRDC_GUIDE = FormulaSource(
    "GRDC, Standard nozzle selection guide, 50 cm and 38.1 cm (L/min for each size and pressure)",
    "https://grdc.com.au/__data/assets/pdf_file/0023/614147/nozzle-selection-guide-50-cm-38-1-cm-grdc-241126.pdf",
)

private val ISO_NOZZLES = FormulaSource(
    "ISO 10625:2018, nozzle sizes, colours and rated flows (preview)",
    "https://cdn.standards.iteh.ai/samples/70624/b487a5c250ed47d58af5d6e4daf78a62/ISO-10625-2018.pdf",
)

private val OSU_PRESSURE = FormulaSource(
    "Oklahoma State University, Calibrating a low pressure ground sprayer (four times the pressure doubles the flow)",
    "https://extension.okstate.edu/fact-sheets/calibrating-a-low-pressure-ground-sprayer-boom-mounted-nozzles",
)

private val GRDC_RATE = FormulaSource(
    "GRDC Spray Application Manual, section 8.9 (L/ha formula)",
    "$GRDC_MODULE_8/8.9-fenceline-nozzles-and-other-banded-applications",
)

private val GRDC_HEIGHT = FormulaSource(
    "GRDC Spray Application Manual, section 14.2 (nozzle height)",
    "$GRDC_MANUAL_URL/spraying-system-components-and-set-up/module-14-boom-stability-and-height-control/" +
        "14.2-importance-of-nozzle-height",
)

private val GRDC_PWM = FormulaSource(
    "GRDC Spray Application Manual, section 17.3 (PWM boom height)",
    "$GRDC_MANUAL_URL/selecting-a-spraying-system/module-17-pulse-width-modulation-systems/17.3-operational-considerations",
)

private val GRDC_POCKET_GUIDE = FormulaSource(
    "GRDC, Nozzle selection: the back pocket guide (nozzle types, pressures and spray quality)",
    "https://grdc.com.au/__data/assets/pdf_file/0034/618847/nozzle-selection-back-pocket-guide-grdc-20250307.pdf",
)

/** The app's formulas, in the order they are used. Keep in step with the domain package. */
val FORMULA_REFERENCES: List<FormulaReference> = listOf(
    FormulaReference(
        title = "Rated nozzle flow",
        formula = "Rated flow (L/min) = nozzle size ÷ 10 × 3.785 × √(pressure (bar) ÷ 2.758)",
        note = "A nozzle's size is its flow in tenths of a US gallon a minute at 40 psi (2.758 bar), so sizes 015 " +
            "and 025 count as 1.5 and 2.5. Example: size 02 at 3 bar is 0.2 × 3.785 × √(3 ÷ 2.758) = 0.79 L/min, " +
            "as in GRDC's guide. ISO 10625 rounds this to 0.8.",
        sources = listOf(GRDC_GUIDE, ISO_NOZZLES, OSU_PRESSURE),
    ),
    FormulaReference(
        title = "Nozzle check",
        formula = "Percentage = reading ÷ rated flow × 100\nLimits = rated flow " +
            NozzleLimit.entries.joinToString(" or ") { "±${it.percent}%" },
        note = "GRDC says to discard nozzles that are 5% or more from the maker's specification.",
        sources = listOf(GRDC_NOZZLES),
    ),
    FormulaReference(
        title = "Spray width",
        formula = "Width (m) = number of nozzles × nozzle spacing (m)",
        note = "Same as the distance between the outside nozzles plus one nozzle spacing. " +
            "Example: 30 nozzles × 0.5 m = 15 m.",
        sources = listOf(GRDC_WIDTH, WA_HANDBOOK),
    ),
    FormulaReference(
        title = "Boom height",
        formula = "Nozzle spacing = spray width ÷ number of nozzles\n" +
            "Minimum height = nozzle spacing ÷ tan(fan angle ÷ 2)",
        note = "Example: 0.5 m ÷ tan(55°) = 0.35 m for 110° nozzles. At this height each fan reaches the point " +
            "below the next nozzle. It is theoretical: GRDC says many users set 0.5 m, and at least 0.7 m for PWM.",
        sources = listOf(GRDC_HEIGHT, GRDC_PWM),
    ),
    FormulaReference(
        title = "Recommended pressure",
        formula = NozzleType.entries.joinToString("\n") {
            "${it.label}: ${it.range.bestFrom} to ${it.range.sureTo} bar"
        },
        note = "The range depends on the nozzle and is the same for every size. TeeJet DG and TT and Hardi LD have " +
            "ranges of their own. Most types also work a little lower, which the app calls acceptable. Only some " +
            "nozzles go higher, which it calls too high. Your nozzle maker's chart comes first.",
        sources = listOf(GRDC_POCKET_GUIDE),
    ),
    FormulaReference(
        title = "Droplet size",
        formula = "Meets the label when the nozzle's category is the same as or coarser than the label's",
        note = "From finest to coarsest: XF, VF, F, M, C, VC, XC, UC. You look up both categories.",
        sources = listOf(GRDC_POCKET_GUIDE),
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
        note = "Water = tank capacity - herbicide - additives.",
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
