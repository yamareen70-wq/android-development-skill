package skill.template.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import skill.template.CornerStyle
import skill.template.InterfaceDensity
import skill.template.LocalThemeSettings
import skill.template.Spacing

// Native wrappers consume the same live settings as the starter.
object UiTokens {
    val tiny = 4.dp
    val small @Composable get() = Spacing.small
    val compact @Composable get() = (when(LocalThemeSettings.current.density) {
        InterfaceDensity.COMPACT -> 8
        InterfaceDensity.NORMAL -> 12
        InterfaceDensity.COMFORTABLE -> 16
    }).dp
    val medium @Composable get() = Spacing.medium
    val large @Composable get() = Spacing.large
    val extraLarge = 32.dp
    val touch = 48.dp
    val icon = 24.dp
    val fab = 56.dp
    val border = 1.dp
    val button @Composable get() = RoundedCornerShape((24 * when(LocalThemeSettings.current.corners) {
        CornerStyle.SMALL -> .5f
        CornerStyle.MEDIUM -> 1f
        CornerStyle.LARGE -> 1.5f
    }).dp)
    val card @Composable get() = MaterialTheme.shapes.large
    val field @Composable get() = MaterialTheme.shapes.medium
    val dialog @Composable get() = MaterialTheme.shapes.extraLarge
    val shapes @Composable get() = MaterialTheme.shapes
    val typography @Composable get() = MaterialTheme.typography
}
