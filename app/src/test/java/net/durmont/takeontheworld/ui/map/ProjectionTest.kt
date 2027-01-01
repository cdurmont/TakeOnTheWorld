package net.durmont.takeontheworld.ui.map

import androidx.compose.ui.geometry.Offset
import net.durmont.takeontheworld.core.geo.GeoPoint
import net.durmont.takeontheworld.core.geo.Lat
import net.durmont.takeontheworld.core.geo.Lon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Expected values computed outside the app; Paris and Sydney cross-checked with pyproj
 * (`+proj=eqearth +R=1`), with the sign of y flipped: north is negative, as on screen.
 */
class ProjectionTest {
    @Test
    fun `the origin stays at the origin`() {
        assertProjected(GeoPoint(Lat(0.0), Lon(0.0)), x = 0.0f, y = 0.0f)
    }

    @Test
    fun `projects cities of both hemispheres`() {
        assertProjected(GeoPoint(Lat(48.8566), Lon(2.3522)), x = 0.029444f, y = -0.923361f)
        assertProjected(GeoPoint(Lat(-33.8688), Lon(151.2093)), x = 2.087106f, y = 0.664684f)
    }

    @Test
    fun `projects the edges of the world, within the bounds`() {
        assertProjected(GeoPoint(Lat(0.0), Lon(180.0)), x = 2.706630f, y = 0.0f)
        assertProjected(GeoPoint(Lat(0.0), Lon(-180.0)), x = -2.706630f, y = 0.0f)
        assertProjected(GeoPoint(Lat(90.0), Lon(0.0)), x = 0.0f, y = -1.317363f)
        assertProjected(GeoPoint(Lat(90.0), Lon(180.0)), x = 1.603589f, y = -1.317363f)
        assertProjected(GeoPoint(Lat(-90.0), Lon(-180.0)), x = -1.603589f, y = 1.317363f)
    }

    @Test
    fun `geoPointAt gives back the projected point`() {
        for (lat in -89..89) {
            for (lon in -179..179) {
                val point = GeoPoint(Lat(lat.toDouble()), Lon(lon.toDouble()))
                val result = checkNotNull(geoPointAt(point.project())) { "$point" }

                assertEquals("$point", point.lat.degrees, result.lat.degrees, DEGREES_TOLERANCE)
                assertEquals("$point", point.lon.degrees, result.lon.degrees, DEGREES_TOLERANCE)
            }
        }
    }

    @Test
    fun `geoPointAt is null outside the world`() {
        assertNull(geoPointAt(Offset(0f, 1.4f)))
        assertNull(geoPointAt(Offset(0f, -50f)))
        assertNull(geoPointAt(Offset(2.8f, 0f)))
        // Inside the bounding rectangle, but beyond the curved edge of the world.
        assertNull(geoPointAt(Offset(2.6f, 1.2f)))
    }

    private fun assertProjected(
        point: GeoPoint,
        x: Float,
        y: Float,
    ) {
        val projected = point.project()
        assertEquals(x, projected.x, MAP_TOLERANCE)
        assertEquals(y, projected.y, MAP_TOLERANCE)
    }

    private companion object {
        const val MAP_TOLERANCE = 2e-6f

        /** About 100 m: an [Offset] holds Floats, and the error grows near the poles. */
        const val DEGREES_TOLERANCE = 1e-3
    }
}
