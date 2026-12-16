package com.borndays.widget.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.borndays.widget.domain.ChineseLunarCalendar
import com.borndays.widget.domain.LunarDate
import com.borndays.widget.ui.theme.WarmColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun LunarDatePickerDialog(
    initialSolarDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    val initialLunar = remember(initialSolarDate) {
        ChineseLunarCalendar.solarToLunar(initialSolarDate)
    }

    val years = remember { (1920..2035).toList() }
    var selectedYear by remember { mutableIntStateOf(initialLunar.year.coerceIn(1920, 2035)) }
    var selectedMonth by remember { mutableIntStateOf(initialLunar.month) }
    var selectedIsLeap by remember { mutableStateOf(initialLunar.isLeapMonth) }
    var selectedDay by remember { mutableIntStateOf(initialLunar.day) }

    val months = remember(selectedYear) { ChineseLunarCalendar.monthsInYear(selectedYear) }
    val validIsLeap = selectedIsLeap && ChineseLunarCalendar.leapMonthOfYear(selectedYear) == selectedMonth
    val maxDays = ChineseLunarCalendar.daysInMonth(selectedYear, selectedMonth, validIsLeap)
    val clampedDay = selectedDay.coerceAtMost(maxDays)
    val days = remember(maxDays) { (1..maxDays).toList() }

    val currentLunar = LunarDate(
        year = selectedYear,
        month = selectedMonth,
        day = clampedDay,
        isLeapMonth = validIsLeap
    )
    val mappedSolar = remember(currentLunar) {
        ChineseLunarCalendar.lunarToSolar(currentLunar)
    }
    val solarFormatter = remember { DateTimeFormatter.ofPattern("yyyy年MM月dd日") }

    val yearListState = rememberLazyListState()
    val monthListState = rememberLazyListState()
    val dayListState = rememberLazyListState()

    LaunchedEffect(Unit) {
        val yIdx = years.indexOf(selectedYear).coerceAtLeast(0)
        yearListState.scrollToItem((yIdx - 2).coerceAtLeast(0))
        val mIdx = months.indexOfFirst { it.first == selectedMonth && it.second == validIsLeap }.coerceAtLeast(0)
        monthListState.scrollToItem((mIdx - 2).coerceAtLeast(0))
        dayListState.scrollToItem((clampedDay - 3).coerceAtLeast(0))
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = WarmColors.CreamCanvas,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Text(
                    text = "选择农历出生日期",
                    color = WarmColors.CocoaText,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WarmColors.SoftPeachSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "农历 ${currentLunar.fullLabel()}",
                            color = WarmColors.CocoaText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "对应阳历：${mappedSolar.format(solarFormatter)}",
                            color = WarmColors.MutedTaupe,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Column headers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "农历年",
                        color = WarmColors.MutedTaupe,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1.1f)
                    )
                    Text(
                        text = "月份",
                        color = WarmColors.MutedTaupe,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "日期",
                        color = WarmColors.MutedTaupe,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(0.9f)
                    )
                }

                Spacer(Modifier.height(6.dp))

                // Three-column scrollable lunar picker
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Year column
                    LazyColumn(
                        state = yearListState,
                        modifier = Modifier
                            .weight(1.1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        items(years) { year ->
                            val isSelected = year == selectedYear
                            PickerCell(
                                label = "${year}年",
                                selected = isSelected,
                                onClick = {
                                    selectedYear = year
                                    if (selectedIsLeap && ChineseLunarCalendar.leapMonthOfYear(year) != selectedMonth) {
                                        selectedIsLeap = false
                                    }
                                    val newMax = ChineseLunarCalendar.daysInMonth(year, selectedMonth, selectedIsLeap)
                                    if (selectedDay > newMax) selectedDay = newMax
                                }
                            )
                        }
                    }

                    // Month column (auto-includes leap month for selected year)
                    LazyColumn(
                        state = monthListState,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        items(months) { (m, leap) ->
                            val isSelected = m == selectedMonth && leap == validIsLeap
                            val label = LunarDate(selectedYear, m, 1, leap).monthLabel()
                            PickerCell(
                                label = label,
                                selected = isSelected,
                                onClick = {
                                    selectedMonth = m
                                    selectedIsLeap = leap
                                    val newMax = ChineseLunarCalendar.daysInMonth(selectedYear, m, leap)
                                    if (selectedDay > newMax) selectedDay = newMax
                                }
                            )
                        }
                    }

                    // Day column (29 or 30 days dynamically)
                    LazyColumn(
                        state = dayListState,
                        modifier = Modifier
                            .weight(0.9f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        items(days) { d ->
                            val isSelected = d == clampedDay
                            val label = LunarDate(selectedYear, selectedMonth, d, validIsLeap).dayLabel()
                            PickerCell(
                                label = label,
                                selected = isSelected,
                                onClick = { selectedDay = d }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("取消", color = WarmColors.MutedTaupe)
                    }
                    Button(
                        onClick = { onConfirm(mappedSolar) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WarmColors.PeachPrimary)
                    ) {
                        Text("确定", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PickerCell(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) WarmColors.SoftPeachSurface else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) WarmColors.PeachPrimaryDark else WarmColors.CocoaText,
            fontSize = 13.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1
        )
    }
}
