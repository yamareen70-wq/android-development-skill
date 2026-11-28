package skill.template

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceScreen(settings: ThemeSettings, update: ((ThemeSettings) -> ThemeSettings) -> Unit, reset: () -> Unit, error: Boolean = false, retry: () -> Unit = {}, language: LanguageMode, languageError: Boolean, onLanguage: (LanguageMode) -> Unit) {
    var resetDialog by remember { mutableStateOf(false) }
    val systemDark = isSystemInDarkTheme()
    val activeDark = settings.isDark(systemDark)
    val activePalette = settings.palette(systemDark)
    val activePalettes = settings.availablePalettes(systemDark)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Spacing.medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.medium)) {
        LanguageSettings(language, onLanguage, languageError)
        Text(stringResource(R.string.appearance), style = MaterialTheme.typography.headlineMedium)
        if(error) ElevatedCard {
            Column(Modifier.padding(Spacing.medium)) {
                Text(stringResource(R.string.storage_error), color = MaterialTheme.colorScheme.error)
                TextButton(onClick = retry) { Text(stringResource(R.string.retry)) }
            }
        }
        Text(stringResource(R.string.theme_mode), style = MaterialTheme.typography.titleMedium)
        ConnectedChoiceGroup(
            choices = listOf(
                ThemeMode.SYSTEM to stringResource(R.string.system_theme),
                ThemeMode.LIGHT to stringResource(R.string.light_theme),
                ThemeMode.DARK to stringResource(R.string.dark_theme)
            ),
            selected = settings.mode,
            onSelect = { choice -> update { it.copy(mode = choice) } }
        )
        PaletteSection(
            title = stringResource(if (activeDark) R.string.dark_palette else R.string.light_palette),
            palettes = activePalettes,
            selected = activePalette
        ) { choice -> update { it.withPalette(choice) } }
        ChoiceSection(stringResource(R.string.font_family), listOf(AppFont.SYSTEM to stringResource(R.string.font_system), AppFont.SANS to stringResource(R.string.font_sans), AppFont.SERIF to stringResource(R.string.font_serif), AppFont.MONOSPACE to stringResource(R.string.font_mono)), settings.font) { choice -> update { it.copy(font = choice) } }
        ElevatedCard {
            var size by remember(settings.fontPercent) { mutableFloatStateOf(settings.fontPercent.toFloat()) }
            Column(Modifier.padding(Spacing.medium)) {
                Text(stringResource(R.string.font_size_value, size.roundToInt()), style = MaterialTheme.typography.titleMedium)
                Slider(value = size, onValueChange = { size = it }, valueRange = 85f..130f, steps = 8,
                    onValueChangeFinished = { update { it.copy(fontPercent = size.roundToInt()) } })
            }
        }
        ChoiceSection(stringResource(R.string.corners), listOf(CornerStyle.SMALL to stringResource(R.string.small), CornerStyle.MEDIUM to stringResource(R.string.medium), CornerStyle.LARGE to stringResource(R.string.large)), settings.corners) { choice -> update { it.copy(corners = choice) } }
        ChoiceSection(stringResource(R.string.density), listOf(InterfaceDensity.COMPACT to stringResource(R.string.compact), InterfaceDensity.NORMAL to stringResource(R.string.normal), InterfaceDensity.COMFORTABLE to stringResource(R.string.comfortable)), settings.density) { choice -> update { it.copy(density = choice) } }
        ListItem(headlineContent = { Text(stringResource(R.string.expressive_motion)) }, supportingContent = { Text(stringResource(R.string.motion_description)) },
            trailingContent = { Switch(checked = settings.expressiveMotion, onCheckedChange = { value -> update { it.copy(expressiveMotion = value) } }) })
        Text(stringResource(R.string.preview), style = MaterialTheme.typography.titleLarge)
        ThemePreview(settings.copy(mode = if (activeDark) ThemeMode.DARK else ThemeMode.LIGHT))
        OutlinedButton(onClick = { resetDialog = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.reset_appearance)) }
    }
    if(resetDialog) AlertDialog(onDismissRequest = { resetDialog = false },
        title = { Text(stringResource(R.string.reset_appearance)) },
        text = { Text(stringResource(R.string.reset_message)) },
        confirmButton = { TextButton(onClick = { reset(); resetDialog = false }) { Text(stringResource(R.string.reset_appearance)) } },
        dismissButton = { TextButton(onClick = { resetDialog = false }) { Text(stringResource(R.string.cancel)) } })
}

@Composable private fun <T> ChoiceSection(title: String, choices: List<Pair<T,String>>, selected: T, onSelect: (T) -> Unit) {
    Text(title, style = MaterialTheme.typography.titleMedium)
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.selectableGroup()) {
            choices.forEach { (value, label) ->
                ListItem(headlineContent = { Text(label) }, modifier = Modifier.selectable(value == selected, onClick = { onSelect(value) }, role = Role.RadioButton),
                    trailingContent = { RadioButton(value == selected, onClick = null) })
            }
        }
    }
}
@Composable private fun PaletteSection(title: String, palettes: List<AppPalette>, selected: AppPalette, onSelect: (AppPalette) -> Unit) {
    Text(title, style = MaterialTheme.typography.titleMedium)
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.selectableGroup()) {
            palettes.forEach { palette ->
                val name = paletteLabel(palette)
                val colors = paletteColors(palette)
                val support = paletteSupport()
                ListItem(headlineContent = { Text(name) }, leadingContent = {
                    Surface(shape = MaterialTheme.shapes.medium, color = colors.background, contentColor = bestInk(support, colors.background)) {
                        Surface(Modifier.padding(8.dp).size(22.dp), shape = MaterialTheme.shapes.small, color = colors.accent) {}
                    }
                }, modifier = Modifier.selectable(palette == selected, onClick = { onSelect(palette) }, role = Role.RadioButton),
                    trailingContent = { RadioButton(palette == selected, onClick = null) })
            }
        }
    }
}
@Composable private fun paletteLabel(p: AppPalette): String = stringResource(when(p) {
    AppPalette.SKY -> R.string.palette_sky
    AppPalette.SLATE_ROSE -> R.string.palette_slate_rose
    AppPalette.BERRY_NIGHT -> R.string.palette_berry_night
    AppPalette.NEON_VIOLET -> R.string.palette_neon_violet
    AppPalette.PURE_BLACK -> R.string.palette_pure_black
    AppPalette.OCEAN_BLUE -> R.string.palette_ocean_blue
    AppPalette.LEAF -> R.string.palette_leaf
    AppPalette.CHARCOAL_BLUE -> R.string.palette_charcoal_blue
    AppPalette.AMBER_NAVY -> R.string.palette_amber_navy
    AppPalette.BERRY_DAY -> R.string.palette_berry_day
    AppPalette.JADE_NIGHT -> R.string.palette_jade_night
    AppPalette.FOREST_NIGHT -> R.string.palette_forest_night
})
@Composable fun ThemePreview(settings: ThemeSettings) {
    SkillTheme(settings) {
        val c = MaterialTheme.colorScheme
        Surface(color = c.surface, contentColor = c.onSurface, shape = MaterialTheme.shapes.large, border = androidx.compose.foundation.BorderStroke(1.dp, c.outlineVariant)) {
            Column(Modifier.fillMaxWidth().padding(Spacing.medium), verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
                Text(stringResource(if(settings.mode == ThemeMode.DARK) R.string.dark_theme else R.string.light_theme), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.preview_text))
                // Preview control performs no domain action; show it as a disabled sample.
                Button(onClick = {}, enabled = false) { Text(stringResource(R.string.preview_button)) }
                ListItem(headlineContent = { Text(stringResource(R.string.preview_item)) }, supportingContent = { Text(stringResource(R.string.preview_text)) })
            }
        }
    }
}
