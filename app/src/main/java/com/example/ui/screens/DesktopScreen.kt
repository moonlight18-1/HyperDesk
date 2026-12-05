package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.model.DisplayResolutionPreset
import com.example.model.PcAppType
import com.example.model.TaskbarAlignment
import com.example.model.TaskbarPosition
import com.example.ui.apps.AndroidAppWindow
import com.example.ui.apps.AppManagerWindow
import com.example.ui.apps.BrowserWindow
import com.example.ui.apps.CalculatorWindow
import com.example.ui.apps.ControlPanelWindow
import com.example.ui.apps.NotepadWindow
import com.example.ui.apps.TaskManagerWindow
import com.example.ui.apps.TerminalWindow
import com.example.ui.apps.ThisPcWindow
import com.example.ui.components.ActionCenterOverlay
import com.example.ui.components.AddDeviceAppDialog
import com.example.ui.components.DesktopIconGrid
import com.example.ui.components.DesktopTaskbar
import com.example.ui.components.DesktopWallpaper
import com.example.ui.components.LockScreenOverlay
import com.example.ui.components.PcWindowContainer
import com.example.ui.components.RenameShortcutDialog
import com.example.ui.components.StartMenuOverlay
import com.example.ui.components.TaskViewOverlay
import com.example.viewmodel.DesktopUiState
import com.example.viewmodel.DesktopViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DesktopScreen(
    uiState: DesktopUiState,
    viewModel: DesktopViewModel
) {
    val installedAppsMap = remember(uiState.installedApps) {
        uiState.installedApps.associateBy { it.packageName }
    }
    val desktopPinnedIds = remember(uiState.desktopShortcuts) {
        uiState.desktopShortcuts.map { it.id }.toSet()
    }
    val taskbarPinnedIds = remember(uiState.taskbarPinnedShortcuts) {
        uiState.taskbarPinnedShortcuts.map { it.id }.toSet()
    }
    var showDesktopContextMenu by remember { mutableStateOf(false) }
    var showAddDeviceAppDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.statusToast) {
        if (uiState.statusToast != null) {
            delay(2600L)
            viewModel.clearToast()
        }
    }

    BackHandler(
        enabled = !uiState.isLocked && (
            showAddDeviceAppDialog ||
                showDesktopContextMenu ||
                uiState.isStartMenuOpen ||
                uiState.isActionCenterOpen ||
                uiState.isTaskViewOpen ||
                uiState.windows.any { !it.isMinimized }
            )
    ) {
        when {
            showAddDeviceAppDialog -> showAddDeviceAppDialog = false
            showDesktopContextMenu -> showDesktopContextMenu = false
            uiState.isStartMenuOpen || uiState.isActionCenterOpen || uiState.isTaskViewOpen -> {
                viewModel.closeTransientOverlays()
            }
            else -> {
                val topWin = uiState.windows.filter { !it.isMinimized }.maxByOrNull { it.zIndex }
                if (topWin != null) viewModel.minimizeWindow(topWin.id)
            }
        }
    }

    // Root bezel container so screen width < 100% centers the active PC monitor cleanly
    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val fullWidthDp = maxWidth
        val baseDensity = LocalDensity.current
        val effectiveScale = remember(
            uiState.config.resolutionPreset,
            uiState.config.desktopScale,
            uiState.config.screenWidthPercent,
            fullWidthDp
        ) {
            when (uiState.config.resolutionPreset) {
                DisplayResolutionPreset.AUTO -> 1.0f
                DisplayResolutionPreset.CUSTOM -> uiState.config.desktopScale.coerceIn(0.65f, 1.35f)
                else -> {
                    val targetW = uiState.config.resolutionPreset.targetWidthDp ?: 1080f
                    val viewportNativeW = (fullWidthDp.value * uiState.config.screenWidthPercent).coerceAtLeast(320f)
                    (viewportNativeW / targetW).coerceIn(0.60f, 1.40f)
                }
            }
        }

        val isNarrowedViewport = uiState.config.screenWidthPercent < 0.995f
        val viewportBorderModifier = if (isNarrowedViewport) {
            Modifier.border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            )
        } else {
            Modifier
        }

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(uiState.config.screenWidthPercent.coerceIn(0.65f, 1.0f))
                .clipToBounds()
                .then(viewportBorderModifier)
                .testTag("desktop_viewport")
        ) {
            CompositionLocalProvider(
                LocalDensity provides Density(
                    density = baseDensity.density * effectiveScale,
                    fontScale = baseDensity.fontScale * effectiveScale.coerceIn(0.85f, 1.15f)
                )
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    DesktopWallpaper(config = uiState.config)

                    Column(modifier = Modifier.fillMaxSize()) {
                        if (uiState.config.taskbarPosition == TaskbarPosition.TOP) {
                            DesktopTaskbar(
                                config = uiState.config,
                                windows = uiState.windows,
                                pinnedShortcuts = uiState.taskbarPinnedShortcuts,
                                installedAppsMap = installedAppsMap,
                                telemetry = uiState.telemetry,
                                isStartMenuOpen = uiState.isStartMenuOpen,
                                isActionCenterOpen = uiState.isActionCenterOpen,
                                isTaskViewOpen = uiState.isTaskViewOpen,
                                onToggleStartMenu = viewModel::toggleStartMenu,
                                onToggleTaskView = viewModel::toggleTaskView,
                                onToggleActionCenter = viewModel::toggleActionCenter,
                                onOpenShortcut = viewModel::openShortcut,
                                onToggleWindow = viewModel::toggleTaskbarWindow,
                                onMinimizeAll = viewModel::minimizeAllWindows
                            )
                        }

                        // Main Workspace Area
                        val horizontalCutout = WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)
                        val workspaceInsetModifier = when {
                            uiState.config.autoFullscreen -> Modifier.windowInsetsPadding(horizontalCutout)
                            uiState.config.taskbarPosition == TaskbarPosition.BOTTOM ->
                                Modifier.windowInsetsPadding(WindowInsets.statusBars.union(horizontalCutout))
                            else ->
                                Modifier.windowInsetsPadding(WindowInsets.navigationBars.union(horizontalCutout))
                        }

                        BoxWithConstraints(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .then(workspaceInsetModifier)
                        ) {
                            val wsWidthDp = maxWidth
                            val wsHeightDp = maxHeight

                            // Empty desktop tap & long-press catcher behind icons and windows
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .combinedClickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = {
                                            showDesktopContextMenu = false
                                            viewModel.selectShortcut(null)
                                            viewModel.closeTransientOverlays()
                                        },
                                        onLongClick = {
                                            viewModel.closeTransientOverlays()
                                            showDesktopContextMenu = true
                                        }
                                    )
                            ) {
                                DropdownMenu(
                                    expanded = showDesktopContextMenu,
                                    onDismissRequest = { showDesktopContextMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Add Device Apps to Desktop") },
                                        leadingIcon = { Icon(Icons.Rounded.Apps, contentDescription = null) },
                                        onClick = {
                                            showDesktopContextMenu = false
                                            showAddDeviceAppDialog = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Display & Screen Width") },
                                        leadingIcon = { Icon(Icons.Rounded.AspectRatio, contentDescription = null) },
                                        onClick = {
                                            showDesktopContextMenu = false
                                            viewModel.openPcApp(PcAppType.SETTINGS)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(if (uiState.config.autoFullscreen) "Exit Auto Fullscreen" else "Enable Auto Fullscreen")
                                        },
                                        leadingIcon = { Icon(Icons.Rounded.Fullscreen, contentDescription = null) },
                                        onClick = {
                                            showDesktopContextMenu = false
                                            viewModel.setAutoFullscreen(!uiState.config.autoFullscreen)
                                        }
                                    )
                                    HorizontalDivider()
                                    DropdownMenuItem(
                                        text = { Text("Cascade Windows") },
                                        leadingIcon = { Icon(Icons.Rounded.Layers, contentDescription = null) },
                                        onClick = {
                                            showDesktopContextMenu = false
                                            viewModel.cascadeWindows()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Tile Split Windows") },
                                        leadingIcon = { Icon(Icons.Rounded.GridView, contentDescription = null) },
                                        onClick = {
                                            showDesktopContextMenu = false
                                            viewModel.tileWindows()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("New Note") },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.NoteAdd, contentDescription = null) },
                                        onClick = {
                                            showDesktopContextMenu = false
                                            viewModel.createNewNotepadBuffer()
                                            viewModel.openPcApp(PcAppType.NOTEPAD)
                                        }
                                    )
                                    HorizontalDivider()
                                    DropdownMenuItem(
                                        text = { Text("Refresh Apps & Drive") },
                                        leadingIcon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
                                        onClick = {
                                            showDesktopContextMenu = false
                                            viewModel.refreshInstalledApps()
                                            viewModel.refreshExplorer()
                                            viewModel.showToast("Desktop refreshed")
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Lock PC") },
                                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                                        onClick = {
                                            showDesktopContextMenu = false
                                            viewModel.lockDesktop()
                                        }
                                    )
                                }
                            }

                            // Desktop Icons Grid
                            DesktopIconGrid(
                                shortcuts = uiState.desktopShortcuts,
                                installedAppsMap = installedAppsMap,
                                taskbarPinnedIds = taskbarPinnedIds,
                                selectedShortcutId = uiState.selectedShortcutId,
                                contextMenuShortcut = uiState.contextMenuShortcut,
                                config = uiState.config,
                                onSelectShortcut = viewModel::selectShortcut,
                                onOpenShortcut = viewModel::openShortcut,
                                onLongPressShortcut = viewModel::showShortcutContextMenu,
                                onDismissContextMenu = viewModel::closeTransientOverlays,
                                onTogglePinToTaskbar = viewModel::togglePinToTaskbar,
                                onRemoveFromDesktop = viewModel::togglePinToDesktop,
                                onRequestRename = viewModel::openRenameDialog,
                                onOpenAppInfo = viewModel::openAndroidAppInfo
                            )

                            // Active Floating / Snapped / Maximized PC Windows
                            val visibleWindows = remember(uiState.windows) {
                                uiState.windows.filter { !it.isMinimized }.sortedBy { it.zIndex }
                            }
                            val topFocusedId = visibleWindows.lastOrNull()?.id

                            visibleWindows.forEach { win ->
                                PcWindowContainer(
                                    window = win,
                                    isFocused = win.id == topFocusedId,
                                    workspaceWidthDp = wsWidthDp,
                                    workspaceHeightDp = wsHeightDp,
                                    config = uiState.config,
                                    installedAppsMap = installedAppsMap,
                                    onFocus = { viewModel.focusWindow(win.id) },
                                    onMinimize = { viewModel.minimizeWindow(win.id) },
                                    onToggleMaximize = { viewModel.toggleMaximizeWindow(win.id) },
                                    onSnap = { mode -> viewModel.snapWindow(win.id, mode) },
                                    onClose = { viewModel.closeWindow(win.id) },
                                    onDrag = { dx, dy ->
                                        viewModel.moveWindow(win.id, dx, dy, wsWidthDp.value, wsHeightDp.value)
                                    },
                                    onResize = { dw, dh ->
                                        viewModel.resizeWindow(win.id, dw, dh, wsWidthDp.value, wsHeightDp.value)
                                    }
                                ) {
                                    when (win.appType) {
                                        PcAppType.THIS_PC -> ThisPcWindow(
                                            currentPath = uiState.explorerCurrentPath,
                                            items = uiState.explorerItems,
                                            telemetry = uiState.telemetry,
                                            onNavigate = { viewModel.refreshExplorer(it) },
                                            onNavigateUp = viewModel::navigateExplorerUp,
                                            onRefresh = { viewModel.refreshExplorer() },
                                            onCreateFolder = viewModel::createExplorerFolder,
                                            onCreateFile = viewModel::createExplorerFile,
                                            onDeleteItem = viewModel::deleteExplorerItem,
                                            onRenameItem = viewModel::renameExplorerItem,
                                            onOpenInNotepad = { path ->
                                                viewModel.openPcApp(PcAppType.NOTEPAD, initialArg = path)
                                            }
                                        )
                                        PcAppType.TERMINAL -> TerminalWindow(
                                            currentDir = uiState.terminalCurrentDir,
                                            lines = uiState.terminalLines,
                                            onRunCommand = viewModel::runTerminalCommand
                                        )
                                        PcAppType.TASK_MANAGER -> TaskManagerWindow(
                                            telemetry = uiState.telemetry,
                                            windows = uiState.windows,
                                            installedApps = uiState.installedApps,
                                            onFocusWindow = viewModel::focusWindow,
                                            onCloseWindow = viewModel::closeWindow,
                                            onCascadeWindows = viewModel::cascadeWindows,
                                            onTileWindows = viewModel::tileWindows,
                                            onLaunchAndroidApp = viewModel::launchAndroidApp,
                                            onOpenAppInfo = viewModel::openAndroidAppInfo
                                        )
                                        PcAppType.NOTEPAD -> NotepadWindow(
                                            filePath = uiState.notepadCurrentPath,
                                            content = uiState.notepadContent,
                                            isDirty = uiState.notepadDirty,
                                            onContentChange = viewModel::updateNotepadContent,
                                            onNewFile = { viewModel.createNewNotepadBuffer() },
                                            onSave = { viewModel.saveNotepadFile() },
                                            onSaveAs = { path -> viewModel.saveNotepadFile(path) }
                                        )
                                        PcAppType.BROWSER -> BrowserWindow()
                                        PcAppType.CALCULATOR -> CalculatorWindow()
                                        PcAppType.APP_MANAGER -> AppManagerWindow(
                                            installedApps = uiState.installedApps,
                                            desktopPinnedIds = desktopPinnedIds,
                                            taskbarPinnedIds = taskbarPinnedIds,
                                            hiddenPackages = uiState.hiddenPackages,
                                            onRefresh = viewModel::refreshInstalledApps,
                                            onLaunchApp = viewModel::launchAndroidApp,
                                            onOpenInWindow = viewModel::openAndroidAppInWindow,
                                            onPinMultipleDesktop = viewModel::pinMultipleToDesktop,
                                            onTogglePinDesktop = viewModel::togglePinToDesktop,
                                            onTogglePinTaskbar = viewModel::togglePinToTaskbar,
                                            onToggleHideApp = viewModel::toggleHidePackage,
                                            onOpenAppInfo = viewModel::openAndroidAppInfo,
                                            onUninstallApp = viewModel::uninstallAndroidApp
                                        )
                                        PcAppType.SETTINGS -> ControlPanelWindow(
                                            config = uiState.config,
                                            telemetry = uiState.telemetry,
                                            mediaVolumePercent = uiState.mediaVolumePercent,
                                            onVolumeChange = viewModel::setMediaVolume,
                                            onCascadeWindows = viewModel::cascadeWindows,
                                            onTileWindows = viewModel::tileWindows,
                                            onOpenPcApp = { viewModel.openPcApp(it) },
                                            onSetDarkTheme = viewModel::setDarkTheme,
                                            onSetAccentPreset = viewModel::setAccentPreset,
                                            onSetWallpaperPreset = viewModel::setWallpaperPreset,
                                            onSetCustomWallpaperUri = viewModel::setCustomWallpaperUri,
                                            onSetWallpaperDimAlpha = viewModel::setWallpaperDimAlpha,
                                            onSetGlassOpacity = viewModel::setGlassOpacity,
                                            onSetWindowCornerRadius = viewModel::setWindowCornerRadius,
                                            onSetAutoFullscreen = viewModel::setAutoFullscreen,
                                            onSetScreenWidthPercent = viewModel::setScreenWidthPercent,
                                            onSetDesktopScale = viewModel::setDesktopScale,
                                            onSetResolutionPreset = viewModel::setResolutionPreset,
                                            onSetTaskbarAlignment = viewModel::setTaskbarAlignment,
                                            onSetTaskbarPosition = viewModel::setTaskbarPosition,
                                            onSetIconSizePreset = viewModel::setIconSizePreset,
                                            onSetSingleTapToOpen = viewModel::setSingleTapToOpen,
                                            onSetShowClockSeconds = viewModel::setShowClockSeconds,
                                            onSetShowLockScreenOnStart = viewModel::setShowLockScreenOnStart,
                                            onSetUserName = viewModel::setUserName,
                                            onSetAndroidLaunchMode = viewModel::setAndroidLaunchMode,
                                            onOpenAddAppsDialog = { showAddDeviceAppDialog = true },
                                            onOpenHomeLauncherSettings = viewModel::openHomeLauncherSettings,
                                            onLockDesktop = viewModel::lockDesktop,
                                            onResetLayout = viewModel::resetDesktopLayout
                                        )
                                        PcAppType.ANDROID_APP -> {
                                            val pkg = win.initialArg.orEmpty()
                                            val appInfo = installedAppsMap[pkg]
                                            val token = "app:$pkg"
                                            AndroidAppWindow(
                                                packageName = pkg,
                                                appInfo = appInfo,
                                                isFreeformSupported = remember { viewModel.isFreeformFeatureAvailable() },
                                                isPinnedDesktop = token in desktopPinnedIds,
                                                isPinnedTaskbar = token in taskbarPinnedIds,
                                                onLaunchFreeform = { bounds -> viewModel.launchAndroidAppInFreeform(pkg, bounds) },
                                                onLaunchAdjacent = { viewModel.launchAndroidAppAdjacent(pkg) },
                                                onLaunchFullscreen = { viewModel.launchAndroidAppFullscreen(pkg) },
                                                onOpenAppInfo = { viewModel.openAndroidAppInfo(pkg) },
                                                onOpenDeveloperOptions = viewModel::openDeveloperOptions,
                                                onTogglePinDesktop = { viewModel.togglePinToDesktop(token) },
                                                onTogglePinTaskbar = { viewModel.togglePinToTaskbar(token) }
                                            )
                                        }
                                    }
                                }
                            }

                            // Task View Overlay
                            androidx.compose.animation.AnimatedVisibility(
                                visible = uiState.isTaskViewOpen,
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                TaskViewOverlay(
                                    windows = uiState.windows,
                                    onFocusWindow = viewModel::focusWindow,
                                    onCloseWindow = viewModel::closeWindow,
                                    onCascadeWindows = viewModel::cascadeWindows,
                                    onTileWindows = viewModel::tileWindows,
                                    onDismiss = viewModel::closeTransientOverlays
                                )
                            }

                            // Start Menu Overlay
                            val startAlignment = when {
                                uiState.config.taskbarPosition == TaskbarPosition.BOTTOM &&
                                    uiState.config.taskbarAlignment == TaskbarAlignment.CENTER -> Alignment.BottomCenter
                                uiState.config.taskbarPosition == TaskbarPosition.BOTTOM -> Alignment.BottomStart
                                uiState.config.taskbarAlignment == TaskbarAlignment.CENTER -> Alignment.TopCenter
                                else -> Alignment.TopStart
                            }
                            androidx.compose.animation.AnimatedVisibility(
                                visible = uiState.isStartMenuOpen,
                                enter = fadeIn() + scaleIn(initialScale = 0.94f),
                                exit = fadeOut() + scaleOut(targetScale = 0.94f),
                                modifier = Modifier
                                    .align(startAlignment)
                                    .padding(10.dp)
                            ) {
                                StartMenuOverlay(
                                    config = uiState.config,
                                    installedApps = uiState.installedApps,
                                    hiddenPackages = uiState.hiddenPackages,
                                    desktopPinnedIds = desktopPinnedIds,
                                    taskbarPinnedIds = taskbarPinnedIds,
                                    onOpenPcApp = { viewModel.openPcApp(it) },
                                    onLaunchAndroidApp = viewModel::launchAndroidApp,
                                    onTogglePinDesktop = viewModel::togglePinToDesktop,
                                    onTogglePinTaskbar = viewModel::togglePinToTaskbar,
                                    onLockDesktop = viewModel::lockDesktop,
                                    onOpenSettings = { viewModel.openPcApp(PcAppType.SETTINGS) },
                                    onDismiss = viewModel::closeTransientOverlays
                                )
                            }

                            // Action Center Overlay
                            val trayAlignment = if (uiState.config.taskbarPosition == TaskbarPosition.BOTTOM) {
                                Alignment.BottomEnd
                            } else {
                                Alignment.TopEnd
                            }
                            androidx.compose.animation.AnimatedVisibility(
                                visible = uiState.isActionCenterOpen,
                                enter = fadeIn() + scaleIn(initialScale = 0.94f),
                                exit = fadeOut() + scaleOut(targetScale = 0.94f),
                                modifier = Modifier
                                    .align(trayAlignment)
                                    .padding(10.dp)
                            ) {
                                ActionCenterOverlay(
                                    config = uiState.config,
                                    telemetry = uiState.telemetry,
                                    mediaVolumePercent = uiState.mediaVolumePercent,
                                    onVolumeChange = viewModel::setMediaVolume,
                                    onToggleDarkTheme = { viewModel.setDarkTheme(!uiState.config.darkTheme) },
                                    onToggleTaskbarPosition = {
                                        val next = if (uiState.config.taskbarPosition == TaskbarPosition.BOTTOM) {
                                            TaskbarPosition.TOP
                                        } else {
                                            TaskbarPosition.BOTTOM
                                        }
                                        viewModel.setTaskbarPosition(next)
                                    },
                                    onToggleAutoFullscreen = {
                                        viewModel.setAutoFullscreen(!uiState.config.autoFullscreen)
                                    },
                                    onScreenWidthChange = viewModel::setScreenWidthPercent,
                                    onCascadeWindows = viewModel::cascadeWindows,
                                    onTileWindows = viewModel::tileWindows,
                                    onMinimizeAll = viewModel::minimizeAllWindows,
                                    onOpenSettings = { viewModel.openPcApp(PcAppType.SETTINGS) },
                                    onLockDesktop = viewModel::lockDesktop
                                )
                            }

                            // Floating Status Toast
                            androidx.compose.animation.AnimatedVisibility(
                                visible = uiState.statusToast != null,
                                enter = fadeIn(),
                                exit = fadeOut(),
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.inverseSurface,
                                    tonalElevation = 8.dp
                                ) {
                                    Text(
                                        text = uiState.statusToast.orEmpty(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.inverseOnSurface,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        if (uiState.config.taskbarPosition == TaskbarPosition.BOTTOM) {
                            DesktopTaskbar(
                                config = uiState.config,
                                windows = uiState.windows,
                                pinnedShortcuts = uiState.taskbarPinnedShortcuts,
                                installedAppsMap = installedAppsMap,
                                telemetry = uiState.telemetry,
                                isStartMenuOpen = uiState.isStartMenuOpen,
                                isActionCenterOpen = uiState.isActionCenterOpen,
                                isTaskViewOpen = uiState.isTaskViewOpen,
                                onToggleStartMenu = viewModel::toggleStartMenu,
                                onToggleTaskView = viewModel::toggleTaskView,
                                onToggleActionCenter = viewModel::toggleActionCenter,
                                onOpenShortcut = viewModel::openShortcut,
                                onToggleWindow = viewModel::toggleTaskbarWindow,
                                onMinimizeAll = viewModel::minimizeAllWindows
                            )
                        }
                    }

                    // Interactive PC Lock Screen
                    AnimatedVisibility(
                        visible = uiState.isLocked,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        LockScreenOverlay(
                            config = uiState.config,
                            telemetry = uiState.telemetry,
                            onUnlock = viewModel::unlockDesktop
                        )
                    }

                    uiState.renameTargetShortcut?.let { target ->
                        RenameShortcutDialog(
                            shortcut = target,
                            onConfirm = { newName -> viewModel.confirmRenameShortcut(target.id, newName) },
                            onDismiss = viewModel::dismissRenameDialog
                        )
                    }

                    if (showAddDeviceAppDialog) {
                        AddDeviceAppDialog(
                            installedApps = uiState.installedApps,
                            desktopPinnedIds = desktopPinnedIds,
                            onTogglePinDesktop = viewModel::togglePinToDesktop,
                            onPinMultipleDesktop = viewModel::pinMultipleToDesktop,
                            onOpenInWindow = viewModel::openAndroidAppInWindow,
                            onDismiss = { showAddDeviceAppDialog = false }
                        )
                    }
                }
            }
        }
    }
}
