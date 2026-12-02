package tk.zwander.rootactivitylauncher.views.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tk.zwander.rootactivitylauncher.R
import tk.zwander.rootactivitylauncher.data.component.BaseComponentInfo
import tk.zwander.rootactivitylauncher.data.model.AppModel
import tk.zwander.rootactivitylauncher.data.model.BaseInfoModel
import tk.zwander.rootactivitylauncher.util.isActuallyEnabled

@SuppressLint("StateFlowValueCalledInComposition")
@Composable
fun AppItem(
    info: BaseInfoModel,
    isForTasker: Boolean,
    selectionCallback: (BaseComponentInfo) -> Unit,
    extractCallback: (AppModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    //The enabled check requires a binder call to PackageManager, so only do
    //it once per item instead of every time the item scrolls back into
    //view (major source of scroll jank).
    var enabled by rememberSaveable(if (info is AppModel) info.pInfo.packageName else null) {
        mutableStateOf(true)
    }
    var enabledChecked by rememberSaveable(if (info is AppModel) info.pInfo.packageName else null) {
        mutableStateOf(false)
    }

    val context = LocalContext.current

    if (info is AppModel && !enabledChecked) {
        LaunchedEffect(info.pInfo.packageName) {
            enabled = withContext(Dispatchers.IO) {
                info.info?.isActuallyEnabled(context) == true
            }
            enabledChecked = true
        }
    }

    val effectiveEnabled = enabled

    val filteredActivities by info.filteredActivities.collectAsState()
    val filteredServices by info.filteredServices.collectAsState()
    val filteredReceivers by info.filteredReceivers.collectAsState()

    val activityCount by info.activitiesSize.collectAsState(info.initialActivitiesSize.value)
    val servicesCount by info.servicesSize.collectAsState(info.initialServicesSize.value)
    val receiversCount by info.receiversSize.collectAsState(info.initialReceiversSize.value)

    val activitiesExpanded by info.activitiesExpanded.collectAsState()
    val servicesExpanded by info.servicesExpanded.collectAsState()
    val receiversExpanded by info.receiversExpanded.collectAsState()

    val activitiesLoading by info.activitiesLoading.collectAsState()
    val servicesLoading by info.servicesLoading.collectAsState()
    val receiversLoading by info.receiversLoading.collectAsState()

    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            AppBar(
                showActions = !isForTasker && info is AppModel,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, top = 12.dp, end = 12.dp, bottom = 4.dp),
                app = info,
                extractCallback = extractCallback,
                enabled = effectiveEnabled,
                onEnabledChanged = {
                    enabled = it
                },
            )

            ComponentGroup(
                titleRes = R.string.activities,
                items = filteredActivities,
                forTasker = isForTasker,
                expanded = activitiesExpanded,
                appEnabled = effectiveEnabled,
                loading = activitiesLoading,
                onExpandChange = {
                    info.activitiesExpanded.value = it
                },
                onItemSelected = selectionCallback,
                modifier = Modifier.fillMaxWidth(),
                count = activityCount,
                icon = Icons.Default.PlayArrow,
            )

            ComponentGroup(
                titleRes = R.string.services,
                items = filteredServices,
                forTasker = isForTasker,
                expanded = servicesExpanded,
                appEnabled = effectiveEnabled,
                loading = servicesLoading,
                onExpandChange = {
                    info.servicesExpanded.value = it
                },
                onItemSelected = selectionCallback,
                modifier = Modifier.fillMaxWidth(),
                count = servicesCount,
                icon = Icons.Default.Settings,
            )

            ComponentGroup(
                titleRes = R.string.receivers,
                items = filteredReceivers,
                forTasker = isForTasker,
                expanded = receiversExpanded,
                appEnabled = effectiveEnabled,
                loading = receiversLoading,
                onExpandChange = {
                    info.receiversExpanded.value = it
                },
                onItemSelected = selectionCallback,
                modifier = Modifier.fillMaxWidth(),
                count = receiversCount,
                icon = Icons.Default.Notifications,
            )
        }
    }
}
