package io.github.lgm_enterprises.boomspray

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import io.github.lgm_enterprises.boomspray.ui.CalibratorScreen
import io.github.lgm_enterprises.boomspray.ui.CalibratorViewModel
import io.github.lgm_enterprises.boomspray.ui.theme.BoomsprayTheme

class MainActivity : ComponentActivity() {
    private val viewModel: CalibratorViewModel by viewModels { CalibratorViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BoomsprayTheme {
                CalibratorScreen(viewModel)
            }
        }
    }
}
