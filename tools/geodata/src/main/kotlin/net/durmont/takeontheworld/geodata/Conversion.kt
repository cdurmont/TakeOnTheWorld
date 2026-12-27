package net.durmont.takeontheworld.geodata

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.double
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Natural Earth `TYPE` label -> name of the matching constant of the app's `CountryType` enum.
 * Must be kept in sync with app/src/main/java/net/durmont/takeontheworld/core/geo/CountryType.kt.
 */
val COUNTRY_TYPES: Map<String, String> =
    mapOf(
        "Country" to "COUNTRY",
        "Dependency" to "DEPENDENCY",
        "Disputed" to "DISPUTED",
        "Indeterminate" to "INDETERMINATE",
        "Sovereign country" to "SOVEREIGN",
        "Sovereignty" to "SOVEREIGNTY",
    )

/** Natural Earth's placeholder for "no ISO code". */
private const val NO_CODE = "-99"

private val COUNTRY_KEY = Regex("[A-Z]{3}")
private val ISO_CODE = Regex("[A-Z]{2}")

/** Converts one feature of `ne_50m_admin_0_countries`. Fails on anything the app could not represent. */
fun toCountryRecord(feature: JsonObject): CountryRecord {
    val properties = feature.getValue("properties").jsonObject
    val key = properties.string("ADM0_A3")
    require(COUNTRY_KEY.matches(key)) { "Invalid ADM0_A3: \"$key\"" }

    fun fail(message: String): Nothing = throw IllegalArgumentException("$key: $message")

    val isoCode =
        properties.string("ISO_A2_EH").takeIf { it != NO_CODE }?.also {
            if (!ISO_CODE.matches(it)) fail("invalid ISO_A2_EH \"$it\"")
        }
    val neType = properties.string("TYPE")
    val type = COUNTRY_TYPES[neType] ?: fail("unknown TYPE \"$neType\"")
    val difficulty = properties.getValue("LABELRANK").jsonPrimitive.int
    if (difficulty < 0) fail("negative LABELRANK $difficulty")

    return CountryRecord(
        key = key,
        isoCode = isoCode,
        type = type,
        difficulty = difficulty,
        labelPoint =
            latLon(
                lon = properties.getValue("LABEL_X").jsonPrimitive.double,
                lat = properties.getValue("LABEL_Y").jsonPrimitive.double,
            ) ?: fail("label point out of range"),
        nameEn = NAME_FIXES[key]?.en ?: properties.string("NAME_EN").ifBlank { fail("empty NAME_EN") },
        nameFr = NAME_FIXES[key]?.fr ?: properties.string("NAME_FR").ifBlank { fail("empty NAME_FR") },
        inQuiz = key !in NOT_IN_QUIZ,
        placeFr = PLACES[key]?.fr,
        placeEn = PLACES[key]?.en,
        polygons =
            try {
                toPolygons(feature.getValue("geometry").jsonObject)
            } catch (e: IllegalArgumentException) {
                fail(e.message.orEmpty())
            },
    )
}

/** Converts one feature of `ne_50m_admin_0_tiny_countries`, a point. */
fun toMarkerRecord(feature: JsonObject): MarkerRecord {
    val properties = feature.getValue("properties").jsonObject
    val key = properties.string("ADM0_A3")
    require(COUNTRY_KEY.matches(key)) { "Invalid ADM0_A3: \"$key\"" }
    val geometry = feature.getValue("geometry").jsonObject
    require(geometry.string("type") == "Point") { "$key: tiny country is not a Point" }
    return MarkerRecord(
        countryKey = key,
        nameEn = properties.string("NAME_EN").ifBlank { throw IllegalArgumentException("$key: empty NAME_EN") },
        point = toLatLon(geometry.getValue("coordinates")),
    )
}

/** GeoJSON Polygon or MultiPolygon -> list of polygons, each a list of rings (exterior first). */
fun toPolygons(geometry: JsonObject): List<PolygonRings> {
    val coordinates = geometry.getValue("coordinates").jsonArray
    val polygons =
        when (val type = geometry.string("type")) {
            "Polygon" -> listOf(coordinates)
            "MultiPolygon" -> coordinates.map { it.jsonArray }
            else -> throw IllegalArgumentException("unsupported geometry $type")
        }
    require(polygons.isNotEmpty()) { "no polygon" }
    return polygons.map { polygon ->
        require(polygon.isNotEmpty()) { "polygon without exterior ring" }
        polygon.map { toRing(it.jsonArray) }
    }
}

/** GeoJSON ring (closed, [lon, lat] pairs) -> ring with implicit closing, (lat, lon) points. */
fun toRing(ring: JsonArray): RingPoints {
    val points = ring.map(::toLatLon)
    val open = if (points.size > 1 && points.first() == points.last()) points.dropLast(1) else points
    require(open.size >= 3) { "ring with ${open.size} points, at least 3 needed" }
    return open
}

private fun toLatLon(position: JsonElement): LatLon {
    val values = position.jsonArray
    require(values.size >= 2) { "position without 2 coordinates" }
    // GeoJSON order is [longitude, latitude]: this is the only place where it is swapped.
    return latLon(lon = values[0].jsonPrimitive.double, lat = values[1].jsonPrimitive.double)
        ?: throw IllegalArgumentException("position out of range: $values")
}

private fun latLon(
    lat: Double,
    lon: Double,
): LatLon? = if (lat in -90.0..90.0 && lon in -180.0..180.0) LatLon(lat, lon) else null

private fun JsonObject.string(name: String): String {
    val value = get(name) ?: throw IllegalArgumentException("missing property $name")
    require(value != JsonNull && value is JsonPrimitive && value.isString) { "property $name is not a string" }
    return value.contentOrNull.orEmpty()
}
