package com.example

import com.example.data.ai.LocalPlaceholderAiRepository
import com.example.model.AlexEmotion
import com.example.model.SupportedLanguage
import com.example.model.VisemeShape
import com.example.voice.VisemeMapper
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AlexUnitTests {

    @Test
    fun visemeMapper_mapsEnglishVowelsAndBilabials() {
        assertEquals(VisemeShape.WIDE, VisemeMapper.visemeForCharacter('a'))
        assertEquals(VisemeShape.ROUND, VisemeMapper.visemeForCharacter('o'))
        assertEquals(VisemeShape.NARROW, VisemeMapper.visemeForCharacter('i'))
        assertEquals(VisemeShape.MID, VisemeMapper.visemeForCharacter('e'))
        assertEquals(VisemeShape.CLOSED, VisemeMapper.visemeForCharacter('m'))
        assertEquals(VisemeShape.CLOSED, VisemeMapper.visemeForCharacter('b'))
        assertEquals(VisemeShape.CLOSED, VisemeMapper.visemeForCharacter('p'))
    }

    @Test
    fun visemeMapper_mapsHindiAndGujaratiCharacters() {
        assertEquals(VisemeShape.WIDE, VisemeMapper.visemeForCharacter('आ'))
        assertEquals(VisemeShape.ROUND, VisemeMapper.visemeForCharacter('ओ'))
        assertEquals(VisemeShape.CLOSED, VisemeMapper.visemeForCharacter('म'))
        assertEquals(VisemeShape.WIDE, VisemeMapper.visemeForCharacter('આ'))
        assertEquals(VisemeShape.ROUND, VisemeMapper.visemeForCharacter('ઓ'))
        assertEquals(VisemeShape.CLOSED, VisemeMapper.visemeForCharacter('મ'))
    }

    @Test
    fun visemeMapper_energyMatchesShapeOpenness() {
        assertTrue(
            VisemeMapper.energyForViseme(VisemeShape.WIDE) >
                VisemeMapper.energyForViseme(VisemeShape.MID),
        )
        assertTrue(
            VisemeMapper.energyForViseme(VisemeShape.MID) >
                VisemeMapper.energyForViseme(VisemeShape.CLOSED),
        )
    }

    @Test
    fun placeholderRepo_detectsEmotionAndMarksSample() = runTest {
        val repo = LocalPlaceholderAiRepository()
        assertFalse(repo.isLiveAiConnected)

        val greeting = repo.generateReply("Hello!", SupportedLanguage.ENGLISH, emptyList())
        assertEquals(AlexEmotion.HAPPY, greeting.emotion)
        assertTrue(greeting.isPlaceholder)

        val sadReply = repo.generateReply("I feel really tired and sad", SupportedLanguage.ENGLISH, emptyList())
        assertEquals(AlexEmotion.SAD, sadReply.emotion)

        val hindiReply = repo.generateReply("नमस्ते दोस्त", SupportedLanguage.ENGLISH, emptyList())
        assertEquals("hi-IN", hindiReply.languageCode)

        val gujaratiReply = repo.generateReply("નમસ્તે એલેક્સ", SupportedLanguage.ENGLISH, emptyList())
        assertEquals("gu-IN", gujaratiReply.languageCode)
    }
}
