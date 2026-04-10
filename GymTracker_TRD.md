# Technical Requirements Document
## GymTracker — iOS SwiftUI Implementation Specification

**Version:** 1.0  
**Language:** Swift 5.9+  
**Framework:** SwiftUI  
**Minimum iOS:** 16.0  
**Architecture:** MVVM  
**Persistence:** FileManager + Codable JSON  
**External Dependencies:** None

---

## 1. Project Structure

```
GymTracker/
├── GymTrackerApp.swift               # @main entry point
├── Models/
│   ├── AppData.swift                 # Root Codable model (entire app state)
│   ├── User.swift                    # User model
│   ├── PlanConfig.swift              # Plan settings model
│   ├── AttendanceRecord.swift        # Single attendance entry
│   ├── ProteinDayRecord.swift        # Daily protein toggle entry
│   └── ProteinBag.swift             # Protein bag lifecycle entry
├── ViewModels/
│   └── AppViewModel.swift            # Single ObservableObject owning all state
├── Views/
│   ├── ContentView.swift             # Root tab container
│   ├── Dashboard/
│   │   └── DashboardView.swift
│   ├── Calendar/
│   │   ├── CalendarView.swift        # Month grid
│   │   ├── CalendarDayCell.swift     # Individual day cell
│   │   └── DayDetailSheet.swift     # Bottom sheet for a tapped date
│   ├── Protein/
│   │   ├── ProteinBagListView.swift
│   │   └── ProteinBagFormView.swift
│   └── Settings/
│       └── SettingsView.swift
├── Services/
│   └── PersistenceService.swift      # All FileManager read/write logic
├── Utilities/
│   └── DateHelpers.swift             # Calendar/date utility functions
└── Resources/
    └── Info.plist                    # File sharing flags
```

---

## 2. Data Models

All models conform to `Codable`, `Identifiable`, and `Equatable`.

### 2.1 Root Model: `AppData`

```swift
struct AppData: Codable {
    var schemaVersion: Int = 1
    var users: [User]
    var planConfig: PlanConfig
    var attendanceRecords: [AttendanceRecord]
    var proteinDayRecords: [ProteinDayRecord]
    var proteinBags: [ProteinBag]
}
```

This is the single serializable container for the entire app state. The complete struct is read from and written to `gymtracker_data.json` on every mutation.

### 2.2 `User`

```swift
struct User: Codable, Identifiable, Equatable {
    let id: String           // "user_me" | "user_dad"
    var displayName: String  // "Me" | "Dad"
    var colorHex: String     // "#3B82F6" (blue) | "#22C55E" (green)
}
```

Static factory:
```swift
static let defaults: [User] = [
    User(id: "user_me",  displayName: "Me",  colorHex: "#3B82F6"),
    User(id: "user_dad", displayName: "Dad", colorHex: "#22C55E")
]
```

### 2.3 `PlanConfig`

```swift
struct PlanConfig: Codable, Equatable {
    var planType: PlanType = .individual
    var totalSessions: Int = 12
}

enum PlanType: String, Codable, CaseIterable {
    case individual
    case sharedPool
}
```

### 2.4 `AttendanceRecord`

```swift
struct AttendanceRecord: Codable, Identifiable, Equatable {
    let id: UUID
    let userId: String       // References User.id
    let date: CalendarDate   // Year, month, day (no time zone issues)
}
```

One record per user per calendar date. If both users attend on the same day, there are two separate `AttendanceRecord` entries (one per user).

### 2.5 `ProteinDayRecord`

```swift
struct ProteinDayRecord: Codable, Identifiable, Equatable {
    let id: UUID
    let userId: String
    let date: CalendarDate
    var consumed: Bool       // Always true when the record exists; deletion = not consumed
}
```

Convention: the record's existence implies consumed = true. Records are added on toggle-on and deleted on toggle-off. The `consumed` field is kept for explicit Codable clarity.

### 2.6 `ProteinBag`

```swift
struct ProteinBag: Codable, Identifiable, Equatable {
    let id: UUID
    var label: String        // Optional user-entered name, e.g. "Whey Choc 2kg"
    var startDate: CalendarDate
    var endDate: CalendarDate?   // nil = still active
}
```

Computed (not stored):
- `durationDays: Int?` — `endDate` minus `startDate` in days; nil if no end date
- `isActive: Bool` — `endDate == nil`

### 2.7 `CalendarDate`

A custom date-only type to avoid timezone bugs with `Date`:

```swift
struct CalendarDate: Codable, Hashable, Equatable, Comparable {
    let year: Int
    let month: Int   // 1–12
    let day: Int     // 1–31

    static func today() -> CalendarDate {
        let c = Calendar.current
        let d = Date()
        return CalendarDate(year: c.component(.year, from: d),
                            month: c.component(.month, from: d),
                            day: c.component(.day, from: d))
    }

    var asDate: Date {
        var components = DateComponents()
        components.year = year; components.month = month; components.day = day
        return Calendar.current.date(from: components)!
    }

    static func < (lhs: CalendarDate, rhs: CalendarDate) -> Bool {
        if lhs.year != rhs.year { return lhs.year < rhs.year }
        if lhs.month != rhs.month { return lhs.month < rhs.month }
        return lhs.day < rhs.day
    }
}
```

---

## 3. ViewModel

### 3.1 `AppViewModel`

```swift
@MainActor
final class AppViewModel: ObservableObject {
    @Published var appData: AppData
    private let persistence = PersistenceService()

    init() {
        self.appData = persistence.load() ?? AppData.defaultState()
    }
}
```

All mutations go through `AppViewModel` methods. After each mutation, `persist()` is called.

### 3.2 Computed Properties

```swift
// MARK: - Attendance
var totalSessionsUsed: Int {
    switch appData.planConfig.planType {
    case .individual:
        return appData.attendanceRecords.count  // Per-user counts available separately
    case .sharedPool:
        return appData.attendanceRecords.count  // Every record = 1 credit from shared pool
    }
}

func sessionsUsed(for userId: String) -> Int {
    appData.attendanceRecords.filter { $0.userId == userId }.count
}

var sessionsRemaining: Int {
    max(0, appData.planConfig.totalSessions - totalSessionsUsed)
}

var isOverflow: Bool {
    totalSessionsUsed > appData.planConfig.totalSessions
}

func isAttending(userId: String, on date: CalendarDate) -> Bool {
    appData.attendanceRecords.contains { $0.userId == userId && $0.date == date }
}

// MARK: - Protein
func isProteinConsumed(userId: String, on date: CalendarDate) -> Bool {
    appData.proteinDayRecords.contains { $0.userId == userId && $0.date == date && $0.consumed }
}
```

### 3.3 Mutation Methods

```swift
func toggleAttendance(userId: String, on date: CalendarDate) {
    if let index = appData.attendanceRecords.firstIndex(where: { $0.userId == userId && $0.date == date }) {
        appData.attendanceRecords.remove(at: index)
    } else {
        appData.attendanceRecords.append(AttendanceRecord(id: UUID(), userId: userId, date: date))
    }
    persist()
}

func toggleProtein(userId: String, on date: CalendarDate) {
    if let index = appData.proteinDayRecords.firstIndex(where: { $0.userId == userId && $0.date == date }) {
        appData.proteinDayRecords.remove(at: index)
    } else {
        appData.proteinDayRecords.append(ProteinDayRecord(id: UUID(), userId: userId, date: date, consumed: true))
    }
    persist()
}

func addProteinBag(_ bag: ProteinBag) {
    appData.proteinBags.append(bag)
    persist()
}

func updateProteinBag(_ bag: ProteinBag) {
    guard let index = appData.proteinBags.firstIndex(where: { $0.id == bag.id }) else { return }
    appData.proteinBags[index] = bag
    persist()
}

func deleteProteinBag(id: UUID) {
    appData.proteinBags.removeAll { $0.id == id }
    persist()
}

func updatePlanConfig(_ config: PlanConfig) {
    appData.planConfig = config
    persist()
}

func resetAllData() {
    appData = AppData.defaultState()
    persist()
}

func replaceData(with newData: AppData) {
    appData = newData
    persist()
}

private func persist() {
    persistence.save(appData)
}
```

---

## 4. Persistence Service

### 4.1 `PersistenceService`

```swift
final class PersistenceService {
    private let fileName = "gymtracker_data.json"

    private var fileURL: URL {
        FileManager.default
            .urls(for: .documentDirectory, in: .userDomainMask)[0]
            .appendingPathComponent(fileName)
    }

    func save(_ data: AppData) {
        let encoder = JSONEncoder()
        encoder.outputFormatting = [.prettyPrinted, .sortedKeys]
        encoder.dateEncodingStrategy = .iso8601
        do {
            let jsonData = try encoder.encode(data)
            try jsonData.write(to: fileURL, options: [.atomic])
        } catch {
            print("[PersistenceService] Save failed: \(error)")
        }
    }

    func load() -> AppData? {
        guard FileManager.default.fileExists(atPath: fileURL.path) else { return nil }
        do {
            let jsonData = try Data(contentsOf: fileURL)
            let decoder = JSONDecoder()
            decoder.dateDecodingStrategy = .iso8601
            return try decoder.decode(AppData.self, from: jsonData)
        } catch {
            print("[PersistenceService] Load failed: \(error)")
            return nil
        }
    }

    // Used by Settings "Restore from File" — loads from any user-provided URL
    func loadFromURL(_ url: URL) -> AppData? {
        do {
            let jsonData = try Data(contentsOf: url)
            let decoder = JSONDecoder()
            decoder.dateDecodingStrategy = .iso8601
            return try decoder.decode(AppData.self, from: jsonData)
        } catch {
            print("[PersistenceService] Restore failed: \(error)")
            return nil
        }
    }
}
```

### 4.2 Default State Factory

```swift
extension AppData {
    static func defaultState() -> AppData {
        AppData(
            schemaVersion: 1,
            users: User.defaults,
            planConfig: PlanConfig(),
            attendanceRecords: [],
            proteinDayRecords: [],
            proteinBags: []
        )
    }
}
```

### 4.3 Info.plist Requirements

Add these keys to `Info.plist` to expose the Documents directory in the Files app:

```xml
<key>UIFileSharingEnabled</key>
<true/>
<key>LSSupportsOpeningDocumentsInPlace</key>
<true/>
```

This ensures `gymtracker_data.json` is visible and accessible under **Files → On My iPhone → GymTracker**.

---

## 5. Views

### 5.1 Root: `ContentView`

A `TabView` with three tabs:
1. **Dashboard** (house icon)
2. **Calendar** (calendar icon)
3. **Protein** (flame or leaf icon)
4. **Settings** (gear icon)

```swift
struct ContentView: View {
    @StateObject private var vm = AppViewModel()

    var body: some View {
        TabView {
            DashboardView().tabItem { Label("Dashboard", systemImage: "house.fill") }
            CalendarView().tabItem { Label("Calendar", systemImage: "calendar") }
            ProteinBagListView().tabItem { Label("Protein", systemImage: "flame.fill") }
            SettingsView().tabItem { Label("Settings", systemImage: "gearshape.fill") }
        }
        .environmentObject(vm)
    }
}
```

### 5.2 Calendar View

**State:**
```swift
@State private var displayedMonth: CalendarDate   // Year + month being shown
@State private var selectedDate: CalendarDate?    // Triggers DayDetailSheet
```

**Layout:**
- Month/year header with `<` and `>` navigation buttons
- 7-column grid (S M T W T F S headers)
- Cells for each day of the month, padded with empty cells for leading/trailing days
- Each cell: `CalendarDayCell(date:, vm:)`

**Day Cell Visual Specs:**
```
┌─────────┐
│   15    │  ← Day number, 14pt
│  ● ●    │  ← Attendance dots (user colors)
│  · ·    │  ← Protein micro-dots
└─────────┘
```
- Attendance dot: 6pt diameter circle, user color
- Protein dot: 4pt diameter circle, 50% opacity user color
- Today ring: `RoundedRectangle` stroke, accent color
- Tapping opens `DayDetailSheet` as `.sheet`

**Month Navigation Logic:**
```swift
func previousMonth(_ date: CalendarDate) -> CalendarDate {
    var m = date.month - 1; var y = date.year
    if m < 1 { m = 12; y -= 1 }
    return CalendarDate(year: y, month: m, day: 1)
}
func nextMonth(_ date: CalendarDate) -> CalendarDate { ... }
```

### 5.3 Day Detail Sheet

Presented as `.sheet` with `.presentationDetents([.medium])`.

```
Date: Wednesday, 9 April 2025
─────────────────────────────
ATTENDANCE
  [●] Me          [Toggle]
  [●] Dad         [Toggle]

PROTEIN TODAY
  [●] Me          [Toggle]
  [●] Dad         [Toggle]
─────────────────────────────
             [Done]
```

Toggles call `vm.toggleAttendance(userId:on:)` and `vm.toggleProtein(userId:on:)` directly. No save button needed.

### 5.4 Dashboard View

Stack layout (ScrollView + VStack, spacing 16):

**Plan Summary Card**
```
┌──────────────────────────────┐
│ Individual Plan              │
│ Sessions: 8/12 used          │
│ Remaining: 4  ████░░░░ 33%  │
│                              │
│ Me:   5 used  |  Dad: 3 used │
└──────────────────────────────┘
```
- Progress bar fills green → orange → red as remaining % drops (>50% = green, 20–50% = orange, <20% = red)
- For Shared Pool: show single combined count, no per-user breakdown row

**Today Card**
```
┌──────────────────────────────┐
│ Today · Wed 9 Apr            │
│                              │
│  Me:  ✓ Gym  ✓ Protein       │
│  Dad: ✗ Gym  ✓ Protein       │
│                              │
│         [Log Today]          │
└──────────────────────────────┘
```

**Active Bag Card**
```
┌──────────────────────────────┐
│ Current Protein Bag          │
│ Whey Chocolate 2kg           │
│ Started: 1 Mar · Day 39      │
└──────────────────────────────┘
```

**Recent 7 Days Strip**
- Horizontal `ScrollView` with 7 day mini-cells
- Each cell: abbreviated day label + attendance + protein dots

### 5.5 Protein Bag List View

- `List` of `ProteinBag` items, sorted by start date descending
- Active bags (no end date) appear first with a "Active" badge
- Each row: bag label, start date, duration or "ongoing"
- Swipe-to-delete on rows
- `+` navigation bar button → `ProteinBagFormView`
- Tapping a row → `ProteinBagFormView` in edit mode

**Protein Bag Form:**
- Text field: Bag label (optional, placeholder "e.g. Whey Chocolate 2kg")
- Date picker (wheel style): Start date (required)
- Date picker (wheel style): End date (optional, with a "Still active" toggle to nil it)
- Validation: end date must be > start date if provided
- Save / Cancel buttons

### 5.6 Settings View

`Form`-based view:

```
PLAN CONFIGURATION
  Plan Type        [Individual ▾]
  Total Sessions   [12]

DATA MANAGEMENT
  Export JSON      >
  Restore from File >
  Reset All Data   (destructive)

APP
  Version          1.0.0
```

- "Reset All Data" shows a `confirmationDialog` before proceeding.
- "Restore from File" opens a `fileImporter` with `UTType.json` filter.
- "Export JSON" is a no-op if the file already exists (it always does). Can show a UIActivityViewController to share the file if desired, otherwise just show a success alert confirming location.

---

## 6. Navigation & State Injection

- `AppViewModel` is created once as `@StateObject` in `ContentView` and passed via `.environmentObject(vm)`.
- All child views receive it via `@EnvironmentObject var vm: AppViewModel`.
- No NavigationStack navigation for the main tabs (all tabs are root views).
- Sheet presentation only for `DayDetailSheet` and `ProteinBagFormView`.

---

## 7. JSON Schema

The complete JSON file written to disk:

```json
{
  "schemaVersion": 1,
  "users": [
    { "id": "user_me",  "displayName": "Me",  "colorHex": "#3B82F6" },
    { "id": "user_dad", "displayName": "Dad", "colorHex": "#22C55E" }
  ],
  "planConfig": {
    "planType": "individual",
    "totalSessions": 12
  },
  "attendanceRecords": [
    { "id": "550e8400-...", "userId": "user_me",  "date": { "year": 2025, "month": 4, "day": 9 } },
    { "id": "660e8400-...", "userId": "user_dad", "date": { "year": 2025, "month": 4, "day": 9 } }
  ],
  "proteinDayRecords": [
    { "id": "770e8400-...", "userId": "user_me",  "date": { "year": 2025, "month": 4, "day": 9 }, "consumed": true }
  ],
  "proteinBags": [
    {
      "id": "880e8400-...",
      "label": "Whey Chocolate 2kg",
      "startDate": { "year": 2025, "month": 3, "day": 1 },
      "endDate": null
    }
  ]
}
```

Key points:
- `CalendarDate` serializes as a nested object `{ year, month, day }` — not an ISO string — to avoid any timezone-related date shifting.
- `endDate` is `null` when the bag is still active.
- UUIDs are serialized as lowercase hyphenated strings.

---

## 8. Error Handling

| Location | Error | Handling |
|----------|-------|----------|
| `PersistenceService.load()` | File missing | Return `nil` → `AppViewModel` uses `defaultState()` |
| `PersistenceService.load()` | Decode fails | Return `nil` → same as above, show alert in UI |
| `PersistenceService.save()` | Write fails | Print to console; silently continue (data still in memory) |
| `PersistenceService.loadFromURL()` | Decode fails | Return `nil` → Settings shows "Could not restore. File may be invalid." alert |
| `ProteinBagFormView` | End date ≤ start date | Inline validation Text view; Save button disabled |

On failed load from disk, `AppViewModel` sets a `@Published var loadError: Bool = true` which `ContentView` reads to display a one-time alert:
> "Could not read saved data. A fresh session has been started."

---

## 9. Date & Calendar Utilities (`DateHelpers.swift`)

```swift
// Returns all CalendarDate values in a given month, including leading/trailing
// empty slots to fill the 7-column grid
func calendarGrid(year: Int, month: Int) -> [CalendarDate?]

// Returns the weekday index (0 = Sunday) for the first day of a month
func firstWeekdayOffset(year: Int, month: Int) -> Int

// Returns the number of days in a given month
func daysInMonth(year: Int, month: Int) -> Int

// Formats CalendarDate for display: "Wednesday, 9 April 2025"
func fullDateString(_ date: CalendarDate) -> String

// Short format: "9 Apr"
func shortDateString(_ date: CalendarDate) -> String

// Number of calendar days between two CalendarDates
func daysBetween(_ from: CalendarDate, _ to: CalendarDate) -> Int
```

---

## 10. Styling & Design System

### 10.1 Colors
```swift
extension Color {
    static let userMe  = Color(hex: "#3B82F6")  // Blue
    static let userDad = Color(hex: "#22C55E")  // Green
    static let gymGreen   = Color(hex: "#22C55E")
    static let gymOrange  = Color(hex: "#F59E0B")
    static let gymRed     = Color(hex: "#EF4444")
}
```

### 10.2 Typography
- Title/section headers: `.headline` weight (`.semibold`, 17pt)
- Body: `.body` (17pt regular)
- Secondary labels: `.subheadline` (15pt, `.secondary` color)
- Calendar day number: `.callout` (16pt)
- Calendar indicators: custom 6pt circles

### 10.3 Card Style
```swift
struct CardModifier: ViewModifier {
    func body(content: Content) -> some View {
        content
            .padding(16)
            .background(Color(.secondarySystemBackground))
            .cornerRadius(12)
    }
}
extension View {
    func card() -> some View { modifier(CardModifier()) }
}
```

### 10.4 Session Progress Color Logic
```swift
func progressColor(remaining: Int, total: Int) -> Color {
    let ratio = Double(remaining) / Double(total)
    if ratio > 0.5 { return .gymGreen }
    if ratio > 0.2 { return .gymOrange }
    return .gymRed
}
```

---

## 11. Build & Signing Configuration

- **Bundle ID:** `com.personal.gymtracker` (any valid reverse-DNS identifier)
- **Team:** Personal Team (free provisioning)
- **Signing:** Automatic, "Sign in with Apple ID"
- **Capabilities required:** None (no push, no iCloud, no HealthKit)
- **Privacy strings required:** None
- **`Info.plist` additions:**
  - `UIFileSharingEnabled` = `YES`
  - `LSSupportsOpeningDocumentsInPlace` = `YES`
- **Deployment target:** iOS 16.0
- **Supported devices:** iPhone only (`TARGETED_DEVICE_FAMILY = 1`)
- **Orientations:** Portrait only

---

## 12. Performance Notes

- The `attendanceRecords` and `proteinDayRecords` arrays will grow by at most ~730 entries/year (2 users × 365 days). JSON serialization of this volume is instant (<1ms).
- All ViewModel computed properties are O(n) scans over these arrays. For v1.0 this is negligible. No caching or indexing needed.
- Calendar grid generation (`calendarGrid()`) runs synchronously on the main thread; for a single month it completes in microseconds.
- File writes use `.atomic` option, ensuring no partial writes on crash.
- The entire app state is loaded once at launch into memory and never re-read from disk during a session (disk is write-only during a session).

---

## 13. Testing Checklist (Manual QA)

- [ ] Cold launch with no file → loads default state, empty calendar
- [ ] Toggle attendance on a date → dot appears on calendar, dashboard count updates
- [ ] Toggle attendance off → dot disappears, count decrements
- [ ] Both users attend same day (Shared Pool) → 2 credits consumed
- [ ] Protein toggle on/off → indicator updates on calendar
- [ ] Add protein bag with end date → duration displays correctly
- [ ] Add protein bag without end date → shows "Active" badge
- [ ] Navigate forward/back multiple months → no crashes, correct day offsets
- [ ] Open Files app → gymtracker_data.json visible under On My iPhone > GymTracker
- [ ] Delete and reinstall app → JSON file survives, Settings > Restore from File restores all data
- [ ] Settings > Reset All Data → clears all records, file overwritten
- [ ] Set plan to 12 sessions, log 14 → shows "14/12 used", overflow in red
- [ ] Change plan from Individual to Shared Pool → credits recalculate correctly
- [ ] Enter end date before start date in bag form → save button disabled
