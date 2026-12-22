package net.durmont.takeontheworld.core.geo

/**
 * A closed line of points. Closing is implicit: the last point connects back to the first one,
 * which is not repeated (unlike GeoJSON). Code walking the edges must include that closing edge.
 */
data class Ring(
    val geoPoints: List<GeoPoint>,
) {
    init {
        require(geoPoints.size >= 3) { "A ring needs at least 3 points, got ${geoPoints.size}" }
    }
}
