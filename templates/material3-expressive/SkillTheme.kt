package skill.template

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp

// Independent color system. See references/color-system.md for provenance.
object Spacing {
    val small = 8.dp
    val medium = 16.dp
    val large = 24.dp
}

@Composable
private fun rememberAppScheme(dark: Boolean, lightPalette: AppPalette, darkPalette: AppPalette): ColorScheme {
    require(!lightPalette.dark && darkPalette.dark)
    val colors = paletteColors(if (dark) darkPalette else lightPalette)
    val support = paletteSupport()
    return remember(colors, support) { colors.colorScheme(support) }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SkillTheme(
    darkMode: Boolean = isSystemInDarkTheme(),
    lightPalette: AppPalette = AppPalette.SKY,
    darkPalette: AppPalette = AppPalette.SLATE_ROSE,
    content: @Composable () -> Unit
) {
    val scheme = rememberAppScheme(darkMode, lightPalette, darkPalette)
    MaterialExpressiveTheme(
        colorScheme = scheme,
        shapes = Shapes(medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(24.dp)),
        content = content
    )
}
