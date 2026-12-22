package net.durmont.takeontheworld.geodata

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

/** Turns the two Natural Earth GeoJSON files into geo.db records. Pure: no file or network access. */
fun importNaturalEarth(
    countriesGeoJson: String,
    tinyCountriesGeoJson: String,
): ImportResult {
    val countries = features(countriesGeoJson).map(::toCountryRecord).sortedBy { it.key }
    val duplicates = countries.groupBy { it.key }.filterValues { it.size > 1 }.keys
    require(duplicates.isEmpty()) { "Duplicate ADM0_A3: $duplicates" }

    val keys = countries.mapTo(HashSet()) { it.key }
    val (markers, orphans) = features(tinyCountriesGeoJson).map(::toMarkerRecord).partition { it.countryKey in keys }
    return ImportResult(
        countries = countries,
        markers = markers.sortedWith(compareBy({ it.countryKey }, { it.nameEn })),
        skippedMarkers = orphans.map { "${it.countryKey} ${it.nameEn}" }.sorted(),
    )
}

private fun features(geoJson: String) =
    Json
        .parseToJsonElement(geoJson)
        .jsonObject
        .getValue("features")
        .jsonArray
        .map { it.jsonObject }
