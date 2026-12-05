package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VerticalAlignBottom
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DesktopConfig
import com.example.model.SystemTelemetry
import com.example.model.TaskbarPosition
import com.example.ui.theme.JetBrainsMonoFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ActionCenterOverlay(
    config: DesktopConfig,
    telemetry: SystemTelemetry,
    mediaVolumePercent: Int,
    onVolumeChange: (Int) -> Unit,
    onToggleDarkTheme: () -> Unit,
    onToggleTaskbarPosition: () -> Unit,
    onToggleAutoFullscreen: () -> Unit,
    onScreenWidthChange: (Float) -> Unit,
    onCascadeWindows: () -> Unit,
    onTileWindows: () -> Unit,
    onMinimizeAll: () -> Unit,
    onOpenSettings: () -> Unit,
    onLockDesktop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fullDate = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.US).format(Date())
    val ramProgress = if (telemetry.totalRamMb > 0L) {
        (telemetry.usedRamMb.toFloat() / telemetry.totalRamMb.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = (config.glassOpacity + 0.08f).coerceAtMost(0.98f)),
        tonalElevation = 14.dp,
        modifier = modifier
            .widthIn(max = 380.dp)
            .fillMaxWidth()
            .heightIn(max = 420.dp)
            .shadow(20.dp, RoundedCornerShape(18.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
            .testTag("action_center_panel")
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = fullDate,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Landscape • Uptime ${telemetry.uptimeLabel} • ${telemetry.deviceModel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Quick Toggle Tiles Grid (Row 1)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    QuickTile(
                        icon = if (config.darkTheme) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        label = if (config.darkTheme) "Dark Mode" else "Light Mode",
                        active = config.darkTheme,
                        onClick = onToggleDarkTheme,
                        modifier = Modifier.weight(1f),
                        tag = "quick_theme_toggle"
                    )
                    QuickTile(
                        icon = if (config.autoFullscreen) Icons.Rounded.Fullscreen else Icons.Rounded.FullscreenExit,
                        label = if (config.autoFullscreen) "Fullscreen" else "Sys Bars",
                        active = config.autoFullscreen,
                        onClick = onToggleAutoFullscreen,
                        modifier = Modifier.weight(1f),
                        tag = "quick_fullscreen_toggle"
                    )
                    QuickTile(
                        icon = if (config.taskbarPosition == TaskbarPosition.BOTTOM) Icons.Rounded.VerticalAlignBottom else Icons.Rounded.VerticalAlignTop,
                        label = "Bar: ${config.taskbarPosition.displayName}",
                        active = true,
                        onClick = onToggleTaskbarPosition,
                        modifier = Modifier.weight(1f),
                        tag = "quick_taskbar_pos"
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quick Toggle Tiles Grid (Row 2)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    QuickTile(
                        icon = Icons.Rounded.Layers,
                        label = "Cascade",
                        active = false,
                        onClick = onCascadeWindows,
                        modifier = Modifier.weight(1f),
                        tag = "quick_cascade"
                    )
                    QuickTile(
                        icon = Icons.Rounded.GridView,
                        label = "Split Tile",
                        active = false,
                        onClick = onTileWindows,
                        modifier = Modifier.weight(1f),
                        tag = "quick_tile"
                    )
                    QuickTile(
                        icon = Icons.Rounded.DesktopWindows,
                        label = "Desktop",
                        active = false,
                        onClick = onMinimizeAll,
                        modifier = Modifier.weight(1f),
                        tag = "quick_show_desktop"
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Screen Width Control
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AspectRatio,
                        contentDescription = "Screen width percentage",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Width",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Slider(
                        value = config.screenWidthPercent * 100f,
                        onValueChange = { onScreenWidthChange(it / 100f) },
                        valueRange = 65f..100f,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("action_center_width_slider")
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${(config.screenWidthPercent * 100).toInt()}%",
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Media Volume Control
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Media volume",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Audio",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Slider(
                        value = mediaVolumePercent.toFloat(),
                        onValueChange = { onVolumeChange(it.toInt()) },
                        valueRange = 0f..100f,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$mediaVolumePercent%",
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                )

                // Live Telemetry Summary
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Memory,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "RAM ${telemetry.usedRamMb}/${telemetry.totalRamMb} MB",
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${telemetry.batteryPercent}%",
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = telemetry.networkLabel,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { ramProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                QuickTile(
                    icon = Icons.Rounded.Settings,
                    label = "All Settings",
                    active = false,
                    onClick = onOpenSettings,
                    modifier = Modifier.weight(1f),
                    tag = "action_center_settings"
                )
                QuickTile(
                    icon = Icons.Rounded.Lock,
                    label = "Lock PC",
                    active = false,
                    onClick = onLockDesktop,
                    modifier = Modifier.weight(1f),
                    tag = "action_center_lock"
                )
            }
        }
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
            )
            .border(
                1.dp,
                if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
