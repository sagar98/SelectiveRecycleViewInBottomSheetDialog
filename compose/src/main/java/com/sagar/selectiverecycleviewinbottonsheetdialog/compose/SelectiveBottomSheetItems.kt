package com.sagar.selectiverecycleviewinbottonsheetdialog.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Stateless multi-select list row with a Material 3 [Checkbox], edge-to-edge tap target,
 * and an optional bottom divider.
 */
@Composable
internal fun MultiSelectListItem(
    label: String,
    checkedProvider: () -> Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    dividerColor: Color = MaterialTheme.colorScheme.outlineVariant
) {
    val checked = checkedProvider()
    SelectiveItemRow(
        label = label,
        showDivider = showDivider,
        textStyle = textStyle,
        textColor = textColor,
        dividerColor = dividerColor,
        interactionModifier = Modifier.toggleable(
            value = checked,
            role = Role.Checkbox,
            onValueChange = onCheckedChange
        ),
        modifier = modifier,
        leadingControl = {
            Checkbox(
                checked = checked,
                onCheckedChange = null
            )
        }
    )
}

/**
 * Stateless single-select list row with a Material 3 [RadioButton], edge-to-edge tap target,
 * and an optional bottom divider.
 */
@Composable
internal fun SingleSelectListItem(
    label: String,
    selectedProvider: () -> Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    dividerColor: Color = MaterialTheme.colorScheme.outlineVariant
) {
    val selected = selectedProvider()
    SelectiveItemRow(
        label = label,
        showDivider = showDivider,
        textStyle = textStyle,
        textColor = textColor,
        dividerColor = dividerColor,
        interactionModifier = Modifier.selectable(
            selected = selected,
            role = Role.RadioButton,
            onClick = onClick
        ),
        modifier = modifier,
        leadingControl = {
            RadioButton(
                selected = selected,
                onClick = null
            )
        }
    )
}

@Composable
private fun SelectiveItemRow(
    label: String,
    showDivider: Boolean,
    textStyle: TextStyle,
    textColor: Color,
    dividerColor: Color,
    interactionModifier: Modifier,
    leadingControl: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(interactionModifier)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leadingControl()
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                style = textStyle,
                color = textColor,
                modifier = Modifier.weight(1f)
            )
        }
        if (showDivider) {
            HorizontalDivider(
                color = dividerColor,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
    }
}

@Preview(showBackground = true, name = "Multi-select Item")
@Composable
private fun MultiSelectListItemPreview() {
    MaterialTheme {
        Surface {
            Column {
                MultiSelectListItem(
                    label = "Pune",
                    checkedProvider = { true },
                    onCheckedChange = {},
                    showDivider = true
                )
                MultiSelectListItem(
                    label = "Bangalore",
                    checkedProvider = { false },
                    onCheckedChange = {},
                    showDivider = false
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Single-select Item")
@Composable
private fun SingleSelectListItemPreview() {
    MaterialTheme {
        Surface {
            Column {
                SingleSelectListItem(
                    label = "Developer",
                    selectedProvider = { true },
                    onClick = {},
                    showDivider = true
                )
                SingleSelectListItem(
                    label = "Team Lead",
                    selectedProvider = { false },
                    onClick = {},
                    showDivider = false
                )
            }
        }
    }
}
