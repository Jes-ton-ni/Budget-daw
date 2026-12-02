package com.seatech.mybudgettracker.utils

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {
    private val zone: ZoneId get() = ZoneId.systemDefault()

    fun startOfDay(millis: Long): Long =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDate().atStartOfDay(zone).toInstant().toEpochMilli()

    fun endOfDay(millis: Long): Long =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDate().plusDays(1)
            .atStartOfDay(zone).toInstant().toEpochMilli() - 1

    fun startOfMonth(year: Int, month: Int): Long =
        YearMonth.of(year, month).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()

    fun endOfMonth(year: Int, month: Int): Long =
        YearMonth.of(year, month).atEndOfMonth().atTime(23, 59, 59, 999_000_000)
            .atZone(zone).toInstant().toEpochMilli()

    fun monthRange(year: Int, month: Int): LongRange = startOfMonth(year, month)..endOfMonth(year, month)

    fun yearRange(year: Int): LongRange = startOfMonth(year, 1)..endOfMonth(year, 12)

    fun yearMonthOf(millis: Long): YearMonth =
        YearMonth.from(Instant.ofEpochMilli(millis).atZone(zone).toLocalDate())

    fun localDateOf(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()

    fun dayKey(millis: Long): String =
        localDateOf(millis).format(DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US))

    fun monthKey(year: Int, month: Int): String = "%04d-%02d".format(year, month)

    fun formatDate(millis: Long): String =
        localDateOf(millis).format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US))

    fun formatShortDate(millis: Long): String =
        localDateOf(millis).format(DateTimeFormatter.ofPattern("MMM d", Locale.US))

    fun formatDateTime(millis: Long): String =
        LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), zone)
            .format(DateTimeFormatter.ofPattern("MMM d, yyyy • h:mm a", Locale.US))

    fun formatTime(millis: Long): String =
        LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), zone)
            .format(DateTimeFormatter.ofPattern("h:mm a", Locale.US))

    fun monthName(year: Int, month: Int): String =
        YearMonth.of(year, month).format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US))
}
