package net.durmont.takeontheworld.core.geo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class RingTest {
    @Test
    fun `a ring needs at least 3 points`() {
        assertThrows(IllegalArgumentException::class.java) { Ring(emptyList()) }
        assertThrows(IllegalArgumentException::class.java) {
            Ring(listOf(GeoPoint(Lat(0.0), Lon(0.0)), GeoPoint(Lat(1.0), Lon(1.0))))
        }
    }

    @Test
    fun `a triangle is a valid ring`() {
        assertEquals(3, triangle().geoPoints.size)
    }

    @Test
    fun `rings and polygons are compared by content`() {
        assertEquals(triangle(), triangle())
        assertEquals(Polygon(triangle()), Polygon(triangle(), holes = emptyList()))
    }
}
