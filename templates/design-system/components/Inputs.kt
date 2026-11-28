package skill.template.design

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

@Composable fun AppField(value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier.fillMaxWidth(),
    filled: Boolean = false, keyboard: KeyboardType = KeyboardType.Text, secret: Boolean = false,
    singleLine: Boolean = true, error: String? = null, enabled: Boolean = true,
    trailing: @Composable (() -> Unit)? = null) {
    val options = KeyboardOptions(keyboardType = if(secret) KeyboardType.Password else keyboard)
    val transform = if(secret) PasswordVisualTransformation() else VisualTransformation.None
    val supporting: @Composable (() -> Unit)? = if (error != null) {{ Text(error) }} else null
    if(filled) TextField(value, onChange, modifier, enabled = enabled, label = { Text(label) },
        trailingIcon = trailing, supportingText = supporting, isError = error != null,
        keyboardOptions = options, visualTransformation = transform, singleLine = singleLine, shape = UiTokens.field)
    else OutlinedTextField(value, onChange, modifier, enabled = enabled, label = { Text(label) },
        trailingIcon = trailing, supportingText = supporting, isError = error != null,
        keyboardOptions = options, visualTransformation = transform, singleLine = singleLine, shape = UiTokens.field)
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun AppSearch(value: String, onChange: (String) -> Unit, label: String,
    expanded: Boolean, onExpandedChange: (Boolean) -> Unit, onSearch: (String) -> Unit,
    trailing: @Composable (() -> Unit)? = null, results: @Composable ColumnScope.() -> Unit = {}) {
    DockedSearchBar(
        inputField = {
            SearchBarDefaults.InputField(
                query = value, onQueryChange = onChange, onSearch = onSearch,
                expanded = expanded, onExpandedChange = onExpandedChange,
                placeholder = { Text(label) }, trailingIcon = trailing
            )
        },
        expanded = expanded, onExpandedChange = onExpandedChange,
        content = results
    )
}
@Composable fun AppSwitch(checked: Boolean, onChange: (Boolean) -> Unit, enabled: Boolean = true) { Switch(checked, onChange, enabled = enabled) }
@Composable fun AppCheckbox(checked: Boolean, onChange: (Boolean) -> Unit, enabled: Boolean = true) { Checkbox(checked, onChange, enabled = enabled) }
@Composable fun AppTriState(state: ToggleableState, onClick: () -> Unit) { TriStateCheckbox(state, onClick) }
@Composable fun AppRadio(selected: Boolean, onClick: () -> Unit) { RadioButton(selected, onClick) }
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun AppSlider(value: Float, onChange: (Float) -> Unit, range: ClosedFloatingPointRange<Float> = 0f..1f) { Slider(value, onChange, valueRange = range) }
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun AppRangeSlider(value: ClosedFloatingPointRange<Float>, onChange: (ClosedFloatingPointRange<Float>) -> Unit, range: ClosedFloatingPointRange<Float> = 0f..1f) { RangeSlider(value, onChange, valueRange = range) }
@Composable fun AppFilterChip(label: String, selected: Boolean, onClick: () -> Unit) { FilterChip(selected, onClick, label = { Text(label) }) }
@Composable fun AppAssistChip(label: String, onClick: () -> Unit) { AssistChip(onClick, label = { Text(label) }) }
@Composable fun AppSuggestionChip(label: String, onClick: () -> Unit) { SuggestionChip(onClick, label = { Text(label) }) }
@Composable fun AppInputChip(label: String, selected: Boolean, onClick: () -> Unit, trailing: @Composable (() -> Unit)? = null) { InputChip(selected, onClick, label = { Text(label) }, trailingIcon = trailing) }
