package com.shidongliang.hourlywage

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

/** 单条工时记录，字段和 iOS 版一一对应 */
data class WorkRecord(
    val id: String = UUID.randomUUID().toString(),
    val dateKey: String,
    val startMinutes: Int,
    val endMinutes: Int,
    val breakMinutes: Int,
    val rate: Double,
    val note: String = ""
) {
    /** 在岗分钟，下班早于上班按跨夜算 */
    val spanMinutes: Int
        get() {
            val span = endMinutes - startMinutes
            return if (span <= 0) span + 24 * 60 else span
        }

    val workMinutes: Int get() = maxOf(0, spanMinutes - breakMinutes)
    val hours: Double get() = workMinutes / 60.0
    val wage: Double get() = Math.round(hours * rate * 100) / 100.0
    val isOvernight: Boolean get() = endMinutes < startMinutes
    val startText: String get() = fmtTime(startMinutes)
    val endText: String get() = fmtTime(endMinutes)

    companion object {
        fun fmtTime(minutes: Int): String {
            val m = ((minutes % 1440) + 1440) % 1440
            return String.format(Locale.US, "%02d:%02d", m / 60, m % 60)
        }
    }
}

data class DayGroup(
    val dateKey: String,
    val records: List<WorkRecord>
) {
    val totalMinutes: Int get() = records.sumOf { it.workMinutes }
    val totalWage: Double get() = records.sumOf { it.wage }
    val breakMinutes: Int get() = records.sumOf { it.breakMinutes }
    val firstStart: Int? get() = records.minOfOrNull { it.startMinutes }
    val lastEnd: Int? get() = records.maxOfOrNull { it.startMinutes + it.spanMinutes }
}

object Fmt {
    fun plainMoney(v: Double): String = String.format(Locale.US, "%.2f", v)
    fun money(v: Double): String = "¥" + plainMoney(v)

    /** 480 -> "8"，510 -> "8.5" */
    fun hours(minutes: Int): String {
        var text = String.format(Locale.US, "%.2f", minutes / 60.0)
        if (text.contains(".")) {
            while (text.endsWith("0")) text = text.dropLast(1)
            if (text.endsWith(".")) text = text.dropLast(1)
        }
        return text
    }
}

object DateKit {
    private val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val labelFmt = SimpleDateFormat("M月d日 EEEE", Locale.CHINA)

    fun todayKey(): String = keyFmt.format(Date())

    fun calendar(key: String): Calendar = Calendar.getInstance().apply {
        time = keyFmt.parse(key) ?: Date()
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    fun keyOf(calendar: Calendar): String = keyFmt.format(calendar.time)

    fun monthOf(key: String): String = key.substring(0, 7)

    fun currentMonth(): String = monthOf(todayKey())

    fun addDays(key: String, delta: Int): String {
        val c = calendar(key)
        c.add(Calendar.DAY_OF_MONTH, delta)
        return keyOf(c)
    }

    fun addMonths(month: String, delta: Int): String {
        val c = calendar(month + "-01")
        c.add(Calendar.MONTH, delta)
        return keyOf(c).substring(0, 7)
    }

    fun monthLabel(month: String): String = "${month.substring(0, 4)} 年 ${month.substring(5).toInt()} 月"

    fun shortMonth(month: String): String = "${month.substring(5).toInt()} 月"

    fun dayLabel(key: String): String = labelFmt.format(calendar(key).time)

    fun dayNumber(key: String): Int = calendar(key).get(Calendar.DAY_OF_MONTH)

    fun daysInMonth(month: String): Int = calendar(month + "-01").getActualMaximum(Calendar.DAY_OF_MONTH)

    /** 本月 1 号是周几，0 = 周日，和系统日历一致 */
    fun leadingBlanks(month: String): Int = calendar(month + "-01").get(Calendar.DAY_OF_WEEK) - 1

    fun dateInMonth(month: String, day: Int): String = String.format(Locale.US, "%s-%02d", month, day)

    val weekHeader = listOf("日", "一", "二", "三", "四", "五", "六")
}
