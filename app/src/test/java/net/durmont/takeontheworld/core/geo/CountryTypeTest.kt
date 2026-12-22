package net.durmont.takeontheworld.core.geo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CountryTypeTest {
    @Test
    fun `every type is found from its Natural Earth label`() {
        CountryType.entries.forEach { type ->
            assertEquals(type, CountryType.fromNaturalEarth(type.label))
        }
    }

    @Test
    fun `sovereign country label maps to SOVEREIGN`() {
        assertEquals(CountryType.SOVEREIGN, CountryType.fromNaturalEarth("Sovereign country"))
    }

    @Test
    fun `an unknown label fails`() {
        assertThrows(IllegalArgumentException::class.java) { CountryType.fromNaturalEarth("Micronation") }
    }

    @Test
    fun `labels are matched exactly`() {
        assertThrows(IllegalArgumentException::class.java) { CountryType.fromNaturalEarth("sovereign country") }
        assertThrows(IllegalArgumentException::class.java) { CountryType.fromNaturalEarth("SOVEREIGN") }
    }
}
