package com.tzerone.tznotes

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tzerone.tznotes.ui.components.SyncStatusPill
import com.tzerone.tznotes.ui.components.TZDrawerSheet
import com.tzerone.tznotes.ui.components.TZToast
import com.tzerone.tznotes.ui.modals.*
import com.tzerone.tznotes.ui.screens.EditorScreen
import com.tzerone.tznotes.ui.screens.ListScreen
import com.tzerone.tznotes.ui.theme.TZColors
import com.tzerone.tznotes.ui.theme.TZNotesTheme
import com.tzerone.tznotes.viewmodel.NotesViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        setContent {
            TZNotesTheme {
                TZNotesRoot(onExitApp = { finish() })
            }
        }
    }
}

@Composable
fun TZNotesRoot(
    onExitApp: () -> Unit,
    vm: NotesViewModel = viewModel()
) {
    val notes by vm.notes.collectAsStateWithLifecycle()
    val notesReady by vm.notesReady.collectAsStateWithLifecycle()
    val isOnline by vm.isOnline.collectAsStateWithLifecycle()
    val currentView by vm.currentView.collectAsStateWithLifecycle()
    val sortMode by vm.sortMode.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val selectionMode by vm.selectionMode.collectAsStateWithLifecycle()
    val selectedIds by vm.selectedIds.collectAsStateWithLifecycle()
    val editorState by vm.editorState.collectAsStateWithLifecycle()
    val toast by vm.toast.collectAsStateWithLifecycle()
    val confirmDialog by vm.confirmDialog.collectAsStateWithLifecycle()
    val showSettingsModal by vm.showSettingsModal.collectAsStateWithLifecycle()
    val showCreditsModal by vm.showCreditsModal.collectAsStateWithLifecycle()
    val labelTargetId by vm.labelTargetId.collectAsStateWithLifecycle()
    val historyEntries by vm.historyModalEntries.collectAsStateWithLifecycle()
    val downloadNote by vm.downloadTargetNote.collectAsStateWithLifecycle()
    val showFindReplace by vm.showFindReplaceModal.collectAsStateWithLifecycle()
    val isRefreshing by vm.isRefreshing.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Online/Offline toast notifications matching web app
    var prevOnline by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(isOnline) {
        if (prevOnline != null && prevOnline != isOnline) {
            if (isOnline) vm.showToast("Back online — syncing your notes")
            else vm.showToast("You're offline — changes will sync when you're back online")
        }
        prevOnline = isOnline
    }

    BackHandler {
        val consumed = vm.handleBackPress(
            isDrawerOpen = drawerState.isOpen,
            closeDrawer = { scope.launch { drawerState.close() } }
        )
        if (!consumed) onExitApp()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TZColors.Bg)
            .systemBarsPadding()
    ) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = !editorState.isOpen && !selectionMode,
            drawerContent = {
                TZDrawerSheet(
                    currentView = currentView,
                    onSelectView = { target ->
                        vm.switchView(target)
                        scope.launch { drawerState.close() }
                    },
                    onClose = { scope.launch { drawerState.close() } }
                )
            }
        ) {
            AnimatedContent(
                targetState = editorState.isOpen,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(160)) },
                label = "screenTransition"
            ) { isEditorOpen ->
                if (isEditorOpen) {
                    EditorScreen(
                        vm = vm,
                        state = editorState,
                        settings = settings,
                        currentView = currentView
                    )
                } else {
                    ListScreen(
                        vm = vm,
                        currentView = currentView,
                        notes = notes,
                        notesReady = notesReady,
                        searchQuery = searchQuery,
                        sortMode = sortMode,
                        settings = settings,
                        selectionMode = selectionMode,
                        selectedIds = selectedIds,
                        isRefreshing = isRefreshing,
                        onOpenDrawer = { scope.launch { drawerState.open() } }
                    )
                }
            }
        }

        // Offline sync pill at top
        SyncStatusPill(
            visible = !isOnline,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
        )

        // Toast at bottom
        TZToast(
            toast = toast,
            onDismiss = { vm.dismissToast() },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 96.dp, start = 16.dp, end = 16.dp)
        )
    }

    // Modals (strictly layered)
    if (showSettingsModal) {
        SettingsModal(
            settings = settings,
            onUpdate = { vm.updateSetting(it) },
            onOpenCredits = { vm.openCreditsModal() },
            onReset = { vm.requestResetSettings() },
            onDismiss = { vm.closeSettingsModal() }
        )
    }

    if (showCreditsModal) {
        CreditsModal(onDismiss = { vm.closeCreditsModal() })
    }

    if (showFindReplace) {
        FindReplaceModal(
            bodyText = editorState.body,
            onSearch = { q, cs, rx, wa -> vm.findInNote(q, cs, rx, wa) },
            onReplace = { q, r, cs, rx, wa -> vm.replaceOneInNote(q, r, cs, rx, wa) },
            onReplaceAll = { q, r, cs, rx -> vm.replaceAllInNote(q, r, cs, rx) },
            onDismiss = { vm.closeFindReplaceModal() }
        )
    }

    val targetLabelNote = labelTargetId?.let { id -> notes.firstOrNull { it.id == id } }
    if (labelTargetId != null) {
        LabelPickerModal(
            currentLabel = targetLabelNote?.label ?: editorState.label,
            onApply = { vm.applyLabel(it) },
            onShowToast = { vm.showToast(it) },
            onDismiss = { vm.closeLabelPicker() }
        )
    }

    if (historyEntries != null) {
        HistoryModal(
            entries = historyEntries!!,
            onRestore = { vm.restoreHistoryEntry(it) },
            onDismiss = { vm.closeHistoryModal() }
        )
    }

    if (downloadNote != null) {
        DownloadModal(
            note = downloadNote!!,
            onDownload = { n, fmt, th -> vm.executeDownload(n, fmt, th) },
            onDismiss = { vm.closeDownloadModal() }
        )
    }

    if (confirmDialog != null) {
        ConfirmDialogModal(
            state = confirmDialog!!,
            onDismiss = { vm.dismissConfirmDialog() }
        )
    }
}
