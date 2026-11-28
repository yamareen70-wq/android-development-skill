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
import kotlin.math.sin
@Composable fun InteractivePlot(description:String, modifier:Modifier=Modifier) {
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    val color=MaterialTheme.colorScheme.primary
    val axes=MaterialTheme.colorScheme.outline
    Canvas(modifier.semantics { contentDescription=description }.pointerInput(Unit) {
        detectTransformGestures { _, delta, scale, _ ->
            zoom=(zoom*scale).coerceIn(0.5f,10f)
            pan=(pan+delta).let { Offset(it.x.coerceIn(-10000f,10000f),it.y.coerceIn(-10000f,10000f)) }
        }
    }) {
        val origin=Offset(size.width/2+pan.x,size.height/2+pan.y)
        val unit=size.width/12f*zoom
        if(unit<=0f) return@Canvas
        clipRect {
            drawLine(axes,Offset(0f,origin.y),Offset(size.width,origin.y))
            drawLine(axes,Offset(origin.x,0f),Offset(origin.x,size.height))
            var prev:Offset?=null
            for(i in 0..400) {
                val px=size.width*i/400f
                val x=(px-origin.x)/unit
                val point=Offset(px,origin.y-sin(x)*unit)
                prev?.let { drawLine(color,it,point,2.dp.toPx()) }
                prev=point
            }
        }
    }
}
