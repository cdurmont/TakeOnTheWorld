package net.durmont.takeontheworld.core.geo

import org.junit.Assert.assertThrows
import org.junit.Test

class CountryCodesTest {
    @Test
    fun `country key accepts three uppercase letters`() {
        CountryKey("FRA")
    }

    @Test
    fun `country key rejects anything else`() {
        listOf("FR", "FRAN", "fra", "F1A", "-99", "").forEach { code ->
            assertThrows("\"$code\"", IllegalArgumentException::class.java) { CountryKey(code) }
        }
    }

    @Test
    fun `iso code accepts two uppercase letters`() {
        IsoCode("FR")
    }

    @Test
    fun `iso code rejects anything else, including the -99 placeholder`() {
        listOf("-99", "-9", "FRA", "fr", "1A", "É", "").forEach { code ->
            assertThrows("\"$code\"", IllegalArgumentException::class.java) { IsoCode(code) }
        }
    }
}
