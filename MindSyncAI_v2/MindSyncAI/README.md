# 🧠 MindSync AI v2.0 — Mental Wellness Android App
### Final Year Project | Computer Science | Work Integrated Learning

---

## 📱 App Overview

MindSync AI is a **privacy-first, AI-powered mental wellness companion** built with Jetpack Compose and Android Studio. It features a stunning **glassmorphism dark UI** inspired by iOS design with animated floating orbs, and uses on-device NLP to analyse mood and journal sentiment — **all data stays on device, nothing leaves the phone.**

---

## ✨ Features (v2.0)

| Feature | Description |
|---|---|
| 🧠 **Mood Tracker** | Log mood from 6 emotional states with intensity slider (1–10), contextual tags, and notes |
| 📓 **AI Journal** | Write freely or use AI-generated prompts; live on-device NLP sentiment analysis with keyword highlights |
| 🫁 **Breathing Exercises** | 4 guided techniques (Box, 4-7-8, Coherence, Triangle) with animated breathing circle and session tracking |
| 🙏 **Gratitude Journal** | Daily 3-entry gratitude log that builds resilience over time |
| ✅ **Daily Goals / Intentions** | Set and check off daily intentions with live progress bar |
| 📊 **Insights** | 7-day mood bar chart, 30-day mood distribution, journal sentiment breakdown, breathing stats |
| 💡 **Wellness Score** | AI-calculated score 0–100 based on mood, intensity, and streak |
| 🔥 **Streak Tracker** | Daily logging streak with motivational display |
| 💬 **Daily Affirmations** | Rotating affirmation message personalised by day of year |
| 🆘 **SOS Safety** | SA crisis helplines (SADAG, Lifeline, etc.) with one-tap call, grounding techniques |
| 🌙 **Glass UI** | Animated glassmorphism dark theme with 3 drifting orbs (teal, purple, pink) |
| 🔒 **Privacy-first** | Room DB local storage — no cloud, no tracking |

---

## 🆕 What's New in v2.0

- **Breathing Exercises screen** with animated expanding/contracting circle, 4 techniques, cycle + timer counter, session history
- **Gratitude Journal** — 3-prompt daily gratitude with log history
- **Daily Intentions / Goals** — add, tick off, and delete today's goals with progress bar
- **Live Sentiment Preview** — as you type in the journal, sentiment updates in real time with keyword highlights
- **Journal Prompts** — "Inspire me" button generates reflective writing prompts
- **Mood Tags** — tag moods with context (Work, Sleep, Exercise, etc.)
- **Improved Insights** — bar chart, distribution bars, breathing stats panel
- **Daily Affirmations** on the Home screen
- **Bottom bar hides on SOS screen** for full focus
- **Wellness score** formula refined (mood quality + intensity + streak)
- **SOS screen** expanded with South African-specific helplines and grounding tips

---

## 🏗️ Architecture & Tech Stack

```
MVVM Architecture
├── UI Layer         → Jetpack Compose + Material3
├── ViewModel Layer  → AndroidViewModel + StateFlow + combine()
├── Repository       → Single source of truth for all DAOs
└── Data Layer       → Room Database (5 tables)
```

**Libraries:**
- **Jetpack Compose** — Declarative UI
- **Navigation Compose** — 7-screen navigation with state restoration
- **Room 2.6.1 + KSP** — Local database (MoodEntry, JournalEntry, BreathingSession, GratitudeEntry, DailyGoal)
- **ViewModel + StateFlow + combine** — Reactive, lifecycle-aware UI
- **Kotlin Coroutines** — Async DB operations + breathing timer
- **Material Icons Extended** — Icon library
- **Core Library Desugaring** — `java.time` support on API 26+

---

## 🚀 How to Open & Run

### Prerequisites
- **Android Studio Hedgehog** (2023.1.1) or newer
- **JDK 17**
- **Android SDK 34**
- Android device or emulator (API 26+)

### Steps
1. Unzip `MindSyncAI_v2.zip`
2. Open **Android Studio** → `File → Open` → select the `MindSyncAI` folder
3. Wait for **Gradle sync** (first sync downloads ~200 MB of dependencies — 3–5 mins)
4. Click **▶ Run** (Shift+F10)

---

## 📂 Project Structure

```
MindSyncAI/
├── app/src/main/
│   ├── java/com/mindsyncai/
│   │   ├── MainActivity.kt
│   │   ├── data/
│   │   │   ├── SentimentAnalyser.kt        # On-device NLP (lexicon-based)
│   │   │   ├── db/
│   │   │   │   ├── Entities.kt             # MoodEntry, JournalEntry, BreathingSession, GratitudeEntry, DailyGoal
│   │   │   │   ├── Daos.kt                 # Room DAOs
│   │   │   │   └── MindSyncDatabase.kt     # Room DB singleton
│   │   │   └── repository/
│   │   │       └── MindSyncRepository.kt   # Data access layer
│   │   ├── ui/
│   │   │   ├── theme/                      # Color, Type, Theme
│   │   │   ├── components/                 # GlassCard, GlassBackground, BottomNavBar
│   │   │   ├── navigation/                 # NavGraph + Screen sealed class
│   │   │   └── screens/
│   │   │       ├── HomeScreen.kt
│   │   │       ├── MoodScreen.kt
│   │   │       ├── JournalScreen.kt
│   │   │       ├── BreatheScreen.kt        # NEW
│   │   │       ├── InsightsScreen.kt
│   │   │       ├── WellnessScreen.kt       # NEW (Gratitude + Goals)
│   │   │       └── SOSScreen.kt
│   │   └── viewmodel/
│   │       ├── MoodViewModel.kt
│   │       ├── JournalViewModel.kt
│   │       ├── BreathingViewModel.kt       # NEW
│   │       └── WellnessViewModel.kt        # NEW
│   └── res/values/
│       ├── strings.xml
│       └── themes.xml
└── build.gradle, settings.gradle, gradle.properties
```

---

## 🎨 Design System

| Token | Value |
|---|---|
| Background gradient | `#0D0B2A → #050510` |
| Glass surface | `rgba(255,255,255,0.08–0.14)` |
| Primary — Teal | `#00D4AA` |
| Accent — Purple | `#8B5CF6` |
| Accent — Coral | `#FF6B6B` |
| Accent — Amber | `#FFB347` |
| Orbs | Teal / Purple / Pink animated radial gradients |

---

## 📚 Academic References

- Android Jetpack Compose Docs — developer.android.com
- Room Persistence Library — developer.android.com/training/data-storage/room
- MVVM Architecture Guide — developer.android.com/topic/architecture
- Material Design 3 — m3.material.io
- Diaphragmatic breathing & HRV coherence — HeartMath Institute
- SADAG (South African Depression & Anxiety Group) — sadag.org

---

*Built with ❤️ using Kotlin + Jetpack Compose | MindSync AI v2.0*
