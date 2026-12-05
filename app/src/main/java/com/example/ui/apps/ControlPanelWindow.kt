package com.example.ui.apps

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Monitor
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SettingsBackupRestore
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.ViewStream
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AccentPreset
import com.example.model.AndroidLaunchMode
import com.example.model.DesktopConfig
import com.example.model.DisplayResolutionPreset
import com.example.model.IconSizePreset
import com.example.model.PcAppType
import com.example.model.SystemTelemetry
import com.example.model.TaskbarAlignment
import com.example.model.TaskbarPosition
import com.example.model.WallpaperPreset
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.toColor
import java.util.Locale

private enum class SettingsTab(
    val label: String,
    val icon: ImageVector,
    val iconTint: Color
) {
    SYSTEM_HOME("System", Icons.Rounded.Laptop, Color(0xFF38BDF8)),
    DISPLAY("Display", Icons.Rounded.Monitor, Color(0xFF60A5FA)),
    PERSONALIZATION("Personalization", Icons.Rounded.Brush, Color(0xFFF472B6)),
    TASKBAR("Taskbar & Icons", Icons.Rounded.ViewStream, Color(0xFF34D399)),
    APPS("Apps", Icons.Rounded.Apps, Color(0xFFA78BFA)),
    ACCOUNTS("Accounts", Icons.Rounded.ManageAccounts, Color(0xFF2DD4BF)),
    SYSTEM("System & Reset", Icons.Rounded.SettingsBackupRestore, Color(0xFFFBBF24))
}

@Composable
fun ControlPanelWindow(
    config: DesktopConfig,
    telemetry: SystemTelemetry,
    mediaVolumePercent: Int,
    onVolumeChange: (Int) -> Unit,
    onCascadeWindows: () -> Unit,
    onTileWindows: () -> Unit,
    onOpenPcApp: (PcAppType) -> Unit,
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
    onSetAndroidLaunchMode: (AndroidLaunchMode) -> Unit,
    onOpenAddAppsDialog: () -> Unit,
    onOpenHomeLauncherSettings: () -> Unit,
    onLockDesktop: () -> Unit,
    onResetLayout: () -> Unit
) {
    var activeTab by remember { mutableStateOf(SettingsTab.SYSTEM_HOME) }
    var searchQuery by remember { mutableStateOf("") }
    var showSoundSlider by remember { mutableStateOf(false) }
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

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val sidebarWidth = if (maxWidth >= 560.dp) 186.dp else 148.dp

        Row(modifier = Modifier.fillMaxSize()) {
            // Left Windows 11 Navigation Sidebar
            Column(
                modifier = Modifier
                    .width(sidebarWidth)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            ) {
                // Local Account Profile Card
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { activeTab = SettingsTab.ACCOUNTS }
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = config.userName,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = config.userName,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Local Account",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                SettingsTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                else Color.Transparent
                            )
                            .clickable {
                                activeTab = tab
                                searchQuery = ""
                            }
                            .padding(vertical = 8.dp, horizontal = 6.dp)
                            .testTag("settings_tab_${tab.name}")
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(16.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                                )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = tab.iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Right Settings Detail Pane
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                // Top Search Pill ("Find a setting")
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { q ->
                        searchQuery = q
                        val lower = q.lowercase()
                        when {
                            lower.contains("width") || lower.contains("full") || lower.contains("disp") || lower.contains("scale") ->
                                activeTab = SettingsTab.DISPLAY
                            lower.contains("wall") || lower.contains("theme") || lower.contains("dark") || lower.contains("color") ->
                                activeTab = SettingsTab.PERSONALIZATION
                            lower.contains("task") || lower.contains("icon") || lower.contains("clock") ->
                                activeTab = SettingsTab.TASKBAR
                            lower.contains("app") || lower.contains("launch") ->
                                activeTab = SettingsTab.APPS
                            lower.contains("user") || lower.contains("lock") || lower.contains("pass") ->
                                activeTab = SettingsTab.ACCOUNTS
                        }
                    },
                    placeholder = {
                        Text(
                            text = "Find a setting",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(46.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = activeTab.label,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_list")
                ) {
                    when (activeTab) {
                        SettingsTab.SYSTEM_HOME -> {
                            item {
                                // Hero Device Banner matching HyperDroid / Windows 11 System view
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_wallpaper_aurora_1796469591883),
                                        contentDescription = "This PC preview",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(width = 96.dp, height = 56.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(
                                                1.dp,
                                                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                                RoundedCornerShape(8.dp)
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = "This PC",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Phone - ${telemetry.deviceModel}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Rename",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .clickable { activeTab = SettingsTab.ACCOUNTS }
                                                .padding(top = 2.dp)
                                        )
                                    }
                                }
                            }

                            item {
                                Win11NavCard(
                                    icon = Icons.Rounded.Monitor,
                                    title = "Display",
                                    subtitle = "Monitors, screen width ${(config.screenWidthPercent * 100).toInt()}%, auto fullscreen, scaling",
                                    onClick = { activeTab = SettingsTab.DISPLAY }
                                )
                            }

                            item {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { showSoundSlider = !showSoundSlider }
                                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(14.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Sound",
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                                )
                                                Text(
                                                    text = "Volume levels ($mediaVolumePercent%), output controls",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Rounded.ChevronRight,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (showSoundSlider) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp)
                                                    .padding(bottom = 10.dp)
                                            ) {
                                                Slider(
                                                    value = mediaVolumePercent.toFloat(),
                                                    onValueChange = { onVolumeChange(it.toInt()) },
                                                    valueRange = 0f..100f,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "$mediaVolumePercent%",
                                                    fontFamily = JetBrainsMonoFamily,
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                Win11NavCard(
                                    icon = Icons.Rounded.Storage,
                                    title = "Storage",
                                    subtitle = String.format(
                                        Locale.US,
                                        "%.1f GB free of %.1f GB • Virtual PC drive (C:)",
                                        telemetry.freeStorageGb,
                                        telemetry.totalStorageGb
                                    ),
                                    onClick = { onOpenPcApp(PcAppType.THIS_PC) }
                                )
                            }

                            item {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.FilterNone,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Multitasking",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                            )
                                            Text(
                                                text = "Snap windows, cascade, tile split",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        FilledTonalButton(onClick = onTileWindows) {
                                            Text("Split")
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        OutlinedButton(onClick = onCascadeWindows) {
                                            Text("Cascade")
                                        }
                                    }
                                }
                            }

                            item {
                                Win11NavCard(
                                    icon = Icons.Rounded.Brush,
                                    title = "Personalization",
                                    subtitle = "Wallpapers, dark theme, accent color, window glass",
                                    onClick = { activeTab = SettingsTab.PERSONALIZATION }
                                )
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
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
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

                        SettingsTab.PERSONALIZATION -> {
                            item {
                                SettingsSectionCard(title = "Theme & Accent Color") {
                                    SettingsToggleRow(
                                        title = "Dark Desktop Mode",
                                        subtitle = "Windows 11 dark Mica windows and taskbar",
                                        checked = config.darkTheme,
                                        onCheckedChange = onSetDarkTheme
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("Accent Color", style = MaterialTheme.typography.labelLarge)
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
                                                    .size(36.dp)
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
                                        subtitle = "Display seconds in system tray clock",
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

                        SettingsTab.APPS -> {
                            item {
                                SettingsSectionCard(title = "In-App Android Window Mode") {
                                    Text(
                                        text = "Choose how installed Android apps open inside HyperDesk:",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                    ) {
                                        AndroidLaunchMode.entries.forEach { mode ->
                                            FilterChip(
                                                selected = config.androidLaunchMode == mode,
                                                onClick = { onSetAndroidLaunchMode(mode) },
                                                label = { Text(mode.displayName) },
                                                modifier = Modifier.testTag("launch_mode_${mode.name}")
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = config.androidLaunchMode.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = onOpenAddAppsDialog,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("settings_add_device_apps_btn")
                                    ) {
                                        Icon(Icons.Rounded.DesktopWindows, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Add Device Apps to Desktop")
                                    }
                                }
                            }

                            item {
                                SettingsSectionCard(title = "Android & PC App Management") {
                                    Text(
                                        text = if (telemetry.isDefaultHomeLauncher) {
                                            "HyperDesk is currently your default Home Launcher."
                                        } else {
                                            "Set HyperDesk as your default Android Home Launcher to boot directly into PC mode."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    FilledTonalButton(
                                        onClick = { onOpenPcApp(PcAppType.APP_MANAGER) },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Rounded.Apps, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Open Installed Apps Manager")
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedButton(
                                        onClick = onOpenHomeLauncherSettings,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Rounded.Home, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Set Default Home Launcher")
                                    }
                                }
                            }
                        }

                        SettingsTab.ACCOUNTS -> {
                            item {
                                SettingsSectionCard(title = "PC Profile & Sign-In") {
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
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedButton(
                                        onClick = onLockDesktop,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Lock PC Now")
                                    }
                                }
                            }
                        }

                        SettingsTab.SYSTEM -> {
                            item {
                                SettingsSectionCard(title = "Desktop Layout Recovery") {
                                    OutlinedButton(
                                        onClick = onResetLayout,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Reset Desktop Icons & Taskbar")
                                    }
                                }
                            }

                            item {
                                SettingsSectionCard(title = "About HyperDesk") {
                                    Text(
                                        text = "HyperDesk PC Launcher v1.2",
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
    }
}

@Composable
private fun Win11NavCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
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
