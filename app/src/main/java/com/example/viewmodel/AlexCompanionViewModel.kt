package com.example.viewmodel

import android.app.Application
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AlexAiRepository
import com.example.data.ai.LocalPlaceholderAiRepository
import com.example.data.local.MessageRepository
import com.example.data.local.SettingsRepository
import com.example.data.local.UltraAiDatabase
import com.example.model.ActiveSheet
import com.example.model.AlexEmotion
import com.example.model.AvailableVoiceOption
import com.example.model.AvatarState
import com.example.model.ChatMessage
import com.example.model.MessageRole
import com.example.model.SupportedLanguage
import com.example.model.VisemeShape
import com.example.model.VoicePreset
import com.example.model.VoiceSettings
import com.example.voice.SpeechInputManager
import com.example.voice.VoiceSynthEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AlexUiState(
    val avatarState: AvatarState = AvatarState.IDLE,
    val emotion: AlexEmotion = AlexEmotion.IDLE,
    val viseme: VisemeShape = VisemeShape.CLOSED,
    val audioRms: Float = 0f,
    val liveTranscript: String = "",
    val draftInput: String = "",
    val lastAlexMessage: ChatMessage? = null,
    val messages: List<ChatMessage> = emptyList(),
    val voiceSettings: VoiceSettings = VoiceSettings(),
    val availableVoices: List<AvailableVoiceOption> = emptyList(),
    val voiceEngineStatus: String = "Initializing…",
    val activeSheet: ActiveSheet = ActiveSheet.NONE,
    val isLiveAiConnected: Boolean = false,
    val aiNoticeMessage: String? = null,
    val errorBanner: String? = null,
    val lastFailedPrompt: String? = null,
    val systemReducedMotion: Boolean = false,
) {
    val effectiveReducedMotion: Boolean
        get() = voiceSettings.reducedMotion || systemReducedMotion
}

class AlexCompanionViewModel(application: Application) : AndroidViewModel(application) {

    private val aiRepository: AlexAiRepository = LocalPlaceholderAiRepository()
    private val messageRepository = MessageRepository(
        UltraAiDatabase.getInstance(application).chatMessageDao(),
    )
    private val settingsRepository = SettingsRepository(application)

    private val _avatarState = MutableStateFlow(AvatarState.IDLE)
    private val _emotion = MutableStateFlow(AlexEmotion.IDLE)
    private val _liveTranscript = MutableStateFlow("")
    private val _draftInput = MutableStateFlow("")
    private val _activeSheet = MutableStateFlow(ActiveSheet.NONE)
    private val _errorBanner = MutableStateFlow<String?>(null)
    private val _lastFailedPrompt = MutableStateFlow<String?>(null)
    private val _isMicPermissionGranted = MutableStateFlow(false)

    private var activeReplyJob: Job? = null
    private var emotionResetJob: Job? = null

    private val systemReducedMotion: Boolean = runCatching {
        val scale = Settings.Global.getFloat(
            application.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
        scale == 0f
    }.getOrDefault(false)

    private val voiceSynth = VoiceSynthEngine(
        context = application,
        onSpeechFinished = {
            if (_avatarState.value == AvatarState.SPEAKING) {
                _avatarState.value = AvatarState.IDLE
                scheduleEmotionReset()
                if (currentSettings.autoListenAfterReply && _isMicPermissionGranted.value) {
                    viewModelScope.launch {
                        delay(350L)
                        if (_avatarState.value == AvatarState.IDLE) {
                            startListeningInternal()
                        }
                    }
                }
            }
        },
        onError = { message ->
            _errorBanner.value = message
        },
    )

    private val speechInput = SpeechInputManager(
        context = application,
        onPartialText = { partial ->
            _liveTranscript.value = partial
        },
        onFinalText = { finalText ->
            _liveTranscript.value = ""
            submitPrompt(finalText)
        },
        onError = { message ->
            _avatarState.value = AvatarState.IDLE
            _emotion.value = AlexEmotion.IDLE
            _liveTranscript.value = ""
            _errorBanner.value = message
        },
    )

    private var currentSettings: VoiceSettings = VoiceSettings()
    private var currentMessages: List<ChatMessage> = emptyList()

    val uiState: StateFlow<AlexUiState> = combine(
        combine(_avatarState, _emotion, _liveTranscript, _draftInput) { a, e, t, d ->
            Quad(a, e, t, d)
        },
        combine(
            voiceSynth.currentViseme,
            voiceSynth.audioRms,
            speechInput.rmsLevel,
            speechInput.isListening,
        ) { viseme, ttsRms, micRms, listening ->
            AudioSnapshot(viseme, ttsRms, micRms, listening)
        },
        combine(
            messageRepository.messages,
            settingsRepository.settings,
            voiceSynth.availableVoices,
            voiceSynth.engineStatus,
        ) { messages, settings, voices, status ->
            currentSettings = settings
            currentMessages = messages
            DataSnapshot(messages, settings, voices, status)
        },
        combine(_activeSheet, _errorBanner, _lastFailedPrompt) { sheet, err, failed ->
            Triple(sheet, err, failed)
        },
    ) { core, audio, data, chrome ->
        val effectiveAvatarState = when {
            audio.listening -> AvatarState.LISTENING
            else -> core.avatarState
        }
        val effectiveRms = when (effectiveAvatarState) {
            AvatarState.LISTENING -> audio.micRms
            AvatarState.SPEAKING -> audio.ttsRms
            else -> 0f
        }
        val lastAlex = data.messages.lastOrNull { it.role == MessageRole.ALEX }
        AlexUiState(
            avatarState = effectiveAvatarState,
            emotion = if (effectiveAvatarState == AvatarState.LISTENING) AlexEmotion.LISTENING else core.emotion,
            viseme = if (effectiveAvatarState == AvatarState.SPEAKING) audio.viseme else VisemeShape.CLOSED,
            audioRms = effectiveRms,
            liveTranscript = core.liveTranscript,
            draftInput = core.draftInput,
            lastAlexMessage = lastAlex,
            messages = data.messages,
            voiceSettings = data.settings,
            availableVoices = data.voices,
            voiceEngineStatus = data.engineStatus,
            activeSheet = chrome.first,
            isLiveAiConnected = aiRepository.isLiveAiConnected,
            aiNoticeMessage = aiRepository.noticeMessage,
            errorBanner = chrome.second,
            lastFailedPrompt = chrome.third,
            systemReducedMotion = systemReducedMotion,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AlexUiState(
            isLiveAiConnected = aiRepository.isLiveAiConnected,
            aiNoticeMessage = aiRepository.noticeMessage,
            systemReducedMotion = systemReducedMotion,
        ),
    )

    fun setMicPermissionGranted(granted: Boolean) {
        _isMicPermissionGranted.value = granted
    }

    fun onDraftChanged(text: String) {
        _draftInput.value = text
    }

    fun toggleMicrophone() {
        _errorBanner.value = null
        if (speechInput.isListening.value || _avatarState.value == AvatarState.LISTENING) {
            speechInput.stopListening()
            _avatarState.value = AvatarState.IDLE
            _emotion.value = AlexEmotion.IDLE
            _liveTranscript.value = ""
        } else {
            startListeningInternal()
        }
    }

    fun startListeningAfterPermission() {
        _isMicPermissionGranted.value = true
        _errorBanner.value = null
        startListeningInternal()
    }

    private fun startListeningInternal() {
        emotionResetJob?.cancel()
        voiceSynth.stop()
        _avatarState.value = AvatarState.LISTENING
        _emotion.value = AlexEmotion.LISTENING
        _liveTranscript.value = ""
        speechInput.startListening(currentSettings.language)
    }

    fun sendDraft() {
        val text = _draftInput.value.trim()
        if (text.isEmpty()) return
        _draftInput.value = ""
        submitPrompt(text)
    }

    fun submitQuickPrompt(prompt: String) {
        submitPrompt(prompt)
    }

    fun retryLastFailedPrompt() {
        val failed = _lastFailedPrompt.value ?: return
        _errorBanner.value = null
        _lastFailedPrompt.value = null
        submitPrompt(failed)
    }

    private fun submitPrompt(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return

        activeReplyJob?.cancel()
        emotionResetJob?.cancel()
        voiceSynth.stop()
        speechInput.stopListening()
        _errorBanner.value = null
        _lastFailedPrompt.value = null

        activeReplyJob = viewModelScope.launch {
            _avatarState.value = AvatarState.THINKING
            _emotion.value = AlexEmotion.THINKING

            val userMsg = ChatMessage(
                role = MessageRole.USER,
                text = text,
                emotion = AlexEmotion.IDLE,
                languageCode = currentSettings.language.localeTag,
            )
            messageRepository.saveMessage(userMsg)

            try {
                val result = aiRepository.generateReply(
                    userMessage = text,
                    language = currentSettings.language,
                    history = currentMessages.takeLast(12),
                )

                val alexMsg = ChatMessage(
                    role = MessageRole.ALEX,
                    text = result.reply,
                    emotion = result.emotion,
                    languageCode = result.languageCode,
                    isSampleResponse = result.isPlaceholder,
                )
                messageRepository.saveMessage(alexMsg)
                _emotion.value = result.emotion

                if (currentSettings.isMuted) {
                    _avatarState.value = AvatarState.IDLE
                    scheduleEmotionReset()
                } else {
                    _avatarState.value = AvatarState.SPEAKING
                    voiceSynth.speak(
                        text = result.reply,
                        settings = currentSettings,
                        languageOverride = result.languageCode,
                    )
                }
            } catch (e: Exception) {
                _avatarState.value = AvatarState.IDLE
                _emotion.value = AlexEmotion.SAD
                _lastFailedPrompt.value = text
                _errorBanner.value = e.localizedMessage ?: "Couldn't generate a response. Please retry."
            }
        }
    }

    fun stopSpeaking() {
        voiceSynth.stop()
        if (_avatarState.value == AvatarState.SPEAKING) {
            _avatarState.value = AvatarState.IDLE
            scheduleEmotionReset()
        }
    }

    fun repeatLastResponse() {
        val last = currentMessages.lastOrNull { it.role == MessageRole.ALEX } ?: return
        replayMessage(last)
    }

    fun replayMessage(message: ChatMessage) {
        if (currentSettings.isMuted) {
            _errorBanner.value = "Voice is muted. Unmute to hear ALEX speak."
            return
        }
        emotionResetJob?.cancel()
        speechInput.stopListening()
        _emotion.value = message.emotion
        _avatarState.value = AvatarState.SPEAKING
        voiceSynth.speak(
            text = message.text,
            settings = currentSettings,
            languageOverride = message.languageCode,
        )
    }

    fun previewVoice() {
        val lang = currentSettings.language
        val previewSettings = currentSettings.copy(isMuted = false)
        emotionResetJob?.cancel()
        speechInput.stopListening()
        _emotion.value = AlexEmotion.HAPPY
        _avatarState.value = AvatarState.SPEAKING
        voiceSynth.speak(
            text = lang.previewPhrase,
            settings = previewSettings,
            languageOverride = lang.localeTag,
        )
    }

    fun toggleMute() {
        val nextMuted = !currentSettings.isMuted
        if (nextMuted) {
            stopSpeaking()
        }
        updateSettings { it.copy(isMuted = nextMuted) }
    }

    fun setLanguage(language: SupportedLanguage) {
        updateSettings { it.copy(language = language, deviceVoiceName = "") }
        voiceSynth.refreshVoices(language)
    }

    fun setVoicePreset(preset: VoicePreset) {
        updateSettings {
            it.copy(
                voicePreset = preset,
                speechPitch = preset.pitchMultiplier,
                speechSpeed = preset.rateMultiplier,
            )
        }
    }

    fun setDeviceVoice(voiceName: String) {
        updateSettings { it.copy(deviceVoiceName = voiceName) }
    }

    fun setSpeechSpeed(speed: Float) {
        updateSettings { it.copy(speechSpeed = speed) }
    }

    fun setSpeechPitch(pitch: Float) {
        updateSettings { it.copy(speechPitch = pitch) }
    }

    fun setVolume(volume: Float) {
        updateSettings { it.copy(volume = volume) }
    }

    fun setAutoListen(enabled: Boolean) {
        updateSettings { it.copy(autoListenAfterReply = enabled) }
    }

    fun setReducedMotion(enabled: Boolean) {
        updateSettings { it.copy(reducedMotion = enabled) }
    }

    fun setParticlesEnabled(enabled: Boolean) {
        updateSettings { it.copy(particlesEnabled = enabled) }
    }

    fun openSheet(sheet: ActiveSheet) {
        if (sheet == ActiveSheet.VOICE_STUDIO) {
            voiceSynth.refreshVoices(currentSettings.language)
        }
        _activeSheet.value = sheet
    }

    fun closeSheet() {
        _activeSheet.value = ActiveSheet.NONE
    }

    fun clearConversation() {
        viewModelScope.launch {
            stopSpeaking()
            messageRepository.clearAll()
            _emotion.value = AlexEmotion.IDLE
        }
    }

    fun dismissError() {
        _errorBanner.value = null
    }

    private fun updateSettings(transform: (VoiceSettings) -> VoiceSettings) {
        viewModelScope.launch {
            settingsRepository.update(transform)
        }
    }

    private fun scheduleEmotionReset() {
        emotionResetJob?.cancel()
        emotionResetJob = viewModelScope.launch {
            delay(4_500L)
            if (_avatarState.value == AvatarState.IDLE) {
                _emotion.value = AlexEmotion.IDLE
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechInput.release()
        voiceSynth.release()
    }

    private data class Quad<A, B, C, D>(
        val avatarState: A,
        val emotion: B,
        val liveTranscript: C,
        val draftInput: D,
    )

    private data class AudioSnapshot(
        val viseme: VisemeShape,
        val ttsRms: Float,
        val micRms: Float,
        val listening: Boolean,
    )

    private data class DataSnapshot(
        val messages: List<ChatMessage>,
        val settings: VoiceSettings,
        val voices: List<AvailableVoiceOption>,
        val engineStatus: String,
    )
}
