package net.durmont.takeontheworld.ui.map

import net.durmont.takeontheworld.core.geo.GeoPoint
import net.durmont.takeontheworld.core.geo.Lat
import net.durmont.takeontheworld.core.geo.Lon
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Bounds of the projected world, rounded up: the exact values are 2.70663 and 1.317363. */
const val X_MAX = 2.7067
const val Y_MAX = 1.3174

// Coefficients of the Equal Earth projection.
private const val A1 = 1.340264
private const val A2 = -0.081106
private const val A3 = 0.000893
private const val A4 = 0.003796

private val SQRT_3 = sqrt(3.0)

/**
 * A point on the projected map. The origin is at lat 0, lon 0; [y] grows southwards, as on screen:
 * drawing the map only takes a scale and a translation, no flip.
 */
data class MapPoint(
    val x: XCoord,
    val y: YCoord,
)

/**
 * Projects [point] with the Equal Earth projection, which preserves relative areas.
 * The sign of y is flipped compared to the published formula, see [MapPoint].
 */
fun MapPoint(point: GeoPoint): MapPoint {
    val lat = Math.toRadians(point.lat.degrees)
    val lon = Math.toRadians(point.lon.degrees)

    val theta = asin(SQRT_3 / 2 * sin(lat))
    val theta2 = theta * theta
    val theta6 = theta2 * theta2 * theta2
    val theta8 = theta6 * theta2

    val x =
        2 * SQRT_3 * lon * cos(theta) /
            (3 * (A1 + 3 * A2 * theta2 + 7 * A3 * theta6 + 9 * A4 * theta8))
    val y = -theta * (A1 + A2 * theta2 + A3 * theta6 + A4 * theta8)

    return MapPoint(XCoord(x), YCoord(y))
}

/** Inverse of the projection. Null when (x, y) is outside the world. */
fun geoPointAt(
    x: Double,
    y: Double,
): GeoPoint? {
    if (y !in -Y_MAX..Y_MAX) return null

    // Newton's method: 4 steps are enough.
    var theta = -y
    repeat(4) { theta -= (thetaToY(theta) + y) / thetaToSlope(theta) }

    val sinLat = 2 * sin(theta) / SQRT_3
    val lon = Math.toDegrees(SQRT_3 / 2 * x * thetaToSlope(theta) / cos(theta))
    if (sinLat !in -1.0..1.0 || lon !in -180.0..180.0) return null

    return GeoPoint(Lat(Math.toDegrees(asin(sinLat))), Lon(lon))
}

private fun thetaToY(theta: Double): Double {
    val theta2 = theta * theta
    val theta6 = theta2 * theta2 * theta2
    return theta * (A1 + A2 * theta2 + A3 * theta6 + A4 * theta6 * theta2)
}

private fun thetaToSlope(theta: Double): Double {
    val theta2 = theta * theta
    val theta6 = theta2 * theta2 * theta2
    return A1 + 3 * A2 * theta2 + 7 * A3 * theta6 + 9 * A4 * theta6 * theta2
}

@JvmInline
value class XCoord(
    val offset: Double,
) {
    init {
        require(offset in -X_MAX..X_MAX) { "Map x out of range: $offset" }
    }
}

@JvmInline
value class YCoord(
    val offset: Double,
) {
    init {
        require(offset in -Y_MAX..Y_MAX) { "Map y out of range: $offset" }
    }
}
