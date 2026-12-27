package net.durmont.takeontheworld.core.geo

import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private const val EARTH_RADIUS: Double = 6371.0

/**
 * A country as stored in geo.db. Its name is not part of the model: it depends on the locale
 * and is resolved elsewhere.
 *
 * Two countries are equal when they have the same [key], whatever their geometry: the key is the
 * country's identity, and comparing thousands of points in a `Set` or a `Map` would be wasted work.
 */
class Country(
    val key: CountryKey,
    val isoCode: IsoCode?,
    val type: CountryType,
    val polygons: List<Polygon>,
    val labelPoint: GeoPoint,
    val difficulty: Int,
    /** False for territories: drawn on the map, never asked. */
    val inQuiz: Boolean,
) {
    init {
        require(polygons.isNotEmpty()) { "Country ${key.code} has no polygon" }
        require(difficulty >= 0) { "Country ${key.code} has a negative difficulty: $difficulty" }
    }

    fun distanceKmTo(other: Country): Double {
        // 1. les 2 latitudes et l'écart de longitude, en radians
        val lat1 = Math.toRadians(labelPoint.lat.degrees)
        val lat2 = Math.toRadians(other.labelPoint.lat.degrees)
        val deltaLat = abs(lat1 - lat2)
        val deltaLon = Math.toRadians(abs(labelPoint.lon.degrees - other.labelPoint.lon.degrees))

        // 2. a (formule de Haversine) : sin²(Δlat / 2) + cos(lat1) × cos(lat2) × sin²(Δlon / 2)
        val a = sin(deltaLat / 2) * sin(deltaLat / 2) + cos(lat1) * cos(lat2) * sin(deltaLon / 2) * sin(deltaLon / 2)

        // 3. d = 2 × 6371 × asin(√a)
        return 2 * EARTH_RADIUS * asin(sqrt(a))
    }

    fun contains(point: GeoPoint): Boolean {
        for (polygon in polygons) {
            if (polygon.contains(point)) {
                return true
            }
        }
        return false
    }

    override fun equals(other: Any?): Boolean = other is Country && other.key == key

    override fun hashCode(): Int = key.hashCode()

    override fun toString(): String = "Country(${key.code})"
}
