package net.durmont.takeontheworld.ui.map

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.center
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toOffset
import kotlin.math.min

@Composable
fun WorldMap(
    paths: List<Path>,
    modifier: Modifier = Modifier,
) {
    val land = MaterialTheme.colorScheme.surfaceVariant
    val border = MaterialTheme.colorScheme.outline
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }

    Canvas(
        modifier.fillMaxSize().pointerInput(Unit) {
            detectTransformGestures { centroid, panChange, zoomChange, _ ->
                val newZoom = (zoom * zoomChange).coerceIn(1.0f, 2000.0f)
                // The map point under the fingers must stay there: its distance to the map
                // origin grows by the same ratio as the zoom, and pan compensates for it.
                val fingers = centroid - size.center.toOffset()
                pan = fingers + panChange - (fingers - pan) * (newZoom / zoom)
                zoom = newZoom
            }
        },
    ) {
        // échelle, transformation, puis les deux boucles
        val fit = (zoom * min(size.width / (2 * X_MAX), size.height / (2 * Y_MAX))).toFloat()

        withTransform({
            val pos = center.plus(pan)
            translate(pos.x, pos.y)
            scale(fit, fit, pivot = Offset.Zero)
        }) {
            for (path in paths) {
                drawPath(path, land)
            }
            for (path in paths) {
                drawPath(path, border, style = Stroke(1.dp.toPx() / fit))
            }
        }
    }
}
