import Foundation

// MARK: - Calendar Grid Generation

/// Returns all CalendarDate values in a given month, including leading/trailing
/// nil slots to fill the 7-column (Sunday–Saturday) grid.
func calendarGrid(year: Int, month: Int) -> [CalendarDate?] {
    let offset = firstWeekdayOffset(year: year, month: month)
    let days = daysInMonth(year: year, month: month)

    var grid: [CalendarDate?] = []

    // Leading empty cells (days from previous month)
    for _ in 0..<offset {
        grid.append(nil)
    }

    // Actual day cells for this month
    for day in 1...days {
        grid.append(CalendarDate(year: year, month: month, day: day))
    }

    // Trailing empty cells to complete the last row
    while grid.count % 7 != 0 {
        grid.append(nil)
    }

    return grid
}

/// Returns the weekday index (0 = Sunday) for the first day of a given month.
func firstWeekdayOffset(year: Int, month: Int) -> Int {
    var components = DateComponents()
    components.year = year
    components.month = month
    components.day = 1
    guard let date = Calendar.current.date(from: components) else { return 0 }
    // Calendar.weekday: Sunday = 1, Monday = 2, ..., Saturday = 7
    let weekday = Calendar.current.component(.weekday, from: date)
    return weekday - 1  // Convert to 0-indexed (Sunday = 0)
}

/// Returns the number of days in a given month.
func daysInMonth(year: Int, month: Int) -> Int {
    var components = DateComponents()
    components.year = year
    components.month = month
    guard let date = Calendar.current.date(from: components),
          let range = Calendar.current.range(of: .day, in: .month, for: date) else { return 30 }
    return range.count
}

// MARK: - Date Formatting

/// Full display format: "Wednesday, 9 April 2025"
func fullDateString(_ date: CalendarDate) -> String {
    let formatter = DateFormatter()
    formatter.dateFormat = "EEEE, d MMMM yyyy"
    return formatter.string(from: date.asDate)
}

/// Short display format: "9 Apr"
func shortDateString(_ date: CalendarDate) -> String {
    let formatter = DateFormatter()
    formatter.dateFormat = "d MMM"
    return formatter.string(from: date.asDate)
}

// MARK: - Date Arithmetic

/// Returns the number of calendar days between two CalendarDates.
func daysBetween(_ from: CalendarDate, _ to: CalendarDate) -> Int {
    let calendar = Calendar.current
    let components = calendar.dateComponents([.day], from: from.asDate, to: to.asDate)
    return components.day ?? 0
}
