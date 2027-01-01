package io.github.lgm_enterprises.boomspray.data

import io.github.lgm_enterprises.boomspray.domain.model.Appearance

/** How the app looks, kept on this phone. */
interface AppearancePrefs {
    var appearance: Appearance
}
