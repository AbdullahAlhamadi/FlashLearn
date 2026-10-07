# FlashLearn (CS 526, Group 6): Prototype

An offline flashcard and quiz app for Android, written in Kotlin with Jetpack Compose.

## Open and run
1. Unzip, then in Android Studio choose **File → Open** and pick the `FlashLearn` folder.
2. Let Gradle sync. The first sync downloads Gradle 8.7 and the libraries.
   - If Studio asks for a Gradle JDK, choose **JDK 17** (the bundled JBR is fine).
3. Choose an emulator (API 24+) or a phone, then press **Run ▶**.

## What works in this prototype
| Feature (from proposal) | Where |
|---|---|
| Create/edit/delete decks and cards | `HomeScreen`, `DeckScreen` |
| Study mode: flip card, then rate Again/Hard/Good/Easy | `StudyScreen` |
| Spaced repetition (simplified SM-2) | `data/Scheduler.kt` |
| Quiz: multiple choice, true/false, typed answer, 20 s timer, best score | `QuizScreen` |
| Progress: accuracy chart, 12-week heatmap, retention per deck, streak | `StatsScreen` |
| Gamification: XP, levels, daily goal, badges | `ProfileScreen`, `FlashViewModel` |
| Search across decks and cards | `HomeScreen` |
| Export/share a deck as text | Share icon on `DeckScreen` |
| Settings: theme (system/light/dark), daily reminder toggle | `SettingsScreen` |

## Not done yet (next steps)
- **Room database:** data is in memory right now (`FlashViewModel`) and resets when the app closes.
- **Daily reminder:** the switch is UI only. Use WorkManager plus a notification.
- **Import deck and QR code:** export works, import doesn't yet.
- The sample decks and the study history behind the charts are demo data (`data/SampleData.kt`).

## Structure
```
app/src/main/java/com/group6/flashlearn/
├── MainActivity.kt
├── FlashViewModel.kt        app state and logic
├── data/                    Models, Scheduler (SM-2), SampleData
└── ui/
    ├── FlashLearnApp.kt     navigation and bottom bar
    ├── theme/Theme.kt
    └── screens/             Home, Deck, Study, Quiz, Stats, Profile
```
