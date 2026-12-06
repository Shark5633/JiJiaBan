package com.jijiaban.overtime.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jijiaban.overtime.data.OvertimeRecord
import com.jijiaban.overtime.data.ShiftType
import com.jijiaban.overtime.data.shiftType
import com.jijiaban.overtime.ui.theme.Accent
import com.jijiaban.overtime.ui.theme.Coral
import com.jijiaban.overtime.ui.theme.Ink
import com.jijiaban.overtime.ui.theme.InkFaint
import com.jijiaban.overtime.ui.theme.InkSoft
import java.time.DayOfWeek
import java.time.LocalDate

/**
 * 记录编辑弹层：班次类型 + 上班工时（默认 8 小时）+ 加班时长。
 *
 * @param onSave (上班工时, 加班时长, 班次, 备注)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordEditorSheet(
    date: LocalDate,
    existing: OvertimeRecord?,
    onDismiss: () -> Unit,
    onSave: (Float, Float, ShiftType, String) -> Unit,
    onDelete: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val initialType = existing?.shiftType() ?: defaultType(date)
    var type by remember { mutableStateOf(initialType) }
    var workHours by remember {
        mutableStateOf(existing?.workHours ?: initialType.defaultWorkHours)
    }
    var overtimeHours by remember { mutableStateOf(existing?.overtimeHours ?: 0f) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }

    val totalHours = if (type.isWorking) workHours + overtimeHours else overtimeHours

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFFAFBFE),
        contentColor = Ink,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        scrimColor = Color(0x33202A55),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 22.dp)
                .padding(top = 12.dp, bottom = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Ink.copy(alpha = 0.22f))
            )

            Spacer(Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${date.monthValue}月${date.dayOfMonth}日",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Ink,
                        letterSpacing = (-0.3).sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${date.weekLabel()} · ${date.year} 年",
                        fontSize = 10.sp,
                        color = InkFaint
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.65f))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "关闭",
                        modifier = Modifier.size(17.dp),
                        tint = InkSoft
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text("班次类型", fontSize = 10.sp, letterSpacing = 2.sp, color = InkFaint)
            Spacer(Modifier.height(8.dp))
            ShiftType.entries.chunked(3).forEachIndexed { index, rowTypes ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowTypes.forEach { item ->
                        TypeChip(
                            type = item,
                            selected = type == item,
                            modifier = Modifier.weight(1f)
                        ) {
                            type = item
                            workHours = when {
                                !item.isWorking -> 0f
                                workHours <= 0f -> item.defaultWorkHours
                                else -> workHours
                            }
                        }
                    }
                }
                if (index != ShiftType.entries.chunked(3).lastIndex) {
                    Spacer(Modifier.height(8.dp))
                }
            }

            Spacer(Modifier.height(16.dp))

            if (type.isWorking) {
                HourSection(
                    title = "上班工时",
                    hint = "默认 8 小时，可自选",
                    value = workHours,
                    valueColor = Ink,
                    step = 0.5f,
                    min = 0.5f,
                    max = 16f,
                    presets = listOf(4f, 6f, 8f, 10f, 12f),
                    presetSuffix = "h"
                ) { workHours = it }

                Spacer(Modifier.height(12.dp))
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(type.tint.copy(alpha = 0.08f))
                        .border(1.dp, type.tint.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(type.tint)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${type.label}不计上班工时",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = type.tint
                        )
                        Spacer(Modifier.weight(1f))
                        Text("上班 0 小时", fontSize = 10.sp, color = InkFaint)
                    }
                }

                Spacer(Modifier.height(12.dp))
            }

            HourSection(
                title = "加班时长",
                hint = if (type.isWorking) "当天合计 ${fmtHours(totalHours)} 小时" else "休息日加班也能记",
                value = overtimeHours,
                valueColor = if (overtimeHours > 0f) Accent else Ink,
                step = 0.5f,
                min = 0f,
                max = 16f,
                presets = listOf(0f, 1f, 2f, 3f, 4f, 6f),
                presetSuffix = "h"
            ) { overtimeHours = it }

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.72f))
                    .border(1.dp, Color.White, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                if (note.isEmpty()) {
                    Text(
                        text = "备注：例如夜班补贴",
                        fontSize = 12.sp,
                        color = InkFaint.copy(alpha = 0.75f)
                    )
                }
                BasicTextField(
                    value = note,
                    onValueChange = { note = it },
                    textStyle = TextStyle(fontSize = 12.sp, color = Ink),
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = {
                    onSave(
                        if (type.isWorking) workHours else 0f,
                        overtimeHours,
                        type,
                        note
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Accent,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (existing == null) "保存记录" else "更新记录",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            if (existing != null) {
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = Coral
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "删除这条记录",
                        fontSize = 11.sp,
                        color = Coral
                    )
                }
            }
        }
    }
}

/** 一组时长选择：标题 + 数值 + 加减 + 快捷值 */
@Composable
private fun HourSection(
    title: String,
    hint: String,
    value: Float,
    valueColor: Color,
    step: Float,
    min: Float,
    max: Float,
    presets: List<Float>,
    presetSuffix: String,
    onChange: (Float) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 10.sp, letterSpacing = 2.sp, color = InkFaint)
        Spacer(Modifier.width(8.dp))
        Text(hint, fontSize = 9.sp, color = InkFaint.copy(alpha = 0.75f))
        Spacer(Modifier.weight(1f))
        Text("按 0.5 小时调整", fontSize = 9.sp, color = InkFaint.copy(alpha = 0.7f))
    }
    Spacer(Modifier.height(2.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.Bottom) {
            Text(
                text = fmtHours(value),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                letterSpacing = (-1.2).sp
            )
            Text(
                text = "小时",
                fontSize = 11.sp,
                color = InkSoft,
                modifier = Modifier.padding(start = 5.dp, bottom = 7.dp)
            )
        }
        StepperButton(label = "−") { onChange((value - step).coerceAtLeast(min)) }
        Spacer(Modifier.width(8.dp))
        StepperButton(label = "+") { onChange((value + step).coerceAtMost(max)) }
    }

    Spacer(Modifier.height(6.dp))

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        presets.forEach { preset ->
            QuickChip(
                label = "${fmtHours(preset)}$presetSuffix",
                selected = value == preset,
                modifier = Modifier.weight(1f)
            ) { onChange(preset) }
        }
    }
}

@Composable
private fun StepperButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.75f))
            .border(1.dp, Color.White, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Ink
        )
    }
}

@Composable
private fun QuickChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(
                if (selected) Accent.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.6f)
            )
            .border(
                1.dp,
                if (selected) Accent.copy(alpha = 0.35f) else Color.White,
                RoundedCornerShape(11.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = if (selected) Accent else InkSoft
        )
    }
}

@Composable
private fun TypeChip(type: ShiftType, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) Accent else Color.White.copy(alpha = 0.62f))
            .border(
                1.dp,
                if (selected) Accent else Color.White,
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (selected) Color.White else type.tint)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = type.label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (selected) Color.White else Ink
            )
        }
    }
}

private fun defaultType(date: LocalDate): ShiftType =
    if (isRestDay(date)) ShiftType.REST else ShiftType.DAY

private fun isRestDay(date: LocalDate): Boolean =
    date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY
