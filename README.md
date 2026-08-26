# Час Поїсти

Android app that reminds a child to eat three times a day and won't stop until they log a meal.
Full spec: see the [Functional Requirements Document](.) shared alongside this repo.

## Stack

- Kotlin, Jetpack Compose (Material 3), single-activity nav for the main app + a separate
  full-screen `ReminderActivity` for the alarm prompt
- Room for local storage — no network, no accounts
- `AlarmManager` exact alarms for the three fixed reminders and the snooze/missed timers
- No DI framework — `ChasPoistyApp.repository` is the one shared instance

## Project layout

```
app/src/main/java/com/chasposty/app/
├── data/        Room entities, DAO, database, repository
├── reminder/    AlarmManager scheduling, the alarm/snooze/missed BroadcastReceiver, notifications
├── export/      CSV export + share-sheet handoff
├── ui/          Compose screens, theme, bottom-nav
├── MainActivity.kt      Home / SOS / History
└── ReminderActivity.kt  Full-screen "ЧАС ПОЇСТИ?" prompt + the log-a-meal form
```

## How the reminder loop works

1. `ReminderScheduler` schedules one exact alarm per meal (09:00 / 13:00 / 18:00, fixed for MVP).
2. On fire, `MealAlarmReceiver` creates a `PENDING` log entry, shows an **ongoing** (non-swipeable)
   full-screen notification, arms a 90-minute "still not logged" check, and re-arms itself for the
   same time tomorrow.
3. Tapping **Ще 10 хв** reschedules the same entry's notification 10 minutes out and bumps its
   snooze count. Tapping **Я поїв** opens the log form; saving marks the entry `LOGGED` and clears
   both the notification and the 90-minute check.
4. If nothing happens for 90 minutes, the entry flips to `MISSED` and the loop stops — the next
   meal's reminder is unaffected, it already has its own independent alarm chain.

This is the MVP behavior confirmed for v1: fixed reminder times, a 90-minute missed-cutoff, one
child per device, and no PIN gate on the History/export screen.

## Building

Opened in Android Studio (Koala+), it should sync directly — `local.properties` is generated for
you. From the command line, this repo ships `settings.gradle.kts` / `build.gradle.kts` but **not**
the Gradle wrapper binary (`gradle/wrapper/gradle-wrapper.jar` is a binary file and isn't something
this scaffold can generate as text). Either:

- open the project in Android Studio and let it regenerate the wrapper, or
- run `gradle wrapper --gradle-version 8.7` once with a local Gradle install, then use `./gradlew`
  from there on.

CI (`.github/workflows/ci.yml`) works around the missing wrapper by installing Gradle directly via
`gradle/actions/setup-gradle` and calling `gradle` rather than `./gradlew`.

## Tests

- `app/src/test/` — JVM unit tests: the alarm-scheduling date math (`DateTimeUtilsTest`), the CSV
  column-building (`CsvExporterTest`), and the meal state machine — pending → logged/missed,
  snooze counting — against a fake in-memory DAO (`MealRepositoryTest`).
- `app/src/androidTest/` — instrumented tests: `MealDaoTest` runs the real Room query (ordering,
  range filtering, the `loggedAt`-over-`scheduledAt` coalesce) against an in-memory database;
  `LogMealScreenTest` drives the actual logging form (Save disabled until a source is picked, the
  description field appears once one is, the callback reports the right choice).

Run locally with `gradle testDebugUnitTest` and `gradle connectedDebugAndroidTest` (the latter
needs a running emulator or device). Both run in CI on every push/PR.

## CI/CD

`.github/workflows/ci.yml` runs two jobs on every push and PR to `main`:

1. **checks** — lint, unit tests, `assembleDebug`; reports uploaded as artifacts on failure.
2. **instrumented-tests** — spins up a cached API 30 emulator and runs the `androidTest` suite;
   only runs once `checks` passes.

There's no release/publish job yet — nothing here signs or uploads a build. Add one once there's
a keystore and a place to ship builds to.

## What's stubbed vs. real

- The launcher icon is a hand-authored vector (adaptive icon + a themed monochrome variant for
  Android 13+'s Material You theming) — recognizable and resolution-independent, but not
  commissioned artwork. There's also no 512×512 raster PNG for a Play Store listing yet; that's a
  separate export this scaffold can't produce.
- Reminder times, the 90-minute cutoff, and the snooze interval live in
  `util/Constants.kt` — intentionally not user-configurable in v1.
