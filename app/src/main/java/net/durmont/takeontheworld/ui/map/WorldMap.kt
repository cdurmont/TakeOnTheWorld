package net.durmont.takeontheworld.ui.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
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

@Composable
fun WorldMap(
    camera: MapCamera,
    countryMap: Map<Country, Path>,
    selectedCountry: Country?,
    selectedName: String?,
    onTap: (GeoPoint?) -> Unit,
    onTransform: (centroid: Offset, panChange: Offset, zoomChange: Float, size: Size) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedColor = MaterialTheme.colorScheme.primaryContainer
    val landColor = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outline
    val labelColor = MaterialTheme.colorScheme.onSurface
    val labelStyle = MaterialTheme.typography.labelLarge
    val textMeasurer = rememberTextMeasurer()
    val currentCamera by rememberUpdatedState(camera)

    Canvas(
        modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { centroid, panChange, zoomChange, _ ->
                    onTransform(centroid, panChange, zoomChange, size.toSize())
                }
            }.pointerInput(onTap) {
                detectTapGestures { tap ->
                    val mapTap = currentCamera.toMap(tap, size.toSize())
                    val geoPoint = geoPointAt(mapTap)
                    onTap(geoPoint)
                }
            },
    ) {
        val fit = currentCamera.scale(size)

        withTransform({
            val pos = currentCamera.toScreen(Offset.Zero, size)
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
        if (selectedCountry != null && selectedName != null) {
            val labelCenter = currentCamera.toScreen(selectedCountry.labelPoint.project(), size)
            val text = textMeasurer.measure(selectedName, labelStyle)
            drawText(text, labelColor, topLeft = labelCenter - text.size.center.toOffset())
        }
    }
}
