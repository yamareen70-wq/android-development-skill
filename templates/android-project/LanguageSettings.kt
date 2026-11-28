package skill.template

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role

@Composable
fun LanguageSettings(selected: LanguageMode, onSelect: (LanguageMode) -> Unit, error: Boolean = false) {
    Text(stringResource(R.string.app_language), style = MaterialTheme.typography.titleMedium)
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.selectableGroup()) {
            LanguageMode.entries.forEach { mode ->
                val label = stringResource(when (mode) {
                    LanguageMode.SYSTEM -> R.string.language_automatic
                    LanguageMode.ARABIC -> R.string.language_arabic
                    LanguageMode.ENGLISH -> R.string.language_english
                })
                ListItem(
                    headlineContent = { Text(label) },
                    modifier = Modifier.selectable(selected = mode == selected, onClick = { onSelect(mode) }, role = Role.RadioButton),
                    trailingContent = { RadioButton(selected = mode == selected, onClick = null) }
                )
            }
        }
    }
    if (error) Text(stringResource(R.string.language_save_error), color = MaterialTheme.colorScheme.error)
}
