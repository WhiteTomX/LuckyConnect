package de.whitetom.luckyconnect.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.whitetom.luckyconnect.R
import de.whitetom.luckyconnect.ui.theme.RandomContactChooserTheme

/**
 * Lets the user choose between the per-group no-repeat rotation ("Avoid repeats") and pure
 * random picks, and reset the current group's rotation.
 */
@Composable
fun RotationSettings(
    avoidRepeats: Boolean,
    onAvoidRepeatsChange: (Boolean) -> Unit,
    onResetRotation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = avoidRepeats,
                    role = Role.Switch,
                    onValueChange = onAvoidRepeatsChange,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                Text(
                    text = stringResource(R.string.avoid_repeats),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = stringResource(
                        if (avoidRepeats) R.string.avoid_repeats_on_summary else R.string.avoid_repeats_off_summary,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // The whole row is toggleable, so the Switch itself has no click handler.
            Switch(checked = avoidRepeats, onCheckedChange = null)
        }

        if (avoidRepeats) {
            TextButton(
                onClick = onResetRotation,
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(stringResource(R.string.reset_rotation))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RotationSettingsPreview() {
    RandomContactChooserTheme {
        RotationSettings(avoidRepeats = true, onAvoidRepeatsChange = {}, onResetRotation = {})
    }
}
