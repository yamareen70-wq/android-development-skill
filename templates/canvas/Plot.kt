package skill.template
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
// Samples are normalized to [0, 1]; null/non-finite entries break the line.
@Composable
fun Plot(samples: List<Float?>, description: String, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    Canvas(modifier.semantics { contentDescription = description }) {
        if (samples.size < 2) return@Canvas
        clipRect {
            for (i in 1 until samples.size) {
                val a = samples[i - 1] ?: continue
                val b = samples[i] ?: continue
                if (!a.isFinite() || !b.isFinite() || a !in 0f..1f || b !in 0f..1f) continue
                val x1 = size.width * (i - 1) / (samples.size - 1)
                val x2 = size.width * i / (samples.size - 1)
                drawLine(color, Offset(x1, size.height * (1f - a)), Offset(x2, size.height * (1f - b)), strokeWidth = 2.dp.toPx())
            }
        }
    }
}
