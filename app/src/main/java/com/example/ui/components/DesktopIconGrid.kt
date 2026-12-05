package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DesktopConfig
import com.example.model.DesktopShortcut
import com.example.model.InstalledAppInfo
import com.example.model.ShortcutTarget

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DesktopIconGrid(
    shortcuts: List<DesktopShortcut>,
    installedAppsMap: Map<String, InstalledAppInfo>,
    taskbarPinnedIds: Set<String>,
    selectedShortcutId: String?,
    contextMenuShortcut: DesktopShortcut?,
    config: DesktopConfig,
    onSelectShortcut: (String) -> Unit,
    onOpenShortcut: (DesktopShortcut) -> Unit,
    onLongPressShortcut: (DesktopShortcut) -> Unit,
    onDismissContextMenu: () -> Unit,
    onTogglePinToTaskbar: (String) -> Unit,
    onRemoveFromDesktop: (String) -> Unit,
    onRequestRename: (DesktopShortcut) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val cellWidth = config.iconSizePreset.cellWidthDp.dp
    val iconSize = config.iconSizePreset.iconDp.dp

    LazyHorizontalGrid(
        rows = GridCells.Adaptive(minSize = 86.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxSize()
    ) {
        items(shortcuts, key = { it.id }) { shortcut ->
            val isSelected = selectedShortcutId == shortcut.id
            val isMenuOpen = contextMenuShortcut?.id == shortcut.id

            Box(contentAlignment = Alignment.TopCenter) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(cellWidth)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                            else Color.Transparent
                        )
                        .border(
                            width = if (isSelected) 1.dp else 0.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .combinedClickable(
                            onClick = {
                                if (config.singleTapToOpen) {
                                    onOpenShortcut(shortcut)
                                } else {
                                    onSelectShortcut(shortcut.id)
                                }
                            },
                            onDoubleClick = {
                                onOpenShortcut(shortcut)
                            },
                            onLongClick = {
                                onLongPressShortcut(shortcut)
                            }
                        )
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                        .testTag("desktop_icon_${shortcut.id}")
                ) {
                    ShortcutIconBadge(
                        target = shortcut.target,
                        installedApps = installedAppsMap,
                        size = iconSize,
                        showShortcutArrow = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = shortcut.label,
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 11.5.sp,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.85f),
                                offset = Offset(0f, 1.5f),
                                blurRadius = 4f
                            )
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                DropdownMenu(
                    expanded = isMenuOpen,
                    onDismissRequest = onDismissContextMenu
                ) {
                    DropdownMenuItem(
                        text = { Text("Open") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null) },
                        onClick = { onOpenShortcut(shortcut) }
                    )
                    val isPinnedTaskbar = shortcut.id in taskbarPinnedIds
                    DropdownMenuItem(
                        text = { Text(if (isPinnedTaskbar) "Unpin from Taskbar" else "Pin to Taskbar") },
                        leadingIcon = { Icon(Icons.Rounded.PushPin, contentDescription = null) },
                        onClick = { onTogglePinToTaskbar(shortcut.id) }
                    )
                    DropdownMenuItem(
                        text = { Text("Rename Shortcut") },
                        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                        onClick = { onRequestRename(shortcut) }
                    )
                    if (shortcut.target is ShortcutTarget.AndroidApp) {
                        DropdownMenuItem(
                            text = { Text("App Info") },
                            leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                            onClick = { onOpenAppInfo(shortcut.target.packageName) }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Remove from Desktop") },
                        leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null) },
                        onClick = { onRemoveFromDesktop(shortcut.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun RenameShortcutDialog(
    shortcut: DesktopShortcut,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember(shortcut.id) { mutableStateOf(shortcut.label) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename Shortcut") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                label = { Text("Shortcut label") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(text) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
