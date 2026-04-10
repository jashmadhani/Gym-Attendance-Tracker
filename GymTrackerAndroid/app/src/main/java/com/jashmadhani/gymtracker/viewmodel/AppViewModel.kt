package com.jashmadhani.gymtracker.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import com.jashmadhani.gymtracker.model.*
import com.jashmadhani.gymtracker.service.PersistenceService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val persistence = PersistenceService(application)

    private val _appData = MutableStateFlow(AppData.defaultState())
    val appData: StateFlow<AppData> = _appData.asStateFlow()

    private val _loadError = MutableStateFlow(false)
    val loadError: StateFlow<Boolean> = _loadError.asStateFlow()

    init {
        val loaded = persistence.load()
        if (loaded != null) {
            _appData.value = loaded
        } else {
            _appData.value = AppData.defaultState()
            if (persistence.dataFile.exists()) {
                _loadError.value = true
            }
        }
    }

    fun dismissLoadError() { _loadError.value = false }

    // MARK: - Active User

    val activeUser: User?
        get() {
            val id = _appData.value.activeUserId ?: return null
            return _appData.value.users.find { it.id == id }
        }

    fun setActiveUser(userId: String) {
        update { copy(activeUserId = userId) }
    }

    fun logout() {
        update { copy(activeUserId = null) }
    }

    // MARK: - User Management

    fun addUser(name: String, colorHex: String): User {
        val user = User(displayName = name, colorHex = colorHex)
        update {
            copy(
                users = users + user,
                activeUserId = activeUserId ?: user.id
            )
        }
        return user
    }

    fun updateUser(user: User) {
        update { copy(users = users.map { if (it.id == user.id) user else it }) }
    }

    fun deleteUser(userId: String) {
        update {
            copy(
                users = users.filter { it.id != userId },
                attendanceRecords = attendanceRecords.filter { it.userId != userId },
                proteinDayRecords = proteinDayRecords.filter { it.userId != userId },
                teams = teams.map { t ->
                    t.copy(memberUserIds = t.memberUserIds.filter { it != userId })
                }.filter { it.memberUserIds.size >= 2 },
                activeUserId = if (activeUserId == userId)
                    users.firstOrNull { it.id != userId }?.id else activeUserId
            )
        }
    }

    // MARK: - Team Management

    fun teamForUser(userId: String): Team? {
        return _appData.value.teams.find { userId in it.memberUserIds }
    }

    fun createTeam(name: String, memberIds: List<String>, totalSessions: Int) {
        val team = Team(name = name, memberUserIds = memberIds, totalSessions = totalSessions)
        update { copy(teams = teams + team) }
    }

    fun updateTeam(team: Team) {
        update { copy(teams = teams.map { if (it.id == team.id) team else it }) }
    }

    fun deleteTeam(teamId: String) {
        update { copy(teams = teams.filter { it.id != teamId }) }
    }

    // MARK: - Session Computations

    fun sessionsUsed(userId: String): Int =
        _appData.value.attendanceRecords.count { it.userId == userId }

    fun teamSessionsUsed(team: Team): Int =
        _appData.value.attendanceRecords.count { it.userId in team.memberUserIds }

    fun sessionsLimit(userId: String): Int =
        teamForUser(userId)?.totalSessions ?: _appData.value.defaultSessionsPerUser

    fun sessionsRemaining(userId: String): Int {
        val team = teamForUser(userId)
        return if (team != null) maxOf(0, team.totalSessions - teamSessionsUsed(team))
        else maxOf(0, _appData.value.defaultSessionsPerUser - sessionsUsed(userId))
    }

    fun totalUsedForDisplay(userId: String): Int {
        val team = teamForUser(userId)
        return if (team != null) teamSessionsUsed(team) else sessionsUsed(userId)
    }

    fun isOverflow(userId: String): Boolean {
        val team = teamForUser(userId)
        return if (team != null) teamSessionsUsed(team) > team.totalSessions
        else sessionsUsed(userId) > _appData.value.defaultSessionsPerUser
    }

    // MARK: - Attendance

    fun isAttending(userId: String, date: CalendarDate): Boolean =
        _appData.value.attendanceRecords.any { it.userId == userId && it.date == date }

    fun toggleAttendance(userId: String, date: CalendarDate) {
        val idx = _appData.value.attendanceRecords.indexOfFirst {
            it.userId == userId && it.date == date
        }
        if (idx >= 0) {
            update { copy(attendanceRecords = attendanceRecords.filterIndexed { i, _ -> i != idx }) }
        } else {
            update { copy(attendanceRecords = attendanceRecords + AttendanceRecord(userId = userId, date = date)) }
        }
    }

    // MARK: - Protein

    fun isProteinConsumed(userId: String, date: CalendarDate): Boolean =
        _appData.value.proteinDayRecords.any { it.userId == userId && it.date == date && it.consumed }

    fun toggleProtein(userId: String, date: CalendarDate) {
        val idx = _appData.value.proteinDayRecords.indexOfFirst {
            it.userId == userId && it.date == date
        }
        if (idx >= 0) {
            update { copy(proteinDayRecords = proteinDayRecords.filterIndexed { i, _ -> i != idx }) }
        } else {
            update { copy(proteinDayRecords = proteinDayRecords + ProteinDayRecord(userId = userId, date = date)) }
        }
    }

    // MARK: - Protein Bags

    val activeBag: ProteinBag?
        get() = _appData.value.proteinBags
            .filter { it.isActive }
            .sortedByDescending { it.startDate }
            .firstOrNull()

    fun addProteinBag(bag: ProteinBag) {
        update { copy(proteinBags = proteinBags + bag) }
    }

    fun updateProteinBag(bag: ProteinBag) {
        update { copy(proteinBags = proteinBags.map { if (it.id == bag.id) bag else it }) }
    }

    fun deleteProteinBag(bagId: String) {
        update { copy(proteinBags = proteinBags.filter { it.id != bagId }) }
    }

    // MARK: - Settings

    fun updateDefaultSessions(count: Int) {
        update { copy(defaultSessionsPerUser = count) }
    }

    fun resetAllData() {
        _appData.value = AppData.defaultState()
        persistence.save(_appData.value)
    }

    fun restoreFromUri(uri: Uri): Boolean {
        val data = persistence.loadFromUri(uri) ?: return false
        _appData.value = data
        persistence.save(data)
        return true
    }

    fun exportJson(): String = persistence.exportJson()

    private fun update(block: AppData.() -> AppData) {
        _appData.value = _appData.value.block()
        persistence.save(_appData.value)
    }
}
