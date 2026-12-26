package net.durmont.takeontheworld.ui.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.center
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toOffset
import androidx.compose.ui.unit.toSize
import net.durmont.takeontheworld.core.geo.Country
import net.durmont.takeontheworld.core.geo.GeoPoint
import kotlin.math.min

@Composable
fun WorldMap(
    countryMap: Map<Country, Path>,
    selectedCountry: Country?,
    onTap: (GeoPoint?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedColor = MaterialTheme.colorScheme.primaryContainer
    val landColor = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outline
    val labelColor = MaterialTheme.colorScheme.onSurface
    val labelStyle = MaterialTheme.typography.labelLarge
    val textMeasurer = rememberTextMeasurer()
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }

    Canvas(
        modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { centroid, panChange, zoomChange, _ ->
                    val newZoom = (zoom * zoomChange).coerceIn(1.0f, 2000.0f)
                    // The map point under the fingers must stay there: its distance to the map
                    // origin grows by the same ratio as the zoom, and pan compensates for it.
                    val fingers = centroid - size.center.toOffset()
                    pan = fingers + panChange - (fingers - pan) * (newZoom / zoom)
                    zoom = newZoom
                }
            }.pointerInput(onTap) {
                detectTapGestures { tap ->
                    val mapTap = (tap - pan - size.center.toOffset()) / mapScale(size.toSize(), zoom)
                    val geoPoint = geoPointAt(mapTap.x.toDouble(), mapTap.y.toDouble())
                    onTap(geoPoint)
                }
            },
    ) {
        val fit = mapScale(size, zoom)

        withTransform({
            val pos = center.plus(pan)
            translate(pos.x, pos.y)
            scale(fit, fit, pivot = Offset.Zero)
        }) {
            for ((country, path) in countryMap) {
                if (country == selectedCountry) {
                    drawPath(path, selectedColor)
                } else {
                    drawPath(path, landColor)
                }
            }
            for (path in countryMap.values) {
                drawPath(path, borderColor, style = Stroke(1.dp.toPx() / fit))
            }
        }

        // Outside withTransform: the text must not be scaled with the map.
        if (selectedCountry != null) {
            val label = MapPoint(selectedCountry.labelPoint)
            val labelCenter = center + pan + Offset(label.x.offset.toFloat(), label.y.offset.toFloat()) * fit
            val text = textMeasurer.measure(selectedCountry.key.code, labelStyle)
            drawText(text, labelColor, topLeft = labelCenter - text.size.center.toOffset())
        }
    }
}

private fun mapScale(
    size: Size,
    zoom: Float,
): Float = (zoom * min(size.width / (2 * X_MAX), size.height / (2 * Y_MAX))).toFloat()
