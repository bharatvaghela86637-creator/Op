package com.example.model

enum class AvatarState(val statusText: String) {
    IDLE("ALEX is ready"),
    LISTENING("ALEX is listening…"),
    THINKING("ALEX is thinking…"),
    SPEAKING("ALEX is speaking…"),
}

enum class AlexEmotion(val label: String) {
    IDLE("Calm"),
    HAPPY("Happy"),
    SURPRISED("Surprised"),
    SAD("Empathetic"),
    EXPLAINING("Explaining"),
    THINKING("Thoughtful"),
    LISTENING("Attentive"),
}

enum class VisemeShape {
    CLOSED,
    NARROW,
    MID,
    WIDE,
    ROUND,
}

enum class SupportedLanguage(
    val localeTag: String,
    val badge: String,
    val displayName: String,
    val nativeLabel: String,
    val previewPhrase: String,
) {
    ENGLISH(
        localeTag = "en-US",
        badge = "EN",
        displayName = "English",
        nativeLabel = "English",
        previewPhrase = "Hey! I'm ALEX, your UltraAI companion. It's awesome to talk with you.",
    ),
    HINDI(
        localeTag = "hi-IN",
        badge = "HI",
        displayName = "Hindi",
        nativeLabel = "हिन्दी",
        previewPhrase = "नमस्ते! मैं एलेक्स हूँ, आपका अल्ट्रा एआई साथी। आपसे बात करके बहुत अच्छा लगा।",
    ),
    GUJARATI(
        localeTag = "gu-IN",
        badge = "GU",
        displayName = "Gujarati",
        nativeLabel = "ગુજરાતી",
        previewPhrase = "નમસ્તે! હું એલેક્સ છું, તમારો અલ્ટ્રા એઆઈ સાથી. તમારી સાથે વાત કરીને આનંદ થયો.",
    ),
}

enum class VoicePreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val pitchMultiplier: Float,
    val rateMultiplier: Float,
) {
    WARM_FRIENDLY(
        id = "warm",
        title = "Warm",
        subtitle = "Friendly youthful male",
        pitchMultiplier = 0.96f,
        rateMultiplier = 1.00f,
    ),
    CONFIDENT_CLEAR(
        id = "confident",
        title = "Confident",
        subtitle = "Crisp & expressive",
        pitchMultiplier = 0.90f,
        rateMultiplier = 1.05f,
    ),
    FUTURISTIC_CALM(
        id = "calm",
        title = "Astra",
        subtitle = "Smooth futuristic AI",
        pitchMultiplier = 0.85f,
        rateMultiplier = 0.95f,
    ),
    ENERGETIC(
        id = "bright",
        title = "Bright",
        subtitle = "Upbeat companion",
        pitchMultiplier = 1.04f,
        rateMultiplier = 1.08f,
    ),
}

enum class ActiveSheet {
    NONE,
    TRANSCRIPT,
    VOICE_STUDIO,
    SETTINGS,
}

data class VoiceSettings(
    val language: SupportedLanguage = SupportedLanguage.ENGLISH,
    val voicePreset: VoicePreset = VoicePreset.WARM_FRIENDLY,
    val deviceVoiceName: String = "",
    val speechSpeed: Float = 1.0f,
    val speechPitch: Float = 0.96f,
    val volume: Float = 0.92f,
    val isMuted: Boolean = false,
    val autoListenAfterReply: Boolean = false,
    val reducedMotion: Boolean = false,
    val particlesEnabled: Boolean = true,
)

data class AvailableVoiceOption(
    val name: String,
    val label: String,
    val localeTag: String,
    val isNetworkRequired: Boolean,
)

data class ChatMessage(
    val id: Long = 0L,
    val role: MessageRole,
    val text: String,
    val emotion: AlexEmotion = AlexEmotion.IDLE,
    val languageCode: String = SupportedLanguage.ENGLISH.localeTag,
    val timestamp: Long = System.currentTimeMillis(),
    val isSampleResponse: Boolean = false,
)

enum class MessageRole {
    USER,
    ALEX,
}

data class AiReplyResult(
    val reply: String,
    val emotion: AlexEmotion,
    val languageCode: String,
    val isPlaceholder: Boolean,
)
