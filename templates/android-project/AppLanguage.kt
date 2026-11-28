package skill.template

import androidx.activity.ComponentActivity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

/** A single locale source per OS version; no UI strings in this file. */
object AppLanguage {
    private const val STORE = "app_language" // technical-literal: storage-key
    private const val KEY = "language_tag" // technical-literal: storage-key
    private fun prefs(context: Context) =
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    fun current(context: Context): LanguageMode {
        if (Build.VERSION.SDK_INT >= 33) {
            val locales = requireNotNull(context.getSystemService(LocaleManager::class.java)).applicationLocales
            return if (locales.isEmpty) LanguageMode.SYSTEM else LanguageMode.fromTag(locales[0].language)
        }
        return LanguageMode.fromTag(prefs(context).getString(KEY, null))
    }

    /** Apply before Activity resources are inflated on API 24–32. */
    fun localizedContext(base: Context): Context {
        if (Build.VERSION.SDK_INT >= 33) return base
        val mode = current(base)
        if (mode == LanguageMode.SYSTEM) return base
        val config = Configuration(base.resources.configuration)
        config.setLocales(LocaleList(Locale.forLanguageTag(mode.tag)))
        return base.createConfigurationContext(config)
    }

    /** On API 33+ the platform persists the language and recreates the Activity. */
    fun select(activity: ComponentActivity, mode: LanguageMode): Boolean {
        if (mode == current(activity)) return true
        if (Build.VERSION.SDK_INT >= 33) {
            requireNotNull(activity.getSystemService(LocaleManager::class.java)).applicationLocales =
                if (mode == LanguageMode.SYSTEM) LocaleList.getEmptyLocaleList()
                else LocaleList.forLanguageTags(mode.tag)
            return true
        }
        // A small synchronous write is necessary before recreation so attachBaseContext
        // sees the new selection. Report storage failure instead of silently changing UI.
        val stored = prefs(activity).edit().putString(KEY, mode.tag).commit()
        if (stored) activity.recreate()
        return stored
    }

    /** Called before UI creation after an OS upgrade from API 24–32. */
    fun migrateLegacySelection(context: Context) {
        if (Build.VERSION.SDK_INT < 33) return
        val old = prefs(context)
        if (!old.contains(KEY)) return
        val manager = requireNotNull(context.getSystemService(LocaleManager::class.java))
        val mode = LanguageMode.fromTag(old.getString(KEY, null))
        if (manager.applicationLocales.isEmpty && mode != LanguageMode.SYSTEM) {
            manager.applicationLocales = LocaleList.forLanguageTags(mode.tag)
        }
        old.edit().remove(KEY).apply()
    }
}
