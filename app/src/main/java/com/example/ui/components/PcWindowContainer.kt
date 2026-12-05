package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.HorizontalRule
import androidx.compose.material.icons.rounded.VerticalSplit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.model.DesktopConfig
import com.example.model.DesktopWindow
import com.example.model.InstalledAppInfo
import com.example.model.PcAppType
import com.example.model.ShortcutTarget
import com.example.model.WindowMode

@Composable
fun PcWindowContainer(
    window: DesktopWindow,
    isFocused: Boolean,
    workspaceWidthDp: Dp,
    workspaceHeightDp: Dp,
    config: DesktopConfig,
    installedAppsMap: Map<String, InstalledAppInfo> = emptyMap(),
    onFocus: () -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onSnap: (WindowMode) -> Unit,
    onClose: () -> Unit,
    onDrag: (dxDp: Float, dyDp: Float) -> Unit,
    onResize: (dwDp: Float, dhDp: Float) -> Unit,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val maxW = workspaceWidthDp.value
    val maxH = workspaceHeightDp.value

    val (resolvedX, resolvedY, resolvedW, resolvedH) = when (window.windowMode) {
        WindowMode.MAXIMIZED -> Quad(0f, 0f, maxW, maxH)
        WindowMode.SNAP_LEFT -> Quad(0f, 0f, (maxW / 2f).coerceAtLeast(220f), maxH)
        WindowMode.SNAP_RIGHT -> {
            val half = (maxW / 2f).coerceAtLeast(220f)
            Quad((maxW - half).coerceAtLeast(0f), 0f, half, maxH)
        }
        WindowMode.FLOATING -> {
            val clampedW = window.widthDp.coerceAtMost((maxW - 12f).coerceAtLeast(260f))
            val clampedH = window.heightDp.coerceAtMost((maxH - 12f).coerceAtLeast(260f))
            val clampedX = window.offsetX.coerceIn(0f, (maxW - clampedW).coerceAtLeast(0f))
            val clampedY = window.offsetY.coerceIn(0f, (maxH - clampedH).coerceAtLeast(0f))
            Quad(clampedX, clampedY, clampedW, clampedH)
        }
    }

    val cornerDp = if (window.windowMode == WindowMode.MAXIMIZED) 0.dp else config.windowCornerRadiusDp.dp
    val borderColor = if (isFocused) {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    }
    val surfaceBg = MaterialTheme.colorScheme.surface.copy(alpha = config.glassOpacity)
    val windowTag = if (window.appType == PcAppType.ANDROID_APP && window.initialArg != null) {
        "window_ANDROID_${window.initialArg}"
    } else {
        "window_${window.appType.name}"
    }

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    x = with(density) { resolvedX.dp.roundToPx() },
                    y = with(density) { resolvedY.dp.roundToPx() }
                )
            }
            .size(width = resolvedW.dp, height = resolvedH.dp)
            .zIndex(window.zIndex.toFloat())
            .testTag(windowTag)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = if (isFocused) 20.dp else 8.dp,
                    shape = RoundedCornerShape(cornerDp)
                )
                .clip(RoundedCornerShape(cornerDp))
                .border(1.dp, borderColor, RoundedCornerShape(cornerDp))
                .pointerInput(window.id) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (event.type == PointerEventType.Press) {
                                onFocus()
                            }
                        }
                    }
                },
            color = surfaceBg
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Seamless Windows 11 / HyperDroid Draggable Title Bar
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .background(
                                if (isFocused) MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                            .pointerInput(window.id, maxW, maxH) {
                                detectDragGestures(
                                    onDragStart = { onFocus() },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val dxDp = with(density) { dragAmount.x.toDp().value }
                                        val dyDp = with(density) { dragAmount.y.toDp().value }
                                        onDrag(dxDp, dyDp)
                                    }
                                )
                            }
                            .padding(start = 12.dp, end = 6.dp)
                    ) {
                        if (window.appType == PcAppType.ANDROID_APP && window.initialArg != null) {
                            ShortcutIconBadge(
                                target = ShortcutTarget.AndroidApp(window.initialArg),
                                installedApps = installedAppsMap,
                                size = 18.dp
                            )
                        } else {
                            PcAppBadge(appType = window.appType, size = 18.dp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = window.title,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (maxW >= 460f) {
                                WindowCaptionIconButton(
                                    icon = Icons.Rounded.VerticalSplit,
                                    contentDescription = "Snap window left",
                                    tint = if (window.windowMode == WindowMode.SNAP_LEFT) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    onClick = { onSnap(WindowMode.SNAP_LEFT) },
                                    tag = "snap_left_${window.id}"
                                )
                                WindowCaptionIconButton(
                                    icon = Icons.Rounded.VerticalSplit,
                                    contentDescription = "Snap window right",
                                    tint = if (window.windowMode == WindowMode.SNAP_RIGHT) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    onClick = { onSnap(WindowMode.SNAP_RIGHT) },
                                    tag = "snap_right_${window.id}"
                                )
                            }
                            WindowCaptionIconButton(
                                icon = Icons.Rounded.HorizontalRule,
                                contentDescription = "Minimize window",
                                tint = MaterialTheme.colorScheme.onSurface,
                                onClick = onMinimize,
                                tag = "minimize_${window.appType.name}"
                            )
                            WindowCaptionIconButton(
                                icon = if (window.windowMode == WindowMode.MAXIMIZED) Icons.Rounded.FilterNone else Icons.Rounded.CropSquare,
                                contentDescription = "Maximize or restore window",
                                tint = MaterialTheme.colorScheme.onSurface,
                                onClick = onToggleMaximize,
                                iconSize = 14.dp,
                                tag = "maximize_${window.appType.name}"
                            )
                            WindowCaptionIconButton(
                                icon = Icons.Rounded.Close,
                                contentDescription = "Close window",
                                tint = MaterialTheme.colorScheme.onSurface,
                                onClick = onClose,
                                tag = "close_${window.appType.name}"
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))

                    // App Window Body
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        content()
                    }
                }

                // Bottom-Right Resize Grip (only in floating mode)
                if (window.windowMode == WindowMode.FLOATING) {
                    Box(
                        contentAlignment = Alignment.BottomEnd,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(24.dp)
                            .pointerInput(window.id, maxW, maxH) {
                                detectDragGestures(
                                    onDragStart = { onFocus() },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val dwDp = with(density) { dragAmount.x.toDp().value }
                                        val dhDp = with(density) { dragAmount.y.toDp().value }
                                        onResize(dwDp, dhDp)
                                    }
                                )
                            }
                            .padding(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DragHandle,
                            contentDescription = "Resize window",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WindowCaptionIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    iconSize: Dp = 15.dp,
    tag: String
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(width = 34.dp, height = 28.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

private data class Quad(val x: Float, val y: Float, val w: Float, val h: Float)
