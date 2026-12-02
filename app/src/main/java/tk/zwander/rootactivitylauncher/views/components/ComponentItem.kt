package tk.zwander.rootactivitylauncher.views.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tk.zwander.rootactivitylauncher.data.component.BaseComponentInfo
import tk.zwander.rootactivitylauncher.util.isActuallyEnabled

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComponentItem(
    forTasker: Boolean,
    component: BaseComponentInfo,
    appEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    var enabled by rememberSaveable {
        mutableStateOf(appEnabled)
    }

    //Only check the enabled setting once per item instance: the check is a
    //binder call, and repeating it on every scroll re-entry causes jank.
    var enabledChecked by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(component.info.packageName, appEnabled) {
        if (!enabledChecked) {
            enabled = withContext(Dispatchers.IO) {
                component.info.isActuallyEnabled(context)
            }
            enabledChecked = true
        }
    }

    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
        contentAlignment = Alignment.CenterStart,
    ) {
        ComponentBar(
            component = component,
            enabled = enabled && appEnabled,
            onEnabledChanged = {
                enabled = it
            },
            showActions = !forTasker,
        )
    }
}
