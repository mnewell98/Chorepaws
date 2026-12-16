# SproutStep — Gentle Gamified Chore & Tiny-Step Companion

SproutStep turns overwhelming household chores into low-friction, bite-sized steps designed specifically for ADHD and low-energy days. By combining warm botanical visuals, one-step-at-a-time focus, shame-free streak tracking, vibrant micro-celebrations, and a home screen quick-complete widget, it helps users build gentle momentum without burnout.

---

### User Review & Critical Decisions

> [!IMPORTANT]
> All core product preferences were confirmed during discovery and govern the design below:
> - **Confirmed Aesthetic**: **Warm Cozy Botanical** default theme featuring soft sage greens, warm amber/honey accents, and parchment/forest-slate surfaces, alongside additional selectable color palettes and full Light / Dark / System mode support.
> - **Confirmed Chore Breakdown**: **Built-in gentle chore templates plus custom tiny steps**, giving immediate zero-effort starting points while allowing custom multi-step routines.
> - **Confirmed Persistence**: **Local offline storage on device with no sign-in**, keeping all chores, steps, streaks, and rewards fast, private, and instantly accessible.
> - **Confirmed Companion Widget**: **Next single tiny step with a quick-complete button**, living directly on the Android home screen for zero-friction wins.

---

### 1. Overview & Core Concept

* **What It Does**: SproutStep breaks daunting tasks into tiny, approachable micro-steps (e.g., *"Pick up just 3 items near the sink"*), surfaces a single next step at a time to stop decision paralysis, rewards every tap with sparkles, XP, and progress bar movement, nurtures a guilt-free daily streak, unlocks daily reward chests, and syncs live with a home screen companion widget.
* **Target Audience & Context**: Built for individuals navigating ADHD, executive dysfunction, depression, or chronic low energy who find standard productivity apps rigid, noisy, or punishing when days are missed.
* **Key Value**: Replaces overwhelm and shame with gentle momentum—even completing a single 30-second tiny step counts as a real win.

---

### 2. User Experience & Visual Design

* **Key User Flows**:
  1. **Zero-State & First Launch**: Opens directly into a pre-populated cozy workspace featuring 3 starter gentle chores (already broken into tiny steps) and a warm daily energy check-in (*Low Spoon / Steady / Energized*) so there is no blank-screen paralysis.
  2. **One-Step Focus & Micro-Completion**: At the top of the **Today** screen, a prominent **"Next Tiny Step"** spotlight card isolates one single action with an oversized, tactile *"Done!"* button. Tapping it triggers a spring checkmark, a vibrant Canvas confetti/sparkle burst, an encouraging toast, and smoothly animates the daily progress bar and XP meter forward before sliding in the next step.
  3. **Chore List & Template Library**: Below the spotlight card, active chores expand smoothly to reveal their individual step progress bars and checkable tiny steps. Tapping **Add / Templates** opens a curated template picker categorized by energy level plus a custom step builder that nudges users to write tiny first moves.
  4. **Daily Rewards & Gentle Streak**: Meeting the soft daily goal (configurable, defaulting to 3 tiny steps—not entire chores!) unlocks an interactive **Daily Reward Chest** on the **Rewards** tab. Opening it grants XP bonuses, cozy botanical keepsake badges, and advances the user's companion plant stage. Streaks include automatic **Grace Rest Days** so missed days never show harsh failure states or reset progress abruptly.
  5. **Themes & Gentle Reminders**: The **Customize** tab offers live theme palette swatches (Warm Botanical Sage & Amber, Lavender Sanctuary, Sunlit Terracotta, Deep Moss), Light / Dark / System mode switching, optional gentle motion settings, opt-in compassionate reminder scheduling, and a one-tap widget pinning helper.
  6. **Home Screen Companion Widget**: Shows the single next tiny step, its parent chore label, current streak & daily progress, and a one-tap **Done** action button that completes the step in the background and immediately advances the widget to the next step.

* **Visual Identity & Theme**:
  * *Aesthetic Direction*: Warm Cozy Botanical — tactile paper-like warmth, rounded organic surfaces, calm breathing room, and joyful bursts of amber/gold reward energy.
  * *Color Palette & Mood*:
    * **Light (Warm Botanical Default)**: Warm Cream Parchment background (`#FAF6EE`), Soft Oat surface cards (`#F2ECE0`), Deep Sage primary (`#4F775A`), Warm Amber/Honey reward accent (`#DF9A3B`), Soft Terracotta secondary (`#C97B63`), Deep Moss ink (`#1F2A22`).
    * **Dark (Forest Twilight Default)**: Deep Pine Slate background (`#121814`), Elevated Moss surface (`#1B241E`), Luminous Sage primary (`#88B994`), Warm Honey Glow accent (`#F2BA63`), Soft Cream ink (`#EDF2EC`).
    * **Selectable Custom Themes**: Users can switch anytime between *Warm Botanical*, *Lavender Sanctuary*, *Sunlit Terracotta*, and *Mint Calm*, each with crafted light and dark Material 3 color schemes.
  * *Typography & Hierarchy*: Bundled Google Fonts pairing **Fraunces** (warm, expressive serif for greetings, streak milestones, and encouragement headers) with **Plus Jakarta Sans** (clean, open humanist sans-serif for tiny steps, progress labels, and buttons) for effortless ADHD-friendly scannability.
  * *Component Styling & Layout*: Material 3 edge-to-edge layout with generous 16dp–24dp breathing room, rounded 24dp cards with subtle tonal elevation, minimum 48dp touch targets on every check circle and action, and adaptive layout switching (`NavigationBar` on phones, `NavigationRail` and two-column layout on tablets/foldables).

* **Interactive Feedback & Motion**:
  * Spring-physics progress bar fills and bouncy step checkmarks.
  * Custom Compose `Canvas` sparkle/confetti burst on step and chore completion (respecting an in-app Gentle Motion / Reduce Animation preference).
  * Warm, zero-shame empty and all-done states featuring custom botanical artwork and celebratory rest messages (*"You did enough today. Rest is part of growth."*).

---

### 3. Key Product Decisions & Trade-Offs

* **Local-First Persistence (Room + DataStore) vs. Cloud Accounts**:
  * *Chosen Approach*: Local SQLite storage via Room (for chores, tiny steps, daily logs, and unlocked rewards) paired with Preferences DataStore (for theme choice, dark mode, daily goal, and reminder settings).
  * *Why*: Matches the user's preference for offline privacy with zero sign-in friction, guarantees instant responsiveness on low-energy days, and lets the home screen widget mutate state reliably without network delays.
  * *Trade-Off*: Data stays on the device rather than syncing across multiple devices.
* **Daily Goal Based on Tiny Steps vs. Whole Chores**:
  * *Chosen Approach*: Streaks and daily reward chests count completed **tiny steps** (with an adjustable gentle goal such as 3 steps/day) rather than requiring entire chores to be finished.
  * *Why*: On depressed or high-distraction days, finishing 2 steps of kitchen cleanup is meaningful progress; rewarding micro-steps prevents all-or-nothing abandonment.
* **Compassionate Streak Grace vs. Strict Daily Reset**:
  * *Chosen Approach*: Built-in automatic **Rest/Grace Days** protect a streak during rough patches, and even if a streak resets, total lifetime wins and companion plant growth remain intact.
  * *Why*: Punishing streak losses trigger ADHD/depression shame spirals and app abandonment.
* **WorkManager Periodic Reminders vs. Exact Alarms**:
  * *Chosen Approach*: Inexact, battery-friendly WorkManager scheduling coupled with runtime `POST_NOTIFICATIONS` permission and soft, non-urgent copy.
  * *Why*: Avoids intrusive exact-alarm permissions and aligns with Google Play policy while delivering reliable, gentle check-ins.

---

### 4. Technical Architecture & Data Strategy *(Technical Reference)*

* **Architecture & Component Diagram**:

```
┌─────────────────────────────────────────────────────────────────────────┐
│                         UI & Home Screen Layer                          │
│  ┌───────────────────────────────┐   ┌───────────────────────────────┐  │
│  │  Jetpack Compose M3 App       │   │  Glance Home Screen Widget    │  │
│  │  • Today (One-Step Spotlight) │   │  • Next Single Tiny Step      │  │
│  │  • Templates & Step Builder   │   │  • Quick-Complete Action      │  │
│  │  • Rewards & Streak Sanctuary │   │  • Streak & Daily Progress    │  │
│  │  • Themes & Gentle Reminders  │   └──────────────┬────────────────┘  │
│  └──────────────┬────────────────┘                  │                   │
└─────────────────┼───────────────────────────────────┼───────────────────┘
                  │ StateFlow / Events                │ ActionCallback
┌─────────────────▼───────────────────────────────────▼───────────────────┐
│                      ViewModel & Background Workers                     │
│  • ChoreViewModel (Reactive UI state, animations, celebration triggers) │
│  • GentleReminderWorker (WorkManager gentle notification check-ins)     │
│  • WidgetSyncHelper (Pushes Room/DataStore updates to Glance widget)    │
└─────────────────┬───────────────────────────────────┬───────────────────┘
                  │                                   │
┌─────────────────▼───────────────────────────────────▼───────────────────┐
│                        Repository & Data Layer                          │
│  ┌───────────────────────────────┐   ┌───────────────────────────────┐  │
│  │  Room Database (KSP)          │   │  Preferences DataStore        │  │
│  │  • ChoreEntity & TinyStep     │   │  • Selected Theme & Dark Mode │  │
│  │  • DailyProgressLog           │   │  • Daily Step Goal & XP       │  │
│  │  • UnlockedReward & Badges    │   │  • Gentle Reminder Schedule   │  │
│  └───────────────────────────────┘   └───────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────────────┘
```

* **Data Model & State**:
  * **Chore**: ID, title, category/icon key, energy level (*Low*, *Medium*, *Steady*), sort order, archived flag, and created timestamp.
  * **TinyStep**: ID, parent chore ID (foreign key with cascade delete), description, estimated seconds/minutes label, step order, completion status, and completion timestamp.
  * **DailyProgressLog**: Date key (`YYYY-MM-DD`), tiny steps completed count, XP earned, daily chest claimed flag, and whether the day was an active win or a protected rest/grace day.
  * **UnlockedReward**: ID, reward type (botanical badge, encouragement keepsake, plant milestone), title, description, and unlocked date.
  * **UserPreferences**: Theme palette enum, dark mode posture (*System*, *Light*, *Dark*), daily tiny-step goal, reduced motion toggle, reminder enabled flag, and preferred reminder window (*Morning*, *Afternoon*, *Evening*).

* **Interactive Component & State Mapping**:
  * **Next Tiny Step Spotlight & Chore Checklist**: Completing a step updates `TinyStep.isCompleted` in Room, increments today's `DailyProgressLog`, recalculates streak & XP, triggers an in-UI celebration state event (`CelebrationEvent`), and invokes `WidgetSyncHelper` to refresh placed Glance widgets immediately.
  * **Energy Filter Chips (Low / Medium / All)**: Filters and prioritizes chores matching the user's current capacity without hiding or deleting skipped chores.
  * **Template Picker & Custom Step Builder**: Validates non-empty chore and step inputs, inserts the `Chore` and ordered `TinyStep` rows transactionally into Room, and refreshes the home widget if no active step was queued.
  * **Daily Reward Chest**: Becomes interactive once `todayStepsCompleted >= dailyStepGoal`; tapping marks `chestClaimed = true`, persists a new `UnlockedReward` entry, adds bonus XP, and plays the chest-opening celebration.
  * **Theme & Dark Mode Switcher**: Persists selection immediately to DataStore; the root Compose theme wrapper observes this `StateFlow` so palette and light/dark mode transition live without restarting.
  * **Gentle Reminders Toggle**: Requests `POST_NOTIFICATIONS` on Android 13+ via `ActivityResultContracts.RequestPermission`, handles denial gracefully with an inline explanation, and schedules or cancels unique `PeriodicWorkRequest` reminders via WorkManager.
  * **Glance Companion Widget**: Uses a zero-argument `ActionCallback` (`CompleteNextStepAction`) with `ActionParameters` to mark the displayed step complete directly in Room, increment daily progress/XP, and call `updateAll(context)` so the widget immediately displays the next remaining tiny step (or a warm *"All caught up for now!"* state).
