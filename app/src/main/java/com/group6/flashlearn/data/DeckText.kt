package com.group6.flashlearn.data

/**
 * The plain-text format used to share decks (as text or inside a QR code):
 * a header line, the deck name, then one "front<TAB>back" line per card.
 */
object DeckText {
    const val HEADER = "FLASHLEARN DECK"

    data class Parsed(val name: String, val cards: List<Pair<String, String>>)

    fun format(deck: Deck, cards: List<Card>): String = buildString {
        appendLine(HEADER)
        appendLine(oneLine(deck.name))
        cards.forEach { appendLine("${oneLine(it.front)}\t${oneLine(it.back)}") }
    }

    /** Returns null unless [text] starts with [HEADER] followed by a deck name. */
    fun parse(text: String): Parsed? {
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.size < 2 || lines[0] != HEADER) return null
        val cards = lines.drop(2).mapNotNull { line ->
            val parts = line.split('\t')
            val front = parts.getOrNull(0)?.trim().orEmpty()
            val back = parts.getOrNull(1)?.trim().orEmpty()
            if (front.isEmpty() || back.isEmpty()) null else front to back
        }
        return Parsed(lines[1], cards)
    }

    // Tabs and newlines are the format's separators, so they can't appear inside a field.
    private fun oneLine(s: String) = s.replace(Regex("[\\t\\r\\n]+"), " ").trim()
}
