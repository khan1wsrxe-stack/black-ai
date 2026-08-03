package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.JarvisAiEngine
import com.example.data.JarvisDatabase
import com.example.data.JarvisLogEntity
import com.example.data.JarvisNoteEntity
import com.example.data.JarvisRepository
import com.example.system.BatteryStatus
import com.example.system.DeviceTelemetry
import com.example.system.MemoryTelemetry
import com.example.system.NetworkStatus
import com.example.system.SystemController
import com.example.voice.SpeechManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class JarvisTab {
    HUD_CORE,
    TELEMETRY,
    TERMINAL_LOGS,
    SETTINGS
}

class JarvisViewModel(application: Application) : AndroidViewModel(application) {

    val systemController = SystemController(application)
    private val database = JarvisDatabase.getDatabase(application)
    private val repository = JarvisRepository(database.jarvisDao())
    private val aiEngine = JarvisAiEngine(systemController)

    private val _selectedTab = MutableStateFlow(JarvisTab.HUD_CORE)
    val selectedTab: StateFlow<JarvisTab> = _selectedTab.asStateFlow()

    private val _isUrduMode = MutableStateFlow(false)
    val isUrduMode: StateFlow<Boolean> = _isUrduMode.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _transcript = MutableStateFlow("")
    val transcript: StateFlow<String> = _transcript.asStateFlow()

    private val _lastJarvisResponse = MutableStateFlow(
        "System activated and online, sir. Core protocols engaged."
    )
    val lastJarvisResponse: StateFlow<String> = _lastJarvisResponse.asStateFlow()

    private val _voiceRms = MutableStateFlow(0f)
    val voiceRms: StateFlow<Float> = _voiceRms.asStateFlow()

    private val _isSystemActivated = MutableStateFlow(true)
    val isSystemActivated: StateFlow<Boolean> = _isSystemActivated.asStateFlow()

    // Telemetry state flows
    private val _batteryStatus = MutableStateFlow(systemController.getBatteryStatus())
    val batteryStatus: StateFlow<BatteryStatus> = _batteryStatus.asStateFlow()

    private val _networkStatus = MutableStateFlow(systemController.getNetworkStatus())
    val networkStatus: StateFlow<NetworkStatus> = _networkStatus.asStateFlow()

    private val _memoryTelemetry = MutableStateFlow(systemController.getMemoryTelemetry())
    val memoryTelemetry: StateFlow<MemoryTelemetry> = _memoryTelemetry.asStateFlow()

    private val _deviceTelemetry = MutableStateFlow(systemController.getDeviceTelemetry())
    val deviceTelemetry: StateFlow<DeviceTelemetry> = _deviceTelemetry.asStateFlow()

    private val _isFlashlightOn = MutableStateFlow(systemController.isFlashlightOn)
    val isFlashlightOn: StateFlow<Boolean> = _isFlashlightOn.asStateFlow()

    private val _mediaVolume = MutableStateFlow(systemController.getMediaVolume())
    val mediaVolume: StateFlow<Int> = _mediaVolume.asStateFlow()

    val maxMediaVolume: Int = systemController.getMaxMediaVolume()

    val logs: StateFlow<List<JarvisLogEntity>> = repository.allLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val notes: StateFlow<List<JarvisNoteEntity>> = repository.allNotes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _customApiKey = MutableStateFlow("")
    val customApiKey: StateFlow<String> = _customApiKey.asStateFlow()

    private val _ttsPitch = MutableStateFlow(0.95f)
    val ttsPitch: StateFlow<Float> = _ttsPitch.asStateFlow()

    private val _ttsSpeed = MutableStateFlow(1.05f)
    val ttsSpeed: StateFlow<Float> = _ttsSpeed.asStateFlow()

    private var speechManager: SpeechManager? = null

    init {
        speechManager = SpeechManager(
            context = application,
            onSpeechResult = { result ->
                _transcript.value = result
                processUserInput(result)
            },
            onRmsChanged = { rms ->
                _voiceRms.value = rms.coerceIn(0f, 10f)
            },
            onListeningStateChanged = { listening ->
                _isListening.value = listening
            },
            onSpeechError = { error ->
                _isListening.value = false
                viewModelScope.launch {
                    repository.logEvent("SYSTEM", error, if (_isUrduMode.value) "UR" else "EN")
                }
            }
        )

        refreshTelemetry()
        // Log initial activation event
        viewModelScope.launch {
            repository.logEvent(
                sender = "SYSTEM",
                text = "JARVIS Core Activated - All Telemetry Streams Online",
                actionTaken = "SYSTEM_INITIALIZE"
            )
        }
    }

    fun selectTab(tab: JarvisTab) {
        _selectedTab.value = tab
    }

    fun toggleUrduMode(enabled: Boolean) {
        _isUrduMode.value = enabled
        val greeting = if (enabled) {
            "اردو موڈ آن کر دیا گیا ہے۔ میں جاروس ہوں، آپ کا ذہین اسسٹنٹ۔"
        } else {
            "English protocol active. Ready for your command, sir."
        }
        _lastJarvisResponse.value = greeting
        speak(greeting)
    }

    fun refreshTelemetry() {
        _batteryStatus.value = systemController.getBatteryStatus()
        _networkStatus.value = systemController.getNetworkStatus()
        _memoryTelemetry.value = systemController.getMemoryTelemetry()
        _deviceTelemetry.value = systemController.getDeviceTelemetry()
        _isFlashlightOn.value = systemController.isFlashlightOn
        _mediaVolume.value = systemController.getMediaVolume()
    }

    fun toggleFlashlight() {
        val newState = systemController.toggleFlashlight()
        _isFlashlightOn.value = systemController.isFlashlightOn
        val text = if (_isUrduMode.value) {
            if (systemController.isFlashlightOn) "ٹارچ آن ہو گئی ہے۔" else "ٹارچ بند کر دی گئی ہے۔"
        } else {
            if (systemController.isFlashlightOn) "Flashlight activated, sir." else "Flashlight turned off."
        }
        _lastJarvisResponse.value = text
        speak(text)
        viewModelScope.launch {
            repository.logEvent("JARVIS", text, if (_isUrduMode.value) "UR" else "EN", "FLASHLIGHT_TOGGLE")
        }
    }

    fun setMediaVolume(vol: Int) {
        systemController.setMediaVolume(vol)
        _mediaVolume.value = systemController.getMediaVolume()
    }

    fun openApp(appName: String) {
        val reply = systemController.openApp(appName)
        _lastJarvisResponse.value = reply
        speak(reply)
        viewModelScope.launch {
            repository.logEvent("JARVIS", reply, actionTaken = "OPEN_APP_$appName")
        }
    }

    fun startListening() {
        speechManager?.startListening(isUrdu = _isUrduMode.value)
    }

    fun stopListening() {
        speechManager?.stopListening()
    }

    fun processUserInput(input: String) {
        if (input.isBlank()) return
        _transcript.value = input

        viewModelScope.launch {
            // Log user message
            repository.logEvent("USER", input, if (_isUrduMode.value) "UR" else "EN")

            val result = aiEngine.processCommand(
                input = input,
                isUrdu = _isUrduMode.value,
                customApiKey = _customApiKey.value
            )

            _lastJarvisResponse.value = result.responseText
            speak(result.responseText)
            refreshTelemetry()

            // Log JARVIS response
            repository.logEvent(
                sender = "JARVIS",
                text = result.responseText,
                language = result.language,
                actionTaken = result.actionTaken
            )
        }
    }

    fun speak(text: String) {
        _isSpeaking.value = true
        speechManager?.speak(text, isUrdu = _isUrduMode.value)
    }

    fun updateApiKey(key: String) {
        _customApiKey.value = key
    }

    fun updateTtsSettings(pitch: Float, speed: Float) {
        _ttsPitch.value = pitch
        _ttsSpeed.value = speed
        speechManager?.setPitchAndSpeed(pitch, speed)
    }

    fun addNote(title: String, content: String) {
        viewModelScope.launch {
            repository.addNote(title, content)
            val msg = if (_isUrduMode.value) "نوٹ محفوظ کر لیا گیا ہے۔" else "Note saved into memory core, sir."
            _lastJarvisResponse.value = msg
            speak(msg)
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            repository.deleteNote(id)
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            repository.clearLogs()
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechManager?.destroy()
    }
}
