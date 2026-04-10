import Foundation

/// The single serializable container for the entire app state (v2).
/// Read from and written to `gymtracker_data.json` on every mutation.
struct AppData: Codable {
    var schemaVersion: Int = 2
    var users: [User]
    var activeUserId: UUID?
    var teams: [Team]
    var defaultSessionsPerUser: Int = 12
    var attendanceRecords: [AttendanceRecord]
    var proteinDayRecords: [ProteinDayRecord]
    var proteinBags: [ProteinBag]

    /// Factory for a fresh, empty v2 state (no users, no teams).
    static func defaultState() -> AppData {
        AppData(
            schemaVersion: 2,
            users: [],
            activeUserId: nil,
            teams: [],
            defaultSessionsPerUser: 12,
            attendanceRecords: [],
            proteinDayRecords: [],
            proteinBags: []
        )
    }
}
