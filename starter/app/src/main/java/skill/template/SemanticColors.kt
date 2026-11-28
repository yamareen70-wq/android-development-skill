package skill.template

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

data class SemanticColor(val foreground: Color, val container: Color, val onContainer: Color)
data class SemanticColors(val success: SemanticColor, val warning: SemanticColor, val info: SemanticColor)

fun semanticColors(scheme: ColorScheme): SemanticColors {
    fun role(seed: Color): SemanticColor {
        val container = lerp(scheme.surface, seed, .14f)
        return SemanticColor(readable(seed, scheme.surface), container, readable(seed, container))
    }
    return SemanticColors(role(SemanticSeeds.success), role(SemanticSeeds.warning), role(SemanticSeeds.info))
}
val LocalSemanticColors = staticCompositionLocalOf<SemanticColors> { error("Use SkillTheme") }
