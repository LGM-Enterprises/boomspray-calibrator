package io.github.lgm_enterprises.boomspray.data

import io.github.lgm_enterprises.boomspray.domain.model.BoomSpec
import io.github.lgm_enterprises.boomspray.domain.model.DropletSize
import io.github.lgm_enterprises.boomspray.domain.model.DropletSpec
import io.github.lgm_enterprises.boomspray.domain.model.FanAngle
import io.github.lgm_enterprises.boomspray.domain.model.NozzleModel
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize
import io.github.lgm_enterprises.boomspray.domain.model.NozzleType
import kotlinx.serialization.Serializable

/** Missing from jobs saved before boom height was added, so every field needs a default. */
@Serializable
data class BoomSpecDto(val fanAngle: Int? = null, val pwm: Boolean = false) {
    fun toSpec() = BoomSpec(FanAngle.fromDegrees(fanAngle), pwm)
}

/** Missing from jobs saved before the droplet check was added, so every field needs a default. */
@Serializable
data class DropletSpecDto(
    val enabled: Boolean = false,
    val nozzle: String? = null,
    val labelMinimum: String? = null,
    val chosenSizeCode: String? = null,
    val chosenPressureBar: Double? = null,
    val chosenType: String? = null,
    val chosenModel: String? = null,
) {
    fun toSpec() = DropletSpec(
        enabled = enabled,
        nozzle = DropletSize.fromSymbol(nozzle),
        labelMinimum = DropletSize.fromSymbol(labelMinimum),
        chosenSize = NozzleSize.fromCode(chosenSizeCode),
        chosenPressureBar = chosenPressureBar,
        chosenType = NozzleType.fromName(chosenType),
        chosenModel = NozzleModel.fromName(chosenModel),
    )

    companion object {
        fun from(spec: DropletSpec) = DropletSpecDto(
            enabled = spec.enabled,
            nozzle = spec.nozzle?.symbol,
            labelMinimum = spec.labelMinimum?.symbol,
            chosenSizeCode = spec.chosenSize?.code,
            chosenPressureBar = spec.chosenPressureBar,
            chosenType = spec.chosenType?.name,
            chosenModel = spec.chosenModel?.name,
        )
    }
}
