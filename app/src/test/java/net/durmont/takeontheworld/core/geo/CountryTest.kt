package net.durmont.takeontheworld.core.geo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class CountryTest {
    @Test
    fun `a country without ISO code is valid`() {
        assertNull(country(key = "SOL", isoCode = null).isoCode)
    }

    @Test
    fun `a country needs at least one polygon`() {
        assertThrows(IllegalArgumentException::class.java) { country(polygons = emptyList()) }
    }

    @Test
    fun `difficulty cannot be negative`() {
        assertThrows(IllegalArgumentException::class.java) { country(difficulty = -1) }
    }

    @Test
    fun `countries are equal when their keys are equal, whatever their geometry`() {
        val big =
            Polygon(
                Ring(
                    listOf(
                        GeoPoint(Lat(0.0), Lon(0.0)),
                        GeoPoint(Lat(0.0), Lon(10.0)),
                        GeoPoint(Lat(10.0), Lon(0.0)),
                    ),
                ),
            )
        assertEquals(country(key = "FRA"), country(key = "FRA", polygons = listOf(big)))
        assertEquals(country(key = "FRA").hashCode(), country(key = "FRA", polygons = listOf(big)).hashCode())
        assertNotEquals(country(key = "FRA"), country(key = "BEL"))
    }
}
