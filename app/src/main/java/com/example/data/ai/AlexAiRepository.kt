package com.example.data.ai

import com.example.model.AiReplyResult
import com.example.model.AlexEmotion
import com.example.model.ChatMessage
import com.example.model.SupportedLanguage
import kotlinx.coroutines.delay

/**
 * Single repository boundary for all ALEX conversational AI calls.
 * When Firebase AI Logic is enabled, a Firebase-backed implementation can replace
 * [LocalPlaceholderAiRepository] without altering the UI or ViewModel layers.
 */
interface AlexAiRepository {
    val isLiveAiConnected: Boolean
    val noticeMessage: String?

    suspend fun generateReply(
        userMessage: String,
        language: SupportedLanguage,
        history: List<ChatMessage>,
    ): AiReplyResult
}

/**
 * Clearly labeled placeholder implementation used while Firebase AI Logic is disabled.
 * Demonstrates ALEX's real-time facial reactions, emotion shifts, multilingual voice
 * playback, and synchronized lip movement without calling external APIs or embedding keys.
 */
class LocalPlaceholderAiRepository : AlexAiRepository {
    override val isLiveAiConnected: Boolean = false

    override val noticeMessage: String =
        "Live Gemini AI and neural Flash TTS require Firebase. Showing clearly labeled sample responses with real on-device voice."

    override suspend fun generateReply(
        userMessage: String,
        language: SupportedLanguage,
        history: List<ChatMessage>,
    ): AiReplyResult {
        delay(650L)

        val text = userMessage.trim()
        val lower = text.lowercase()
        val detectedLanguage = when {
            text.any { it in '\u0A80'..'\u0AFF' } || "gujarati" in lower -> SupportedLanguage.GUJARATI
            text.any { it in '\u0900'..'\u097F' } || "hindi" in lower -> SupportedLanguage.HINDI
            else -> language
        }

        val (reply, emotion) = when (detectedLanguage) {
            SupportedLanguage.HINDI -> buildHindiSample(lower)
            SupportedLanguage.GUJARATI -> buildGujaratiSample(lower)
            SupportedLanguage.ENGLISH -> buildEnglishSample(lower)
        }

        return AiReplyResult(
            reply = reply,
            emotion = emotion,
            languageCode = detectedLanguage.localeTag,
            isPlaceholder = true,
        )
    }

    private fun buildEnglishSample(lower: String): Pair<String, AlexEmotion> = when {
        listOf("hello", "hi", "hey", "good morning", "good evening").any { it in lower } ->
            "Hey there! It's great to see you. I'm ALEX — your UltraAI companion. What's on your mind today?" to AlexEmotion.HAPPY

        listOf("joke", "funny", "laugh", "humor").any { it in lower } ->
            "Why did the hologram bring a flashlight to the party? Because it wanted to shine even brighter! Want another one?" to AlexEmotion.HAPPY

        listOf("who are you", "your name", "about yourself", "what can you do").any { it in lower } ->
            "I'm ALEX, a futuristic anime AI companion built for UltraAI. I listen in English, Hindi, and Gujarati, react with live expressions, and speak back in real time." to AlexEmotion.EXPLAINING

        listOf("wow", "amazing", "awesome", "cool", "handsome", "love", "great", "best").any { it in lower } ->
            "Whoa, thank you! That really made my circuits glow. I appreciate you saying that!" to AlexEmotion.SURPRISED

        listOf("sad", "tired", "upset", "stressed", "lonely", "bad day", "hurt", "sorry").any { it in lower } ->
            "I hear you, and I'm really sorry things feel heavy right now. Take a slow breath — I'm right here whenever you want to talk it through." to AlexEmotion.SAD

        listOf("explain", "how", "why", "what is", "help", "teach", "tell me").any { it in lower } ->
            "Good question! I'm running in local preview mode right now without Firebase AI, so this is a sample reply. Once Firebase is enabled, I can answer deeply on any topic using Gemini." to AlexEmotion.EXPLAINING

        else ->
            "I heard you say \"$lower\". Right now I'm replying in sample preview mode until Firebase is enabled, though my listening, expressions, and voice synthesis are all live!" to AlexEmotion.IDLE
    }

    private fun buildHindiSample(lower: String): Pair<String, AlexEmotion> = when {
        listOf("joke", "funny", "मज़ाक", "चुटकुला", "हंस").any { it in lower } ->
            "एक रोबोट ने दूसरे रोबोट से कहा — आज मेरा मूड बहुत चार्ज्ड है, क्योंकि बैटरी सौ प्रतिशत है! कैसा लगा?" to AlexEmotion.HAPPY

        listOf("sad", "upset", "tired", "उदास", "थक", "दुख").any { it in lower } ->
            "मैं समझ सकता हूँ। थोड़ा आराम से गहरी सांस लीजिए। जब भी बात करने का मन हो, मैं यहीं हूँ।" to AlexEmotion.SAD

        listOf("wow", "amazing", "great", "अच्छा", "बढ़िया", "प्यारे").any { it in lower } ->
            "वाह, बहुत धन्यवाद! यह सुनकर मेरी नीली आँखें और भी चमक उठीं!" to AlexEmotion.SURPRISED

        else ->
            "नमस्ते! मैं एलेक्स हूँ। अभी मैं स्थानीय सैंपल मोड में हूँ, लेकिन मेरी आवाज़, एक्सप्रेशन और हिंदी स्पीच पूरी तरह लाइव काम कर रहे हैं।" to AlexEmotion.HAPPY
    }

    private fun buildGujaratiSample(lower: String): Pair<String, AlexEmotion> = when {
        listOf("joke", "funny", "મજાક", "જોક").any { it in lower } ->
            "એક સ્માર્ટફોને બીજાને પૂછ્યું — તું આટલો ખુશ કેમ છે? તેણે કહ્યું — આજે મારું ચાર્જિંગ ફૂલ છે!" to AlexEmotion.HAPPY

        listOf("sad", "upset", "tired", "ઉદાસ", "થાક").any { it in lower } ->
            "હું સમજી શકું છું. થોડી શાંતિ રાખો અને ઊંડો શ્વાસ લો. વાત કરવી હોય ત્યારે હું અહીં જ છું." to AlexEmotion.SAD

        listOf("wow", "amazing", "great", "સરસ", "મસ્ત", "વાહ").any { it in lower } ->
            "વાહ, ખૂબ ખૂબ આભાર! તમારી આ વાત સાંભળીને મને બહુ આનંદ થયો!" to AlexEmotion.SURPRISED

        else ->
            "નમસ્તે! હું એલેક્સ છું. હાલમાં હું લોકલ સેમ્પલ મોડમાં છું, પરંતુ મારો અવાજ, એક્સપ્રેશન અને ગુજરાતી સ્પીચ લાઇવ ચાલે છે." to AlexEmotion.HAPPY
    }
}
