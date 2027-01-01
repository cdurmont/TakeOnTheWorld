package net.durmont.takeontheworld.ui.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import org.junit.Assert.assertEquals
import org.junit.Test

class MapCameraTest {
    private val screen = Size(width = 1000f, height = 2000f)

    /** Roughly over France: y is negative, since it grows southwards from the equator. */
    private val france = MapCamera(center = Offset(0.04f, -0.9f), zoom = 11f)

    @Test
    fun `the center of the camera is in the middle of the screen`() {
        assertOffset(screen.center, france.toScreen(france.center, screen))
        assertOffset(france.center, france.toMap(screen.center, screen), delta = 0.0001f)
    }

    @Test
    fun `toMap is the inverse of toScreen`() {
        val tap = Offset(120f, 1650f)
        assertOffset(tap, france.toScreen(france.toMap(tap, screen), screen))
    }

    @Test
    fun `the point under the fingers follows them`() {
        val fingers = Offset(700f, 400f)
        val move = Offset(30f, -20f)
        val under = france.toMap(fingers, screen)

        val moved = france.transform(fingers, move, zoomChange = 2f, size = screen)

        assertEquals(22f, moved.zoom, 0f)
        assertOffset(fingers + move, moved.toScreen(under, screen))
    }

    @Test
    fun `a gesture that does not move leaves the camera in place, in all four quarters of the map`() {
        for (center in listOf(Offset(1f, 1f), Offset(1f, -1f), Offset(-1f, 1f), Offset(-1f, -1f))) {
            val camera = MapCamera(center, zoom = 5f)
            val same = camera.transform(screen.center, Offset.Zero, zoomChange = 1f, size = screen)
            assertOffset(center, same.center, delta = 0.0001f)
        }
    }

    @Test
    fun `the center never leaves the map`() {
        // Dragging the map to the right and down shows what is on its left and up.
        val drag = Offset(1_000_000f, 1_000_000f)
        val limit = Offset(X_MAX.toFloat(), Y_MAX.toFloat())
        assertOffset(-limit, france.transform(screen.center, drag, 1f, screen).center, delta = 0.0001f)
        assertOffset(limit, france.transform(screen.center, -drag, 1f, screen).center, delta = 0.0001f)
    }

    @Test
    fun `the zoom stays between 1 and 2000`() {
        assertEquals(1f, france.transform(screen.center, Offset.Zero, 0.001f, screen).zoom, 0f)
        assertEquals(2000f, france.transform(screen.center, Offset.Zero, 10_000f, screen).zoom, 0f)
    }

    private fun assertOffset(
        expected: Offset,
        actual: Offset,
        delta: Float = 0.5f,
    ) {
        assertEquals("x", expected.x, actual.x, delta)
        assertEquals("y", expected.y, actual.y, delta)
    }
}
