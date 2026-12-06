package com.jijiaban.overtime.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 一天的记录。date 存 LocalDate.toEpochDay()，一天最多一条。
 *
 * @param overtimeHours 加班时长（小时），数据库列名沿用历史的 hours
 * @param workHours     上班工时（小时），默认 8 小时，可自行调整
 */
@Entity(
    tableName = "overtime_records",
    indices = [Index(value = ["date"], unique = true)]
)
data class OvertimeRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val date: Long,
    @ColumnInfo(name = "hours") val overtimeHours: Float = 0f,
    val workHours: Float = 8f,
    val type: Int = ShiftType.DAY.key,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * 班次类型。白班 / 早班 / 中班 / 晚班计上班工时，休息 / 请假不计。
 * key 写入数据库与 CSV，只增不改。
 */
enum class ShiftType(val key: Int) {
    DAY(0),
    EARLY(1),
    MID(2),
    NIGHT(3),
    REST(4),
    LEAVE(5);

    val label: String
        get() = when (this) {
            DAY -> "白班"
            EARLY -> "早班"
            MID -> "中班"
            NIGHT -> "晚班"
            REST -> "休息"
            LEAVE -> "请假"
        }

    /** 日历格子里用的单字 */
    val shortLabel: String
        get() = when (this) {
            DAY -> "白"
            EARLY -> "早"
            MID -> "中"
            NIGHT -> "晚"
            REST -> "休"
            LEAVE -> "假"
        }

    /** 只有上班的班次才计上班工时 */
    val isWorking: Boolean
        get() = this == DAY || this == EARLY || this == MID || this == NIGHT

    /** 新建记录时的默认上班工时 */
    val defaultWorkHours: Float
        get() = if (isWorking) 8f else 0f
}

fun OvertimeRecord.shiftType(): ShiftType =
    ShiftType.entries.firstOrNull { it.key == type } ?: ShiftType.DAY

/** 上班工时 + 加班时长 */
val OvertimeRecord.totalHours: Float
    get() = workHours + overtimeHours

/** 加班时长合计（休息 / 请假的加班也算） */
fun Iterable<OvertimeRecord>.overtimeSum(): Float =
    sumOf { it.overtimeHours.toDouble() }.toFloat()

/** 上班工时合计（休息 / 请假的上班工时恒为 0） */
fun Iterable<OvertimeRecord>.workHoursSum(): Float =
    sumOf { it.workHours.toDouble() }.toFloat()
