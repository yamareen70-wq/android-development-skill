package skill.template
import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

// Optional domain preferences only. Appearance and language use the starter's own controllers.
// Never duplicate theme, locale, or appearance keys here.
private val Context.domainPreferences by preferencesDataStore(name = "domain_preferences") // technical-literal: storage-key
class DomainSettings(context: Context) {
    private val store = context.applicationContext.domainPreferences
    private val onboardingComplete = booleanPreferencesKey("onboarding_complete") // technical-literal: storage-key
    val completedOnboarding = store.data.map { it[onboardingComplete] ?: false }
    suspend fun setOnboardingComplete(value: Boolean) {
        store.edit { it[onboardingComplete] = value }
    }
}
