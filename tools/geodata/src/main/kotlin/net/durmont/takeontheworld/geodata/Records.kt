package net.durmont.takeontheworld.geodata

/**
 * What goes into geo.db, already in the app's terms. Natural Earth names never get past [Conversion].
 * Polygons follow the app model: ring 0 is the exterior, the next ones are holes; closing is implicit.
 */
data class LatLon(
    val lat: Double,
    val lon: Double,
)

typealias RingPoints = List<LatLon>
typealias PolygonRings = List<RingPoints>

data class CountryRecord(
    val key: String,
    val isoCode: String?,
    val type: String,
    val difficulty: Int,
    val labelPoint: LatLon,
    val nameEn: String,
    val nameFr: String,
    val inQuiz: Boolean,
    /** Null when the country is not in the quiz. */
    val placeFr: String?,
    val placeEn: String?,
    val polygons: List<PolygonRings>,
)

data class MarkerRecord(
    val countryKey: String,
    val nameEn: String,
    val point: LatLon,
)

data class ImportResult(
    val countries: List<CountryRecord>,
    val markers: List<MarkerRecord>,
    /** Markers left out because their country has no polygon (e.g. Gibraltar), as "KEY name". */
    val skippedMarkers: List<String>,
)
