package io.github.lgm_enterprises.boomspray.ui.about

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormulaReferenceTest {

    @Test
    fun everyEntryHasATitleAndFormula() {
        FORMULA_REFERENCES.forEach {
            assertTrue(it.title.isNotBlank())
            assertTrue(it.title, it.formula.isNotBlank())
        }
    }

    @Test
    fun everySourceIsNamedAndUsesASecureLink() {
        FORMULA_REFERENCES.flatMap { it.sources }.forEach {
            assertTrue(it.url, it.name.isNotBlank())
            assertTrue(it.url, it.url.startsWith("https://"))
        }
    }

    @Test
    fun onlyThePaddockTotalsHaveNoPublishedSource() {
        val own = FORMULA_REFERENCES.filter { it.sources.isEmpty() }.map { it.title }
        assertEquals(listOf("Paddock totals and final part tank"), own)
    }
}
