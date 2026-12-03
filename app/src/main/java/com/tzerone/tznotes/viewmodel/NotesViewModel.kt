package com.tzerone.tznotes.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tzerone.tznotes.data.HistoryManager
import com.tzerone.tznotes.data.NetworkMonitor
import com.tzerone.tznotes.data.NotesRepository
import com.tzerone.tznotes.data.PreferencesManager
import com.tzerone.tznotes.model.AppSettings
import com.tzerone.tznotes.model.AppView
import com.tzerone.tznotes.model.DownloadFormat
import com.tzerone.tznotes.model.EditorSnapshot
import com.tzerone.tznotes.model.HistoryEntry
import com.tzerone.tznotes.model.Note
import com.tzerone.tznotes.model.NoteLabel
import com.tzerone.tznotes.model.PdfTheme
import com.tzerone.tznotes.model.SortMode
import com.tzerone.tznotes.model.ToastData
import com.tzerone.tznotes.util.AiTextFormatter
import com.tzerone.tznotes.util.NoteExporter
import com.tzerone.tznotes.util.SearchHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

@Immutable
data class ConfirmDialogState(
    val message: String,
    val confirmLabel: String,
    val isDanger: Boolean = true,
    val onConfirm: () -> Unit
)

@Immutable
data class EditorState(
    val isOpen: Boolean = false,
    val editingId: String? = null,
    val isNew: Boolean = false,
    val isCode: Boolean = false,
    val isEditing: Boolean = false,
    val title: String = "",
    val body: String = "",
    val codeTop: String = "",
    val codeMiddle: String = "",
    val codeBottom: String = "",
    val originalTitle: String = "",
    val originalBody: String = "",
    val originalCodeTop: String = "",
    val originalCodeMiddle: String = "",
    val originalCodeBottom: String = "",
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isTrashed: Boolean = false,
    val label: NoteLabel? = null,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val highlightRegex: Regex? = null,
    val activeMatchRange: IntRange? = null,
    val hasTextSelection: Boolean = false
) {
    val wordCount: Int
        get() {
            val content = if (isCode) "$title $codeTop $codeMiddle $codeBottom" else "$title $body"
            val trimmed = content.trim()
            return if (trimmed.isEmpty()) 0 else trimmed.split(Regex("\\s+")).count { it.isNotEmpty() }
        }

    val charCount: Int
        get() = if (isCode) {
            title.length + codeTop.length + codeMiddle.length + codeBottom.length
        } else {
            title.length + body.length
        }

    fun toSnapshot(): EditorSnapshot = EditorSnapshot(
        isCode = isCode,
        title = title,
        body = body,
        codeTop = codeTop,
        codeMiddle = codeMiddle,
        codeBottom = codeBottom
    )
}

class NotesViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = PreferencesManager(app)
    private val historyManager = HistoryManager(app)
    private val networkMonitor = NetworkMonitor(app)
    private val repo = NotesRepository()

    val notes: StateFlow<List<Note>> = repo.notes
    val notesReady: StateFlow<Boolean> = repo.notesReady
    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline

    private val _currentView = MutableStateFlow(AppView.HOME)
    val currentView: StateFlow<AppView> = _currentView.asStateFlow()

    private val _sortMode = MutableStateFlow(prefs.loadSortMode())
    val sortMode: StateFlow<SortMode> = _sortMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _settings = MutableStateFlow(prefs.loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _selectionMode = MutableStateFlow(false)
    val selectionMode: StateFlow<Boolean> = _selectionMode.asStateFlow()

    private val _selectedIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedIds: StateFlow<Set<String>> = _selectedIds.asStateFlow()

    private val _editorState = MutableStateFlow(EditorState())
    val editorState: StateFlow<EditorState> = _editorState.asStateFlow()

    private val _toast = MutableStateFlow<ToastData?>(null)
    val toast: StateFlow<ToastData?> = _toast.asStateFlow()

    private val _confirmDialog = MutableStateFlow<ConfirmDialogState?>(null)
    val confirmDialog: StateFlow<ConfirmDialogState?> = _confirmDialog.asStateFlow()

    // Modal visibility states
    private val _showSettingsModal = MutableStateFlow(false)
    val showSettingsModal: StateFlow<Boolean> = _showSettingsModal.asStateFlow()

    private val _showCreditsModal = MutableStateFlow(false)
    val showCreditsModal: StateFlow<Boolean> = _showCreditsModal.asStateFlow()

    private val _labelTargetId = MutableStateFlow<String?>(null)
    val labelTargetId: StateFlow<String?> = _labelTargetId.asStateFlow()

    private val _historyModalEntries = MutableStateFlow<List<HistoryEntry>?>(null)
    val historyModalEntries: StateFlow<List<HistoryEntry>?> = _historyModalEntries.asStateFlow()

    private val _downloadTargetNote = MutableStateFlow<Note?>(null)
    val downloadTargetNote: StateFlow<Note?> = _downloadTargetNote.asStateFlow()

    private val _showFindReplaceModal = MutableStateFlow(false)
    val showFindReplaceModal: StateFlow<Boolean> = _showFindReplaceModal.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    // Undo / Redo stacks
    private val undoStack = mutableListOf<EditorSnapshot>()
    private val redoStack = mutableListOf<EditorSnapshot>()
    private var undoDebounceJob: Job? = null
    private var toastJob: Job? = null

    private var lastResetAt = 0L
    private var lastRefreshAt = 0L
    private var backExitArmedAt = 0L

    companion object {
        private const val RECENT_EDIT_MS = 24L * 60L * 60L * 1000L
        private const val ACTION_COOLDOWN_MS = 5000L
        private const val MAX_UNDO = 60
    }

    init {
        repo.start()
        viewModelScope.launch {
            repo.syncError.collect { msg ->
                if (msg != null) showToast(msg)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        repo.stop()
        networkMonitor.unregister()
    }

    /* ============================================================
       Filtering & Sorting
       ============================================================ */
    fun visibleNotes(forView: AppView, allNotes: List<Note>, query: String, sort: SortMode): List<Note> {
        val active = allNotes.filter { !it.trashed && !it.archived }
        var list = when (forView) {
            AppView.HOME -> active.filter { !it.isCode }
            AppView.PINNED -> active.filter { it.pinned && !it.isCode }
            AppView.CODE -> active.filter { it.isCode }
            AppView.ARCHIVE -> allNotes.filter { it.archived && !it.trashed }
            AppView.TRASH -> allNotes.filter { it.trashed }
        }
        val q = query.trim().lowercase()
        if (q.isNotEmpty()) {
            list = list.filter { n ->
                (n.title + " " + n.body).lowercase().contains(q)
            }
        }
        return when (sort) {
            SortMode.NEWEST -> list.sortedByDescending { it.createdAt }
            SortMode.OLDEST -> list.sortedBy { it.createdAt }
            SortMode.AZ -> list.sortedBy { alphaKey(it) }
            SortMode.ZA -> list.sortedByDescending { alphaKey(it) }
        }
    }

    fun recentlyEditedNotes(forView: AppView, allNotes: List<Note>, query: String, s: AppSettings): List<Note> {
        if (!s.recentEdited) return emptyList()
        if (forView != AppView.HOME && forView != AppView.PINNED && forView != AppView.CODE) return emptyList()
        val now = System.currentTimeMillis()
        var list = allNotes.filter { !it.trashed && !it.archived }.filter { n ->
            when (forView) {
                AppView.CODE -> n.isCode
                AppView.HOME -> !n.isCode
                AppView.PINNED -> !n.isCode && n.pinned
                else -> false
            }
        }
        val q = query.trim().lowercase()
        if (q.isNotEmpty()) {
            list = list.filter { (it.title + " " + it.body).lowercase().contains(q) }
        }
        return list
            .filter { it.updatedAt > 0L && (now - it.updatedAt) < RECENT_EDIT_MS }
            .sortedByDescending { it.updatedAt }
            .take(2)
    }

    private fun alphaKey(n: Note): String =
        n.title.trim().ifEmpty { n.body.trim() }.lowercase()

    /* ============================================================
       Navigation & Search & Sort
       ============================================================ */
    fun switchView(target: AppView) {
        _currentView.value = target
        _selectionMode.value = false
        _selectedIds.value = emptySet()
        _searchQuery.value = ""
    }

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun setSortMode(mode: SortMode) {
        _sortMode.value = mode
        prefs.saveSortMode(mode)
    }

    fun triggerPullToRefresh() {
        val now = System.currentTimeMillis()
        if (now - lastRefreshAt < ACTION_COOLDOWN_MS) return
        if (!_settings.value.pullToRefresh) return
        lastRefreshAt = now
        _isRefreshing.value = true
        viewModelScope.launch {
            delay(550)
            lastRefreshAt = System.currentTimeMillis()
            _isRefreshing.value = false
            showToast("Notes refreshed")
        }
    }

    /* ============================================================
       Multi-Selection Mode
       ============================================================ */
    fun enterSelectionMode(initialId: String) {
        val v = _currentView.value
        if (v != AppView.HOME && v != AppView.PINNED && v != AppView.CODE) return
        _selectionMode.value = true
        _selectedIds.value = setOf(initialId)
    }

    fun toggleSelection(id: String) {
        val current = _selectedIds.value.toMutableSet()
        if (!current.add(id)) current.remove(id)
        if (current.isEmpty()) exitSelectionMode()
        else _selectedIds.value = current
    }

    fun exitSelectionMode() {
        _selectionMode.value = false
        _selectedIds.value = emptySet()
    }

    fun pinSelected() {
        val ids = _selectedIds.value.toList()
        if (ids.isEmpty()) return
        val allPinned = ids.all { id -> notes.value.firstOrNull { it.id == id }?.pinned == true }
        repo.batchPatch(ids, mapOf("pinned" to !allPinned, "updatedAt" to System.currentTimeMillis()))
        showToast(
            if (allPinned) (if (ids.size > 1) "Notes unpinned" else "Note unpinned")
            else (if (ids.size > 1) "Notes pinned" else "Note pinned")
        )
        exitSelectionMode()
    }

    fun requestDeleteSelected() {
        val ids = _selectedIds.value.toList()
        if (ids.isEmpty()) return
        val msg = if (ids.size > 1) "Move ${ids.size} notes to Trash?" else "Move this note to Trash?"
        _confirmDialog.value = ConfirmDialogState(msg, "Delete", isDanger = true) {
            archiveToTrash(ids)
            exitSelectionMode()
        }
    }

    fun requestArchiveSelected() {
        val ids = _selectedIds.value.toList()
        if (ids.isEmpty()) return
        val msg = if (ids.size > 1) "Move ${ids.size} notes to Archive?" else "Move this note to Archive?"
        _confirmDialog.value = ConfirmDialogState(msg, "Archive", isDanger = false) {
            val wasPinned = ids.filter { id -> notes.value.firstOrNull { it.id == id }?.pinned == true }
            repo.batchPatch(ids, mapOf("archived" to true, "pinned" to false, "updatedAt" to System.currentTimeMillis()))
            showToast(
                message = if (ids.size > 1) "Notes archived" else "Note archived",
                actionLabel = "Undo",
                onAction = {
                    repo.batchPatch(ids, mapOf("archived" to false, "updatedAt" to System.currentTimeMillis()))
                    if (wasPinned.isNotEmpty()) {
                        repo.batchPatch(wasPinned, mapOf("pinned" to true, "updatedAt" to System.currentTimeMillis()))
                    }
                }
            )
            exitSelectionMode()
        }
    }

    /* ============================================================
       Folder Actions
       ============================================================ */
    fun requestUnarchive(id: String) {
        _confirmDialog.value = ConfirmDialogState("Unarchive this note?", "Unarchive", isDanger = false) {
            repo.patchNote(id, mapOf("archived" to false, "updatedAt" to System.currentTimeMillis()))
            showToast("Note restored")
        }
    }

    fun requestRestoreFromTrash(id: String) {
        _confirmDialog.value = ConfirmDialogState("Restore this note from Trash?", "Restore", isDanger = false) {
            repo.patchNote(id, mapOf("trashed" to false, "updatedAt" to System.currentTimeMillis()))
            showToast("Note restored")
        }
    }

    fun requestMoveToTrash(id: String) {
        _confirmDialog.value = ConfirmDialogState("Move this note to Trash?", "Delete", isDanger = true) {
            archiveToTrash(listOf(id))
        }
    }

    fun requestPermanentDelete(ids: List<String>) {
        _confirmDialog.value = ConfirmDialogState(
            "Permanently delete this note? This action cannot be undone.",
            "Delete",
            isDanger = true
        ) {
            permanentlyDelete(ids)
        }
    }

    fun requestEmptyTrash() {
        val ids = notes.value.filter { it.trashed }.map { it.id }
        if (ids.isEmpty()) return
        _confirmDialog.value = ConfirmDialogState(
            "Permanently delete all notes in Trash? This action cannot be undone.",
            "Empty trash",
            isDanger = true
        ) {
            permanentlyDelete(ids)
        }
    }

    private fun archiveToTrash(ids: List<String>) {
        val fromArchive = ids.filter { id -> notes.value.firstOrNull { it.id == id }?.archived == true }
        val fromActive = ids.filter { !fromArchive.contains(it) }
        repo.batchPatch(ids, mapOf("archived" to false, "trashed" to true, "updatedAt" to System.currentTimeMillis()))
        showToast(
            message = "Note moved to Trash",
            actionLabel = "Undo",
            onAction = {
                if (fromArchive.isNotEmpty()) {
                    repo.batchPatch(fromArchive, mapOf("trashed" to false, "archived" to true, "updatedAt" to System.currentTimeMillis()))
                }
                if (fromActive.isNotEmpty()) {
                    repo.batchPatch(fromActive, mapOf("trashed" to false, "archived" to false, "updatedAt" to System.currentTimeMillis()))
                }
            }
        )
    }

    private fun permanentlyDelete(ids: List<String>) {
        repo.batchDelete(ids)
        showToast(if (ids.size > 1) "Notes deleted forever" else "Note deleted forever")
    }

    /* ============================================================
       Editor
       ============================================================ */
    fun openEditor(id: String?) {
        val isNew = id == null
        val note = if (id != null) notes.value.firstOrNull { it.id == id } else null
        val isCode = if (isNew) (_currentView.value == AppView.CODE) else (note?.isCode == true)

        val cTop = if (isCode) (note?.codeTop ?: "") else ""
        var cMid = if (isCode) (note?.codeMiddle ?: "") else ""
        val cBot = if (isCode) (note?.codeBottom ?: "") else ""
        if (isCode && note != null && cTop.isEmpty() && cMid.isEmpty() && cBot.isEmpty() && note.body.isNotEmpty()) {
            cMid = note.body
        }

        val state = EditorState(
            isOpen = true,
            editingId = id,
            isNew = isNew,
            isCode = isCode,
            isEditing = isNew,
            title = note?.title ?: "",
            body = if (isCode) "" else (note?.body ?: ""),
            codeTop = cTop,
            codeMiddle = cMid,
            codeBottom = cBot,
            originalTitle = note?.title ?: "",
            originalBody = note?.body ?: "",
            originalCodeTop = cTop,
            originalCodeMiddle = cMid,
            originalCodeBottom = cBot,
            isPinned = note?.pinned ?: false,
            isArchived = note?.archived ?: false,
            isTrashed = note?.trashed ?: false,
            label = note?.label
        )

        undoStack.clear()
        undoStack.add(state.toSnapshot())
        redoStack.clear()
        undoDebounceJob?.cancel()

        _editorState.value = state.copy(canUndo = false, canRedo = false)
    }

    fun enterEditMode() {
        _editorState.update { it.copy(isEditing = true, highlightRegex = null, activeMatchRange = null) }
    }

    fun setHasTextSelection(hasSelection: Boolean) {
        _editorState.update { it.copy(hasTextSelection = hasSelection) }
    }

    fun updateTitle(value: String) {
        _editorState.update { it.copy(title = value) }
        scheduleUndoSnapshot()
    }

    fun updateBody(value: String) {
        _editorState.update { it.copy(body = value, highlightRegex = null, activeMatchRange = null) }
        scheduleUndoSnapshot()
    }

    fun updateCodeTop(value: String) {
        _editorState.update { it.copy(codeTop = value) }
        scheduleUndoSnapshot()
    }

    fun updateCodeMiddle(value: String) {
        _editorState.update { it.copy(codeMiddle = value) }
        scheduleUndoSnapshot()
    }

    fun updateCodeBottom(value: String) {
        _editorState.update { it.copy(codeBottom = value) }
        scheduleUndoSnapshot()
    }

    fun clearCodeMiddle() {
        pushUndoSnapshot()
        _editorState.update { it.copy(codeMiddle = "") }
        pushUndoSnapshot()
    }

    fun toggleEditorPin() {
        val s = _editorState.value
        val nextPinned = !s.isPinned
        _editorState.update { it.copy(isPinned = nextPinned) }
        if (!s.isNew && s.editingId != null) {
            repo.patchNote(s.editingId, mapOf("pinned" to nextPinned, "updatedAt" to System.currentTimeMillis()))
        }
    }

    fun pasteIntoEditor(clipText: String, targetCodeZone: Int = 1) {
        if (clipText.isEmpty()) return
        val s = _editorState.value
        pushUndoSnapshot()

        if (s.isCode) {
            val updatedMiddle = if (targetCodeZone == 1) clipText else s.codeMiddle
            val next = s.copy(codeMiddle = updatedMiddle)
            _editorState.value = next
            pushUndoSnapshot()
            if (!s.isNew && s.editingId != null) {
                historyManager.saveSnapshot(s.editingId, next.toSnapshot())
                val combined = Note.combineCodeParts(next.codeTop, next.codeMiddle, next.codeBottom)
                repo.patchNote(
                    s.editingId,
                    mapOf("codeMiddle" to updatedMiddle, "body" to combined, "updatedAt" to System.currentTimeMillis())
                )
                _editorState.update { it.copy(originalCodeMiddle = updatedMiddle, originalBody = combined) }
            }
        } else {
            val existing = s.body
            val nextBody = if (existing.isNotEmpty()) "${existing.trimEnd()}\n\n$clipText" else clipText
            val next = s.copy(body = nextBody)
            _editorState.value = next
            pushUndoSnapshot()
            if (!s.isNew && s.editingId != null) {
                historyManager.saveSnapshot(s.editingId, next.toSnapshot())
                repo.patchNote(
                    s.editingId,
                    mapOf("body" to nextBody.trim(), "updatedAt" to System.currentTimeMillis())
                )
                _editorState.update { it.copy(originalBody = nextBody.trim()) }
            }
        }
    }

    fun formatAiText(focusedCodeZone: Int = 1) {
        val s = _editorState.value
        pushUndoSnapshot()
        if (s.isCode) {
            val raw = when (focusedCodeZone) {
                0 -> s.codeTop
                2 -> s.codeBottom
                else -> s.codeMiddle
            }
            val formatted = AiTextFormatter.cleanAIText(raw)
            if (formatted == raw) return
            val next = when (focusedCodeZone) {
                0 -> s.copy(codeTop = formatted)
                2 -> s.copy(codeBottom = formatted)
                else -> s.copy(codeMiddle = formatted)
            }
            _editorState.value = next
            pushUndoSnapshot()
            if (!s.isNew && s.editingId != null) {
                historyManager.saveSnapshot(s.editingId, next.toSnapshot())
                val combined = Note.combineCodeParts(next.codeTop, next.codeMiddle, next.codeBottom)
                repo.patchNote(
                    s.editingId,
                    mapOf(
                        "codeTop" to next.codeTop,
                        "codeMiddle" to next.codeMiddle,
                        "codeBottom" to next.codeBottom,
                        "body" to combined,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                _editorState.update {
                    it.copy(
                        originalCodeTop = next.codeTop,
                        originalCodeMiddle = next.codeMiddle,
                        originalCodeBottom = next.codeBottom,
                        originalBody = combined
                    )
                }
            }
            showToast("Text formatted")
        } else {
            val formatted = AiTextFormatter.cleanAIText(s.body)
            if (formatted == s.body) return
            val next = s.copy(body = formatted, highlightRegex = null, activeMatchRange = null)
            _editorState.value = next
            pushUndoSnapshot()
            if (!s.isNew && s.editingId != null) {
                historyManager.saveSnapshot(s.editingId, next.toSnapshot())
                repo.patchNote(s.editingId, mapOf("body" to formatted, "updatedAt" to System.currentTimeMillis()))
                _editorState.update { it.copy(originalBody = formatted) }
            }
            showToast("Text formatted")
        }
    }

    /* ============================================================
       Undo / Redo
       ============================================================ */
    private fun scheduleUndoSnapshot() {
        undoDebounceJob?.cancel()
        undoDebounceJob = viewModelScope.launch {
            delay(320)
            pushUndoSnapshot()
        }
    }

    fun pushUndoSnapshot() {
        undoDebounceJob?.cancel()
        val snap = _editorState.value.toSnapshot()
        if (undoStack.lastOrNull() == snap) return
        undoStack.add(snap)
        if (undoStack.size > MAX_UNDO) undoStack.removeAt(0)
        redoStack.clear()
        syncUndoRedoFlags()
    }

    fun undo() {
        undoDebounceJob?.cancel()
        if (undoStack.size <= 1) return
        val current = undoStack.removeAt(undoStack.lastIndex)
        redoStack.add(current)
        val prev = undoStack.last()
        applySnapshot(prev)
        if (!_editorState.value.isEditing && !_editorState.value.isCode) {
            _editorState.update { it.copy(isEditing = true) }
        }
    }

    fun redo() {
        undoDebounceJob?.cancel()
        if (redoStack.isEmpty()) return
        val next = redoStack.removeAt(redoStack.lastIndex)
        undoStack.add(next)
        applySnapshot(next)
        if (!_editorState.value.isEditing && !_editorState.value.isCode) {
            _editorState.update { it.copy(isEditing = true) }
        }
    }

    private fun applySnapshot(snap: EditorSnapshot) {
        _editorState.update {
            it.copy(
                title = snap.title,
                body = snap.body,
                codeTop = snap.codeTop,
                codeMiddle = snap.codeMiddle,
                codeBottom = snap.codeBottom,
                highlightRegex = null,
                activeMatchRange = null
            )
        }
        syncUndoRedoFlags()
    }

    private fun syncUndoRedoFlags() {
        _editorState.update {
            it.copy(canUndo = undoStack.size > 1, canRedo = redoStack.isNotEmpty())
        }
    }

    /* ============================================================
       Close & Commit Editor
       ============================================================ */
    fun closeEditor(save: Boolean) {
        if (save) commitEditor()
        undoDebounceJob?.cancel()
        _editorState.value = EditorState(isOpen = false)
    }

    fun commitEditor() {
        val s = _editorState.value
        val title = s.title.trim()

        if (s.isCode) {
            val combined = Note.combineCodeParts(s.codeTop, s.codeMiddle, s.codeBottom)
            if (s.isNew) {
                if (title.isEmpty() && combined.isEmpty()) return
                val ownerUid = repo.currentUid.value
                if (ownerUid == null) {
                    showToast("Still connecting — try again in a moment")
                    return
                }
                val id = UUID.randomUUID().toString()
                val now = System.currentTimeMillis()
                val note = Note(
                    id = id,
                    title = title,
                    body = combined,
                    isCode = true,
                    codeTop = s.codeTop,
                    codeMiddle = s.codeMiddle,
                    codeBottom = s.codeBottom,
                    pinned = s.isPinned,
                    createdAt = now,
                    updatedAt = now,
                    uid = ownerUid
                )
                historyManager.saveSnapshot(id, s.toSnapshot())
                repo.createNote(note)
                return
            }

            val id = s.editingId ?: return
            val changed = title != s.originalTitle ||
                s.codeTop != s.originalCodeTop ||
                s.codeMiddle != s.originalCodeMiddle ||
                s.codeBottom != s.originalCodeBottom
            if (!changed) return

            if (title.isEmpty() && combined.isEmpty()) {
                repo.patchNote(id, mapOf("trashed" to true, "updatedAt" to System.currentTimeMillis()))
                return
            }
            historyManager.saveSnapshot(id, s.toSnapshot())
            repo.patchNote(
                id,
                mapOf(
                    "title" to title,
                    "body" to combined,
                    "isCode" to true,
                    "codeTop" to s.codeTop,
                    "codeMiddle" to s.codeMiddle,
                    "codeBottom" to s.codeBottom,
                    "pinned" to s.isPinned,
                    "updatedAt" to System.currentTimeMillis()
                )
            )
            return
        }

        val body = s.body.trim()
        if (s.isNew) {
            if (title.isEmpty() && body.isEmpty()) return
            val ownerUid = repo.currentUid.value
            if (ownerUid == null) {
                showToast("Still connecting — try again in a moment")
                return
            }
            val id = UUID.randomUUID().toString()
            val now = System.currentTimeMillis()
            val note = Note(
                id = id,
                title = title,
                body = body,
                pinned = s.isPinned,
                createdAt = now,
                updatedAt = now,
                uid = ownerUid
            )
            historyManager.saveSnapshot(id, s.toSnapshot())
            repo.createNote(note)
        } else {
            if (!s.isEditing) return
            val id = s.editingId ?: return
            if (title == s.originalTitle && body == s.originalBody) return
            if (title.isEmpty() && body.isEmpty()) {
                repo.patchNote(id, mapOf("trashed" to true, "updatedAt" to System.currentTimeMillis()))
                return
            }
            historyManager.saveSnapshot(id, s.toSnapshot())
            repo.patchNote(
                id,
                mapOf(
                    "title" to title,
                    "body" to body,
                    "pinned" to s.isPinned,
                    "updatedAt" to System.currentTimeMillis()
                )
            )
        }
    }

    private fun persistNewNoteIfNeeded(): Note? {
        val s = _editorState.value
        if (!s.isNew) return notes.value.firstOrNull { it.id == s.editingId }
        val title = s.title.trim()
        val body = if (s.isCode) Note.combineCodeParts(s.codeTop, s.codeMiddle, s.codeBottom) else s.body.trim()
        if (title.isEmpty() && body.isEmpty()) {
            showToast("Add a title or note first")
            return null
        }
        val ownerUid = repo.currentUid.value
        if (ownerUid == null) {
            showToast("Still connecting — try again in a moment")
            return null
        }
        val id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val note = Note(
            id = id,
            title = title,
            body = body,
            isCode = s.isCode,
            codeTop = if (s.isCode) s.codeTop else "",
            codeMiddle = if (s.isCode) s.codeMiddle else "",
            codeBottom = if (s.isCode) s.codeBottom else "",
            pinned = s.isPinned,
            createdAt = now,
            updatedAt = now,
            uid = ownerUid
        )
        repo.createNote(note)
        historyManager.saveSnapshot(id, s.toSnapshot())
        _editorState.update {
            it.copy(
                editingId = id,
                isNew = false,
                originalTitle = title,
                originalBody = body,
                originalCodeTop = s.codeTop,
                originalCodeMiddle = s.codeMiddle,
                originalCodeBottom = s.codeBottom
            )
        }
        return note
    }

    fun requestEditorArchive() {
        val note = persistNewNoteIfNeeded() ?: return
        val willArchive = !note.archived
        val msg = if (willArchive) "Move this note to Archive?" else "Unarchive this note?"
        val btn = if (willArchive) "Archive" else "Unarchive"
        _confirmDialog.value = ConfirmDialogState(msg, btn, isDanger = false) {
            commitEditor()
            val prevArchived = note.archived
            val prevPinned = note.pinned
            repo.patchNote(
                note.id,
                mapOf(
                    "archived" to willArchive,
                    "pinned" to if (willArchive) false else note.pinned,
                    "updatedAt" to System.currentTimeMillis()
                )
            )
            closeEditor(save = false)
            showToast(
                message = if (willArchive) "Note archived" else "Note unarchived",
                actionLabel = "Undo",
                onAction = {
                    repo.patchNote(
                        note.id,
                        mapOf("archived" to prevArchived, "pinned" to prevPinned, "updatedAt" to System.currentTimeMillis())
                    )
                }
            )
        }
    }

    fun requestEditorDelete() {
        val s = _editorState.value
        if (s.isNew) {
            closeEditor(save = false)
            return
        }
        val id = s.editingId ?: return
        if (_currentView.value == AppView.TRASH) {
            _confirmDialog.value = ConfirmDialogState(
                "Permanently delete this note? This action cannot be undone.",
                "Delete forever",
                isDanger = true
            ) {
                permanentlyDelete(listOf(id))
                closeEditor(save = false)
            }
            return
        }
        _confirmDialog.value = ConfirmDialogState("Move this note to Trash?", "Delete", isDanger = true) {
            val prev = notes.value.firstOrNull { it.id == id }
            repo.patchNote(
                id,
                mapOf("trashed" to true, "archived" to false, "pinned" to false, "updatedAt" to System.currentTimeMillis())
            )
            closeEditor(save = false)
            showToast(
                message = "Note moved to Trash",
                actionLabel = "Undo",
                onAction = {
                    repo.patchNote(
                        id,
                        mapOf(
                            "trashed" to false,
                            "archived" to (prev?.archived ?: false),
                            "pinned" to (prev?.pinned ?: false),
                            "updatedAt" to System.currentTimeMillis()
                        )
                    )
                }
            )
        }
    }

    /* ============================================================
       Modals: Label, History, Download, Find/Replace, Settings, Credits
       ============================================================ */
    fun openLabelPickerFromEditor() {
        val note = persistNewNoteIfNeeded() ?: return
        _labelTargetId.value = note.id
    }

    fun closeLabelPicker() {
        _labelTargetId.value = null
    }

    fun applyLabel(label: NoteLabel?) {
        val id = _labelTargetId.value ?: return
        repo.patchNote(id, mapOf("label" to label?.toMap(), "updatedAt" to System.currentTimeMillis()))
        if (_editorState.value.editingId == id) {
            _editorState.update { it.copy(label = label) }
        }
        _labelTargetId.value = null
        showToast(if (label != null) "Label set: ${label.text}" else "Label removed")
    }

    fun openHistoryFromEditor() {
        val note = persistNewNoteIfNeeded() ?: return
        _historyModalEntries.value = historyManager.getHistory(note.id)
    }

    fun closeHistoryModal() {
        _historyModalEntries.value = null
    }

    fun restoreHistoryEntry(entry: HistoryEntry) {
        val s = _editorState.value
        if (s.editingId != null) {
            historyManager.saveSnapshot(s.editingId, s.toSnapshot())
        }
        pushUndoSnapshot()
        _editorState.update {
            it.copy(
                title = entry.title,
                body = if (s.isCode) "" else entry.body,
                codeTop = if (s.isCode) entry.codeTop else "",
                codeMiddle = if (s.isCode) entry.codeMiddle else "",
                codeBottom = if (s.isCode) entry.codeBottom else "",
                isEditing = true,
                highlightRegex = null,
                activeMatchRange = null
            )
        }
        pushUndoSnapshot()
        _historyModalEntries.value = null
        showToast("Snapshot restored")
    }

    fun openDownloadFromEditor() {
        val stored = persistNewNoteIfNeeded() ?: return
        val s = _editorState.value
        val exportNote = if (s.isOpen && s.editingId == stored.id) {
            stored.copy(
                title = s.title.trim(),
                body = if (s.isCode) Note.combineCodeParts(s.codeTop, s.codeMiddle, s.codeBottom) else s.body.trim(),
                codeTop = s.codeTop,
                codeMiddle = s.codeMiddle,
                codeBottom = s.codeBottom
            )
        } else {
            stored
        }
        _downloadTargetNote.value = exportNote
    }

    fun closeDownloadModal() {
        _downloadTargetNote.value = null
    }

    fun executeDownload(note: Note, format: DownloadFormat, theme: PdfTheme) {
        _downloadTargetNote.value = null
        val ctx = getApplication<Application>()
        if (format == DownloadFormat.TXT) {
            NoteExporter.exportTxtAndShare(ctx, note)
                .onSuccess { showToast("Note exported") }
                .onFailure { showToast("Export failed") }
        } else {
            showToast("Preparing PDF…")
            viewModelScope.launch {
                NoteExporter.exportPdfAndShare(ctx, note, theme)
                    .onFailure { showToast("PDF export failed") }
            }
        }
    }

    fun openFindReplaceModal() {
        _showFindReplaceModal.value = true
    }

    fun closeFindReplaceModal(clearHighlights: Boolean = true) {
        _showFindReplaceModal.value = false
        if (clearHighlights) {
            _editorState.update { it.copy(highlightRegex = null, activeMatchRange = null) }
        }
    }

    fun findInNote(query: String, caseSensitive: Boolean, useRegex: Boolean, wrapAround: Boolean) {
        val compiled = SearchHelper.compileSearchRegex(query, caseSensitive, useRegex)
        if (compiled.isFailure) {
            showToast("Invalid regular expression")
            return
        }
        val re = compiled.getOrNull()
        if (re == null) {
            showToast("Enter a word to search")
            return
        }
        val s = _editorState.value
        val from = (s.activeMatchRange?.last ?: -1) + 1
        val match = SearchHelper.findNextMatch(s.body, re, from, wrapAround)
        if (match == null) {
            showToast("No matching word found")
            return
        }
        _editorState.update { it.copy(highlightRegex = re, activeMatchRange = match) }
        closeFindReplaceModal(clearHighlights = false)
    }

    fun replaceOneInNote(query: String, replacement: String, caseSensitive: Boolean, useRegex: Boolean, wrapAround: Boolean) {
        val compiled = SearchHelper.compileSearchRegex(query, caseSensitive, useRegex)
        if (compiled.isFailure) {
            showToast("Invalid regular expression")
            return
        }
        val re = compiled.getOrNull()
        if (re == null) {
            showToast("Enter a word to search")
            return
        }
        val s = _editorState.value
        val range = s.activeMatchRange ?: SearchHelper.findNextMatch(s.body, re, 0, wrapAround)
        if (range == null) {
            showToast("No matching word found")
            return
        }
        pushUndoSnapshot()
        val updated = s.body.replaceRange(range.first, range.last + 1, replacement)
        _editorState.update {
            it.copy(
                isEditing = true,
                body = updated,
                activeMatchRange = null,
                highlightRegex = null
            )
        }
        pushUndoSnapshot()
        showToast("Replaced")
    }

    fun replaceAllInNote(query: String, replacement: String, caseSensitive: Boolean, useRegex: Boolean) {
        val compiled = SearchHelper.compileSearchRegex(query, caseSensitive, useRegex)
        if (compiled.isFailure) {
            showToast("Invalid regular expression")
            return
        }
        val re = compiled.getOrNull()
        if (re == null) {
            showToast("Enter a word to search")
            return
        }
        val s = _editorState.value
        val count = re.findAll(s.body).count()
        if (count == 0) {
            showToast("No matching word found")
            return
        }
        pushUndoSnapshot()
        val updated = re.replace(s.body) { replacement }
        _editorState.update {
            it.copy(
                isEditing = true,
                body = updated,
                activeMatchRange = null,
                highlightRegex = null
            )
        }
        pushUndoSnapshot()
        showToast(if (count > 1) "$count matches replaced" else "1 match replaced")
    }

    fun openSettingsModal() { _showSettingsModal.value = true }
    fun closeSettingsModal() { _showSettingsModal.value = false }
    fun openCreditsModal() { _showCreditsModal.value = true }
    fun closeCreditsModal() { _showCreditsModal.value = false }

    fun updateSetting(transform: (AppSettings) -> AppSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        prefs.saveSettings(next)
        val enabled = next.enabledSwipeViews()
        val v = _currentView.value
        if ((v == AppView.HOME && !next.navHome) ||
            (v == AppView.PINNED && !next.navPin) ||
            (v == AppView.CODE && !next.navCode)
        ) {
            if (enabled.isNotEmpty()) switchView(enabled.first())
        }
    }

    fun requestResetSettings() {
        val now = System.currentTimeMillis()
        val remaining = ACTION_COOLDOWN_MS - (now - lastResetAt)
        if (remaining > 0) {
            val sec = ((remaining + 999) / 1000).toInt()
            showToast("Please wait ${sec}s before resetting again")
            return
        }
        _confirmDialog.value = ConfirmDialogState(
            "Reset all settings to their default values?",
            "Reset",
            isDanger = true
        ) {
            lastResetAt = System.currentTimeMillis()
            val defaults = AppSettings()
            _settings.value = defaults
            prefs.saveSettings(defaults)
            showToast("Settings restored to defaults")
        }
    }

    fun dismissConfirmDialog() {
        _confirmDialog.value = null
    }

    fun showToast(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
        toastJob?.cancel()
        _toast.value = ToastData(message = message, actionLabel = actionLabel, onAction = onAction)
        toastJob = viewModelScope.launch {
            delay(4200)
            _toast.value = null
        }
    }

    fun dismissToast() {
        toastJob?.cancel()
        _toast.value = null
    }

    /**
     * Hierarchical back handler matching web app behavior.
     * Returns true if back was consumed, false if system should exit the app.
     */
    fun handleBackPress(isDrawerOpen: Boolean, closeDrawer: () -> Unit): Boolean {
        if (_confirmDialog.value != null) { dismissConfirmDialog(); return true }
        if (_historyModalEntries.value != null) { closeHistoryModal(); return true }
        if (_labelTargetId.value != null) { closeLabelPicker(); return true }
        if (_downloadTargetNote.value != null) { closeDownloadModal(); return true }
        if (_showFindReplaceModal.value) { closeFindReplaceModal(); return true }
        if (_showCreditsModal.value) { closeCreditsModal(); return true }
        if (_showSettingsModal.value) { closeSettingsModal(); return true }
        if (isDrawerOpen) { closeDrawer(); return true }
        if (_selectionMode.value) { exitSelectionMode(); return true }
        if (_editorState.value.isOpen) { closeEditor(save = true); return true }
        if (_currentView.value != AppView.HOME) { switchView(AppView.HOME); return true }

        val now = System.currentTimeMillis()
        if (now - backExitArmedAt > 2000L) {
            backExitArmedAt = now
            showToast("Press back again to close")
            return true
        }
        return false
    }
}
