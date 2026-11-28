package skill.template
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
data class CalculatorState(val input:String="",val result:String="",val error:Boolean=false,val busy:Boolean=false)
@HiltViewModel class CalculatorViewModel @Inject constructor(private val dao:HistoryDao,private val settings:Settings):ViewModel() {
    private val _state=MutableStateFlow(CalculatorState())
    val state=_state.asStateFlow()
    val history=dao.observe()
    val darkMode=settings.darkMode
    fun input(value:String) { if(!_state.value.busy) _state.value=CalculatorState(input=value.take(512)) }
    fun calculate() {
        if(_state.value.busy) return
        val input=_state.value.input
        _state.update { it.copy(busy=true,error=false) }
        viewModelScope.launch {
            try {
                val result=withContext(Dispatchers.Default) { MathEngine.evaluate(input).stripTrailingZeros().toEngineeringString() }
                dao.insert(History(expression=input,result=result))
                _state.value=CalculatorState(input,result)
            } catch(e:CancellationException) { throw e }
            catch(e:Exception) { _state.value=CalculatorState(input,error=true) }
        }
    }
    fun setDark(value:Boolean?) { viewModelScope.launch { settings.setDarkMode(value) } }
}
