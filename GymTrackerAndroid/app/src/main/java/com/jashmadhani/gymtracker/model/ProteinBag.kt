package com.jashmadhani.gymtracker.model

import java.time.temporal.ChronoUnit
import java.util.UUID

data class ProteinBag(
    val id: String = UUID.randomUUID().toString(),
    val label: String,
    val startDate: CalendarDate,
    val endDate: CalendarDate? = null,
    val isActive: Boolean = true
) {
    val durationDays: Int?
        get() {
            val end = endDate ?: return null
            return ChronoUnit.DAYS.between(startDate.asLocalDate, end.asLocalDate).toInt()
        }
}
