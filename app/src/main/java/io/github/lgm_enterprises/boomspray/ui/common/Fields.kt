package io.github.lgm_enterprises.boomspray.ui.common

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** A short tip below the fields it is about. */
@Composable
fun HelpText(text: String, warning: Boolean = false) {
    val scheme = MaterialTheme.colorScheme
    Text(
        text,
        modifier = Modifier.padding(horizontal = 4.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = if (warning) scheme.error else scheme.onSurfaceVariant,
    )
}

/** True when the phone's text size is too large for things to sit side by side. */
@Composable
fun isLargeText(): Boolean = LocalDensity.current.fontScale > LARGE_FONT_SCALE

private const val LARGE_FONT_SCALE = 1.3f

/** One "label ..... value unit" line in a results card, read aloud as one item. */
@Composable
fun ValueRow(label: String, value: String, unit: String = "") {
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Text(
            text = if (unit.isEmpty()) value else "$value $unit",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** Keeps content to a comfortable width in the middle of wide screens, such as an open foldable. */
fun Modifier.readableWidth(): Modifier =
    fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = READABLE_WIDTH).fillMaxWidth()

private val READABLE_WIDTH = 640.dp
