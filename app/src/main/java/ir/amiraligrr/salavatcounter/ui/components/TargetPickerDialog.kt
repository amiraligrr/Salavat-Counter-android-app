package ir.amiraligrr.salavatcounter.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.amiraligrr.salavatcounter.R
import ir.amiraligrr.salavatcounter.core.localizedNumber
import ir.amiraligrr.salavatcounter.core.parseLocalizedInt
import ir.amiraligrr.salavatcounter.ui.theme.LocalSalavatColors
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TargetPickerDialog(
    currentTarget: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val context = LocalContext.current
    val presets = listOf(33, 100, 500, 1000)
    var selectedPreset by rememberSaveable {
        mutableStateOf(currentTarget.takeIf { it in presets })
    }
    var customText by rememberSaveable {
        mutableStateOf(if (currentTarget in presets) "" else currentTarget.toString())
    }
    var customMode by rememberSaveable { mutableStateOf(currentTarget !in presets) }
    val parsedCustom = parseLocalizedInt(customText)
    val validCustom = parsedCustom != null && parsedCustom in 1..1_000_000
    val selectedValue = if (customMode) parsedCustom else selectedPreset
    val valid = selectedValue != null && selectedValue in 1..1_000_000
    val extras = LocalSalavatColors.current

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Flag, contentDescription = null, tint = extras.gold) },
        title = { Text(stringResource(R.string.target_title), style = MaterialTheme.typography.titleLarge, modifier = Modifier.fillMaxWidth()) },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.target_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    presets.forEach { preset ->
                        FilterChip(
                            selected = !customMode && selectedPreset == preset,
                            onClick = {
                                customMode = false
                                selectedPreset = preset
                            },
                            label = { Text(context.localizedNumber(preset)) },
                        )
                    }
                    FilterChip(
                        selected = customMode,
                        onClick = { customMode = true },
                        label = { Text(stringResource(R.string.target_custom)) },
                    )
                }
                if (customMode) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = customText,
                        onValueChange = { text ->
                            customText = text.filter { it.isDigit() || it in "۰۱۲۳۴۵۶۷۸۹٠١٢٣٤٥٦٧٨٩" }
                                .take(7)
                        },
                        label = { Text(stringResource(R.string.target_custom_hint)) },
                        isError = customText.isNotBlank() && !validCustom,
                        supportingText = if (customText.isNotBlank() && !validCustom) {
                            { Text(stringResource(R.string.target_invalid)) }
                        } else {
                            null
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { selectedValue?.let { onConfirm(it) } },
                enabled = valid,
            ) {
                Text(stringResource(R.string.target_set))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.nav_cancel)) }
        },
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
    )
}
