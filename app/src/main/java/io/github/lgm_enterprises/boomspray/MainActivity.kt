package io.github.lgm_enterprises.boomspray

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import io.github.lgm_enterprises.boomspray.ui.CalibratorScreen
import io.github.lgm_enterprises.boomspray.ui.CalibratorViewModel
import io.github.lgm_enterprises.boomspray.ui.theme.BoomsprayTheme
import io.github.lgm_enterprises.boomspray.ui.theme.isDark

class MainActivity : ComponentActivity() {
    private val viewModel: CalibratorViewModel by viewModels { CalibratorViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appearance = (application as BoomsprayApp).appearance
        setContent {
            val dark = appearance.current.isDark()
            LaunchedEffect(dark) { matchSystemBars(dark) }
            BoomsprayTheme(appearance) {
                CalibratorScreen(viewModel)
            }
        }
    }

    /** The phone's own icons at the top and bottom must suit the app's mode, which can differ from the phone's. */
    private fun matchSystemBars(dark: Boolean) = enableEdgeToEdge(
        statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
        navigationBarStyle = SystemBarStyle.auto(LIGHT_SCRIM, DARK_SCRIM) { dark },
    )

    private companion object {
        /** The same as enableEdgeToEdge uses by itself. */
        val LIGHT_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
        val DARK_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}
