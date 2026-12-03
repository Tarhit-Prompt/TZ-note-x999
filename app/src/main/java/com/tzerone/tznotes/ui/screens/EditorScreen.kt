package com.tzerone.tznotes.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tzerone.tznotes.model.AppSettings
import com.tzerone.tznotes.model.AppView
import com.tzerone.tznotes.model.Note
import com.tzerone.tznotes.ui.components.LabelBadge
import com.tzerone.tznotes.ui.components.TZIconButton
import com.tzerone.tznotes.ui.components.TZIcons
import com.tzerone.tznotes.ui.theme.TZColors
import com.tzerone.tznotes.viewmodel.EditorState
import com.tzerone.tznotes.viewmodel.NotesViewModel

@Composable
fun EditorScreen(
    vm: NotesViewModel,
    state: EditorState,
    settings: AppSettings,
    currentView: AppView,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var menuExpanded by remember { mutableStateOf(false) }
    var focusedCodeZone by remember { mutableIntStateOf(1) }

    val titleFocusRequester = remember { FocusRequester() }
    val bodyFocusRequester = remember { FocusRequester() }
    val codeTopFocusRequester = remember { FocusRequester() }

    LaunchedEffect(state.isOpen, state.isNew) {
        if (state.isOpen && state.isNew) {
            titleFocusRequester.requestFocus()
        }
    }

    val scrollState = rememberScrollState()

    val highlightTransformation = remember(state.highlightRegex) {
        val re = state.highlightRegex
        if (re == null) {
            VisualTransformation.None
        } else {
            VisualTransformation { text ->
                val annotated = buildAnnotatedString {
                    append(text.text)
                    re.findAll(text.text).forEach { match ->
                        if (match.range.first <= match.range.last) {
                            addStyle(
                                SpanStyle(background = TZColors.Accent, color = Color.White),
                                match.range.first,
                                match.range.last + 1
                            )
                        }
                    }
                }
                TransformedText(annotated, OffsetMapping.Identity)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TZColors.Bg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Editor Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TZIconButton(
                    icon = TZIcons.Back,
                    contentDescription = "Back",
                    onClick = { vm.closeEditor(save = true) }
                )
                Spacer(modifier = Modifier.weight(1f))
                TZIconButton(
                    icon = TZIcons.Undo,
                    contentDescription = "Undo",
                    enabled = state.canUndo,
                    onClick = { vm.undo() }
                )
                TZIconButton(
                    icon = TZIcons.Redo,
                    contentDescription = "Redo",
                    enabled = state.canRedo,
                    onClick = { vm.redo() }
                )
                TZIconButton(
                    icon = TZIcons.Search,
                    contentDescription = "Find and replace",
                    onClick = { vm.openFindReplaceModal() }
                )
                if (settings.aiFormat) {
                    TZIconButton(
                        icon = TZIcons.Sparkles,
                        contentDescription = "Format AI text",
                        onClick = { vm.formatAiText(focusedCodeZone) }
                    )
                }
                TZIconButton(
                    icon = TZIcons.Pin,
                    contentDescription = "Pin note",
                    tint = if (state.isPinned) TZColors.Pin else TZColors.Text,
                    onClick = { vm.toggleEditorPin() }
                )
                Box {
                    TZIconButton(
                        icon = TZIcons.MoreVert,
                        contentDescription = "More options",
                        onClick = { menuExpanded = true }
                    )
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = TZColors.BgElevated,
                        border = BorderStroke(1.dp, TZColors.CardBorder),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        EditorMenuItem("Label", TZIcons.Label) {
                            menuExpanded = false
                            vm.openLabelPickerFromEditor()
                        }
                        EditorMenuItem("History", TZIcons.History) {
                            menuExpanded = false
                            vm.openHistoryFromEditor()
                        }
                        EditorMenuItem("Download", TZIcons.Download) {
                            menuExpanded = false
                            vm.openDownloadFromEditor()
                        }
                        if (!state.isTrashed) {
                            EditorMenuItem(
                                text = if (state.isArchived) "Unarchive note" else "Archive note",
                                icon = TZIcons.Archive
                            ) {
                                menuExpanded = false
                                vm.requestEditorArchive()
                            }
                        }
                        EditorMenuItem(
                            text = if (currentView == AppView.TRASH) "Delete forever" else "Delete note",
                            icon = TZIcons.Trash,
                            isDanger = true
                        ) {
                            menuExpanded = false
                            vm.requestEditorDelete()
                        }
                    }
                }
            }

            // Editor Body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(start = 22.dp, end = 22.dp, top = 4.dp, bottom = 96.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (state.label != null) {
                            LabelBadge(
                                label = state.label,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 4.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = if (state.label != null) 110.dp else 0.dp, bottom = 14.dp, top = 4.dp)
                        ) {
                            if (state.title.isEmpty()) {
                                Text(
                                    text = "Title",
                                    color = TZColors.TextFaint,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            BasicTextField(
                                value = state.title,
                                onValueChange = { vm.updateTitle(it) },
                                readOnly = !state.isEditing,
                                textStyle = TextStyle(
                                    color = TZColors.Text,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                cursorBrush = SolidColor(TZColors.AccentStrong),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(titleFocusRequester)
                            )
                        }
                    }

                    HorizontalDivider(color = TZColors.CardBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    if (state.isCode) {
                        // 3-Part Code / Prompt Template Editor
                        CodeZoneField(
                            value = state.codeTop,
                            onValueChange = { vm.updateCodeTop(it) },
                            placeholder = "Header / prefix instructions...",
                            readOnly = !state.isEditing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 76.dp)
                                .focusRequester(codeTopFocusRequester)
                                .onFocusChanged { if (it.isFocused) focusedCodeZone = 0 }
                        )

                        HorizontalDivider(
                            color = TZColors.CardBorder,
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )

                        // Middle Highlighted Zone (always editable for fast paste/edit)
                        var middleFocused by remember { mutableStateOf(false) }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (middleFocused) TZColors.CodeMiddleFocusedBg
                                    else TZColors.CodeMiddleBg
                                )
                                .border(
                                    1.dp,
                                    if (middleFocused) TZColors.CodeMiddleFocusedBorder
                                    else TZColors.CodeMiddleBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(start = 14.dp, end = 38.dp, top = 12.dp, bottom = 12.dp)
                        ) {
                            CodeZoneField(
                                value = state.codeMiddle,
                                onValueChange = { vm.updateCodeMiddle(it) },
                                placeholder = "Tap to paste or edit middle snippet...",
                                readOnly = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 110.dp)
                                    .onFocusChanged {
                                        middleFocused = it.isFocused
                                        if (it.isFocused) focusedCodeZone = 1
                                    }
                            )

                            if (state.codeMiddle.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 28.dp, y = (-4).dp)
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.06f))
                                        .clickable { vm.clearCodeMiddle() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = TZIcons.Trash,
                                        contentDescription = "Clear middle section",
                                        tint = TZColors.TextMuted,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            color = TZColors.CardBorder,
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )

                        CodeZoneField(
                            value = state.codeBottom,
                            onValueChange = { vm.updateCodeBottom(it) },
                            placeholder = "Footer / suffix instructions...",
                            readOnly = !state.isEditing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 76.dp)
                                .onFocusChanged { if (it.isFocused) focusedCodeZone = 2 }
                        )
                    } else {
                        // Standard Note Editor
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 320.dp)
                        ) {
                            if (state.body.isEmpty()) {
                                Text(
                                    text = "Note",
                                    color = TZColors.TextFaint,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 27.sp
                                )
                            }
                            BasicTextField(
                                value = state.body,
                                onValueChange = { vm.updateBody(it) },
                                readOnly = !state.isEditing,
                                visualTransformation = highlightTransformation,
                                textStyle = TextStyle(
                                    color = TZColors.Text,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 27.sp
                                ),
                                cursorBrush = SolidColor(TZColors.AccentStrong),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 320.dp)
                                    .focusRequester(bodyFocusRequester)
                            )
                        }
                    }
                }
            }

            // Word & Character Count Meta Bar
            if (settings.wordCount) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    val wc = state.wordCount
                    val cc = state.charCount
                    Text(
                        text = if (wc == 1) "1 word" else "$wc words",
                        color = TZColors.TextFaint,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(text = "·", color = TZColors.TextFaint.copy(alpha = 0.6f), fontSize = 12.sp)
                    Text(
                        text = if (cc == 1) "1 character" else "$cc characters",
                        color = TZColors.TextFaint,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Read-Only Preview Floating Action Bar (Edit / Paste / Copy)
        val anyFabBtn = settings.fabEdit || settings.fabPaste || settings.fabCopy
        val showFab = !state.isNew && !state.isEditing && !state.hasTextSelection && anyFabBtn

        AnimatedVisibility(
            visible = showFab,
            enter = fadeIn(tween(240)) + slideInVertically(tween(260)) { 24 },
            exit = fadeOut(tween(200)) + slideOutVertically(tween(240)) { 24 },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 52.dp)
        ) {
            Surface(
                color = TZColors.BgElevated,
                shape = CircleShape,
                border = BorderStroke(1.dp, TZColors.CardBorder),
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (settings.fabEdit) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(TZColors.Accent)
                                .clickable {
                                    vm.enterEditMode()
                                    if (state.isCode) codeTopFocusRequester.requestFocus()
                                    else bodyFocusRequester.requestFocus()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = TZIcons.Edit,
                                contentDescription = "Edit note",
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    if (settings.fabPaste) {
                        TZIconButton(
                            icon = TZIcons.Paste,
                            contentDescription = "Paste from clipboard",
                            size = 46.dp,
                            iconSize = 19.dp,
                            onClick = {
                                val clip = clipboard.getText()?.text
                                if (!clip.isNullOrEmpty()) {
                                    vm.pasteIntoEditor(clip, targetCodeZone = 1)
                                }
                            }
                        )
                    }
                    if (settings.fabCopy) {
                        TZIconButton(
                            icon = TZIcons.Copy,
                            contentDescription = "Copy note body",
                            size = 46.dp,
                            iconSize = 19.dp,
                            onClick = {
                                val toCopy = if (state.isCode) {
                                    Note.combineCodeParts(state.codeTop, state.codeMiddle, state.codeBottom)
                                } else {
                                    state.body
                                }
                                clipboard.setText(AnnotatedString(toCopy))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CodeZoneField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    readOnly: Boolean,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                color = TZColors.TextFaint,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 25.5.sp
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            textStyle = TextStyle(
                color = TZColors.Text,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 25.5.sp
            ),
            cursorBrush = SolidColor(TZColors.AccentStrong),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun EditorMenuItem(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isDanger: Boolean = false,
    onClick: () -> Unit
) {
    val fg = if (isDanger) TZColors.Danger else TZColors.Text
    DropdownMenuItem(
        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
                Text(
                    text = text,
                    color = fg,
                    fontSize = 14.sp,
                    fontWeight = if (isDanger) FontWeight.ExtraBold else FontWeight.Medium
                )
            }
        },
        onClick = onClick
    )
}
