package com.tzerone.tznotes.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import com.tzerone.tznotes.model.NoteLabel
import com.tzerone.tznotes.model.ToastData
import com.tzerone.tznotes.ui.theme.TZColors

fun parseHexColor(hex: String?, fallback: Color = TZColors.LabelCustomDefaultBorder): Color {
    if (hex.isNullOrBlank()) return fallback
    return try {
        Color(AndroidColor.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}

@Composable
fun TZIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = TZColors.Text,
    size: Dp = 42.dp,
    iconSize: Dp = 21.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.88f else 1f,
        animationSpec = tween(110),
        label = "iconScale"
    )
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.3f
            }
            .clip(CircleShape)
            .background(if (pressed && enabled) Color.White.copy(alpha = 0.09f) else Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun TZActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDanger: Boolean = false,
    isPrimary: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(90),
        label = "btnScale"
    )

    val bgBrush = when {
        isPrimary -> Brush.verticalGradient(listOf(TZColors.AccentStrong, TZColors.Accent))
        isDanger -> Brush.verticalGradient(listOf(TZColors.BgElevated, TZColors.BgElevated))
        else -> Brush.verticalGradient(listOf(TZColors.BgElevated, TZColors.BgElevated))
    }
    val borderColor = when {
        isPrimary -> Color(0x8C96A7FF)
        isDanger -> TZColors.Danger.copy(alpha = 0.35f)
        else -> TZColors.CardBorder
    }
    val textColor = when {
        isPrimary -> Color.White
        isDanger -> TZColors.Danger
        else -> TZColors.Text
    }

    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(10.dp))
            .background(bgBrush)
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun LabelBadge(
    label: NoteLabel,
    modifier: Modifier = Modifier
) {
    val borderColor = parseHexColor(label.border)
    val bgColor = borderColor.copy(alpha = 0.18f)
    Box(
        modifier = modifier
            .heightIn(min = 24.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, borderColor, CircleShape)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label.text,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            letterSpacing = 0.2.sp
        )
    }
}

@Composable
fun SyncStatusPill(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(260)) + slideInVertically(tween(260)) { -it },
        exit = fadeOut(tween(260)) + slideOutVertically(tween(260)) { -it },
        modifier = modifier
    ) {
        Surface(
            color = TZColors.ToastBg,
            shape = CircleShape,
            border = BorderStroke(1.dp, TZColors.CardBorder),
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier.padding(start = 10.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(TZColors.Pin)
                )
                Text(
                    text = "Offline — notes are saved on this device",
                    color = TZColors.Text,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun TZToast(
    toast: ToastData?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = toast != null,
        enter = fadeIn(tween(250)) + slideInVertically(tween(250)) { it / 2 },
        exit = fadeOut(tween(250)) + slideOutVertically(tween(250)) { it / 2 },
        modifier = modifier
    ) {
        if (toast != null) {
            Surface(
                color = TZColors.ToastBg,
                shape = RoundedCornerShape(12.dp),
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = toast.message,
                        color = TZColors.Text,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (toast.actionLabel != null && toast.onAction != null) {
                        Text(
                            text = toast.actionLabel,
                            color = TZColors.AccentStrong,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                toast.onAction.invoke()
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }
}
