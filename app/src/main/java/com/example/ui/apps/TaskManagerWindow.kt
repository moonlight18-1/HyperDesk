package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DesktopWindow
import com.example.model.InstalledAppInfo
import com.example.model.SystemTelemetry
import com.example.ui.components.PcAppBadge
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Locale

private enum class TaskManagerTab(val label: String) {
    PERFORMANCE("Performance"),
    WINDOWS("Active Windows"),
    PACKAGES("Android Packages")
}

@Composable
fun TaskManagerWindow(
    telemetry: SystemTelemetry,
    windows: List<DesktopWindow>,
    installedApps: List<InstalledAppInfo>,
    onFocusWindow: (String) -> Unit,
    onCloseWindow: (String) -> Unit,
    onCascadeWindows: () -> Unit,
    onTileWindows: () -> Unit,
    onLaunchAndroidApp: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit
) {
    var activeTab by remember { mutableStateOf(TaskManagerTab.PERFORMANCE) }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            TaskManagerTab.entries.forEach { tab ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    label = { Text(tab.label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (activeTab) {
            TaskManagerTab.PERFORMANCE -> {
                val ramRatio = if (telemetry.totalRamMb > 0L) {
                    (telemetry.usedRamMb.toFloat() / telemetry.totalRamMb.toFloat()).coerceIn(0f, 1f)
                } else 0f
                val usedStorage = (telemetry.totalStorageGb - telemetry.freeStorageGb).coerceAtLeast(0f)
                val storageRatio = if (telemetry.totalStorageGb > 0f) {
                    (usedStorage / telemetry.totalStorageGb).coerceIn(0f, 1f)
                } else 0f

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        MetricCard(
                            title = "Memory (RAM)",
                            value = "${telemetry.usedRamMb} MB / ${telemetry.totalRamMb} MB (${(ramRatio * 100).toInt()}%)",
                            progress = ramRatio
                        )
                    }
                    item {
                        MetricCard(
                            title = "Internal Storage",
                            value = String.format(
                                Locale.US,
                                "%.1f GB used / %.1f GB total (%.1f GB free)",
                                usedStorage,
                                telemetry.totalStorageGb,
                                telemetry.freeStorageGb
                            ),
                            progress = storageRatio
                        )
                    }
                    item {
                        MetricCard(
                            title = "Battery Power",
                            value = "${telemetry.batteryPercent}% • ${if (telemetry.isCharging) "Charging" else "Discharging"}",
                            progress = telemetry.batteryPercent / 100f
                        )
                    }
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Text(
                                    text = "Hardware & Kernel Specs",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                                )
                                SpecRow("Device", telemetry.deviceModel)
                                SpecRow("OS Platform", "Android ${telemetry.androidVersion} + HyperDesk 1.0")
                                SpecRow("CPU Topology", "${telemetry.cpuCores} Logical Cores")
                                SpecRow("Network", telemetry.networkLabel)
                                SpecRow("System Uptime", telemetry.uptimeLabel)
                            }
                        }
                    }
                }
            }

            TaskManagerTab.WINDOWS -> {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    FilledTonalButton(onClick = onCascadeWindows) {
                        Icon(Icons.Rounded.Layers, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cascade All")
                    }
                    FilledTonalButton(onClick = onTileWindows) {
                        Icon(Icons.Rounded.GridView, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tile Split")
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(windows, key = { it.id }) { win ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            PcAppBadge(appType = win.appType, size = 30.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = win.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                )
                                Text(
                                    text = if (win.isMinimized) "Suspended (Minimized)" else "Active (${win.windowMode.name})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onFocusWindow(win.id) }) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Focus window")
                            }
                            IconButton(onClick = { onCloseWindow(win.id) }) {
                                Icon(Icons.Rounded.Close, contentDescription = "End task")
                            }
                        }
                    }
                }
            }

            TaskManagerTab.PACKAGES -> {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(installedApps, key = { it.packageName }) { app ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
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
                            TextButtonCompact("Launch") { onLaunchAndroidApp(app.packageName) }
                            TextButtonCompact("Info") { onOpenAppInfo(app.packageName) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, progress: Float) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = value,
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun TextButtonCompact(text: String, onClick: () -> Unit) {
    androidx.compose.material3.TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelMedium)
    }
}
