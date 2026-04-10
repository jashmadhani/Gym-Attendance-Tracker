import Foundation

/// Tracks the lifecycle of a protein bag — from opening to finishing.
struct ProteinBag: Codable, Identifiable, Equatable {
    let id: UUID
    var label: String            // Optional user-entered name, e.g. "Whey Choc 2kg"
    var startDate: CalendarDate
    var endDate: CalendarDate?   // nil = still active

    /// Whether this bag is still in use (no end date set).
    var isActive: Bool {
        endDate == nil
    }

    /// Number of calendar days the bag lasted; nil if still active.
    var durationDays: Int? {
        guard let end = endDate else { return nil }
        return daysBetween(startDate, end)
    }
}
