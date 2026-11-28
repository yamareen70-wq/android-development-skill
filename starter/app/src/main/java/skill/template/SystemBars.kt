package skill.template

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat

@Composable fun ComponentActivity.ApplyThemeSystemBars(navigationSurface: Color = MaterialTheme.colorScheme.surface) {
    val statusSurface = MaterialTheme.colorScheme.surface
    val support = paletteSupport()
    SideEffect {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = prefersDarkSystemIcons(statusSurface, support)
            isAppearanceLightNavigationBars = prefersDarkSystemIcons(navigationSurface, support)
        }
    }
}
