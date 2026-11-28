package skill.template
import org.junit.Assert.assertEquals
import org.junit.Test

class LanguageModeTest {
    @Test fun automatic() {
        assertEquals(LanguageMode.SYSTEM, LanguageMode.fromTag(null))
        assertEquals(LanguageMode.SYSTEM, LanguageMode.fromTag(""))
        assertEquals(LanguageMode.SYSTEM, LanguageMode.fromTag("fr"))
    }
    @Test fun supportedLocales() {
        assertEquals(LanguageMode.ARABIC, LanguageMode.fromTag("ar-JO"))
        assertEquals(LanguageMode.ENGLISH, LanguageMode.fromTag("en-US"))
    }
}
