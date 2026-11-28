package skill.template

import org.junit.Assert.*
import org.junit.Test

class ThemeSettingsTest {
    @Test fun defaultsAndSystemMode() {
        val s = ThemeSettings()
        assertEquals(AppPalette.SKY, s.palette(false))
        assertEquals(AppPalette.SLATE_ROSE, s.palette(true))
        assertEquals(AppPalette.SKY, s.copy(mode = ThemeMode.LIGHT).palette(true))
        assertEquals(AppPalette.SLATE_ROSE, s.copy(mode = ThemeMode.DARK).palette(false))
    }
    @Test fun invalidValuesAreNormalized() {
        val s = ThemeSettings(lightPalette = AppPalette.PURE_BLACK, darkPalette = AppPalette.SKY, fontPercent = 999).normalized()
        assertEquals(AppPalette.SKY, s.lightPalette)
        assertEquals(AppPalette.SLATE_ROSE, s.darkPalette)
        assertEquals(130, s.fontPercent)
    }
    @Test fun semanticAndColorRoles() {
        for (p in AppPalette.entries) {
            val resolved = PaletteResourceFixture.palette(p)
            val support = PaletteResourceFixture.support
            val c = resolved.colorScheme(support)
            assertEquals(resolved.background, c.surface)
            assertEquals(resolved.accent, c.primaryContainer)
            for ((fg,bg) in listOf(c.onSecondary to c.secondary, c.onTertiary to c.tertiary, c.onTertiaryContainer to c.tertiaryContainer, c.onErrorContainer to c.errorContainer)) {
                assertTrue(p.name, contrast(fg,bg) >= 4.5f)
            }
            val semantic = semanticColors(c, support)
            for (role in listOf(semantic.success, semantic.warning, semantic.info)) {
                assertTrue(p.name, contrast(role.foreground,c.surface) >= 4.5f)
                assertTrue(p.name, contrast(role.onContainer,role.container) >= 4.5f)
            }
        }
    }
}
