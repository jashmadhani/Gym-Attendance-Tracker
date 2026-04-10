import Foundation

/// A team of users who share a combined session pool.
/// All team members' attendance draws from the same total.
struct Team: Codable, Identifiable, Equatable {
    let id: UUID
    var name: String              // e.g. "Me & Dad"
    var memberUserIds: [UUID]     // Users in this team
    var totalSessions: Int        // Shared pool (default 12)
}
