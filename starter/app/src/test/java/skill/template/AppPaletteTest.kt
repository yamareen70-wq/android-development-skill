package skill.template

import org.junit.Assert.*
import org.junit.Test

class AppPaletteTest {
    private val fixture = PaletteResourceFixture
    @Test fun defaultSourceColors() {
        for (p in listOf(AppPalette.SKY, AppPalette.SLATE_ROSE)) {
            val scheme = fixture.palette(p).colorScheme(fixture.support)
            assertEquals(fixture.read(p.backgroundId), scheme.background)
            assertEquals(fixture.read(p.accentId), scheme.primaryContainer)
        }
    }
    @Test fun paletteContrast() {
        for (palette in AppPalette.entries) {
            val s = fixture.palette(palette).colorScheme(fixture.support)
            assertTrue(palette.name, contrast(s.onSurface, s.surface) >= 4.5f)
            assertTrue(palette.name, contrast(s.primary, s.surface) >= 4.5f)
            assertTrue(palette.name, contrast(s.onPrimary, s.primary) >= 4.5f)
            assertTrue(palette.name, contrast(s.onPrimaryContainer, s.primaryContainer) >= 4.5f)
            assertEquals(fixture.read(palette.accentId), s.primaryFixed)
        }
    }
}
