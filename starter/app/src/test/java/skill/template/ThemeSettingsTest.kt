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
    @Test fun availablePalettesFollowEffectiveTheme() {
        for (systemDark in listOf(false, true)) {
            for (mode in ThemeMode.entries) {
                val settings = ThemeSettings(mode = mode)
                val expectedDark = when (mode) {
                    ThemeMode.SYSTEM -> systemDark
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }
                val available = settings.availablePalettes(systemDark)
                assertEquals(AppPalette.entries.filter { it.dark == expectedDark }, available)
                assertTrue(available.contains(settings.palette(systemDark)))
                assertTrue(available.isNotEmpty())
            }
        }
    }

    @Test fun paletteSelectionsAreIndependentAcrossThemeChanges() {
        val selected = ThemeSettings().withPalette(AppPalette.LEAF).withPalette(AppPalette.PURE_BLACK)
        assertEquals(AppPalette.LEAF, selected.lightPalette)
        assertEquals(AppPalette.PURE_BLACK, selected.darkPalette)
        assertEquals(AppPalette.LEAF, selected.palette(false))
        assertEquals(AppPalette.PURE_BLACK, selected.palette(true))
        assertEquals(AppPalette.LEAF, selected.copy(mode = ThemeMode.LIGHT).palette(true))
        assertEquals(AppPalette.PURE_BLACK, selected.copy(mode = ThemeMode.DARK).palette(false))
        assertEquals(AppPalette.LEAF, selected.withPalette(AppPalette.FOREST_NIGHT).lightPalette)
        assertEquals(AppPalette.PURE_BLACK, selected.withPalette(AppPalette.OCEAN_BLUE).darkPalette)
    }

    @Test fun invalidValuesAreNormalized() {
        val s = ThemeSettings(lightPalette = AppPalette.PURE_BLACK, darkPalette = AppPalette.SKY, fontPercent = 999).normalized()
        assertEquals(AppPalette.SKY, s.lightPalette)
        assertEquals(AppPalette.SLATE_ROSE, s.darkPalette)
        assertEquals(130, s.fontPercent)
    }
    @Test fun fixedAppearanceDefaultsAndLegacyValues() {
        val defaults = ThemeSettings()
        val legacy = defaults.copy(font=AppFont.MONOSPACE,corners=CornerStyle.LARGE,density=InterfaceDensity.COMFORTABLE,expressiveMotion=false,fontPercent=115).normalized()
        assertEquals(AppFont.SERIF, defaults.font)
        assertEquals(CornerStyle.SMALL, defaults.corners)
        assertEquals(InterfaceDensity.NORMAL, defaults.density)
        assertEquals(AppFont.SERIF, legacy.font)
        assertEquals(CornerStyle.SMALL, legacy.corners)
        assertEquals(InterfaceDensity.NORMAL, legacy.density)
        assertTrue(legacy.expressiveMotion)
        assertEquals(115, legacy.fontPercent)
    }
    @Test fun semanticAndColorRoles() {
        for (p in AppPalette.entries) {
            val resolved = PaletteResourceFixture.palette(p)
            val support = PaletteResourceFixture.support
            val c = resolved.colorScheme(support)
            assertEquals(resolved.background, c.surface)
            assertEquals(resolved.accent, c.primaryContainer)
            assertTrue(p.name, contrast(bestInk(support,resolved.accent),resolved.accent) >= 4.5f)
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
