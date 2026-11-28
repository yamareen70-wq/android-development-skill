package skill.template

import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

// Source values preserved; see references/color-system.md.
enum class AppPalette(
    val dark: Boolean,
    val background: Color,
    val panel: Color,
    val accent: Color,
    val text: Color,
    val mutedText: Color
) {
    SKY(false, Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFF639EFF), Color(0xFF444444), Color(0xFF444444)),
    SLATE_ROSE(true, Color(0xFF343944), Color(0xFF3A404A), Color(0xFFFFBCBC), Color(0xFFE5E5E5), Color(0xFFE5E5E5)),
    BERRY_NIGHT(true, Color(0xFF212735), Color(0xFF293042), Color(0xFFE52C5F), Color(0xFFF7F4F4), Color(0xFFC9CACB)),
    NEON_VIOLET(false, Color(0xFF9600FF), Color(0xFF9600FF), Color(0xFF00FF00), Color(0xFF00FF00), Color(0xFF00FF00)),
    PURE_BLACK(true, Color(0xFF000000), Color(0xFF0D0D0D), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF)),
    OCEAN_BLUE(false, Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFF448AFF), Color(0xDE000000), Color(0xDE000000)),
    LEAF(false, Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFF8BC34A), Color(0xFF444444), Color(0xFF444444)),
    CHARCOAL_BLUE(true, Color(0xFF131313), Color(0xFF1A1A1A), Color(0xFF71AAEB), Color(0xFFFFFFFF), Color(0xFFE0E0E0)),
    AMBER_NAVY(true, Color(0xFF000D26), Color(0xFF000F2E), Color(0xFFE9B115), Color(0xFFE6E6E6), Color(0xFFD9D9D9)),
    BERRY_DAY(false, Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFE52C5F), Color(0xFF444444), Color(0xFF444444)),
    JADE_NIGHT(true, Color(0xFF141F33), Color(0xFF18243B), Color(0xFF86E2B3), Color(0xFFCAD7E0), Color(0xFFC3D0D9)),
    FOREST_NIGHT(true, Color(0xFF1C1D21), Color(0xFF1F2024), Color(0xFF8BC34A), Color(0xFFEDEDED), Color(0xFFE6E6E6));

    fun colorScheme(fixedAccent: Color = SKY.accent): ColorScheme {
        val bg = background
        val ink = readable(text.compositeOver(bg), bg)
        val muted = readable(mutedText.compositeOver(bg), bg)
        val action = readable(accent, bg)
        val onAccent = bestInk(accent)
        val container = lerp(bg, accent, 0.14f)
        val elevated = lerp(panel, ink, 0.06f)
        val highest = lerp(panel, ink, 0.11f)
        val fixed = fixedAccent
        val secondary = readable(lerp(accent, muted, 0.60f), bg)
        val tertiary = readable(lerp(accent, if (dark) Color(0xFFFFD7A8) else Color(0xFF68517E), 0.55f), bg)
        val tertiaryBox = lerp(bg, tertiary, 0.14f)
        val fixedSecondary = lerp(fixed, Color(0xFF666666), 0.4f)
        val fixedTertiary = lerp(fixed, Color(0xFFE5AD84), 0.5f)
        val error = readable(if (dark) Color(0xFFFFB4AB) else Color(0xFFBA1A1A), bg)
        val errorBox = lerp(bg, error, 0.18f)
        // The full M3 1.4 color scheme is populated so default purple never leaks in.
        // Exact source accent remains in primaryContainer; primary is contrast-corrected.
        return lightColorScheme(
            primary = action, onPrimary = bestInk(action),
            primaryContainer = accent, onPrimaryContainer = onAccent,
            inversePrimary = readable(accent, ink),
            secondary = secondary, onSecondary = bestInk(secondary),
            secondaryContainer = container, onSecondaryContainer = readable(ink, container),
            tertiary = tertiary, onTertiary = bestInk(tertiary),
            tertiaryContainer = tertiaryBox, onTertiaryContainer = readable(ink, tertiaryBox),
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
            surfaceContainerLowest = bg, surfaceContainerLow = lerp(panel, ink, 0.025f),
            surfaceContainer = lerp(panel, ink, 0.04f), surfaceContainerHigh = elevated,
            surfaceContainerHighest = highest,
            primaryFixed = fixed, primaryFixedDim = fixed,
            onPrimaryFixed = bestInk(fixed), onPrimaryFixedVariant = bestInk(fixed),
            secondaryFixed = fixedSecondary, secondaryFixedDim = fixedSecondary,
            onSecondaryFixed = bestInk(fixedSecondary), onSecondaryFixedVariant = bestInk(fixedSecondary),
            tertiaryFixed = fixedTertiary, tertiaryFixedDim = fixedTertiary,
            onTertiaryFixed = bestInk(fixedTertiary), onTertiaryFixedVariant = bestInk(fixedTertiary)
        )
    }
}

internal fun contrast(a: Color, b: Color): Float {
    val x = a.luminance()
    val y = b.luminance()
    return (maxOf(x, y) + 0.05f) / (minOf(x, y) + 0.05f)
}

internal fun bestInk(background: Color): Color =
    if (contrast(Color.Black, background) >= contrast(Color.White, background))
        Color.Black else Color.White

internal fun readable(foreground: Color, background: Color, minimum: Float = 4.5f): Color {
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


// Central semantic seeds, never consumed directly by app-owned controls.
internal object SemanticSeeds {
    val success = Color(0xFF25834D)
    val warning = Color(0xFFC37B12)
    val info = Color(0xFF397CBF)
}
internal fun prefersDarkSystemIcons(surface: Color): Boolean = bestInk(surface) == Color.Black
