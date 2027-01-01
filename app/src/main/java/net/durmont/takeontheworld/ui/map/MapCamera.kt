package net.durmont.takeontheworld.ui.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import kotlin.math.min

data class MapCamera(
    val center: MapOffset,
    val zoom: Float,
) {
    fun toScreen(
        mapPoint: MapOffset,
        size: Size,
    ): Offset = size.center + (mapPoint - center) * scale(size)

    fun toMap(
        screenPoint: Offset,
        size: Size,
    ): MapOffset = (screenPoint - size.center) / scale(size) + center

    fun transform(
        centroid: Offset,
        panChange: Offset,
        zoomChange: Float,
        size: Size,
    ): MapCamera {
        val newZoom = (zoom * zoomChange).coerceIn(1.0f, 2000.0f)
        val target = centroid + panChange
        val centroidToMap = toMap(centroid, size)

        val newCenter = centroidToMap - (target - size.center) / copy(zoom = newZoom).scale(size)

        val coercedX: Float = newCenter.x.coerceIn(-X_MAX.toFloat(), X_MAX.toFloat())
        val coercedY: Float = newCenter.y.coerceIn(-Y_MAX.toFloat(), Y_MAX.toFloat())

        return MapCamera(Offset(x = coercedX, y = coercedY), newZoom)
    }

    fun scale(size: Size): Float = (zoom * min(size.width / (2 * X_MAX), size.height / (2 * Y_MAX))).toFloat()
}
