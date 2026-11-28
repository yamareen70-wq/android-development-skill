package skill.template

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppPaletteTest {
    private fun contrast(a: Color, b: Color): Float {
        val x = a.luminance()
        val y = b.luminance()
        return (maxOf(x, y) + 0.05f) / (minOf(x, y) + 0.05f)
    }

    @Test fun defaultSourceColors() {
        val light = AppPalette.SKY.colorScheme()
        val dark = AppPalette.SLATE_ROSE.colorScheme()
        assertEquals(Color(0xFFFFFFFF), light.background)
        assertEquals(Color(0xFF639EFF), light.primaryContainer)
        assertEquals(Color(0xFF343944), dark.background)
        assertEquals(Color(0xFFFFBCBC), dark.primaryContainer)
    }

    @Test fun paletteContrast() {
        for (palette in AppPalette.entries) {
            val s = palette.colorScheme()
            assertTrue(palette.name, contrast(s.onSurface, s.surface) >= 4.5f)
            assertTrue(palette.name, contrast(s.primary, s.surface) >= 4.5f)
            assertTrue(palette.name, contrast(s.onPrimary, s.primary) >= 4.5f)
            assertTrue(palette.name, contrast(s.onPrimaryContainer, s.primaryContainer) >= 4.5f)
        }
    }
}
