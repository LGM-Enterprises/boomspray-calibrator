package io.github.lgm_enterprises.boomspray.ui.about

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class LicenceNoticeTest {
    private val raw = File("src/main/res/raw")

    @Test
    fun theAppShowsTheSameLicenceAsTheRepository() {
        assertEquals(File("../LICENSE").readText(), File(raw, "licence_mit.txt").readText())
    }

    @Test
    fun apacheTextIsComplete() {
        val paragraphs = licenceParagraphs(File(raw, "licence_apache_2_0.txt").readText())
        assertTrue(paragraphs.first().startsWith("Apache License Version 2.0"))
        assertTrue(paragraphs.any { it == "END OF TERMS AND CONDITIONS" })
    }

    @Test
    fun linesJoinIntoParagraphsWithUnixOrWindowsLineEnds() {
        val expected = listOf("One two", "Three")
        assertEquals(expected, licenceParagraphs("  One\n  two\n\n\nThree\n"))
        assertEquals(expected, licenceParagraphs("One\r\ntwo\r\n\r\nThree\r\n"))
    }

    @Test
    fun everyNoticeSaysWhatItCovers() {
        LICENCE_NOTICES.forEach { assertTrue(it.title, it.covers.isNotEmpty()) }
    }
}
