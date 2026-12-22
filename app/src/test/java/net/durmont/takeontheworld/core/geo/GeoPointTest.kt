package net.durmont.takeontheworld.core.geo

import org.junit.Assert.assertThrows
import org.junit.Test

class GeoPointTest {
    @Test
    fun `latitude accepts both poles`() {
        Lat(-90.0)
        Lat(90.0)
    }

    @Test
    fun `latitude rejects values beyond the poles`() {
        assertThrows(IllegalArgumentException::class.java) { Lat(90.0001) }
        assertThrows(IllegalArgumentException::class.java) { Lat(-120.0) }
    }

    @Test
    fun `longitude accepts both sides of the antimeridian`() {
        Lon(-180.0)
        Lon(180.0)
    }

    @Test
    fun `longitude rejects values beyond the antimeridian`() {
        assertThrows(IllegalArgumentException::class.java) { Lon(180.1) }
        assertThrows(IllegalArgumentException::class.java) { Lon(-200.0) }
    }

    @Test
    fun `NaN is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { Lat(Double.NaN) }
        assertThrows(IllegalArgumentException::class.java) { Lon(Double.NaN) }
    }
}
