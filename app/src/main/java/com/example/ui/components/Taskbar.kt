package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DesktopConfig
import com.example.model.DesktopShortcut
import com.example.model.DesktopWindow
import com.example.model.InstalledAppInfo
import com.example.model.ShortcutTarget
import com.example.model.SystemTelemetry
import com.example.model.TaskbarAlignment
import com.example.model.TaskbarPosition
import com.example.ui.theme.JetBrainsMonoFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DesktopTaskbar(
    config: DesktopConfig,
    windows: List<DesktopWindow>,
    pinnedShortcuts: List<DesktopShortcut>,
    installedAppsMap: Map<String, InstalledAppInfo>,
    telemetry: SystemTelemetry,
    isStartMenuOpen: Boolean,
    isActionCenterOpen: Boolean,
    isTaskViewOpen: Boolean,
    onToggleStartMenu: () -> Unit,
    onToggleTaskView: () -> Unit,
    onToggleActionCenter: () -> Unit,
    onOpenShortcut: (DesktopShortcut) -> Unit,
    onToggleWindow: (String) -> Unit,
    onMinimizeAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(config.showClockSeconds) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(if (config.showClockSeconds) 1000L else 10_000L)
        }
    }

    val timePattern = if (config.showClockSeconds) "HH:mm:ss" else "HH:mm"
    val timeStr = remember(nowMillis, timePattern) {
        SimpleDateFormat(timePattern, Locale.US).format(Date(nowMillis))
    }
    val dateStr = remember(nowMillis) {
        SimpleDateFormat("MM/dd/yy", Locale.US).format(Date(nowMillis))
    }

    val topFocusedWindowId = windows.filter { !it.isMinimized }.maxByOrNull { it.zIndex }?.id
    val horizontalCutout = WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)
    val insetModifier = when {
        config.autoFullscreen -> Modifier.windowInsetsPadding(horizontalCutout)
        config.taskbarPosition == TaskbarPosition.BOTTOM ->
            Modifier.windowInsetsPadding(WindowInsets.navigationBars.union(horizontalCutout))
        else ->
            Modifier.windowInsetsPadding(WindowInsets.statusBars.union(horizontalCutout))
    }

    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = (config.glassOpacity + 0.06f).coerceAtMost(0.96f)),
        tonalElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .then(insetModifier)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .border(
                    width = 0.5.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                )
                .padding(horizontal = 8.dp)
        ) {
            val dockArrangement = if (config.taskbarAlignment == TaskbarAlignment.CENTER) {
                Arrangement.Center
            } else {
                Arrangement.Start
            }

            // Left/Center Dock (Start + Search + TaskView + Pinned + Running Windows)
            Row(
                horizontalArrangement = dockArrangement,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState())
            ) {
                // Start Button
                TaskbarActionButton(
                    selected = isStartMenuOpen,
                    onClick = onToggleStartMenu,
                    tag = "start_menu_button"
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = "Start Menu",
                        tint = if (isStartMenuOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Quick Search Button
                TaskbarActionButton(
                    selected = false,
                    onClick = onToggleStartMenu,
                    tag = "taskbar_search_button"
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search Apps",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Task View Switcher
                TaskbarActionButton(
                    selected = isTaskViewOpen,
                    onClick = onToggleTaskView,
                    tag = "task_view_button"
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        Icon(
                            imageVector = Icons.Rounded.ViewCarousel,
                            contentDescription = "Task View",
                            tint = if (isTaskViewOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        if (windows.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(24.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                )
                Spacer(modifier = Modifier.width(6.dp))

                // Pinned apps (match open window if running)
                val openPcAppTypes = windows.map { it.appType }.toSet()
                pinnedShortcuts.forEach { shortcut ->
                    val matchingWindow = if (shortcut.target is ShortcutTarget.PcApp) {
                        windows.firstOrNull { it.appType == shortcut.target.type }
                    } else null

                    val isFocused = matchingWindow != null && matchingWindow.id == topFocusedWindowId
                    val isOpen = matchingWindow != null

                    TaskbarShortcutItem(
                        shortcut = shortcut,
                        installedAppsMap = installedAppsMap,
                        isOpen = isOpen,
                        isFocused = isFocused,
                        onClick = {
                            if (matchingWindow != null) {
                                onToggleWindow(matchingWindow.id)
                            } else {
                                onOpenShortcut(shortcut)
                            }
                        }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }

                // Unpinned open windows
                val pinnedPcTypes = pinnedShortcuts.mapNotNull {
                    (it.target as? ShortcutTarget.PcApp)?.type
                }.toSet()

                windows.filter { it.appType !in pinnedPcTypes }.forEach { win ->
                    val isFocused = win.id == topFocusedWindowId
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isFocused) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                else Color.Transparent
                            )
                            .clickable { onToggleWindow(win.id) }
                            .testTag("taskbar_win_${win.appType.name}")
                    ) {
                        PcAppBadge(appType = win.appType, size = 26.dp)
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .width(if (isFocused) 16.dp else 8.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (isFocused) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
            }

            // System Tray & Clock
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isActionCenterOpen) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                        else Color.Transparent
                    )
                    .clickable(onClick = onToggleActionCenter)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("system_tray_button")
            ) {
                Icon(
                    imageVector = if (telemetry.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    contentDescription = telemetry.networkLabel,
                    tint = if (telemetry.wifiConnected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = when {
                        telemetry.isCharging -> Icons.Rounded.BatteryChargingFull
                        telemetry.batteryPercent > 80 -> Icons.Rounded.BatteryFull
                        else -> Icons.Rounded.BatteryStd
                    },
                    contentDescription = "Battery ${telemetry.batteryPercent}%",
                    tint = if (telemetry.isCharging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = timeStr,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = dateStr,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 9.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Show Desktop Sliver
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .fillMaxHeight(0.62f)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                    .clickable(onClick = onMinimizeAll)
                    .testTag("show_desktop_button")
            )
        }
    }
}

@Composable
private fun TaskbarActionButton(
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
    content: @Composable () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                else Color.Transparent
            )
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        content()
    }
}

@Composable
private fun TaskbarShortcutItem(
    shortcut: DesktopShortcut,
    installedAppsMap: Map<String, InstalledAppInfo>,
    isOpen: Boolean,
    isFocused: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isFocused) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                else Color.Transparent
            )
            .clickable(onClick = onClick)
            .testTag("taskbar_item_${shortcut.id}")
    ) {
        ShortcutIconBadge(
            target = shortcut.target,
            installedApps = installedAppsMap,
            size = 26.dp
        )
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .width(if (isFocused) 16.dp else if (isOpen) 8.dp else 0.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    if (isFocused) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                )
        )
    }
}
