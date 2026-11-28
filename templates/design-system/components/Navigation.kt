package skill.template.design

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector

data class AppDestination(val label: String, val icon: ImageVector)
enum class AppBarKind { SMALL, CENTER, MEDIUM, LARGE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun AppTopBar(title: String, kind: AppBarKind = AppBarKind.SMALL, navigation: @Composable () -> Unit = {}, actions: @Composable RowScope.() -> Unit = {}) {
    val text: @Composable () -> Unit = { Text(title) }
    when(kind) {
        AppBarKind.SMALL -> TopAppBar(title = text, navigationIcon = navigation, actions = actions)
        AppBarKind.CENTER -> CenterAlignedTopAppBar(title = text, navigationIcon = navigation, actions = actions)
        AppBarKind.MEDIUM -> MediumTopAppBar(title = text, navigationIcon = navigation, actions = actions)
        AppBarKind.LARGE -> LargeTopAppBar(title = text, navigationIcon = navigation, actions = actions)
    }
}
@Composable fun AppNavigation(items: List<AppDestination>, selected: Int, onSelect: (Int) -> Unit, rail: Boolean = false) {
    if(rail) NavigationRail { items.forEachIndexed { i, item -> NavigationRailItem(selected == i, { onSelect(i) }, icon = { Icon(item.icon, null) }, label = { Text(item.label) }) } }
    else NavigationBar { items.forEachIndexed { i, item -> NavigationBarItem(selected == i, { onSelect(i) }, icon = { Icon(item.icon, null) }, label = { Text(item.label) }) } }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun AppTabs(labels: List<String>, selected: Int, onSelect: (Int) -> Unit, secondary: Boolean = false) {
    if (labels.isEmpty()) return
    val index = selected.coerceIn(labels.indices)
    val tabs: @Composable () -> Unit = { labels.forEachIndexed { i, label -> Tab(index == i, { onSelect(i) }, text = { Text(label) }) } }
    if(secondary) SecondaryTabRow(index, tabs = tabs) else PrimaryTabRow(index, tabs = tabs)
}
@Composable fun AppAdaptiveNavigation(items: List<AppDestination>, selected: Int, onSelect: (Int) -> Unit, content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        if(maxWidth >= 600.dp) Row { AppNavigation(items, selected, onSelect, true); Box(Modifier.weight(1f)) { content() } }
        else Scaffold(bottomBar = { AppNavigation(items, selected, onSelect) }) { padding -> Box(Modifier.padding(padding)) { content() } }
    }
}
