package skill.template
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
@Composable
fun ActionPanel(title: String, actionLabel: String, enabled: Boolean, onAction: () -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(Spacing.medium), verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Button(onClick = onAction, enabled = enabled) { Text(actionLabel) }
        }
    }
}
