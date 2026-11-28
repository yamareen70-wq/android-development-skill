package skill.template

import android.content.Context
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appearanceStore by preferencesDataStore(
    name = "appearance_settings", // technical-literal: storage-key
    produceMigrations = { context -> listOf(SharedPreferencesMigration(context, "appearance", setOf("theme_mode"))) } // technical-literal: storage-key
)

class ThemePreferences(context: Context) {
    private val store = context.applicationContext.appearanceStore
    val settings: Flow<ThemeSettings> = store.data.map(::decode)

    suspend fun update(transform: (ThemeSettings) -> ThemeSettings) {
        store.edit { p -> encode(p, transform(decode(p)).normalized()) }
    }
    private fun decode(p: Preferences) = ThemeSettings(
        mode = parse(p[mode], ThemeMode.SYSTEM),
        lightPalette = parse(p[light], AppPalette.SKY),
        darkPalette = parse(p[dark], AppPalette.SLATE_ROSE),
        font = parse(p[font], AppFont.SYSTEM),
        fontPercent = p[fontPercent] ?: 100,
        corners = parse(p[corners], CornerStyle.MEDIUM),
        density = parse(p[density], InterfaceDensity.NORMAL),
        expressiveMotion = p[motion] ?: true
    ).normalized()
    private fun encode(p: MutablePreferences, s: ThemeSettings) {
        p[mode] = s.mode.name
        p[light] = s.lightPalette.name
        p[dark] = s.darkPalette.name
        p[font] = s.font.name
        p[fontPercent] = s.fontPercent
        p[corners] = s.corners.name
        p[density] = s.density.name
        p[motion] = s.expressiveMotion
    }
    private inline fun <reified T : Enum<T>> parse(value: String?, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == value } ?: fallback
    private companion object {
        val mode = stringPreferencesKey("theme_mode") // technical-literal: storage-key
        val light = stringPreferencesKey("light_palette") // technical-literal: storage-key
        val dark = stringPreferencesKey("dark_palette") // technical-literal: storage-key
        val font = stringPreferencesKey("font") // technical-literal: storage-key
        val fontPercent = intPreferencesKey("font_percent") // technical-literal: storage-key
        val corners = stringPreferencesKey("corners") // technical-literal: storage-key
        val density = stringPreferencesKey("density") // technical-literal: storage-key
        val motion = booleanPreferencesKey("expressive_motion") // technical-literal: storage-key
    }
}
