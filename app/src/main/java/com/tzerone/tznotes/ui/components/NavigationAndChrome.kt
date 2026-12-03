package com.tzerone.tznotes.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tzerone.tznotes.R
import com.tzerone.tznotes.model.AppSettings
import com.tzerone.tznotes.model.AppView
import com.tzerone.tznotes.model.SortMode
import com.tzerone.tznotes.ui.theme.TZColors

@Composable
fun MainTopBar(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    sortMode: SortMode,
    onSortChange: (SortMode) -> Unit,
    onLogoClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 12.dp, top = 14.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Brand Logo Button
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .clickable(onClick = onLogoClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_brand_mark),
                contentDescription = "Open folders",
                tint = TZColors.Text,
                modifier = Modifier.size(46.dp)
            )
        }

        // Search Pill
        Row(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .clip(CircleShape)
                .background(TZColors.BgElevated)
                .border(1.dp, TZColors.CardBorder, CircleShape)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = TZIcons.Search,
                contentDescription = null,
                tint = TZColors.TextMuted,
                modifier = Modifier.size(18.dp)
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Search notes",
                        color = TZColors.TextMuted,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = TZColors.Text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(TZColors.AccentStrong),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (searchQuery.isNotEmpty()) {
                Icon(
                    imageVector = TZIcons.Close,
                    contentDescription = "Clear search",
                    tint = TZColors.TextMuted,
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .clickable { onSearchChange("") }
                )
            }
        }

        // Sort Dropdown
        Box {
            TZIconButton(
                icon = TZIcons.Sort,
                contentDescription = "Sort notes",
                onClick = { sortMenuExpanded = true }
            )
            DropdownMenu(
                expanded = sortMenuExpanded,
                onDismissRequest = { sortMenuExpanded = false },
                containerColor = TZColors.BgElevated,
                border = BorderStroke(1.dp, TZColors.CardBorder),
                shape = RoundedCornerShape(12.dp)
            ) {
                SortMode.entries.forEach { mode ->
                    val isActive = mode == sortMode
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = mode.label,
                                color = if (isActive) TZColors.AccentStrong else TZColors.Text,
                                fontSize = 13.5.sp,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        onClick = {
                            onSortChange(mode)
                            sortMenuExpanded = false
                        },
                        modifier = Modifier
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isActive) TZColors.AccentWash else Color.Transparent)
                    )
                }
            }
        }

        // Settings
        TZIconButton(
            icon = TZIcons.Settings,
            contentDescription = "Settings",
            onClick = onSettingsClick
        )
    }
}

@Composable
fun SelectionTopBar(
    selectedCount: Int,
    onClose: () -> Unit,
    onPin: () -> Unit,
    onDelete: () -> Unit,
    onArchive: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(TZColors.Bg)
            .padding(start = 8.dp, end = 12.dp, top = 14.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TZIconButton(icon = TZIcons.Close, contentDescription = "Cancel selection", onClick = onClose)
        Text(
            text = if (selectedCount == 1) "1 note selected" else "$selectedCount notes selected",
            color = TZColors.Text,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            TZIconButton(icon = TZIcons.Pin, contentDescription = "Pin selected notes", onClick = onPin)
            TZIconButton(icon = TZIcons.Trash, contentDescription = "Delete selected notes", onClick = onDelete)
            TZIconButton(icon = TZIcons.Archive, contentDescription = "Archive selected notes", onClick = onArchive)
        }
    }
}

@Composable
fun FolderTopBar(
    title: String,
    showEmptyTrash: Boolean,
    onBack: () -> Unit,
    onEmptyTrash: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 12.dp, top = 14.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TZIconButton(icon = TZIcons.Back, contentDescription = "Back to home", onClick = onBack)
        Text(
            text = title,
            color = TZColors.Text,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.weight(1f)
        )
        if (showEmptyTrash) {
            TZActionButton(text = "Empty trash", onClick = onEmptyTrash)
        }
    }
}

@Composable
fun FloatingBottomNav(
    settings: AppSettings,
    currentView: AppView,
    onSelectView: (AppView) -> Unit,
    modifier: Modifier = Modifier
) {
    val anyVisible = settings.navPin || settings.navHome || settings.navCode
    if (!anyVisible) return

    Surface(
        modifier = modifier,
        color = TZColors.BgElevated,
        shape = CircleShape,
        border = BorderStroke(1.dp, TZColors.CardBorder),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (settings.navPin) {
                NavPillButton(
                    icon = TZIcons.Pin,
                    label = "Pinned",
                    active = currentView == AppView.PINNED,
                    onClick = { onSelectView(AppView.PINNED) }
                )
            }
            if (settings.navHome) {
                NavPillButton(
                    icon = TZIcons.Home,
                    label = "Home",
                    active = currentView == AppView.HOME,
                    onClick = { onSelectView(AppView.HOME) }
                )
            }
            if (settings.navCode) {
                NavPillButton(
                    icon = TZIcons.Code,
                    label = "Code",
                    active = currentView == AppView.CODE,
                    onClick = { onSelectView(AppView.CODE) }
                )
            }
        }
    }
}

@Composable
private fun NavPillButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(52.dp)
            .height(42.dp)
            .clip(CircleShape)
            .background(if (active) Color.White.copy(alpha = 0.10f) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) Color.White else TZColors.Text.copy(alpha = 0.5f),
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
fun CreateNoteFab(
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val padStart by animateDpAsState(if (compact) 16.dp else 18.dp, tween(260), label = "fabPadStart")
    val padEnd by animateDpAsState(if (compact) 16.dp else 20.dp, tween(260), label = "fabPadEnd")

    Surface(
        modifier = modifier
            .height(52.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        color = TZColors.Accent,
        shape = CircleShape,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.padding(start = padStart, end = padEnd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = TZIcons.Plus,
                contentDescription = "Create a note",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            AnimatedVisibility(
                visible = !compact,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(140))
            ) {
                Row {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Create a note",
                        color = Color.White,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun TZDrawerSheet(
    currentView: AppView,
    onSelectView: (AppView) -> Unit,
    onClose: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = TZColors.BgElevated,
        drawerContentColor = TZColors.Text,
        modifier = Modifier.width(300.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClose)
                    .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_brand_mark),
                    contentDescription = null,
                    tint = TZColors.Text,
                    modifier = Modifier.size(34.dp)
                )
                Text(
                    text = "TZ Notes",
                    color = TZColors.Text,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.weight(1f)
                )
                TZIconButton(
                    icon = TZIcons.Close,
                    contentDescription = "Close menu",
                    onClick = onClose,
                    tint = TZColors.TextMuted,
                    size = 36.dp,
                    iconSize = 18.dp
                )
            }

            val items = listOf(
                Triple(AppView.HOME, "Notes", TZIcons.Home),
                Triple(AppView.PINNED, "Pinned", TZIcons.Pin),
                Triple(AppView.CODE, "Code", TZIcons.Code),
                Triple(AppView.ARCHIVE, "Archive", TZIcons.Archive),
                Triple(AppView.TRASH, "Trash", TZIcons.Trash)
            )
            items.forEach { (viewItem, label, icon) ->
                val active = currentView == viewItem
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) TZColors.AccentWash else Color.Transparent)
                        .clickable { onSelectView(viewItem) }
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (active) TZColors.AccentStrong else TZColors.TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = label,
                        color = if (active) TZColors.AccentStrong else TZColors.TextMuted,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
