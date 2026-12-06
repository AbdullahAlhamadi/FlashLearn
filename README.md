# FlashLearn

An offline flashcard and quiz app for Android, written in Kotlin with Jetpack Compose. Everything is stored on the device. It needs no account and no internet connection.

## Team

| Name | Student ID |
|---|---|
| Abdullah Abdulaziz Alhamadi | 2240003012 |
| Abdullah jaffar masiri| 2240004545 |
| Ahmed mahdi algallaf | 2240003241 |
| Jawad ali alnatah| 2240002923 |
| Hadi abdulraheem abuaziz | 2240005578 |
| Mustafa abdulalkareem abdrabalameer | 22240002959 |

## Open and run
1. In Android Studio choose **File → Open** and pick the `FlashLearn` folder.
2. Let Gradle sync. The first sync downloads Gradle 8.7 and the libraries.
   - If Studio asks for a Gradle JDK, choose **JDK 17** (the bundled JBR is fine).
3. Choose an emulator or phone (Android 7.0 / API 24 or newer), then press **Run ▶**.
   - Scanning a QR code needs Google Play services, so use an emulator image labelled "Google Play" or a real phone.

The first launch fills the app with four sample decks and some study history so the charts have something to show. Delete them whenever you like.

## Features
| Feature | Where |
|---|---|
| Create, rename, and delete decks; add, edit, and delete cards | `HomeScreen`, `DeckScreen` |
| Study mode: flip a card, then rate it Again / Hard / Good / Easy | `StudyScreen` |
| Spaced repetition (simplified SM-2) | `data/Scheduler.kt` |
| Quiz: multiple choice, true/false, and typed answers, with a 20-second timer and best score | `QuizScreen` |
| Progress: 14-day accuracy chart, 12-week activity heatmap, retention per deck, streak | `StatsScreen` |
| Gamification: XP, levels, daily goal, badges | `ProfileScreen`, `FlashViewModel` |
| Search across decks and cards | `HomeScreen` |
| Share a deck as text, save it as a file, or show it as a QR code | Share and QR icons on `DeckScreen` |
| Import a deck by scanning its QR code, opening a saved file, or pasting its text | QR button on `HomeScreen` |
| Daily study reminder notification at 8:00 PM | `notifications/`, `SettingsScreen` |
| Light, dark, or follow-system theme | `SettingsScreen` |
| Saved on the device: decks, cards, review schedule, history, XP, settings | `data/db/` (Room) |

## Tests
| Command | What it runs |
|---|---|
| `./gradlew test` | Unit tests on your computer: spaced-repetition maths, deck share format, local-day calculation, QR encode and scan (including Arabic text) |
| `./gradlew connectedAndroidTest` | Tests on an emulator or phone: saving, editing, and deleting decks and cards in the database, and posting the daily reminder notification |

## Structure
```
app/src/main/java/com/group6/flashlearn/
├── MainActivity.kt
├── FlashLearnApplication.kt   creates the notification channel
├── FlashViewModel.kt          app state; loads from and saves to the database
├── data/
│   ├── Models.kt              Deck, Card (also Room tables), Rating, ThemeMode
│   ├── Scheduler.kt           SM-2 spaced repetition
│   ├── DeckText.kt            text format used for sharing and importing decks
│   ├── DayClock.kt            "today" in the user's time zone
│   ├── FlashRepository.kt     the only class that talks to the database
│   ├── SampleData.kt          first-launch demo content
│   └── db/                    Room database, tables, and queries
├── notifications/             daily reminder (WorkManager)
├── util/                      QR code generation
└── ui/
    ├── FlashLearnApp.kt       navigation and bottom bar
    ├── theme/Theme.kt         light and dark colours
    └── screens/               Home, Deck, Study, Quiz, Stats, Profile, Settings
```

## Libraries
Jetpack Compose with Material 3, Navigation Compose, Room, WorkManager, ZXing core (QR generation), Google Play services code scanner (QR scanning).

## Known limits
- The reminder time is fixed at 8:00 PM.
- One QR code holds about 50 typical cards. For bigger decks, use Share.
- The app's buttons and labels are in English only. Card text can be in any language, including Arabic.
