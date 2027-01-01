package io.github.lgm_enterprises.boomspray.ui.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoiceCatalogueTest {

    private fun voice(name: String, country: String) = VoiceOption(name, country, VoiceCatalogue.genderOf(name))

    private val phone = listOf(
        voice("en-us-x-iom-local", "US"),
        voice("en-au-x-aud-local", "AU"),
        voice("en-AU-language", "AU"),
        voice("en-au-x-aua-local", "AU"),
        voice("en-au-x-aub-local", "AU"),
    )

    private val named = VoiceCatalogue.named(phone, home = "AU") { if (it == "AU") "Australia" else "United States" }

    @Test
    fun homeVoicesComeFirstAndEachHasItsOwnLabel() {
        val labels = listOf(
            "Australia, female 1", "Australia, male 1", "Australia, male 2", "Australia, voice 1", "United States, male 1",
        )
        assertEquals(labels, named.map { it.label })
    }

    @Test
    fun femaleAndMalePickAVoiceFromHome() {
        assertEquals("en-au-x-aua-local", VoiceCatalogue.first(named, VoiceGender.FEMALE)?.name)
        assertEquals("en-au-x-aub-local", VoiceCatalogue.first(named, VoiceGender.MALE)?.name)
    }

    @Test
    fun theFirstAustralianMaleVoiceIsTheDefault() {
        assertEquals("en-au-x-aub-local", VoiceCatalogue.pick(phone, saved = null))
        assertEquals("en-au-x-aub-local", VoiceCatalogue.pick(phone, saved = "no-longer-there"))
        assertEquals("en-us-x-iom-local", VoiceCatalogue.pick(phone, saved = "en-us-x-iom-local"))
        assertNull(VoiceCatalogue.pick(phone, saved = VoiceCatalogue.PHONES_OWN))
        assertNull(VoiceCatalogue.pick(phone.filter { it.country == "US" }, saved = null))
    }

    @Test
    fun unknownVoicesAreNotGuessed() {
        assertNull(VoiceCatalogue.genderOf("en-AU-SMTf00"))
        assertNull(VoiceCatalogue.first(emptyList(), VoiceGender.MALE))
    }
}
