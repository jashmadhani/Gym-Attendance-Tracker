package com.jashmadhani.gymtracker.model

data class AppData(
    val schemaVersion: Int = 2,
    val users: List<User> = emptyList(),
    val activeUserId: String? = null,
    val teams: List<Team> = emptyList(),
    val defaultSessionsPerUser: Int = 12,
    val attendanceRecords: List<AttendanceRecord> = emptyList(),
    val proteinDayRecords: List<ProteinDayRecord> = emptyList(),
    val proteinBags: List<ProteinBag> = emptyList()
) {
    companion object {
        fun defaultState() = AppData()
    }
}
