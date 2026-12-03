package com.tzerone.tznotes.ui.modals

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tzerone.tznotes.R
import com.tzerone.tznotes.model.*
import com.tzerone.tznotes.ui.components.LabelBadge
import com.tzerone.tznotes.ui.components.TZActionButton
import com.tzerone.tznotes.ui.components.TZIconButton
import com.tzerone.tznotes.ui.components.TZIcons
import com.tzerone.tznotes.ui.components.parseHexColor
import com.tzerone.tznotes.ui.theme.TZColors
import com.tzerone.tznotes.util.SearchHelper
import com.tzerone.tznotes.viewmodel.ConfirmDialogState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/* ============================================================
   1. Confirm Dialog
   ============================================================ */
@Composable
fun ConfirmDialogModal(
    state: ConfirmDialogState,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = TZColors.BgElevated,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, TZColors.CardBorder),
            modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text(
                    text = state.message,
                    color = TZColors.Text,
                    fontSize = 14.5.sp,
                    lineHeight = 21.sp
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TZActionButton(text = "Cancel", onClick = onDismiss)
                    TZActionButton(
                        text = state.confirmLabel,
                        isDanger = state.isDanger,
                        isPrimary = !state.isDanger,
                        onClick = {
                            onDismiss()
                            state.onConfirm()
                        }
                    )
                }
            }
        }
    }
}

/* ============================================================
   2. Settings Modal
   ============================================================ */
@Composable
fun SettingsModal(
    settings: AppSettings,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onOpenCredits: () -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = TZColors.ModalBg,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, TZColors.ModalBorder),
            modifier = Modifier
                .padding(18.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .heightIn(max = 680.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Settings",
                            color = TZColors.Text,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Customize navigation, editor tools, and workspace behavior.",
                            color = TZColors.TextMuted,
                            fontSize = 12.5.sp,
                            lineHeight = 17.5.sp
                        )
                    }
                    TZIconButton(
                        icon = TZIcons.Close,
                        contentDescription = "Close settings",
                        onClick = onDismiss,
                        size = 36.dp,
                        iconSize = 18.dp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SettingsSection("NAVIGATION BAR") {
                        SettingsToggleRow("Pinned tab", "Show Pinned icon on the left", settings.navPin) { v ->
                            onUpdate { it.copy(navPin = v) }
                        }
                        HorizontalDivider(color = Color(0xFF25262E), thickness = 1.dp)
                        SettingsToggleRow("Home tab", "Show Home icon in the center", settings.navHome) { v ->
                            onUpdate { it.copy(navHome = v) }
                        }
                        HorizontalDivider(color = Color(0xFF25262E), thickness = 1.dp)
                        SettingsToggleRow("Code tab", "Show Code / Prompt icon on the right", settings.navCode) { v ->
                            onUpdate { it.copy(navCode = v) }
                        }
                    }

                    SettingsSection("FLOATING ACTION BAR") {
                        SettingsToggleRow("Edit button", "Show Edit action in note preview", settings.fabEdit) { v ->
                            onUpdate { it.copy(fabEdit = v) }
                        }
                        HorizontalDivider(color = Color(0xFF25262E), thickness = 1.dp)
                        SettingsToggleRow("Paste button", "Show quick Paste button in note preview", settings.fabPaste) { v ->
                            onUpdate { it.copy(fabPaste = v) }
                        }
                        HorizontalDivider(color = Color(0xFF25262E), thickness = 1.dp)
                        SettingsToggleRow("Copy button", "Show Copy action in note preview", settings.fabCopy) { v ->
                            onUpdate { it.copy(fabCopy = v) }
                        }
                    }

                    SettingsSection("EDITOR & WORKSPACE") {
                        SettingsToggleRow("AI Format button", "Show AI text cleanup button in editor header", settings.aiFormat) { v ->
                            onUpdate { it.copy(aiFormat = v) }
                        }
                        HorizontalDivider(color = Color(0xFF25262E), thickness = 1.dp)
                        SettingsToggleRow("Word & character count", "Display live counters below editor", settings.wordCount) { v ->
                            onUpdate { it.copy(wordCount = v) }
                        }
                        HorizontalDivider(color = Color(0xFF25262E), thickness = 1.dp)
                        SettingsToggleRow("Recently Edited", "Show recently edited cards at top", settings.recentEdited) { v ->
                            onUpdate { it.copy(recentEdited = v) }
                        }
                        HorizontalDivider(color = Color(0xFF25262E), thickness = 1.dp)
                        SettingsToggleRow("Swipe navigation", "Swipe horizontally between enabled tabs", settings.swipeNav) { v ->
                            onUpdate { it.copy(swipeNav = v) }
                        }
                        HorizontalDivider(color = Color(0xFF25262E), thickness = 1.dp)
                        SettingsToggleRow("Pull to refresh", "Pull down from top of list to refresh", settings.pullToRefresh) { v ->
                            onUpdate { it.copy(pullToRefresh = v) }
                        }
                    }

                    SettingsSection("ABOUT") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenCredits)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Credits", color = TZColors.Text, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                Text("About TZ Notes and the developer", color = TZColors.TextMuted, fontSize = 11.5.sp)
                            }
                            Icon(
                                imageVector = TZIcons.ChevronRight,
                                contentDescription = null,
                                tint = TZColors.TextFaint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Reset section
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "RESET",
                            color = TZColors.TextFaint,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(TZColors.Card)
                                .border(1.dp, TZColors.Danger.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Reset All Settings", color = TZColors.Text, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    "Restore all toggles, navigation bars, and tool preferences to default.",
                                    color = TZColors.TextMuted,
                                    fontSize = 11.5.sp,
                                    lineHeight = 15.sp
                                )
                            }
                            TZActionButton(text = "Reset", isDanger = true, onClick = onReset)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            color = TZColors.TextFaint,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.9.sp
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(TZColors.Card)
                .border(1.dp, Color(0xFF2B2C35), RoundedCornerShape(14.dp)),
            content = content
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TZColors.Text, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = TZColors.TextMuted, fontSize = 11.5.sp, lineHeight = 15.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = TZColors.Accent,
                uncheckedThumbColor = Color(0xFFD6D7DE),
                uncheckedTrackColor = Color(0xFF2B2C36),
                uncheckedBorderColor = Color(0xFF3A3B46)
            )
        )
    }
}

/* ============================================================
   3. Credits Modal (Settings -> About -> Credits)
   ============================================================ */
@Composable
fun CreditsModal(onDismiss: () -> Unit) {
    val context = LocalContext.current
    fun openUrl(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = TZColors.ModalBg,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, TZColors.ModalBorder),
            modifier = Modifier
                .padding(18.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth()
        ) {
            Box(modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 28.dp, bottom = 20.dp)) {
                TZIconButton(
                    icon = TZIcons.Close,
                    contentDescription = "Close credits",
                    onClick = onDismiss,
                    size = 36.dp,
                    iconSize = 18.dp,
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-16).dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(TZColors.Card)
                            .border(1.dp, TZColors.CardBorder, RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_brand_mark),
                            contentDescription = null,
                            tint = TZColors.Text,
                            modifier = Modifier.size(50.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("TZ Notes", color = TZColors.Text, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)

                    Box(
                        modifier = Modifier
                            .padding(top = 12.dp, bottom = 18.dp)
                            .width(44.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(TZColors.AccentStrong, TZColors.Accent)))
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        CreditsInfoRow("TZ Notes is a fast, private notes and code vault.")
                        CreditsInfoRow("Developed by Tzerone - Tarhit")
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("About TZ Notes", color = TZColors.AccentStrong, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "TZ Notes is a modern notes workspace for writing, organizing and protecting your ideas. Keep notes, code snippets and AI prompts in one place with pins, labels, archive and trash, find and replace, automatic recovery history, and one-tap PDF export. Everything syncs securely across your devices, so your work is always with you.",
                            color = TZColors.TextMuted,
                            fontSize = 13.sp,
                            lineHeight = 21.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .padding(vertical = 16.dp)
                            .width(44.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(TZColors.AccentStrong, TZColors.Accent)))
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SocialChip("FB", Color(0xFF1877F2)) { openUrl("https://www.facebook.com/share/1JNygDgz3Z/") }
                        SocialChip("IG", Color(0xFFDD2A7B)) { openUrl("https://www.instagram.com/tzerone01") }
                        SocialChip("YT", Color(0xFFFF0000)) { openUrl("https://youtube.com/@tzerone01") }
                        SocialChip("TG", Color(0xFF26A5E4)) { openUrl("https://t.me/tzeron01") }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("© TZ Notes - Tzerone", color = TZColors.TextFaint, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun CreditsInfoRow(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(TZColors.Card)
            .border(1.dp, Color(0xFF2B2C35), RoundedCornerShape(15.dp))
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(TZColors.AccentWash),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_brand_mark),
                contentDescription = null,
                tint = TZColors.AccentStrong,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(text, color = TZColors.TextMuted, fontSize = 13.5.sp, lineHeight = 19.sp)
    }
}

@Composable
private fun SocialChip(label: String, brandColor: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(TZColors.Card)
            .border(1.dp, TZColors.CardBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = brandColor, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
    }
}

/* ============================================================
   4. Recovery History Modal (max 6 snapshots)
   ============================================================ */
@Composable
fun HistoryModal(
    entries: List<HistoryEntry>,
    onRestore: (HistoryEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = TZColors.ModalBg,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, TZColors.ModalBorder),
            modifier = Modifier
                .padding(18.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .heightIn(max = 660.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recovery History",
                        color = TZColors.Text,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    TZIconButton(icon = TZIcons.Close, contentDescription = "Close history", onClick = onDismiss, size = 36.dp, iconSize = 18.dp)
                }
                Spacer(modifier = Modifier.height(14.dp))

                if (entries.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(TZColors.Card)
                            .border(1.dp, Color(0xFF2B2C35), RoundedCornerShape(14.dp))
                            .padding(horizontal = 16.dp, vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No recovery snapshots yet for this note. Snapshots are saved automatically when you edit, format, paste, or save.",
                            color = TZColors.TextMuted,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        entries.forEach { entry ->
                            val timeLabel = remember(entry.ts) {
                                if (entry.ts > 0L) formatter.format(Date(entry.ts)) else "Saved snapshot"
                            }
                            val previewText = remember(entry) {
                                if (entry.isCode) {
                                    Note.combineCodeParts(entry.codeTop, entry.codeMiddle, entry.codeBottom)
                                        .ifEmpty { entry.body }
                                        .ifEmpty { "(Empty)" }
                                } else {
                                    entry.body.ifEmpty { "(Empty)" }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(TZColors.Card)
                                    .border(1.dp, Color(0xFF2D2E37), RoundedCornerShape(14.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(TZColors.AccentWash)
                                            .border(1.dp, TZColors.AccentStrong.copy(alpha = 0.4f), CircleShape)
                                            .padding(horizontal = 9.dp, vertical = 3.dp)
                                    ) {
                                        Text(timeLabel, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    TZActionButton(text = "Restore", onClick = { onRestore(entry) })
                                }

                                if (entry.title.isNotEmpty()) {
                                    Text(
                                        text = entry.title,
                                        color = TZColors.Text,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Text(
                                    text = previewText,
                                    color = TZColors.TextMuted,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF121318))
                                        .border(1.dp, Color(0xFF262730), RoundedCornerShape(10.dp))
                                        .padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/* ============================================================
   5. Label Picker Modal + HSV Color Picker Modal
   ============================================================ */
@Composable
fun LabelPickerModal(
    currentLabel: NoteLabel?,
    onApply: (NoteLabel?) -> Unit,
    onShowToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var showCustom by remember { mutableStateOf(false) }
    var customText by remember { mutableStateOf(if (currentLabel?.type == "custom") currentLabel.text else "") }
    var customHex by remember {
        mutableStateOf(
            if (currentLabel != null && Regex("^#[0-9a-fA-F]{6}$").matches(currentLabel.border))
                currentLabel.border
            else "#8B5CF6"
        )
    }
    var showColorPicker by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = TZColors.ModalBg,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, TZColors.ModalBorder),
            modifier = Modifier
                .padding(18.dp)
                .widthIn(max = 390.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Label note", color = TZColors.Text, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            "Choose a priority or create your own label.",
                            color = TZColors.TextMuted,
                            fontSize = 12.5.sp
                        )
                    }
                    TZIconButton(icon = TZIcons.Close, contentDescription = "Close", onClick = onDismiss, size = 36.dp, iconSize = 18.dp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                val options = listOf(
                    Triple("none", "None", "Remove current label"),
                    Triple("ultra", "Ultra", "Yellow accent"),
                    Triple("high", "High", "Red accent"),
                    Triple("medium", "Medium", "Blue accent"),
                    Triple("low", "Low", "Green accent"),
                    Triple("custom", "Custom", "Own text & color")
                )

                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    options.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { (type, title, sub) ->
                                val isCurrent = when (type) {
                                    "none" -> currentLabel == null
                                    "custom" -> showCustom || currentLabel?.type == "custom"
                                    else -> currentLabel?.type == type
                                }
                                LabelOptionCard(
                                    type = type,
                                    title = title,
                                    subtitle = sub,
                                    isCurrent = isCurrent,
                                    onClick = {
                                        if (type == "custom") {
                                            showCustom = true
                                        } else {
                                            onApply(NoteLabel.forType(type))
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                if (showCustom) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF111217))
                            .border(1.dp, Color(0xFF2C2D36), RoundedCornerShape(16.dp))
                            .padding(15.dp)
                    ) {
                        Text("Label text", color = TZColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(TZColors.InputBg)
                                .border(1.dp, Color(0xFF2C2D36), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (customText.isEmpty()) {
                                Text("e.g. Work, Ideas, Urgent", color = TZColors.TextFaint, fontSize = 14.sp)
                            }
                            BasicTextField(
                                value = customText,
                                onValueChange = { if (it.length <= 32) customText = it },
                                singleLine = true,
                                textStyle = TextStyle(color = TZColors.Text, fontSize = 14.sp),
                                cursorBrush = SolidColor(TZColors.AccentStrong),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.width(78.dp)) {
                                Text("Accent color", color = TZColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .width(78.dp)
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(TZColors.InputBg)
                                        .border(1.dp, Color(0xFF2C2D36), RoundedCornerShape(10.dp))
                                        .clickable { showColorPicker = true }
                                        .padding(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(parseHexColor(customHex))
                                    )
                                }
                            }

                            LabelBadge(
                                label = NoteLabel(
                                    type = "custom",
                                    text = customText.trim().ifEmpty { "Preview" },
                                    border = customHex
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                        ) {
                            TZActionButton(text = "Back", onClick = { showCustom = false })
                            TZActionButton(
                                text = "Apply label",
                                isPrimary = true,
                                onClick = {
                                    val t = customText.trim().take(32)
                                    if (t.isEmpty()) {
                                        onShowToast("Enter custom label text")
                                    } else {
                                        onApply(
                                            NoteLabel(
                                                type = "custom",
                                                text = t,
                                                color = "#FFFFFF",
                                                background = customHex,
                                                border = customHex
                                            )
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showColorPicker) {
        ColorPickerModal(
            initialHex = customHex,
            onSet = { hex ->
                customHex = hex
                showColorPicker = false
            },
            onDismiss = { showColorPicker = false }
        )
    }
}

@Composable
private fun LabelOptionCard(
    type: String,
    title: String,
    subtitle: String,
    isCurrent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (swatchText, swatchBg, swatchFg, swatchBorder) = when (type) {
        "ultra" -> listOf("U", TZColors.LabelUltraBg, Color(0xFFFFF4CC), TZColors.LabelUltraBorder)
        "high" -> listOf("H", TZColors.LabelHighBg, Color(0xFFFFE7E8), TZColors.LabelHighBorder)
        "medium" -> listOf("M", TZColors.LabelMediumBg, Color(0xFFE7EDFF), TZColors.LabelMediumBorder)
        "low" -> listOf("L", TZColors.LabelLowBg, Color(0xFFDDFBEA), TZColors.LabelLowBorder)
        "custom" -> listOf("Aa", TZColors.LabelCustomDefaultBg, Color.White, TZColors.LabelCustomDefaultBorder)
        else -> listOf("×", Color(0xFF25262D), TZColors.TextMuted, Color(0xFF3A3B45))
    }

    Row(
        modifier = modifier
            .heightIn(min = 74.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(TZColors.Card)
            .border(
                width = if (isCurrent) 1.5.dp else 1.dp,
                color = if (isCurrent) TZColors.AccentStrong else Color(0xFF2D2E37),
                shape = RoundedCornerShape(13.dp)
            )
            .clickable(onClick = onClick)
            .padding(11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(swatchBg as Color)
                .border(1.dp, swatchBorder as Color, RoundedCornerShape(9.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(swatchText as String, color = swatchFg as Color, fontSize = 13.sp, fontWeight = FontWeight.Black)
        }
        Column {
            Text(title, color = TZColors.Text, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = TZColors.TextMuted, fontSize = 10.5.sp, lineHeight = 13.sp)
        }
    }
}

@Composable
fun ColorPickerModal(
    initialHex: String,
    onSet: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val initialHsv = remember(initialHex) {
        val arr = FloatArray(3)
        try {
            AndroidColor.colorToHSV(AndroidColor.parseColor(initialHex), arr)
        } catch (_: Exception) {
            arr[0] = 262f; arr[1] = 0.63f; arr[2] = 0.96f
        }
        arr
    }
    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var sat by remember { mutableFloatStateOf(initialHsv[1]) }
    var value by remember { mutableFloatStateOf(initialHsv[2]) }

    val currentColor = Color.hsv(hue, sat, value)
    val hexString = remember(hue, sat, value) {
        val intColor = AndroidColor.HSVToColor(floatArrayOf(hue, sat, value))
        String.format("#%06X", 0xFFFFFF and intColor)
    }
    var hexInput by remember(hexString) { mutableStateOf(hexString.removePrefix("#")) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = TZColors.ModalBg,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, TZColors.ModalBorder),
            modifier = Modifier.widthIn(max = 340.dp).fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Select color", color = TZColors.Text, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(14.dp))

                // SV Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF2C2D36), RoundedCornerShape(12.dp))
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                sat = (offset.x / size.width).coerceIn(0f, 1f)
                                value = 1f - (offset.y / size.height).coerceIn(0f, 1f)
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                sat = (change.position.x / size.width).coerceIn(0f, 1f)
                                value = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(color = Color.hsv(hue, 1f, 1f))
                        drawRect(brush = Brush.horizontalGradient(listOf(Color.White, Color.Transparent)))
                        drawRect(brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
                        val cx = sat * size.width
                        val cy = (1f - value) * size.height
                        drawCircle(color = Color.Black.copy(alpha = 0.4f), radius = 10.dp.toPx(), center = Offset(cx, cy))
                        drawCircle(
                            color = Color.White,
                            radius = 9.dp.toPx(),
                            center = Offset(cx, cy),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Hue Slider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                hue = ((offset.x / size.width).coerceIn(0f, 1f)) * 360f
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                hue = ((change.position.x / size.width).coerceIn(0f, 1f)) * 360f
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(16.dp).clip(CircleShape)) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    Color.Red, Color.Yellow, Color.Green,
                                    Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                                )
                            )
                        )
                    }
                    Canvas(modifier = Modifier.fillMaxWidth().height(22.dp)) {
                        val tx = (hue / 360f) * size.width
                        drawCircle(color = Color.White, radius = 11.dp.toPx(), center = Offset(tx, size.height / 2))
                        drawCircle(
                            color = TZColors.ModalBg,
                            radius = 11.dp.toPx(),
                            center = Offset(tx, size.height / 2),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Preview + Hex Input
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(currentColor)
                            .border(1.dp, Color(0xFF2C2D36), RoundedCornerShape(10.dp))
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(TZColors.InputBg)
                            .border(1.dp, Color(0xFF2C2D36), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("#", color = TZColors.TextMuted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        BasicTextField(
                            value = hexInput,
                            onValueChange = { raw ->
                                val clean = raw.uppercase().filter { it in "0123456789ABCDEF" }.take(6)
                                hexInput = clean
                                if (clean.length == 6) {
                                    try {
                                        val hsv = FloatArray(3)
                                        AndroidColor.colorToHSV(AndroidColor.parseColor("#$clean"), hsv)
                                        hue = hsv[0]; sat = hsv[1]; value = hsv[2]
                                    } catch (_: Exception) {
                                    }
                                }
                            },
                            singleLine = true,
                            textStyle = TextStyle(color = TZColors.Text, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                            cursorBrush = SolidColor(TZColors.AccentStrong),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TZColors.ColorPresets.forEach { preset ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(preset)
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(9.dp))
                                .clickable {
                                    val hsv = FloatArray(3)
                                    AndroidColor.colorToHSV(
                                        AndroidColor.argb(
                                            255,
                                            (preset.red * 255).toInt(),
                                            (preset.green * 255).toInt(),
                                            (preset.blue * 255).toInt()
                                        ),
                                        hsv
                                    )
                                    hue = hsv[0]; sat = hsv[1]; value = hsv[2]
                                }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TZActionButton(text = "Cancel", onClick = onDismiss)
                    TZActionButton(text = "Set", isPrimary = true, onClick = { onSet(hexString) })
                }
            }
        }
    }
}

/* ============================================================
   6. Download Modal
   ============================================================ */
@Composable
fun DownloadModal(
    note: Note,
    onDownload: (Note, DownloadFormat, PdfTheme) -> Unit,
    onDismiss: () -> Unit
) {
    var format by remember { mutableStateOf(DownloadFormat.PDF) }
    var theme by remember { mutableStateOf(PdfTheme.DARK) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = TZColors.ModalBg,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, TZColors.ModalBorder),
            modifier = Modifier
                .padding(18.dp)
                .widthIn(max = 390.dp)
                .fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Download note", color = TZColors.Text, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(5.dp))
                        Text("Choose a format and style before downloading.", color = TZColors.TextMuted, fontSize = 12.5.sp)
                    }
                    TZIconButton(icon = TZIcons.Close, contentDescription = "Close", onClick = onDismiss, size = 36.dp, iconSize = 18.dp)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Format", color = TZColors.TextMuted, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(9.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                    DownloadTileButton(
                        label = "PDF",
                        selected = format == DownloadFormat.PDF,
                        onClick = { format = DownloadFormat.PDF },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(TZIcons.Download, contentDescription = null, tint = if (format == DownloadFormat.PDF) TZColors.Text else TZColors.TextMuted, modifier = Modifier.size(22.dp))
                    }
                    DownloadTileButton(
                        label = "Text (.txt)",
                        selected = format == DownloadFormat.TXT,
                        onClick = { format = DownloadFormat.TXT },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(TZIcons.Copy, contentDescription = null, tint = if (format == DownloadFormat.TXT) TZColors.Text else TZColors.TextMuted, modifier = Modifier.size(22.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (format == DownloadFormat.PDF) {
                    Text("PDF theme", color = TZColors.TextMuted, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(9.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                        DownloadTileButton(
                            label = "Light",
                            selected = theme == PdfTheme.LIGHT,
                            onClick = { theme = PdfTheme.LIGHT },
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 26.dp, height = 18.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color(0xFFF4F4F6))
                                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(5.dp))
                            )
                        }
                        DownloadTileButton(
                            label = "Dark",
                            selected = theme == PdfTheme.DARK,
                            onClick = { theme = PdfTheme.DARK },
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 26.dp, height = 18.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(TZColors.Bg)
                                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(5.dp))
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(13.dp))
                            .background(TZColors.Card)
                            .border(1.dp, Color(0xFF2D2E37), RoundedCornerShape(13.dp))
                            .padding(14.dp)
                    ) {
                        Text("Plain text export", color = TZColors.TextMuted, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            "Exports a clean UTF-8 .txt file containing your note title, label, and body content—ready for quick sharing or editing in any text editor.",
                            color = TZColors.TextMuted,
                            fontSize = 12.sp,
                            lineHeight = 17.5.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TZActionButton(text = "Cancel", onClick = onDismiss)
                    TZActionButton(text = "Download", isPrimary = true, onClick = { onDownload(note, format, theme) })
                }
            }
        }
    }
}

@Composable
private fun DownloadTileButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(TZColors.Card)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) TZColors.AccentStrong else Color(0xFF2D2E37),
                shape = RoundedCornerShape(13.dp)
            )
            .clickable(onClick = onClick)
            .padding(11.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterVertically)
    ) {
        iconContent()
        Text(
            text = label,
            color = if (selected) TZColors.Text else TZColors.TextMuted,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/* ============================================================
   7. Find & Replace Modal
   ============================================================ */
@Composable
fun FindReplaceModal(
    bodyText: String,
    onSearch: (query: String, caseSensitive: Boolean, useRegex: Boolean, wrapAround: Boolean) -> Unit,
    onReplace: (query: String, replacement: String, caseSensitive: Boolean, useRegex: Boolean, wrapAround: Boolean) -> Unit,
    onReplaceAll: (query: String, replacement: String, caseSensitive: Boolean, useRegex: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var replacement by remember { mutableStateOf("") }
    var caseSensitive by remember { mutableStateOf(false) }
    var useRegex by remember { mutableStateOf(false) }
    var wrapAround by remember { mutableStateOf(true) }

    val suggestions = remember(bodyText, query, caseSensitive) {
        SearchHelper.buildSuggestions(bodyText, query, caseSensitive)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = TZColors.BgElevated,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, TZColors.CardBorder),
            modifier = Modifier
                .padding(20.dp)
                .widthIn(max = 400.dp)
                .fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Find & Replace",
                        color = TZColors.Text,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    TZIconButton(icon = TZIcons.Close, contentDescription = "Close", onClick = onDismiss, size = 36.dp, iconSize = 18.dp)
                }
                Spacer(modifier = Modifier.height(14.dp))

                // Search input
                ModalPillInput(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "Search in note",
                    icon = TZIcons.Search
                )

                // Word frequency suggestion chips
                if (suggestions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        suggestions.forEach { item ->
                            val activeKey = if (caseSensitive) query.trim() else query.trim().lowercase()
                            val isActive = item.key == activeKey
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isActive) TZColors.Accent else TZColors.AccentWash)
                                    .border(1.dp, TZColors.Accent.copy(alpha = 0.45f), CircleShape)
                                    .clickable { query = item.word }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(item.word, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = if (isActive) 0.22f else 0.16f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("${item.count}", color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Replace input
                ModalPillInput(
                    value = replacement,
                    onValueChange = { replacement = it },
                    placeholder = "Replace with",
                    icon = TZIcons.Edit
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SearchCheckRow("Case sensitive", caseSensitive) { caseSensitive = it }
                    SearchCheckRow("Regular expression", useRegex) { useRegex = it }
                    SearchCheckRow("Wrap around", wrapAround) { wrapAround = it }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = TZColors.CardBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TZActionButton(text = "Replace") {
                            onReplace(query, replacement, caseSensitive, useRegex, wrapAround)
                        }
                        TZActionButton(text = "Replace All") {
                            onReplaceAll(query, replacement, caseSensitive, useRegex)
                        }
                    }
                    TZActionButton(text = "Search", isPrimary = true) {
                        onSearch(query, caseSensitive, useRegex, wrapAround)
                    }
                }
            }
        }
    }
}

@Composable
private fun ModalPillInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(CircleShape)
            .background(TZColors.Bg)
            .border(1.dp, TZColors.CardBorder, CircleShape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = TZColors.TextMuted, modifier = Modifier.size(18.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(placeholder, color = TZColors.TextMuted, fontSize = 15.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = TZColors.Text, fontSize = 15.sp),
                cursorBrush = SolidColor(TZColors.AccentStrong),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SearchCheckRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = TZColors.Accent,
                uncheckedColor = TZColors.CardBorder,
                checkmarkColor = Color.White
            ),
            modifier = Modifier.size(20.dp)
        )
        Text(label, color = TZColors.Text, fontSize = 14.sp)
    }
}
