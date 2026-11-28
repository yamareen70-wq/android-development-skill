package skill.template

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Font

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SkillTheme(settings: ThemeSettings, content: @Composable () -> Unit) {
    val safe = settings.normalized()
    val systemDark = isSystemInDarkTheme()
    val palette = safe.palette(systemDark)
    val resolved = paletteColors(palette)
    val support = paletteSupport()
    val scheme = remember(resolved, support) { resolved.colorScheme(support) }
    val shapes = remember(safe.corners) { appShapes(safe) }
    val context = LocalContext.current
    val language = LocalConfiguration.current.locales[0].language
    val family = remember(context, language) {
        if(language == LanguageMode.ARABIC.tag) {
            val fontId = ArabicTypeface.resourceId(context)
            if(fontId != 0) FontFamily(Font(fontId)) else FontFamily.SansSerif
        } else FontFamily.Serif
    }
    val typography = remember(family, safe.fontPercent) { appTypography(safe, family) }
    val semantic = remember(scheme, support) { semanticColors(scheme, support) }
    CompositionLocalProvider(LocalThemeSettings provides safe, LocalActivePalette provides palette, LocalSemanticColors provides semantic) {
        MaterialExpressiveTheme(
            colorScheme = scheme,
            shapes = shapes,
            typography = typography,
            motionScheme = if(safe.expressiveMotion) MotionScheme.expressive() else MotionScheme.standard(),
            content = content
        )
    }
}

// Compatible convenience overload for existing simple screens.
@Composable
fun SkillTheme(darkMode: Boolean = isSystemInDarkTheme(), lightPalette: AppPalette = AppPalette.SKY,
    darkPalette: AppPalette = AppPalette.SLATE_ROSE, content: @Composable () -> Unit) =
    SkillTheme(ThemeSettings(mode = if(darkMode) ThemeMode.DARK else ThemeMode.LIGHT, lightPalette = lightPalette, darkPalette = darkPalette), content)
