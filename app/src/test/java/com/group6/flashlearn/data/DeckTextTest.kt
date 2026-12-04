package com.group6.flashlearn.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeckTextTest {

    private val deck = Deck(1, "Biology", "", 0)

    @Test
    fun formatThenParse_roundTrips() {
        val cards = listOf(Card(10, 1, "Cell powerhouse?", "Mitochondria"), Card(11, 1, "DNA lives in?", "Nucleus"))

        val parsed = DeckText.parse(DeckText.format(deck, cards))!!

        assertEquals("Biology", parsed.name)
        assertEquals(listOf("Cell powerhouse?" to "Mitochondria", "DNA lives in?" to "Nucleus"), parsed.cards)
    }

    @Test
    fun multiLineCards_stayOneCardEach() {
        val cards = listOf(Card(10, 1, "Line one\nline two", "Answer\twith tab"))

        val parsed = DeckText.parse(DeckText.format(deck, cards))!!

        assertEquals(listOf("Line one line two" to "Answer with tab"), parsed.cards)
    }

    @Test
    fun arabicText_roundTrips() {
        val cards = listOf(Card(10, 1, "ما هي عاصمة السعودية؟", "الرياض"))

        val parsed = DeckText.parse(DeckText.format(Deck(1, "جغرافيا", "", 0), cards))!!

        assertEquals("جغرافيا", parsed.name)
        assertEquals("الرياض", parsed.cards.single().second)
    }

    @Test
    fun textWithoutHeader_isRejected() {
        assertNull(DeckText.parse("https://example.com"))
        assertNull(DeckText.parse("Biology\nQ\tA"))
        assertNull(DeckText.parse(DeckText.HEADER))
        assertNull(DeckText.parse(""))
    }

    @Test
    fun malformedCardLines_areSkipped() {
        val parsed = DeckText.parse("${DeckText.HEADER}\nDeck\nno tab here\n\tmissing front\nQ\tA\n")!!

        assertEquals(listOf("Q" to "A"), parsed.cards)
    }

    @Test
    fun emptyDeck_parsesWithNoCards() {
        val parsed = DeckText.parse(DeckText.format(deck, emptyList()))!!

        assertEquals("Biology", parsed.name)
        assertEquals(0, parsed.cards.size)
    }
}
