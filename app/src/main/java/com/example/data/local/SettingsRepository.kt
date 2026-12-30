package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.SupportedLanguage
import com.example.model.VoicePreset
import com.example.model.VoiceSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ultraAiDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ultraai_settings",
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val VOICE_PRESET = stringPreferencesKey("voice_preset")
        val DEVICE_VOICE_NAME = stringPreferencesKey("device_voice_name")
        val SPEECH_SPEED = floatPreferencesKey("speech_speed")
        val SPEECH_PITCH = floatPreferencesKey("speech_pitch")
        val VOLUME = floatPreferencesKey("volume")
        val IS_MUTED = booleanPreferencesKey("is_muted")
        val AUTO_LISTEN = booleanPreferencesKey("auto_listen")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val PARTICLES_ENABLED = booleanPreferencesKey("particles_enabled")
    }

    val settings: Flow<VoiceSettings> = context.ultraAiDataStore.data.map { prefs ->
        val languageName = prefs[Keys.LANGUAGE] ?: SupportedLanguage.ENGLISH.name
        val presetName = prefs[Keys.VOICE_PRESET] ?: VoicePreset.WARM_FRIENDLY.name
        VoiceSettings(
            language = runCatching { SupportedLanguage.valueOf(languageName) }
                .getOrDefault(SupportedLanguage.ENGLISH),
            voicePreset = runCatching { VoicePreset.valueOf(presetName) }
                .getOrDefault(VoicePreset.WARM_FRIENDLY),
            deviceVoiceName = prefs[Keys.DEVICE_VOICE_NAME] ?: "",
            speechSpeed = (prefs[Keys.SPEECH_SPEED] ?: 1.0f).coerceIn(0.6f, 1.5f),
            speechPitch = (prefs[Keys.SPEECH_PITCH] ?: 0.96f).coerceIn(0.7f, 1.3f),
            volume = (prefs[Keys.VOLUME] ?: 0.92f).coerceIn(0f, 1f),
            isMuted = prefs[Keys.IS_MUTED] ?: false,
            autoListenAfterReply = prefs[Keys.AUTO_LISTEN] ?: false,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            particlesEnabled = prefs[Keys.PARTICLES_ENABLED] ?: true,
        )
    }

    suspend fun update(transform: (VoiceSettings) -> VoiceSettings) {
        context.ultraAiDataStore.edit { prefs ->
            val current = VoiceSettings(
                language = runCatching {
                    SupportedLanguage.valueOf(prefs[Keys.LANGUAGE] ?: SupportedLanguage.ENGLISH.name)
                }.getOrDefault(SupportedLanguage.ENGLISH),
                voicePreset = runCatching {
                    VoicePreset.valueOf(prefs[Keys.VOICE_PRESET] ?: VoicePreset.WARM_FRIENDLY.name)
                }.getOrDefault(VoicePreset.WARM_FRIENDLY),
                deviceVoiceName = prefs[Keys.DEVICE_VOICE_NAME] ?: "",
                speechSpeed = (prefs[Keys.SPEECH_SPEED] ?: 1.0f).coerceIn(0.6f, 1.5f),
                speechPitch = (prefs[Keys.SPEECH_PITCH] ?: 0.96f).coerceIn(0.7f, 1.3f),
                volume = (prefs[Keys.VOLUME] ?: 0.92f).coerceIn(0f, 1f),
                isMuted = prefs[Keys.IS_MUTED] ?: false,
                autoListenAfterReply = prefs[Keys.AUTO_LISTEN] ?: false,
                reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
                particlesEnabled = prefs[Keys.PARTICLES_ENABLED] ?: true,
            )
            val updated = transform(current)
            prefs[Keys.LANGUAGE] = updated.language.name
            prefs[Keys.VOICE_PRESET] = updated.voicePreset.name
            prefs[Keys.DEVICE_VOICE_NAME] = updated.deviceVoiceName
            prefs[Keys.SPEECH_SPEED] = updated.speechSpeed.coerceIn(0.6f, 1.5f)
            prefs[Keys.SPEECH_PITCH] = updated.speechPitch.coerceIn(0.7f, 1.3f)
            prefs[Keys.VOLUME] = updated.volume.coerceIn(0f, 1f)
            prefs[Keys.IS_MUTED] = updated.isMuted
            prefs[Keys.AUTO_LISTEN] = updated.autoListenAfterReply
            prefs[Keys.REDUCED_MOTION] = updated.reducedMotion
            prefs[Keys.PARTICLES_ENABLED] = updated.particlesEnabled
        }
    }
}
