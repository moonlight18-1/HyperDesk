package com.example.model

import androidx.compose.ui.graphics.ImageBitmap

enum class AccentPreset(val displayName: String) {
    HYPER_BLUE("Hyper Blue"),
    EMERALD("Emerald"),
    VIOLET("Violet"),
    AMBER("Amber Gold"),
    CRIMSON("Crimson"),
    CYAN("Cyber Cyan")
}

enum class WallpaperPreset(val displayName: String) {
    AURORA("Aurora Glass"),
    NEBULA("Emerald Matrix"),
    HORIZON("Alpine Horizon"),
    OBSIDIAN_GRID("Obsidian Grid"),
    CUSTOM_URI("Custom Photo")
}

enum class TaskbarAlignment(val displayName: String) {
    CENTER("Center (Win 11)"),
    LEFT("Left (Classic)")
}

enum class TaskbarPosition(val displayName: String) {
    BOTTOM("Bottom"),
    TOP("Top")
}

enum class IconSizePreset(val displayName: String, val iconDp: Int, val cellWidthDp: Int) {
    COMPACT("Compact", 38, 76),
    STANDARD("Standard", 46, 88),
    LARGE("Large", 54, 100)
}

enum class DisplayResolutionPreset(
    val displayName: String,
    val targetWidthDp: Float?,
    val description: String
) {
    AUTO("Auto (Native)", null, "Match device native landscape density"),
    HD_720P("HD Workspace", 860f, "Larger icons and comfortable touch targets"),
    FHD_1080P("FHD Desktop", 1080f, "Balanced PC multitasking workspace"),
    QHD_1440P("QHD Pro", 1360f, "High-density multi-window workstation"),
    CUSTOM("Custom Scale", null, "Fine-tune width and scaling manually")
}

enum class AndroidLaunchMode(val displayName: String, val description: String) {
    IN_APP_WINDOW("In-App Window", "Open inside HyperDesk desktop window with web & multi-window controls"),
    FREEFORM_WINDOW("Freeform Float", "Open window and launch app in Android freeform floating bounds"),
    SPLIT_SCREEN("Split Screen", "Open beside HyperDesk using Android adjacent split-screen"),
    FULLSCREEN("External Fullscreen", "Launch directly outside HyperDesk in fullscreen")
}

enum class PcAppType(
    val title: String,
    val shortLabel: String,
    val description: String,
    val isUserLaunchableTool: Boolean = true
) {
    THIS_PC("This PC", "This PC", "Browse local storage, folders, and PC files"),
    TERMINAL("HyperShell Terminal", "Terminal", "Command-line shell with device utilities"),
    TASK_MANAGER("Task Manager", "Task Mgr", "Live RAM, storage, windows, and app processes"),
    NOTEPAD("Notepad", "Notepad", "Create and edit text, markdown, and code notes"),
    BROWSER("HyperWeb Browser", "Browser", "Tabbed mini web browser with bookmarks"),
    CALCULATOR("Calculator", "Calculator", "Standard calculator with history tape"),
    APP_MANAGER("App Manager", "Apps", "Manage installed Android apps, pin & launch"),
    SETTINGS("Control Panel", "Settings", "Customize theme, wallpaper, taskbar & desktop"),
    ANDROID_APP("Android App", "App", "Hosted Android application window", isUserLaunchableTool = false)
}

enum class WindowMode {
    FLOATING,
    MAXIMIZED,
    SNAP_LEFT,
    SNAP_RIGHT
}

data class DesktopWindow(
    val id: String,
    val appType: PcAppType,
    val title: String,
    val isMinimized: Boolean = false,
    val windowMode: WindowMode = WindowMode.FLOATING,
    val offsetX: Float = 24f,
    val offsetY: Float = 24f,
    val widthDp: Float = 360f,
    val heightDp: Float = 440f,
    val zIndex: Int = 1,
    val initialArg: String? = null
)

sealed class ShortcutTarget {
    data class PcApp(val type: PcAppType) : ShortcutTarget()
    data class AndroidApp(val packageName: String) : ShortcutTarget()
}

data class DesktopShortcut(
    val id: String,
    val label: String,
    val target: ShortcutTarget
)

data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val isSystemApp: Boolean,
    val versionName: String,
    val iconBitmap: ImageBitmap?
)

data class DesktopConfig(
    val darkTheme: Boolean = true,
    val accentPreset: AccentPreset = AccentPreset.HYPER_BLUE,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.AURORA,
    val customWallpaperUri: String? = null,
    val wallpaperDimAlpha: Float = 0.06f,
    val glassOpacity: Float = 0.90f,
    val windowCornerRadiusDp: Int = 10,
    val taskbarAlignment: TaskbarAlignment = TaskbarAlignment.CENTER,
    val taskbarPosition: TaskbarPosition = TaskbarPosition.BOTTOM,
    val iconSizePreset: IconSizePreset = IconSizePreset.STANDARD,
    val singleTapToOpen: Boolean = true,
    val showClockSeconds: Boolean = false,
    val showLockScreenOnStart: Boolean = false,
    val userName: String = "Administrator",
    val autoFullscreen: Boolean = true,
    val screenWidthPercent: Float = 1.0f,
    val desktopScale: Float = 1.0f,
    val resolutionPreset: DisplayResolutionPreset = DisplayResolutionPreset.AUTO,
    val androidLaunchMode: AndroidLaunchMode = AndroidLaunchMode.IN_APP_WINDOW
)

data class SystemTelemetry(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val wifiConnected: Boolean = true,
    val networkLabel: String = "Wi-Fi",
    val usedRamMb: Long = 0L,
    val totalRamMb: Long = 0L,
    val freeStorageGb: Float = 0f,
    val totalStorageGb: Float = 0f,
    val deviceModel: String = "Android Workstation",
    val androidVersion: String = "14",
    val cpuCores: Int = 8,
    val uptimeLabel: String = "00:00:00",
    val isDefaultHomeLauncher: Boolean = false
)

data class VirtualFileItem(
    val name: String,
    val relativePath: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModifiedMillis: Long,
    val extension: String
)

data class TerminalLine(
    val id: Long,
    val text: String,
    val isCommand: Boolean = false,
    val isError: Boolean = false,
    val isHighlight: Boolean = false
)
