package skill.template

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

@Composable
fun LanguageSettings(selected: LanguageMode, onSelect: (LanguageMode) -> Unit, error: Boolean = false) {
    Text(stringResource(R.string.app_language), style = MaterialTheme.typography.titleMedium)
    val choices = LanguageMode.entries.map { mode ->
        mode to stringResource(when (mode) {
            LanguageMode.SYSTEM -> R.string.language_automatic
            LanguageMode.ARABIC -> R.string.language_arabic
            LanguageMode.ENGLISH -> R.string.language_english
        })
    }
    ConnectedChoiceGroup(choices = choices, selected = selected, onSelect = onSelect)
    if (error) Text(stringResource(R.string.language_save_error), color = MaterialTheme.colorScheme.error)
}
