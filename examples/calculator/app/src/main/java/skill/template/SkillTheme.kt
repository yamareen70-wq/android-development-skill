package skill.template
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
object Spacing { val small=8.dp; val medium=16.dp; val large=24.dp }
private val light=lightColorScheme(primary=Color(0xFF405E9D),onPrimary=Color.White)
private val dark=darkColorScheme(primary=Color(0xFFB0C6FF),onPrimary=Color(0xFF0B2F67))
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable fun SkillTheme(darkMode:Boolean=isSystemInDarkTheme(),content:@Composable ()->Unit) {
    MaterialExpressiveTheme(colorScheme=if(darkMode) dark else light, shapes=Shapes(medium=RoundedCornerShape(16.dp),large=RoundedCornerShape(24.dp)),content=content)
}
