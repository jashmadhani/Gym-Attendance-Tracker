import Foundation

/// A timezone-safe, date-only type to avoid the pitfalls of Foundation's `Date`.
/// Serializes as `{ "year": 2025, "month": 4, "day": 9 }` — never an ISO string.
struct CalendarDate: Codable, Hashable, Equatable, Comparable, Identifiable {
    let year: Int
    let month: Int   // 1–12
    let day: Int     // 1–31

    var id: String { "\(year)-\(month)-\(day)" }

    /// Returns today's date using the device's current calendar.
    static func today() -> CalendarDate {
        let c = Calendar.current
        let d = Date()
        return CalendarDate(
            year: c.component(.year, from: d),
            month: c.component(.month, from: d),
            day: c.component(.day, from: d)
        )
    }

    /// Converts to Foundation `Date` (midnight, current calendar).
    var asDate: Date {
        var components = DateComponents()
        components.year = year
        components.month = month
        components.day = day
        return Calendar.current.date(from: components)!
    }

    static func < (lhs: CalendarDate, rhs: CalendarDate) -> Bool {
        if lhs.year != rhs.year { return lhs.year < rhs.year }
        if lhs.month != rhs.month { return lhs.month < rhs.month }
        return lhs.day < rhs.day
    }
}
