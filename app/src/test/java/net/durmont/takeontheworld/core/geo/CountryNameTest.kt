package net.durmont.takeontheworld.core.geo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CountryNameTest {
    @Test
    fun `a name is given in the requested language`() {
        val name = CountryName(english = "Slovenia", french = "Slovénie")
        assertEquals("Slovenia", name.inLanguage(Language.ENGLISH))
        assertEquals("Slovénie", name.inLanguage(Language.FRENCH))
    }

    @Test
    fun `an unknown language code fails`() {
        assertThrows(IllegalArgumentException::class.java) { Language.fromCode("de") }
    }
}
