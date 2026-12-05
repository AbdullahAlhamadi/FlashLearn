package com.group6.flashlearn

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.group6.flashlearn.data.Achievement
import com.group6.flashlearn.data.Card
import com.group6.flashlearn.data.DayClock
import com.group6.flashlearn.data.DayLog
import com.group6.flashlearn.data.Deck
import com.group6.flashlearn.data.DeckText
import com.group6.flashlearn.data.FlashRepository
import com.group6.flashlearn.data.Rating
import com.group6.flashlearn.data.SampleData
import com.group6.flashlearn.data.Scheduler
import com.group6.flashlearn.data.ThemeMode
import com.group6.flashlearn.data.db.UserStateEntity
import com.group6.flashlearn.notifications.ReminderScheduler
import com.group6.flashlearn.settings.AppPrefs
import com.group6.flashlearn.settings.QuizTimerMode
import kotlinx.coroutines.launch

/**
 * Holds all app state for the UI (as observable Compose state) and persists
 * every change to Room through [FlashRepository], so decks, cards, study
 * history and settings survive app restarts.
 */
class FlashViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = FlashRepository(application)

    val today: Int = DayClock.epochDay()

    /** False until Room has been read; the UI isn't shown before then, so nothing can overwrite saved state. */
    var isLoaded by mutableStateOf(false)
        private set

    val decks = mutableStateListOf<Deck>()
    val cards = mutableStateListOf<Card>()
    val logs = mutableStateMapOf<Int, DayLog>()
    val bestScores = mutableStateMapOf<Long, Int>()   // deckId -> best quiz %

    var xp by mutableIntStateOf(0)
        private set
    var quizzesTaken by mutableIntStateOf(0)
        private set

    private val reminderOnState = mutableStateOf(true)
    var reminderOn: Boolean
        get() = reminderOnState.value
        set(value) {
            reminderOnState.value = value
            persistUserState()
            applyReminderSchedule()
        }

    private val themeModeState = mutableStateOf(ThemeMode.SYSTEM)
    var themeMode: ThemeMode
        get() = themeModeState.value
        set(value) {
            themeModeState.value = value
            persistUserState()
        }

    // Small preferences (not study data) live in SharedPreferences, see AppPrefs.
    private val prefs = AppPrefs(application)

    private val dailyGoalState = mutableIntStateOf(prefs.dailyGoal)
    var dailyGoal: Int
        get() = dailyGoalState.intValue
        set(value) {
            dailyGoalState.intValue = value
            prefs.dailyGoal = value
        }

    private val timedQuizzesState = mutableStateOf(prefs.timedQuizzes)
    var timedQuizzes: Boolean
        get() = timedQuizzesState.value
        set(value) {
            timedQuizzesState.value = value
            prefs.timedQuizzes = value
        }

    private val quizSecondsState = mutableIntStateOf(prefs.quizSeconds)
    /** Seconds per question; in whole-quiz mode the total is this times the number of questions. */
    var quizSeconds: Int
        get() = quizSecondsState.intValue
        set(value) {
            quizSecondsState.intValue = value
            prefs.quizSeconds = value
        }

    private val quizTimerModeState = mutableStateOf(prefs.quizTimerMode)
    var quizTimerMode: QuizTimerMode
        get() = quizTimerModeState.value
        set(value) {
            quizTimerModeState.value = value
            prefs.quizTimerMode = value
        }

    var reminderHour by mutableIntStateOf(prefs.reminderHour)
        private set
    var reminderMinute by mutableIntStateOf(prefs.reminderMinute)
        private set

    fun setReminderTime(hour: Int, minute: Int) {
        reminderHour = hour
        reminderMinute = minute
        prefs.reminderHour = hour
        prefs.reminderMinute = minute
        if (reminderOnState.value) {
            ReminderScheduler.schedule(getApplication(), hour, minute, replace = true)
        }
    }

    private var nextId = 1000L
    private val palette = listOf(0xFF3B47D6, 0xFF1F8A5B, 0xFFC2412D, 0xFF8A5A00, 0xFF7B3FC4, 0xFF0F7C8C)

    init {
        viewModelScope.launch { loadFromDb() }
    }

    private suspend fun loadFromDb() {
        val existingDecks = repo.loadDecks()
        if (existingDecks.isEmpty()) {
            // First run: seed with sample data and persist it.
            val seedDecks = SampleData.decks
            val seedCards = SampleData.cards(today)
            val seedLogs = SampleData.history(today)
            xp = 540
            nextId = maxOf(nextId, maxId(seedDecks, seedCards) + 1)
            repo.seed(seedDecks, seedCards, seedLogs, currentUserState())
            decks.addAll(seedDecks)
            cards.addAll(seedCards)
            logs.putAll(seedLogs)
        } else {
            val existingCards = repo.loadCards()
            decks.addAll(existingDecks)
            cards.addAll(existingCards)
            logs.putAll(repo.loadLogs())
            bestScores.putAll(repo.loadBestScores())
            val state = repo.loadUserState()
            if (state != null) {
                xp = state.xp
                quizzesTaken = state.quizzesTaken
                reminderOnState.value = state.reminderOn
                themeModeState.value = ThemeMode.entries.firstOrNull { it.name == state.themeMode } ?: ThemeMode.SYSTEM
            }
            // Never hand out an id that's already in use, even if the saved counter is missing or stale.
            nextId = maxOf(state?.nextId ?: 0L, maxId(existingDecks, existingCards) + 1)
        }
        applyReminderSchedule()
        isLoaded = true
    }

    private fun maxId(decks: List<Deck>, cards: List<Card>): Long =
        maxOf(decks.maxOfOrNull { it.id } ?: 0L, cards.maxOfOrNull { it.id } ?: 0L)

    private fun currentUserState() = UserStateEntity(
        xp = xp,
        quizzesTaken = quizzesTaken,
        reminderOn = reminderOnState.value,
        themeMode = themeModeState.value.name,
        nextId = nextId,
    )

    /** Keeps the WorkManager schedule in sync with [reminderOn] (idempotent across app launches). */
    private fun applyReminderSchedule() {
        val context = getApplication<Application>()
        if (reminderOnState.value) ReminderScheduler.schedule(context, reminderHour, reminderMinute)
        else ReminderScheduler.cancel(context)
    }

    private fun persistUserState() {
        val state = currentUserState()
        viewModelScope.launch { repo.saveUserState(state) }
    }

    // ---------- Decks & cards ----------

    fun deck(id: Long): Deck? = decks.firstOrNull { it.id == id }
    fun cardsOf(deckId: Long): List<Card> = cards.filter { it.deckId == deckId }
    fun dueCards(deckId: Long? = null): List<Card> =
        cards.filter { (deckId == null || it.deckId == deckId) && it.dueDay <= today }

    fun addDeck(name: String, description: String): Long {
        val id = nextId++
        val deck = Deck(id, name.trim(), description.trim(), palette[decks.size % palette.size])
        decks.add(deck)
        viewModelScope.launch { repo.saveDeck(deck) }
        persistUserState()
        return id
    }

    fun deleteDeck(id: Long) {
        cards.removeAll { it.deckId == id }
        decks.removeAll { it.id == id }
        bestScores.remove(id)
        viewModelScope.launch { repo.deleteDeck(id) }
    }

    fun updateDeck(id: Long, name: String, description: String) {
        val i = decks.indexOfFirst { it.id == id }
        if (i >= 0) {
            val updated = decks[i].copy(name = name.trim(), description = description.trim())
            decks[i] = updated
            viewModelScope.launch { repo.saveDeck(updated) }
        }
    }

    /** Creates a deck from [DeckText] (pasted or scanned). Returns its id, or null if the text isn't a FlashLearn deck. */
    fun importDeck(text: String): Long? {
        val parsed = DeckText.parse(text) ?: return null
        val id = addDeck(parsed.name, "Imported deck")
        parsed.cards.forEach { (front, back) -> addCard(id, front, back) }
        return id
    }

    fun addCard(deckId: Long, front: String, back: String) {
        val card = Card(nextId++, deckId, front.trim(), back.trim(), dueDay = today)
        cards.add(card)
        viewModelScope.launch { repo.saveCard(card) }
        persistUserState()
    }

    fun updateCard(card: Card, front: String, back: String) {
        val i = cards.indexOfFirst { it.id == card.id }
        if (i >= 0) {
            val updated = cards[i].copy(front = front.trim(), back = back.trim())
            cards[i] = updated
            viewModelScope.launch { repo.saveCard(updated) }
        }
    }

    fun deleteCard(id: Long) {
        cards.removeAll { it.id == id }
        viewModelScope.launch { repo.deleteCard(id) }
    }

    /** Puts deleted cards back exactly as they were, review schedule included (used by Undo). */
    fun restoreCards(restored: List<Card>) {
        val existing = cards.map { it.id }.toSet()
        val missing = restored.filter { it.id !in existing && deck(it.deckId) != null }
        cards.addAll(missing)
        missing.forEach { card -> viewModelScope.launch { repo.saveCard(card) } }
    }

    /** The next day after today on which any card (in [deckId], or any deck) becomes due, or null. */
    fun nextDueDay(deckId: Long? = null): Int? =
        cards.filter { (deckId == null || it.deckId == deckId) && it.dueDay > today }.minOfOrNull { it.dueDay }

    fun search(query: String): Pair<List<Deck>, List<Card>> {
        val q = query.trim()
        val d = decks.filter { it.name.contains(q, true) || it.description.contains(q, true) }
        val c = cards.filter { it.front.contains(q, true) || it.back.contains(q, true) }
        return d to c
    }

    /** Plain-text export that can be shared with classmates. */
    fun exportText(deckId: Long): String {
        val deck = deck(deckId) ?: return ""
        return DeckText.format(deck, cardsOf(deckId))
    }

    // ---------- Studying ----------

    /** Applies spaced repetition and returns the updated card. */
    fun rate(card: Card, rating: Rating): Card {
        val updated = Scheduler.review(card, rating, today)
        val i = cards.indexOfFirst { it.id == card.id }
        if (i >= 0) cards[i] = updated
        viewModelScope.launch { repo.saveCard(updated) }
        val ok = rating != Rating.AGAIN
        log(1, if (ok) 1 else 0)
        xp += if (ok) 10 else 2
        persistUserState()
        return updated
    }

    fun recordQuiz(deckId: Long, correct: Int, total: Int) {
        quizzesTaken++
        xp += correct * 5
        log(total, correct)
        val pct = if (total == 0) 0 else correct * 100 / total
        if (pct > (bestScores[deckId] ?: -1)) {
            bestScores[deckId] = pct
            viewModelScope.launch { repo.saveBestScore(deckId, pct) }
        }
        persistUserState()
    }

    private fun log(reviewed: Int, correct: Int) {
        val old = logs[today] ?: DayLog(0, 0)
        val updated = DayLog(old.reviewed + reviewed, old.correct + correct)
        logs[today] = updated
        viewModelScope.launch { repo.saveLog(today, updated) }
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
        val best = bestScores.values.maxOrNull() ?: 0
        return listOf(
            Achievement("First Steps", "Review your first card", total > 0, "${minOf(total, 1)} / 1 cards"),
            Achievement("On Fire", "Reach a 7-day streak", streak >= 7, "${minOf(streak, 7)} / 7 days"),
            Achievement("Unstoppable", "Reach a 30-day streak", streak >= 30, "${minOf(streak, 30)} / 30 days"),
            Achievement("Goal Getter", "Hit today's daily goal", reviewedToday() >= dailyGoal,
                "${minOf(reviewedToday(), dailyGoal)} / $dailyGoal cards"),
            Achievement("Quiz Whiz", "Score 100% on a quiz", best == 100, "Best $best%"),
            Achievement("Deck Builder", "Own 5 or more decks", decks.size >= 5, "${minOf(decks.size, 5)} / 5 decks"),
            Achievement("Centurion", "Review 1,000 cards", total >= 1000, "${minOf(total, 1000)} / 1,000 cards"),
            Achievement("Scholar", "Reach level 5", level >= 5, "Level ${minOf(level, 5)} / 5"),
        )
    }

    companion object {
        const val XP_PER_LEVEL = 250
    }
}
