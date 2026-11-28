package skill.template

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

val LocalThemeSettings = staticCompositionLocalOf { ThemeSettings() }

object Spacing {
    val small @Composable get() = (when(LocalThemeSettings.current.density) { InterfaceDensity.COMPACT -> 6; InterfaceDensity.NORMAL -> 8; InterfaceDensity.COMFORTABLE -> 12 }).dp
    val medium @Composable get() = (when(LocalThemeSettings.current.density) { InterfaceDensity.COMPACT -> 12; InterfaceDensity.NORMAL -> 16; InterfaceDensity.COMFORTABLE -> 20 }).dp
    val large @Composable get() = (when(LocalThemeSettings.current.density) { InterfaceDensity.COMPACT -> 20; InterfaceDensity.NORMAL -> 24; InterfaceDensity.COMFORTABLE -> 32 }).dp
}

fun appShapes(settings: ThemeSettings): Shapes {
    val factor = when(settings.corners) { CornerStyle.SMALL -> .5f; CornerStyle.MEDIUM -> 1f; CornerStyle.LARGE -> 1.5f }
    fun corner(value: Int) = RoundedCornerShape((value * factor).dp)
    return Shapes(extraSmall = corner(4), small = corner(8), medium = corner(16), large = corner(20), extraLarge = corner(28))
}

fun appTypography(settings: ThemeSettings): Typography {
    val base = Typography()
    val family = when(settings.font) {
        AppFont.SYSTEM -> FontFamily.Default
        AppFont.SANS -> FontFamily.SansSerif
        AppFont.SERIF -> FontFamily.Serif
        AppFont.MONOSPACE -> FontFamily.Monospace
    }
    val scale = settings.normalized().fontPercent / 100f
    fun TextStyle.adjust() = copy(fontFamily = family, fontSize = fontSize * scale, lineHeight = lineHeight * scale)
    return base.copy(
        displayLarge = base.displayLarge.adjust(),
        displayMedium = base.displayMedium.adjust(),
        displaySmall = base.displaySmall.adjust(),
        headlineLarge = base.headlineLarge.adjust(),
        headlineMedium = base.headlineMedium.adjust(),
        headlineSmall = base.headlineSmall.adjust(),
        titleLarge = base.titleLarge.adjust(),
        titleMedium = base.titleMedium.adjust(),
        titleSmall = base.titleSmall.adjust(),
        bodyLarge = base.bodyLarge.adjust(),
        bodyMedium = base.bodyMedium.adjust(),
        bodySmall = base.bodySmall.adjust(),
        labelLarge = base.labelLarge.adjust(),
        labelMedium = base.labelMedium.adjust(),
        labelSmall = base.labelSmall.adjust()
    )
}
