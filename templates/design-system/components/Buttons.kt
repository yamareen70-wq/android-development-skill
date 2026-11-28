package skill.template.design

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector

enum class ButtonKind { FILLED, OUTLINED, TONAL, ELEVATED, TEXT, DESTRUCTIVE }

@Composable fun AppButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.FILLED, enabled: Boolean = true, loading: Boolean = false,
    icon: ImageVector? = null) {
    val c = MaterialTheme.colorScheme
    val m = modifier.heightIn(min = UiTokens.touch)
    val active = enabled && !loading
    val body: @Composable RowScope.() -> Unit = {
        if (loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = LocalContentColor.current)
        else if (icon != null) Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        if (loading || icon != null) Spacer(Modifier.width(UiTokens.small))
        Text(label)
    }
    when (kind) {
        ButtonKind.FILLED, ButtonKind.DESTRUCTIVE -> Button(onClick, m, enabled = active, shape = UiTokens.button,
            colors = ButtonDefaults.buttonColors(containerColor = if(kind == ButtonKind.DESTRUCTIVE) c.error else c.primaryContainer,
                contentColor = if(kind == ButtonKind.DESTRUCTIVE) c.onError else c.onPrimaryContainer), content = body)
        ButtonKind.OUTLINED -> OutlinedButton(onClick, m, enabled = active, shape = UiTokens.button, content = body)
        ButtonKind.TONAL -> FilledTonalButton(onClick, m, enabled = active, shape = UiTokens.button, content = body)
        ButtonKind.ELEVATED -> ElevatedButton(onClick, m, enabled = active, shape = UiTokens.button, content = body)
        ButtonKind.TEXT -> TextButton(onClick, m, enabled = active, shape = UiTokens.button, content = body)
    }
}
@Composable fun AppIconButton(icon: ImageVector, description: String, onClick: () -> Unit, enabled: Boolean = true) {
    FilledTonalIconButton(onClick, modifier = Modifier.size(UiTokens.touch), enabled = enabled) { Icon(icon, description) }
}
@Composable fun AppToggleIcon(icon: ImageVector, description: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    FilledTonalIconToggleButton(checked, onChecked, modifier = Modifier.size(UiTokens.touch)) { Icon(icon, description) }
}
@Composable fun AppFab(icon: ImageVector, description: String, onClick: () -> Unit, label: String? = null) {
    val c = MaterialTheme.colorScheme
    if(label == null) FloatingActionButton(onClick = onClick, containerColor = c.primaryContainer, contentColor = c.onPrimaryContainer) { Icon(icon, description) }
    else ExtendedFloatingActionButton(onClick = onClick, text = { Text(label) }, icon = { Icon(icon, null) }, containerColor = c.primaryContainer, contentColor = c.onPrimaryContainer)
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun AppButtonGroup(labels: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    if (labels.isEmpty()) return
    SingleChoiceSegmentedButtonRow(modifier) {
        labels.forEachIndexed { index, label ->
            SegmentedButton(selected = selected == index, onClick = { onSelect(index) }, shape = SegmentedButtonDefaults.itemShape(index, labels.size)) { Text(label) }
        }
    }
}
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable fun AppSplitButton(label: String, menuLabel: String, menuIcon: ImageVector, onClick: () -> Unit, onMenu: () -> Unit) {
    SplitButtonLayout(
        leadingButton = { SplitButtonDefaults.LeadingButton(onClick = onClick) { Text(label) } },
        trailingButton = { SplitButtonDefaults.TrailingButton(onClick = onMenu) { Icon(menuIcon, contentDescription = menuLabel) } }
    )
}
