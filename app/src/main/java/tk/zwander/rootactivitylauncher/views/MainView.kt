package tk.zwander.rootactivitylauncher.views

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import tk.zwander.rootactivitylauncher.R
import tk.zwander.rootactivitylauncher.data.FilterMode
import tk.zwander.rootactivitylauncher.data.component.BaseComponentInfo
import tk.zwander.rootactivitylauncher.data.model.AppModel
import tk.zwander.rootactivitylauncher.util.LocalMainModel
import tk.zwander.rootactivitylauncher.util.extractApk
import tk.zwander.rootactivitylauncher.util.plus
import tk.zwander.rootactivitylauncher.views.components.AppList
import tk.zwander.rootactivitylauncher.views.components.Menu
import tk.zwander.rootactivitylauncher.views.components.SearchComponent
import tk.zwander.rootactivitylauncher.views.dialogs.BaseAlertDialog
import tk.zwander.rootactivitylauncher.views.dialogs.FilterDialog
import tk.zwander.rootactivitylauncher.views.dialogs.SortDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainView(
    isForTasker: Boolean,
    onItemSelected: (BaseComponentInfo) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appListState = rememberLazyListState()
    val context = LocalContext.current
    val mainModel = LocalMainModel.current
    val scope = rememberCoroutineScope()

    var showingFilterDialog by remember {
        mutableStateOf(false)
    }
    var showingSortDialog by remember {
        mutableStateOf(false)
    }
    var extractInfo: AppModel? by remember {
        mutableStateOf(null)
    }
    val extractErrors: MutableList<Throwable> = remember {
        mutableStateListOf()
    }

    val extractLauncher = rememberLauncherForActivityResult(
        object : ActivityResultContracts.OpenDocumentTree() {
            override fun createIntent(context: Context, input: Uri?): Intent {
                return super.createIntent(context, input).also {
                    it.putExtra(
                        Intent.EXTRA_TITLE,
                        context.resources.getString(R.string.choose_extract_folder_msg)
                    )
                }
            }
        }
    ) { result ->
        if (result != null) {
            scope.launch(Dispatchers.IO) {
                extractInfo?.let {
                    extractErrors.clear()
                    extractErrors.addAll(context.extractApk(result, it))
                }
                extractInfo = null
            }
        }
    }

    val query by mainModel.query.collectAsState()
    val filteredApps by mainModel.filteredApps.collectAsState(listOf())
    val progress by mainModel.progress.collectAsState()
    val isSearching by mainModel.isSearching.collectAsState()
    val useRegex by mainModel.useRegex.collectAsState()
    val includeComponents by mainModel.includeComponents.collectAsState()
    var refreshing by remember {
        mutableStateOf(false)
    }

    val firstIndex by remember {
        derivedStateOf { appListState.firstVisibleItemIndex }
    }

    LaunchedEffect(extractInfo) {
        if (extractInfo != null) {
            extractLauncher.launch(null)
        }
    }

    LaunchedEffect(refreshing) {
        refreshing = false
    }

    Surface(
        modifier = modifier,
    ) {
        PullToRefreshBox(
            modifier = Modifier
                .fillMaxSize(),
            isRefreshing = refreshing,
            onRefresh = {
                refreshing = true
                onRefresh()
            },
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                ) {
                    //Header: title and count on the left, actions on the right.
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = stringResource(id = R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )

                            AnimatedVisibility(visible = !isSearching) {
                                Text(
                                    text = stringResource(
                                        id = R.string.app_count,
                                        filteredApps.size,
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        AnimatedVisibility(visible = !isSearching) {
                            IconButton(
                                onClick = {
                                    showingFilterDialog = true
                                },
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_baseline_filter_list_24),
                                    contentDescription = stringResource(id = R.string.filter),
                                )
                            }
                        }

                        AnimatedVisibility(visible = !isSearching) {
                            IconButton(
                                onClick = {
                                    showingSortDialog = true
                                },
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.sort),
                                    contentDescription = stringResource(id = R.string.sort_apps),
                                )
                            }
                        }

                        AnimatedVisibility(visible = !isSearching) {
                            Menu()
                        }
                    }

                    //Persistent pill-shaped search bar.
                    SearchComponent(
                        expanded = isSearching,
                        query = query!!,
                        onExpandChange = {
                            mainModel.isSearching.value = it
                        },
                        onQueryChange = {
                            mainModel.query.value = it
                        },
                    )

                    //Extra search options, only while the search bar is focused.
                    AnimatedVisibility(visible = isSearching) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = useRegex,
                                onClick = {
                                    mainModel.useRegex.value = !useRegex
                                },
                                label = {
                                    Text(text = stringResource(id = R.string.regex))
                                },
                            )

                            FilterChip(
                                selected = includeComponents,
                                onClick = {
                                    mainModel.includeComponents.value = !includeComponents
                                },
                                label = {
                                    Text(text = stringResource(id = R.string.include_components))
                                },
                            )
                        }
                    }

                    //Quick filters: app origin, always available.
                    val systemAppsMode by mainModel.systemAppsFilterMode.collectAsState()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = systemAppsMode ==
                                    FilterMode.SystemAppFilterMode.ShowAll,
                            onClick = {
                                mainModel.systemAppsFilterMode.value =
                                    FilterMode.SystemAppFilterMode.ShowAll
                            },
                            label = {
                                Text(text = stringResource(id = R.string.quick_filter_all))
                            },
                        )

                        FilterChip(
                            selected = systemAppsMode ==
                                    FilterMode.SystemAppFilterMode.ShowNonSystemApps,
                            onClick = {
                                mainModel.systemAppsFilterMode.value =
                                    FilterMode.SystemAppFilterMode.ShowNonSystemApps
                            },
                            label = {
                                Text(text = stringResource(id = R.string.quick_filter_user))
                            },
                        )

                        FilterChip(
                            selected = systemAppsMode ==
                                    FilterMode.SystemAppFilterMode.ShowSystemApps,
                            onClick = {
                                mainModel.systemAppsFilterMode.value =
                                    FilterMode.SystemAppFilterMode.ShowSystemApps
                            },
                            label = {
                                Text(text = stringResource(id = R.string.quick_filter_system))
                            },
                        )
                    }

                    AppList(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        appListState = appListState,
                        isForTasker = isForTasker,
                        onItemSelected = onItemSelected,
                        extractCallback = {
                            extractInfo = it
                        },
                        filteredApps = filteredApps,
                        contentPaddingValues = contentPaddingSafe(),
                    )
                }

                AnimatedVisibility(
                    visible = progress == null && firstIndex > 0,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(16.dp),
                ) {
                    SmallFloatingActionButton(
                        onClick = {
                            scope.launch {
                                appListState.animateScrollToItem(0)
                            }
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = stringResource(id = R.string.scroll_top),
                        )
                    }
                }
            }

            ScrimView(
                modifier = Modifier.fillMaxSize(),
                progress = progress
            )
        }
    }

    FilterDialog(
        showing = showingFilterDialog,
        initialEnabledMode = mainModel.enabledFilterMode.collectAsState().value,
        initialExportedMode = mainModel.exportedFilterMode.collectAsState().value,
        initialPermissionMode = mainModel.permissionFilterMode.collectAsState().value,
        initialComponentMode = mainModel.componentFilterMode.collectAsState().value,
        initialSystemAppsMode = mainModel.systemAppsFilterMode.collectAsState().value,
        onDismissRequest = { enabled, exported, permission, component, systemApps ->
            mainModel.enabledFilterMode.value = enabled
            mainModel.exportedFilterMode.value = exported
            mainModel.permissionFilterMode.value = permission
            mainModel.componentFilterMode.value = component
            mainModel.systemAppsFilterMode.value = systemApps
            showingFilterDialog = false
        }
    )

    SortDialog(
        showing = showingSortDialog,
        initialSortBy = mainModel.sortAppsBy.collectAsState().value,
        initialSortOrder = mainModel.sortOrder.collectAsState().value,
        onDismissRequest = { sortBy, sortOrder ->
            mainModel.sortAppsBy.value = sortBy
            mainModel.sortOrder.value = sortOrder
            showingSortDialog = false
        },
    )

    if (extractErrors.isNotEmpty()) {
        BaseAlertDialog(
            onDismissRequest = {
                extractErrors.clear()
            },
            title = {
                Text(text = stringResource(id = R.string.extraction_failed_title))
            },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Text(
                            text = stringResource(id = R.string.extraction_failed_desc),
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                    }

                    items(extractErrors.size, { it }) {
                        val item = extractErrors[it]

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .padding(8.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Column {
                                    SelectionContainer {
                                        Text(text = item.message ?: "")
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { extractErrors.clear() }) {
                    Text(text = stringResource(id = android.R.string.ok))
                }
            },
            properties = DialogProperties(
                dismissOnClickOutside = false,
                dismissOnBackPress = false
            ),
            modifier = Modifier.fillMaxWidth(0.9f)
        )
    }
}

@Composable
private fun contentPaddingSafe(): PaddingValues {
    return PaddingValues(8.dp) + WindowInsets.navigationBars.asPaddingValues()
}
