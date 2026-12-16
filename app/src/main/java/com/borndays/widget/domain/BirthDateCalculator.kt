package com.borndays.widget.domain

import com.borndays.widget.model.SubtitleMode
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

data class BornDaysMetrics(
    val daysCount: Long,
    val isFuture: Boolean,
    val useLunarBirthday: Boolean,
    val prefixLabel2x2: String,
    val prefixLabelCompact: String,
    val ageText: String,
    val nextBirthdayText: String,
    val nextBirthdayShortText: String,
    val daysUntilNextBirthday: Long,
    val isBirthdayToday: Boolean,
    val formattedBirthDate: String,
    val formattedLunarBirthDate: String,
    val widgetHeaderBirthText: String
) {
    fun buildSubtitle(mode: SubtitleMode, compact: Boolean = false): String {
        if (isFuture) {
            return when (mode) {
                SubtitleMode.NONE -> ""
                else -> widgetHeaderBirthText
            }
        }
        return when (mode) {
            SubtitleMode.AGE_AND_BIRTHDAY -> {
                if (compact) {
                    ageText
                } else {
                    "$ageText · $nextBirthdayShortText"
                }
            }
            SubtitleMode.AGE_ONLY -> ageText
            SubtitleMode.NEXT_BIRTHDAY_ONLY -> nextBirthdayText
            SubtitleMode.BIRTH_DATE_ONLY -> widgetHeaderBirthText
            SubtitleMode.NONE -> ""
        }
    }
}

object BirthDateCalculator {
    private val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy.MM.dd")

    fun calculate(
        birthDate: LocalDate,
        today: LocalDate = LocalDate.now(),
        inclusiveFirstDay: Boolean = true,
        useLunarBirthday: Boolean = false
    ): BornDaysMetrics {
        val formattedSolar = birthDate.format(DATE_FORMATTER)
        val birthLunar = ChineseLunarCalendar.solarToLunar(birthDate)
        val formattedLunar = "农历${birthLunar.fullLabel()}"
        val shortLunar = "农历${birthLunar.shortLabel()}"

        // Handle future date gracefully (e.g. expecting baby due date countdown)
        if (birthDate.isAfter(today)) {
            val remaining = ChronoUnit.DAYS.between(today, birthDate)
            val headerDue = if (useLunarBirthday) "预产期 $shortLunar" else "预产期 $formattedSolar"
            return BornDaysMetrics(
                daysCount = remaining,
                isFuture = true,
                useLunarBirthday = useLunarBirthday,
                prefixLabel2x2 = "距离见面还有",
                prefixLabelCompact = "还有",
                ageText = "期待见面",
                nextBirthdayText = "还有${remaining}天",
                nextBirthdayShortText = "还有${remaining}天",
                daysUntilNextBirthday = remaining,
                isBirthdayToday = false,
                formattedBirthDate = formattedSolar,
                formattedLunarBirthDate = formattedLunar,
                widgetHeaderBirthText = headerDue
            )
        }

        val rawDiff = ChronoUnit.DAYS.between(birthDate, today)
        val daysAlive = if (inclusiveFirstDay) rawDiff + 1 else rawDiff

        val period = Period.between(birthDate, today)
        val ageText = when {
            birthDate == today -> "今天出生啦"
            period.years >= 1 -> when {
                period.months > 0 -> "${period.years}岁${period.months}个月"
                period.days > 0 -> "${period.years}岁零${period.days}天"
                else -> "满${period.years}岁啦"
            }
            period.months >= 1 -> when {
                period.days > 0 -> "${period.months}个月${period.days}天"
                else -> "满${period.months}个月"
            }
            else -> "新生第${daysAlive}天"
        }

        val (daysUntilNext, isBirthdayToday) = if (useLunarBirthday) {
            val (nextSolar, isToday) = ChineseLunarCalendar.nextLunarBirthday(birthDate, today)
            val diff = if (isToday) 0L else ChronoUnit.DAYS.between(today, nextSolar)
            diff to isToday
        } else {
            computeNextSolarBirthday(birthDate, today)
        }

        val nextBirthdayText = when {
            birthDate == today -> "欢迎来到世界"
            isBirthdayToday -> if (useLunarBirthday) "今天农历生日快乐" else "今天生日快乐"
            else -> if (useLunarBirthday) "距农历生日${daysUntilNext}天" else "距生日${daysUntilNext}天"
        }

        val nextBirthdayShortText = when {
            birthDate == today -> "欢迎来到世界"
            isBirthdayToday -> "今天生日快乐"
            else -> "距生日${daysUntilNext}天"
        }

        val headerBirthText = if (useLunarBirthday) {
            formattedLunar
        } else {
            "$formattedSolar 出生"
        }

        val prefix2x2 = if (inclusiveFirstDay) "来到世界的第" else "已来到世界"
        val prefixCompact = if (inclusiveFirstDay) "第" else "已"

        return BornDaysMetrics(
            daysCount = daysAlive,
            isFuture = false,
            useLunarBirthday = useLunarBirthday,
            prefixLabel2x2 = prefix2x2,
            prefixLabelCompact = prefixCompact,
            ageText = ageText,
            nextBirthdayText = nextBirthdayText,
            nextBirthdayShortText = nextBirthdayShortText,
            daysUntilNextBirthday = daysUntilNext,
            isBirthdayToday = isBirthdayToday,
            formattedBirthDate = formattedSolar,
            formattedLunarBirthDate = formattedLunar,
            widgetHeaderBirthText = headerBirthText
        )
    }

    private fun computeNextSolarBirthday(birthDate: LocalDate, today: LocalDate): Pair<Long, Boolean> {
        if (birthDate == today) {
            val nextYearBirthday = birthDate.withYear(today.year + 1)
            return ChronoUnit.DAYS.between(today, nextYearBirthday) to false
        }
        val thisYearBirthday = birthDate.withYear(today.year)
        return when {
            thisYearBirthday == today -> 0L to true
            thisYearBirthday.isAfter(today) -> ChronoUnit.DAYS.between(today, thisYearBirthday) to false
            else -> {
                val nextYearBirthday = birthDate.withYear(today.year + 1)
                ChronoUnit.DAYS.between(today, nextYearBirthday) to false
            }
        }
    }
}
