import Foundation

/// One attendance entry per user per calendar date.
/// If both users attend on the same day, two separate records exist.
struct AttendanceRecord: Codable, Identifiable, Equatable {
    let id: UUID
    let userId: UUID         // References User.id (changed from String in v2)
    let date: CalendarDate
}
