package com.jijiaban.overtime.ui

import androidx.compose.ui.graphics.Color
import com.jijiaban.overtime.data.ShiftType
import com.jijiaban.overtime.ui.theme.Accent
import com.jijiaban.overtime.ui.theme.Amber
import com.jijiaban.overtime.ui.theme.Coral
import com.jijiaban.overtime.ui.theme.Mint
import com.jijiaban.overtime.ui.theme.Slate
import com.jijiaban.overtime.ui.theme.Violet
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.roundToInt

/** 0.5 步进的时长，整数不带小数点 */
fun fmtHours(value: Float): String {
    val h = (value * 10).roundToInt() / 10f
    return if (h % 1f == 0f) h.toInt().toString() else h.toString()
}

fun LocalDate.weekLabel(): String = when (dayOfWeek) {
    DayOfWeek.MONDAY -> "周一"
    DayOfWeek.TUESDAY -> "周二"
    DayOfWeek.WEDNESDAY -> "周三"
    DayOfWeek.THURSDAY -> "周四"
    DayOfWeek.FRIDAY -> "周五"
    DayOfWeek.SATURDAY -> "周六"
    DayOfWeek.SUNDAY -> "周日"
}

/** 每种班次一个代表色：蓝 / 橙 / 绿 / 紫 / 灰 / 珊瑚 */
val ShiftType.tint: Color
    get() = when (this) {
        ShiftType.DAY -> Accent
        ShiftType.EARLY -> Amber
        ShiftType.MID -> Mint
        ShiftType.NIGHT -> Violet
        ShiftType.REST -> Slate
        ShiftType.LEAVE -> Coral
    }
