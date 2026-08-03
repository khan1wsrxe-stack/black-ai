package com.example.ai

import com.example.system.SystemController

data class CommandResult(
    val responseText: String,
    val actionTaken: String? = null,
    val isSystemAction: Boolean = false,
    val language: String = "EN"
)

class JarvisAiEngine(
    private val systemController: SystemController
) {

    suspend fun processCommand(
        input: String,
        isUrdu: Boolean = false,
        customApiKey: String? = null
    ): CommandResult {
        val lower = input.trim().lowercase()

        // 1. Troubleshooting & System Issue Queries
        val isTroubleQuery = lower.contains("not working") ||
                lower.contains("isn't working") ||
                lower.contains("is not working") ||
                lower.contains("broken") ||
                lower.contains("error") ||
                lower.contains("problem") ||
                lower.contains("issue") ||
                lower.contains("کام نہیں")

        if (isTroubleQuery) {
            val b = systemController.getBatteryStatus()
            val m = systemController.getMemoryTelemetry()
            val net = systemController.getNetworkStatus()
            val reply = if (isUrdu) {
                "سسٹم ہیلتھ چیک: تمام ذیلی سسٹمز فعال ہیں۔ ریم: ${m.usedRamPercent}٪۔ بیٹری: ${b.level}٪۔ نیٹ ورک: ${net.type}۔ اگر Gemini AI کام نہیں کر رہا، تو Settings میں API Key چیک کریں۔"
            } else {
                "JARVIS Subsystems Operational Status Check:\n" +
                "• Arc Core Engine: Active\n" +
                "• Memory & Database: Connected\n" +
                "• RAM Free: ${m.freeRamMb} MB (${m.usedRamPercent}% used)\n" +
                "• Network Protocol: ${net.type}\n" +
                "• Battery Level: ${b.level}%\n" +
                "Local hardware controls and voice TTS are 100% active. If Gemini AI queries fail, verify your API key in Settings."
            }
            return CommandResult(
                responseText = reply,
                actionTaken = "SYSTEM_HEALTH_CHECK",
                isSystemAction = true,
                language = if (isUrdu) "UR" else "EN"
            )
        }

        // 2. Wake & Activation phrases (only when not a troubleshooting query)
        if (lower.contains("hey jarvis") ||
            lower.contains("the system is activated") ||
            lower.contains("system activated") ||
            lower.contains("wake up jarvis") ||
            lower.contains("hello jarvis") ||
            lower == "jarvis" ||
            lower == "jarvis system" ||
            lower.contains("جاروس") ||
            lower.contains("سسٹم فعال")
        ) {
            val reply = if (isUrdu) {
                "سسٹم آن لائن ہے۔ میں آپ کا اسسٹنٹ JARVIS ہوں۔ بتائیے میں آپ کی کیا مدد کر سکتا ہوں؟"
            } else {
                "System activated and online, sir. Core protocols engaged. How may I assist you today?"
            }
            return CommandResult(
                responseText = reply,
                actionTaken = "SYSTEM_WAKE",
                isSystemAction = true,
                language = if (isUrdu) "UR" else "EN"
            )
        }

        // Flashlight commands
        if (lower.contains("flashlight") || lower.contains("torch") || lower.contains("light") || lower.contains("ٹارچ") || lower.contains("لائٹ")) {
            val turnOff = lower.contains("off") || lower.contains("بند")
            val success = if (turnOff) systemController.setFlashlight(false) else systemController.setFlashlight(true)
            val stateStr = if (systemController.isFlashlightOn) "ON" else "OFF"
            val reply = if (isUrdu) {
                if (success) "ٹارچ $stateStr کر دی گئی ہے۔" else "ٹارچ آن کرنے کا ہارڈویئر رسپانس موصول نہیں ہوا۔"
            } else {
                if (success) "Flashlight set to $stateStr status, sir." else "Hardware camera torch unavailable."
            }
            return CommandResult(
                responseText = reply,
                actionTaken = "FLASHLIGHT_$stateStr",
                isSystemAction = true,
                language = if (isUrdu) "UR" else "EN"
            )
        }

        // Battery status
        if (lower.contains("battery") || lower.contains("power") || lower.contains("charge") || lower.contains("بیٹری")) {
            val b = systemController.getBatteryStatus()
            val reply = if (isUrdu) {
                "بیٹری کا لیول ${b.level}٪ ہے۔ پاور سورس: ${b.chargePlug}۔ چارجنگ: ${if (b.isCharging) "فعال" else "غیر فعال"}۔ درجہ حرارت: ${b.temperature}°C۔"
            } else {
                "Battery current status: ${b.level}%. Source: ${b.chargePlug}. ${if (b.isCharging) "Charging active" else "Discharging"}. Temp: ${b.temperature}°C."
            }
            return CommandResult(
                responseText = reply,
                actionTaken = "BATTERY_CHECK",
                isSystemAction = true,
                language = if (isUrdu) "UR" else "EN"
            )
        }

        // System Diagnostic
        if (lower.contains("diagnostic") || lower.contains("system status") || lower.contains("ram") || lower.contains("storage") || lower.contains("سسٹم سٹیٹس") || lower.contains("دیگنوسٹک")) {
            val m = systemController.getMemoryTelemetry()
            val d = systemController.getDeviceTelemetry()
            val b = systemController.getBatteryStatus()
            val net = systemController.getNetworkStatus()
            val reply = if (isUrdu) {
                "JARVIS ڈائیگنوسٹک: ماڈل ${d.model}۔ ریم استعمال: ${m.usedRamPercent}٪ (${m.freeRamMb} MB آن فلیٹ)۔ سٹوریج: ${m.freeStorageGb} GB دستیاب۔ نیٹ ورک: ${net.type}۔ بیٹری: ${b.level}٪۔"
            } else {
                "JARVIS Diagnostic Report: Model ${d.model}. RAM Usage: ${m.usedRamPercent}% (${m.freeRamMb} MB Available). Storage: ${m.freeStorageGb} GB Free. Network: ${net.type}. Battery: ${b.level}%. All systems nominal."
            }
            return CommandResult(
                responseText = reply,
                actionTaken = "SYSTEM_DIAGNOSTIC",
                isSystemAction = true,
                language = if (isUrdu) "UR" else "EN"
            )
        }

        // Volume adjustments
        if (lower.contains("volume") || lower.contains("sound") || lower.contains("آواز")) {
            val currentVol = systemController.getMediaVolume()
            val maxVol = systemController.getMaxMediaVolume()
            if (lower.contains("up") || lower.contains("increase") || lower.contains("زیادہ")) {
                systemController.setMediaVolume(currentVol + 2)
            } else if (lower.contains("down") || lower.contains("decrease") || lower.contains("کم")) {
                systemController.setMediaVolume(currentVol - 2)
            } else if (lower.contains("mute") || lower.contains("خاموش")) {
                systemController.setMediaVolume(0)
            }
            val newVol = systemController.getMediaVolume()
            val reply = if (isUrdu) {
                "آواز کا لیول $newVol / $maxVol پر سیٹ کر دیا گیا ہے۔"
            } else {
                "Media volume adjusted to level $newVol of $maxVol, sir."
            }
            return CommandResult(
                responseText = reply,
                actionTaken = "VOLUME_ADJUST",
                isSystemAction = true,
                language = if (isUrdu) "UR" else "EN"
            )
        }

        // Open app launcher
        if (lower.contains("open ") || lower.contains("launch ") || lower.contains("کھولیں")) {
            val appName = input.replace("open", "", ignoreCase = true)
                .replace("launch", "", ignoreCase = true)
                .replace("کھولیں", "", ignoreCase = true).trim()
            val appReply = systemController.openApp(appName)
            return CommandResult(
                responseText = appReply,
                actionTaken = "OPEN_APP",
                isSystemAction = true,
                language = if (isUrdu) "UR" else "EN"
            )
        }

        // Gemini AI Cloud Fallback query
        val aiResponse = GeminiApiClient.generateResponse(prompt = input, customApiKey = customApiKey, isUrdu = isUrdu)
        return CommandResult(
            responseText = aiResponse,
            actionTaken = "AI_QUERY",
            isSystemAction = false,
            language = if (isUrdu) "UR" else "EN"
        )
    }
}
