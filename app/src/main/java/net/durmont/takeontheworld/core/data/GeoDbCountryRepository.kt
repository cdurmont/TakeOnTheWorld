package net.durmont.takeontheworld.core.data

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import net.durmont.takeontheworld.core.geo.Country
import net.durmont.takeontheworld.core.geo.CountryKey
import net.durmont.takeontheworld.core.geo.CountryName
import net.durmont.takeontheworld.core.geo.CountryType
import net.durmont.takeontheworld.core.geo.GeoPoint
import net.durmont.takeontheworld.core.geo.IsoCode
import net.durmont.takeontheworld.core.geo.Lat
import net.durmont.takeontheworld.core.geo.Lon
import net.durmont.takeontheworld.core.geo.Polygon
import net.durmont.takeontheworld.core.geo.Ring
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Schema version written by tools/geodata (`PRAGMA user_version`). */
private const val GEO_DB_VERSION = 2

/** Two little-endian float32 per point: latitude, then longitude. */
private const val BYTES_PER_POINT = 8

class GeoDbCountryRepository(
    private val context: Context,
) : CountryRepository {
    private val mutex = Mutex()
    private var cache: List<Country>? = null
    private var namesCache: Map<CountryKey, CountryName>? = null

    override suspend fun countries(): List<Country> =
        mutex.withLock {
            cache ?: read { db -> readCountries(db, readPolygons(db)) }.also { cache = it }
        }

    override suspend fun countryNames(): Map<CountryKey, CountryName> =
        mutex.withLock {
            namesCache ?: read(::readNames).also { namesCache = it }
        }

    /** Opens geo.db on the IO dispatcher, checks its version, then runs [block] on it. */
    private suspend fun <T> read(block: (SQLiteDatabase) -> T): T =
        withContext(Dispatchers.IO) {
            openDatabase().use { db ->
                check(db.version == GEO_DB_VERSION) {
                    "geo.db has schema version ${db.version}, expected $GEO_DB_VERSION"
                }
                block(db)
            }
        }

    private fun readNames(db: SQLiteDatabase): Map<CountryKey, CountryName> =
        db
            .rawQuery("SELECT \"key\", name_en, name_fr FROM country", null)
            .mapRows {
                CountryKey(string("key")) to CountryName(english = string("name_en"), french = string("name_fr"))
            }.toMap()

    private fun readCountries(
        db: SQLiteDatabase,
        polygonsByKey: Map<String, List<Polygon>>,
    ): List<Country> =
        db
            .rawQuery(
                "SELECT \"key\", iso_code, type, difficulty, label_lat, label_lon, in_quiz " +
                    "FROM country ORDER BY \"key\"",
                null,
            ).mapRows {
                val key = string("key")
                Country(
                    key = CountryKey(key),
                    isoCode = stringOrNull("iso_code")?.let(::IsoCode),
                    type = CountryType.valueOf(string("type")),
                    // A country without rings fails in Country's own check, with its key in the message.
                    polygons = polygonsByKey[key].orEmpty(),
                    labelPoint = GeoPoint(Lat(double("label_lat")), Lon(double("label_lon"))),
                    difficulty = int("difficulty"),
                    inQuiz = int("in_quiz") == 1,
                )
            }

    /** Reads every ring in one query, then groups them: country, then polygon, then exterior + holes. */
    private fun readPolygons(db: SQLiteDatabase): Map<String, List<Polygon>> =
        db
            .rawQuery(
                "SELECT country_key, polygon_index, ring_index, point_count, geo_points FROM ring " +
                    "ORDER BY country_key, polygon_index, ring_index",
                null,
            ).mapRows {
                RingRow(
                    countryKey = string("country_key"),
                    polygonIndex = int("polygon_index"),
                    ringIndex = int("ring_index"),
                    ring = decodeRing(blob("geo_points"), int("point_count")),
                )
            }.groupBy { it.countryKey }
            .mapValues { (_, rows) -> rows.groupBy { it.polygonIndex }.values.map { it.toPolygon() } }

    private fun openDatabase(): SQLiteDatabase {
        val target = context.getDatabasePath("geo.db")
        val appUpdatedAt = context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime
        if (!target.exists() || target.lastModified() < appUpdatedAt) {
            target.parentFile?.mkdirs()
            val tmp = File(target.path + ".tmp")
            context.assets.open("geo.db").use { input ->
                tmp.outputStream().use { output -> input.copyTo(output) }
            }
            tmp.renameTo(target)
        }
        return SQLiteDatabase.openDatabase(target.path, null, SQLiteDatabase.OPEN_READONLY)
    }
}

/** One row of the `ring` table, its geometry already decoded. */
private class RingRow(
    val countryKey: String,
    val polygonIndex: Int,
    val ringIndex: Int,
    val ring: Ring,
)

/** The rows of one polygon, sorted by ring_index: 0 is the exterior, the others are holes. */
private fun List<RingRow>.toPolygon(): Polygon {
    val exterior = first()
    check(exterior.ringIndex == 0) {
        "Polygon ${exterior.polygonIndex} of ${exterior.countryKey} has no exterior ring"
    }
    return Polygon(exterior = exterior.ring, holes = drop(1).map { it.ring })
}

/** Decodes a `geo_points` BLOB. Pure function: testable without Android. */
internal fun decodeRing(
    blob: ByteArray,
    pointCount: Int,
): Ring {
    check(blob.size == pointCount * BYTES_PER_POINT) {
        "BLOB of ${blob.size} bytes for $pointCount points"
    }
    val buffer = ByteBuffer.wrap(blob).order(ByteOrder.LITTLE_ENDIAN)
    return Ring(
        List(pointCount) {
            val lat = buffer.float
            val lon = buffer.float
            GeoPoint(Lat(lat.toDouble()), Lon(lon.toDouble()))
        },
    )
}

/** Runs [transform] on each row, then closes the cursor (even on an exception). */
private inline fun <T> Cursor.mapRows(transform: Cursor.() -> T): List<T> =
    use {
        buildList {
            while (moveToNext()) add(this@mapRows.transform())
        }
    }

private fun Cursor.column(name: String): Int = getColumnIndexOrThrow(name)

private fun Cursor.string(name: String): String = getString(column(name))

private fun Cursor.stringOrNull(name: String): String? = column(name).let { if (isNull(it)) null else getString(it) }

private fun Cursor.int(name: String): Int = getInt(column(name))

private fun Cursor.double(name: String): Double = getDouble(column(name))

private fun Cursor.blob(name: String): ByteArray = getBlob(column(name))
