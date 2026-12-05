package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.PcAppType
import com.example.model.TaskbarAlignment
import com.example.model.TaskbarPosition
import com.example.ui.apps.AppManagerWindow
import com.example.ui.apps.BrowserWindow
import com.example.ui.apps.CalculatorWindow
import com.example.ui.apps.ControlPanelWindow
import com.example.ui.apps.NotepadWindow
import com.example.ui.apps.TaskManagerWindow
import com.example.ui.apps.TerminalWindow
import com.example.ui.apps.ThisPcWindow
import com.example.ui.components.ActionCenterOverlay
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

    LaunchedEffect(uiState.statusToast) {
        if (uiState.statusToast != null) {
            delay(2600L)
            viewModel.clearToast()
        }
    }

    BackHandler(
        enabled = !uiState.isLocked && (
            uiState.isStartMenuOpen ||
                uiState.isActionCenterOpen ||
                uiState.isTaskViewOpen ||
                uiState.windows.any { !it.isMinimized }
            )
    ) {
        when {
            uiState.isStartMenuOpen || uiState.isActionCenterOpen || uiState.isTaskViewOpen -> {
                viewModel.closeTransientOverlays()
            }
            else -> {
                val topWin = uiState.windows.filter { !it.isMinimized }.maxByOrNull { it.zIndex }
                if (topWin != null) viewModel.minimizeWindow(topWin.id)
            }
        }
    }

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
            val workspaceInsetModifier = if (uiState.config.taskbarPosition == TaskbarPosition.BOTTOM) {
                Modifier.windowInsetsPadding(WindowInsets.statusBars)
            } else {
                Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            }

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .then(workspaceInsetModifier)
            ) {
                val wsWidthDp = maxWidth
                val wsHeightDp = maxHeight

                // Empty desktop tap catcher behind icons and windows
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            viewModel.selectShortcut(null)
                            viewModel.closeTransientOverlays()
                        }
                )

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
                                onTogglePinDesktop = viewModel::togglePinToDesktop,
                                onTogglePinTaskbar = viewModel::togglePinToTaskbar,
                                onToggleHideApp = viewModel::toggleHidePackage,
                                onOpenAppInfo = viewModel::openAndroidAppInfo,
                                onUninstallApp = viewModel::uninstallAndroidApp
                            )
                            PcAppType.SETTINGS -> ControlPanelWindow(
                                config = uiState.config,
                                telemetry = uiState.telemetry,
                                onSetDarkTheme = viewModel::setDarkTheme,
                                onSetAccentPreset = viewModel::setAccentPreset,
                                onSetWallpaperPreset = viewModel::setWallpaperPreset,
                                onSetCustomWallpaperUri = viewModel::setCustomWallpaperUri,
                                onSetWallpaperDimAlpha = viewModel::setWallpaperDimAlpha,
                                onSetGlassOpacity = viewModel::setGlassOpacity,
                                onSetWindowCornerRadius = viewModel::setWindowCornerRadius,
                                onSetTaskbarAlignment = viewModel::setTaskbarAlignment,
                                onSetTaskbarPosition = viewModel::setTaskbarPosition,
                                onSetIconSizePreset = viewModel::setIconSizePreset,
                                onSetSingleTapToOpen = viewModel::setSingleTapToOpen,
                                onSetShowClockSeconds = viewModel::setShowClockSeconds,
                                onSetShowLockScreenOnStart = viewModel::setShowLockScreenOnStart,
                                onSetUserName = viewModel::setUserName,
                                onOpenHomeLauncherSettings = viewModel::openHomeLauncherSettings,
                                onLockDesktop = viewModel::lockDesktop,
                                onResetLayout = viewModel::resetDesktopLayout
                            )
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
                        .padding(12.dp)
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
                        .padding(12.dp)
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
                        .padding(top = 12.dp)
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
    }
}
