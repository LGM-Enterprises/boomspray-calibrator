package io.github.lgm_enterprises.boomspray.ui

import io.github.lgm_enterprises.boomspray.domain.model.AreaUnit

private const val AREA_DECIMALS = 3

/**
 * The paddock size box's unit. [exactHa] is the unrounded size behind a converted number, so changing units
 * never alters it. It is null once the box is typed in.
 */
data class PaddockArea(val unit: AreaUnit = AreaUnit.HECTARES, val exactHa: Double? = null) {
    /** The size in hectares when the box shows [text]. */
    fun hectares(text: String): Double? = parsePositive(text)?.let { exactHa ?: unit.toHa(it) }
}

fun areaNumber(ha: Double?, unit: AreaUnit): String = ha?.let { roundedInput(unit.fromHa(it), AREA_DECIMALS) }.orEmpty()

/** The same paddock size in another unit. A box without a usable number is left as typed. */
fun JobForm.inAreaUnit(new: AreaUnit): JobForm {
    if (new == area.unit) return this
    val ha = area.hectares(setupText(SetupField.AREA)) ?: return copy(area = PaddockArea(new))
    return copy(setup = setup + (SetupField.AREA to areaNumber(ha, new)), area = PaddockArea(new, ha))
}
