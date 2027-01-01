package io.github.lgm_enterprises.boomspray.ui.nozzles

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.NozzleSize

/** A nozzle's colour dot, size number and colour name, so nobody has to rely on colour alone. */
@Composable
fun SizeLabel(size: NozzleSize, modifier: Modifier = Modifier) {
    Row(modifier, Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
        SizeDot(size)
        Text("${size.code} ${size.colour}")
    }
}

/** Outlined, so white and yellow show on a light background. */
@Composable
fun SizeDot(size: NozzleSize) {
    Box(
        Modifier
            .size(16.dp)
            .background(size.dotColor(), CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
    )
}

/** Screen colours close to each nozzle's colour name. Not exact paint matches. */
private fun NozzleSize.dotColor(): Color = when (this) {
    NozzleSize.SIZE_01 -> Color(0xFFF57C00)
    NozzleSize.SIZE_015 -> Color(0xFF2E7D32)
    NozzleSize.SIZE_02 -> Color(0xFFFDD835)
    NozzleSize.SIZE_025 -> Color(0xFF8E4C9E)
    NozzleSize.SIZE_03 -> Color(0xFF1E4E9C)
    NozzleSize.SIZE_035 -> Color(0xFF7B1E3A)
    NozzleSize.SIZE_04 -> Color(0xFFD32F2F)
    NozzleSize.SIZE_05 -> Color(0xFF6D4C41)
    NozzleSize.SIZE_06 -> Color(0xFF8A8D8F)
    NozzleSize.SIZE_08 -> Color(0xFFFFFFFF)
    NozzleSize.SIZE_10 -> Color(0xFF64B5F6)
}
