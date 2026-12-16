package com.borndays.widget.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class LunarDate(
    val year: Int,
    val month: Int,
    val day: Int,
    val isLeapMonth: Boolean = false
) {
    fun monthLabel(): String {
        val base = MONTH_NAMES.getOrElse(month - 1) { "${month}月" }
        return if (isLeapMonth) "闰$base" else base
    }

    fun dayLabel(): String = DAY_NAMES.getOrElse(day - 1) { "${day}日" }

    fun shortLabel(): String = "${monthLabel()}${dayLabel()}"

    fun fullLabel(): String = "${year}年${monthLabel()}${dayLabel()}"

    companion object {
        private val MONTH_NAMES = listOf(
            "正月", "二月", "三月", "四月", "五月", "六月",
            "七月", "八月", "九月", "十月", "冬月", "腊月"
        )
        private val DAY_NAMES = listOf(
            "初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
            "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
            "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十"
        )
    }
}

/**
 * Pure-Kotlin astronomical Chinese Lunar Calendar (1900–2100), cross-verified against
 * ICU/Apple ChineseCalendar. Zero Android dependencies for fast JVM unit testing.
 */
object ChineseLunarCalendar {
    const val MIN_YEAR = 1900
    const val MAX_YEAR = 2100

    private val BASE_SOLAR_DATE: LocalDate = LocalDate.of(1900, 1, 31)

    // Bit layout per year (1900..2100):
    // bits 0..3  : leap month number (0 if none, 1..12)
    // bit 16     : leap month length (1 = 30 days, 0 = 29 days)
    // bits 4..15 : months 1..12 length (bit (16 - month): 1 = 30 days, 0 = 29 days)
    private val LUNAR_INFO = intArrayOf(
        0x04bd8, 0x04ae0, 0x0a570, 0x054d5, 0x0d260, 0x0d950, 0x16554, 0x056a0, 0x09ad0, 0x055d2,
        0x04ae0, 0x0a5b6, 0x0a4d0, 0x0d250, 0x1d295, 0x0b550, 0x056a0, 0x0ada2, 0x095b0, 0x14977,
        0x049b0, 0x0a4b0, 0x0b4b5, 0x06a50, 0x06d40, 0x1ab54, 0x02b60, 0x09570, 0x052f2, 0x04970,
        0x06566, 0x0d4a0, 0x0ea50, 0x16a95, 0x05ad0, 0x02b60, 0x186e3, 0x092e0, 0x1c8d7, 0x0c950,
        0x0d4a0, 0x1d8a6, 0x0b550, 0x056a0, 0x1a5b4, 0x025d0, 0x092d0, 0x0d2b2, 0x0a950, 0x0b557,
        0x06ca0, 0x0b550, 0x15355, 0x04da0, 0x0a5b0, 0x14573, 0x052b0, 0x0a9a8, 0x0e950, 0x06aa0,
        0x0aea6, 0x0ab50, 0x04b60, 0x0aae4, 0x0a570, 0x05260, 0x0f263, 0x0d950, 0x05b57, 0x056a0,
        0x096d0, 0x04dd5, 0x04ad0, 0x0a4d0, 0x0d4d4, 0x0d250, 0x0d558, 0x0b540, 0x0b6a0, 0x195a6,
        0x095b0, 0x049b0, 0x0a974, 0x0a4b0, 0x0b27a, 0x06a50, 0x06d40, 0x0af46, 0x0ab60, 0x09570,
        0x04af5, 0x04970, 0x064b0, 0x074a3, 0x0ea50, 0x06b58, 0x05ac0, 0x0ab60, 0x096d5, 0x092e0,
        0x0c960, 0x0d954, 0x0d4a0, 0x0da50, 0x07552, 0x056a0, 0x0abb7, 0x025d0, 0x092d0, 0x0cab5,
        0x0a950, 0x0b4a0, 0x0baa4, 0x0ad50, 0x055d9, 0x04ba0, 0x0a5b0, 0x15176, 0x052b0, 0x0a930,
        0x07954, 0x06aa0, 0x0ad50, 0x05b52, 0x04b60, 0x0a6e6, 0x0a4e0, 0x0d260, 0x0ea65, 0x0d530,
        0x05aa0, 0x076a3, 0x096d0, 0x04afb, 0x04ad0, 0x0a4d0, 0x1d0b6, 0x0d250, 0x0d520, 0x0dd45,
        0x0b5a0, 0x056d0, 0x055b2, 0x049b0, 0x0a577, 0x0a4b0, 0x0aa50, 0x1b255, 0x06d20, 0x0ada0,
        0x14b63, 0x09370, 0x049f8, 0x04970, 0x064b0, 0x168a6, 0x0ea50, 0x06b20, 0x1a6c4, 0x0aae0,
        0x092e0, 0x0d2e3, 0x0c960, 0x0d557, 0x0d4a0, 0x0da50, 0x05d55, 0x056a0, 0x0a6d0, 0x055d4,
        0x052d0, 0x0a9b8, 0x0a950, 0x0b4a0, 0x0b6a6, 0x0ad50, 0x055a0, 0x0aba4, 0x0a5b0, 0x052b0,
        0x0b273, 0x06930, 0x07337, 0x06aa0, 0x0ad50, 0x14b55, 0x04b60, 0x0a570, 0x054e4, 0x0d160,
        0x0e968, 0x0d520, 0x0daa0, 0x16aa6, 0x056d0, 0x04ae0, 0x0a9d4, 0x0a4d0, 0x0d150, 0x0f252,
        0x0d520
    )

    fun leapMonthOfYear(year: Int): Int {
        val safeYear = year.coerceIn(MIN_YEAR, MAX_YEAR)
        return LUNAR_INFO[safeYear - MIN_YEAR] and 0xf
    }

    fun leapMonthDays(year: Int): Int {
        val safeYear = year.coerceIn(MIN_YEAR, MAX_YEAR)
        if (leapMonthOfYear(safeYear) == 0) return 0
        return if ((LUNAR_INFO[safeYear - MIN_YEAR] and 0x10000) != 0) 30 else 29
    }

    fun monthDays(year: Int, month: Int): Int {
        val safeYear = year.coerceIn(MIN_YEAR, MAX_YEAR)
        val safeMonth = month.coerceIn(1, 12)
        return if ((LUNAR_INFO[safeYear - MIN_YEAR] and (0x10000 shr safeMonth)) != 0) 30 else 29
    }

    fun daysInMonth(year: Int, month: Int, isLeapMonth: Boolean): Int {
        return if (isLeapMonth && leapMonthOfYear(year) == month) {
            leapMonthDays(year)
        } else {
            monthDays(year, month)
        }
    }

    fun yearDays(year: Int): Int {
        val safeYear = year.coerceIn(MIN_YEAR, MAX_YEAR)
        var sum = 348
        var mask = 0x8000
        while (mask > 0x8) {
            if ((LUNAR_INFO[safeYear - MIN_YEAR] and mask) != 0) {
                sum += 1
            }
            mask = mask shr 1
        }
        return sum + leapMonthDays(safeYear)
    }

    /**
     * Chronological list of (month, isLeapMonth) pairs for a given lunar year (12 or 13 items).
     */
    fun monthsInYear(year: Int): List<Pair<Int, Boolean>> {
        val leap = leapMonthOfYear(year)
        val list = mutableListOf<Pair<Int, Boolean>>()
        for (m in 1..12) {
            list.add(m to false)
            if (m == leap) {
                list.add(m to true)
            }
        }
        return list
    }

    fun solarToLunar(solarDate: LocalDate): LunarDate {
        val clamped = when {
            solarDate.isBefore(BASE_SOLAR_DATE) -> BASE_SOLAR_DATE
            solarDate.isAfter(LocalDate.of(2101, 1, 28)) -> LocalDate.of(2101, 1, 28)
            else -> solarDate
        }
        var offset = ChronoUnit.DAYS.between(BASE_SOLAR_DATE, clamped).toInt()

        var year = MIN_YEAR
        while (year <= MAX_YEAR) {
            val daysOfYear = yearDays(year)
            if (offset < daysOfYear) break
            offset -= daysOfYear
            year++
        }

        val leapMonth = leapMonthOfYear(year)
        var isLeap = false
        var month = 1
        while (month <= 12) {
            val daysOfMonth = if (isLeap) leapMonthDays(year) else monthDays(year, month)
            if (offset < daysOfMonth) {
                return LunarDate(year = year, month = month, day = offset + 1, isLeapMonth = isLeap)
            }
            offset -= daysOfMonth
            if (leapMonth > 0 && month == leapMonth && !isLeap) {
                isLeap = true
            } else {
                isLeap = false
                month++
            }
        }
        return LunarDate(year = year, month = 12, day = 29, isLeapMonth = false)
    }

    fun lunarToSolar(lunarDate: LunarDate): LocalDate {
        val safeYear = lunarDate.year.coerceIn(MIN_YEAR, MAX_YEAR)
        val safeMonth = lunarDate.month.coerceIn(1, 12)
        val leapMonth = leapMonthOfYear(safeYear)
        val validLeap = lunarDate.isLeapMonth && leapMonth == safeMonth
        val maxDay = daysInMonth(safeYear, safeMonth, validLeap)
        val safeDay = lunarDate.day.coerceIn(1, maxDay)

        var offset = 0L
        for (y in MIN_YEAR until safeYear) {
            offset += yearDays(y)
        }
        for (m in 1 until safeMonth) {
            offset += monthDays(safeYear, m)
            if (m == leapMonth) {
                offset += leapMonthDays(safeYear)
            }
        }
        if (validLeap) {
            offset += monthDays(safeYear, safeMonth)
        }
        offset += (safeDay - 1)
        return BASE_SOLAR_DATE.plusDays(offset)
    }

    /**
     * Resolves a person's lunar birthday in a given target lunar year:
     * - If born in a leap month and targetYear has that same leap month, use the leap month;
     *   otherwise fall back to the regular month of the same number.
     * - If born on the 30th and targetYear's month has only 29 days, clamp to the 29th.
     */
    fun birthdayInLunarYear(birthLunar: LunarDate, targetLunarYear: Int): LocalDate {
        val safeYear = targetLunarYear.coerceIn(MIN_YEAR, MAX_YEAR)
        val useLeap = birthLunar.isLeapMonth && leapMonthOfYear(safeYear) == birthLunar.month
        val maxDay = daysInMonth(safeYear, birthLunar.month, useLeap)
        val day = birthLunar.day.coerceAtMost(maxDay)
        return lunarToSolar(
            LunarDate(
                year = safeYear,
                month = birthLunar.month,
                day = day,
                isLeapMonth = useLeap
            )
        )
    }

    /**
     * Returns (nextBirthdaySolarDate, isBirthdayToday) for a lunar birthday relative to `today`.
     */
    fun nextLunarBirthday(birthSolar: LocalDate, today: LocalDate): Pair<LocalDate, Boolean> {
        val birthLunar = solarToLunar(birthSolar)
        val todayLunar = solarToLunar(today)

        if (birthSolar == today) {
            val nextYear = birthdayInLunarYear(birthLunar, todayLunar.year + 1)
            return nextYear to false
        }

        val thisYearSolar = birthdayInLunarYear(birthLunar, todayLunar.year)
        return when {
            thisYearSolar == today -> today to true
            thisYearSolar.isAfter(today) -> thisYearSolar to false
            else -> {
                val nextYearSolar = birthdayInLunarYear(birthLunar, todayLunar.year + 1)
                nextYearSolar to false
            }
        }
    }
}
