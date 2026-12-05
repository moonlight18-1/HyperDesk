package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.model.DesktopConfig
import com.example.model.WallpaperPreset

@Composable
fun DesktopWallpaper(
    config: DesktopConfig,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (config.wallpaperPreset) {
            WallpaperPreset.AURORA -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_aurora_1796469591883),
                    contentDescription = "Aurora Glass desktop wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WallpaperPreset.NEBULA -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_nebula_1796469591211),
                    contentDescription = "Emerald Matrix desktop wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WallpaperPreset.HORIZON -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_horizon_1796469592012),
                    contentDescription = "Alpine Horizon desktop wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WallpaperPreset.OBSIDIAN_GRID -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF172554), Color(0xFF090D16)),
                            center = Offset(size.width * 0.35f, size.height * 0.3f),
                            radius = size.maxDimension * 0.85f
                        )
                    )
                    val step = 48f
                    var x = 0f
                    while (x < size.width) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.045f),
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = 1f
                        )
                        x += step
                    }
                    var y = 0f
                    while (y < size.height) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.045f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1f
                        )
                        y += step
                    }
                }
            }
            WallpaperPreset.CUSTOM_URI -> {
                val uri = config.customWallpaperUri
                if (!uri.isNullOrBlank()) {
                    AsyncImage(
                        model = Uri.parse(uri),
                        contentDescription = "Custom desktop wallpaper",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_aurora_1796469591883),
                        contentDescription = "Default desktop wallpaper",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        if (config.wallpaperDimAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = config.wallpaperDimAlpha))
            )
        }
    }
}
