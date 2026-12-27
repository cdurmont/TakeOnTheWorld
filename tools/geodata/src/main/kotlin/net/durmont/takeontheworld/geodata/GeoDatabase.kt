package net.durmont.takeontheworld.geodata

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.sql.Connection
import java.sql.DriverManager

/** Schema version, stored in `PRAGMA user_version`. Bump it on any schema change. */
const val SCHEMA_VERSION = 2

val SCHEMA =
    listOf(
        """
        CREATE TABLE country (
          key         TEXT PRIMARY KEY,
          iso_code    TEXT,
          type        TEXT NOT NULL,
          difficulty  INTEGER NOT NULL,
          label_lat   REAL NOT NULL,
          label_lon   REAL NOT NULL,
          name_en     TEXT NOT NULL,
          name_fr     TEXT NOT NULL,
          in_quiz     INTEGER NOT NULL,
          place_fr    TEXT,
          place_en    TEXT
        ) WITHOUT ROWID
        """,
        """
        CREATE TABLE ring (
          country_key   TEXT    NOT NULL REFERENCES country(key),
          polygon_index INTEGER NOT NULL,
          ring_index    INTEGER NOT NULL,
          point_count   INTEGER NOT NULL,
          geo_points    BLOB    NOT NULL,
          PRIMARY KEY (country_key, polygon_index, ring_index)
        ) WITHOUT ROWID
        """,
        """
        CREATE TABLE marker (
          country_key TEXT NOT NULL REFERENCES country(key),
          name_en     TEXT NOT NULL,
          lat         REAL NOT NULL,
          lon         REAL NOT NULL
        )
        """,
        """
        CREATE TABLE meta (
          key   TEXT PRIMARY KEY,
          value TEXT NOT NULL
        )
        """,
    ).map { it.trimIndent() }

/**
 * Ring points as stored in `ring.geo_points`: for each point, latitude then longitude,
 * as 32-bit little-endian floats. The app must read it with ByteOrder.LITTLE_ENDIAN.
 */
fun encodeRing(points: RingPoints): ByteArray {
    val buffer = ByteBuffer.allocate(points.size * 2 * Float.SIZE_BYTES).order(ByteOrder.LITTLE_ENDIAN)
    points.forEach {
        buffer.putFloat(it.lat.toFloat())
        buffer.putFloat(it.lon.toFloat())
    }
    return buffer.array()
}

/**
 * Writes a fresh database to [output]. The file is built next to it and moved into place at the
 * end, so a failed import never leaves a half-written database behind.
 */
fun writeGeoDatabase(
    output: Path,
    result: ImportResult,
    meta: Map<String, String>,
) {
    Files.createDirectories(output.toAbsolutePath().parent)
    val tmp = output.resolveSibling("${output.fileName}.tmp")
    Files.deleteIfExists(tmp)
    try {
        DriverManager.getConnection("jdbc:sqlite:$tmp").use { db ->
            db.autoCommit = false
            db.createStatement().use { st -> SCHEMA.forEach(st::execute) }
            insertCountries(db, result.countries)
            insertMarkers(db, result.markers)
            db.prepareStatement("INSERT INTO meta VALUES (?, ?)").use { st ->
                meta.toSortedMap().forEach { (key, value) ->
                    st.setString(1, key)
                    st.setString(2, value)
                    st.executeUpdate()
                }
            }
            db.commit()
            db.autoCommit = true
            db.createStatement().use { st ->
                st.execute("PRAGMA user_version = $SCHEMA_VERSION")
                st.execute("VACUUM")
            }
        }
        Files.move(tmp, output, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
    } finally {
        Files.deleteIfExists(tmp)
    }
}

private fun insertCountries(
    db: Connection,
    countries: List<CountryRecord>,
) {
    val countrySt = db.prepareStatement("INSERT INTO country VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")
    val ringSt = db.prepareStatement("INSERT INTO ring VALUES (?, ?, ?, ?, ?)")
    countrySt.use {
        ringSt.use {
            countries.forEach { c ->
                countrySt.setString(1, c.key)
                countrySt.setString(2, c.isoCode)
                countrySt.setString(3, c.type)
                countrySt.setInt(4, c.difficulty)
                countrySt.setDouble(5, c.labelPoint.lat)
                countrySt.setDouble(6, c.labelPoint.lon)
                countrySt.setString(7, c.nameEn)
                countrySt.setString(8, c.nameFr)
                countrySt.setInt(9, if (c.inQuiz) 1 else 0)
                countrySt.setString(10, c.placeFr)
                countrySt.setString(11, c.placeEn)
                countrySt.executeUpdate()
                c.polygons.forEachIndexed { polygonIndex, rings ->
                    rings.forEachIndexed { ringIndex, points ->
                        ringSt.setString(1, c.key)
                        ringSt.setInt(2, polygonIndex)
                        ringSt.setInt(3, ringIndex)
                        ringSt.setInt(4, points.size)
                        ringSt.setBytes(5, encodeRing(points))
                        ringSt.executeUpdate()
                    }
                }
            }
        }
    }
}

private fun insertMarkers(
    db: Connection,
    markers: List<MarkerRecord>,
) {
    db.prepareStatement("INSERT INTO marker VALUES (?, ?, ?, ?)").use { st ->
        markers.forEach { m ->
            st.setString(1, m.countryKey)
            st.setString(2, m.nameEn)
            st.setDouble(3, m.point.lat)
            st.setDouble(4, m.point.lon)
            st.executeUpdate()
        }
    }
}
