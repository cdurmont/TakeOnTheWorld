package net.durmont.takeontheworld.ui.map

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.PathSegment
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import net.durmont.takeontheworld.core.data.GeoDbCountryRepository
import net.durmont.takeontheworld.core.geo.Country
import net.durmont.takeontheworld.core.geo.CountryKey
import net.durmont.takeontheworld.core.geo.CountryType
import net.durmont.takeontheworld.core.geo.GeoPoint
import net.durmont.takeontheworld.core.geo.Lat
import net.durmont.takeontheworld.core.geo.Lon
import net.durmont.takeontheworld.core.geo.Polygon
import net.durmont.takeontheworld.core.geo.Ring
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** Instrumented: a Compose `Path` wraps a native Android one, which does not exist in JVM tests. */
@RunWith(AndroidJUnit4::class)
class CountryPathTest {
    @Test
    fun drawsEveryPointOfEveryRing() {
        val exterior = square(halfSide = 10.0)
        val hole = square(halfSide = 5.0)
        val island = square(halfSide = 1.0)
        val path = country(Polygon(exterior, holes = listOf(hole)), Polygon(island)).toPath()

        assertEquals(PathFillType.EvenOdd, path.fillType)
        assertEquals(listOf(exterior, hole, island).map { it.projected() }, path.contours())
    }

    @Test
    fun drawsEveryCountryOfGeoDb() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val countries = runBlocking { GeoDbCountryRepository(context).countries() }

        assertEquals(242, countries.size)
        for (country in countries) {
            val rings = country.polygons.flatMap { listOf(it.exterior) + it.holes }
            assertEquals("$country", rings.map { it.projected() }, country.toPath().contours())
        }
    }

    private fun square(halfSide: Double) =
        Ring(
            listOf(
                GeoPoint(Lat(-halfSide), Lon(-halfSide)),
                GeoPoint(Lat(-halfSide), Lon(halfSide)),
                GeoPoint(Lat(halfSide), Lon(halfSide)),
                GeoPoint(Lat(halfSide), Lon(-halfSide)),
            ),
        )

    private fun country(vararg polygons: Polygon) =
        Country(
            key = CountryKey("AAA"),
            isoCode = null,
            type = CountryType.COUNTRY,
            polygons = polygons.toList(),
            labelPoint = GeoPoint(Lat(0.0), Lon(0.0)),
            difficulty = 2,
            inQuiz = true,
        )

    private fun Ring.projected(): List<Pair<Float, Float>> =
        geoPoints.map { MapPoint(it).run { x.offset.toFloat() to y.offset.toFloat() } }

    /** The points of each contour, as recorded in the path: one contour per `moveTo`. */
    private fun Path.contours(): List<List<Pair<Float, Float>>> {
        val contours = mutableListOf<MutableList<Pair<Float, Float>>>()
        for (segment in this) {
            val points = segment.points
            when (segment.type) {
                PathSegment.Type.Move -> contours += mutableListOf(points[0] to points[1])

                // A line holds its start and its end: the start is already recorded.
                PathSegment.Type.Line -> contours.last() += points[2] to points[3]

                else -> Unit
            }
        }
        return contours
    }
}
