package com.borndays.widget

import com.borndays.widget.domain.AvatarCropMath
import com.borndays.widget.domain.BirthDateCalculator
import com.borndays.widget.domain.ChineseLunarCalendar
import com.borndays.widget.domain.LunarDate
import com.borndays.widget.model.SubtitleMode
import com.borndays.widget.model.WidgetSizeClass
import com.borndays.widget.widget.WidgetRefreshScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class BirthDateCalculatorTest {

    @Test
    fun bornToday_inclusiveCountsAsDay1() {
        val today = LocalDate.of(2026, 12, 15)
        val result = BirthDateCalculator.calculate(today, today, inclusiveFirstDay = true)
        assertEquals(1L, result.daysCount)
        assertFalse(result.isFuture)
        assertEquals("今天出生啦", result.ageText)
        assertEquals("欢迎来到世界", result.nextBirthdayText)
    }

    @Test
    fun bornYesterday_inclusiveVsExclusive() {
        val today = LocalDate.of(2026, 12, 15)
        val yesterday = LocalDate.of(2026, 12, 14)

        val inclusive = BirthDateCalculator.calculate(yesterday, today, inclusiveFirstDay = true)
        assertEquals(2L, inclusive.daysCount)

        val exclusive = BirthDateCalculator.calculate(yesterday, today, inclusiveFirstDay = false)
        assertEquals(1L, exclusive.daysCount)
    }

    @Test
    fun exactFirstBirthday_showsBirthdayMilestone() {
        val birth = LocalDate.of(2025, 12, 15)
        val today = LocalDate.of(2026, 12, 15)
        val result = BirthDateCalculator.calculate(birth, today, inclusiveFirstDay = true)

        assertEquals(366L, result.daysCount)
        assertTrue(result.isBirthdayToday)
        assertEquals(0L, result.daysUntilNextBirthday)
        assertEquals("满1岁啦", result.ageText)
        assertEquals("今天生日快乐", result.nextBirthdayText)
        assertEquals("满1岁啦 · 今天生日快乐", result.buildSubtitle(SubtitleMode.AGE_AND_BIRTHDAY))
    }

    @Test
    fun leapYearBirthday_handledGracefullyInNonLeapYear() {
        val birth = LocalDate.of(2024, 2, 29)
        val today = LocalDate.of(2026, 2, 20)
        val result = BirthDateCalculator.calculate(birth, today, inclusiveFirstDay = true)

        // Next birthday in 2026 clamps Feb 29 -> Feb 28 (8 days away)
        assertEquals(8L, result.daysUntilNextBirthday)
        assertEquals("距生日8天", result.nextBirthdayText)
    }

    @Test
    fun futureBirthDate_showsCountdownGracefully() {
        val due = LocalDate.of(2026, 12, 25)
        val today = LocalDate.of(2026, 12, 15)
        val result = BirthDateCalculator.calculate(due, today, inclusiveFirstDay = true)

        assertTrue(result.isFuture)
        assertEquals(10L, result.daysCount)
        assertEquals("距离见面还有", result.prefixLabel2x2)
        assertEquals("预产期 2026.12.25", result.buildSubtitle(SubtitleMode.AGE_AND_BIRTHDAY))
    }

    @Test
    fun widgetSizeClassification_mapsAllFourModesUpTo2x2() {
        assertEquals(WidgetSizeClass.SIZE_1X1, WidgetSizeClass.fromDimensionsDp(70, 70))
        assertEquals(WidgetSizeClass.SIZE_2X1, WidgetSizeClass.fromDimensionsDp(160, 75))
        assertEquals(WidgetSizeClass.SIZE_1X2, WidgetSizeClass.fromDimensionsDp(75, 160))
        assertEquals(WidgetSizeClass.SIZE_2X2, WidgetSizeClass.fromDimensionsDp(160, 165))
    }

    @Test
    fun chineseLunarConversion_knownDatesAndLeapMonthRoundTrip() {
        // 2024 Spring Festival: 2024-02-10 == Lunar 2024-01-01
        val sf2024 = ChineseLunarCalendar.solarToLunar(LocalDate.of(2024, 2, 10))
        assertEquals(LunarDate(2024, 1, 1, false), sf2024)
        assertEquals(LocalDate.of(2024, 2, 10), ChineseLunarCalendar.lunarToSolar(sf2024))

        // 2025 Spring Festival: 2025-01-29 == Lunar 2025-01-01
        val sf2025 = ChineseLunarCalendar.solarToLunar(LocalDate.of(2025, 1, 29))
        assertEquals(LunarDate(2025, 1, 1, false), sf2025)

        // 2025 has leap 6th month (闰六月): 2025-08-20 == Lunar 2025 闰六月廿七
        val leapSample = ChineseLunarCalendar.solarToLunar(LocalDate.of(2025, 8, 20))
        assertEquals(LunarDate(2025, 6, 27, true), leapSample)
        assertEquals("2025年闰六月廿七", leapSample.fullLabel())
        assertEquals(LocalDate.of(2025, 8, 20), ChineseLunarCalendar.lunarToSolar(leapSample))

        // 2026 Spring Festival: 2026-02-17 == Lunar 2026-01-01
        val sf2026 = ChineseLunarCalendar.solarToLunar(LocalDate.of(2026, 2, 17))
        assertEquals(LunarDate(2026, 1, 1, false), sf2026)
    }

    @Test
    fun lunarBirthday_countdownAndBirthdayToday() {
        // Born on Lunar 2025-01-01 (Solar 2025-01-29)
        val birth = LocalDate.of(2025, 1, 29)

        // On 2026-02-17 (Lunar 2026-01-01) -> Lunar birthday today!
        val onLunarBday = BirthDateCalculator.calculate(
            birthDate = birth,
            today = LocalDate.of(2026, 2, 17),
            inclusiveFirstDay = true,
            useLunarBirthday = true
        )
        assertTrue(onLunarBday.isBirthdayToday)
        assertEquals(0L, onLunarBday.daysUntilNextBirthday)
        assertEquals("今天农历生日快乐", onLunarBday.nextBirthdayText)
        assertEquals("农历2025年正月初一", onLunarBday.widgetHeaderBirthText)

        // 10 days before Lunar 2026-01-01 (2026-02-07)
        val beforeLunarBday = BirthDateCalculator.calculate(
            birthDate = birth,
            today = LocalDate.of(2026, 2, 7),
            inclusiveFirstDay = true,
            useLunarBirthday = true
        )
        assertFalse(beforeLunarBday.isBirthdayToday)
        assertEquals(10L, beforeLunarBday.daysUntilNextBirthday)
        assertEquals("距农历生日10天", beforeLunarBday.nextBirthdayText)
        assertEquals("1岁零9天 · 距生日10天", beforeLunarBday.buildSubtitle(SubtitleMode.AGE_AND_BIRTHDAY))
    }

    @Test
    fun lunarBirthday_leapMonthAnd30thFallback() {
        // Born on Lunar 2025 闰六月廿七 (Solar 2025-08-20).
        // 2026 has no leap 6th month -> falls back to regular 2026-06-27 (Solar 2026-08-09).
        val birth = LocalDate.of(2025, 8, 20)
        val expected2026 = ChineseLunarCalendar.lunarToSolar(LunarDate(2026, 6, 27, false))
        val (nextBday, isToday) = ChineseLunarCalendar.nextLunarBirthday(birth, LocalDate.of(2026, 8, 1))
        assertFalse(isToday)
        assertEquals(expected2026, nextBday)

        // Born on a 30-day 腊月 (e.g. 2023 腊月三十 = Solar 2024-02-09).
        // 2024 腊月 only has 29 days -> clamps to 2024 腊月廿九 (Solar 2025-01-28).
        val dec30Solar = ChineseLunarCalendar.lunarToSolar(LunarDate(2023, 12, 30, false))
        assertEquals(LocalDate.of(2024, 2, 9), dec30Solar)
        val clamped2024 = ChineseLunarCalendar.birthdayInLunarYear(LunarDate(2023, 12, 30, false), 2024)
        assertEquals(LocalDate.of(2025, 1, 28), clamped2024)
    }

    @Test
    fun customRefreshTime_computesTodayOrTomorrowTriggerAccurately() {
        val zone = ZoneId.of("Asia/Shanghai")
        val now = ZonedDateTime.of(2026, 12, 16, 11, 0, 0, 0, zone)

        // Default 00:00 -> tomorrow 00:00:03
        val midnight = WidgetRefreshScheduler.computeNextTrigger(now, 0, 0, 3)
        assertEquals(ZonedDateTime.of(2026, 12, 17, 0, 0, 3, 0, zone), midnight)

        // Later today 11:05 -> today 11:05:03
        val laterToday = WidgetRefreshScheduler.computeNextTrigger(now, 11, 5, 3)
        assertEquals(ZonedDateTime.of(2026, 12, 16, 11, 5, 3, 0, zone), laterToday)

        // Earlier today 07:30 -> tomorrow 07:30:03
        val tomorrowMorning = WidgetRefreshScheduler.computeNextTrigger(now, 7, 30, 3)
        assertEquals(ZonedDateTime.of(2026, 12, 17, 7, 30, 3, 0, zone), tomorrowMorning)
    }

    @Test
    fun avatarCropMath_keepsCircleAlwaysCoveredWithClampedPan() {
        // Portrait 1000x2000 photo at 1.0x: horizontal pan locked to 0, vertical pan up to +/- 0.5
        val (maxX1, maxY1) = AvatarCropMath.maxNormalizedPan(1000, 2000, 1.0f)
        assertEquals(0f, maxX1, 0.001f)
        assertEquals(0.5f, maxY1, 0.001f)

        // Attempt extreme pan at 2.0x zoom on 1000x1000 square photo
        val rect = AvatarCropMath.computeDrawRect(
            srcWidth = 1000,
            srcHeight = 1000,
            centerX = 100f,
            centerY = 100f,
            circleDiameter = 100f,
            scale = 2.0f,
            offsetX = 5.0f,
            offsetY = -5.0f
        )
        // Clamped to +/-0.5 -> circle [50..150] remains strictly inside drawn image [left..right]
        assertEquals(0.5f, rect.clampedOffsetX, 0.001f)
        assertEquals(-0.5f, rect.clampedOffsetY, 0.001f)
        assertTrue(rect.left <= 50.001f)
        assertTrue(rect.right >= 149.999f)
        assertTrue(rect.top <= 50.001f)
        assertTrue(rect.bottom >= 149.999f)
    }
}
