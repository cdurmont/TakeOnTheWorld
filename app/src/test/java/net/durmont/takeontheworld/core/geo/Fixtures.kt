package net.durmont.takeontheworld.core.geo

/** Small valid values to build test objects without repeating boilerplate. */
fun triangle(): Ring =
    Ring(listOf(GeoPoint(Lat(0.0), Lon(0.0)), GeoPoint(Lat(0.0), Lon(1.0)), GeoPoint(Lat(1.0), Lon(0.0))))

fun country(
    key: String = "FRA",
    isoCode: String? = "FR",
    polygons: List<Polygon> = listOf(Polygon(triangle())),
    labelPoint: GeoPoint = GeoPoint(Lat(0.3), Lon(0.3)),
    difficulty: Int = 2,
    inQuiz: Boolean = true,
) = Country(
    key = CountryKey(key),
    isoCode = isoCode?.let(::IsoCode),
    type = CountryType.COUNTRY,
    polygons = polygons,
    labelPoint = labelPoint,
    difficulty = difficulty,
    inQuiz = inQuiz,
)
