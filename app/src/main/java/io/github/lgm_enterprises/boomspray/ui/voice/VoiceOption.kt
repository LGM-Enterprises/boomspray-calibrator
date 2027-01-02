package io.github.lgm_enterprises.boomspray.ui.voice

enum class VoiceGender(val label: String) { FEMALE("Female"), MALE("Male") }

/** One of the phone's English voices. [gender] is null when it isn't known. */
data class VoiceOption(val name: String, val country: String, val gender: VoiceGender?)

/** A voice with the words that describe it in a list, such as "Australia, male 2". */
data class NamedVoice(val option: VoiceOption, val label: String)

/** Android doesn't say whether a voice is male or female, so Google's own voices are recognised by name. */
object VoiceCatalogue {

    /** Saved in place of a voice's name when the phone's usual voice is chosen. */
    const val PHONES_OWN = "phones-own"

    private const val DEFAULT_COUNTRY = "AU"

    /** Google's voice codes, from Readium's list: https://github.com/readium/speech/blob/main/json/en.json */
    private val FEMALE = setOf(
        "en-au-x-aua", "en-au-x-auc", "en-gb-x-gba", "en-gb-x-gbc", "en-gb-x-gbg", "en-in-x-ena", "en-in-x-enc",
        "en-us-x-tpc", "en-us-x-iob", "en-us-x-iog", "en-us-x-tpf", "en-us-x-sfg",
    )
    private val MALE = setOf(
        "en-au-x-aub", "en-au-x-aud", "en-gb-x-rjs", "en-gb-x-gbb", "en-gb-x-gbd", "en-in-x-end", "en-in-x-ene",
        "en-us-x-iom", "en-us-x-iol", "en-us-x-tpd",
    )

    /** [voiceName] looks like "en-au-x-aub-local". */
    fun genderOf(voiceName: String): VoiceGender? = when (voiceName.lowercase().removeSuffix("-local")) {
        in FEMALE -> VoiceGender.FEMALE
        in MALE -> VoiceGender.MALE
        else -> null
    }

    /**
     * The name of the voice to use, or null for the phone's usual one.
     * With nothing [saved], or a voice that is no longer there, it is the first Australian male voice if the phone has one.
     */
    fun pick(voices: List<VoiceOption>, saved: String?): String? = when {
        saved == PHONES_OWN -> null
        voices.any { it.name == saved } -> saved
        else -> voices.filter { it.country == DEFAULT_COUNTRY && it.gender == VoiceGender.MALE }.minOfOrNull { it.name }
    }

    /** Voices from the phone's own country first, each with a label. */
    fun named(voices: List<VoiceOption>, home: String, countryName: (String) -> String): List<NamedVoice> {
        val sorted = voices.sortedWith(
            compareBy({ it.country != home }, { it.country }, { it.gender?.ordinal ?: Int.MAX_VALUE }, { it.name }),
        )
        return sorted.groupBy { it.country to it.gender }.flatMap { (group, same) ->
            val kind = group.second?.label?.lowercase() ?: "voice"
            val place = countryName(group.first).ifEmpty { "English" }
            same.mapIndexed { i, voice -> NamedVoice(voice, "$place, $kind ${i + 1}") }
        }
    }

    /** The voice that the Female or Male button picks: the first in the list, so the phone's own country if it can. */
    fun first(voices: List<NamedVoice>, gender: VoiceGender): VoiceOption? =
        voices.firstOrNull { it.option.gender == gender }?.option
}
