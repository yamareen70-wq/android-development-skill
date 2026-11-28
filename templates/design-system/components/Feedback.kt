package skill.template.design

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign

@Composable fun AppProgress(value: Float? = null, circular: Boolean = false) {
    if(circular) { if(value == null) CircularProgressIndicator() else CircularProgressIndicator(progress = { value.coerceIn(0f,1f) }) }
    else { if(value == null) LinearProgressIndicator(Modifier.fillMaxWidth()) else LinearProgressIndicator(progress = { value.coerceIn(0f,1f) }, modifier = Modifier.fillMaxWidth()) }
}
@Composable fun AppState(title: String, description: String, icon: ImageVector? = null, action: String? = null, onAction: (() -> Unit)? = null) {
    Column(Modifier.fillMaxWidth().padding(UiTokens.large), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(UiTokens.small)) {
        if(icon != null) Surface(shape = UiTokens.field, color = MaterialTheme.colorScheme.secondaryContainer) { Icon(icon, null, Modifier.padding(UiTokens.medium).size(32.dp)) }
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        if(action != null && onAction != null) AppButton(action, onAction, kind = ButtonKind.TONAL)
    }
}
@Composable fun AppSkeleton() {
    val c = MaterialTheme.colorScheme.surfaceContainerHighest
    Row(horizontalArrangement = Arrangement.spacedBy(UiTokens.small)) {
        Box(Modifier.size(48.dp).background(c, UiTokens.field))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(UiTokens.small)) {
            Box(Modifier.fillMaxWidth(.9f).height(12.dp).background(c, UiTokens.button))
            Box(Modifier.fillMaxWidth(.6f).height(12.dp).background(c, UiTokens.button))
        }
    }
}
@Composable fun AppBanner(message: String, icon: ImageVector? = null) {
    Surface(shape = UiTokens.field, color = MaterialTheme.colorScheme.secondaryContainer) {
        Row(Modifier.fillMaxWidth().padding(UiTokens.compact), horizontalArrangement = Arrangement.spacedBy(UiTokens.small), verticalAlignment = Alignment.CenterVertically) {
            if(icon != null) Icon(icon, null)
            Text(message)
        }
    }
}
@Composable fun AppConfirm(title: String, message: String, confirm: String, cancel: String, onConfirm: () -> Unit, onDismiss: () -> Unit, destructive: Boolean = false) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = { Text(message) }, shape = UiTokens.dialog,
        confirmButton = { AppButton(confirm, onConfirm, kind = if(destructive) ButtonKind.DESTRUCTIVE else ButtonKind.FILLED) },
        dismissButton = { AppButton(cancel, onDismiss, kind = ButtonKind.TEXT) })
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun AppSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) { ModalBottomSheet(onDismissRequest = onDismiss, content = content) }
@Composable fun AppMenu(expanded: Boolean, onDismiss: () -> Unit, labels: List<String>, onSelect: (Int) -> Unit) {
    DropdownMenu(expanded, onDismiss) { labels.forEachIndexed { i, label -> DropdownMenuItem(text = { Text(label) }, onClick = { onSelect(i); onDismiss() }) } }
}
