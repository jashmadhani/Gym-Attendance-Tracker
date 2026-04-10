package com.jashmadhani.gymtracker.model

import java.time.LocalDate

data class CalendarDate(
    val year: Int,
    val month: Int,
    val day: Int
) : Comparable<CalendarDate> {

    val asLocalDate: LocalDate
        get() = LocalDate.of(year, month, day)

    override fun compareTo(other: CalendarDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    companion object {
        fun today(): CalendarDate {
            val now = LocalDate.now()
            return CalendarDate(now.year, now.monthValue, now.dayOfMonth)
        }

        fun from(date: LocalDate): CalendarDate {
            return CalendarDate(date.year, date.monthValue, date.dayOfMonth)
        }
    }
}
