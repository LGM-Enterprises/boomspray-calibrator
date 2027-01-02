package io.github.lgm_enterprises.boomspray.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.ui.theme.cardColor

/** [card] fills the section and [page] is what it sits on. The heading is drawn over both. */
data class SectionColors(val card: Color, val page: Color)

@Composable
private fun pageSection() = SectionColors(cardColor(), MaterialTheme.colorScheme.background)

private val CORNER = 12.dp
private val TITLE_INSET = 12.dp
private val TITLE_GAP = 4.dp

/** Card with its heading set into the top border, like the label of a text box. */
@Composable
fun TitledCard(
    title: String,
    modifier: Modifier = Modifier,
    colors: SectionColors = pageSection(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(CORNER)
    CompositionLocalProvider(LocalContentColor provides scheme.onSurface) {
        Layout(
            content = {
                Box(Modifier.background(colors.card, shape).border(1.dp, scheme.outlineVariant, shape))
                BorderTitle(title, colors)
                // Clipped, so a tapped or highlighted line follows the bottom corners.
                Column(
                    Modifier.clip(RoundedCornerShape(bottomStart = CORNER, bottomEnd = CORNER)),
                    content = content,
                )
            },
            modifier = modifier,
            measurePolicy = { parts, constraints -> placeSection(parts, constraints) },
        )
    }
}

/** [TitledCard] with space around its content, for fields or results. */
@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    colors: SectionColors = pageSection(),
    content: @Composable ColumnScope.() -> Unit,
) {
    TitledCard(title, modifier, colors) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}

/** The page's colour above the border and the card's below it, which leaves a gap in the border. */
@Composable
private fun BorderTitle(title: String, colors: SectionColors) {
    val split = Brush.verticalGradient(0f to colors.page, 0.5f to colors.page, 0.5f to colors.card, 1f to colors.card)
    Text(
        title,
        modifier = Modifier.background(split).padding(horizontal = TITLE_GAP).semantics { heading() },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
    )
}

/** The border starts halfway down the heading, and the content starts below it. */
private fun MeasureScope.placeSection(parts: List<Measurable>, constraints: Constraints): MeasureResult {
    val (border, title, content) = parts
    val inset = TITLE_INSET.roundToPx()
    val loose = constraints.copy(minWidth = 0, minHeight = 0, maxHeight = Constraints.Infinity)
    val titleRoom = if (loose.hasBoundedWidth) (loose.maxWidth - inset * 2).coerceAtLeast(0) else Constraints.Infinity
    val heading = title.measure(loose.copy(maxWidth = titleRoom))
    val body = content.measure(if (loose.hasBoundedWidth) loose.copy(minWidth = loose.maxWidth) else loose)
    val width = maxOf(body.width, heading.width + inset * 2)
    val height = heading.height + body.height
    val top = heading.height / 2
    val frame = border.measure(Constraints.fixed(width, height - top))
    return layout(width, height) {
        frame.placeRelative(0, top)
        heading.placeRelative(inset, 0)
        body.placeRelative(0, heading.height)
    }
}
