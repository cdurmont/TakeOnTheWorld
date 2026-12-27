package net.durmont.takeontheworld.geodata

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.sql.Connection
import java.sql.DriverManager

class GeoDatabaseTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val result =
        importNaturalEarth(
            featureCollection(
                feature(
                    countryProperties(key = "ZAF", iso = "ZA", nameEn = "South Africa", nameFr = "Afrique du Sud"),
                    """{"type":"MultiPolygon","coordinates":[
                        [${square(16.0, -35.0, 10.0)},${square(27.0, -30.0)}],
                        [${square(37.5, -47.0, 0.5)}]]}""",
                ),
                feature(countryProperties(key = "SOL", iso = "-99", nameEn = "Somaliland", nameFr = "Somaliland")),
            ),
            featureCollection(marker("ZAF", "Marion Island", lon = 37.8, lat = -46.9)),
        )

    private fun writeAndOpen(): Connection {
        val file = tmp.root.toPath().resolve("geo.db")
        writeGeoDatabase(file, result, mapOf("source" to "test"))
        return DriverManager.getConnection("jdbc:sqlite:$file")
    }

    private fun Connection.query(sql: String): List<List<Any?>> =
        createStatement().use { st ->
            st.executeQuery(sql).use { rs ->
                buildList {
                    while (rs.next()) add((1..rs.metaData.columnCount).map(rs::getObject))
                }
            }
        }

    @Test
    fun `coordinates are little-endian float32, latitude first`() {
        val bytes = encodeRing(listOf(LatLon(lat = 1.0, lon = -2.0)))
        // 1.0f = 0x3F800000, -2.0f = 0xC0000000, least significant byte first
        assertArrayEquals(byteArrayOf(0, 0, 0x80.toByte(), 0x3F, 0, 0, 0, 0xC0.toByte()), bytes)
    }

    @Test
    fun `schema has our column names and version`() {
        writeAndOpen().use { db ->
            assertEquals(listOf(listOf(SCHEMA_VERSION)), db.query("PRAGMA user_version"))
            assertEquals(
                listOf(
                    "key",
                    "iso_code",
                    "type",
                    "difficulty",
                    "label_lat",
                    "label_lon",
                    "name_en",
                    "name_fr",
                    "in_quiz",
                    "place_fr",
                    "place_en",
                ),
                db.query("PRAGMA table_info(country)").map { it[1] },
            )
            assertEquals(
                listOf("country_key", "polygon_index", "ring_index", "point_count", "geo_points"),
                db.query("PRAGMA table_info(ring)").map { it[1] },
            )
        }
    }

    @Test
    fun `countries are written, with NULL for a missing ISO code`() {
        writeAndOpen().use { db ->
            val rows =
                db.query(
                    "SELECT key, iso_code, type, difficulty, name_fr, in_quiz, place_fr, place_en " +
                        "FROM country ORDER BY key",
                )
            assertEquals(listOf("SOL", null, "COUNTRY", 2, "Somaliland", 0, null, null), rows[0])
            assertEquals(
                listOf("ZAF", "ZA", "COUNTRY", 2, "Afrique du Sud", 1, "en Afrique du Sud", "in South Africa"),
                rows[1],
            )
            assertNull(rows[0][1])
        }
    }

    @Test
    fun `rings keep their polygon and hole order, and decode back to their points`() {
        writeAndOpen().use { db ->
            val rings =
                db.query(
                    "SELECT polygon_index, ring_index, point_count, geo_points FROM ring " +
                        "WHERE country_key = 'ZAF' ORDER BY polygon_index, ring_index",
                )
            assertEquals(listOf(listOf(0, 0), listOf(0, 1), listOf(1, 0)), rings.map { it.take(2) })

            val hole = rings[1]
            val buffer = ByteBuffer.wrap(hole[3] as ByteArray).order(ByteOrder.LITTLE_ENDIAN)
            val decoded = List(hole[2] as Int) { LatLon(buffer.float.toDouble(), buffer.float.toDouble()) }
            assertEquals(result.countries.single { it.key == "ZAF" }.polygons[0][1], decoded)
        }
    }

    @Test
    fun `markers and meta are written`() {
        writeAndOpen().use { db ->
            assertEquals(listOf(listOf("ZAF", "Marion Island")), db.query("SELECT country_key, name_en FROM marker"))
            assertEquals(listOf(listOf("source", "test")), db.query("SELECT key, value FROM meta"))
        }
    }

    @Test
    fun `rewriting replaces the database and leaves no temporary file`() {
        val file = tmp.root.toPath().resolve("geo.db")
        writeGeoDatabase(file, result, emptyMap())
        val first = Files.readAllBytes(file)
        writeGeoDatabase(file, result, emptyMap())
        assertArrayEquals("same input, same bytes", first, Files.readAllBytes(file))
        assertFalse(Files.exists(file.resolveSibling("geo.db.tmp")))
    }
}
