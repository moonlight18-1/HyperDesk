package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DesktopConfig
import com.example.model.DesktopShortcut
import com.example.model.DesktopWindow
import com.example.model.InstalledAppInfo
import com.example.model.PcAppType
import com.example.model.ShortcutTarget
import com.example.model.SystemTelemetry
import com.example.model.TaskbarAlignment
import com.example.model.TaskbarPosition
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

    val timePattern = if (config.showClockSeconds) "hh:mm:ss a" else "hh:mm a"
    val timeStr = remember(nowMillis, timePattern) {
        SimpleDateFormat(timePattern, Locale.US).format(Date(nowMillis))
    }
    val dateStr = remember(nowMillis) {
        SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date(nowMillis))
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

    val barSurfaceColor = if (config.darkTheme) {
        Color(0xFF14171F).copy(alpha = (config.glassOpacity + 0.06f).coerceAtMost(0.95f))
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = (config.glassOpacity + 0.06f).coerceAtMost(0.95f))
    }

    Surface(
        color = barSurfaceColor,
        tonalElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .then(insetModifier)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .border(
                    width = 0.5.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                )
                .padding(horizontal = 8.dp)
        ) {
            val showSearchPill = maxWidth >= 560.dp

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().fillMaxHeight()
            ) {
                // Far-Left Widgets / Task View Button (like Windows 11 / HyperDroid)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isTaskViewOpen) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                            else Color.Transparent
                        )
                        .clickable(onClick = onToggleTaskView)
                        .testTag("task_view_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Dashboard,
                        contentDescription = "Task View & Widgets",
                        tint = if (isTaskViewOpen) MaterialTheme.colorScheme.primary else Color(0xFF38BDF8),
                        modifier = Modifier.size(19.dp)
                    )
                    if (windows.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(5.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Center (or Left) Dock: Start + Search Pill + Pinned Apps + Running Windows
                val dockArrangement = if (config.taskbarAlignment == TaskbarAlignment.CENTER) {
                    Arrangement.Center
                } else {
                    Arrangement.Start
                }

                Row(
                    horizontalArrangement = dockArrangement,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                ) {
                    // Windows 11-style 4-pane Start Button
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isStartMenuOpen) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
                                else Color.Transparent
                            )
                            .clickable(onClick = onToggleStartMenu)
                            .testTag("start_menu_button")
                    ) {
                        Win11StartLogo(size = 20.dp)
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Pill Search Bar (opens Start Menu search)
                    if (showSearchPill) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .height(30.dp)
                                .width(150.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                .border(
                                    0.6.dp,
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                                    RoundedCornerShape(15.dp)
                                )
                                .clickable(onClick = onToggleStartMenu)
                                .padding(horizontal = 10.dp)
                                .testTag("taskbar_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search Apps",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Search",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF38BDF8), Color(0xFF818CF8))
                                        )
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onToggleStartMenu)
                                .testTag("taskbar_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search Apps",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    // Pinned apps (match open window if running)
                    pinnedShortcuts.forEach { shortcut ->
                        val matchingWindow = when (shortcut.target) {
                            is ShortcutTarget.PcApp -> windows.firstOrNull { it.appType == shortcut.target.type }
                            is ShortcutTarget.AndroidApp -> windows.firstOrNull {
                                it.appType == PcAppType.ANDROID_APP && it.initialArg == shortcut.target.packageName
                            }
                        }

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
                    val pinnedAndroidPkgs = pinnedShortcuts.mapNotNull {
                        (it.target as? ShortcutTarget.AndroidApp)?.packageName
                    }.toSet()

                    windows.filter { win ->
                        if (win.appType == PcAppType.ANDROID_APP) win.initialArg !in pinnedAndroidPkgs
                        else win.appType !in pinnedPcTypes
                    }.forEach { win ->
                        val isFocused = win.id == topFocusedWindowId
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .size(width = 38.dp, height = 36.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(
                                    if (isFocused) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f)
                                )
                                .clickable { onToggleWindow(win.id) }
                                .testTag("taskbar_win_${win.appType.name}")
                        ) {
                            if (win.appType == PcAppType.ANDROID_APP && win.initialArg != null) {
                                ShortcutIconBadge(
                                    target = ShortcutTarget.AndroidApp(win.initialArg),
                                    installedApps = installedAppsMap,
                                    size = 22.dp
                                )
                            } else {
                                PcAppBadge(appType = win.appType, size = 22.dp)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .width(if (isFocused) 14.dp else 6.dp)
                                    .height(2.5.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        if (isFocused) Color(0xFF38BDF8)
                                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                }

                // System Tray & Clock (Windows 11 style)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isActionCenterOpen) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                            else Color.Transparent
                        )
                        .clickable(onClick = onToggleActionCenter)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("system_tray_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = "Quick settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Icon(
                        imageVector = if (telemetry.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                        contentDescription = telemetry.networkLabel,
                        tint = if (telemetry.wifiConnected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Volume",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Icon(
                        imageVector = when {
                            telemetry.isCharging -> Icons.Rounded.BatteryChargingFull
                            telemetry.batteryPercent > 80 -> Icons.Rounded.BatteryFull
                            else -> Icons.Rounded.BatteryStd
                        },
                        contentDescription = "Battery ${telemetry.batteryPercent}%",
                        tint = if (telemetry.isCharging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = timeStr,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp,
                            lineHeight = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = dateStr,
                            fontSize = 9.5.sp,
                            lineHeight = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.NotificationsNone,
                        contentDescription = "Action Center",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                }

                // Show Desktop Sliver
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .fillMaxHeight(0.55f)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                        .clickable(onClick = onMinimizeAll)
                        .testTag("show_desktop_button")
                )
            }
        }
    }
}

@Composable
private fun Win11StartLogo(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val gap = this.size.width * 0.09f
        val cell = (this.size.width - gap) / 2f
        val radius = CornerRadius(this.size.width * 0.08f, this.size.width * 0.08f)
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF60A5FA), Color(0xFF38BDF8))),
            topLeft = Offset(0f, 0f),
            size = Size(cell, cell),
            cornerRadius = radius
        )
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF0EA5E9))),
            topLeft = Offset(cell + gap, 0f),
            size = Size(cell, cell),
            cornerRadius = radius
        )
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7))),
            topLeft = Offset(0f, cell + gap),
            size = Size(cell, cell),
            cornerRadius = radius
        )
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF0EA5E9), Color(0xFF0369A1))),
            topLeft = Offset(cell + gap, cell + gap),
            size = Size(cell, cell),
            cornerRadius = radius
        )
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
            .size(width = 38.dp, height = 36.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(
                when {
                    isFocused -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
                    isOpen -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                    else -> Color.Transparent
                }
            )
            .clickable(onClick = onClick)
            .testTag("taskbar_item_${shortcut.id}")
    ) {
        ShortcutIconBadge(
            target = shortcut.target,
            installedApps = installedAppsMap,
            size = 22.dp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .width(if (isFocused) 14.dp else if (isOpen) 6.dp else 0.dp)
                .height(2.5.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    if (isFocused) Color(0xFF38BDF8)
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                )
        )
    }
}
