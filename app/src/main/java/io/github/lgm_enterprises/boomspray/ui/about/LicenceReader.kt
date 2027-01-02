package io.github.lgm_enterprises.boomspray.ui.about

import android.content.res.Resources

/** Reads a licence's text from the app's files, split into paragraphs. */
fun readLicence(resources: Resources, notice: LicenceNotice): List<String> =
    licenceParagraphs(resources.openRawResource(notice.textRes).bufferedReader().use { it.readText() })
