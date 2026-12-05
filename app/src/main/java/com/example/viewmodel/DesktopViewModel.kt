package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Rect
import android.media.AudioManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.DesktopPreferencesRepository
import com.example.data.PcFileSystemRepository
import com.example.data.SystemTelemetryRepository
import com.example.model.AccentPreset
import com.example.model.AndroidLaunchMode
import com.example.model.DesktopConfig
import com.example.model.DesktopShortcut
import com.example.model.DesktopWindow
import com.example.model.DisplayResolutionPreset
import com.example.model.IconSizePreset
import com.example.model.InstalledAppInfo
import com.example.model.PcAppType
import com.example.model.ShortcutTarget
import com.example.model.SystemTelemetry
import com.example.model.TaskbarAlignment
import com.example.model.TaskbarPosition
import com.example.model.TerminalLine
import com.example.model.VirtualFileItem
import com.example.model.WallpaperPreset
import com.example.model.WindowMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

data class DesktopUiState(
    val config: DesktopConfig = DesktopConfig(),
    val windows: List<DesktopWindow> = emptyList(),
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val desktopShortcuts: List<DesktopShortcut> = emptyList(),
    val taskbarPinnedShortcuts: List<DesktopShortcut> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val telemetry: SystemTelemetry = SystemTelemetry(),
    val isStartMenuOpen: Boolean = false,
    val isActionCenterOpen: Boolean = false,
    val isTaskViewOpen: Boolean = false,
    val isLocked: Boolean = false,
    val selectedShortcutId: String? = null,
    val contextMenuShortcut: DesktopShortcut? = null,
    val renameTargetShortcut: DesktopShortcut? = null,
    val statusToast: String? = null,
    val explorerCurrentPath: String = "",
    val explorerItems: List<VirtualFileItem> = emptyList(),
    val notepadCurrentPath: String = "Desktop/Welcome.txt",
    val notepadContent: String = "",
    val notepadDirty: Boolean = false,
    val terminalCurrentDir: String = "",
    val terminalLines: List<TerminalLine> = emptyList(),
    val mediaVolumePercent: Int = 70
)

class DesktopViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = DesktopPreferencesRepository(application)
    private val appRepo = AppRepository(application)
    private val telemetryRepo = SystemTelemetryRepository(application, appRepo)
    private val fsRepo = PcFileSystemRepository(application)
    private val audioManager = application.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private val windowCounter = AtomicInteger(1)
    private val zCounter = AtomicInteger(10)
    private val terminalLineId = AtomicLong(100L)

    private val windowsFlow = MutableStateFlow<List<DesktopWindow>>(emptyList())
    private val installedAppsFlow = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    private val telemetryFlow = telemetryRepo.observeTelemetry(3000L)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), telemetryRepo.readSnapshot())

    private val overlaysFlow = MutableStateFlow(OverlayState())
    private val workspaceDataFlow = MutableStateFlow(WorkspaceAppState())

    private data class OverlayState(
        val isStartMenuOpen: Boolean = false,
        val isActionCenterOpen: Boolean = false,
        val isTaskViewOpen: Boolean = false,
        val isLocked: Boolean = false,
        val selectedShortcutId: String? = null,
        val contextMenuShortcut: DesktopShortcut? = null,
        val renameTargetShortcut: DesktopShortcut? = null,
        val statusToast: String? = null,
        val mediaVolumePercent: Int = 70
    )

    private data class WorkspaceAppState(
        val explorerCurrentPath: String = "",
        val explorerItems: List<VirtualFileItem> = emptyList(),
        val notepadCurrentPath: String = "Desktop/Welcome.txt",
        val notepadContent: String = "",
        val notepadDirty: Boolean = false,
        val terminalCurrentDir: String = "",
        val terminalLines: List<TerminalLine> = listOf(
            TerminalLine(1L, "HyperShell v1.2 [HyperDesk Kernel 6.8-android]", isHighlight = true),
            TerminalLine(2L, "Type 'help' for available commands or 'neofetch' for system summary.")
        )
    )

    private val baseDataFlow = combine(
        prefsRepo.configFlow.onStart { emit(DesktopConfig()) },
        prefsRepo.desktopShortcutTokensFlow.onStart { emit(DesktopPreferencesRepository.DEFAULT_DESKTOP_TOKENS) },
        prefsRepo.taskbarPinnedTokensFlow.onStart { emit(DesktopPreferencesRepository.DEFAULT_TASKBAR_TOKENS) },
        prefsRepo.hiddenPackagesFlow.onStart { emit(emptySet()) },
        prefsRepo.customLabelsFlow.onStart { emit(emptyMap()) }
    ) { config, desktopTokens, taskbarTokens, hiddenPkgs, customLabels ->
        PersistedBundle(config, desktopTokens, taskbarTokens, hiddenPkgs, customLabels)
    }

    private data class PersistedBundle(
        val config: DesktopConfig,
        val desktopTokens: List<String>,
        val taskbarTokens: List<String>,
        val hiddenPackages: Set<String>,
        val customLabels: Map<String, String>
    )

    val uiState: StateFlow<DesktopUiState> = combine(
        baseDataFlow,
        windowsFlow,
        installedAppsFlow,
        telemetryFlow,
        combine(overlaysFlow, workspaceDataFlow) { o, w -> o to w }
    ) { persisted, windows, apps, telemetry, (overlays, workspace) ->
        val appsByPkg = apps.associateBy { it.packageName }
        val desktopShortcuts = persisted.desktopTokens.mapNotNull { token ->
            resolveShortcut(token, appsByPkg, persisted.customLabels)
        }
        val taskbarShortcuts = persisted.taskbarTokens.mapNotNull { token ->
            resolveShortcut(token, appsByPkg, persisted.customLabels)
        }
        DesktopUiState(
            config = persisted.config,
            windows = windows,
            installedApps = apps,
            desktopShortcuts = desktopShortcuts,
            taskbarPinnedShortcuts = taskbarShortcuts,
            hiddenPackages = persisted.hiddenPackages,
            telemetry = telemetry,
            isStartMenuOpen = overlays.isStartMenuOpen,
            isActionCenterOpen = overlays.isActionCenterOpen,
            isTaskViewOpen = overlays.isTaskViewOpen,
            isLocked = overlays.isLocked,
            selectedShortcutId = overlays.selectedShortcutId,
            contextMenuShortcut = overlays.contextMenuShortcut,
            renameTargetShortcut = overlays.renameTargetShortcut,
            statusToast = overlays.statusToast,
            explorerCurrentPath = workspace.explorerCurrentPath,
            explorerItems = workspace.explorerItems,
            notepadCurrentPath = workspace.notepadCurrentPath,
            notepadContent = workspace.notepadContent,
            notepadDirty = workspace.notepadDirty,
            terminalCurrentDir = workspace.terminalCurrentDir,
            terminalLines = workspace.terminalLines,
            mediaVolumePercent = overlays.mediaVolumePercent
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DesktopUiState())

    init {
        refreshInstalledApps()
        refreshExplorer("")
        loadInitialNotepad()
        syncCurrentVolume()
        viewModelScope.launch {
            val initialConfig = prefsRepo.configFlow.first()
            if (initialConfig.showLockScreenOnStart) {
                overlaysFlow.update { it.copy(isLocked = true) }
            }
        }
    }

    private fun syncCurrentVolume() {
        val am = audioManager ?: return
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        val pct = ((cur * 100f) / max).toInt().coerceIn(0, 100)
        overlaysFlow.update { it.copy(mediaVolumePercent = pct) }
    }

    fun setMediaVolume(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        overlaysFlow.update { it.copy(mediaVolumePercent = clamped) }
        val am = audioManager ?: return
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = ((clamped / 100f) * max).toInt().coerceIn(0, max)
        runCatching { am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0) }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            val apps = appRepo.loadInstalledApps()
            installedAppsFlow.value = apps
        }
    }

    private fun resolveShortcut(
        token: String,
        appsByPkg: Map<String, InstalledAppInfo>,
        customLabels: Map<String, String>
    ): DesktopShortcut? {
        return when {
            token.startsWith("pc:") -> {
                val typeName = token.removePrefix("pc:")
                val type = runCatching { PcAppType.valueOf(typeName) }.getOrNull() ?: return null
                DesktopShortcut(
                    id = token,
                    label = customLabels[token] ?: type.shortLabel,
                    target = ShortcutTarget.PcApp(type)
                )
            }
            token.startsWith("app:") -> {
                val pkg = token.removePrefix("app:")
                val app = appsByPkg[pkg] ?: return null
                DesktopShortcut(
                    id = token,
                    label = customLabels[token] ?: app.label,
                    target = ShortcutTarget.AndroidApp(pkg)
                )
            }
            else -> null
        }
    }

    private fun loadInitialNotepad() {
        viewModelScope.launch {
            val content = fsRepo.readFile("Desktop/Welcome.txt")
            workspaceDataFlow.update {
                it.copy(
                    notepadCurrentPath = "Desktop/Welcome.txt",
                    notepadContent = content,
                    notepadDirty = false
                )
            }
        }
    }

    fun openShortcut(shortcut: DesktopShortcut) {
        closeTransientOverlays()
        when (val target = shortcut.target) {
            is ShortcutTarget.PcApp -> openPcApp(target.type)
            is ShortcutTarget.AndroidApp -> launchAndroidApp(target.packageName)
        }
    }

    fun openPcApp(appType: PcAppType, initialArg: String? = null) {
        closeTransientOverlays()
        val existing = if (appType == PcAppType.ANDROID_APP) {
            windowsFlow.value.firstOrNull { it.appType == PcAppType.ANDROID_APP && it.initialArg == initialArg }
        } else {
            windowsFlow.value.firstOrNull { it.appType == appType }
        }
        if (existing != null && (appType == PcAppType.ANDROID_APP || initialArg == null)) {
            focusWindow(existing.id)
            return
        }
        if (existing != null && appType == PcAppType.NOTEPAD && initialArg != null) {
            loadFileInNotepad(initialArg)
            focusWindow(existing.id)
            return
        }
        if (appType == PcAppType.NOTEPAD && initialArg != null) {
            loadFileInNotepad(initialArg)
        }
        if (appType == PcAppType.THIS_PC) {
            refreshExplorer(workspaceDataFlow.value.explorerCurrentPath)
        }
        val count = windowsFlow.value.size
        val stepOffset = (count % 5) * 20f
        val (defaultW, defaultH) = when (appType) {
            PcAppType.CALCULATOR -> 360f to 330f
            PcAppType.TERMINAL -> 560f to 335f
            PcAppType.BROWSER -> 640f to 355f
            PcAppType.SETTINGS -> 680f to 360f
            PcAppType.THIS_PC -> 620f to 350f
            PcAppType.ANDROID_APP -> 620f to 355f
            else -> 580f to 345f
        }
        val windowTitle = if (appType == PcAppType.ANDROID_APP && initialArg != null) {
            installedAppsFlow.value.firstOrNull { it.packageName == initialArg }?.label ?: initialArg
        } else {
            appType.title
        }
        val newWindow = DesktopWindow(
            id = "win_${windowCounter.getAndIncrement()}",
            appType = appType,
            title = windowTitle,
            isMinimized = false,
            windowMode = WindowMode.FLOATING,
            offsetX = 76f + stepOffset,
            offsetY = 14f + stepOffset,
            widthDp = defaultW,
            heightDp = defaultH,
            zIndex = zCounter.incrementAndGet(),
            initialArg = initialArg
        )
        windowsFlow.update { it + newWindow }
    }

    fun focusWindow(windowId: String) {
        val nextZ = zCounter.incrementAndGet()
        windowsFlow.update { list ->
            list.map { win ->
                if (win.id == windowId) win.copy(isMinimized = false, zIndex = nextZ) else win
            }
        }
    }

    fun toggleTaskbarWindow(windowId: String) {
        closeTransientOverlays()
        val list = windowsFlow.value
        val target = list.firstOrNull { it.id == windowId } ?: return
        val topActive = list.filter { !it.isMinimized }.maxByOrNull { it.zIndex }
        if (!target.isMinimized && topActive?.id == target.id) {
            minimizeWindow(windowId)
        } else {
            focusWindow(windowId)
        }
    }

    fun minimizeWindow(windowId: String) {
        windowsFlow.update { list ->
            list.map { if (it.id == windowId) it.copy(isMinimized = true) else it }
        }
    }

    fun closeWindow(windowId: String) {
        windowsFlow.update { list -> list.filterNot { it.id == windowId } }
    }

    fun toggleMaximizeWindow(windowId: String) {
        val nextZ = zCounter.incrementAndGet()
        windowsFlow.update { list ->
            list.map { win ->
                if (win.id == windowId) {
                    val newMode = if (win.windowMode == WindowMode.MAXIMIZED) WindowMode.FLOATING else WindowMode.MAXIMIZED
                    win.copy(windowMode = newMode, isMinimized = false, zIndex = nextZ)
                } else win
            }
        }
    }

    fun snapWindow(windowId: String, mode: WindowMode) {
        val nextZ = zCounter.incrementAndGet()
        windowsFlow.update { list ->
            list.map { win ->
                if (win.id == windowId) {
                    val resolved = if (win.windowMode == mode) WindowMode.FLOATING else mode
                    win.copy(windowMode = resolved, isMinimized = false, zIndex = nextZ)
                } else win
            }
        }
    }

    fun moveWindow(windowId: String, deltaXDp: Float, deltaYDp: Float, maxWidthDp: Float, maxHeightDp: Float) {
        windowsFlow.update { list ->
            list.map { win ->
                if (win.id == windowId) {
                    val restoredMode = if (win.windowMode != WindowMode.FLOATING) WindowMode.FLOATING else win.windowMode
                    val newX = (win.offsetX + deltaXDp).coerceIn(-win.widthDp + 100f, (maxWidthDp - 80f).coerceAtLeast(40f))
                    val newY = (win.offsetY + deltaYDp).coerceIn(0f, (maxHeightDp - 64f).coerceAtLeast(40f))
                    win.copy(windowMode = restoredMode, offsetX = newX, offsetY = newY)
                } else win
            }
        }
    }

    fun resizeWindow(windowId: String, deltaWDp: Float, deltaHDp: Float, maxWidthDp: Float, maxHeightDp: Float) {
        windowsFlow.update { list ->
            list.map { win ->
                if (win.id == windowId) {
                    val newW = (win.widthDp + deltaWDp).coerceIn(260f, maxWidthDp.coerceAtLeast(280f))
                    val newH = (win.heightDp + deltaHDp).coerceIn(260f, maxHeightDp.coerceAtLeast(280f))
                    win.copy(windowMode = WindowMode.FLOATING, widthDp = newW, heightDp = newH)
                } else win
            }
        }
    }

    fun minimizeAllWindows() {
        closeTransientOverlays()
        windowsFlow.update { list -> list.map { it.copy(isMinimized = true) } }
    }

    fun cascadeWindows() {
        closeTransientOverlays()
        windowsFlow.update { list ->
            list.mapIndexed { idx, win ->
                win.copy(
                    isMinimized = false,
                    windowMode = WindowMode.FLOATING,
                    offsetX = 16f + (idx % 6) * 24f,
                    offsetY = 16f + (idx % 6) * 24f,
                    zIndex = zCounter.incrementAndGet()
                )
            }
        }
    }

    fun tileWindows() {
        closeTransientOverlays()
        val list = windowsFlow.value
        if (list.isEmpty()) return
        if (list.size == 1) {
            snapWindow(list[0].id, WindowMode.MAXIMIZED)
            return
        }
        windowsFlow.update { wins ->
            wins.mapIndexed { idx, win ->
                val mode = if (idx % 2 == 0) WindowMode.SNAP_LEFT else WindowMode.SNAP_RIGHT
                win.copy(isMinimized = false, windowMode = mode, zIndex = zCounter.incrementAndGet())
            }
        }
    }

    fun toggleStartMenu() {
        overlaysFlow.update {
            it.copy(
                isStartMenuOpen = !it.isStartMenuOpen,
                isActionCenterOpen = false,
                isTaskViewOpen = false,
                contextMenuShortcut = null
            )
        }
    }

    fun toggleActionCenter() {
        syncCurrentVolume()
        overlaysFlow.update {
            it.copy(
                isActionCenterOpen = !it.isActionCenterOpen,
                isStartMenuOpen = false,
                isTaskViewOpen = false,
                contextMenuShortcut = null
            )
        }
    }

    fun toggleTaskView() {
        overlaysFlow.update {
            it.copy(
                isTaskViewOpen = !it.isTaskViewOpen,
                isStartMenuOpen = false,
                isActionCenterOpen = false,
                contextMenuShortcut = null
            )
        }
    }

    fun closeTransientOverlays() {
        overlaysFlow.update {
            it.copy(
                isStartMenuOpen = false,
                isActionCenterOpen = false,
                isTaskViewOpen = false,
                contextMenuShortcut = null
            )
        }
    }

    fun lockDesktop() {
        closeTransientOverlays()
        overlaysFlow.update { it.copy(isLocked = true) }
    }

    fun unlockDesktop() {
        overlaysFlow.update { it.copy(isLocked = false) }
    }

    fun selectShortcut(id: String?) {
        overlaysFlow.update { it.copy(selectedShortcutId = id, contextMenuShortcut = null) }
    }

    fun showShortcutContextMenu(shortcut: DesktopShortcut) {
        overlaysFlow.update { it.copy(selectedShortcutId = shortcut.id, contextMenuShortcut = shortcut) }
    }

    fun openRenameDialog(shortcut: DesktopShortcut) {
        overlaysFlow.update { it.copy(contextMenuShortcut = null, renameTargetShortcut = shortcut) }
    }

    fun dismissRenameDialog() {
        overlaysFlow.update { it.copy(renameTargetShortcut = null) }
    }

    fun confirmRenameShortcut(token: String, newName: String) {
        viewModelScope.launch {
            prefsRepo.setCustomLabel(token, newName)
            overlaysFlow.update { it.copy(renameTargetShortcut = null) }
            showToast("Shortcut renamed")
        }
    }

    fun showToast(message: String) {
        overlaysFlow.update { it.copy(statusToast = message) }
    }

    fun clearToast() {
        overlaysFlow.update { it.copy(statusToast = null) }
    }

    // Android App Actions
    fun launchAndroidApp(packageName: String) {
        closeTransientOverlays()
        when (uiState.value.config.androidLaunchMode) {
            AndroidLaunchMode.IN_APP_WINDOW -> openPcApp(PcAppType.ANDROID_APP, initialArg = packageName)
            AndroidLaunchMode.FREEFORM_WINDOW -> {
                openPcApp(PcAppType.ANDROID_APP, initialArg = packageName)
                if (!appRepo.launchAppInFreeform(packageName, null)) {
                    showToast("Opened inside HyperDesk window")
                }
            }
            AndroidLaunchMode.SPLIT_SCREEN -> {
                if (!appRepo.launchAppAdjacent(packageName)) {
                    openPcApp(PcAppType.ANDROID_APP, initialArg = packageName)
                }
            }
            AndroidLaunchMode.FULLSCREEN -> {
                if (!appRepo.launchApp(packageName)) {
                    showToast("Unable to launch $packageName")
                }
            }
        }
    }

    fun openAndroidAppInWindow(packageName: String) {
        openPcApp(PcAppType.ANDROID_APP, initialArg = packageName)
    }

    fun launchAndroidAppInFreeform(packageName: String, bounds: Rect?) {
        if (!appRepo.launchAppInFreeform(packageName, bounds)) {
            showToast("Unable to launch freeform window for $packageName")
        }
    }

    fun launchAndroidAppAdjacent(packageName: String) {
        if (!appRepo.launchAppAdjacent(packageName)) {
            showToast("Split-screen launch unavailable for $packageName")
        }
    }

    fun launchAndroidAppFullscreen(packageName: String) {
        if (!appRepo.launchApp(packageName)) {
            showToast("Unable to launch $packageName")
        }
    }

    fun openDeveloperOptions() {
        if (!appRepo.openDeveloperOptions()) {
            showToast("Enable Developer Options in Android Settings to allow Freeform Windows")
        }
    }

    fun isFreeformFeatureAvailable(): Boolean = appRepo.isFreeformFeatureAvailable()

    fun openAndroidAppInfo(packageName: String) {
        closeTransientOverlays()
        appRepo.openAppInfo(packageName)
    }

    fun uninstallAndroidApp(packageName: String) {
        closeTransientOverlays()
        appRepo.requestUninstall(packageName)
    }

    fun openHomeLauncherSettings() {
        closeTransientOverlays()
        if (!appRepo.openHomeLauncherSettings()) {
            showToast("Open Android Settings > Apps > Default apps > Home app")
        }
    }

    // Pinning & Hiding
    fun togglePinToDesktop(token: String) {
        viewModelScope.launch {
            val current = prefsRepo.desktopShortcutTokensFlow.first()
            val updated = if (token in current) current - token else current + token
            prefsRepo.setDesktopShortcutTokens(updated)
            overlaysFlow.update { it.copy(contextMenuShortcut = null) }
            showToast(if (token in current) "Removed from Desktop" else "Pinned to Desktop")
        }
    }

    fun pinMultipleToDesktop(tokens: List<String>) {
        if (tokens.isEmpty()) return
        viewModelScope.launch {
            val current = prefsRepo.desktopShortcutTokensFlow.first()
            val updated = (current + tokens).distinct()
            prefsRepo.setDesktopShortcutTokens(updated)
            showToast("Added ${tokens.size} apps to Desktop")
        }
    }

    fun togglePinToTaskbar(token: String) {
        viewModelScope.launch {
            val current = prefsRepo.taskbarPinnedTokensFlow.first()
            val updated = if (token in current) current - token else current + token
            prefsRepo.setTaskbarPinnedTokens(updated)
            overlaysFlow.update { it.copy(contextMenuShortcut = null) }
            showToast(if (token in current) "Unpinned from Taskbar" else "Pinned to Taskbar")
        }
    }

    fun toggleHidePackage(packageName: String) {
        viewModelScope.launch {
            prefsRepo.toggleHiddenPackage(packageName)
            showToast("Updated hidden apps list")
        }
    }

    fun resetDesktopLayout() {
        viewModelScope.launch {
            prefsRepo.resetDesktopLayout()
            showToast("Desktop shortcuts and taskbar reset to default")
        }
    }

    // Config Updates
    fun setDarkTheme(dark: Boolean) = updateConfig { it.copy(darkTheme = dark) }
    fun setAccentPreset(preset: AccentPreset) = updateConfig { it.copy(accentPreset = preset) }
    fun setWallpaperPreset(preset: WallpaperPreset) = updateConfig { it.copy(wallpaperPreset = preset) }
    fun setCustomWallpaperUri(uri: String) = updateConfig {
        it.copy(wallpaperPreset = WallpaperPreset.CUSTOM_URI, customWallpaperUri = uri)
    }
    fun setWallpaperDimAlpha(alpha: Float) = updateConfig { it.copy(wallpaperDimAlpha = alpha.coerceIn(0f, 0.7f)) }
    fun setGlassOpacity(opacity: Float) = updateConfig { it.copy(glassOpacity = opacity.coerceIn(0.65f, 1f)) }
    fun setWindowCornerRadius(dp: Int) = updateConfig { it.copy(windowCornerRadiusDp = dp.coerceIn(4, 24)) }
    fun setTaskbarAlignment(alignment: TaskbarAlignment) = updateConfig { it.copy(taskbarAlignment = alignment) }
    fun setTaskbarPosition(position: TaskbarPosition) = updateConfig { it.copy(taskbarPosition = position) }
    fun setIconSizePreset(preset: IconSizePreset) = updateConfig { it.copy(iconSizePreset = preset) }
    fun setSingleTapToOpen(singleTap: Boolean) = updateConfig { it.copy(singleTapToOpen = singleTap) }
    fun setShowClockSeconds(show: Boolean) = updateConfig { it.copy(showClockSeconds = show) }
    fun setShowLockScreenOnStart(show: Boolean) = updateConfig { it.copy(showLockScreenOnStart = show) }
    fun setUserName(name: String) = updateConfig { it.copy(userName = name) }
    fun setAutoFullscreen(enabled: Boolean) = updateConfig { it.copy(autoFullscreen = enabled) }
    fun setScreenWidthPercent(percent: Float) = updateConfig {
        it.copy(screenWidthPercent = percent.coerceIn(0.65f, 1.0f))
    }
    fun setDesktopScale(scale: Float) = updateConfig {
        it.copy(
            desktopScale = scale.coerceIn(0.65f, 1.35f),
            resolutionPreset = DisplayResolutionPreset.CUSTOM
        )
    }
    fun setResolutionPreset(preset: DisplayResolutionPreset) = updateConfig {
        it.copy(resolutionPreset = preset)
    }
    fun setAndroidLaunchMode(mode: AndroidLaunchMode) = updateConfig {
        it.copy(androidLaunchMode = mode)
    }

    private fun updateConfig(transform: (DesktopConfig) -> DesktopConfig) {
        viewModelScope.launch {
            prefsRepo.updateConfig(transform)
        }
    }

    // File Explorer Actions
    fun refreshExplorer(path: String = workspaceDataFlow.value.explorerCurrentPath) {
        viewModelScope.launch {
            val items = fsRepo.listDirectory(path)
            workspaceDataFlow.update { it.copy(explorerCurrentPath = path, explorerItems = items) }
        }
    }

    fun navigateExplorerUp() {
        val current = workspaceDataFlow.value.explorerCurrentPath
        if (current.isEmpty()) return
        val parent = current.substringBeforeLast("/", "")
        refreshExplorer(parent)
    }

    fun createExplorerFolder(name: String) {
        viewModelScope.launch {
            val ok = fsRepo.createFolder(workspaceDataFlow.value.explorerCurrentPath, name)
            if (ok) refreshExplorer() else showToast("Could not create folder '$name'")
        }
    }

    fun createExplorerFile(name: String) {
        viewModelScope.launch {
            val safe = name.trim().ifEmpty { return@launch }
            val parent = workspaceDataFlow.value.explorerCurrentPath
            val path = if (parent.isEmpty()) safe else "$parent/$safe"
            if (fsRepo.writeFile(path, "")) {
                refreshExplorer()
            } else {
                showToast("Could not create file '$safe'")
            }
        }
    }

    fun deleteExplorerItem(relativePath: String) {
        viewModelScope.launch {
            if (fsRepo.deleteItem(relativePath)) refreshExplorer()
        }
    }

    fun renameExplorerItem(relativePath: String, newName: String) {
        viewModelScope.launch {
            if (fsRepo.renameItem(relativePath, newName)) refreshExplorer()
        }
    }

    // Notepad Actions
    fun loadFileInNotepad(relativePath: String) {
        viewModelScope.launch {
            val content = fsRepo.readFile(relativePath)
            workspaceDataFlow.update {
                it.copy(notepadCurrentPath = relativePath, notepadContent = content, notepadDirty = false)
            }
        }
    }

    fun updateNotepadContent(newContent: String) {
        workspaceDataFlow.update { it.copy(notepadContent = newContent, notepadDirty = true) }
    }

    fun createNewNotepadBuffer(path: String = "Documents/Untitled.txt") {
        workspaceDataFlow.update {
            it.copy(notepadCurrentPath = path, notepadContent = "", notepadDirty = false)
        }
    }

    fun saveNotepadFile(targetPath: String = workspaceDataFlow.value.notepadCurrentPath) {
        viewModelScope.launch {
            val ok = fsRepo.writeFile(targetPath, workspaceDataFlow.value.notepadContent)
            if (ok) {
                workspaceDataFlow.update { it.copy(notepadCurrentPath = targetPath, notepadDirty = false) }
                refreshExplorer()
                showToast("Saved $targetPath")
            } else {
                showToast("Failed to save $targetPath")
            }
        }
    }

    // Terminal Actions
    fun runTerminalCommand(rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return

        val currentDir = workspaceDataFlow.value.terminalCurrentDir
        val promptPrefix = if (currentDir.isEmpty()) "C:\\HyperDesk>" else "C:\\HyperDesk\\${currentDir.replace('/', '\\')}>"
        appendTerminalLine("$promptPrefix $trimmed", isCommand = true)

        val parts = trimmed.split(Regex("\\s+"))
        val cmd = parts[0].lowercase()
        val args = parts.drop(1)

        viewModelScope.launch {
            when (cmd) {
                "help" -> {
                    appendTerminalLine("Available HyperShell Commands:", isHighlight = true)
                    appendTerminalLine("  ls [dir]        List files & folders in PC drive")
                    appendTerminalLine("  cd <dir>        Change directory (.. for parent, / for root)")
                    appendTerminalLine("  pwd             Print current working path")
                    appendTerminalLine("  mkdir <name>    Create a new folder")
                    appendTerminalLine("  touch <file>    Create an empty file")
                    appendTerminalLine("  cat <file>      Print file contents")
                    appendTerminalLine("  echo <text>     Print text to terminal")
                    appendTerminalLine("  rm <target>     Delete file or folder")
                    appendTerminalLine("  neofetch        Display PC & Android hardware summary")
                    appendTerminalLine("  ps              List active HyperDesk windows")
                    appendTerminalLine("  apps            List installed Android packages count")
                    appendTerminalLine("  open <app>      Open PC app (explorer, notepad, browser, calc, settings, taskmgr)")
                    appendTerminalLine("  calc <a op b>   Quick math (e.g. calc 42 * 8)")
                    appendTerminalLine("  screen [w|full] Inspect or adjust width % and fullscreen mode")
                    appendTerminalLine("  date / whoami / uname / clear")
                }
                "screen", "res" -> {
                    val sub = args.firstOrNull()?.lowercase()
                    when (sub) {
                        "full", "fullscreen" -> {
                            val next = !uiState.value.config.autoFullscreen
                            setAutoFullscreen(next)
                            appendTerminalLine("Auto Fullscreen: ${if (next) "ON" else "OFF"}", isHighlight = true)
                        }
                        null -> {
                            val cfg = uiState.value.config
                            appendTerminalLine("Display Mode: Landscape Locked", isHighlight = true)
                            appendTerminalLine("  Preset: ${cfg.resolutionPreset.displayName}")
                            appendTerminalLine("  Screen Width: ${(cfg.screenWidthPercent * 100).toInt()}%")
                            appendTerminalLine("  UI Scale: ${String.format(Locale.US, "%.2fx", cfg.desktopScale)}")
                            appendTerminalLine("  Auto Fullscreen: ${if (cfg.autoFullscreen) "ON" else "OFF"}")
                        }
                        else -> {
                            val pct = sub.removeSuffix("%").toIntOrNull()
                            if (pct != null && pct in 65..100) {
                                setScreenWidthPercent(pct / 100f)
                                appendTerminalLine("Screen width set to $pct%", isHighlight = true)
                            } else {
                                appendTerminalLine("Usage: screen [65-100 | full]", isError = true)
                            }
                        }
                    }
                }
                "clear", "cls" -> {
                    workspaceDataFlow.update { it.copy(terminalLines = emptyList()) }
                }
                "pwd" -> {
                    val display = if (currentDir.isEmpty()) "C:/HyperDesk" else "C:/HyperDesk/$currentDir"
                    appendTerminalLine(display)
                }
                "whoami" -> {
                    appendTerminalLine(uiState.value.config.userName)
                }
                "date" -> {
                    val fmt = SimpleDateFormat("EEE, MMM dd yyyy HH:mm:ss z", Locale.US)
                    appendTerminalLine(fmt.format(Date()))
                }
                "uname" -> {
                    val t = telemetryFlow.value
                    appendTerminalLine("HyperDeskOS 1.2 (${t.deviceModel}) Android/${t.androidVersion} ${t.cpuCores}-Core")
                }
                "echo" -> {
                    appendTerminalLine(args.joinToString(" "))
                }
                "ls", "dir" -> {
                    val target = if (args.isEmpty()) currentDir else resolveTerminalPath(currentDir, args[0])
                    val items = fsRepo.listDirectory(target)
                    if (items.isEmpty()) {
                        appendTerminalLine("(empty directory)")
                    } else {
                        items.forEach { item ->
                            val tag = if (item.isDirectory) "<DIR> " else "${item.sizeBytes}B  "
                            appendTerminalLine("  $tag ${item.name}", isHighlight = item.isDirectory)
                        }
                    }
                    refreshExplorer()
                }
                "cd" -> {
                    val destArg = args.firstOrNull() ?: ""
                    val nextPath = resolveTerminalPath(currentDir, destArg)
                    if (nextPath.isEmpty() || (fsRepo.exists(nextPath) && fsRepo.isDirectory(nextPath))) {
                        workspaceDataFlow.update { it.copy(terminalCurrentDir = nextPath) }
                    } else {
                        appendTerminalLine("cd: directory not found: $destArg", isError = true)
                    }
                }
                "mkdir" -> {
                    val name = args.firstOrNull()
                    if (name == null) {
                        appendTerminalLine("Usage: mkdir <folder_name>", isError = true)
                    } else if (fsRepo.createFolder(currentDir, name)) {
                        appendTerminalLine("Created folder '$name'")
                        refreshExplorer()
                    } else {
                        appendTerminalLine("Failed to create folder '$name'", isError = true)
                    }
                }
                "touch" -> {
                    val name = args.firstOrNull()
                    if (name == null) {
                        appendTerminalLine("Usage: touch <file_name>", isError = true)
                    } else {
                        val path = if (currentDir.isEmpty()) name else "$currentDir/$name"
                        if (fsRepo.writeFile(path, "")) {
                            appendTerminalLine("Created file '$name'")
                            refreshExplorer()
                        } else {
                            appendTerminalLine("Failed to create file '$name'", isError = true)
                        }
                    }
                }
                "cat" -> {
                    val name = args.firstOrNull()
                    if (name == null) {
                        appendTerminalLine("Usage: cat <file_name>", isError = true)
                    } else {
                        val path = resolveTerminalPath(currentDir, name)
                        if (!fsRepo.exists(path) || fsRepo.isDirectory(path)) {
                            appendTerminalLine("cat: file not found: $name", isError = true)
                        } else {
                            val text = fsRepo.readFile(path)
                            text.lines().forEach { appendTerminalLine(it) }
                        }
                    }
                }
                "rm" -> {
                    val name = args.firstOrNull()
                    if (name == null) {
                        appendTerminalLine("Usage: rm <name>", isError = true)
                    } else {
                        val path = resolveTerminalPath(currentDir, name)
                        if (fsRepo.deleteItem(path)) {
                            appendTerminalLine("Removed '$name'")
                            refreshExplorer()
                        } else {
                            appendTerminalLine("rm: target not found: $name", isError = true)
                        }
                    }
                }
                "neofetch" -> {
                    val t = telemetryFlow.value
                    val cfg = uiState.value.config
                    appendTerminalLine("  _   _                       ____            _    ", isHighlight = true)
                    appendTerminalLine(" | | | |_   _ _ __   ___ _ __|  _ \\  ___  ___| | __", isHighlight = true)
                    appendTerminalLine(" | |_| | | | | '_ \\ / _ \\ '__| | | |/ _ \\/ __| |/ /", isHighlight = true)
                    appendTerminalLine(" |  _  | |_| | |_) |  __/ |  | |_| |  __/\\__ \\   < ", isHighlight = true)
                    appendTerminalLine(" |_| |_|\\__, | .__/ \\___|_|  |____/ \\___||___/_|\\_\\", isHighlight = true)
                    appendTerminalLine("        |___/|_|      OS: HyperDesk Launcher v1.2")
                    appendTerminalLine(" Host: ${t.deviceModel} (Android ${t.androidVersion})")
                    appendTerminalLine(" CPU: ${t.cpuCores} Cores | RAM: ${t.usedRamMb}MB / ${t.totalRamMb}MB")
                    appendTerminalLine(" Disk: ${String.format(Locale.US, "%.1f", t.freeStorageGb)}GB free / ${String.format(Locale.US, "%.1f", t.totalStorageGb)}GB")
                    appendTerminalLine(" Power: ${t.batteryPercent}% ${if (t.isCharging) "(Charging)" else "(Battery)"} | Net: ${t.networkLabel}")
                    appendTerminalLine(" Theme: ${if (cfg.darkTheme) "Dark" else "Light"} (${cfg.accentPreset.displayName}) | Uptime: ${t.uptimeLabel}")
                }
                "ps" -> {
                    val wins = windowsFlow.value
                    if (wins.isEmpty()) {
                        appendTerminalLine("No active PC windows.")
                    } else {
                        appendTerminalLine("ID       STATUS      MODE        TITLE", isHighlight = true)
                        wins.forEach { w ->
                            val status = if (w.isMinimized) "Minimized" else "Running  "
                            appendTerminalLine("${w.id.padEnd(8)} $status  ${w.windowMode.name.padEnd(11)} ${w.title}")
                        }
                    }
                }
                "apps" -> {
                    val apps = installedAppsFlow.value
                    appendTerminalLine("Discovered ${apps.size} launchable Android applications.", isHighlight = true)
                    apps.take(12).forEach { app ->
                        appendTerminalLine("  ${app.label} (${app.packageName})")
                    }
                    if (apps.size > 12) appendTerminalLine("  ... and ${apps.size - 12} more (open App Manager to view all)")
                }
                "open" -> {
                    val target = args.firstOrNull()?.lowercase() ?: ""
                    val matchedPc = when (target) {
                        "explorer", "thispc", "files" -> PcAppType.THIS_PC
                        "notepad", "edit" -> PcAppType.NOTEPAD
                        "browser", "web" -> PcAppType.BROWSER
                        "calc", "calculator" -> PcAppType.CALCULATOR
                        "taskmgr", "task" -> PcAppType.TASK_MANAGER
                        "settings", "control" -> PcAppType.SETTINGS
                        "apps", "appmgr" -> PcAppType.APP_MANAGER
                        else -> null
                    }
                    if (matchedPc != null) {
                        openPcApp(matchedPc)
                        appendTerminalLine("Launched ${matchedPc.title}")
                    } else {
                        val androidApp = installedAppsFlow.value.firstOrNull {
                            it.label.lowercase().contains(target) || it.packageName.lowercase() == target
                        }
                        if (androidApp != null) {
                            launchAndroidApp(androidApp.packageName)
                            appendTerminalLine("Launching Android app: ${androidApp.label}")
                        } else {
                            appendTerminalLine("open: unknown app '$target'", isError = true)
                        }
                    }
                }
                "calc" -> {
                    if (args.size >= 3) {
                        val a = args[0].toDoubleOrNull()
                        val op = args[1]
                        val b = args[2].toDoubleOrNull()
                        if (a != null && b != null) {
                            val res = when (op) {
                                "+" -> a + b
                                "-" -> a - b
                                "*", "x" -> a * b
                                "/" -> if (b != 0.0) a / b else Double.NaN
                                else -> Double.NaN
                            }
                            appendTerminalLine("= $res", isHighlight = true)
                        } else {
                            appendTerminalLine("Usage: calc <num1> <+|-|*|/> <num2>", isError = true)
                        }
                    } else {
                        appendTerminalLine("Usage: calc <num1> <+|-|*|/> <num2>", isError = true)
                    }
                }
                else -> {
                    appendTerminalLine("'$cmd' is not recognized. Type 'help' for commands.", isError = true)
                }
            }
        }
    }

    private fun resolveTerminalPath(currentDir: String, input: String): String {
        if (input == "/" || input == "~") return ""
        val parts = if (input.startsWith("/")) mutableListOf() else currentDir.split("/").filter { it.isNotEmpty() }.toMutableList()
        input.split("/").filter { it.isNotEmpty() }.forEach { segment ->
            when (segment) {
                "." -> {}
                ".." -> if (parts.isNotEmpty()) parts.removeAt(parts.lastIndex)
                else -> parts.add(segment)
            }
        }
        return parts.joinToString("/")
    }

    private fun appendTerminalLine(
        text: String,
        isCommand: Boolean = false,
        isError: Boolean = false,
        isHighlight: Boolean = false
    ) {
        workspaceDataFlow.update { state ->
            val next = state.terminalLines + TerminalLine(
                id = terminalLineId.incrementAndGet(),
                text = text,
                isCommand = isCommand,
                isError = isError,
                isHighlight = isHighlight
            )
            state.copy(terminalLines = next.takeLast(200))
        }
    }
}
