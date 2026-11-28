package skill.template.design

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

// Generic layouts; callers own localized strings, navigation and domain state.
@Composable fun AppScreen(title: String, bottomBar: @Composable () -> Unit = {}, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(topBar = { AppTopBar(title) }, bottomBar = bottomBar) { insets ->
        Column(Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()).padding(UiTokens.medium), verticalArrangement = Arrangement.spacedBy(UiTokens.medium), content = content)
    }
}
@Composable fun AppFormScreen(title: String, submitLabel: String, onSubmit: () -> Unit, enabled: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    AppScreen(title) {
        content()
        AppButton(submitLabel, onSubmit, modifier = Modifier.fillMaxWidth(), enabled = enabled)
    }
}
@Composable fun AppAppearanceScreen(title: String, modes: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    AppScreen(title) {
        AppCard { modes.forEachIndexed { i, label -> AppListItem(label, onClick = { onSelect(i) }, trailing = { AppRadio(i == selected, { onSelect(i) }) }) } }
    }
}
