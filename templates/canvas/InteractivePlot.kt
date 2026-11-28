package skill.template
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

// Domain layer supplies normalized coordinates [0, 1]; null marks a discontinuity.
@Composable fun InteractivePlot(samples: List<Offset?>, description: String, modifier: Modifier = Modifier) {
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    val color = MaterialTheme.colorScheme.primary
    val axes = MaterialTheme.colorScheme.outline
    Canvas(modifier.semantics { contentDescription = description }.pointerInput(Unit) {
        detectTransformGestures { centroid, delta, scale, _ ->
            val next = (zoom * scale).coerceIn(0.5f, 10f)
            val center = Offset(size.width / 2f, size.height / 2f)
            pan = centroid - center - (centroid - center - pan) * (next / zoom) + delta
            zoom = next
        }
    }) {
        val center = Offset(size.width / 2f, size.height / 2f)
        fun map(p: Offset) = center + pan + Offset((p.x - .5f) * size.width * zoom, (.5f - p.y) * size.height * zoom)
        clipRect {
            drawLine(axes, map(Offset(0f, 0f)), map(Offset(1f, 0f)), 1.dp.toPx())
            drawLine(axes, map(Offset(0f, 0f)), map(Offset(0f, 1f)), 1.dp.toPx())
            var previous: Offset? = null
            for (sample in samples) {
                if (sample == null || sample.x !in 0f..1f || sample.y !in 0f..1f) {
                    previous = null
                    continue
                }
                val point = map(sample)
                previous?.let { drawLine(color, it, point, 2.dp.toPx()) }
                previous = point
            }
        }
    }
}
