package com.group6.flashlearn.data

import java.util.Random

/**
 * Demo content so the prototype has something to show on first launch.
 * In the final version this is replaced by a Room database.
 */
object SampleData {

    val decks = listOf(
        Deck(1, "Android Basics", "CS 526 – Mobile Application Programming", 0xFF3B47D6),
        Deck(2, "Data Structures", "Core structures and complexity", 0xFF1F8A5B),
        Deck(3, "Cell Biology", "Organelles and their functions", 0xFFC2412D),
        Deck(4, "Cybersecurity Terms", "Key security concepts", 0xFF8A5A00),
    )

    private val content = mapOf(
        1L to listOf(
            "Which component represents a single screen with a user interface?" to "Activity",
            "Which file declares an app's components and permissions?" to "AndroidManifest.xml",
            "Which lifecycle callback runs first when an Activity is created?" to "onCreate()",
            "Which Jetpack library is an abstraction layer over SQLite?" to "Room",
            "What object is used to start another Activity?" to "Intent",
            "What does APK stand for?" to "Android Package Kit",
        ),
        2L to listOf(
            "Which data structure is First-In-First-Out?" to "Queue",
            "Which data structure is Last-In-First-Out?" to "Stack",
            "Average lookup time in a hash table?" to "O(1)",
            "Binary search requires the array to be…?" to "Sorted",
            "Which graph traversal uses a queue?" to "BFS",
            "Which graph traversal uses a stack or recursion?" to "DFS",
        ),
        3L to listOf(
            "Which organelle produces most of the cell's ATP?" to "Mitochondria",
            "Site of protein synthesis?" to "Ribosome",
            "Controls what enters and leaves the cell?" to "Cell membrane",
            "Where is DNA stored in a eukaryotic cell?" to "Nucleus",
            "Organelle where photosynthesis happens?" to "Chloroplast",
        ),
        4L to listOf(
            "What does the CIA triad stand for?" to "Confidentiality, Integrity, Availability",
            "Attack that tricks users with fake emails or sites?" to "Phishing",
            "Which is one-way: hashing or encryption?" to "Hashing",
            "Default port number for HTTPS?" to "443",
            "Malware that encrypts files and demands payment?" to "Ransomware",
        ),
    )

    fun cards(today: Int): List<Card> {
        var id = 100L
        val rnd = Random(7)
        return content.flatMap { (deckId, pairs) ->
            pairs.mapIndexed { i, (front, back) ->
                if (i < 3) {
                    Card(id++, deckId, front, back, dueDay = today)        // due now
                } else {
                    val interval = 3 + rnd.nextInt(12)
                    Card(id++, deckId, front, back, interval = interval, reps = 3,
                        dueDay = today + 1 + rnd.nextInt(interval))
                }
            }
        }
    }

    /** Fake study history for the charts (last 10 weeks). */
    fun history(today: Int): Map<Int, DayLog> {
        val rnd = Random(42)
        val map = HashMap<Int, DayLog>()
        for (daysAgo in 1..84) {
            val active = daysAgo <= 9 || rnd.nextFloat() > 0.3f
            if (!active) continue
            val reviewed = 5 + rnd.nextInt(36)
            val accuracy = 0.6f + rnd.nextFloat() * 0.35f
            map[today - daysAgo] = DayLog(reviewed, (reviewed * accuracy).toInt())
        }
        return map
    }
}
