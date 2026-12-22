package net.durmont.takeontheworld.core.data

import net.durmont.takeontheworld.core.geo.GeoPoint
import net.durmont.takeontheworld.core.geo.Lat
import net.durmont.takeontheworld.core.geo.Lon
import net.durmont.takeontheworld.core.geo.Ring
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class DecodeRingTest {
    @Test
    fun `reads little-endian float32, latitude before longitude`() {
        // Bytes written by hand, as tools/geodata lays them out, one "lat lon" string per point:
        // 1.0f = 0x3F800000, 2.0f = 0x40000000, -1.0f = 0xBF800000, -2.0f = 0xC0000000,
        // each written least significant byte first.
        val blob = hex("0000803F 00000040", "00000000 00000000", "000080BF 000000C0")

        val expected =
            Ring(
                listOf(
                    GeoPoint(Lat(1.0), Lon(2.0)),
                    GeoPoint(Lat(0.0), Lon(0.0)),
                    GeoPoint(Lat(-1.0), Lon(-2.0)),
                ),
            )
        assertEquals(expected, decodeRing(blob, pointCount = 3))
    }

    @Test
    fun `keeps a longitude beyond the latitude range`() {
        // Swapping lat and lon would make Lat(170.0) fail.
        val ring = decodeRing(encode(80.0f to 170.0f, 0.0f to -180.0f, -90.0f to 180.0f), pointCount = 3)

        assertEquals(GeoPoint(Lat(80.0), Lon(170.0)), ring.geoPoints[0])
        assertEquals(GeoPoint(Lat(-90.0), Lon(180.0)), ring.geoPoints[2])
    }

    @Test
    fun `fails when the BLOB size does not match the point count`() {
        val blob = encode(1.0f to 2.0f, 3.0f to 4.0f, 5.0f to 6.0f)

        assertThrows(IllegalStateException::class.java) { decodeRing(blob, pointCount = 4) }
        assertThrows(IllegalStateException::class.java) { decodeRing(blob + 0, pointCount = 3) }
    }

    @Test
    fun `fails on a ring of fewer than 3 points`() {
        assertThrows(IllegalArgumentException::class.java) {
            decodeRing(encode(1.0f to 2.0f, 3.0f to 4.0f), pointCount = 2)
        }
    }

    @Test
    fun `fails on an out-of-range latitude`() {
        assertThrows(IllegalArgumentException::class.java) {
            decodeRing(encode(91.0f to 0.0f, 0.0f to 0.0f, 0.0f to 1.0f), pointCount = 3)
        }
    }

    /** "0000803F 00000040" → the 8 bytes 00 00 80 3F 00 00 00 40. Spaces are ignored. */
    private fun hex(vararg points: String): ByteArray =
        points
            .joinToString("")
            .replace(" ", "")
            .chunked(2)
            .map { it.toInt(16).toByte() }
            .toByteArray()

    /** Encodes (lat, lon) pairs the way tools/geodata does. */
    private fun encode(vararg points: Pair<Float, Float>): ByteArray {
        val buffer = ByteBuffer.allocate(points.size * 8).order(ByteOrder.LITTLE_ENDIAN)
        points.forEach { (lat, lon) -> buffer.putFloat(lat).putFloat(lon) }
        return buffer.array()
    }
}
