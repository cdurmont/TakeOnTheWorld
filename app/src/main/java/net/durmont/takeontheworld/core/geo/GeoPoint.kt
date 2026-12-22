package net.durmont.takeontheworld.core.geo

/** A position on the globe, in WGS84 degrees. Distinct [Lat] and [Lon] types prevent swapping them. */
data class GeoPoint(
    val lat: Lat,
    val lon: Lon,
)

@JvmInline
value class Lat(
    val degrees: Double,
) {
    init {
        // Also rejects NaN: every comparison with NaN is false.
        require(degrees in -90.0..90.0) { "Latitude out of range: $degrees" }
    }
}

@JvmInline
value class Lon(
    val degrees: Double,
) {
    init {
        // Both bounds included: Natural Earth splits Russia and Fiji on the antimeridian.
        require(degrees in -180.0..180.0) { "Longitude out of range: $degrees" }
    }
}
