package net.durmont.takeontheworld.geodata

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ImporterTest {
    @Test
    fun `countries are sorted by key and markers without a country are skipped`() {
        val result =
            importNaturalEarth(
                featureCollection(feature(countryProperties(key = "GBR")), feature(countryProperties(key = "FRA"))),
                featureCollection(
                    marker("GIB", "Gibraltar", lon = -5.35, lat = 36.14),
                    marker("FRA", "Martinique", lon = -61.0, lat = 14.6),
                    marker("FRA", "Guadeloupe", lon = -61.5, lat = 16.2),
                ),
            )
        assertEquals(listOf("FRA", "GBR"), result.countries.map { it.key })
        assertEquals(listOf("Guadeloupe", "Martinique"), result.markers.map { it.nameEn })
        assertEquals(listOf("GIB Gibraltar"), result.skippedMarkers)
    }

    @Test
    fun `a duplicate country key fails the import`() {
        assertThrows(IllegalArgumentException::class.java) {
            importNaturalEarth(featureCollection(feature(), feature()), featureCollection())
        }
    }
}
