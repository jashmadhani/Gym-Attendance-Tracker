# Product Requirements Document
## GymTracker — Gym Attendance & Protein Tracker for iOS

**Version:** 1.0  
**Platform:** iOS 16+  
**Framework:** SwiftUI  
**Distribution:** Free Provisioning (sideloaded)  
**External Dependencies:** None  
**Data Storage:** Local only (FileManager + JSON in On My iPhone)

---

## 1. Product Overview

GymTracker is a self-contained, offline-first iOS application that allows a small group of users (default: two users — "Me" and "Dad") to track gym attendance sessions and daily protein intake. All data lives entirely on the device. There is no backend, no cloud sync, no login. The app is designed for personal use under iOS free provisioning, meaning it may need to be reinstalled periodically; therefore all data is persisted to a structured JSON file in the user-accessible Files app so it can be fully restored after reinstall.

---

## 2. Goals

- Track gym attendance with flexible credit plans (individual or shared pool)
- Record protein intake (consumed / not consumed) per day per user
- Track protein bag lifecycle (start date → end date → usage duration)
- Provide a clean calendar-based interface for logging and reviewing history
- Persist all data locally with zero dependency on external services
- Support data recovery after app reinstall via a user-accessible JSON backup

---

## 3. Users

### 3.1 Default Users
The app ships with two pre-configured users:

| ID | Display Name | Color Indicator |
|----|--------------|-----------------|
| `user_me` | Me | Blue |
| `user_dad` | Dad | Green |

### 3.2 User Management
- Users are not editable in v1.0. Names and IDs are hardcoded defaults.
- Both users are always visible and active.
- Future versions may allow user customization (out of scope for v1.0).

---

## 4. Session Plan System

### 4.1 Plan Types

**Individual Plan**
- Each user owns a separate credit pool.
- Default: 12 sessions per user.
- When either user attends a session, only their credit pool is decremented.
- Credits remaining are shown per user independently.

**Shared Pool Plan**
- Both users draw from a single combined credit pool.
- Default: 12 shared sessions total.
- When one or both users attend on the same day, credits consumed = number of users marked as attending on that date.
- A day where both users attend consumes 2 credits from the pool.
- A day where only one user attends consumes 1 credit.

### 4.2 Plan Configuration
- Plan type (Individual vs Shared) is set once in app Settings.
- Total sessions in the plan (default 12) is configurable in Settings.
- Changing the plan type or total sessions does not delete historical attendance data; it only recalculates remaining credits.
- The app must clearly display the active plan type on the Dashboard.

### 4.3 Credit Calculation Rules
- Credits used = total attendance records (respecting plan type logic above)
- Credits remaining = configured total − credits used
- Credits remaining must never display a negative number (floor at 0)
- If credits reach 0, the app must display a "Plan exhausted" state clearly but still allow additional sessions to be logged (overflow sessions tracked, shown in red)

---

## 5. Attendance Tracking

### 5.1 Recording Attendance
- The user opens the in-app calendar to any date (past, present, or future).
- Tapping a date opens a Day Detail sheet.
- On the Day Detail sheet, the user can toggle attendance ON or OFF for each user independently.
- Toggling a user's attendance ON records one session credit for that user on that date.
- Multiple users can attend on the same date; this is handled correctly per plan type.
- Attendance can be retroactively added or removed for any date.

### 5.2 One Session Per User Per Day Rule
- A user can only have one attendance record per calendar date.
- Tapping an already-attended date and toggling again removes the attendance (not creates a second one).

### 5.3 Attendance Visual Indicators
On the calendar grid:
- A date where at least one user attended shows a filled dot indicator.
- Color coding: blue dot = "Me" attended, green dot = "Dad" attended, dual dots = both attended.
- If no one attended, no indicator is shown.

---

## 6. Protein Tracking

### 6.1 Daily Protein Log
- Each user has a daily boolean: protein consumed on this date (yes/no).
- The user opens the Day Detail sheet for any date and can toggle protein consumed for each user independently.
- This is separate from attendance — a user can log protein on a day they didn't go to the gym.

### 6.2 Calendar Indicator
- Dates where protein was consumed show a small "P" badge or a distinct secondary dot below the attendance indicators.
- Per-user protein indicators follow the same color coding (blue = Me, green = Dad).

### 6.3 Protein Bag Lifecycle Tracker
- Separate from daily logs, users can create a "bag record" consisting of:
  - Bag label/name (optional, e.g. "Whey Chocolate 2kg")
  - Start date (required)
  - End date (optional — left blank until the bag is finished)
- When an end date is added, the app calculates and displays:
  - Duration in days the bag lasted
  - Average sessions per day during that period (if attendance data overlaps)
- Multiple bag records are supported (each stored as a separate entry).
- Bag records are shown in a list on the Protein Bag screen, ordered by start date descending.
- Active bags (no end date) are shown at the top with a "Currently active" badge.

---

## 7. Calendar UI

### 7.1 Calendar Grid
- Month-based grid, Sunday–Saturday columns.
- Navigation: left/right arrows to go to previous/next month.
- Current date is highlighted with an accent ring.
- Each date cell shows:
  - The day number
  - Attendance indicators (colored dots, one per attending user)
  - Protein indicators (small secondary marker)
- Dates before the app's first recorded event are shown as normal empty cells (no greyed-out distinction needed in v1.0).

### 7.2 Day Detail Sheet
- Tapping any date opens a bottom sheet or modal with:
  - Date heading (e.g. "Wednesday, 9 April 2025")
  - Attendance section: two toggle rows, one per user, each showing user name + color dot + ON/OFF toggle
  - Protein section: two toggle rows, one per user, with protein consumed toggle
  - A "Done" button to dismiss
- Changes are saved immediately on toggle (no save button needed).

### 7.3 No iOS Calendar Integration
- The in-app calendar is fully custom-built using SwiftUI.
- The app does not request or use EventKit, CalendarKit, or any system calendar access.

---

## 8. Dashboard

The Dashboard is the home screen and shows a summary view:

### 8.1 Plan Summary Card
- Active plan type label (Individual / Shared Pool)
- Total sessions in plan
- Sessions used
- Sessions remaining (with color shift: green → orange → red as exhaustion nears)
- Per-user breakdown (for Individual plan): each user's used/remaining displayed side by side

### 8.2 Today's Status Card
- Today's date displayed prominently
- Quick status for each user:
  - Attended today? (yes/no with icon)
  - Protein consumed today? (yes/no with icon)
- Quick-add button: tapping opens today's Day Detail sheet directly

### 8.3 Current Protein Bag Card
- Shows the most recently started active bag
- Bag name, start date, days elapsed since start
- If no active bag, shows a prompt to add one

### 8.4 Recent Activity Strip
- A horizontal scroll or compact list of the last 7 days
- Each day shows attendance and protein indicators for both users

---

## 9. Settings Screen

| Setting | Description | Default |
|---------|-------------|---------|
| Plan Type | Individual or Shared Pool | Individual |
| Total Sessions | Integer input (1–999) | 12 |
| Export JSON | Manually triggers a save of the JSON file | — |
| Restore from File | Opens file picker to restore from a JSON file | — |
| Reset All Data | Clears all records (with confirmation alert) | — |

---

## 10. Data Persistence & Backup

### 10.1 Primary Storage
- All data is stored using `FileManager` in the app's `Documents` directory.
- File name: `gymtracker_data.json`

### 10.2 Files App Backup
- The app's `Documents` directory is exposed to the iOS Files app under **On My iPhone > GymTracker**.
- This is achieved by setting `UIFileSharingEnabled = YES` and `LSSupportsOpeningDocumentsInPlace = YES` in `Info.plist`.
- Every time any data changes (attendance toggled, protein toggled, bag record saved, settings changed), the JSON file is overwritten with the latest state.
- No debounce delay — writes happen immediately on every change.

### 10.3 Restore on Launch
- On every app launch, the app checks if `gymtracker_data.json` exists in the Documents directory.
- If it exists, data is loaded from it automatically with no prompt.
- If the file is absent (fresh install), the app initializes with default empty state.
- In the Settings screen, "Restore from File" allows the user to manually pick a JSON file from anywhere in the Files app to restore from (useful if they backed up the file externally before reinstall).

### 10.4 JSON File Characteristics
- The file is always human-readable, pretty-printed JSON.
- The JSON schema is versioned (`"schema_version": 1`) to support future migrations.
- The file can be copied to iCloud, AirDropped, or emailed by the user directly from the Files app — the app does not need to handle this.

---

## 11. Error States & Edge Cases

| Scenario | Behavior |
|----------|----------|
| JSON file is corrupt or unparseable | App initializes fresh, shows an alert: "Could not read saved data. Starting fresh." |
| Sessions used exceeds plan total | Display as overflow (e.g. "14/12 used"). Overflow sessions shown in red. |
| Bag with end date before start date | Show inline validation error: "End date must be after start date." |
| Date tapped in the future | Allowed. Attendance and protein can be logged for future dates. |
| Both users toggled on same day (Shared Pool) | Consumes 2 credits. This is intentional and by design. |

---

## 12. Non-Goals (v1.0)

- No notifications or reminders
- No widgets or App Clips
- No iCloud sync
- No user authentication
- No charts or analytics beyond the dashboard summary
- No custom user names/colors
- No workout logging beyond attendance count
- No Apple Watch companion
- No iPad-specific layout

---

## 13. Success Metrics (Personal Use)

- App reliably saves and restores data across reinstalls
- Calendar correctly reflects all logged sessions
- Remaining credit count is always accurate
- The JSON file in Files app is always up to date after any change
- App launches in under 1 second on iPhone XS or newer
