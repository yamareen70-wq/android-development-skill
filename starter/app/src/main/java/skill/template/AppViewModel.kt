package skill.template
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
enum class ThemeMode { SYSTEM, LIGHT, DARK }
class AppViewModel : ViewModel() {
    private val _theme = MutableStateFlow(ThemeMode.SYSTEM)
    val theme = _theme.asStateFlow()
    fun setTheme(value: ThemeMode) { _theme.value = value }
}
