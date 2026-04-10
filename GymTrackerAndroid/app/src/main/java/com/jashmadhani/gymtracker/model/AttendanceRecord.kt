package com.jashmadhani.gymtracker.model

import java.util.UUID

data class AttendanceRecord(
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val date: CalendarDate
)
