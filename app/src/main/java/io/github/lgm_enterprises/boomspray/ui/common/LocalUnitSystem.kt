package io.github.lgm_enterprises.boomspray.ui.common

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem

/** The units everything on screen is shown in. */
val LocalUnitSystem: ProvidableCompositionLocal<UnitSystem> = compositionLocalOf { UnitSystem.METRIC }
