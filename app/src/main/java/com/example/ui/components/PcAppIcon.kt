package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.InstalledAppInfo
import com.example.model.PcAppType
import com.example.model.ShortcutTarget

fun PcAppType.iconVector(): ImageVector = when (this) {
    PcAppType.THIS_PC -> Icons.Rounded.Computer
    PcAppType.TERMINAL -> Icons.Rounded.Terminal
    PcAppType.TASK_MANAGER -> Icons.Rounded.Memory
    PcAppType.NOTEPAD -> Icons.Rounded.Description
    PcAppType.BROWSER -> Icons.Rounded.Public
    PcAppType.CALCULATOR -> Icons.Rounded.Calculate
    PcAppType.APP_MANAGER -> Icons.Rounded.Apps
    PcAppType.SETTINGS -> Icons.Rounded.Settings
    PcAppType.ANDROID_APP -> Icons.Rounded.Apps
}

fun PcAppType.gradientColors(): Pair<Color, Color> = when (this) {
    PcAppType.THIS_PC -> Color(0xFF0EA5E9) to Color(0xFF2563EB)
    PcAppType.TERMINAL -> Color(0xFF1F242D) to Color(0xFF10B981)
    PcAppType.TASK_MANAGER -> Color(0xFF059669) to Color(0xFF34D399)
    PcAppType.NOTEPAD -> Color(0xFF0284C7) to Color(0xFF38BDF8)
    PcAppType.BROWSER -> Color(0xFF3B82F6) to Color(0xFF06B6D4)
    PcAppType.CALCULATOR -> Color(0xFFD97706) to Color(0xFFFBBF24)
    PcAppType.APP_MANAGER -> Color(0xFF6366F1) to Color(0xFF8B5CF6)
    PcAppType.SETTINGS -> Color(0xFF4B5563) to Color(0xFF6B7280)
    PcAppType.ANDROID_APP -> Color(0xFF0EA5E9) to Color(0xFF3B82F6)
}

@Composable
fun PcAppBadge(
    appType: PcAppType,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val (startColor, endColor) = appType.gradientColors()
    val corner = (size.value * 0.24f).dp
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(Brush.linearGradient(listOf(startColor, endColor))),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = appType.iconVector(),
            contentDescription = appType.title,
            tint = Color.White,
            modifier = Modifier.size(size * 0.58f)
        )
    }
}

@Composable
fun ShortcutIconBadge(
    target: ShortcutTarget,
    installedApps: Map<String, InstalledAppInfo>,
    size: Dp = 44.dp,
    showShortcutArrow: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(size)) {
        when (target) {
            is ShortcutTarget.PcApp -> PcAppBadge(
                appType = target.type,
                size = size,
                modifier = Modifier.fillMaxSize()
            )
            is ShortcutTarget.AndroidApp -> {
                val app = installedApps[target.packageName]
                val corner = (size.value * 0.24f).dp
                if (app?.iconBitmap != null) {
                    Image(
                        bitmap = app.iconBitmap,
                        contentDescription = app.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(corner))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(corner))
                            .background(Color(0xFF334155))
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = target.packageName,
                            tint = Color.White,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // Windows-style shortcut arrow badge for desktop shortcuts (especially Android apps / non-ThisPC shortcuts)
        if (showShortcutArrow && (target is ShortcutTarget.AndroidApp || (target is ShortcutTarget.PcApp && target.type != PcAppType.THIS_PC))) {
            val badgeSize = (size.value * 0.30f).coerceAtLeast(11f).dp
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(badgeSize)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.White)
                    .border(0.5.dp, Color.Black.copy(alpha = 0.25f), RoundedCornerShape(3.dp))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = Color(0xFF0284C7),
                    modifier = Modifier.size(badgeSize * 0.72f)
                )
            }
        }
    }
}
