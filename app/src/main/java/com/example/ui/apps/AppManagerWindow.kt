package com.example.ui.apps

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.InstalledAppInfo
import com.example.ui.theme.JetBrainsMonoFamily

private enum class AppManagerFilter(val label: String) {
    ALL("All"),
    USER("User Apps"),
    SYSTEM("System"),
    HIDDEN("Hidden")
}

@Composable
fun AppManagerWindow(
    installedApps: List<InstalledAppInfo>,
    desktopPinnedIds: Set<String>,
    taskbarPinnedIds: Set<String>,
    hiddenPackages: Set<String>,
    onRefresh: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenInWindow: (String) -> Unit,
    onTogglePinDesktop: (String) -> Unit,
    onPinMultipleDesktop: (List<String>) -> Unit,
    onTogglePinTaskbar: (String) -> Unit,
    onToggleHideApp: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onUninstallApp: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(AppManagerFilter.ALL) }

    val filtered = remember(installedApps, hiddenPackages, searchQuery, filter) {
        installedApps.filter { app ->
            val matchesQuery = searchQuery.isBlank() ||
                app.label.contains(searchQuery, ignoreCase = true) ||
                app.packageName.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (filter) {
                AppManagerFilter.ALL -> app.packageName !in hiddenPackages
                AppManagerFilter.USER -> !app.isSystemApp && app.packageName !in hiddenPackages
                AppManagerFilter.SYSTEM -> app.isSystemApp && app.packageName !in hiddenPackages
                AppManagerFilter.HIDDEN -> app.packageName in hiddenPackages
            }
            matchesQuery && matchesFilter
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        // Search + Refresh Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search ${installedApps.size} installed apps...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("app_manager_search")
            )
            Spacer(modifier = Modifier.width(6.dp))
            IconButton(onClick = onRefresh) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh app list")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Filter Chips + Quick Add All to Desktop
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            AppManagerFilter.entries.forEach { f ->
                FilterChip(
                    selected = filter == f,
                    onClick = { filter = f },
                    label = { Text(f.label) }
                )
            }
            FilterChip(
                selected = false,
                onClick = {
                    val userTokens = installedApps
                        .filter { !it.isSystemApp && it.packageName !in hiddenPackages }
                        .ifEmpty { installedApps.filter { it.packageName !in hiddenPackages } }
                        .take(12)
                        .map { "app:${it.packageName}" }
                    onPinMultipleDesktop(userTokens)
                },
                label = { Text("+ Add Apps to Desktop") },
                modifier = Modifier.testTag("app_manager_add_all")
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (filtered.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                Text(
                    text = "No matching apps in this category",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    val token = "app:${app.packageName}"
                    val isDesktopPinned = token in desktopPinnedIds
                    val isTaskbarPinned = token in taskbarPinnedIds
                    val isHidden = app.packageName in hiddenPackages

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .clickable { onOpenInWindow(app.packageName) }
                            .padding(10.dp)
                    ) {
                        if (app.iconBitmap != null) {
                            Image(
                                bitmap = app.iconBitmap,
                                contentDescription = app.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = app.label,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${app.packageName} • v${app.versionName}",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(onClick = { onTogglePinDesktop(token) }) {
                            Icon(
                                imageVector = Icons.Rounded.DesktopWindows,
                                contentDescription = "Pin to Desktop",
                                tint = if (isDesktopPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onTogglePinTaskbar(token) }) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = "Pin to Taskbar",
                                tint = if (isTaskbarPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onToggleHideApp(app.packageName) }) {
                            Icon(
                                imageVector = if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = if (isHidden) "Unhide app" else "Hide app"
                            )
                        }
                        IconButton(onClick = { onOpenAppInfo(app.packageName) }) {
                            Icon(Icons.Rounded.Info, contentDescription = "Android App Info")
                        }
                        if (!app.isSystemApp) {
                            IconButton(onClick = { onUninstallApp(app.packageName) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Uninstall app")
                            }
                        }
                        IconButton(onClick = { onLaunchApp(app.packageName) }) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Launch app")
                        }
                    }
                }
            }
        }
    }
}
