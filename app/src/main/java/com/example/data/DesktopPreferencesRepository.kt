package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AccentPreset
import com.example.model.AndroidLaunchMode
import com.example.model.DesktopConfig
import com.example.model.DisplayResolutionPreset
import com.example.model.IconSizePreset
import com.example.model.PcAppType
import com.example.model.TaskbarAlignment
import com.example.model.TaskbarPosition
import com.example.model.WallpaperPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.desktopDataStore: DataStore<Preferences> by preferencesDataStore(name = "hyperdesk_prefs")

class DesktopPreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val WALLPAPER_DIM_ALPHA = floatPreferencesKey("wallpaper_dim_alpha")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val WINDOW_CORNER_RADIUS = intPreferencesKey("window_corner_radius")
        val TASKBAR_ALIGNMENT = stringPreferencesKey("taskbar_alignment")
        val TASKBAR_POSITION = stringPreferencesKey("taskbar_position")
        val ICON_SIZE_PRESET = stringPreferencesKey("icon_size_preset")
        val SINGLE_TAP_TO_OPEN = booleanPreferencesKey("single_tap_to_open")
        val SHOW_CLOCK_SECONDS = booleanPreferencesKey("show_clock_seconds")
        val SHOW_LOCK_SCREEN = booleanPreferencesKey("show_lock_screen")
        val USER_NAME = stringPreferencesKey("user_name")
        val DESKTOP_SHORTCUT_TOKENS = stringPreferencesKey("desktop_shortcut_tokens")
        val TASKBAR_PINNED_TOKENS = stringPreferencesKey("taskbar_pinned_tokens")
        val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
        val CUSTOM_LABELS = stringPreferencesKey("custom_labels")
        val AUTO_FULLSCREEN = booleanPreferencesKey("auto_fullscreen")
        val SCREEN_WIDTH_PERCENT = floatPreferencesKey("screen_width_percent")
        val DESKTOP_SCALE = floatPreferencesKey("desktop_scale")
        val RESOLUTION_PRESET = stringPreferencesKey("resolution_preset")
        val ANDROID_LAUNCH_MODE = stringPreferencesKey("android_launch_mode")
    }

    companion object {
        val DEFAULT_DESKTOP_TOKENS = listOf(
            "pc:THIS_PC",
            "pc:TERMINAL",
            "pc:TASK_MANAGER",
            "pc:NOTEPAD",
            "pc:BROWSER",
            "pc:CALCULATOR",
            "pc:APP_MANAGER",
            "pc:SETTINGS"
        )

        val DEFAULT_TASKBAR_TOKENS = listOf(
            "pc:THIS_PC",
            "pc:BROWSER",
            "pc:TERMINAL",
            "pc:APP_MANAGER",
            "pc:SETTINGS"
        )
    }

    val configFlow: Flow<DesktopConfig> = context.desktopDataStore.data.map { prefs ->
        DesktopConfig(
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            accentPreset = prefs[Keys.ACCENT_PRESET]?.let { runCatching { AccentPreset.valueOf(it) }.getOrNull() }
                ?: AccentPreset.HYPER_BLUE,
            wallpaperPreset = prefs[Keys.WALLPAPER_PRESET]?.let { runCatching { WallpaperPreset.valueOf(it) }.getOrNull() }
                ?: WallpaperPreset.AURORA,
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
            wallpaperDimAlpha = prefs[Keys.WALLPAPER_DIM_ALPHA] ?: 0.06f,
            glassOpacity = prefs[Keys.GLASS_OPACITY] ?: 0.90f,
            windowCornerRadiusDp = prefs[Keys.WINDOW_CORNER_RADIUS] ?: 10,
            taskbarAlignment = prefs[Keys.TASKBAR_ALIGNMENT]?.let { runCatching { TaskbarAlignment.valueOf(it) }.getOrNull() }
                ?: TaskbarAlignment.CENTER,
            taskbarPosition = prefs[Keys.TASKBAR_POSITION]?.let { runCatching { TaskbarPosition.valueOf(it) }.getOrNull() }
                ?: TaskbarPosition.BOTTOM,
            iconSizePreset = prefs[Keys.ICON_SIZE_PRESET]?.let { runCatching { IconSizePreset.valueOf(it) }.getOrNull() }
                ?: IconSizePreset.STANDARD,
            singleTapToOpen = prefs[Keys.SINGLE_TAP_TO_OPEN] ?: true,
            showClockSeconds = prefs[Keys.SHOW_CLOCK_SECONDS] ?: false,
            showLockScreenOnStart = prefs[Keys.SHOW_LOCK_SCREEN] ?: false,
            userName = prefs[Keys.USER_NAME] ?: "Administrator",
            autoFullscreen = prefs[Keys.AUTO_FULLSCREEN] ?: true,
            screenWidthPercent = (prefs[Keys.SCREEN_WIDTH_PERCENT] ?: 1.0f).coerceIn(0.65f, 1.0f),
            desktopScale = (prefs[Keys.DESKTOP_SCALE] ?: 1.0f).coerceIn(0.65f, 1.35f),
            resolutionPreset = prefs[Keys.RESOLUTION_PRESET]?.let {
                runCatching { DisplayResolutionPreset.valueOf(it) }.getOrNull()
            } ?: DisplayResolutionPreset.AUTO,
            androidLaunchMode = prefs[Keys.ANDROID_LAUNCH_MODE]?.let {
                runCatching { AndroidLaunchMode.valueOf(it) }.getOrNull()
            } ?: AndroidLaunchMode.IN_APP_WINDOW
        )
    }

    val desktopShortcutTokensFlow: Flow<List<String>> = context.desktopDataStore.data.map { prefs ->
        val raw = prefs[Keys.DESKTOP_SHORTCUT_TOKENS]
        if (raw.isNullOrBlank()) DEFAULT_DESKTOP_TOKENS
        else raw.split("|").filter { it.isNotBlank() }
    }

    val taskbarPinnedTokensFlow: Flow<List<String>> = context.desktopDataStore.data.map { prefs ->
        val raw = prefs[Keys.TASKBAR_PINNED_TOKENS]
        if (raw.isNullOrBlank()) DEFAULT_TASKBAR_TOKENS
        else raw.split("|").filter { it.isNotBlank() }
    }

    val hiddenPackagesFlow: Flow<Set<String>> = context.desktopDataStore.data.map { prefs ->
        prefs[Keys.HIDDEN_PACKAGES] ?: emptySet()
    }

    val customLabelsFlow: Flow<Map<String, String>> = context.desktopDataStore.data.map { prefs ->
        val raw = prefs[Keys.CUSTOM_LABELS] ?: return@map emptyMap()
        raw.split(";;").mapNotNull { entry ->
            val idx = entry.indexOf("::")
            if (idx > 0) entry.substring(0, idx) to entry.substring(idx + 2) else null
        }.toMap()
    }

    suspend fun updateConfig(transform: (DesktopConfig) -> DesktopConfig) {
        context.desktopDataStore.edit { prefs ->
            val current = DesktopConfig(
                darkTheme = prefs[Keys.DARK_THEME] ?: true,
                accentPreset = prefs[Keys.ACCENT_PRESET]?.let { runCatching { AccentPreset.valueOf(it) }.getOrNull() } ?: AccentPreset.HYPER_BLUE,
                wallpaperPreset = prefs[Keys.WALLPAPER_PRESET]?.let { runCatching { WallpaperPreset.valueOf(it) }.getOrNull() } ?: WallpaperPreset.AURORA,
                customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
                wallpaperDimAlpha = prefs[Keys.WALLPAPER_DIM_ALPHA] ?: 0.06f,
                glassOpacity = prefs[Keys.GLASS_OPACITY] ?: 0.90f,
                windowCornerRadiusDp = prefs[Keys.WINDOW_CORNER_RADIUS] ?: 10,
                taskbarAlignment = prefs[Keys.TASKBAR_ALIGNMENT]?.let { runCatching { TaskbarAlignment.valueOf(it) }.getOrNull() } ?: TaskbarAlignment.CENTER,
                taskbarPosition = prefs[Keys.TASKBAR_POSITION]?.let { runCatching { TaskbarPosition.valueOf(it) }.getOrNull() } ?: TaskbarPosition.BOTTOM,
                iconSizePreset = prefs[Keys.ICON_SIZE_PRESET]?.let { runCatching { IconSizePreset.valueOf(it) }.getOrNull() } ?: IconSizePreset.STANDARD,
                singleTapToOpen = prefs[Keys.SINGLE_TAP_TO_OPEN] ?: true,
                showClockSeconds = prefs[Keys.SHOW_CLOCK_SECONDS] ?: false,
                showLockScreenOnStart = prefs[Keys.SHOW_LOCK_SCREEN] ?: false,
                userName = prefs[Keys.USER_NAME] ?: "Administrator",
                autoFullscreen = prefs[Keys.AUTO_FULLSCREEN] ?: true,
                screenWidthPercent = (prefs[Keys.SCREEN_WIDTH_PERCENT] ?: 1.0f).coerceIn(0.65f, 1.0f),
                desktopScale = (prefs[Keys.DESKTOP_SCALE] ?: 1.0f).coerceIn(0.65f, 1.35f),
                resolutionPreset = prefs[Keys.RESOLUTION_PRESET]?.let {
                    runCatching { DisplayResolutionPreset.valueOf(it) }.getOrNull()
                } ?: DisplayResolutionPreset.AUTO,
                androidLaunchMode = prefs[Keys.ANDROID_LAUNCH_MODE]?.let {
                    runCatching { AndroidLaunchMode.valueOf(it) }.getOrNull()
                } ?: AndroidLaunchMode.IN_APP_WINDOW
            )
            val updated = transform(current)
            prefs[Keys.DARK_THEME] = updated.darkTheme
            prefs[Keys.ACCENT_PRESET] = updated.accentPreset.name
            prefs[Keys.WALLPAPER_PRESET] = updated.wallpaperPreset.name
            if (updated.customWallpaperUri != null) {
                prefs[Keys.CUSTOM_WALLPAPER_URI] = updated.customWallpaperUri
            } else {
                prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
            }
            prefs[Keys.WALLPAPER_DIM_ALPHA] = updated.wallpaperDimAlpha
            prefs[Keys.GLASS_OPACITY] = updated.glassOpacity
            prefs[Keys.WINDOW_CORNER_RADIUS] = updated.windowCornerRadiusDp
            prefs[Keys.TASKBAR_ALIGNMENT] = updated.taskbarAlignment.name
            prefs[Keys.TASKBAR_POSITION] = updated.taskbarPosition.name
            prefs[Keys.ICON_SIZE_PRESET] = updated.iconSizePreset.name
            prefs[Keys.SINGLE_TAP_TO_OPEN] = updated.singleTapToOpen
            prefs[Keys.SHOW_CLOCK_SECONDS] = updated.showClockSeconds
            prefs[Keys.SHOW_LOCK_SCREEN] = updated.showLockScreenOnStart
            prefs[Keys.USER_NAME] = updated.userName.ifBlank { "Administrator" }
            prefs[Keys.AUTO_FULLSCREEN] = updated.autoFullscreen
            prefs[Keys.SCREEN_WIDTH_PERCENT] = updated.screenWidthPercent.coerceIn(0.65f, 1.0f)
            prefs[Keys.DESKTOP_SCALE] = updated.desktopScale.coerceIn(0.65f, 1.35f)
            prefs[Keys.RESOLUTION_PRESET] = updated.resolutionPreset.name
            prefs[Keys.ANDROID_LAUNCH_MODE] = updated.androidLaunchMode.name
        }
    }

    suspend fun setDesktopShortcutTokens(tokens: List<String>) {
        context.desktopDataStore.edit { prefs ->
            prefs[Keys.DESKTOP_SHORTCUT_TOKENS] = tokens.distinct().joinToString("|")
        }
    }

    suspend fun setTaskbarPinnedTokens(tokens: List<String>) {
        context.desktopDataStore.edit { prefs ->
            prefs[Keys.TASKBAR_PINNED_TOKENS] = tokens.distinct().joinToString("|")
        }
    }

    suspend fun toggleHiddenPackage(packageName: String) {
        context.desktopDataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet()
            prefs[Keys.HIDDEN_PACKAGES] = if (packageName in current) current - packageName else current + packageName
        }
    }

    suspend fun setCustomLabel(token: String, label: String) {
        context.desktopDataStore.edit { prefs ->
            val current = (prefs[Keys.CUSTOM_LABELS] ?: "")
                .split(";;")
                .mapNotNull { entry ->
                    val idx = entry.indexOf("::")
                    if (idx > 0) entry.substring(0, idx) to entry.substring(idx + 2) else null
                }
                .toMap()
                .toMutableMap()
            val sanitized = label.replace(";;", " ").replace("::", " ").trim()
            if (sanitized.isEmpty()) current.remove(token) else current[token] = sanitized
            prefs[Keys.CUSTOM_LABELS] = current.entries.joinToString(";;") { "${it.key}::${it.value}" }
        }
    }

    suspend fun resetDesktopLayout() {
        context.desktopDataStore.edit { prefs ->
            prefs[Keys.DESKTOP_SHORTCUT_TOKENS] = DEFAULT_DESKTOP_TOKENS.joinToString("|")
            prefs[Keys.TASKBAR_PINNED_TOKENS] = DEFAULT_TASKBAR_TOKENS.joinToString("|")
            prefs[Keys.HIDDEN_PACKAGES] = emptySet()
            prefs.remove(Keys.CUSTOM_LABELS)
        }
    }
}
