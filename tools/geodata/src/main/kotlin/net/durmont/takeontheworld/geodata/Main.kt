package net.durmont.takeontheworld.geodata

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import kotlin.io.path.Path
import kotlin.io.path.fileSize
import kotlin.io.path.readText
import kotlin.system.exitProcess

/** Pinned Natural Earth release: the checksums make the import reproducible. */
private const val NE_VERSION = "v5.1.2"
private const val NE_BASE_URL = "https://raw.githubusercontent.com/nvkelso/natural-earth-vector/$NE_VERSION/geojson"

private class Source(
    val fileName: String,
    val sha256: String,
) {
    val url = "$NE_BASE_URL/$fileName"
}

private val COUNTRIES =
    Source(
        "ne_50m_admin_0_countries.geojson",
        "3e458fc036ad0a66411f2c1e6cac49c5d7bfb81cb1123bc513b22511a2b7fdeb",
    )
private val TINY_COUNTRIES =
    Source(
        "ne_50m_admin_0_tiny_countries.geojson",
        "e44d2a67feed7fd0c74b4b2c0342ade1983c038e43e32acc461c82bfa6538009",
    )

/** Usage: geodata <output geo.db> <download cache directory> */
fun main(args: Array<String>) {
    if (args.size != 2) {
        System.err.println("Usage: geodata <output geo.db> <download cache directory>")
        exitProcess(2)
    }
    val output = Path(args[0])
    val cache = Path(args[1])

    val countriesJson = fetch(COUNTRIES, cache).readText()
    val tinyJson = fetch(TINY_COUNTRIES, cache).readText()
    val result = importNaturalEarth(countriesJson, tinyJson)
    checkCuration(result)

    val meta =
        mapOf(
            "source" to "Natural Earth $NE_VERSION, 1:50m",
            "source_countries" to COUNTRIES.url,
            "source_countries_sha256" to COUNTRIES.sha256,
            "source_tiny_countries" to TINY_COUNTRIES.url,
            "source_tiny_countries_sha256" to TINY_COUNTRIES.sha256,
            "generator" to "tools/geodata",
        )
    writeGeoDatabase(output, result, meta)
    report(result, output)
}

/** Stops the import on a typo in the curated lists, or on a quiz country without its place. */
private fun checkCuration(result: ImportResult) {
    val quizKeys =
        result.countries
            .filter { it.inQuiz }
            .map { it.key }
            .toSet()
    check(quizKeys.size == QUIZ_COUNTRY_COUNT) {
        "${quizKeys.size} countries in the quiz, expected $QUIZ_COUNTRY_COUNT"
    }
    check(quizKeys == PLACES.keys) {
        "No place for ${quizKeys - PLACES.keys}, or place outside the quiz: ${PLACES.keys - quizKeys}"
    }
}

/** Downloads [source] into [cache] unless already there, and checks its SHA-256 in both cases. */
private fun fetch(
    source: Source,
    cache: Path,
): Path {
    val file = cache.resolve(source.fileName)
    if (!Files.exists(file) || sha256(file) != source.sha256) {
        println("Downloading ${source.url}")
        Files.createDirectories(cache)
        val client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build()
        val response =
            client.send(HttpRequest.newBuilder(URI(source.url)).build(), HttpResponse.BodyHandlers.ofFile(file))
        check(response.statusCode() == 200) { "HTTP ${response.statusCode()} for ${source.url}" }
    }
    val actual = sha256(file)
    check(actual == source.sha256) {
        "Checksum mismatch for ${source.fileName}: expected ${source.sha256}, got $actual"
    }
    return file
}

private fun sha256(file: Path): String =
    MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)).joinToString("") { "%02x".format(it) }

private fun report(
    result: ImportResult,
    output: Path,
) {
    val polygons = result.countries.sumOf { it.polygons.size }
    val rings = result.countries.sumOf { c -> c.polygons.sumOf { it.size } }
    val points = result.countries.sumOf { c -> c.polygons.sumOf { p -> p.sumOf { it.size } } }
    println("Wrote $output (${output.fileSize() / 1024} KiB)")
    println("  ${result.countries.size} countries, $polygons polygons, $rings rings, $points points")
    println("  ${result.countries.count { it.isoCode == null }} countries without ISO code")
    println("  ${result.countries.count { it.inQuiz }} countries in the quiz")
    println("  ${result.markers.size} markers")
    result.skippedMarkers.forEach { println("  skipped marker (no such country): $it") }
}
