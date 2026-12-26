package net.durmont.takeontheworld.core.geo

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContainsTest {
    @Test
    fun `a square contains its middle and nothing on any side`() {
        val square = square(from = 0.0, to = 10.0)

        assertTrue(square.contains(GeoPoint(Lat(5.0), Lon(5.0))))
        assertFalse(square.contains(GeoPoint(Lat(15.0), Lon(5.0))))
        assertFalse(square.contains(GeoPoint(Lat(-5.0), Lon(5.0))))
        assertFalse(square.contains(GeoPoint(Lat(5.0), Lon(15.0))))
        assertFalse(square.contains(GeoPoint(Lat(5.0), Lon(-5.0))))
    }

    @Test
    fun `the implicit closing edge counts, wherever the ring starts`() {
        val points = square(from = 0.0, to = 10.0).geoPoints

        for (start in points.indices) {
            val ring = Ring(points.drop(start) + points.take(start))
            assertTrue("start $start", ring.contains(GeoPoint(Lat(5.0), Lon(5.0))))
            assertFalse("start $start", ring.contains(GeoPoint(Lat(5.0), Lon(-5.0))))
        }
    }

    @Test
    fun `the notch of a concave ring is outside`() {
        // A "U" open to the north.
        val ring =
            Ring(
                listOf(
                    GeoPoint(Lat(0.0), Lon(0.0)),
                    GeoPoint(Lat(0.0), Lon(9.0)),
                    GeoPoint(Lat(9.0), Lon(9.0)),
                    GeoPoint(Lat(9.0), Lon(6.0)),
                    GeoPoint(Lat(3.0), Lon(6.0)),
                    GeoPoint(Lat(3.0), Lon(3.0)),
                    GeoPoint(Lat(9.0), Lon(3.0)),
                    GeoPoint(Lat(9.0), Lon(0.0)),
                ),
            )

        assertTrue(ring.contains(GeoPoint(Lat(6.0), Lon(1.0))))
        assertFalse(ring.contains(GeoPoint(Lat(6.0), Lon(4.5))))
        assertTrue(ring.contains(GeoPoint(Lat(6.0), Lon(7.0))))
    }

    @Test
    fun `a corner at the same latitude as the point is not counted twice`() {
        // The line going east from (0, 0) or (0, -10) runs through the corners of this diamond.
        val diamond =
            Ring(
                listOf(
                    GeoPoint(Lat(5.0), Lon(0.0)),
                    GeoPoint(Lat(0.0), Lon(5.0)),
                    GeoPoint(Lat(-5.0), Lon(0.0)),
                    GeoPoint(Lat(0.0), Lon(-5.0)),
                ),
            )

        assertTrue(diamond.contains(GeoPoint(Lat(0.0), Lon(0.0))))
        assertFalse(diamond.contains(GeoPoint(Lat(0.0), Lon(-10.0))))
    }

    @Test
    fun `a hole is not part of the polygon`() {
        val polygon = Polygon(square(from = 0.0, to = 10.0), holes = listOf(square(from = 4.0, to = 6.0)))

        assertTrue(polygon.contains(GeoPoint(Lat(2.0), Lon(2.0))))
        assertFalse(polygon.contains(GeoPoint(Lat(5.0), Lon(5.0))))
        assertFalse(polygon.contains(GeoPoint(Lat(20.0), Lon(20.0))))
    }

    @Test
    fun `a country contains the points of all its polygons`() {
        val country =
            country(polygons = listOf(Polygon(square(from = 0.0, to = 1.0)), Polygon(square(from = 10.0, to = 11.0))))

        assertTrue(country.contains(GeoPoint(Lat(0.5), Lon(0.5))))
        assertTrue(country.contains(GeoPoint(Lat(10.5), Lon(10.5))))
        assertFalse(country.contains(GeoPoint(Lat(5.0), Lon(5.0))))
    }

    /** A square covering the same range of latitudes and longitudes. */
    private fun square(
        from: Double,
        to: Double,
    ) = Ring(
        listOf(
            GeoPoint(Lat(from), Lon(from)),
            GeoPoint(Lat(from), Lon(to)),
            GeoPoint(Lat(to), Lon(to)),
            GeoPoint(Lat(to), Lon(from)),
        ),
    )
}
