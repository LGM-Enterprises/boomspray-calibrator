package io.github.lgm_enterprises.boomspray

import android.app.Application
import io.github.lgm_enterprises.boomspray.data.JobRepository
import io.github.lgm_enterprises.boomspray.data.RoomJobRepository
import io.github.lgm_enterprises.boomspray.data.SharedAppearancePrefs
import io.github.lgm_enterprises.boomspray.data.SharedTutorialPrefs
import io.github.lgm_enterprises.boomspray.data.SharedUnitPrefs
import io.github.lgm_enterprises.boomspray.data.SharedVoicePrefs
import io.github.lgm_enterprises.boomspray.data.TutorialPrefs
import io.github.lgm_enterprises.boomspray.data.UnitPrefs
import io.github.lgm_enterprises.boomspray.data.VoicePrefs
import io.github.lgm_enterprises.boomspray.data.db.AppDatabase
import io.github.lgm_enterprises.boomspray.domain.Calculator
import io.github.lgm_enterprises.boomspray.domain.SprayCalculator
import io.github.lgm_enterprises.boomspray.ui.theme.AppearanceState

/** Creates the app's shared objects once (simple manual dependency injection). */
class BoomsprayApp : Application() {
    val jobRepository: JobRepository by lazy {
        RoomJobRepository(AppDatabase.create(this).jobDao())
    }
    val calculator: Calculator by lazy { SprayCalculator() }
    val tutorialPrefs: TutorialPrefs by lazy { SharedTutorialPrefs(this) }
    val voicePrefs: VoicePrefs by lazy { SharedVoicePrefs(this) }
    val unitPrefs: UnitPrefs by lazy { SharedUnitPrefs(this) }
    val appearance: AppearanceState by lazy { AppearanceState(SharedAppearancePrefs(this)) }
}
