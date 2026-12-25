package io.github.lgm_enterprises.boomspray.ui.about

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.R

/** App name, version, licence, links to the privacy policy and source code, and a tutorial replay. */
@Composable
fun AboutDialog(onShowTutorial: () -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val version = remember { versionName(context) }
    val uriHandler = LocalUriHandler.current
    val privacyUrl = stringResource(R.string.privacy_policy_url)
    val sourceUrl = stringResource(R.string.source_code_url)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.app_name)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Version $version", style = MaterialTheme.typography.bodyMedium)
                Text("Free and open source under the GPL-3.0 licence.", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Your data stays on your phone unless you share it or Android backs it up.",
                    style = MaterialTheme.typography.bodyMedium,
                )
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
