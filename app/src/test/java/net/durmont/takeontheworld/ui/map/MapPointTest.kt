package net.durmont.takeontheworld.ui.map

import net.durmont.takeontheworld.core.geo.GeoPoint
import net.durmont.takeontheworld.core.geo.Lat
import net.durmont.takeontheworld.core.geo.Lon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * Expected values computed outside the app; Paris and Sydney cross-checked with pyproj
 * (`+proj=eqearth +R=1`), with the sign of y flipped: north is negative, as on screen.
 */
class MapPointTest {
    @Test
    fun `the origin stays at the origin`() {
        assertProjected(GeoPoint(Lat(0.0), Lon(0.0)), x = 0.0, y = 0.0)
    }

    @Test
    fun `projects cities of both hemispheres`() {
        assertProjected(GeoPoint(Lat(48.8566), Lon(2.3522)), x = 0.029444, y = -0.923361)
        assertProjected(GeoPoint(Lat(-33.8688), Lon(151.2093)), x = 2.087106, y = 0.664684)
    }

    @Test
    fun `projects the edges of the world, within the bounds`() {
        assertProjected(GeoPoint(Lat(0.0), Lon(180.0)), x = 2.706630, y = 0.0)
        assertProjected(GeoPoint(Lat(0.0), Lon(-180.0)), x = -2.706630, y = 0.0)
        assertProjected(GeoPoint(Lat(90.0), Lon(0.0)), x = 0.0, y = -1.317363)
        assertProjected(GeoPoint(Lat(90.0), Lon(180.0)), x = 1.603589, y = -1.317363)
        assertProjected(GeoPoint(Lat(-90.0), Lon(-180.0)), x = -1.603589, y = 1.317363)
    }

    @Test
    fun `coordinates outside the projected world are rejected`() {
        assertThrows(IllegalArgumentException::class.java) { XCoord(2.71) }
        assertThrows(IllegalArgumentException::class.java) { YCoord(-1.32) }
    }

    @Test
    fun `geoPointAt gives back the projected point`() {
        for (lat in -89..89) {
            for (lon in -179..179) {
                val point = GeoPoint(Lat(lat.toDouble()), Lon(lon.toDouble()))
                val projected = MapPoint(point)
                val result = checkNotNull(geoPointAt(projected.x.offset, projected.y.offset)) { "$point" }

                assertEquals("$point", point.lat.degrees, result.lat.degrees, TOLERANCE)
                assertEquals("$point", point.lon.degrees, result.lon.degrees, TOLERANCE)
            }
        }
    }

    @Test
    fun `geoPointAt is null outside the world`() {
        assertNull(geoPointAt(x = 0.0, y = 1.4))
        assertNull(geoPointAt(x = 0.0, y = -50.0))
        assertNull(geoPointAt(x = 2.8, y = 0.0))
        // Inside the bounding rectangle, but beyond the curved edge of the world.
        assertNull(geoPointAt(x = 2.6, y = 1.2))
    }

    private fun assertProjected(
        point: GeoPoint,
        x: Double,
        y: Double,
    ) {
        val projected = MapPoint(point)
        assertEquals(x, projected.x.offset, TOLERANCE)
        assertEquals(y, projected.y.offset, TOLERANCE)
    }

    private companion object {
        const val TOLERANCE = 1e-6
    }
}
