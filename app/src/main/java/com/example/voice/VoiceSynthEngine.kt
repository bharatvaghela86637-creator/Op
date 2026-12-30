package com.example.voice

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.model.AvailableVoiceOption
import com.example.model.SupportedLanguage
import com.example.model.VisemeShape
import com.example.model.VoiceSettings
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VoiceSynthEngine(
    context: Context,
    private val onSpeechFinished: () -> Unit,
    private val onError: (String) -> Unit,
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var tts: TextToSpeech? = null
    private var isReady = false
    private var currentUtteranceId: String? = null
    private var lipSyncJob: Job? = null

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _audioRms = MutableStateFlow(0f)
    val audioRms: StateFlow<Float> = _audioRms.asStateFlow()

    private val _currentViseme = MutableStateFlow(VisemeShape.CLOSED)
    val currentViseme: StateFlow<VisemeShape> = _currentViseme.asStateFlow()

    private val _availableVoices = MutableStateFlow<List<AvailableVoiceOption>>(emptyList())
    val availableVoices: StateFlow<List<AvailableVoiceOption>> = _availableVoices.asStateFlow()

    private val _engineStatus = MutableStateFlow("Initializing device voice…")
    val engineStatus: StateFlow<String> = _engineStatus.asStateFlow()

    init {
        initTts()
    }

    private fun initTts() {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    isReady = true
                    _engineStatus.value = "Android Neural / System TTS ready"
                    attachProgressListener()
                    refreshVoices(SupportedLanguage.ENGLISH)
                } else {
                    isReady = false
                    _engineStatus.value = "On-device TTS unavailable on this emulator"
                    Log.w(TAG, "TextToSpeech init failed with status=$status")
                }
            }
        } catch (e: Exception) {
            isReady = false
            _engineStatus.value = "On-device TTS unavailable"
            Log.e(TAG, "Failed to create TextToSpeech", e)
        }
    }

    private fun attachProgressListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                if (utteranceId == currentUtteranceId) {
                    _isSpeaking.value = true
                }
            }

            override fun onDone(utteranceId: String?) {
                if (utteranceId == currentUtteranceId) {
                    scope.launch {
                        finishSpeaking()
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                if (utteranceId == currentUtteranceId) {
                    scope.launch {
                        finishSpeaking()
                    }
                }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                if (utteranceId == currentUtteranceId) {
                    scope.launch {
                        Log.w(TAG, "TTS error code=$errorCode")
                        finishSpeaking()
                    }
                }
            }

            override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                if (utteranceId == currentUtteranceId) {
                    val text = lastSpokenText
                    if (text.isNotEmpty() && start in text.indices) {
                        val safeEnd = end.coerceIn(start + 1, text.length)
                        val word = text.substring(start, safeEnd)
                        scope.launch {
                            animateWordVisemes(word, lastEffectiveSpeed)
                        }
                    }
                }
            }
        })
    }

    private var lastSpokenText: String = ""
    private var lastEffectiveSpeed: Float = 1.0f

    fun refreshVoices(language: SupportedLanguage) {
        if (!isReady) return
        val engine = tts ?: return
        val voices = runCatching { engine.voices }.getOrNull().orEmpty()
        val langPrefix = language.localeTag.substringBefore('-').lowercase()

        val sorted = voices
            .filter { voice ->
                voice.locale.language.lowercase() == langPrefix ||
                    voice.locale.language.lowercase() in setOf("en", "hi", "gu")
            }
            .sortedWith(
                compareByDescending<Voice> { it.locale.language.lowercase() == langPrefix }
                    .thenByDescending { scoreMaleVoice(it.name) }
                    .thenByDescending { it.quality },
            )
            .take(18)
            .map { voice ->
                val cleanLabel = formatVoiceLabel(voice)
                AvailableVoiceOption(
                    name = voice.name,
                    label = cleanLabel,
                    localeTag = voice.locale.toLanguageTag(),
                    isNetworkRequired = voice.isNetworkConnectionRequired,
                )
            }
        _availableVoices.value = sorted
    }

    fun speak(
        text: String,
        settings: VoiceSettings,
        languageOverride: String? = null,
    ) {
        stop()
        if (text.isBlank() || settings.isMuted) {
            return
        }

        val effectiveRate = (settings.speechSpeed * settings.voicePreset.rateMultiplier)
            .coerceIn(0.6f, 1.6f)
        val effectivePitch = (settings.speechPitch * settings.voicePreset.pitchMultiplier)
            .coerceIn(0.65f, 1.35f)

        lastSpokenText = text
        lastEffectiveSpeed = effectiveRate

        if (!isReady || tts == null) {
            onError("On-device TTS engine isn't ready yet. Check device speech settings.")
            return
        }

        val engine = tts ?: return
        val localeTag = languageOverride ?: settings.language.localeTag
        val locale = Locale.forLanguageTag(localeTag)
        val langResult = engine.setLanguage(locale)

        if (langResult == TextToSpeech.LANG_MISSING_DATA ||
            langResult == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            // Gracefully fall back to English locale while surfacing clear notice.
            engine.setLanguage(Locale.US)
            onError("${settings.language.displayName} voice pack isn't installed on this device; speaking with fallback voice.")
        } else {
            applyBestVoice(engine, locale, settings.deviceVoiceName)
        }

        engine.setSpeechRate(effectiveRate)
        engine.setPitch(effectivePitch)

        val utteranceId = UUID.randomUUID().toString()
        currentUtteranceId = utteranceId
        _isSpeaking.value = true

        // Start baseline lip-sync stream immediately; onRangeStart refines per-word when supported.
        startFallbackLipSync(text, effectiveRate)

        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, settings.volume.coerceIn(0f, 1f))
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
        }

        val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        if (result == TextToSpeech.ERROR) {
            finishSpeaking()
            onError("Couldn't play voice audio on this device.")
        }
    }

    fun stop() {
        currentUtteranceId = null
        lipSyncJob?.cancel()
        lipSyncJob = null
        try {
            tts?.stop()
        } catch (e: Exception) {
            Log.w(TAG, "Error stopping TTS", e)
        }
        _isSpeaking.value = false
        _audioRms.value = 0f
        _currentViseme.value = VisemeShape.CLOSED
    }

    fun release() {
        stop()
        scope.cancel()
        try {
            tts?.shutdown()
        } catch (e: Exception) {
            Log.w(TAG, "Error shutting down TTS", e)
        } finally {
            tts = null
        }
    }

    private fun finishSpeaking() {
        lipSyncJob?.cancel()
        lipSyncJob = null
        currentUtteranceId = null
        _isSpeaking.value = false
        _audioRms.value = 0f
        _currentViseme.value = VisemeShape.CLOSED
        onSpeechFinished()
    }

    private fun applyBestVoice(engine: TextToSpeech, locale: Locale, selectedName: String) {
        val voices = runCatching { engine.voices }.getOrNull().orEmpty()
        if (selectedName.isNotBlank()) {
            val chosen = voices.firstOrNull { it.name == selectedName }
            if (chosen != null) {
                engine.voice = chosen
                return
            }
        }
        val preferredMale = voices
            .filter { it.locale.language.equals(locale.language, ignoreCase = true) }
            .maxByOrNull { scoreMaleVoice(it.name) * 100 + it.quality }
        if (preferredMale != null) {
            engine.voice = preferredMale
        }
    }

    private fun scoreMaleVoice(name: String): Int {
        val lower = name.lowercase()
        return when {
            listOf("male", "iom", "iol", "tpd", "enc", "gba", "his", "guj-x-gum").any { it in lower } -> 3
            listOf("female", "iof", "tpf", "sfg").any { it in lower } -> -2
            else -> 0
        }
    }

    private fun formatVoiceLabel(voice: Voice): String {
        val lang = voice.locale.displayLanguage.ifBlank { voice.locale.language.uppercase() }
        val country = voice.locale.country
        val tag = if (country.isNotBlank()) "$lang ($country)" else lang
        val qualityLabel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP &&
            voice.quality >= Voice.QUALITY_HIGH
        ) {
            "HQ"
        } else {
            "Std"
        }
        val shortCode = voice.name.substringAfterLast('-').take(6).uppercase()
        return "$tag · $qualityLabel · $shortCode"
    }

    private fun animateWordVisemes(word: String, speed: Float) {
        lipSyncJob?.cancel()
        lipSyncJob = scope.launch {
            val frames = VisemeMapper.buildVisemeFramesForWord(word)
            val stepMs = (78f / speed.coerceIn(0.6f, 1.6f)).toLong().coerceIn(42L, 120L)
            for (shape in frames) {
                if (!_isSpeaking.value) break
                _currentViseme.value = shape
                _audioRms.value = VisemeMapper.energyForViseme(shape)
                delay(stepMs)
            }
            if (_isSpeaking.value) {
                _currentViseme.value = VisemeShape.CLOSED
                _audioRms.value = 0.14f
            }
        }
    }

    private fun startFallbackLipSync(text: String, speed: Float) {
        lipSyncJob?.cancel()
        lipSyncJob = scope.launch {
            val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
            val stepMs = (95f / speed.coerceIn(0.6f, 1.6f)).toLong().coerceIn(55L, 130L)
            for (word in words) {
                if (!_isSpeaking.value) break
                val frames = VisemeMapper.buildVisemeFramesForWord(word)
                for (shape in frames) {
                    if (!_isSpeaking.value) break
                    _currentViseme.value = shape
                    _audioRms.value = VisemeMapper.energyForViseme(shape)
                    delay(stepMs)
                }
                _currentViseme.value = VisemeShape.CLOSED
                _audioRms.value = 0.12f
                delay(45L)
            }
        }
    }

    companion object {
        private const val TAG = "VoiceSynthEngine"
    }
}
