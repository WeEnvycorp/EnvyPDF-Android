package com.envycorp.envypdf.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.animation.animateContentSize
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.focus.focusRequester
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.envycorp.envypdf.R
import org.fossify.commons.compose.theme.SimpleTheme
import com.envycorp.envypdf.models.DocumentSort
import com.envycorp.envypdf.viewmodels.DocumentsHomeSection
import com.envycorp.envypdf.viewmodels.DocumentsUiState

@Composable
internal fun MainScreen(
    uiState: DocumentsUiState,
    actions: DocumentsMainActions,
) {
    var focusedSearchActive by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.homeSection) {
        if (!uiState.isCollectionScreen) {
            focusedSearchActive = false
        }
    }

    DocumentsBackHandler(
        uiState = uiState,
        actions = actions,
        focusedSearchActive = focusedSearchActive,
        onFocusedSearchActiveChange = { focusedSearchActive = it },
    )

    DocumentsScaffold(
        uiState = uiState,
        actions = actions,
        focusedSearchActive = focusedSearchActive,
        onFocusedSearchActiveChange = { focusedSearchActive = it },
    )
}

@Composable
private fun DocumentsBackHandler(
    uiState: DocumentsUiState,
    actions: DocumentsMainActions,
    focusedSearchActive: Boolean,
    onFocusedSearchActiveChange: (Boolean) -> Unit,
) {
    BackHandler(
        enabled = uiState.hasSelection ||
                uiState.isCollectionScreen ||
                uiState.query.isNotBlank() ||
                uiState.selectedFilters.isNotEmpty(),
    ) {
        if (uiState.hasSelection) {
            actions.clearSelection()
        } else if (focusedSearchActive) {
            actions.onQueryChange("")
            onFocusedSearchActiveChange(false)
        } else {
            actions.onBack()
        }
    }
}

@Composable
private fun DocumentsScaffold(
    uiState: DocumentsUiState,
    actions: DocumentsMainActions,
    focusedSearchActive: Boolean,
    onFocusedSearchActiveChange: (Boolean) -> Unit,
) {
    var searchExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = SimpleTheme.colorScheme.surface,
        topBar = {
            when {
                uiState.hasSelection -> {
                    DocumentsSelectionTopBar(uiState = uiState, actions = actions)
                }

                uiState.isCollectionScreen -> {
                    DocumentsFocusedTopBar(
                        uiState = uiState,
                        actions = actions,
                        searchActive = focusedSearchActive,
                        onSearchActiveChange = onFocusedSearchActiveChange,
                    )
                }

                else -> {
                    Row(
                        modifier = Modifier
                            .windowInsetsPadding(TopAppBarDefaults.windowInsets)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.envy_logo),
                            contentDescription = "EnvyPDF logo",
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp)),
                        )
                        EnvyExpandableSearch(
                            query = uiState.query,
                            onQueryChange = actions.onQueryChange,
                            onOpenSettings = actions.openSettings,
                            expanded = searchExpanded,
                            onExpandedChange = { searchExpanded = it },
                            modifier = Modifier.weight(1f),
                        )
                        if (!searchExpanded) {
                            Spacer(modifier = Modifier.size(8.dp))
                            Surface(
                                shape = CircleShape,
                                color = SimpleTheme.colorScheme.surfaceVariant,
                                contentColor = SimpleTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(44.dp),
                            ) {
                                ViewModeToggle(
                                    selectedViewMode = uiState.selectedViewMode,
                                    onViewModeSelect = actions.onViewModeSelected,
                                    modifier = Modifier.size(44.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (!uiState.hasSelection) {
                ImportAction(actions = actions)
            }
        },
        floatingActionButtonPosition = androidx.compose.material3.FabPosition.Center,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .pointerInput(searchExpanded) {
                    if (searchExpanded) {
                        detectTapGestures(
                            onTap = {
                                actions.onQueryChange("")
                                searchExpanded = false
                            },
                        )
                    }
                },
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SimpleTheme.colorScheme.surface),
                contentPadding = PaddingValues(bottom = 104.dp),
            ) {
                mainScreenItems(
                    uiState = uiState,
                    actions = actions,
                    isCollectionScreen = uiState.isCollectionScreen,
                )
            }
        }
    }
}

private fun LazyListScope.mainScreenItems(
    uiState: DocumentsUiState,
    actions: DocumentsMainActions,
    isCollectionScreen: Boolean,
) {
    if (isCollectionScreen) {
        focusedScreenItems(uiState, actions)
    } else {
        homeScreenItems(uiState, actions)
    }
}

private fun LazyListScope.homeScreenItems(
    uiState: DocumentsUiState,
    actions: DocumentsMainActions,
) {
    if (uiState.showsFilterChips) {
        item(key = "filters") {
            DocumentFilterChips(
                availableFilters = uiState.availableFilters,
                selectedFilters = uiState.selectedFilters,
                onFilterSelect = actions.onFilterSelected,
            )
        }
    }
    homeContent(uiState, actions)
}

private fun LazyListScope.focusedScreenItems(
    uiState: DocumentsUiState,
    actions: DocumentsMainActions,
) {
    if (uiState.showsFolderBreadcrumb) {
        item(key = "breadcrumb") {
            DocumentsBreadcrumb(uiState = uiState, actions = actions)
        }
    }
    if (uiState.showsFilterChips) {
        item(key = "filters") {
            DocumentFilterChips(
                availableFilters = uiState.availableFilters,
                selectedFilters = uiState.selectedFilters,
                onFilterSelect = actions.onFilterSelected,
            )
        }
    }
    item(key = "sort") {
        SortAndViewRow(
            selectedSort = uiState.selectedSort,
            onSortSelect = actions.onSortSelected,
            selectedViewMode = uiState.selectedViewMode,
            onViewModeSelect = actions.onViewModeSelected,
            availableSorts = if (uiState.homeSection == DocumentsHomeSection.FOLDERS) {
                listOf(DocumentSort.NAME_ASCENDING, DocumentSort.NAME_DESCENDING)
            } else {
                DocumentSort.entries
            },
        )
    }
    focusedContent(uiState, actions)
}

private val DocumentsUiState.showsFolderBreadcrumb: Boolean
    get() = homeSection == DocumentsHomeSection.FOLDERS || homeSection == DocumentsHomeSection.FOLDER

private val DocumentsUiState.isCollectionScreen: Boolean
    get() = homeSection != DocumentsHomeSection.HOME

/**
 * One-liner header search: collapsed = search circle + settings gear;
 * tap search -> pill smoothly expands (title block slides away), tap X -> back.
 */
@Composable
private fun EnvyExpandableSearch(
    query: String,
    onQueryChange: (String) -> Unit,
    onOpenSettings: () -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        if (query.isNotBlank()) {
            onExpandedChange(true)
        }
    }

    LaunchedEffect(expanded) {
        if (expanded) {
            focusRequester.requestFocus()
        }
    }

    BackHandler(enabled = expanded && query.isBlank()) {
        onExpandedChange(false)
    }

    Row(
        modifier = modifier.animateContentSize(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.animation.AnimatedVisibility(
            visible = !expanded,
            enter = androidx.compose.animation.expandHorizontally(
                expandFrom = Alignment.Start,
            ) + androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.shrinkHorizontally(
                shrinkTowards = Alignment.Start,
            ) + androidx.compose.animation.fadeOut(),
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 140.dp)
                    .padding(start = 11.dp),
            ) {
                Text(
                    text = "EnvyPDF",
                    style = SimpleTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SimpleTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = "A calmer way to read",
                    style = SimpleTheme.typography.bodySmall.copy(
                        fontSize = androidx.compose.ui.unit.TextUnit(11f, androidx.compose.ui.unit.TextUnitType.Sp),
                    ),
                    color = SimpleTheme.colorScheme.onSurface.copy(alpha = 0.62f),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier.animateContentSize(),
            contentAlignment = Alignment.CenterEnd,
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = expanded,
                enter = androidx.compose.animation.expandHorizontally(
                    expandFrom = Alignment.End,
                ) + androidx.compose.animation.fadeIn(),
                exit = androidx.compose.animation.shrinkHorizontally(
                    shrinkTowards = Alignment.End,
                ) + androidx.compose.animation.fadeOut(),
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = SimpleTheme.colorScheme.surfaceVariant,
                    contentColor = SimpleTheme.colorScheme.onSurface,
                    shadowElevation = 0.dp,
                    tonalElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = SimpleTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .size(22.dp),
                        )
                        androidx.compose.foundation.text.BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                                .focusRequester(focusRequester),
                            singleLine = true,
                            textStyle = SimpleTheme.typography.bodyLarge.copy(
                                color = SimpleTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = androidx.compose.ui.graphics.SolidColor(
                                SimpleTheme.colorScheme.primary,
                            ),
                            decorationBox = { inner ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (query.isEmpty()) {
                                        Text(
                                            text = "Search",
                                            style = SimpleTheme.typography.bodyLarge,
                                            color = SimpleTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                                        )
                                    }
                                    inner()
                                }
                            },
                        )
                        IconButton(
                            onClick = {
                                if (query.isNotEmpty()) {
                                    onQueryChange("")
                                } else {
                                    onExpandedChange(false)
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close search",
                                tint = SimpleTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = !expanded,
                enter = androidx.compose.animation.fadeIn() +
                    androidx.compose.animation.expandHorizontally(expandFrom = Alignment.End),
                exit = androidx.compose.animation.fadeOut() +
                    androidx.compose.animation.shrinkHorizontally(shrinkTowards = Alignment.End),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = { onExpandedChange(true) },
                        shape = CircleShape,
                        color = SimpleTheme.colorScheme.surfaceVariant,
                        contentColor = SimpleTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search",
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.size(8.dp))
                    Surface(
                        onClick = onOpenSettings,
                        shape = CircleShape,
                        color = SimpleTheme.colorScheme.surfaceVariant,
                        contentColor = SimpleTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Settings",
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
