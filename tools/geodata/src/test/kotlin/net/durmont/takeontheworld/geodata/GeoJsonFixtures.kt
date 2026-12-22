package net.durmont.takeontheworld.geodata

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

/** A closed GeoJSON square ring, in [lon, lat] order, around (lon, lat) = (x, y). */
fun square(
    x: Double,
    y: Double,
    size: Double = 1.0,
): String = "[[$x,$y],[${x + size},$y],[${x + size},${y + size}],[$x,${y + size}],[$x,$y]]"

fun countryProperties(
    key: String = "FRA",
    iso: String = "FR",
    type: String = "Country",
    labelRank: Int = 2,
    labelX: Double = 2.5,
    labelY: Double = 46.7,
    nameEn: String = "France",
    nameFr: String = "France",
): String =
    """{"ADM0_A3":"$key","ISO_A2_EH":"$iso","TYPE":"$type","LABELRANK":$labelRank,
       "LABEL_X":$labelX,"LABEL_Y":$labelY,"NAME_EN":"$nameEn","NAME_FR":"$nameFr"}"""

fun feature(
    properties: String = countryProperties(),
    geometry: String = """{"type":"Polygon","coordinates":[${square(0.0, 40.0)}]}""",
): String = """{"type":"Feature","properties":$properties,"geometry":$geometry}"""

fun featureCollection(vararg features: String): String =
    """{"type":"FeatureCollection","features":[${features.joinToString(",")}]}"""

fun json(text: String): JsonObject = Json.parseToJsonElement(text).jsonObject

fun marker(
    key: String,
    name: String,
    lon: Double,
    lat: Double,
): String =
    """{"type":"Feature","properties":{"ADM0_A3":"$key","NAME_EN":"$name"},
       "geometry":{"type":"Point","coordinates":[$lon,$lat]}}"""
