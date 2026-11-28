package skill.template.design

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment

@Composable fun AppCard(modifier: Modifier = Modifier, outlined: Boolean = false, elevated: Boolean = false,
    selected: Boolean = false, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val c = MaterialTheme.colorScheme
    val body: @Composable ColumnScope.() -> Unit = { Column(Modifier.padding(UiTokens.medium), verticalArrangement = Arrangement.spacedBy(UiTokens.small), content = content) }
    val colors = CardDefaults.cardColors(containerColor = if(selected) c.secondaryContainer else c.surfaceContainerLow,
        contentColor = if(selected) c.onSecondaryContainer else c.onSurface)
    when {
        outlined -> {
            val border = BorderStroke(UiTokens.border, if(selected) c.primary else c.outlineVariant)
            if (onClick == null) OutlinedCard(modifier, shape = UiTokens.card, colors = colors, border = border, content = body)
            else OutlinedCard(onClick = onClick, modifier = modifier, shape = UiTokens.card, colors = colors, border = border, content = body)
        }
        elevated -> if (onClick == null) ElevatedCard(modifier, shape = UiTokens.card, colors = colors, content = body)
            else ElevatedCard(onClick = onClick, modifier = modifier, shape = UiTokens.card, colors = colors, content = body)
        else -> if (onClick == null) Card(modifier, shape = UiTokens.card, colors = colors, content = body)
            else Card(onClick = onClick, modifier = modifier, shape = UiTokens.card, colors = colors, content = body)
    }
}
@Composable fun AppListItem(title: String, modifier: Modifier = Modifier, description: String? = null, onClick: (() -> Unit)? = null,
    leading: @Composable (() -> Unit)? = null, trailing: @Composable (() -> Unit)? = null) {
    val m = if(onClick == null) modifier else modifier.clickable(onClick = onClick)
    val supporting: @Composable (() -> Unit)? = if (description != null) {{ Text(description) }} else null
    ListItem(headlineContent = { Text(title) }, modifier = m.heightIn(min = UiTokens.touch), supportingContent = supporting,
        leadingContent = leading, trailingContent = trailing, colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface))
}
@Composable fun AppSwitchItem(title: String, description: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    AppListItem(title, description = description, trailing = { AppSwitch(checked, onChange) })
}
@Composable fun AppExpandable(title: String, expanded: Boolean, onToggle: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    AppCard {
        AppButton(title, onToggle, kind = ButtonKind.TEXT)
        androidx.compose.animation.AnimatedVisibility(expanded) { Column(content = content) }
    }
}
@Composable fun AppDivider() { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant) }
