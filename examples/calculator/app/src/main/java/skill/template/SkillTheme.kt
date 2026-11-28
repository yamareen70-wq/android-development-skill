package skill.template

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

// Palette values sourced from Aefyr/SAI colors.xml and styles.xml.
// Original Compose implementation; only color values and roles are reused.
// Source: https://github.com/Aefyr/SAI/blob/master/app/src/main/res/values/colors.xml
object Spacing {
    val small = 8.dp
    val medium = 16.dp
    val large = 24.dp
}

enum class SaiPalette(
    val dark: Boolean,
    val background: Color,
    val panel: Color,
    val accent: Color,
    val text: Color,
    val mutedText: Color
) {
    SAI(false, Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFF639EFF), Color(0xFF444444), Color(0xFF444444)),
    RUBY(true, Color(0xFF343944), Color(0xFF3A404A), Color(0xFFFFBCBC), Color(0xFFE5E5E5), Color(0xFFE5E5E5)),
    RENA(true, Color(0xFF212735), Color(0xFF293042), Color(0xFFE52C5F), Color(0xFFF7F4F4), Color(0xFFC9CACB)),
    ROOTER(false, Color(0xFF9600FF), Color(0xFF9600FF), Color(0xFF00FF00), Color(0xFF00FF00), Color(0xFF00FF00)),
    AMOLED(true, Color(0xFF000000), Color(0xFF0D0D0D), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF)),
    PIXEL(false, Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFF448AFF), Color(0xDE000000), Color(0xDE000000)),
    FDROID(false, Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFF8BC34A), Color(0xFF444444), Color(0xFF444444)),
    DARK(true, Color(0xFF131313), Color(0xFF1A1A1A), Color(0xFF71AAEB), Color(0xFFFFFFFF), Color(0xFFE0E0E0)),
    GOLD(true, Color(0xFF000D26), Color(0xFF000F2E), Color(0xFFE9B115), Color(0xFFE6E6E6), Color(0xFFD9D9D9)),
    RENA_LIGHT(false, Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFE52C5F), Color(0xFF444444), Color(0xFF444444)),
    MINT(true, Color(0xFF141F33), Color(0xFF18243B), Color(0xFF86E2B3), Color(0xFFCAD7E0), Color(0xFFC3D0D9)),
    FDROID_DARK(true, Color(0xFF1C1D21), Color(0xFF1F2024), Color(0xFF8BC34A), Color(0xFFEDEDED), Color(0xFFE6E6E6));

    fun colorScheme(): ColorScheme {
        val bg = background
        val ink = readable(text.compositeOver(bg), bg)
        val muted = readable(mutedText.compositeOver(bg), bg)
        val action = readable(accent, bg)
        val onAccent = bestInk(accent)
        val container = lerp(bg, accent, 0.14f)
        val elevated = lerp(panel, ink, 0.06f)
        val highest = lerp(panel, ink, 0.11f)
        val fixed = SAI.accent
        val error = readable(if (dark) Color(0xFFFFB4AB) else Color(0xFFBA1A1A), bg)
        val errorBox = lerp(bg, error, 0.18f)
        // The full M3 1.4 color scheme is populated so default purple never leaks in.
        // Exact source accent remains in primaryContainer; primary is contrast-corrected.
        return lightColorScheme(
            primary = action, onPrimary = bestInk(action),
            primaryContainer = accent, onPrimaryContainer = onAccent,
            inversePrimary = readable(accent, ink),
            secondary = muted, onSecondary = bestInk(muted),
            secondaryContainer = container, onSecondaryContainer = readable(ink, container),
            tertiary = action, onTertiary = bestInk(action),
            tertiaryContainer = container, onTertiaryContainer = readable(ink, container),
            background = bg, onBackground = ink,
            surface = bg, onSurface = ink,
            surfaceVariant = elevated, onSurfaceVariant = readable(muted, elevated),
            surfaceTint = accent,
            inverseSurface = ink, inverseOnSurface = readable(bg, ink),
            error = error, onError = bestInk(error),
            errorContainer = errorBox, onErrorContainer = readable(error, errorBox),
            outline = readable(muted, bg, 3f), outlineVariant = lerp(bg, ink, 0.25f),
            scrim = Color.Black,
            surfaceBright = if (dark) highest else bg,
            surfaceDim = if (dark) bg else highest,
            surfaceContainerLowest = bg, surfaceContainerLow = panel,
            surfaceContainer = panel, surfaceContainerHigh = elevated,
            surfaceContainerHighest = highest,
            primaryFixed = fixed, primaryFixedDim = fixed,
            onPrimaryFixed = bestInk(fixed), onPrimaryFixedVariant = bestInk(fixed),
            secondaryFixed = fixed, secondaryFixedDim = fixed,
            onSecondaryFixed = bestInk(fixed), onSecondaryFixedVariant = bestInk(fixed),
            tertiaryFixed = fixed, tertiaryFixedDim = fixed,
            onTertiaryFixed = bestInk(fixed), onTertiaryFixedVariant = bestInk(fixed)
        )
    }
}

private fun contrast(a: Color, b: Color): Float {
    val x = a.luminance()
    val y = b.luminance()
    return (maxOf(x, y) + 0.05f) / (minOf(x, y) + 0.05f)
}

private fun bestInk(background: Color): Color =
    if (contrast(Color.Black, background) >= contrast(Color.White, background))
        Color.Black else Color.White

private fun readable(foreground: Color, background: Color, minimum: Float = 4.5f): Color {
    val fg = foreground.compositeOver(background)
    if (contrast(fg, background) >= minimum) return fg
    val target = bestInk(background)
    // Preserve hue as much as possible while reaching the target contrast.
    for (step in 1..100) {
        val candidate = lerp(fg, target, step / 100f)
        if (contrast(candidate, background) >= minimum) return candidate
    }
    return target
}

@Composable
private fun rememberSaiScheme(dark: Boolean, lightPalette: SaiPalette, darkPalette: SaiPalette): ColorScheme {
    require(!lightPalette.dark && darkPalette.dark) { "Choose matching light and dark palettes" }
    return remember(dark, lightPalette, darkPalette) {
        (if (dark) darkPalette else lightPalette).colorScheme()
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SkillTheme(
    darkMode: Boolean = isSystemInDarkTheme(),
    lightPalette: SaiPalette = SaiPalette.SAI,
    darkPalette: SaiPalette = SaiPalette.RUBY,
    content: @Composable () -> Unit
) {
    val scheme = rememberSaiScheme(darkMode, lightPalette, darkPalette)
    MaterialExpressiveTheme(
        colorScheme = scheme,
        shapes = Shapes(medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(24.dp)),
        content = content
    )
}
