package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import io.github.lgm_enterprises.boomspray.ui.common.readableWidth
import io.github.lgm_enterprises.boomspray.ui.theme.CountdownGreen

/** The button at the bottom of a [TestPanel]. */
data class PanelButton(val label: String, val onClick: () -> Unit)

/** Full-tab green panel, to read at arm's length during the nozzle test. [content] gets the height for its largest text. */
@Composable
fun TestPanel(title: String, button: PanelButton, modifier: Modifier = Modifier, content: @Composable (Dp) -> Unit) {
    Surface(modifier.fillMaxSize(), color = CountdownGreen, contentColor = Color.White) {
        BoxWithConstraints {
            val largest = min(maxWidth * 0.38f, maxHeight * 0.3f)
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .readableWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                content(largest)
                OutlinedButton(
                    onClick = button.onClick,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = BorderStroke(2.dp, Color.White),
                ) {
                    Text(button.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
