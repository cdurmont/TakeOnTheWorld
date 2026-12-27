package net.durmont.takeontheworld.core.geo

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
