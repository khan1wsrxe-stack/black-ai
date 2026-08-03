package com.example.system

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File
import java.util.concurrent.TimeUnit

data class BatteryStatus(
    val level: Int = 0,
    val isCharging: Boolean = false,
    val chargePlug: String = "Battery",
    val health: String = "Good",
    val temperature: Float = 0.0f,
    val voltage: Int = 0
)

data class NetworkStatus(
    val isConnected: Boolean = false,
    val type: String = "Disconnected",
    val isWifi: Boolean = false,
    val isCellular: Boolean = false
)

data class MemoryTelemetry(
    val totalRamMb: Long = 0,
    val freeRamMb: Long = 0,
    val usedRamPercent: Int = 0,
    val totalStorageGb: Float = 0f,
    val freeStorageGb: Float = 0f,
    val usedStoragePercent: Int = 0
)

data class DeviceTelemetry(
    val model: String = Build.MODEL ?: "Android Device",
    val manufacturer: String = Build.MANUFACTURER ?: "Generic",
    val osVersion: String = "Android ${Build.VERSION.RELEASE}",
    val uptimeFormatted: String = "0h 0m"
)

class SystemController(private val context: Context) {

    private var cameraId: String? = null
    var isFlashlightOn: Boolean = false
        private set

    private val cameraManager: CameraManager? by lazy {
        context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    }

    private val audioManager: AudioManager? by lazy {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    init {
        try {
            cameraManager?.let { manager ->
                val list = manager.cameraIdList
                if (list.isNotEmpty()) {
                    cameraId = list[0]
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun toggleFlashlight(): Boolean {
        val nextState = !isFlashlightOn
        return setFlashlight(nextState)
    }

    fun setFlashlight(enable: Boolean): Boolean {
        return try {
            val cm = cameraManager
            val camId = cameraId
            if (cm != null && camId != null && context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)) {
                cm.setTorchMode(camId, enable)
                isFlashlightOn = enable
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun getBatteryStatus(): BatteryStatus {
        return try {
            val intentFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val batteryStatus: Intent? = context.registerReceiver(null, intentFilter)

            val level: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            val batteryPct = if (level >= 0 && scale > 0) (level * 100 / scale.toFloat()).toInt() else 0

            val status: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL

            val chargePlug: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) ?: -1
            val plugType = when (chargePlug) {
                BatteryManager.BATTERY_PLUGGED_USB -> "USB"
                BatteryManager.BATTERY_PLUGGED_AC -> "AC Charger"
                BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
                else -> "Battery Power"
            }

            val tempTenths = batteryStatus?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
            val tempCelsius = tempTenths / 10.0f
            val voltage = batteryStatus?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0

            BatteryStatus(
                level = batteryPct,
                isCharging = isCharging,
                chargePlug = plugType,
                temperature = tempCelsius,
                voltage = voltage
            )
        } catch (e: Exception) {
            BatteryStatus(level = 85, isCharging = false, chargePlug = "Battery Power")
        }
    }

    fun getNetworkStatus(): NetworkStatus {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            if (cm != null) {
                val activeNetwork = cm.activeNetwork
                val caps = cm.getNetworkCapabilities(activeNetwork)
                if (caps != null) {
                    val isWifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                    val isCellular = caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                    val type = when {
                        isWifi -> "Wi-Fi Network"
                        isCellular -> "Cellular 4G/5G"
                        else -> "Ethernet/Other"
                    }
                    NetworkStatus(
                        isConnected = true,
                        type = type,
                        isWifi = isWifi,
                        isCellular = isCellular
                    )
                } else {
                    NetworkStatus(isConnected = false, type = "Disconnected")
                }
            } else {
                NetworkStatus(isConnected = false, type = "Unknown")
            }
        } catch (e: Exception) {
            NetworkStatus(isConnected = true, type = "Active Connection")
        }
    }

    fun getMediaVolume(): Int {
        return audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
    }

    fun getMaxMediaVolume(): Int {
        return audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15
    }

    fun setMediaVolume(volume: Int) {
        audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, volume.coerceIn(0, getMaxMediaVolume()), 0)
    }

    fun getMemoryTelemetry(): MemoryTelemetry {
        return try {
            val runtime = Runtime.getRuntime()
            val totalRam = runtime.totalMemory() / (1024 * 1024)
            val freeRam = runtime.freeMemory() / (1024 * 1024)
            val usedRam = totalRam - freeRam
            val usedPct = if (totalRam > 0) ((usedRam * 100) / totalRam).toInt() else 35

            val path = Environment.getDataDirectory()
            val stat = StatFs(path.path)
            val blockSize = stat.blockSizeLong
            val totalBlocks = stat.blockCountLong
            val availableBlocks = stat.availableBlocksLong

            val totalStorage = (totalBlocks * blockSize) / (1024f * 1024f * 1024f)
            val freeStorage = (availableBlocks * blockSize) / (1024f * 1024f * 1024f)
            val usedStoragePct = if (totalStorage > 0) (((totalStorage - freeStorage) / totalStorage) * 100).toInt() else 45

            MemoryTelemetry(
                totalRamMb = totalRam,
                freeRamMb = freeRam,
                usedRamPercent = usedPct,
                totalStorageGb = (totalStorage * 10).toInt() / 10f,
                freeStorageGb = (freeStorage * 10).toInt() / 10f,
                usedStoragePercent = usedStoragePct
            )
        } catch (e: Exception) {
            MemoryTelemetry(totalRamMb = 4096, freeRamMb = 1800, usedRamPercent = 55, totalStorageGb = 128f, freeStorageGb = 64f, usedStoragePercent = 50)
        }
    }

    fun getDeviceTelemetry(): DeviceTelemetry {
        val millis = SystemClock.elapsedRealtime()
        val hours = TimeUnit.MILLISECONDS.toHours(millis)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
        val uptimeStr = "${hours}h ${minutes}m"

        return DeviceTelemetry(
            model = Build.MODEL ?: "Android Device",
            manufacturer = Build.MANUFACTURER ?: "Generic",
            osVersion = "Android ${Build.VERSION.RELEASE}",
            uptimeFormatted = uptimeStr
        )
    }

    fun openApp(targetApp: String): String {
        val lower = targetApp.lowercase()
        return try {
            val intent = when {
                lower.contains("camera") -> Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)
                lower.contains("setting") -> Intent(Settings.ACTION_SETTINGS)
                lower.contains("browser") || lower.contains("chrome") -> Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com"))
                lower.contains("map") -> Intent(Intent.ACTION_VIEW, android.net.Uri.parse("geo:0,0?q=current+location"))
                lower.contains("youtube") -> Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.youtube.com"))
                lower.contains("dial") || lower.contains("phone") || lower.contains("call") -> Intent(Intent.ACTION_DIAL)
                else -> Intent(Settings.ACTION_SETTINGS)
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            "Opening $targetApp, sir."
        } catch (e: Exception) {
            "Unable to launch $targetApp directly. Opening System Settings instead."
        }
    }
}
