package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DesktopConfig
import com.example.model.InstalledAppInfo
import com.example.model.PcAppType

private enum class StartTab(val label: String) {
    PINNED("Pinned"),
    ALL_APPS("All Apps")
}

private enum class AppFilter(val label: String) {
    ALL("All"),
    PC("PC Suite"),
    ANDROID("Android")
}

@Composable
fun StartMenuOverlay(
    config: DesktopConfig,
    installedApps: List<InstalledAppInfo>,
    hiddenPackages: Set<String>,
    desktopPinnedIds: Set<String>,
    taskbarPinnedIds: Set<String>,
    onOpenPcApp: (PcAppType) -> Unit,
    onLaunchAndroidApp: (String) -> Unit,
    onTogglePinDesktop: (String) -> Unit,
    onTogglePinTaskbar: (String) -> Unit,
    onLockDesktop: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var activeTab by remember { mutableStateOf(StartTab.PINNED) }
    var filter by remember { mutableStateOf(AppFilter.ALL) }

    val visibleAndroidApps = remember(installedApps, hiddenPackages) {
        installedApps.filterNot { it.packageName in hiddenPackages }
    }

    val filteredPcApps = remember(query) {
        PcAppType.entries
            .filter { it.isUserLaunchableTool }
            .filter {
                query.isBlank() ||
                    it.title.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true)
            }
    }

    val filteredAndroidApps = remember(visibleAndroidApps, query) {
        visibleAndroidApps.filter {
            query.isBlank() ||
                it.label.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
        }
    }

    Box(
        modifier = modifier
            .widthIn(max = 540.dp)
            .fillMaxWidth()
            .fillMaxHeight(0.88f)
            .heightIn(max = 430.dp)
            .testTag("start_menu_panel")
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = (config.glassOpacity + 0.08f).coerceAtMost(0.98f)),
            tonalElevation = 14.dp,
            modifier = Modifier
                .fillMaxSize()
                .shadow(20.dp, RoundedCornerShape(18.dp))
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                    RoundedCornerShape(18.dp)
                )
        ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search Box
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    if (it.isNotBlank()) activeTab = StartTab.ALL_APPS
                },
                placeholder = { Text("Search PC tools, apps, and settings...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("start_menu_search")
            )

            // Tab Header
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                StartTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.label) }
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                if (activeTab == StartTab.ALL_APPS) {
                    AppFilter.entries.forEach { f ->
                        FilterChip(
                            selected = filter == f,
                            onClick = { filter = f },
                            label = { Text(f.label) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Main Content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                if (activeTab == StartTab.PINNED && query.isBlank()) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 92.dp),
                        contentPadding = PaddingValues(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("start_pinned_grid")
                    ) {
                        items(PcAppType.entries.filter { it.isUserLaunchableTool }, key = { it.name }) { pcApp ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onOpenPcApp(pcApp) }
                                    .padding(vertical = 10.dp, horizontal = 6.dp)
                                    .testTag("start_pc_${pcApp.name}")
                            ) {
                                PcAppBadge(appType = pcApp, size = 44.dp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = pcApp.shortLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        items(visibleAndroidApps.take(12), key = { it.packageName }) { app ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onLaunchAndroidApp(app.packageName) }
                                    .padding(vertical = 10.dp, horizontal = 6.dp)
                            ) {
                                if (app.iconBitmap != null) {
                                    Image(
                                        bitmap = app.iconBitmap,
                                        contentDescription = app.label,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Apps,
                                        contentDescription = app.label,
                                        modifier = Modifier.size(44.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (filter == AppFilter.ALL || filter == AppFilter.PC) {
                            if (filteredPcApps.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "PC SUITE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                items(filteredPcApps, key = { "all_pc_${it.name}" }) { pcApp ->
                                    val token = "pc:${pcApp.name}"
                                    StartMenuAppRow(
                                        title = pcApp.title,
                                        subtitle = pcApp.description,
                                        isPinnedDesktop = token in desktopPinnedIds,
                                        isPinnedTaskbar = token in taskbarPinnedIds,
                                        icon = { PcAppBadge(appType = pcApp, size = 36.dp) },
                                        onClick = { onOpenPcApp(pcApp) },
                                        onTogglePinDesktop = { onTogglePinDesktop(token) },
                                        onTogglePinTaskbar = { onTogglePinTaskbar(token) }
                                    )
                                }
                            }
                        }

                        if (filter == AppFilter.ALL || filter == AppFilter.ANDROID) {
                            if (filteredAndroidApps.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "INSTALLED ANDROID APPS (${filteredAndroidApps.size})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                items(filteredAndroidApps, key = { "all_pkg_${it.packageName}" }) { app ->
                                    val token = "app:${app.packageName}"
                                    StartMenuAppRow(
                                        title = app.label,
                                        subtitle = app.packageName,
                                        isPinnedDesktop = token in desktopPinnedIds,
                                        isPinnedTaskbar = token in taskbarPinnedIds,
                                        icon = {
                                            if (app.iconBitmap != null) {
                                                Image(
                                                    bitmap = app.iconBitmap,
                                                    contentDescription = app.label,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(RoundedCornerShape(9.dp))
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.Apps,
                                                    contentDescription = app.label,
                                                    modifier = Modifier.size(36.dp)
                                                )
                                            }
                                        },
                                        onClick = { onLaunchAndroidApp(app.packageName) },
                                        onTogglePinDesktop = { onTogglePinDesktop(token) },
                                        onTogglePinTaskbar = { onTogglePinTaskbar(token) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            // Footer: User Profile & Quick Actions
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = config.userName,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = config.userName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "HyperDesk v1.2",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("start_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Control Panel Settings"
                    )
                }
                IconButton(
                    onClick = onLockDesktop,
                    modifier = Modifier.testTag("start_lock_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Lock Screen"
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Start Menu"
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun StartMenuAppRow(
    title: String,
    subtitle: String,
    isPinnedDesktop: Boolean,
    isPinnedTaskbar: Boolean,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    onTogglePinDesktop: () -> Unit,
    onTogglePinTaskbar: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        icon()
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "App shortcut actions"
                )
            }
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false }
            ) {
                DropdownMenuItem(
                    text = { Text(if (isPinnedDesktop) "Remove from Desktop" else "Pin to Desktop") },
                    onClick = {
                        menuOpen = false
                        onTogglePinDesktop()
                    }
                )
                DropdownMenuItem(
                    text = { Text(if (isPinnedTaskbar) "Unpin from Taskbar" else "Pin to Taskbar") },
                    onClick = {
                        menuOpen = false
                        onTogglePinTaskbar()
                    }
                )
            }
        }
    }
}
