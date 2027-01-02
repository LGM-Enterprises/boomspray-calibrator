package io.github.lgm_enterprises.boomspray.ui.about

import androidx.annotation.RawRes
import io.github.lgm_enterprises.boomspray.R

/** Who made something in the app, and the full text of the licence it is under. */
data class LicenceNotice(
    val title: String,
    val covers: List<String>,
    @param:RawRes val textRes: Int,
)

/** The app's own licence, then everything it includes from others. Keep in step with libs.versions.toml. */
val LICENCE_NOTICES: List<LicenceNotice> = listOf(
    LicenceNotice(
        title = "This app: MIT licence",
        covers = listOf("Copyright © 2026-2027 LGM Enterprises"),
        textRes = R.raw.licence_mit,
    ),
    LicenceNotice(
        title = "Included in the app: Apache License 2.0",
        covers = listOf(
            "AndroidX libraries, including Jetpack Compose, Material 3, Lifecycle and Room: " +
                "The Android Open Source Project",
            "Kotlin, kotlinx.coroutines and kotlinx.serialization: JetBrains and contributors",
            "JetBrains annotations: JetBrains",
            "JSpecify: The JSpecify Authors",
            "Guava ListenableFuture and Material icons: Google",
        ),
        textRes = R.raw.licence_apache_2_0,
    ),
)

/** Joins the fixed-width lines of a licence file into paragraphs, so they wrap to the phone's width. */
fun licenceParagraphs(text: String): List<String> =
    text.replace("\r\n", "\n")
        .split(Regex("\\n\\s*\\n"))
        .map { block -> block.lines().joinToString(" ") { it.trim() }.trim() }
        .filter { it.isNotEmpty() }
