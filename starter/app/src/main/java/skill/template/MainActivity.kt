package skill.template

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.compose.*

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.localizedContext(newBase))
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition { vm.settings.value == null }
        AppLanguage.migrateLegacySelection(this)
        enableEdgeToEdge()
        setContent {
            var languageError by remember { mutableStateOf(false) }
            var language by remember { mutableStateOf(AppLanguage.current(this)) }
            DisposableEffect(Unit) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) language = AppLanguage.current(this@MainActivity)
                }
                lifecycle.addObserver(observer)
                onDispose { lifecycle.removeObserver(observer) }
            }
            val settings by vm.settings.collectAsStateWithLifecycle()
            val error by vm.storageError.collectAsStateWithLifecycle()
            settings?.let { state ->
                SkillTheme(state) {
                    ApplyThemeSystemBars(MaterialTheme.colorScheme.surfaceContainer)
                    App(vm, state, error, language, languageError) { mode ->
                        languageError = !AppLanguage.select(this, mode)
                        if (!languageError) language = mode
                    }
                }
            }
        }
    }
}
@Composable private fun App(vm: AppViewModel, settings: ThemeSettings, error: Boolean, language: LanguageMode, languageError: Boolean, onLanguage: (LanguageMode) -> Unit) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    Scaffold(bottomBar = {
        NavigationBar {
            listOf(Triple(Routes.HOME, R.string.home, R.drawable.ic_home), Triple(Routes.SETTINGS, R.string.settings, R.drawable.ic_settings)).forEach { (route, label, icon) ->
                NavigationBarItem(selected = entry?.destination?.route == route,
                    onClick = { nav.navigate(route) { popUpTo(Routes.HOME) { saveState = true }; launchSingleTop = true; restoreState = true } },
                    icon = { Icon(painterResource(icon), contentDescription = null) }, label = { Text(stringResource(label)) })
            }
        }
    }) { padding ->
        NavHost(nav, Routes.HOME, Modifier.padding(padding)) {
            composable(Routes.HOME) {
                Column(Modifier.fillMaxSize().padding(Spacing.medium), verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge)
                    Text(stringResource(R.string.welcome))
                }
            }
            composable(Routes.SETTINGS) { AppearanceScreen(settings, vm::update, vm::reset, error, vm::retryStorage, language, languageError, onLanguage) }
        }
    }
}
