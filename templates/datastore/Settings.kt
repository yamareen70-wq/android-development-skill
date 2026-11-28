package skill.template
import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
private val Context.settings by preferencesDataStore(name = "settings") // technical-literal: storage-key
class Settings(context: Context) {
    private val store = context.applicationContext.settings
    private val dark = booleanPreferencesKey("dark_mode") // technical-literal: storage-key
    val darkMode = store.data.map { it[dark] }
    suspend fun setDarkMode(value: Boolean?) {
        store.edit { if (value == null) it.remove(dark) else it[dark] = value }
    }
}
