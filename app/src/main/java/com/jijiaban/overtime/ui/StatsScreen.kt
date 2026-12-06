package com.jijiaban.overtime.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jijiaban.overtime.data.OvertimeRecord
import com.jijiaban.overtime.data.ShiftType
import com.jijiaban.overtime.data.shiftType
import com.jijiaban.overtime.ui.components.glass
import com.jijiaban.overtime.ui.theme.Accent
import com.jijiaban.overtime.ui.theme.Ink
import com.jijiaban.overtime.ui.theme.InkFaint
import com.jijiaban.overtime.ui.theme.InkSoft
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt

@Composable
fun StatsScreen(
    records: List<OvertimeRecord>,
    onExport: () -> Unit,
    onImport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val currentMonth = YearMonth.from(today)
    var scopeIsYear by rememberSaveable { mutableStateOf(false) }

    val scoped = remember(records, scopeIsYear, today) {
        records.filter { record ->
            val date = LocalDate.ofEpochDay(record.date)
            if (scopeIsYear) {
                date.year == today.year
            } else {
                YearMonth.from(date) == currentMonth
            }
        }
    }

    val working = remember(scoped) { scoped.filter { it.shiftType().isWorking } }
    val totalOvertime = scoped.sumOf { it.overtimeHours.toDouble() }.toFloat()
    val totalWork = scoped.sumOf { it.workHours.toDouble() }.toFloat()
    val workDays = working.size
    val restDays = scoped.count { it.shiftType() == ShiftType.REST }
    val leaveDays = scoped.count { it.shiftType() == ShiftType.LEAVE }
    val averageOvertime = if (workDays == 0) 0f else totalOvertime / workDays
    val longestOvertime = scoped.maxOfOrNull { it.overtimeHours } ?: 0f

    val trend = remember(records) {
        val now = YearMonth.now()
        (5 downTo 0).map { offset ->
            val month = now.minusMonths(offset.toLong())
            val hours = records
                .filter { YearMonth.from(LocalDate.ofEpochDay(it.date)) == month }
                .sumOf { it.overtimeHours.toDouble() }
                .toFloat()
            month to hours
        }
    }

    val typeDays = remember(scoped) {
        ShiftType.entries.map { type ->
            type to scoped.count { it.shiftType() == type }
        }
    }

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
            Text(
                text = "共 ${records.size} 条记录",
                fontSize = 10.sp,
                color = InkFaint
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "统计",
                fontSize = 30.sp,
                fontWeight = FontWeight.SemiBold,
                color = Ink,
                letterSpacing = (-0.6).sp
            )
            Spacer(Modifier.weight(1f))
            SegmentedControl(
                isYear = scopeIsYear,
                modifier = Modifier.padding(bottom = 4.dp),
                onSelect = { scopeIsYear = it }
            )
        }

        Spacer(Modifier.height(18.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glass(corner = 28.dp, fillAlpha = 0.7f)
                .padding(horizontal = 22.dp, vertical = 20.dp)
        ) {
            Text(
                text = if (scopeIsYear) "${today.year} 年累计加班" else "本月累计加班",
                fontSize = 10.sp,
                letterSpacing = 2.sp,
                color = InkSoft
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = fmtHours(totalOvertime),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    letterSpacing = (-1.2).sp
                )
                Text(
                    text = "小时",
                    fontSize = 12.sp,
                    color = InkSoft,
                    modifier = Modifier.padding(start = 6.dp, bottom = 9.dp)
                )
            }
            if (scoped.isEmpty()) {
                Spacer(Modifier.height(2.dp))
                Text("还没有记录，去日历记一天班次", fontSize = 10.sp, color = InkFaint)
            } else {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "上班工时合计 ${fmtHours(totalWork)} 小时",
                    fontSize = 10.sp,
                    color = InkFaint
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniStat(label = "出勤天数", value = "$workDays 天")
                MiniDivider()
                MiniStat(label = "日均加班", value = "${fmtHours(averageOvertime)}h")
                MiniDivider()
                MiniStat(label = "最长单日", value = "${fmtHours(longestOvertime)}h")
            }
        }

        Spacer(Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glass(corner = 28.dp, fillAlpha = 0.5f)
                .padding(horizontal = 22.dp, vertical = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("近 6 个月加班", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                Spacer(Modifier.weight(1f))
                Text("单位：小时", fontSize = 9.sp, color = InkFaint)
            }
            Spacer(Modifier.height(18.dp))
            TrendBars(trend)
        }

        Spacer(Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glass(corner = 28.dp, fillAlpha = 0.5f)
                .padding(horizontal = 22.dp, vertical = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("班次分布", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                Spacer(Modifier.weight(1f))
                Text("按天数", fontSize = 9.sp, color = InkFaint)
            }
            Spacer(Modifier.height(10.dp))
            typeDays.forEach { (type, days) ->
                DistributionRow(type = type, days = days, totalDays = scoped.size)
            }
            Spacer(Modifier.height(6.dp))
            HorizontalDivider(thickness = 0.7.dp, color = Ink.copy(alpha = 0.07f))
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "休息 $restDays 天 · 请假 $leaveDays 天",
                    fontSize = 11.sp,
                    color = InkSoft
                )
                Spacer(Modifier.weight(1f))
                Text("出勤 $workDays 天", fontSize = 9.sp, color = InkFaint)
            }
        }

        Spacer(Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glass(corner = 28.dp, fillAlpha = 0.5f)
                .padding(horizontal = 22.dp, vertical = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("数据备份", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                Spacer(Modifier.weight(1f))
                Text("CSV · 只存本机", fontSize = 9.sp, color = InkFaint)
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DataActionPill("导出 CSV", primary = true, onClick = onExport)
                DataActionPill("导入 CSV", primary = false, onClick = onImport)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "导出后可自行备份到网盘或电脑；导入按日期覆盖同一天的老记录。",
                fontSize = 9.sp,
                color = InkFaint,
                lineHeight = 14.sp
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun RowScope.DataActionPill(
    label: String,
    primary: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(50))
            .background(if (primary) Accent else Color.White.copy(alpha = 0.6f))
            .border(
                width = 1.dp,
                color = if (primary) Color.Transparent else Color.White.copy(alpha = 0.92f),
                shape = RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (primary) Color.White else InkSoft,
            letterSpacing = 0.4.sp
        )
    }
}

@Composable
private fun SegmentedControl(
    isYear: Boolean,
    modifier: Modifier = Modifier,
    onSelect: (Boolean) -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.55f))
            .border(1.dp, Color.White.copy(alpha = 0.9f), RoundedCornerShape(50))
            .padding(3.dp)
    ) {
        Segment(label = "本月", selected = !isYear) { onSelect(false) }
        Segment(label = "本年", selected = isYear) { onSelect(true) }
    }
}

@Composable
private fun Segment(label: String, selected: Boolean, onClick: () -> Unit) {
    val background by animateColorAsState(
        targetValue = if (selected) Accent else Color.Transparent,
        label = "segmentBackground"
    )
    val foreground by animateColorAsState(
        targetValue = if (selected) Color.White else InkSoft,
        label = "segmentForeground"
    )
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = foreground
        )
    }
}

@Composable
private fun RowScope.MiniStat(label: String, value: String) {
    Column(modifier = Modifier.weight(1f)) {
        Text(label, fontSize = 9.sp, color = InkFaint, letterSpacing = 0.5.sp)
        Spacer(Modifier.height(3.dp))
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Ink)
    }
}

@Composable
private fun MiniDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(26.dp)
            .background(Ink.copy(alpha = 0.07f))
    )
}

@Composable
private fun TrendBars(trend: List<Pair<YearMonth, Float>>) {
    val maxValue = trend.maxOf { it.second }.coerceAtLeast(1f)
    val barAreaHeight = 88.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        trend.forEachIndexed { index, (month, hours) ->
            val isCurrent = index == trend.lastIndex
            val fraction = (hours / maxValue).coerceIn(0f, 1f)

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (hours > 0f) {
                    Text(
                        text = fmtHours(hours),
                        fontSize = 9.sp,
                        color = if (isCurrent) Accent else InkFaint,
                        fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal
                    )
                    Spacer(Modifier.height(4.dp))
                }
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(
                            if (hours <= 0f) 2.dp
                            else (barAreaHeight * fraction).coerceAtLeast(6.dp)
                        )
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isCurrent) {
                                Brush.verticalGradient(listOf(Accent, Accent.copy(alpha = 0.7f)))
                            } else {
                                Brush.verticalGradient(
                                    listOf(Color(0xFFC7CEFF), Color(0xFFE0E5FF))
                                )
                            }
                        )
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${month.monthValue}月",
                    fontSize = 9.sp,
                    color = if (isCurrent) Ink else InkFaint,
                    fontWeight = if (isCurrent) FontWeight.Medium else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun DistributionRow(type: ShiftType, days: Int, totalDays: Int) {
    val share = if (totalDays <= 0) 0f else days.toFloat() / totalDays
    val animatedShare by animateFloatAsState(
        targetValue = share,
        animationSpec = tween(durationMillis = 600),
        label = "typeShare"
    )

    Column(modifier = Modifier.padding(vertical = 7.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(type.tint)
            )
            Spacer(Modifier.width(7.dp))
            Text(type.label, fontSize = 12.sp, color = Ink, fontWeight = FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            Text(
                text = "$days 天",
                fontSize = 11.sp,
                color = InkSoft,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "${(share * 100).roundToInt()}%",
                fontSize = 9.sp,
                color = InkFaint
            )
        }
        Spacer(Modifier.height(7.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(50))
                .background(Ink.copy(alpha = 0.07f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedShare.coerceIn(0f, 1f))
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(type.tint.copy(alpha = 0.72f), type.tint)
                        )
                    )
            )
        }
    }
}
