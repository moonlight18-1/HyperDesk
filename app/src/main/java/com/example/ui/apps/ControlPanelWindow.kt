package com.example.ui.apps

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AccentPreset
import com.example.model.DesktopConfig
import com.example.model.DisplayResolutionPreset
import com.example.model.IconSizePreset
import com.example.model.SystemTelemetry
import com.example.model.TaskbarAlignment
import com.example.model.TaskbarPosition
import com.example.model.WallpaperPreset
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.toColor
import java.util.Locale

private enum class SettingsTab(val label: String) {
    PERSONALIZATION("Personalization"),
    DISPLAY("Display & Screen"),
    TASKBAR("Taskbar & Icons"),
    SYSTEM("System & Launcher")
}

@Composable
fun ControlPanelWindow(
    config: DesktopConfig,
    telemetry: SystemTelemetry,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetAccentPreset: (AccentPreset) -> Unit,
    onSetWallpaperPreset: (WallpaperPreset) -> Unit,
    onSetCustomWallpaperUri: (String) -> Unit,
    onSetWallpaperDimAlpha: (Float) -> Unit,
    onSetGlassOpacity: (Float) -> Unit,
    onSetWindowCornerRadius: (Int) -> Unit,
    onSetAutoFullscreen: (Boolean) -> Unit,
    onSetScreenWidthPercent: (Float) -> Unit,
    onSetDesktopScale: (Float) -> Unit,
    onSetResolutionPreset: (DisplayResolutionPreset) -> Unit,
    onSetTaskbarAlignment: (TaskbarAlignment) -> Unit,
    onSetTaskbarPosition: (TaskbarPosition) -> Unit,
    onSetIconSizePreset: (IconSizePreset) -> Unit,
    onSetSingleTapToOpen: (Boolean) -> Unit,
    onSetShowClockSeconds: (Boolean) -> Unit,
    onSetShowLockScreenOnStart: (Boolean) -> Unit,
    onSetUserName: (String) -> Unit,
    onOpenHomeLauncherSettings: () -> Unit,
    onLockDesktop: () -> Unit,
    onResetLayout: () -> Unit
) {
    var activeTab by remember { mutableStateOf(SettingsTab.PERSONALIZATION) }
    var userNameInput by remember(config.userName) { mutableStateOf(config.userName) }
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                onSetCustomWallpaperUri(uri.toString())
            }
        }
    )

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            SettingsTab.entries.forEach { tab ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    label = { Text(tab.label) },
                    modifier = Modifier.testTag("settings_tab_${tab.name}")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("settings_list")
        ) {
            when (activeTab) {
                SettingsTab.PERSONALIZATION -> {
                    item {
                        SettingsSectionCard(title = "Theme & Accent Color") {
                            SettingsToggleRow(
                                title = "Dark Desktop Mode",
                                subtitle = "Obsidian translucent windows and dark taskbar",
                                checked = config.darkTheme,
                                onCheckedChange = onSetDarkTheme
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Accent Color",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                AccentPreset.entries.forEach { preset ->
                                    val color = preset.toColor(config.darkTheme)
                                    val selected = config.accentPreset == preset
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .border(
                                                width = if (selected) 2.5.dp else 0.dp,
                                                color = if (selected) Color.White else Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .clickable { onSetAccentPreset(preset) }
                                            .testTag("accent_${preset.name}")
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = preset.displayName,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        SettingsSectionCard(title = "Desktop Wallpaper") {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                WallpaperPreset.entries
                                    .filter { it != WallpaperPreset.CUSTOM_URI }
                                    .forEach { preset ->
                                        FilterChip(
                                            selected = config.wallpaperPreset == preset,
                                            onClick = { onSetWallpaperPreset(preset) },
                                            label = { Text(preset.displayName) },
                                            modifier = Modifier.testTag("wallpaper_${preset.name}")
                                        )
                                    }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            FilledTonalButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Choose Custom Wallpaper Photo")
                            }
                        }
                    }

                    item {
                        SettingsSectionCard(title = "Window Glass & Geometry") {
                            Text(
                                text = "Glass Opacity (${(config.glassOpacity * 100).toInt()}%)",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Slider(
                                value = config.glassOpacity,
                                onValueChange = onSetGlassOpacity,
                                valueRange = 0.65f..1.0f
                            )
                            Text(
                                text = "Wallpaper Dimming (${(config.wallpaperDimAlpha * 100).toInt()}%)",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Slider(
                                value = config.wallpaperDimAlpha,
                                onValueChange = onSetWallpaperDimAlpha,
                                valueRange = 0f..0.7f
                            )
                            Text(
                                text = "Window Corner Radius (${config.windowCornerRadiusDp} dp)",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Slider(
                                value = config.windowCornerRadiusDp.toFloat(),
                                onValueChange = { onSetWindowCornerRadius(it.toInt()) },
                                valueRange = 4f..24f
                            )
                        }
                    }
                }

                SettingsTab.DISPLAY -> {
                    item {
                        SettingsSectionCard(title = "Landscape & Automatic Fullscreen") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DesktopWindows,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Display Orientation: Landscape Locked (Sensor)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            SettingsToggleRow(
                                title = "Automatic Fullscreen",
                                subtitle = "Hide Android status & navigation bars across the desktop",
                                checked = config.autoFullscreen,
                                onCheckedChange = onSetAutoFullscreen,
                                switchTag = "switch_auto_fullscreen"
                            )
                        }
                    }

                    item {
                        SettingsSectionCard(title = "Screen Width Adjustment") {
                            val pct = (config.screenWidthPercent * 100).toInt()
                            Text(
                                text = "Active Display Width: $pct%",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "Narrow or widen the desktop viewport to match ultrawide or compact screens",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                listOf(100, 92, 85, 75, 65).forEach { presetPct ->
                                    val value = presetPct / 100f
                                    FilterChip(
                                        selected = kotlin.math.abs(config.screenWidthPercent - value) < 0.02f,
                                        onClick = { onSetScreenWidthPercent(value) },
                                        label = { Text(if (presetPct == 100) "100% Full" else "$presetPct%") },
                                        modifier = Modifier.testTag("width_preset_$presetPct")
                                    )
                                }
                            }
                            Slider(
                                value = config.screenWidthPercent,
                                onValueChange = onSetScreenWidthPercent,
                                valueRange = 0.65f..1.0f,
                                modifier = Modifier.testTag("slider_screen_width")
                            )
                        }
                    }

                    item {
                        SettingsSectionCard(title = "Virtual Resolution & UI Scale") {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                DisplayResolutionPreset.entries.forEach { preset ->
                                    FilterChip(
                                        selected = config.resolutionPreset == preset,
                                        onClick = { onSetResolutionPreset(preset) },
                                        label = { Text(preset.displayName) },
                                        modifier = Modifier.testTag("res_preset_${preset.name}")
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = config.resolutionPreset.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Custom UI Scale (${String.format(Locale.US, "%.2fx", config.desktopScale)})",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Slider(
                                value = config.desktopScale,
                                onValueChange = onSetDesktopScale,
                                valueRange = 0.65f..1.35f,
                                modifier = Modifier.testTag("slider_desktop_scale")
                            )
                        }
                    }

                    item {
                        SettingsSectionCard(title = "Live Viewport Metrics") {
                            val effectiveWidthDp = (configuration.screenWidthDp * config.screenWidthPercent).toInt()
                            val effectiveHeightDp = configuration.screenHeightDp
                            Text(
                                text = "Viewport: ${effectiveWidthDp}dp x ${effectiveHeightDp}dp • Density ${String.format(Locale.US, "%.2f", density.density)}x",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Fullscreen: ${if (config.autoFullscreen) "Immersive Auto" else "System Bars Visible"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                SettingsTab.TASKBAR -> {
                    item {
                        SettingsSectionCard(title = "Taskbar Layout") {
                            Text("Taskbar Position", style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TaskbarPosition.entries.forEach { pos ->
                                    FilterChip(
                                        selected = config.taskbarPosition == pos,
                                        onClick = { onSetTaskbarPosition(pos) },
                                        label = { Text(pos.displayName) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Taskbar Alignment", style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TaskbarAlignment.entries.forEach { align ->
                                    FilterChip(
                                        selected = config.taskbarAlignment == align,
                                        onClick = { onSetTaskbarAlignment(align) },
                                        label = { Text(align.displayName) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            SettingsToggleRow(
                                title = "Show Seconds in Clock",
                                subtitle = "Display HH:mm:ss in system tray",
                                checked = config.showClockSeconds,
                                onCheckedChange = onSetShowClockSeconds
                            )
                        }
                    }

                    item {
                        SettingsSectionCard(title = "Desktop Icons & Interaction") {
                            Text("Desktop Icon Size", style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconSizePreset.entries.forEach { size ->
                                    FilterChip(
                                        selected = config.iconSizePreset == size,
                                        onClick = { onSetIconSizePreset(size) },
                                        label = { Text(size.displayName) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            SettingsToggleRow(
                                title = "Single-Tap to Open Icons",
                                subtitle = "Disable to require double-tap like classic desktop",
                                checked = config.singleTapToOpen,
                                onCheckedChange = onSetSingleTapToOpen
                            )
                        }
                    }
                }

                SettingsTab.SYSTEM -> {
                    item {
                        SettingsSectionCard(title = "PC Profile & Security") {
                            OutlinedTextField(
                                value = userNameInput,
                                onValueChange = { userNameInput = it },
                                label = { Text("Desktop User Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            FilledTonalButton(onClick = { onSetUserName(userNameInput) }) {
                                Text("Update User Name")
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            SettingsToggleRow(
                                title = "Show Lock Screen on Launch",
                                subtitle = "Display HyperDesk Sign-In screen at startup",
                                checked = config.showLockScreenOnStart,
                                onCheckedChange = onSetShowLockScreenOnStart
                            )
                        }
                    }

                    item {
                        SettingsSectionCard(title = "Android Default Launcher & Actions") {
                            Text(
                                text = if (telemetry.isDefaultHomeLauncher) {
                                    "HyperDesk is currently your default Home Launcher."
                                } else {
                                    "HyperDesk is running in app mode. You can set it as your default Home Launcher in Android Settings."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = onOpenHomeLauncherSettings,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Home, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Set Default Home Launcher")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = onLockDesktop,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Lock PC")
                                }
                                OutlinedButton(
                                    onClick = onResetLayout,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Reset Icons")
                                }
                            }
                        }
                    }

                    item {
                        SettingsSectionCard(title = "About HyperDesk") {
                            Text(
                                text = "HyperDesk PC Launcher v1.0",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Device: ${telemetry.deviceModel} • Android ${telemetry.androidVersion} • ${telemetry.cpuCores} Cores",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            )
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTag: String? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (switchTag != null) Modifier.testTag(switchTag) else Modifier
        )
    }
}
