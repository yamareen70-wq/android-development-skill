package skill.template

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

data class SemanticColor(val foreground: Color, val container: Color, val onContainer: Color)
data class SemanticColors(val success: SemanticColor, val warning: SemanticColor, val info: SemanticColor)

fun semanticColors(scheme: ColorScheme, support: PaletteSupport): SemanticColors {
    fun role(seed: Color): SemanticColor {
        val container = lerp(scheme.surface, seed, .14f)
        return SemanticColor(readable(support, seed, scheme.surface), container, readable(support, seed, container))
    }
    return SemanticColors(role(support.success), role(support.warning), role(support.info))
}
val LocalSemanticColors = staticCompositionLocalOf<SemanticColors> { throw IllegalStateException() }
