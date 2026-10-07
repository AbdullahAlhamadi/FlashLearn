package com.group6.flashlearn

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.group6.flashlearn.data.Achievement
import com.group6.flashlearn.data.Card
import com.group6.flashlearn.data.DayLog
import com.group6.flashlearn.data.Deck
import com.group6.flashlearn.data.Rating
import com.group6.flashlearn.data.SampleData
import com.group6.flashlearn.data.Scheduler
import com.group6.flashlearn.data.ThemeMode

/**
 * Holds all app state for the prototype (in memory).
 * Next step: move decks/cards/logs into a Room database so they persist.
 */
class FlashViewModel : ViewModel() {

    val today: Int = (System.currentTimeMillis() / 86_400_000L).toInt()

    val decks = mutableStateListOf<Deck>()
    val cards = mutableStateListOf<Card>()
    val logs = mutableStateMapOf<Int, DayLog>()
    val bestScores = mutableStateMapOf<Long, Int>()   // deckId -> best quiz %

    var xp by mutableIntStateOf(540)
        private set
    var quizzesTaken by mutableIntStateOf(0)
        private set
    var reminderOn by mutableStateOf(true)
    var themeMode by mutableStateOf(ThemeMode.SYSTEM)

    val dailyGoal = 20
    private var nextId = 1000L
    private val palette = listOf(0xFF3B47D6, 0xFF1F8A5B, 0xFFC2412D, 0xFF8A5A00, 0xFF7B3FC4, 0xFF0F7C8C)

    init {
        decks.addAll(SampleData.decks)
        cards.addAll(SampleData.cards(today))
        logs.putAll(SampleData.history(today))
    }

    // ---------- Decks & cards ----------

    fun deck(id: Long): Deck? = decks.firstOrNull { it.id == id }
    fun cardsOf(deckId: Long): List<Card> = cards.filter { it.deckId == deckId }
    fun dueCards(deckId: Long? = null): List<Card> =
        cards.filter { (deckId == null || it.deckId == deckId) && it.dueDay <= today }

    fun addDeck(name: String, description: String): Long {
        val id = nextId++
        decks.add(Deck(id, name.trim(), description.trim(), palette[decks.size % palette.size]))
        return id
    }

    fun deleteDeck(id: Long) {
        cards.removeAll { it.deckId == id }
        decks.removeAll { it.id == id }
    }

    fun addCard(deckId: Long, front: String, back: String) {
        cards.add(Card(nextId++, deckId, front.trim(), back.trim(), dueDay = today))
    }

    fun updateCard(card: Card, front: String, back: String) {
        val i = cards.indexOfFirst { it.id == card.id }
        if (i >= 0) cards[i] = cards[i].copy(front = front.trim(), back = back.trim())
    }

    fun deleteCard(id: Long) {
        cards.removeAll { it.id == id }
    }

    fun search(query: String): Pair<List<Deck>, List<Card>> {
        val q = query.trim()
        val d = decks.filter { it.name.contains(q, true) || it.description.contains(q, true) }
        val c = cards.filter { it.front.contains(q, true) || it.back.contains(q, true) }
        return d to c
    }

    /** Plain-text export that can be shared with classmates. */
    fun exportText(deckId: Long): String {
        val deck = deck(deckId) ?: return ""
        return buildString {
            appendLine("FLASHLEARN DECK")
            appendLine(deck.name)
            cardsOf(deckId).forEach { appendLine("${it.front}\t${it.back}") }
        }
    }

    // ---------- Studying ----------

    /** Applies spaced repetition and returns the updated card. */
    fun rate(card: Card, rating: Rating): Card {
        val updated = Scheduler.review(card, rating, today)
        val i = cards.indexOfFirst { it.id == card.id }
        if (i >= 0) cards[i] = updated
        val ok = rating != Rating.AGAIN
        log(1, if (ok) 1 else 0)
        xp += if (ok) 10 else 2
        return updated
    }

    fun recordQuiz(deckId: Long, correct: Int, total: Int) {
        quizzesTaken++
        xp += correct * 5
        log(total, correct)
        val pct = if (total == 0) 0 else correct * 100 / total
        if (pct > (bestScores[deckId] ?: -1)) bestScores[deckId] = pct
    }

    private fun log(reviewed: Int, correct: Int) {
        val old = logs[today] ?: DayLog(0, 0)
        logs[today] = DayLog(old.reviewed + reviewed, old.correct + correct)
    }

    // ---------- Progress & gamification ----------

    val level: Int get() = xp / XP_PER_LEVEL + 1
    val xpIntoLevel: Int get() = xp % XP_PER_LEVEL

    fun reviewedToday(): Int = logs[today]?.reviewed ?: 0
    fun totalReviewed(): Int = logs.values.sumOf { it.reviewed }

    fun streak(): Int {
        var day = if (reviewedToday() > 0) today else today - 1
        var count = 0
        while ((logs[day]?.reviewed ?: 0) > 0) {
            count++
            day--
        }
        return count
    }

    /** Accuracy per day, oldest first. -1 means no study that day. */
    fun accuracyLast(days: Int): List<Float> = (days - 1 downTo 0).map { ago ->
        val l = logs[today - ago]
        if (l == null || l.reviewed == 0) -1f else l.correct.toFloat() / l.reviewed
    }

    /** Share of cards in a deck with an interval of a week or more. */
    fun mastery(deckId: Long): Float {
        val c = cardsOf(deckId)
        return if (c.isEmpty()) 0f else c.count { it.interval >= 7 }.toFloat() / c.size
    }

    fun achievements(): List<Achievement> {
        val streak = streak()
        val total = totalReviewed()
        return listOf(
            Achievement("First Steps", "Review your first card", total > 0),
            Achievement("On Fire", "Reach a 7-day streak", streak >= 7),
            Achievement("Unstoppable", "Reach a 30-day streak", streak >= 30),
            Achievement("Goal Getter", "Hit today's daily goal", reviewedToday() >= dailyGoal),
            Achievement("Quiz Whiz", "Score 100% on a quiz", bestScores.values.any { it == 100 }),
            Achievement("Deck Builder", "Own 5 or more decks", decks.size >= 5),
            Achievement("Centurion", "Review 1,000 cards", total >= 1000),
            Achievement("Scholar", "Reach level 5", level >= 5),
        )
    }

    companion object {
        const val XP_PER_LEVEL = 250
    }
}
