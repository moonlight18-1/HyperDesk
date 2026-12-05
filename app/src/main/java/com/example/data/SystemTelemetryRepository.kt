package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import com.example.model.SystemTelemetry
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.Locale

class SystemTelemetryRepository(
    private val context: Context,
    private val appRepository: AppRepository
) {

    fun observeTelemetry(intervalMs: Long = 3000L): Flow<SystemTelemetry> = flow {
        while (true) {
            emit(readSnapshot())
            delay(intervalMs)
        }
    }

    fun readSnapshot(): SystemTelemetry {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPercent = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNetwork = cm?.activeNetwork
        val caps = cm?.getNetworkCapabilities(activeNetwork)
        val wifiConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val cellularConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
        val ethernetConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true
        val networkLabel = when {
            ethernetConnected -> "Ethernet"
            wifiConnected -> "Wi-Fi"
            cellularConnected -> "5G/LTE"
            else -> "Offline"
        }

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val totalRamMb = memInfo.totalMem / (1024L * 1024L)
        val availRamMb = memInfo.availMem / (1024L * 1024L)
        val usedRamMb = (totalRamMb - availRamMb).coerceAtLeast(0L)

        val statFs = StatFs(Environment.getDataDirectory().path)
        val totalStorageBytes = statFs.blockCountLong * statFs.blockSizeLong
        val freeStorageBytes = statFs.availableBlocksLong * statFs.blockSizeLong
        val totalStorageGb = totalStorageBytes / (1024f * 1024f * 1024f)
        val freeStorageGb = freeStorageBytes / (1024f * 1024f * 1024f)

        val uptimeSec = SystemClock.elapsedRealtime() / 1000L
        val hours = uptimeSec / 3600L
        val minutes = (uptimeSec % 3600L) / 60L
        val seconds = uptimeSec % 60L
        val uptimeLabel = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)

        val model = listOf(Build.MANUFACTURER, Build.MODEL)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .replaceFirstChar { it.uppercaseChar() }

        return SystemTelemetry(
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            wifiConnected = wifiConnected || cellularConnected || ethernetConnected,
            networkLabel = networkLabel,
            usedRamMb = usedRamMb,
            totalRamMb = totalRamMb,
            freeStorageGb = freeStorageGb,
            totalStorageGb = totalStorageGb,
            deviceModel = model,
            androidVersion = Build.VERSION.RELEASE ?: "14",
            cpuCores = Runtime.getRuntime().availableProcessors(),
            uptimeLabel = uptimeLabel,
            isDefaultHomeLauncher = appRepository.isDefaultHomeLauncher()
        )
    }
}
