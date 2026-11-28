package skill.template

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.colorResource

// Only resource IDs are stored here; all source values live in res/values/colors.xml.
enum class AppPalette(
    val dark: Boolean,
    val backgroundId: Int, val panelId: Int, val accentId: Int,
    val textId: Int, val mutedTextId: Int
) {
    SKY(false, R.color.palette_sky_background, R.color.palette_sky_panel, R.color.palette_sky_accent, R.color.palette_sky_text, R.color.palette_sky_muted_text),
    SLATE_ROSE(true, R.color.palette_slate_rose_background, R.color.palette_slate_rose_panel, R.color.palette_slate_rose_accent, R.color.palette_slate_rose_text, R.color.palette_slate_rose_muted_text),
    BERRY_NIGHT(true, R.color.palette_berry_night_background, R.color.palette_berry_night_panel, R.color.palette_berry_night_accent, R.color.palette_berry_night_text, R.color.palette_berry_night_muted_text),
    NEON_VIOLET(false, R.color.palette_neon_violet_background, R.color.palette_neon_violet_panel, R.color.palette_neon_violet_accent, R.color.palette_neon_violet_text, R.color.palette_neon_violet_muted_text),
    PURE_BLACK(true, R.color.palette_pure_black_background, R.color.palette_pure_black_panel, R.color.palette_pure_black_accent, R.color.palette_pure_black_text, R.color.palette_pure_black_muted_text),
    OCEAN_BLUE(false, R.color.palette_ocean_blue_background, R.color.palette_ocean_blue_panel, R.color.palette_ocean_blue_accent, R.color.palette_ocean_blue_text, R.color.palette_ocean_blue_muted_text),
    LEAF(false, R.color.palette_leaf_background, R.color.palette_leaf_panel, R.color.palette_leaf_accent, R.color.palette_leaf_text, R.color.palette_leaf_muted_text),
    CHARCOAL_BLUE(true, R.color.palette_charcoal_blue_background, R.color.palette_charcoal_blue_panel, R.color.palette_charcoal_blue_accent, R.color.palette_charcoal_blue_text, R.color.palette_charcoal_blue_muted_text),
    AMBER_NAVY(true, R.color.palette_amber_navy_background, R.color.palette_amber_navy_panel, R.color.palette_amber_navy_accent, R.color.palette_amber_navy_text, R.color.palette_amber_navy_muted_text),
    BERRY_DAY(false, R.color.palette_berry_day_background, R.color.palette_berry_day_panel, R.color.palette_berry_day_accent, R.color.palette_berry_day_text, R.color.palette_berry_day_muted_text),
    JADE_NIGHT(true, R.color.palette_jade_night_background, R.color.palette_jade_night_panel, R.color.palette_jade_night_accent, R.color.palette_jade_night_text, R.color.palette_jade_night_muted_text),
    FOREST_NIGHT(true, R.color.palette_forest_night_background, R.color.palette_forest_night_panel, R.color.palette_forest_night_accent, R.color.palette_forest_night_text, R.color.palette_forest_night_muted_text);

    fun resolve(read: (Int) -> Color) = PaletteColors(dark, read(backgroundId), read(panelId), read(accentId), read(textId), read(mutedTextId))
}

data class PaletteSupport(
    val inkDark: Color, val inkLight: Color,
    val tertiaryDark: Color, val tertiaryLight: Color, val secondarySeed: Color, val tertiarySeed: Color,
    val errorDark: Color, val errorLight: Color, val success: Color, val warning: Color, val info: Color
) {
    companion object {
        fun resolve(read: (Int) -> Color) = PaletteSupport(
            read(R.color.palette_ink_dark), read(R.color.palette_ink_light),
            read(R.color.palette_tertiary_dark), read(R.color.palette_tertiary_light),
            read(R.color.palette_secondary_seed), read(R.color.palette_tertiary_seed),
            read(R.color.palette_error_dark), read(R.color.palette_error_light),
            read(R.color.palette_success), read(R.color.palette_warning), read(R.color.palette_info)
        )
    }
}

@Composable fun paletteColors(palette: AppPalette) = PaletteColors(
    palette.dark, colorResource(palette.backgroundId), colorResource(palette.panelId),
    colorResource(palette.accentId), colorResource(palette.textId), colorResource(palette.mutedTextId)
)
@Composable fun paletteSupport() = PaletteSupport(
    colorResource(R.color.palette_ink_dark), colorResource(R.color.palette_ink_light),
    colorResource(R.color.palette_tertiary_dark), colorResource(R.color.palette_tertiary_light),
    colorResource(R.color.palette_secondary_seed), colorResource(R.color.palette_tertiary_seed),
    colorResource(R.color.palette_error_dark), colorResource(R.color.palette_error_light),
    colorResource(R.color.palette_success), colorResource(R.color.palette_warning), colorResource(R.color.palette_info)
)

data class PaletteColors(val dark: Boolean, val background: Color, val panel: Color, val accent: Color, val text: Color, val mutedText: Color) {
    fun colorScheme(support: PaletteSupport): ColorScheme {
        val bg = background
        val ink = readable(support, text.compositeOver(bg), bg)
        val muted = readable(support, mutedText.compositeOver(bg), bg)
        val action = readable(support, accent, bg)
        val onAccent = bestInk(support, accent)
        val container = lerp(bg, accent, 0.14f)
        val elevated = lerp(panel, ink, 0.06f)
        val highest = lerp(panel, ink, 0.11f)
        val fixed = accent
        val secondary = readable(support, lerp(accent, muted, 0.60f), bg)
        val tertiary = readable(support, lerp(accent, if (dark) support.tertiaryDark else support.tertiaryLight, 0.55f), bg)
        val tertiaryBox = lerp(bg, tertiary, 0.14f)
        val fixedSecondary = lerp(fixed, support.secondarySeed, 0.4f)
        val fixedTertiary = lerp(fixed, support.tertiarySeed, 0.5f)
        val error = readable(support, if (dark) support.errorDark else support.errorLight, bg)
        val errorBox = lerp(bg, error, 0.18f)
        // The full Material 3 color scheme is populated so default purple never leaks in.
        // Exact source accent remains in primaryContainer; primary is contrast-corrected.
        return lightColorScheme(
            primary = action, onPrimary = bestInk(support, action),
            primaryContainer = accent, onPrimaryContainer = onAccent,
            inversePrimary = readable(support, accent, ink),
            secondary = secondary, onSecondary = bestInk(support, secondary),
            secondaryContainer = container, onSecondaryContainer = readable(support, ink, container),
            tertiary = tertiary, onTertiary = bestInk(support, tertiary),
            tertiaryContainer = tertiaryBox, onTertiaryContainer = readable(support, ink, tertiaryBox),
            background = bg, onBackground = ink,
            surface = bg, onSurface = ink,
            surfaceVariant = elevated, onSurfaceVariant = readable(support, muted, elevated),
            surfaceTint = accent,
            inverseSurface = ink, inverseOnSurface = readable(support, bg, ink),
            error = error, onError = bestInk(support, error),
            errorContainer = errorBox, onErrorContainer = readable(support, error, errorBox),
            outline = readable(support, muted, bg, 3f), outlineVariant = lerp(bg, ink, 0.25f),
            scrim = support.inkDark,
            surfaceBright = if (dark) highest else bg,
            surfaceDim = if (dark) bg else highest,
            surfaceContainerLowest = bg, surfaceContainerLow = lerp(panel, ink, 0.025f),
            surfaceContainer = lerp(panel, ink, 0.04f), surfaceContainerHigh = elevated,
            surfaceContainerHighest = highest,
            primaryFixed = fixed, primaryFixedDim = fixed,
            onPrimaryFixed = bestInk(support, fixed), onPrimaryFixedVariant = bestInk(support, fixed),
            secondaryFixed = fixedSecondary, secondaryFixedDim = fixedSecondary,
            onSecondaryFixed = bestInk(support, fixedSecondary), onSecondaryFixedVariant = bestInk(support, fixedSecondary),
            tertiaryFixed = fixedTertiary, tertiaryFixedDim = fixedTertiary,
            onTertiaryFixed = bestInk(support, fixedTertiary), onTertiaryFixedVariant = bestInk(support, fixedTertiary)
        )
    }
}

internal fun contrast(a: Color, b: Color): Float {
    val x = a.luminance()
    val y = b.luminance()
    return (maxOf(x, y) + 0.05f) / (minOf(x, y) + 0.05f)
}

internal fun bestInk(support: PaletteSupport, background: Color): Color =
    if (contrast(support.inkDark, background) >= contrast(support.inkLight, background))
        support.inkDark else support.inkLight

internal fun readable(support: PaletteSupport, foreground: Color, background: Color, minimum: Float = 4.5f): Color {
    val fg = foreground.compositeOver(background)
    if (contrast(fg, background) >= minimum) return fg
    val target = bestInk(support, background)
    // Preserve hue as much as possible while reaching the target contrast.
    for (step in 1..100) {
        val candidate = lerp(fg, target, step / 100f)
        if (contrast(candidate, background) >= minimum) return candidate
    }
    return target
}

internal fun prefersDarkSystemIcons(surface: Color, support: PaletteSupport): Boolean = bestInk(support, surface) == support.inkDark
