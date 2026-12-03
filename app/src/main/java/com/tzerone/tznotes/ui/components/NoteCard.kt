package com.tzerone.tznotes.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tzerone.tznotes.model.AppView
import com.tzerone.tznotes.model.Note
import com.tzerone.tznotes.ui.theme.TZColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NoteCard(
    note: Note,
    currentView: AppView,
    isSelected: Boolean,
    isSelectingMode: Boolean,
    isRecentCard: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onPrimaryFolderAction: (() -> Unit)? = null,
    onSecondaryFolderAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = tween(120),
        label = "cardScale"
    )

    val inFolder = currentView == AppView.ARCHIVE || currentView == AppView.TRASH
    val showPin = note.pinned && currentView != AppView.PINNED && !isSelectingMode
    val preview = remember(note.id, note.body, note.isCode, note.codeTop, note.codeMiddle, note.codeBottom) {
        val raw = note.previewBody()
        if (raw.length > 700) raw.take(700) else raw
    }

    val shape = RoundedCornerShape(18.dp)
    val bgColor = if (pressed) TZColors.CardHover else TZColors.Card
    val borderColor = when {
        isSelected -> TZColors.AccentStrong
        pressed -> Color(0xFF34353F)
        else -> TZColors.CardBorder
    }
    val borderWidth = if (isSelected) 2.dp else 1.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(if (isRecentCard) Modifier.heightIn(max = 148.dp) else Modifier)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(bgColor)
            .border(borderWidth, borderColor, shape)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = {
                    if (!inFolder && !isRecentCard) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick()
                    }
                }
            )
            .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 12.dp)
    ) {
        // Top-right badges row (Pin + Label)
        if (showPin || note.label != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (showPin) {
                    Icon(
                        imageVector = TZIcons.Pin,
                        contentDescription = "Pinned",
                        tint = TZColors.Pin,
                        modifier = Modifier.size(15.dp)
                    )
                }
                if (note.label != null) {
                    LabelBadge(label = note.label)
                }
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            if (note.title.isNotEmpty()) {
                Text(
                    text = note.title,
                    color = TZColors.Text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 19.5.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = if (showPin || note.label != null) 78.dp else 0.dp, bottom = 6.dp)
                )
            }

            if (preview.isNotEmpty()) {
                Text(
                    text = preview,
                    color = TZColors.TextMuted,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 21.sp,
                    maxLines = if (isRecentCard) 4 else 8,
                    overflow = TextOverflow.Ellipsis
                )
            } else if (note.title.isEmpty()) {
                Text(
                    text = "Empty note",
                    color = TZColors.TextFaint,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Normal
                )
            }

            if (inFolder && !isRecentCard && onPrimaryFolderAction != null && onSecondaryFolderAction != null) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = TZColors.CardBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FolderCardButton(
                        label = if (currentView == AppView.ARCHIVE) "Unarchive" else "Restore",
                        icon = TZIcons.Restore,
                        isRestore = true,
                        isDanger = false,
                        onClick = onPrimaryFolderAction,
                        modifier = Modifier.weight(1f)
                    )
                    FolderCardButton(
                        label = "Delete",
                        icon = TZIcons.Trash,
                        isRestore = false,
                        isDanger = true,
                        onClick = onSecondaryFolderAction,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FolderCardButton(
    label: String,
    icon: ImageVector,
    isRestore: Boolean,
    isDanger: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when {
        isRestore -> TZColors.SuccessWash
        isDanger -> TZColors.DangerWash
        else -> Color.Transparent
    }
    val fg = when {
        isRestore -> TZColors.Success
        isDanger -> TZColors.Danger
        else -> TZColors.TextMuted
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            color = fg,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}
