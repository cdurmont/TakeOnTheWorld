package net.durmont.takeontheworld.geodata

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversionTest {
    @Test
    fun `country attributes are mapped to our names`() {
        val country = toCountryRecord(json(feature(countryProperties(type = "Sovereign country", labelRank = 5))))
        assertEquals("FRA", country.key)
        assertEquals("FR", country.isoCode)
        assertEquals("SOVEREIGN", country.type)
        assertEquals(5, country.difficulty)
        assertEquals(LatLon(lat = 46.7, lon = 2.5), country.labelPoint)
        assertEquals("France", country.nameEn)
    }

    @Test
    fun `the -99 placeholder becomes a missing ISO code`() {
        assertNull(toCountryRecord(json(feature(countryProperties(key = "SOL", iso = "-99")))).isoCode)
    }

    @Test
    fun `a territory is imported but left out of the quiz`() {
        val france = toCountryRecord(json(feature(countryProperties(key = "FRA"))))
        assertTrue(france.inQuiz)
        assertEquals("en France", france.placeFr)
        assertEquals("in France", france.placeEn)

        val greenland = toCountryRecord(json(feature(countryProperties(key = "GRL"))))
        assertFalse(greenland.inQuiz)
        assertNull(greenland.placeFr)
        assertNull(greenland.placeEn)
    }

    @Test
    fun `a curated name replaces the Natural Earth one, language by language`() {
        val vatican =
            toCountryRecord(
                json(feature(countryProperties(key = "VAT", nameEn = "Vatican City", nameFr = "Cité du Vatican"))),
            )
        assertEquals("Vatican", vatican.nameFr)
        assertEquals("Vatican City", vatican.nameEn)
    }

    @Test
    fun `every Natural Earth type maps to a CountryType constant of the app`() {
        // Constants of app/src/main/java/net/durmont/takeontheworld/core/geo/CountryType.kt
        val appConstants = setOf("COUNTRY", "DEPENDENCY", "DISPUTED", "INDETERMINATE", "SOVEREIGN", "SOVEREIGNTY")
        assertEquals(appConstants, COUNTRY_TYPES.values.toSet())
    }

    @Test
    fun `an unknown type fails the import, naming the country`() {
        val error =
            assertThrows(IllegalArgumentException::class.java) {
                toCountryRecord(json(feature(countryProperties(type = "Micronation"))))
            }
        assertTrue(error.message!!, error.message!!.contains("FRA") && error.message!!.contains("Micronation"))
    }

    @Test
    fun `invalid codes fail the import`() {
        listOf("FR", "fra", "F1A").forEach { key ->
            assertThrows(key, IllegalArgumentException::class.java) {
                toCountryRecord(json(feature(countryProperties(key = key))))
            }
        }
        listOf("F", "fr", "-9").forEach { iso ->
            assertThrows(iso, IllegalArgumentException::class.java) {
                toCountryRecord(json(feature(countryProperties(iso = iso))))
            }
        }
    }

    @Test
    fun `a label point out of range fails the import`() {
        assertThrows(IllegalArgumentException::class.java) {
            toCountryRecord(json(feature(countryProperties(labelY = 120.0))))
        }
    }

    @Test
    fun `rings swap GeoJSON lon-lat order and drop the closing point`() {
        val ring = toRing(Json.parseToJsonElement(square(x = 10.0, y = 40.0)).jsonArray)
        assertEquals(
            listOf(LatLon(40.0, 10.0), LatLon(40.0, 11.0), LatLon(41.0, 11.0), LatLon(41.0, 10.0)),
            ring,
        )
    }

    @Test
    fun `a ring with fewer than 3 distinct points fails`() {
        val tooShort = """{"type":"Polygon","coordinates":[[[0,0],[1,1],[0,0]]]}"""
        assertThrows(IllegalArgumentException::class.java) { toPolygons(json(tooShort)) }
    }

    @Test
    fun `a polygon keeps its exterior first, then its holes`() {
        val polygon = """{"type":"Polygon","coordinates":[${square(0.0, 0.0, 10.0)},${square(2.0, 2.0)}]}"""
        val rings = toPolygons(json(polygon)).single()
        assertEquals(2, rings.size)
        assertEquals(LatLon(0.0, 0.0), rings[0][0])
        assertEquals(LatLon(2.0, 2.0), rings[1][0])
    }

    @Test
    fun `a multipolygon becomes a list of polygons`() {
        val multi = """{"type":"MultiPolygon","coordinates":[[${square(0.0, 0.0)}],[${square(5.0, 5.0)}]]}"""
        assertEquals(2, toPolygons(json(multi)).size)
    }

    @Test
    fun `other geometry types are rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            toPolygons(json("""{"type":"LineString","coordinates":[[0,0],[1,1]]}"""))
        }
    }

    @Test
    fun `a tiny country becomes a marker`() {
        val marker = toMarkerRecord(json(marker("FRA", "Guadeloupe", lon = -61.5, lat = 16.2)))
        assertEquals(MarkerRecord("FRA", "Guadeloupe", LatLon(lat = 16.2, lon = -61.5)), marker)
    }
}
