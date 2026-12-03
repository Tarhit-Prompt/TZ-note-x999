package com.tzerone.tznotes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tzerone.tznotes.model.AppSettings
import com.tzerone.tznotes.model.AppView
import com.tzerone.tznotes.model.Note
import com.tzerone.tznotes.model.SortMode
import com.tzerone.tznotes.ui.components.*
import com.tzerone.tznotes.ui.theme.TZColors
import com.tzerone.tznotes.viewmodel.NotesViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    vm: NotesViewModel,
    currentView: AppView,
    notes: List<Note>,
    notesReady: Boolean,
    searchQuery: String,
    sortMode: SortMode,
    settings: AppSettings,
    selectionMode: Boolean,
    selectedIds: Set<String>,
    isRefreshing: Boolean,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val inFolder = currentView == AppView.ARCHIVE || currentView == AppView.TRASH
    val enabledSwipeViews = remember(settings) { settings.enabledSwipeViews() }
    val canSwipe = settings.swipeNav && !inFolder && !selectionMode && enabledSwipeViews.size > 1 && enabledSwipeViews.contains(currentView)

    var fabCompact by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TZColors.Bg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            when {
                selectionMode -> SelectionTopBar(
                    selectedCount = selectedIds.size,
                    onClose = { vm.exitSelectionMode() },
                    onPin = { vm.pinSelected() },
                    onDelete = { vm.requestDeleteSelected() },
                    onArchive = { vm.requestArchiveSelected() }
                )
                inFolder -> FolderTopBar(
                    title = if (currentView == AppView.ARCHIVE) "Archive" else "Trash",
                    showEmptyTrash = currentView == AppView.TRASH && notes.any { it.trashed },
                    onBack = { vm.switchView(AppView.HOME) },
                    onEmptyTrash = { vm.requestEmptyTrash() }
                )
                else -> MainTopBar(
                    searchQuery = searchQuery,
                    onSearchChange = { vm.setSearchQuery(it) },
                    sortMode = sortMode,
                    onSortChange = { vm.setSortMode(it) },
                    onLogoClick = onOpenDrawer,
                    onSettingsClick = { vm.openSettingsModal() }
                )
            }

            if (!inFolder && enabledSwipeViews.contains(currentView) && enabledSwipeViews.isNotEmpty()) {
                val pagerState = rememberPagerState(
                    initialPage = enabledSwipeViews.indexOf(currentView).coerceAtLeast(0),
                    pageCount = { enabledSwipeViews.size }
                )

                LaunchedEffect(currentView, enabledSwipeViews) {
                    val targetIdx = enabledSwipeViews.indexOf(currentView)
                    if (targetIdx >= 0 && pagerState.currentPage != targetIdx) {
                        pagerState.animateScrollToPage(targetIdx)
                    }
                }

                LaunchedEffect(pagerState.settledPage) {
                    val settled = enabledSwipeViews.getOrNull(pagerState.settledPage)
                    if (settled != null && settled != currentView) {
                        vm.switchView(settled)
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = canSwipe,
                    modifier = Modifier.weight(1f)
                ) { pageIdx ->
                    val pageView = enabledSwipeViews[pageIdx]
                    NotesListPane(
                        vm = vm,
                        paneView = pageView,
                        notes = notes,
                        notesReady = notesReady,
                        searchQuery = searchQuery,
                        sortMode = sortMode,
                        settings = settings,
                        selectionMode = selectionMode,
                        selectedIds = selectedIds,
                        isRefreshing = isRefreshing,
                        onScrollCompactChanged = { fabCompact = it }
                    )
                }
            } else {
                NotesListPane(
                    vm = vm,
                    paneView = currentView,
                    notes = notes,
                    notesReady = notesReady,
                    searchQuery = searchQuery,
                    sortMode = sortMode,
                    settings = settings,
                    selectionMode = selectionMode,
                    selectedIds = selectedIds,
                    isRefreshing = isRefreshing,
                    onScrollCompactChanged = { fabCompact = it },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Create Note FAB
        if (!inFolder) {
            CreateNoteFab(
                compact = fabCompact,
                onClick = { vm.openEditor(null) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 88.dp)
            )
        }

        // Floating Bottom Nav Pill
        FloatingBottomNav(
            settings = settings,
            currentView = currentView,
            onSelectView = { target ->
                if (target != currentView) {
                    scope.launch { vm.switchView(target) }
                }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotesListPane(
    vm: NotesViewModel,
    paneView: AppView,
    notes: List<Note>,
    notesReady: Boolean,
    searchQuery: String,
    sortMode: SortMode,
    settings: AppSettings,
    selectionMode: Boolean,
    selectedIds: Set<String>,
    isRefreshing: Boolean,
    onScrollCompactChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val inFolder = paneView == AppView.ARCHIVE || paneView == AppView.TRASH
    val list = remember(paneView, notes, searchQuery, sortMode) {
        vm.visibleNotes(paneView, notes, searchQuery, sortMode)
    }
    val recentList = remember(paneView, notes, searchQuery, settings, selectionMode) {
        if (selectionMode) emptyList() else vm.recentlyEditedNotes(paneView, notes, searchQuery, settings)
    }

    val gridState = rememberLazyStaggeredGridState()
    val isScrolledPastTop by remember {
        derivedStateOf {
            gridState.firstVisibleItemIndex > 0 || gridState.firstVisibleItemScrollOffset > 48
        }
    }
    LaunchedEffect(isScrolledPastTop) {
        onScrollCompactChanged(isScrolledPastTop)
    }

    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val columns = if (screenWidthDp >= 620) 3 else 2

    val ptrState = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            if (settings.pullToRefresh && !selectionMode) {
                vm.triggerPullToRefresh()
            }
        },
        state = ptrState,
        indicator = {
            if (settings.pullToRefresh) {
                PullToRefreshDefaults.Indicator(
                    state = ptrState,
                    isRefreshing = isRefreshing,
                    containerColor = TZColors.BgElevated,
                    color = TZColors.AccentStrong,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) {
        if (!notesReady || list.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = TZIcons.Label,
                    contentDescription = null,
                    tint = TZColors.TextFaint.copy(alpha = 0.6f),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = when {
                        !notesReady -> "Loading your notes…"
                        searchQuery.isNotEmpty() -> "No notes match your search."
                        paneView == AppView.HOME -> "No notes yet — tap + Create a note to start."
                        paneView == AppView.PINNED -> "Pin a note to see it here."
                        paneView == AppView.CODE -> "No code or prompt notes yet — tap + Create a note to start."
                        paneView == AppView.ARCHIVE -> "Archived notes will appear here."
                        else -> "Trash is empty."
                    },
                    color = TZColors.TextFaint,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 21.sp
                )
            }
        } else {
            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(columns),
                state = gridState,
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 148.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalItemSpacing = 10.dp,
                modifier = Modifier.fillMaxSize()
            ) {
                if (recentList.isNotEmpty()) {
                    item(span = StaggeredGridItemSpan.FullLine, key = "recent_header_$paneView") {
                        Text(
                            text = "RECENTLY EDITED",
                            color = TZColors.TextFaint,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp,
                            modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 2.dp)
                        )
                    }
                    item(span = StaggeredGridItemSpan.FullLine, key = "recent_row_$paneView") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            recentList.forEach { recentNote ->
                                NoteCard(
                                    note = recentNote,
                                    currentView = paneView,
                                    isSelected = false,
                                    isSelectingMode = false,
                                    isRecentCard = true,
                                    onClick = { vm.openEditor(recentNote.id) },
                                    onLongClick = {},
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (recentList.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (!inFolder) {
                    item(span = StaggeredGridItemSpan.FullLine, key = "normal_header_$paneView") {
                        Text(
                            text = "NORMAL",
                            color = TZColors.TextFaint,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 2.dp)
                        )
                    }
                }

                items(items = list, key = { it.id }) { note ->
                    val isSelected = selectionMode && selectedIds.contains(note.id)
                    NoteCard(
                        note = note,
                        currentView = paneView,
                        isSelected = isSelected,
                        isSelectingMode = selectionMode && !inFolder,
                        onClick = {
                            if (selectionMode && !inFolder) {
                                vm.toggleSelection(note.id)
                            } else {
                                vm.openEditor(note.id)
                            }
                        },
                        onLongClick = {
                            if (!inFolder && !selectionMode) {
                                vm.enterSelectionMode(note.id)
                            }
                        },
                        onPrimaryFolderAction = if (inFolder) {
                            {
                                if (paneView == AppView.ARCHIVE) vm.requestUnarchive(note.id)
                                else vm.requestRestoreFromTrash(note.id)
                            }
                        } else null,
                        onSecondaryFolderAction = if (inFolder) {
                            {
                                if (paneView == AppView.ARCHIVE) vm.requestMoveToTrash(note.id)
                                else vm.requestPermanentDelete(listOf(note.id))
                            }
                        } else null
                    )
                }
            }
        }
    }
}
