package tk.zwander.rootactivitylauncher.views.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tk.zwander.rootactivitylauncher.data.component.BaseComponentInfo
import tk.zwander.rootactivitylauncher.data.model.AppModel
import tk.zwander.rootactivitylauncher.data.model.BaseInfoModel
import tk.zwander.rootactivitylauncher.util.LocalFavoriteModel
import tk.zwander.rootactivitylauncher.util.plus

@Composable
fun AppList(
    appListState: LazyListState,
    filteredApps: List<BaseInfoModel>,
    isForTasker: Boolean,
    onItemSelected: (BaseComponentInfo) -> Unit,
    extractCallback: (AppModel) -> Unit,
    modifier: Modifier = Modifier,
    contentPaddingValues: PaddingValues = PaddingValues(0.dp),
) {
    val favoriteModel = LocalFavoriteModel.current
    val favoriteSize by favoriteModel.totalInitialSize.collectAsState()

    val actualFilteredApps = remember(favoriteSize, filteredApps) {
        if (favoriteSize == 0) filteredApps.filterNot { it == favoriteModel }
        else filteredApps
    }

    LazyColumn(
        modifier = modifier,
        state = appListState,
        contentPadding = contentPaddingValues + PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(items = actualFilteredApps, key = { if (it is AppModel) it.pInfo.packageName else "favorite_item" }) { info ->
            AppItem(
                info = info,
                isForTasker = isForTasker,
                selectionCallback = {
                    onItemSelected(it)
                },
                extractCallback = extractCallback,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
