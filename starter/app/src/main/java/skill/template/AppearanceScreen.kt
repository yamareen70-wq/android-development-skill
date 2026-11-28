package skill.template

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceScreen(settings: ThemeSettings, update: ((ThemeSettings) -> ThemeSettings) -> Unit, reset: () -> Unit, error: Boolean = false, retry: () -> Unit = {}, language: LanguageMode, languageError: Boolean, onLanguage: (LanguageMode) -> Unit) {
    var resetDialog by remember { mutableStateOf(false) }
    val activePalette = LocalActivePalette.current
    val activeDark = activePalette.dark
    val activePalettes = AppPalette.entries.filter { it.dark == activeDark }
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
        ElevatedCard {
            var size by remember(settings.fontPercent) { mutableFloatStateOf(settings.fontPercent.toFloat()) }
            Column(Modifier.padding(Spacing.medium)) {
                Text(stringResource(R.string.font_size_value, size.roundToInt()), style = MaterialTheme.typography.titleMedium)
                Slider(value = size, onValueChange = { size = it }, valueRange = 85f..130f, steps = 8,
                    onValueChangeFinished = { update { it.copy(fontPercent = size.roundToInt()) } })
            }
        }
        OutlinedButton(onClick = { resetDialog = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.reset_appearance)) }
    }
    if(resetDialog) AlertDialog(onDismissRequest = { resetDialog = false },
        title = { Text(stringResource(R.string.reset_appearance)) },
        text = { Text(stringResource(R.string.reset_message)) },
        confirmButton = { TextButton(onClick = { reset(); resetDialog = false }) { Text(stringResource(R.string.reset_appearance)) } },
        dismissButton = { TextButton(onClick = { resetDialog = false }) { Text(stringResource(R.string.cancel)) } })
}

@Composable private fun PaletteSection(title: String, palettes: List<AppPalette>, selected: AppPalette, onSelect: (AppPalette) -> Unit) {
    Text(title, style = MaterialTheme.typography.titleMedium)
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
        palettes.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                row.forEach { palette ->
                    val colors = paletteColors(palette)
                    val ink = bestInk(paletteSupport(), colors.accent)
                    val chosen = palette == selected
                    Button(
                        onClick = { onSelect(palette) },
                        modifier = Modifier.weight(1f).heightIn(min = 56.dp).semantics { this.selected = chosen },
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = ink),
                        border = androidx.compose.foundation.BorderStroke(if(chosen) 3.dp else 1.dp, if(chosen) ink else MaterialTheme.colorScheme.outline),
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        Text(paletteLabel(palette), style = MaterialTheme.typography.labelLarge)
                        if(chosen) {
                            Spacer(Modifier.width(6.dp))
                            Icon(androidx.compose.ui.res.painterResource(R.drawable.ic_palette_check), contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                if(row.size == 1) Spacer(Modifier.weight(1f))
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
