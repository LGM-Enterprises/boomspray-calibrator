package io.github.lgm_enterprises.boomspray.ui

import android.content.Context
import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import io.github.lgm_enterprises.boomspray.R
import io.github.lgm_enterprises.boomspray.domain.model.CalcResult
import io.github.lgm_enterprises.boomspray.domain.model.PressureUnit
import io.github.lgm_enterprises.boomspray.ui.share.ShareFormatter
import io.github.lgm_enterprises.boomspray.ui.tutorial.TutorialTarget
import io.github.lgm_enterprises.boomspray.ui.tutorial.tutorialTarget

/** What the top bar's buttons do. */
data class TopBarActions(val onJobs: () -> Unit, val onShare: () -> Unit, val onAbout: () -> Unit)

/** Job name with Saved jobs on the left, and Share and About on the right. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(title: String, canShare: Boolean, actions: TopBarActions) {
    TopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        // The whole bar is highlighted in the tour, so Saved jobs, Share and About are all inside.
        modifier = Modifier.tutorialTarget(TutorialTarget.TOP_ACTIONS),
        navigationIcon = {
            IconButton(onClick = actions.onJobs) { Icon(painterResource(R.drawable.ic_folder), "Saved jobs") }
        },
        actions = {
            IconButton(onClick = actions.onShare, enabled = canShare) { Icon(Icons.Filled.Share, "Share results") }
            IconButton(onClick = actions.onAbout) { Icon(Icons.Outlined.Info, "About") }
        },
    )
}

/** Opens the system share sheet with a text summary of the job. */
fun shareResults(context: Context, name: String, result: CalcResult?, unit: PressureUnit) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Boomspray calibration: $name")
        putExtra(Intent.EXTRA_TEXT, ShareFormatter.format(name, result, unit))
    }
    context.startActivity(Intent.createChooser(send, "Share results"))
}
