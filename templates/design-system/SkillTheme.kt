package skill.template
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
object Spacing {
    val small = 8.dp
    val medium = 16.dp
    val large = 24.dp
}
private val Light = lightColorScheme(primary = Color(0xFF405E9D), onPrimary = Color.White)
private val Dark = darkColorScheme(primary = Color(0xFFB0C6FF), onPrimary = Color(0xFF0B2F67))
@Composable
fun SkillTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
}
