package tk.zwander.rootactivitylauncher.views.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import tk.zwander.rootactivitylauncher.data.BaseOption

/**
 * A labeled group of single-select options, rendered as a compact row of
 * filter chips instead of a list of radio cards.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T : BaseOption> OptionGroup(
    name: String,
    modes: Array<T>,
    selectedMode: T,
    onModeSelected: (T) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            modes.forEach { mode ->
                FilterChip(
                    selected = mode.labelRes == selectedMode.labelRes,
                    onClick = { onModeSelected(mode) },
                    label = {
                        Text(text = stringResource(id = mode.labelRes))
                    },
                )
            }
        }
    }
}
