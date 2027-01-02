package io.github.lgm_enterprises.boomspray.ui.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.lgm_enterprises.boomspray.domain.model.UnitSystem
import io.github.lgm_enterprises.boomspray.ui.common.CheckboxRow
import io.github.lgm_enterprises.boomspray.ui.common.SectionCard
import io.github.lgm_enterprises.boomspray.ui.common.SectionColors
import io.github.lgm_enterprises.boomspray.ui.voice.NamedVoice
import io.github.lgm_enterprises.boomspray.ui.voice.NozzlePrompts
import io.github.lgm_enterprises.boomspray.ui.voice.VoiceCatalogue
import io.github.lgm_enterprises.boomspray.ui.voice.VoiceGender
import io.github.lgm_enterprises.boomspray.ui.voice.englishLocale
import io.github.lgm_enterprises.boomspray.ui.voice.rememberPhoneSpeaker
import java.util.Locale

/** The spoken prompt and voice input settings and how to change them. [voiceName] is null until a voice is chosen. */
data class VoiceSettings(
    val on: Boolean,
    val voiceName: String?,
    val onChange: (Boolean) -> Unit,
    val onChoose: (String) -> Unit,
    val inputOn: Boolean,
    val onInputChange: (Boolean) -> Unit,
)

/** Everything that can be changed in the Options box. */
data class AppOptions(val voice: VoiceSettings, val onUnits: (UnitSystem) -> Unit)

private const val SAMPLE_TOTAL = 12

/** Options for the whole app. Choosing a voice plays it. */
@Composable
fun OptionsDialog(options: AppOptions, onDismiss: () -> Unit) {
    val voice = options.voice
    val speaker = rememberPhoneSpeaker(voice.voiceName)
    val voices = remember(speaker.voices) {
        VoiceCatalogue.named(speaker.voices, englishLocale().country, ::countryName)
    }
    val choose = { name: String ->
        voice.onChoose(name)
        speaker.stop()
        speaker.choose(name)
        speaker.say(NozzlePrompts.measuring(1, SAMPLE_TOTAL))
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Options") },
        text = {
            val colors = SectionColors(AlertDialogDefaults.containerColor, AlertDialogDefaults.containerColor)
            Column(Modifier.verticalScroll(rememberScrollState()), Arrangement.spacedBy(12.dp)) {
                SectionCard("Units", colors = colors) { UnitOption(options.onUnits) }
                SectionCard("Appearance", colors = colors) { AppearanceOption() }
                SectionCard("Voice", colors = colors) {
                    CheckboxRow("Spoken prompts", voice.on, onChange = voice.onChange)
                    if (voice.on) VoicePicker(voices, voice.voiceName, choose)
                    HorizontalDivider()
                    VoiceInputOption(voice.inputOn, promptsOn = voice.on, voice.onInputChange)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

@Composable
private fun VoicePicker(voices: List<NamedVoice>, chosen: String?, onChoose: (String) -> Unit) {
    var showAll by rememberSaveable { mutableStateOf(false) }
    val current = VoiceCatalogue.pick(voices.map { it.option }, chosen).let { name ->
        voices.firstOrNull { it.option.name == name }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = current == null,
            onClick = { onChoose(VoiceCatalogue.PHONES_OWN) },
            label = { Text("Phone's own") },
        )
        VoiceGender.entries.forEach { gender ->
            val pick = VoiceCatalogue.first(voices, gender)
            FilterChip(
                selected = current?.option?.gender == gender,
                onClick = { pick?.let { onChoose(it.name) } },
                label = { Text(gender.label) },
                enabled = pick != null,
            )
        }
    }
    Text(voiceNote(voices), style = MaterialTheme.typography.bodyMedium)
    if (voices.isEmpty()) return
    TextButton(onClick = { showAll = !showAll }) { Text(if (showAll) "Hide all voices" else "Show all voices") }
    if (showAll) voices.forEach { VoiceRow(it.label, it == current) { onChoose(it.option.name) } }
}

/** The old constructor, because the newer ways reject the three-letter codes some speech services use. */
@Suppress("DEPRECATION")
private fun countryName(code: String): String = Locale("", code).displayCountry

/** What to do when this phone has no voice known to be female or male. */
private fun voiceNote(voices: List<NamedVoice>): String = when {
    voices.isEmpty() -> "This phone doesn't list any offline English voices. You can add some in its text-to-speech settings."
    VoiceGender.entries.any { VoiceCatalogue.first(voices, it) == null } ->
        "Female or Male is greyed out when the app can't tell which of this phone's voices match. " +
            "Show all voices and tap one to hear it."
    else -> "Tap a voice to hear it. It uses the alarm volume."
}

@Composable
private fun VoiceRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(label)
    }
}
