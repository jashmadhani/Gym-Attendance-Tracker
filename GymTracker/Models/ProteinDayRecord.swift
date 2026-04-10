import Foundation

/// Daily protein consumption toggle for a single user.
/// Record existence implies consumed = true; deletion = not consumed.
struct ProteinDayRecord: Codable, Identifiable, Equatable {
    let id: UUID
    let userId: UUID         // References User.id (changed from String in v2)
    let date: CalendarDate
    var consumed: Bool
}
