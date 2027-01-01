package net.durmont.takeontheworld.ui.map

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import net.durmont.takeontheworld.core.geo.Country
import net.durmont.takeontheworld.core.geo.Polygon
import net.durmont.takeontheworld.core.geo.Ring

fun Country.toPath(): Path {
    val path = Path().apply { fillType = PathFillType.EvenOdd }
    for (poly in polygons) {
        poly.addToPath(path)
    }
    return path
}

private fun Polygon.addToPath(path: Path) {
    exterior.addToPath(path)
    for (hole in holes) {
        hole.addToPath(path)
    }
}

private fun Ring.addToPath(path: Path) {
    val start = geoPoints[0].project()
    path.moveTo(start.x, start.y)
    for (next in geoPoints.drop(1)) {
        val mapPoint = next.project()
        path.lineTo(mapPoint.x, mapPoint.y)
    }
    path.close()
}
