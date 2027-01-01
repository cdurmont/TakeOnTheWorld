package net.durmont.takeontheworld.ui.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import net.durmont.takeontheworld.core.data.CountryRepository
import net.durmont.takeontheworld.core.geo.Country
import net.durmont.takeontheworld.core.geo.CountryKey
import net.durmont.takeontheworld.core.geo.CountryName
import net.durmont.takeontheworld.core.geo.CountryType
import net.durmont.takeontheworld.core.geo.GeoPoint
import net.durmont.takeontheworld.core.geo.Lat
import net.durmont.takeontheworld.core.geo.Lon
import net.durmont.takeontheworld.core.geo.Polygon
import net.durmont.takeontheworld.core.geo.Ring
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

/** Instrumented: the state holds Compose `Path`s, which do not exist in JVM tests. */
@RunWith(AndroidJUnit4::class)
class MapViewModelTest {
    // The view model opens the map on FRA: it must be in the list.
    private val west = squareCountry("FRA", centerLon = -20.0)
    private val east = squareCountry("BBB", centerLon = 20.0)
    private val viewModel = MapViewModel(FakeRepository(listOf(west, east)))

    @Test
    fun loadsCountriesAndNames() {
        val state = loadedState()
        assertEquals(setOf(west, east), state.paths?.keys)
        assertEquals("FRA in French", state.names[west.key]?.french)
        assertNull(state.selectedCountry)
    }

    @Test
    fun opensOnFranceThenFollowsTheGestures() {
        val start = checkNotNull(loadedState().camera)
        assertEquals(west.labelPoint.project(), start.center)

        val screen = Size(1000f, 2000f)
        viewModel.onTransform(Offset(300f, 400f), Offset(20f, 10f), 2f, screen)
        val expected = start.transform(Offset(300f, 400f), Offset(20f, 10f), 2f, screen)
        assertEquals(expected, viewModel.uiState.value.camera)
    }

    @Test
    fun aTapSelectsTheCountryUnderIt() {
        loadedState()
        viewModel.onTap(point(lon = -20.0))
        assertEquals(west, viewModel.uiState.value.selectedCountry)
        viewModel.onTap(point(lon = 20.0))
        assertEquals(east, viewModel.uiState.value.selectedCountry)
    }

    @Test
    fun aTapOnTheOceanOrOutsideTheGlobeClearsTheSelection() {
        loadedState()
        for (nowhere in listOf(point(lon = 0.0), null)) {
            viewModel.onTap(point(lon = 20.0))
            viewModel.onTap(nowhere)
            assertNull(viewModel.uiState.value.selectedCountry)
        }
    }

    private fun loadedState(): MapUiState = runBlocking { viewModel.uiState.first { it.paths != null } }

    private fun point(lon: Double) = GeoPoint(Lat(0.0), Lon(lon))

    /** A square of 10 degrees, centered on the equator. */
    private fun squareCountry(
        key: String,
        centerLon: Double,
    ): Country {
        val ring =
            Ring(
                listOf(
                    GeoPoint(Lat(-5.0), Lon(centerLon - 5)),
                    GeoPoint(Lat(-5.0), Lon(centerLon + 5)),
                    GeoPoint(Lat(5.0), Lon(centerLon + 5)),
                    GeoPoint(Lat(5.0), Lon(centerLon - 5)),
                ),
            )
        return Country(
            key = CountryKey(key),
            isoCode = null,
            type = CountryType.COUNTRY,
            polygons = listOf(Polygon(ring)),
            labelPoint = point(centerLon),
            difficulty = 2,
            inQuiz = true,
        )
    }

    private class FakeRepository(
        private val countries: List<Country>,
    ) : CountryRepository {
        override suspend fun countries(): List<Country> = countries

        override suspend fun countryNames(): Map<CountryKey, CountryName> =
            countries.associate {
                it.key to CountryName(english = "${it.key.code} in English", french = "${it.key.code} in French")
            }
    }
}
