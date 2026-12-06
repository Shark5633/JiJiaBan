package com.jijiaban.overtime.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jijiaban.overtime.data.OvertimeRecord
import com.jijiaban.overtime.data.ShiftType
import com.jijiaban.overtime.data.overtimeSum
import com.jijiaban.overtime.data.shiftType
import com.jijiaban.overtime.data.workHoursSum
import com.jijiaban.overtime.ui.components.CircleGlassButton
import com.jijiaban.overtime.ui.components.GlassPillButton
import com.jijiaban.overtime.ui.components.glass
import com.jijiaban.overtime.ui.theme.Accent
import com.jijiaban.overtime.ui.theme.Ink
import com.jijiaban.overtime.ui.theme.InkFaint
import com.jijiaban.overtime.ui.theme.InkSoft
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CalendarScreen(
    month: YearMonth,
    recordsByDate: Map<LocalDate, OvertimeRecord>,
    selectedDate: LocalDate?,
    onMonthChange: (YearMonth) -> Unit,
    onDateClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val currentMonth = YearMonth.from(today)

    val monthRecords = remember(recordsByDate, month) {
        recordsByDate
            .filterKeys { YearMonth.from(it) == month }
            .values
            .sortedByDescending { it.date }
    }
    val totalOvertime = monthRecords.overtimeSum()
    val totalWork = monthRecords.workHoursSum()
    val workDays = monthRecords.count { it.shiftType().isWorking }
    val restDays = monthRecords.count { it.shiftType() == ShiftType.REST }
    val leaveDays = monthRecords.count { it.shiftType() == ShiftType.LEAVE }

    val weekdayLabels = listOf("一", "二", "三", "四", "五", "六", "日")
    val cells = remember(month) {
        buildList<LocalDate?> {
            repeat(month.atDay(1).dayOfWeek.value - 1) { add(null) }
            for (day in 1..month.lengthOfMonth()) {
                add(month.atDay(day))
            }
            while (size % 7 != 0) add(null)
        }
    }
    val rows = remember(cells) { cells.chunked(7) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "记加班",
                modifier = Modifier.weight(1f),
                fontSize = 11.sp,
                letterSpacing = 6.sp,
                color = InkFaint,
                fontWeight = FontWeight.Medium
            )
            if (month != currentMonth) {
                GlassPillButton(label = "回到本月") { onMonthChange(currentMonth) }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "${month.monthValue}月",
                fontSize = 30.sp,
                fontWeight = FontWeight.SemiBold,
                color = Ink,
                letterSpacing = (-0.6).sp
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${month.year}",
                fontSize = 12.sp,
                color = InkFaint,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Spacer(Modifier.weight(1f))
            CircleGlassButton(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                description = "上个月"
            ) { onMonthChange(month.minusMonths(1)) }
            Spacer(Modifier.width(8.dp))
            CircleGlassButton(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                description = "下个月"
            ) { onMonthChange(month.plusMonths(1)) }
        }

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .glass(corner = 28.dp, fillAlpha = 0.68f)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("本月加班", fontSize = 10.sp, letterSpacing = 2.sp, color = InkSoft)
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = fmtHours(totalOvertime),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink,
                        letterSpacing = (-1).sp
                    )
                    Text(
                        text = "小时",
                        fontSize = 12.sp,
                        color = InkSoft,
                        modifier = Modifier.padding(start = 6.dp, bottom = 7.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (monthRecords.isEmpty()) {
                        "还没有记录"
                    } else {
                        "上班工时 ${fmtHours(totalWork)} 小时 · ${monthRecords.size} 天有记录"
                    },
                    fontSize = 11.sp,
                    color = InkFaint
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("出勤", fontSize = 10.sp, color = InkFaint)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "$workDays 天",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Accent
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "休息 $restDays · 请假 $leaveDays",
                    fontSize = 9.sp,
                    color = InkFaint.copy(alpha = 0.85f)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glass(corner = 28.dp, fillAlpha = 0.5f)
                .padding(horizontal = 10.dp, vertical = 14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                weekdayLabels.forEach { label ->
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 10.sp,
                        color = InkFaint,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            rows.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    row.forEach { date ->
                        if (date == null) {
                            Spacer(Modifier.weight(1f).height(52.dp))
                        } else {
                            DayCell(
                                date = date,
                                record = recordsByDate[date],
                                isToday = date == today,
                                isSelected = date == selectedDate,
                                onClick = { onDateClick(date) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("本月明细", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Spacer(Modifier.width(8.dp))
            Text("${monthRecords.size} 条", fontSize = 11.sp, color = InkFaint)
        }

        Spacer(Modifier.height(10.dp))

        if (monthRecords.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .glass(corner = 22.dp, fillAlpha = 0.4f)
                    .padding(vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("这个月还没有记录", fontSize = 12.sp, color = InkSoft)
                Spacer(Modifier.height(4.dp))
                Text("点日历上的日期记一天班次", fontSize = 10.sp, color = InkFaint)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .glass(corner = 24.dp, fillAlpha = 0.55f)
                    .padding(vertical = 6.dp)
            ) {
                monthRecords.forEachIndexed { index, record ->
                    val date = LocalDate.ofEpochDay(record.date)
                    RecordRow(record = record, date = date) { onDateClick(date) }
                    if (index != monthRecords.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 62.dp, end = 16.dp),
                            thickness = 0.7.dp,
                            color = Ink.copy(alpha = 0.06f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun RowScope.DayCell(
    date: LocalDate,
    record: OvertimeRecord?,
    isToday: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(15.dp)
    val type = record?.shiftType()
    val working = type?.isWorking == true
    val accent = type?.tint ?: Accent
    val background = when {
        isSelected -> Color.White
        isToday -> Accent.copy(alpha = 0.10f)
        record != null && working -> Color.White.copy(alpha = 0.55f)
        record != null -> accent.copy(alpha = 0.10f)
        else -> Color.Transparent
    }

    Box(
        modifier = Modifier
            .weight(1f)
            .padding(2.dp)
            .height(52.dp)
            .clip(shape)
            .background(background)
            .then(
                when {
                    isSelected -> Modifier.border(1.5.dp, Accent.copy(alpha = 0.5f), shape)
                    isToday -> Modifier.border(1.dp, Accent.copy(alpha = 0.22f), shape)
                    else -> Modifier
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                fontSize = 13.sp,
                fontWeight = if (record != null || isToday) FontWeight.SemiBold else FontWeight.Normal,
                color = when {
                    isToday -> Accent
                    record != null -> Ink
                    else -> InkSoft.copy(alpha = 0.7f)
                }
            )
            if (record != null) {
                Spacer(Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(accent.copy(alpha = 0.13f))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = when {
                            record.overtimeHours > 0f -> fmtHours(record.overtimeHours)
                            else -> type!!.shortLabel
                        },
                        fontSize = 8.sp,
                        color = accent,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 10.sp
                    )
                }
            } else if (isToday) {
                Spacer(Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(Accent.copy(alpha = 0.6f))
                )
            }
        }
    }
}

@Composable
private fun RecordRow(
    record: OvertimeRecord,
    date: LocalDate,
    onClick: () -> Unit
) {
    val type = record.shiftType()
    val working = type.isWorking
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 班次配色：日期块用实色，一眼能分出白 / 早 / 中 / 晚 / 休 / 假
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(type.tint.copy(alpha = 0.92f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${date.monthValue}月${date.dayOfMonth}日 ${date.weekLabel()}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Ink
            )
            if (record.note.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = record.note,
                    fontSize = 10.sp,
                    color = InkFaint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(type.tint.copy(alpha = 0.12f))
                .padding(start = 6.dp, end = 8.dp, top = 3.dp, bottom = 3.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(type.tint)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = type.label,
                    fontSize = 9.sp,
                    color = type.tint,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        // 加班时长在上，上班工时在下
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = if (working || record.overtimeHours > 0f) {
                    "加班 ${fmtHours(record.overtimeHours)}h"
                } else {
                    "—"
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (working || record.overtimeHours > 0f) Ink else InkFaint
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (working) "上班 ${fmtHours(record.workHours)}h" else "不计工时",
                fontSize = 10.sp,
                color = InkFaint
            )
        }
    }
}
