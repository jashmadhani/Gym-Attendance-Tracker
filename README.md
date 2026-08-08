# GymTracker

An offline-first gym attendance and protein tracker, built twice — once natively for iOS in SwiftUI, once natively for Android in Jetpack Compose. Both apps share the same data model, the same screens, and the same on-device JSON file format.

No backend, no accounts, no network calls, no third-party analytics. All state lives in a single human-readable JSON file on the device.

---

## What it does

- **Session plans** — every user has a session allowance (default 12). Users can also be grouped into a **team** that draws from one shared pool, so a day where two team members both attend consumes two credits.
- **Attendance calendar** — a custom month grid. Tap any date (past, present, or future) to toggle attendance per user. One session per user per day; toggling again removes it.
- **Protein logging** — an independent daily yes/no per user, tracked on the same day sheet as attendance.
- **Protein bag lifecycle** — record a bag with a label and start date, add an end date when it runs out, and the app computes how many days it lasted. Bags without an end date show as active.
- **Dashboard** — plan summary with a used/remaining progress bar that shifts green → orange → red, today's status per user, the current active bag, and a recent-days strip.
- **Multi-profile** — create any number of user profiles with a name and colour, pick who you are on launch, and switch or log out from Settings.
- **Export / restore / reset** — export the JSON, restore from a file picked anywhere on the device, or wipe everything behind a confirmation dialog.

## Repository layout

```
GymTracker.xcodeproj/          Xcode project (iOS app)
GymTracker/                    SwiftUI source
├── GymTrackerApp.swift        @main entry point
├── Models/                    AppData, User, Team, AttendanceRecord,
│                              ProteinDayRecord, ProteinBag, CalendarDate
├── ViewModels/AppViewModel    Single ObservableObject owning all state
├── Views/                     Dashboard, Calendar, Protein, Settings, Onboarding
├── Services/                  PersistenceService (FileManager + Codable)
└── Utilities/                 DateHelpers, Theme

GymTrackerAndroid/             Gradle project (Android app)
└── app/src/main/java/com/jashmadhani/gymtracker/
    ├── MainActivity.kt        Compose entry point + routing
    ├── model/                 Same models, as Kotlin data classes
    ├── viewmodel/AppViewModel StateFlow-based equivalent
    ├── ui/screen/             Dashboard, Calendar, Protein, Settings, Onboarding
    ├── service/               PersistenceService (File + Gson)
    └── util/                  DateHelpers

GymTracker_PRD.md              Original product spec (v1.0)
GymTracker_TRD.md              Original technical spec (v1.0)
```

Both platforms use the same architecture: one view model holds the entire `AppData` struct in memory, every mutation goes through a method on it, and every method calls `persist()` immediately — no debounce, no partial writes.

Note that the PRD and TRD in this repo describe **v1.0**, which had two hardcoded users (`Me` and `Dad`) and a global `PlanConfig` with an individual/shared-pool switch. The shipped code is **schema v2**: users are dynamic and keyed by UUID, `PlanConfig` is gone, and sharing is expressed by putting users in a `Team` with its own `totalSessions`. Read the specs as history, not as current truth.

## Data format

Both apps read and write `gymtracker_data.json`:

- **iOS** — the app's `Documents` directory, exposed to the Files app under **On My iPhone → GymTracker** via `UIFileSharingEnabled` and `LSSupportsOpeningDocumentsInPlace`. Written with `.atomic`.
- **Android** — the app's internal `filesDir`, written to a `.tmp` file and renamed. Export and restore go through the system document picker.

```json
{
  "schemaVersion": 2,
  "users": [
    { "id": "…UUID…", "displayName": "Me", "colorHex": "#3B82F6" }
  ],
  "activeUserId": "…UUID…",
  "teams": [
    { "id": "…UUID…", "name": "Me & Dad", "memberUserIds": ["…", "…"], "totalSessions": 12 }
  ],
  "defaultSessionsPerUser": 12,
  "attendanceRecords": [
    { "id": "…UUID…", "userId": "…UUID…", "date": { "year": 2026, "month": 4, "day": 9 } }
  ],
  "proteinDayRecords": [
    { "id": "…UUID…", "userId": "…UUID…", "date": { "year": 2026, "month": 4, "day": 9 }, "consumed": true }
  ],
  "proteinBags": [
    { "id": "…UUID…", "label": "Whey Chocolate 2kg",
      "startDate": { "year": 2026, "month": 3, "day": 1 }, "endDate": null }
  ]
}
```

Two deliberate choices worth knowing:

- **Dates are `{ year, month, day }` objects, never ISO strings.** A gym session belongs to a calendar day, not an instant, and storing it as a timestamp invites off-by-one-day bugs across timezones.
- **A protein record's existence means "consumed".** Toggling off deletes the record rather than setting `consumed: false`.

The file is pretty-printed and portable between the two apps in principle, though it has not been verified as a supported migration path — Swift encodes UUIDs as uppercase strings, and the Android side stores them as plain `String`, so a hand-moved file may need case normalisation.

## Building

### iOS

Requires Xcode 15+ and an iOS 16.6+ device or simulator. iPhone only, portrait only.

```bash
open GymTracker.xcodeproj
```

Set your own signing team in **Signing & Capabilities** (free provisioning works — the app needs no entitlements, no push, no iCloud, no HealthKit), then run. Bundle ID is `com.jashmadhani.gymtracker`.

### Android

Requires JDK 17 and Android SDK 35. Min SDK 26.

```bash
cd GymTrackerAndroid
./gradlew assembleDebug        # or: ./gradlew installDebug
```

Gradle 9.3.1 via the wrapper, Kotlin 2.2.10, AGP 9.1.0, Compose BOM 2026.03.01, Gson for JSON. `local.properties` points at the SDK and is machine-specific — set `sdk.dir` to your own path.

## Repository hygiene

Build output, IDE state, and machine-local config are ignored via `.gitignore` and are not tracked: `build/` and `app/build/` output, `.gradle/`, `.idea/`, `local.properties`, Xcode `xcuserdata/` and `*.xcuserstate`, and `.DS_Store`. These were tracked historically — 952 of the repo's 1,022 files, including a committed `app-debug.apk` — and were untracked with `git rm -r --cached` without touching the working tree.

If you cloned before that change, run `git rm -r --cached .` followed by `git add .` once to resync your index.

Two gaps worth knowing: `local.properties` is now ignored, so a fresh clone needs its own `sdk.dir` line pointing at the local Android SDK before Gradle will build. And `gradlew.bat` is absent from the repo, so the Windows wrapper script has to be regenerated (`gradle wrapper`) before building there — macOS and Linux are unaffected.

## Non-goals

No notifications, widgets, iCloud/cloud sync, authentication, charts beyond the dashboard summary, workout logging beyond attendance count, watch companion, or tablet layout.
