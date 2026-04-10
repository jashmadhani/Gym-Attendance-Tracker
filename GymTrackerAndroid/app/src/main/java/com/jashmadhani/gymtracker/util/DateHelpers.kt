package com.jashmadhani.gymtracker.util

import com.jashmadhani.gymtracker.model.CalendarDate
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

fun generateCalendarGrid(year: Int, month: Int): List<CalendarDate?> {
    val yearMonth = YearMonth.of(year, month)
    val firstDay = yearMonth.atDay(1)
    val daysInMonth = yearMonth.lengthOfMonth()

    // dayOfWeek: Monday=1..Sunday=7 → convert to Sunday=0 start
    val firstDayOfWeek = firstDay.dayOfWeek.value % 7

    val grid = mutableListOf<CalendarDate?>()
    repeat(firstDayOfWeek) { grid.add(null) }
    for (day in 1..daysInMonth) {
        grid.add(CalendarDate(year, month, day))
    }
    while (grid.size % 7 != 0) { grid.add(null) }
    return grid
}

fun fullDateString(date: CalendarDate): String {
    val formatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")
    return date.asLocalDate.format(formatter)
}

fun shortDateString(date: CalendarDate): String {
    val formatter = DateTimeFormatter.ofPattern("d MMM yyyy")
    return date.asLocalDate.format(formatter)
}

fun daysBetween(from: CalendarDate, to: CalendarDate): Int {
    return ChronoUnit.DAYS.between(from.asLocalDate, to.asLocalDate).toInt()
}

fun dayAbbreviation(date: CalendarDate): String {
    val formatter = DateTimeFormatter.ofPattern("EEE")
    return date.asLocalDate.format(formatter)
}

fun recentDays(count: Int = 7): List<CalendarDate> {
    val today = LocalDate.now()
    return (count - 1 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong())
        CalendarDate.from(date)
    }
}

fun monthName(month: Int): String {
    return java.time.Month.of(month).name.lowercase()
        .replaceFirstChar { it.uppercase() }
}
