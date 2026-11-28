package skill.template
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.IOException

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = ThemePreferences(application)
    private val retry = MutableStateFlow(0)
    private val _storageError = MutableStateFlow(false)
    val storageError = _storageError.asStateFlow()
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val settings: StateFlow<ThemeSettings?> = retry.flatMapLatest {
        preferences.settings.onEach { _storageError.value = false }
            .catch { if(it is IOException) { _storageError.value = true; emit(ThemeSettings()) } else throw it }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun update(transform: (ThemeSettings) -> ThemeSettings) {
        viewModelScope.launch {
            try { preferences.update(transform); _storageError.value = false }
            catch(e: IOException) { _storageError.value = true }
        }
    }
    fun reset() = update { ThemeSettings() }
    fun retryStorage() { retry.update { it + 1 } }
}
