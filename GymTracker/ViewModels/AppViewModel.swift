import Foundation
import SwiftUI

/// Single source of truth for all app state (v2).
/// Supports dynamic users, teams, and per-user/per-team session tracking.
@MainActor
final class AppViewModel: ObservableObject {
    @Published var appData: AppData
    @Published var loadError: Bool = false
    private let persistence = PersistenceService()

    init() {
        if let loaded = persistence.load() {
            self.appData = loaded
        } else {
            self.appData = AppData.defaultState()
            if FileManager.default.fileExists(atPath: persistence.fileURL.path) {
                self.loadError = true
            }
        }
    }

    // MARK: - Active User

    /// The currently logged-in user profile.
    var activeUser: User? {
        guard let id = appData.activeUserId else { return nil }
        return appData.users.first { $0.id == id }
    }

    /// Sets the active user and persists.
    func setActiveUser(_ userId: UUID) {
        appData.activeUserId = userId
        persist()
    }

    /// Logs out the current user (shows user picker).
    func logout() {
        appData.activeUserId = nil
        persist()
    }

    // MARK: - User Management

    /// Creates a new user profile and returns it.
    @discardableResult
    func addUser(name: String, colorHex: String) -> User {
        let user = User(id: UUID(), displayName: name, colorHex: colorHex)
        appData.users.append(user)
        // Auto-set as active if this is the first user
        if appData.activeUserId == nil {
            appData.activeUserId = user.id
        }
        persist()
        return user
    }

    func updateUser(_ user: User) {
        guard let index = appData.users.firstIndex(where: { $0.id == user.id }) else { return }
        appData.users[index] = user
        persist()
    }

    /// Deletes a user and all their associated records. Also removes them from any teams.
    func deleteUser(id: UUID) {
        appData.users.removeAll { $0.id == id }
        appData.attendanceRecords.removeAll { $0.userId == id }
        appData.proteinDayRecords.removeAll { $0.userId == id }
        // Remove from teams
        for i in appData.teams.indices {
            appData.teams[i].memberUserIds.removeAll { $0 == id }
        }
        // Remove teams that now have fewer than 2 members
        appData.teams.removeAll { $0.memberUserIds.count < 2 }
        // Reset active user if the deleted user was active
        if appData.activeUserId == id {
            appData.activeUserId = appData.users.first?.id
        }
        persist()
    }

    // MARK: - Team Management

    /// Returns the team a user belongs to, if any.
    func team(for userId: UUID) -> Team? {
        appData.teams.first { $0.memberUserIds.contains(userId) }
    }

    func createTeam(name: String, memberIds: [UUID], totalSessions: Int) {
        let team = Team(id: UUID(), name: name, memberUserIds: memberIds, totalSessions: totalSessions)
        appData.teams.append(team)
        persist()
    }

    func updateTeam(_ team: Team) {
        guard let index = appData.teams.firstIndex(where: { $0.id == team.id }) else { return }
        appData.teams[index] = team
        persist()
    }

    func deleteTeam(id: UUID) {
        appData.teams.removeAll { $0.id == id }
        persist()
    }

    // MARK: - Session Computations

    /// Number of sessions a specific user has attended.
    func sessionsUsed(for userId: UUID) -> Int {
        appData.attendanceRecords.filter { $0.userId == userId }.count
    }

    /// Combined sessions used by all members of a team.
    func teamSessionsUsed(for team: Team) -> Int {
        appData.attendanceRecords.filter { team.memberUserIds.contains($0.userId) }.count
    }

    /// The session limit for a user: team total if in a team, else defaultSessionsPerUser.
    func sessionsLimit(for userId: UUID) -> Int {
        if let team = team(for: userId) {
            return team.totalSessions
        }
        return appData.defaultSessionsPerUser
    }

    /// Remaining sessions for a user (accounting for team if applicable).
    func sessionsRemaining(for userId: UUID) -> Int {
        if let team = team(for: userId) {
            return max(0, team.totalSessions - teamSessionsUsed(for: team))
        }
        return max(0, appData.defaultSessionsPerUser - sessionsUsed(for: userId))
    }

    /// Total used sessions for display (team-combined or individual).
    func totalUsedForDisplay(userId: UUID) -> Int {
        if let team = team(for: userId) {
            return teamSessionsUsed(for: team)
        }
        return sessionsUsed(for: userId)
    }

    /// Whether a user (or their team) has exceeded the session limit.
    func isOverflow(for userId: UUID) -> Bool {
        if let team = team(for: userId) {
            return teamSessionsUsed(for: team) > team.totalSessions
        }
        return sessionsUsed(for: userId) > appData.defaultSessionsPerUser
    }

    // MARK: - Attendance

    func isAttending(userId: UUID, on date: CalendarDate) -> Bool {
        appData.attendanceRecords.contains { $0.userId == userId && $0.date == date }
    }

    func toggleAttendance(userId: UUID, on date: CalendarDate) {
        if let index = appData.attendanceRecords.firstIndex(where: { $0.userId == userId && $0.date == date }) {
            appData.attendanceRecords.remove(at: index)
        } else {
            appData.attendanceRecords.append(
                AttendanceRecord(id: UUID(), userId: userId, date: date)
            )
        }
        persist()
    }

    // MARK: - Protein

    func isProteinConsumed(userId: UUID, on date: CalendarDate) -> Bool {
        appData.proteinDayRecords.contains { $0.userId == userId && $0.date == date && $0.consumed }
    }

    func toggleProtein(userId: UUID, on date: CalendarDate) {
        if let index = appData.proteinDayRecords.firstIndex(where: { $0.userId == userId && $0.date == date }) {
            appData.proteinDayRecords.remove(at: index)
        } else {
            appData.proteinDayRecords.append(
                ProteinDayRecord(id: UUID(), userId: userId, date: date, consumed: true)
            )
        }
        persist()
    }

    /// Users who attended on a given date (for calendar indicators).
    func attendingUsers(on date: CalendarDate) -> [User] {
        let attendingIds = Set(
            appData.attendanceRecords.filter { $0.date == date }.map { $0.userId }
        )
        return appData.users.filter { attendingIds.contains($0.id) }
    }

    /// Users who consumed protein on a given date (for calendar indicators).
    func proteinUsers(on date: CalendarDate) -> [User] {
        let proteinIds = Set(
            appData.proteinDayRecords.filter { $0.date == date && $0.consumed }.map { $0.userId }
        )
        return appData.users.filter { proteinIds.contains($0.id) }
    }

    // MARK: - Protein Bags

    var activeBag: ProteinBag? {
        appData.proteinBags
            .filter { $0.isActive }
            .sorted { $0.startDate > $1.startDate }
            .first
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

    // MARK: - Settings

    func updateDefaultSessions(_ count: Int) {
        appData.defaultSessionsPerUser = count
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

    func restoreFromFile(url: URL) -> Bool {
        if let data = persistence.loadFromURL(url) {
            appData = data
            persist()
            return true
        }
        return false
    }

    /// URL to the data file on disk (for share sheet export).
    var dataFileURL: URL {
        persistence.fileURL
    }

    private func persist() {
        persistence.save(appData)
    }
}
