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

    /**
     * Ray casting: a line drawn from [point] towards the east crosses the ring an odd number of
     * times when the point is inside. Points exactly on the border may go either way.
     */
    operator fun contains(point: GeoPoint): Boolean {
        var inside = false
        // Starting from the last point covers the implicit closing edge.
        var previous = geoPoints.last()
        for (current in geoPoints) {
            if (isCrossed(previous, current, point)) inside = !inside
            previous = current
        }
        return inside
    }

    /** Whether the line going east from [point] crosses the edge from [a] to [b]. */
    private fun isCrossed(
        a: GeoPoint,
        b: GeoPoint,
        point: GeoPoint,
    ): Boolean {
        val lat = point.lat.degrees
        val aLat = a.lat.degrees
        val bLat = b.lat.degrees
        // Both ends on the same side: no crossing. This also rules out aLat == bLat below.
        if ((aLat > lat) == (bLat > lat)) return false

        val aLon = a.lon.degrees
        val bLon = b.lon.degrees
        val crossingLon = aLon + (bLon - aLon) * (lat - aLat) / (bLat - aLat)
        return point.lon.degrees < crossingLon
    }
}
