package com.diandian.bookkeeping.core.common

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.TemporalAdjusters

object DateUtils {

    private val zone: ZoneId = ZoneId.systemDefault()

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val supportedDateTimeFormatters = listOf(
        dateTimeFormatter,
        DateTimeFormatter.ofPattern("yyyy-M-d H:m"),
        DateTimeFormatter.ofPattern("yyyy/M/d H:m"),
    )
    private val supportedDateFormatters = listOf(
        dateFormatter,
        DateTimeFormatter.ofPattern("yyyy-M-d"),
        DateTimeFormatter.ofPattern("yyyy/M/d"),
    )

    private val weekDayNames = mapOf(
        DayOfWeek.MONDAY to "周一",
        DayOfWeek.TUESDAY to "周二",
        DayOfWeek.WEDNESDAY to "周三",
        DayOfWeek.THURSDAY to "周四",
        DayOfWeek.FRIDAY to "周五",
        DayOfWeek.SATURDAY to "周六",
        DayOfWeek.SUNDAY to "周日",
    )

    /**
     * Formats a timestamp to "2026-03-09".
     */
    fun formatDate(timestamp: Long): String {
        val localDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        return localDate.format(dateFormatter)
    }

    /**
     * Formats a timestamp to "2026-03-09 14:30".
     */
    fun formatDateTime(timestamp: Long): String {
        val localDateTime = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDateTime()
        return localDateTime.format(dateTimeFormatter)
    }

    fun formatTime(timestamp: Long): String {
        val localTime = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalTime()
        return localTime.format(timeFormatter)
    }

    /**
     * Formats a timestamp to "3月9日".
     */
    fun formatMonthDay(timestamp: Long): String {
        val localDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        return "${localDate.monthValue}月${localDate.dayOfMonth}日"
    }

    /**
     * Formats a timestamp to Chinese weekday: "周一", "周二", etc.
     */
    fun formatWeekDay(timestamp: Long): String {
        val dayOfWeek = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate().dayOfWeek
        return weekDayNames[dayOfWeek] ?: ""
    }

    /**
     * Returns the start-of-month timestamp (00:00:00.000 on the 1st) for the given timestamp.
     */
    fun getMonthStart(timestamp: Long): Long {
        val localDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        val firstDay = localDate.with(TemporalAdjusters.firstDayOfMonth())
        return firstDay.atStartOfDay(zone).toInstant().toEpochMilli()
    }

    /**
     * Returns the end-of-month timestamp (23:59:59.999 on the last day) for the given timestamp.
     */
    fun getMonthEnd(timestamp: Long): Long {
        val localDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        val lastDay = localDate.with(TemporalAdjusters.lastDayOfMonth())
        return lastDay.atTime(LocalTime.MAX).atZone(zone).toInstant().toEpochMilli()
    }

    /**
     * Returns the start-of-day timestamp (00:00:00.000) for the given timestamp.
     */
    fun getDayStart(timestamp: Long): Long {
        val localDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        return localDate.atStartOfDay(zone).toInstant().toEpochMilli()
    }

    /**
     * Returns true if two timestamps fall on the same calendar day.
     */
    fun isSameDay(t1: Long, t2: Long): Boolean {
        val date1 = Instant.ofEpochMilli(t1).atZone(zone).toLocalDate()
        val date2 = Instant.ofEpochMilli(t2).atZone(zone).toLocalDate()
        return date1 == date2
    }

    fun getPreviousMonth(timestamp: Long): Long {
        val localDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        val previousMonth = localDate.minusMonths(1).withDayOfMonth(1)
        return previousMonth.atStartOfDay(zone).toInstant().toEpochMilli()
    }

    fun getNextMonth(timestamp: Long): Long {
        val localDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        val nextMonth = localDate.plusMonths(1).withDayOfMonth(1)
        return nextMonth.atStartOfDay(zone).toInstant().toEpochMilli()
    }

    fun formatYearMonth(timestamp: Long): String {
        val localDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        return "${localDate.year}年${localDate.monthValue}月"
    }

    fun getYearStart(timestamp: Long): Long {
        val localDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        val firstDay = localDate.with(TemporalAdjusters.firstDayOfYear())
        return firstDay.atStartOfDay(zone).toInstant().toEpochMilli()
    }

    fun getYearEnd(timestamp: Long): Long {
        val localDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        val lastDay = localDate.with(TemporalAdjusters.lastDayOfYear())
        return lastDay.atTime(LocalTime.MAX).atZone(zone).toInstant().toEpochMilli()
    }

    fun formatYear(timestamp: Long): String {
        val localDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        return "${localDate.year}年"
    }

    fun getPreviousYear(timestamp: Long): Long {
        val localDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        val prevYear = localDate.minusYears(1).withDayOfYear(1)
        return prevYear.atStartOfDay(zone).toInstant().toEpochMilli()
    }

    fun getNextYear(timestamp: Long): Long {
        val localDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        val nextYear = localDate.plusYears(1).withDayOfYear(1)
        return nextYear.atStartOfDay(zone).toInstant().toEpochMilli()
    }

    fun getDaysInMonth(timestamp: Long): Int {
        val localDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        return localDate.lengthOfMonth()
    }

    fun getHour(timestamp: Long): Int =
        Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDateTime().hour

    fun getMinute(timestamp: Long): Int =
        Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDateTime().minute

    fun mergeDate(currentTimestamp: Long, selectedDateMillis: Long): Long {
        val currentDateTime = Instant.ofEpochMilli(currentTimestamp).atZone(zone).toLocalDateTime()
        val selectedDate = Instant.ofEpochMilli(selectedDateMillis)
            .atZone(ZoneId.of("UTC"))
            .toLocalDate()
        return LocalDateTime.of(selectedDate, currentDateTime.toLocalTime())
            .atZone(zone)
            .toInstant()
            .toEpochMilli()
    }

    fun mergeTime(currentTimestamp: Long, hour: Int, minute: Int): Long {
        val currentDate = Instant.ofEpochMilli(currentTimestamp).atZone(zone).toLocalDate()
        return LocalDateTime.of(currentDate, LocalTime.of(hour, minute))
            .atZone(zone)
            .toInstant()
            .toEpochMilli()
    }

    fun parseDateTime(dateTimeStr: String): Long? {
        val normalized = dateTimeStr.trim()

        supportedDateTimeFormatters.forEach { formatter ->
            try {
                return LocalDateTime.parse(normalized, formatter)
                    .atZone(zone)
                    .toInstant()
                    .toEpochMilli()
            } catch (_: DateTimeParseException) {
                // Try the next supported import format.
            }
        }

        supportedDateFormatters.forEach { formatter ->
            try {
                return LocalDate.parse(normalized, formatter)
                    .atStartOfDay(zone)
                    .toInstant()
                    .toEpochMilli()
            } catch (_: DateTimeParseException) {
                // Try the next supported import format.
            }
        }

        return null
    }
}
