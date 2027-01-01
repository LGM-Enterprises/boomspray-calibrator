package io.github.lgm_enterprises.boomspray.ui.about

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import io.github.lgm_enterprises.boomspray.ui.common.CheckboxRow
import io.github.lgm_enterprises.boomspray.ui.voice.canListenOffline

/** The voice input tickbox. Ticking it asks for the microphone, and it stays off if that is refused. */
@Composable
fun VoiceInputOption(on: Boolean, promptsOn: Boolean, onChange: (Boolean) -> Unit) {
    val context = LocalContext.current
    val available = remember(context) { canListenOffline(context) }
    var refused by rememberSaveable { mutableStateOf(false) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        refused = !allowed
        onChange(allowed)
    }
    val usable = available && promptsOn
    CheckboxRow("Voice input", on && usable, enabled = usable) { tick ->
        if (tick && !mayListen(context)) ask.launch(Manifest.permission.RECORD_AUDIO) else onChange(tick)
    }
    val note = when {
        !available -> "Voice input needs Android 12 or later and offline speech recognition, which this phone doesn't have."
        !promptsOn -> "Turn on spoken prompts to use voice input."
        refused -> "Voice input needs the microphone. Allow it for this app in the phone's settings, then tick the box again."
        else -> "When the minute is up, say the reading. Then say \"next\" to time the next nozzle. " +
            "The app uses the phone's own offline speech recognition and keeps no recordings."
    }
    Text(note, style = MaterialTheme.typography.bodyMedium)
}

private fun mayListen(context: Context): Boolean =
    context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
