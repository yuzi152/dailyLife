package com.example.dailylife.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/**
 * Thread-safe date/time utilities using java.time (available since API 26).
 * All formatters are immutable and thread-safe by design.
 */
object DateUtils {

    private val zone: ZoneId = ZoneId.systemDefault()

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy年M月d日", Locale.CHINESE)
    private val monthFormatter = DateTimeFormatter.ofPattern("yyyy年M月", Locale.CHINESE)
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val fullFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    // ── LocalDate → epoch-millis conversion ─────────────
    // Named toEpochMillis to avoid conflict with LocalDate.toEpochDay() (built-in, returns days).

    private fun LocalDate.toEpochMillis(): Long =
        atStartOfDay(zone).toInstant().toEpochMilli()

    // ── Public epoch-day helpers ─────────────────────────

    fun toEpochDay(year: Int, month: Int, day: Int): Long =
        LocalDate.of(year, month + 1, day).toEpochMillis()

    fun todayEpochDay(): Long =
        LocalDate.now(zone).toEpochMillis()

    /**
     * 将任意时间戳归一化为该日期在本地时区的午夜毫秒值。
     * Material3 DatePicker 的 selectedDateMillis 返回 UTC 午夜，
     * 需要用此方法转换为本地午夜才能与数据库查询条件匹配。
     */
    fun toLocalEpochDay(epochMillis: Long): Long {
        val date = epochMillisToLocalDate(epochMillis)
        return date.atStartOfDay(zone).toInstant().toEpochMilli()
    }

    private fun epochMillisToLocalDate(epochMillis: Long): LocalDate =
        Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()

    private fun epochMillisToLocalDateTime(epochMillis: Long): LocalDateTime =
        Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDateTime()

    // ── Month helpers ───────────────────────────────────

    fun getMonthRange(epochDay: Long): Pair<Long, Long> {
        val date = epochMillisToLocalDate(epochDay).withDayOfMonth(1)
        val start = date.toEpochMillis()
        val end = date.plusMonths(1).minusDays(1).toEpochMillis()
        return start to end
    }

    fun getDaysInMonth(epochDay: Long): List<Long> {
        val base = epochMillisToLocalDate(epochDay).withDayOfMonth(1)
        val year = base.year
        val month = base.monthValue
        val maxDay = base.lengthOfMonth()
        return (1..maxDay).map { day ->
            LocalDate.of(year, month, day).toEpochMillis()
        }
    }

    fun getCalendarGridDays(year: Int, month: Int): List<Long> {
        val firstDay = LocalDate.of(year, month + 1, 1)
        // dayOfWeek: Monday=1 .. Sunday=7, modulo gives Sunday=0 .. Saturday=6
        val offset = firstDay.dayOfWeek.value % 7

        val daysInMonth = (1..firstDay.lengthOfMonth()).map { day ->
            LocalDate.of(year, month + 1, day).toEpochMillis()
        }

        val result = mutableListOf<Long>()
        // Padding from previous month
        val paddingStart = firstDay.minusDays(offset.toLong())
        for (i in 0 until offset) {
            result.add(paddingStart.plusDays(i.toLong()).toEpochMillis())
        }

        result.addAll(daysInMonth)

        // Pad to complete last week
        var tail = firstDay.plusMonths(1).minusDays(1).plusDays(1)
        while (result.size % 7 != 0) {
            result.add(tail.toEpochMillis())
            tail = tail.plusDays(1)
        }

        return result
    }

    // ── Formatting ───────────────────────────────────────

    fun formatDate(epochDay: Long): String =
        epochMillisToLocalDate(epochDay).format(dateFormatter)

    fun formatMonth(year: Int, month: Int): String =
        LocalDate.of(year, month + 1, 1).format(monthFormatter)

    fun formatWeekday(epochDay: Long): String =
        epochMillisToLocalDate(epochDay).dayOfWeek.getDisplayName(TextStyle.FULL, Locale.CHINESE)

    fun formatTime(epochMillis: Long): String =
        epochMillisToLocalDateTime(epochMillis).format(timeFormatter)

    fun formatFull(epochMillis: Long): String =
        epochMillisToLocalDateTime(epochMillis).format(fullFormatter)

    fun isToday(epochDay: Long): Boolean =
        epochMillisToLocalDate(epochDay) == LocalDate.now(zone)

    fun getYear(epochDay: Long): Int = epochMillisToLocalDate(epochDay).year

    fun getMonth(epochDay: Long): Int =
        epochMillisToLocalDate(epochDay).monthValue - 1  // 0-indexed

    fun getDay(epochDay: Long): Int = epochMillisToLocalDate(epochDay).dayOfMonth

    // ── Week utilities ──────────────────────────────────

    fun getWeekStart(epochDay: Long): Long {
        val date = epochMillisToLocalDate(epochDay)
        val daysFromMonday = date.dayOfWeek.value - 1
        return date.minusDays(daysFromMonday.toLong()).toEpochMillis()
    }

    fun getWeekDays(epochDay: Long): List<Long> {
        val monday = epochMillisToLocalDate(getWeekStart(epochDay))
        return (0..6).map { monday.plusDays(it.toLong()).toEpochMillis() }
    }

    fun getWeekRange(epochDay: Long): Pair<Long, Long> {
        val days = getWeekDays(epochDay)
        return days.first() to days.last()
    }

    fun formatWeekRange(epochDay: Long): String {
        val start = epochMillisToLocalDate(getWeekStart(epochDay))
        val end = start.plusDays(6)
        return "${start.year}年${start.monthValue}月${start.dayOfMonth}日 - ${end.monthValue}月${end.dayOfMonth}日"
    }

    fun getDayOfWeekIndex(epochDay: Long): Int =
        epochMillisToLocalDate(epochDay).dayOfWeek.value - 1  // Monday=0, Sunday=6

    fun shortWeekday(epochDay: Long): String {
        val labels = listOf("一", "二", "三", "四", "五", "六", "日")
        return labels[getDayOfWeekIndex(epochDay)]
    }

    fun dayAndWeekday(epochDay: Long): String {
        val date = epochMillisToLocalDate(epochDay)
        val labels = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
        return "${date.dayOfMonth}\n${labels[getDayOfWeekIndex(epochDay)]}"
    }

    fun timeToFractionalHours(epochMillis: Long): Float {
        val dt = epochMillisToLocalDateTime(epochMillis)
        return dt.hour + dt.minute / 60f
    }
}
