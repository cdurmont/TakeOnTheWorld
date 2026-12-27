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

    @Test
    fun `distance is measured between label points, the same both ways`() {
        val france = countryAt(lat = 46.696, lon = 2.552)
        val belgium = countryAt(lat = 50.785, lon = 4.800)
        assertEquals(484.0, france.distanceKmTo(belgium), 1.0)
        assertEquals(484.0, belgium.distanceKmTo(france), 1.0)
    }

    @Test
    fun `a country is at distance zero from itself`() {
        val france = countryAt(lat = 46.696, lon = 2.552)
        assertEquals(0.0, france.distanceKmTo(france), 0.0)
    }

    @Test
    fun `the shortest way may cross the edge of the map`() {
        assertEquals(222.0, countryAt(lat = 0.0, lon = 179.0).distanceKmTo(countryAt(lat = 0.0, lon = -179.0)), 1.0)
    }

    @Test
    fun `opposite points are half the Earth apart`() {
        assertEquals(20015.0, countryAt(lat = 0.0, lon = 0.0).distanceKmTo(countryAt(lat = 0.0, lon = 180.0)), 1.0)
    }

    private fun countryAt(
        lat: Double,
        lon: Double,
    ) = country(labelPoint = GeoPoint(Lat(lat), Lon(lon)))
}
