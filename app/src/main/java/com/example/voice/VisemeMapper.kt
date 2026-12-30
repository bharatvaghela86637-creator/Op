package com.example.voice

import com.example.model.VisemeShape

/**
 * Maps spoken characters (Latin, Devanagari/Hindi, and Gujarati) to visual mouth visemes
 * so ALEX's lip animation tracks actual words and vowel openness during speech playback.
 */
object VisemeMapper {

    fun visemeForCharacter(ch: Char): VisemeShape {
        val lower = ch.lowercaseChar()
        return when {
            lower in setOf(' ', '\n', '\t', '.', ',', '!', '?', ';', ':', '-', '—', '।') ->
                VisemeShape.CLOSED

            // Bilabial / closed consonants (English, Hindi, Gujarati)
            lower in setOf('m', 'b', 'p', 'म', 'ब', 'प', 'भ', 'फ', 'મ', 'બ', 'પ', 'ભ', 'ફ') ->
                VisemeShape.CLOSED

            // Open vowels (wide mouth)
            lower in setOf('a', 'आ', 'अ', 'ा', 'આ', 'અ', 'ા') ->
                VisemeShape.WIDE

            // Rounded vowels / lip-rounding consonants
            lower in setOf('o', 'u', 'w', 'q', 'ओ', 'ऊ', 'उ', 'ौ', 'ो', 'ु', 'ू', 'ઓ', 'ઊ', 'ઉ', 'ૌ', 'ો', 'ુ', 'ૂ') ->
                VisemeShape.ROUND

            // Narrow / smile vowels
            lower in setOf('i', 'y', 'ई', 'इ', 'ी', 'ि', 'ઈ', 'ઇ', 'ી', 'િ') ->
                VisemeShape.NARROW

            // Mid vowels
            lower in setOf('e', 'ए', 'ऐ', 'े', 'ै', 'એ', 'ઐ', 'ે', 'ૈ') ->
                VisemeShape.MID

            else -> VisemeShape.MID
        }
    }

    fun energyForViseme(shape: VisemeShape): Float = when (shape) {
        VisemeShape.CLOSED -> 0.08f
        VisemeShape.NARROW -> 0.42f
        VisemeShape.MID -> 0.68f
        VisemeShape.ROUND -> 0.78f
        VisemeShape.WIDE -> 0.96f
    }

    fun buildVisemeFramesForWord(word: String): List<VisemeShape> {
        if (word.isBlank()) return listOf(VisemeShape.CLOSED)
        val frames = mutableListOf<VisemeShape>()
        word.forEach { ch ->
            val shape = visemeForCharacter(ch)
            if (frames.isEmpty() || frames.last() != shape) {
                frames.add(shape)
            }
        }
        return frames.ifEmpty { listOf(VisemeShape.CLOSED) }
    }
}
