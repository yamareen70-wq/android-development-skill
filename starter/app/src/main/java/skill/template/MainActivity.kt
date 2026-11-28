package skill.template
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.*
import dagger.hilt.android.AndroidEntryPoint
@AndroidEntryPoint class MainActivity:ComponentActivity() {
    private val vm:CalculatorViewModel by viewModels()
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val dark by vm.darkMode.collectAsStateWithLifecycle(initialValue=null)
            SkillTheme(dark?:isSystemInDarkTheme()) { App(vm) }
        }
    }
}
@Composable private fun App(vm:CalculatorViewModel) {
    val nav=rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val tabs=listOf("calc" to R.string.calculator,"history" to R.string.history,"graph" to R.string.graph,"settings" to R.string.settings)
    Scaffold(bottomBar={ NavigationBar { tabs.forEach { (route,label) ->
        NavigationBarItem(selected=entry?.destination?.route==route,onClick={nav.navigate(route){popUpTo("calc"){saveState=true};launchSingleTop=true;restoreState=true}},icon={Text(stringResource(label).take(1))},label={Text(stringResource(label))})
    } } }) { padding ->
        NavHost(nav,"calc",Modifier.padding(padding)) {
            composable("calc") {
                val state by vm.state.collectAsStateWithLifecycle()
                Column(Modifier.fillMaxSize().padding(Spacing.medium),verticalArrangement=Arrangement.spacedBy(Spacing.medium)) {
                    Text(stringResource(R.string.calculator),style=MaterialTheme.typography.headlineLarge)
                    OutlinedTextField(state.input,vm::input,Modifier.fillMaxWidth(),label={Text(stringResource(R.string.expression))},enabled=!state.busy,singleLine=true)
                    Button(vm::calculate,enabled=!state.busy&&state.input.isNotBlank()) {Text(stringResource(R.string.calculate))}
                    if(state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                    if(state.error) Text(stringResource(R.string.error),color=MaterialTheme.colorScheme.error)
                    if(state.result.isNotEmpty()) ElevatedCard(Modifier.fillMaxWidth()){Text(state.result,Modifier.padding(Spacing.medium),style=MaterialTheme.typography.headlineMedium)}
                }
            }
            composable("history") {
                val rows by vm.history.collectAsStateWithLifecycle(initialValue=emptyList())
                LazyColumn(Modifier.fillMaxSize().padding(Spacing.medium),verticalArrangement=Arrangement.spacedBy(Spacing.small)) {
                    items(rows,key={it.id}) { row -> ElevatedCard(Modifier.fillMaxWidth()){Column(Modifier.padding(Spacing.medium)){Text(row.expression);Text(row.result)}} }
                }
            }
            composable("graph") { Column(Modifier.fillMaxSize().padding(Spacing.medium)){Text(stringResource(R.string.plot));InteractivePlot(stringResource(R.string.plot),Modifier.fillMaxWidth().weight(1f))} }
            composable("settings") { Column(Modifier.padding(Spacing.medium),verticalArrangement=Arrangement.spacedBy(Spacing.small)) {
                val dark by vm.darkMode.collectAsStateWithLifecycle(initialValue=null)
                listOf(null to R.string.system_theme,false to R.string.light_theme,true to R.string.dark_theme).forEach { (value,label) ->
                    Row { RadioButton(selected=dark==value,onClick={vm.setDark(value)});Text(stringResource(label),Modifier.padding(top=12.dp)) }
                }
            } }
        }
    }
}
