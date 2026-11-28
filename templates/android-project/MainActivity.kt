package skill.template
import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.localizedContext(newBase))
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLanguage.migrateLegacySelection(this)
        enableEdgeToEdge()
        setContent {
            var selected by remember { mutableStateOf(AppLanguage.current(this)) }
            var error by remember { mutableStateOf(false) }
            DisposableEffect(Unit) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) selected = AppLanguage.current(this@MainActivity)
                }
                lifecycle.addObserver(observer)
                onDispose { lifecycle.removeObserver(observer) }
            }
            SkillTheme {
                Scaffold { padding ->
                    Column(Modifier.fillMaxSize().padding(padding).padding(Spacing.medium),
                        verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
                        Text(stringResource(R.string.app_name))
                        LanguageSettings(selected, { mode ->
                            error = !AppLanguage.select(this@MainActivity, mode)
                            if (!error) selected = mode
                        }, error)
                    }
                }
            }
        }
    }
}
