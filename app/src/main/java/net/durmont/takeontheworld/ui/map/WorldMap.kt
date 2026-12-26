package net.durmont.takeontheworld.ui.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import kotlin.math.min

@Composable
fun WorldMap(
    paths: List<Path>,
    modifier: Modifier = Modifier,
) {
    val land = MaterialTheme.colorScheme.surfaceVariant
    val border = MaterialTheme.colorScheme.outline

    Canvas(modifier.fillMaxSize()) {
        // échelle, transformation, puis les deux boucles
        val fit = min(size.width / (2 * X_MAX), size.height / (2 * Y_MAX)).toFloat()

        withTransform({
            translate(center.x, center.y)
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
