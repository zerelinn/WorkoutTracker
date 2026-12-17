# WorkoutTracker — conversation handoff

Use this document as context when starting a new conversation. The user speaks Turkish, but the app UI must remain **English by default**.

## Project

- Location: repository root (the directory containing `settings.gradle.kts` and `app/`)
- Android Studio / Kotlin / Jetpack Compose / Material 3
- Active branch: `main`
- Last known remote commit: `09297d9`
- Windows build command:
  `cmd.exe /d /c gradlew.bat :app:compileDebugKotlin --no-daemon --console=plain`

## Working principles

- Preserve the user's existing changes; run `git status --short` before editing.
- Use `apply_patch` for file edits.
- Run a Kotlin compile after substantial changes.
- Do not run `git commit`, `git push`, `git reset`, delete files, or upgrade dependencies unless the user explicitly asks.
- The user generally prefers brief, direct Turkish replies.

## Design system

The app is a retro neo-brutalist mobile fitness tracker.

- Main background: `#F6F1DF`; light surface: `#FFFDF4`; ink/border: `#171717`.
- Components use a 2–3 dp solid black border with sharp corners or a maximum 4 dp radius.
- Shadows do not blur; use a `4dp 4dp 0dp Ink`-style offset shadow.
- Avoid gradients, glassmorphism, and overly rounded components.
- Headings use Space Grotesk; numeric and label fields use Space Mono. Definitions are in `ui/theme/Type.kt`.
- Color tokens live in `ui/theme/Color.kt`: `Sun`, `Mint`, `Sky`, `Pink`, `Peach`, `Lilac`, `AquaMint`, `Salmon`, `Lavender`, `Coral`, `MistBlue`, `Pistachio`, and others.
- Assets are under `app/src/main/res/drawable`. If a new icon is needed, keep it consistent with the existing SVG/vector style; do not use emoji.

## Language

- All visible UI text must be English.
- Turkish localization has not been added. If it is added later, move all fixed text to `res/values/strings.xml` and add `res/values-tr/strings.xml`; do not make a partial mixed-language conversion now.
- Exercise muscle groups are English: `Chest`, `Back`, `Shoulders`, `Biceps`, `Triceps`, `Quads`, `Hamstrings`, `Glutes`, `Calves`, `Abs`.

## Architecture and key files

- `MainActivity.kt`: simple screen routing and temporary in-memory app state. There is no Room/database layer yet.
- `ui/screens/HomeScreen.kt`: home screen with search and notification actions at the top and icon tabs below.
- `ui/screens/AppNavigationTabs.kt`: Profile, Food tracker, Activity, Exercise, Calendar, and Archive icon tabs. Their press animations are defined here.
- `ui/screens/ExerciseHubScreen.kt`: exercise hub. Contains `PLANS` and `LIBRARY` sections, weekly view, plan cards, plan color palette, and drag and drop.
- `ui/screens/ExerciseManagerScreen.kt`: exercise library management. Equipment is single-select (`DB`, `BB`, `ZB`, `Machine`); muscle groups are multi-select. Tapping an exercise card opens editing.
- `ui/screens/WorkoutDayManagerScreen.kt`: adds a plan name and description. Do not add a manually entered region field.
- `ui/screens/WorkoutDetailScreen.kt`: exercises within a plan, sets generated from a set count, and optional notes.
- `ui/screens/WeekScheduleScreen.kt`: weekly schedule and drag and drop.
- `ui/screens/HealthDashboardScreen.kt`: Activity screen; metrics are placeholders until a health provider is connected.
- `ui/screens/FoodTrackerScreen.kt`: currently a coming-soon screen.
- `data/Exercise.kt`: equipment type, name, and muscle groups (stored in `category` as bullet-separated text).
- `data/WorkoutDay.kt`: plan name, description, and color key. The older `region` field is retained for migration compatibility and should not be used manually in new UI.
- `data/PlanExercise.kt`: plan exercise, set count, set data, and notes.
- `data/ScheduledWorkout.kt`: day-to-plan assignment and ordering.

## Critical behavior

- An exercise can be assigned to multiple muscle groups.
- The muscle-group label on a plan card is derived automatically and uniquely from the `category` values of its exercises. Do not add a manual region field to plan creation.
- The palette icon on a plan card selects its color. That color must also be used when the plan is placed in the weekly schedule.
- Prefer concise text, icons, and direct-touch interactions for plans and exercises.
- The `+` button in the exercise hub depends on the active tab: Plans opens plan creation; Library opens exercise creation.
- Icon buttons should have backgrounds/borders consistent with the design system. The press feedback in app navigation tabs is a good reference.

## Known limits / possible next work

- There is no persistent storage; all in-memory data resets when the app closes. Room/DataStore could be the next major step.
- Huawei Health integration was researched but explicitly deferred. Do not begin adding permissions or an SDK.
- The food tracker has not been designed or implemented yet.
- Turkish localization may be added later.

## Prompt for a new conversation

> Read `HANDOFF.md` from this repository's root and work on this Android/Kotlin Compose project. The user speaks Turkish, but all visible UI text must be English. Preserve the retro neo-brutalist design system and existing behavior; implement only the requested change; verify substantial changes with a Gradle Kotlin compile. Ask separately before committing or pushing.
