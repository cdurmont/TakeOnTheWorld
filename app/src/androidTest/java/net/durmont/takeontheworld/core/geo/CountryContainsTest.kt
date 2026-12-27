package net.durmont.takeontheworld.core.geo

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import net.durmont.takeontheworld.core.data.GeoDbCountryRepository
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** Looks up known places in the real countries. Instrumented: reading geo.db needs Android. */
@RunWith(AndroidJUnit4::class)
class CountryContainsTest {
    private val countries =
        runBlocking {
            GeoDbCountryRepository(InstrumentationRegistry.getInstrumentation().targetContext).countries()
        }

    @Test
    fun findsTheCountryOfAPlace() {
        assertFound("FRA", GeoPoint(Lat(48.8566), Lon(2.3522))) // Paris
        assertFound("FRA", GeoPoint(Lat(4.0), Lon(-53.0))) // French Guiana
        assertFound("ZAF", GeoPoint(Lat(-26.2), Lon(28.05))) // Johannesburg
        assertFound("RUS", GeoPoint(Lat(66.5), Lon(-172.5))) // Chukotka, beyond the antimeridian
        assertFound("ATA", GeoPoint(Lat(-85.0), Lon(10.0)))
    }

    @Test
    fun aCountryInsideAnotherOneIsFoundAlone() {
        assertFound("LSO", GeoPoint(Lat(-29.6), Lon(28.2)))
        assertFound("SMR", GeoPoint(Lat(43.94), Lon(12.46)))
        assertFound("VAT", GeoPoint(Lat(41.9017), Lon(12.4332)))
    }

    @Test
    fun theOceanBelongsToNoCountry() {
        assertFound(null, GeoPoint(Lat(30.0), Lon(-40.0)))
    }

    @Test
    fun theQuizHas197Countries() {
        assertEquals(197, countries.count { it.inQuiz })
    }

    private fun assertFound(
        key: String?,
        point: GeoPoint,
    ) = assertEquals(listOfNotNull(key), countries.filter { it.contains(point) }.map { it.key.code })
}
