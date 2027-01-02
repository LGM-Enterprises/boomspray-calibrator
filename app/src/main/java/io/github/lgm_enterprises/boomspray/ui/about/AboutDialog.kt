package io.github.lgm_enterprises.boomspray.ui.about

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.R

private enum class AboutPage { INFO, OPTIONS, FORMULAS, LICENCES }

/** The About box. Options, "Formulas and sources" and Licences swap it for another box, and closing that returns here. */
@Composable
fun AboutDialog(options: AppOptions, onShowTutorial: () -> Unit, onDismiss: () -> Unit) {
    var page by rememberSaveable { mutableStateOf(AboutPage.INFO) }
    when (page) {
        AboutPage.INFO -> AppInfoDialog(onOpen = { page = it }, onShowTutorial, onDismiss)
        AboutPage.OPTIONS -> OptionsDialog(options) { page = AboutPage.INFO }
        AboutPage.FORMULAS -> FormulasDialog { page = AboutPage.INFO }
        AboutPage.LICENCES -> LicencesDialog { page = AboutPage.INFO }
    }
}

/** App name, version, licence, links to the GRDC manual, privacy policy and source code, and a tutorial replay. */
@Composable
private fun AppInfoDialog(onOpen: (AboutPage) -> Unit, onShowTutorial: () -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val version = remember { versionName(context) }
    val uriHandler = LocalUriHandler.current
    val privacyUrl = stringResource(R.string.privacy_policy_url)
    val sourceUrl = stringResource(R.string.source_code_url)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.app_name)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
                Text("Version $version", style = MaterialTheme.typography.bodyMedium)
                Text("Free and open source under the MIT licence.", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Your data stays on your phone unless you share it or Android backs it up.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    "Calibration method checked against the GRDC Spray Application Manual.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                LinkButton("Options") { onOpen(AboutPage.OPTIONS) }
                LinkButton("GRDC manual") { uriHandler.openUri(GRDC_MANUAL_URL) }
                LinkButton("Formulas and sources") { onOpen(AboutPage.FORMULAS) }
                LinkButton("Licences") { onOpen(AboutPage.LICENCES) }
                LinkButton("Privacy policy") { uriHandler.openUri(privacyUrl) }
                LinkButton("Source code") { uriHandler.openUri(sourceUrl) }
                LinkButton("Show tutorial") {
                    onDismiss()
                    onShowTutorial()
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

@Composable
private fun LinkButton(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick) { Text(label) }
}

private fun versionName(context: Context): String =
    runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
        .getOrNull() ?: "unknown"
