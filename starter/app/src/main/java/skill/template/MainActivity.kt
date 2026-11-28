package skill.template
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.luminance
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.*
class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mode by vm.theme.collectAsStateWithLifecycle()
            SkillTheme(when(mode) { ThemeMode.SYSTEM -> isSystemInDarkTheme(); ThemeMode.LIGHT -> false; ThemeMode.DARK -> true }) {
                val lightBars = MaterialTheme.colorScheme.background.luminance() > 0.5f
                SideEffect {
                    WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = lightBars
                        isAppearanceLightNavigationBars = lightBars
                    }
                }
                App(vm, mode)
            }
        }
    }
}
@Composable private fun App(vm: AppViewModel, mode: ThemeMode) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    Scaffold(bottomBar = {
        NavigationBar {
            listOf("home" to R.string.home, "settings" to R.string.settings).forEach { (route, label) ->
                NavigationBarItem(selected = entry?.destination?.route == route,
                    onClick = { nav.navigate(route) { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } },
                    icon = { Text(if(route == "home") "⌂" else "⚙") }, label = { Text(stringResource(label)) })
            }
        }
    }) { padding ->
        NavHost(nav, "home", Modifier.padding(padding)) {
            composable("home") {
                Column(Modifier.fillMaxSize().padding(Spacing.medium), verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge)
                    Text(stringResource(R.string.welcome))
                }
            }
            composable("settings") {
                Column(Modifier.fillMaxSize().padding(Spacing.medium)) {
                    Text(stringResource(R.string.settings), style = MaterialTheme.typography.headlineMedium)
                    listOf(ThemeMode.SYSTEM to R.string.system_theme, ThemeMode.LIGHT to R.string.light_theme, ThemeMode.DARK to R.string.dark_theme).forEach { (value, label) ->
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            RadioButton(selected = mode == value, onClick = { vm.setTheme(value) })
                            Text(stringResource(label))
                        }
                    }
                }
            }
        }
    }
}
