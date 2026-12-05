package com.example.ui.apps

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Rect
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerticalSplit
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.InstalledAppInfo
import com.example.ui.theme.JetBrainsMonoFamily
import kotlin.math.roundToInt

private enum class HostTab(val label: String) {
    WINDOW_HOST("App Window"),
    IN_APP_WEB("In-App Web View")
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AndroidAppWindow(
    packageName: String,
    appInfo: InstalledAppInfo?,
    isFreeformSupported: Boolean,
    isPinnedDesktop: Boolean,
    isPinnedTaskbar: Boolean,
    onLaunchFreeform: (Rect?) -> Unit,
    onLaunchAdjacent: () -> Unit,
    onLaunchFullscreen: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenDeveloperOptions: () -> Unit,
    onTogglePinDesktop: () -> Unit,
    onTogglePinTaskbar: () -> Unit
) {
    val defaultWebUrl = remember(packageName, appInfo?.label) {
        resolveCompanionWebUrl(packageName, appInfo?.label.orEmpty())
    }
    var activeTab by remember(packageName) {
        mutableStateOf(if (defaultWebUrl != null) HostTab.IN_APP_WEB else HostTab.WINDOW_HOST)
    }
    var webUrlInput by remember(packageName) {
        mutableStateOf(defaultWebUrl ?: "https://duckduckgo.com/?q=${(appInfo?.label ?: packageName).replace(" ", "+")}")
    }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var windowScreenBounds by remember { mutableStateOf<Rect?>(null) }
    val rootView = LocalView.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                val boundsInWin = coords.boundsInWindow()
                val winLoc = IntArray(2)
                rootView.getLocationOnScreen(winLoc)
                windowScreenBounds = Rect(
                    winLoc[0] + boundsInWin.left.roundToInt(),
                    winLoc[1] + boundsInWin.top.roundToInt(),
                    winLoc[0] + boundsInWin.right.roundToInt(),
                    winLoc[1] + boundsInWin.bottom.roundToInt()
                )
            }
            .testTag("android_app_host_$packageName")
    ) {
        // Window Control Strip
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            HostTab.entries.forEach { tab ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    label = { Text(tab.label) },
                    modifier = Modifier.testTag("host_tab_${tab.name}")
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            FilledTonalButton(
                onClick = { onLaunchFreeform(windowScreenBounds) },
                modifier = Modifier.testTag("host_freeform_btn")
            ) {
                Icon(Icons.Rounded.PictureInPictureAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Float App")
            }

            OutlinedButton(
                onClick = onLaunchAdjacent,
                modifier = Modifier.testTag("host_split_btn")
            ) {
                Icon(Icons.Rounded.VerticalSplit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Split")
            }

            IconButton(onClick = onTogglePinDesktop) {
                Icon(
                    imageVector = Icons.Rounded.DesktopWindows,
                    contentDescription = if (isPinnedDesktop) "Unpin from Desktop" else "Pin to Desktop",
                    tint = if (isPinnedDesktop) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onTogglePinTaskbar) {
                Icon(
                    imageVector = Icons.Rounded.PushPin,
                    contentDescription = if (isPinnedTaskbar) "Unpin from Taskbar" else "Pin to Taskbar",
                    tint = if (isPinnedTaskbar) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onOpenAppInfo) {
                Icon(Icons.Rounded.Info, contentDescription = "Android App Info")
            }
        }

        if (activeTab == HostTab.IN_APP_WEB) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                OutlinedTextField(
                    value = webUrlInput,
                    onValueChange = { webUrlInput = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = {
                        val url = if (webUrlInput.startsWith("http")) webUrlInput else "https://$webUrlInput"
                        webViewRef?.loadUrl(url)
                    }),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { webViewRef?.reload() }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reload")
                }
            }
            if (isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                )
            }
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    isLoading = true
                                    if (url != null) webUrlInput = url
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isLoading = false
                                    if (url != null) webUrlInput = url
                                }
                            }
                            loadUrl(webUrlInput)
                            webViewRef = this
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            // Native App Window Host Controller
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        if (appInfo?.iconBitmap != null) {
                            Image(
                                bitmap = appInfo.iconBitmap,
                                contentDescription = appInfo.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = packageName,
                                modifier = Modifier.size(52.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = appInfo?.label ?: packageName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$packageName • v${appInfo?.versionName ?: "1.0"}",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val boundsLabel = windowScreenBounds?.let {
                                "Window Bounds: ${it.width()}x${it.height()}px (${it.left},${it.top})"
                            } ?: "Measuring window bounds..."
                            Text(
                                text = boundsLabel,
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { onLaunchFreeform(windowScreenBounds) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.PictureInPictureAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Float Inside Window")
                    }
                    FilledTonalButton(
                        onClick = onLaunchAdjacent,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.VerticalSplit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Split Beside PC")
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = { activeTab = HostTab.IN_APP_WEB },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Run in Web View")
                    }
                    OutlinedButton(
                        onClick = onLaunchFullscreen,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.OpenInFull, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Fullscreen")
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                            RoundedCornerShape(10.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (isFreeformSupported) {
                                "Freeform Multi-Window Ready"
                            } else {
                                "Android Freeform Multi-Window Tip"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isFreeformSupported) {
                                "This device supports Android Freeform windows. Tap 'Float Inside Window' to render the native app directly inside this frame."
                            } else {
                                "To let Android float any native app inside HyperDesk windows, enable 'Enable freeform windows' in Developer Options — or use 'Split Beside PC' / 'In-App Web View'."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!isFreeformSupported) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(onClick = onOpenDeveloperOptions) {
                                Icon(Icons.Rounded.DeveloperMode, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open Developer Options")
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun resolveCompanionWebUrl(packageName: String, label: String): String? {
    val pkg = packageName.lowercase()
    val name = label.lowercase()
    return when {
        "youtube" in pkg || "youtube" in name -> "https://m.youtube.com"
        "chrome" in pkg || "browser" in pkg -> "https://duckduckgo.com"
        "tiktok" in pkg || "musically" in pkg || "tiktok" in name -> "https://www.tiktok.com"
        "facebook.katana" in pkg || "facebook" == name -> "https://m.facebook.com"
        "instagram" in pkg -> "https://www.instagram.com"
        "twitter" in pkg || pkg == "com.x.android" -> "https://x.com"
        "reddit" in pkg -> "https://www.reddit.com"
        "github" in pkg -> "https://github.com"
        "spotify" in pkg -> "https://open.spotify.com"
        "maps" in pkg -> "https://www.google.com/maps"
        "gm" in pkg || "gmail" in name -> "https://mail.google.com"
        "telegram" in pkg -> "https://web.telegram.org"
        "discord" in pkg -> "https://discord.com/app"
        "netflix" in pkg -> "https://www.netflix.com"
        "twitch" in pkg -> "https://m.twitch.tv"
        "wikipedia" in pkg -> "https://en.wikipedia.org"
        else -> null
    }
}
