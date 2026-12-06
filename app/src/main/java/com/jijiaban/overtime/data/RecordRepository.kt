package com.jijiaban.overtime.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class RecordRepository(private val dao: RecordDao) {

    fun observeAll(): Flow<List<OvertimeRecord>> = dao.observeAll()

    suspend fun get(day: LocalDate): OvertimeRecord? = dao.findByDate(day.toEpochDay())

    /**
     * 保存一天的记录。
     * @param workHours 上班工时（休息 / 请假传 0）
     * @param overtimeHours 加班时长
     */
    suspend fun save(
        day: LocalDate,
        type: ShiftType,
        workHours: Float,
        overtimeHours: Float,
        note: String
    ) {
        val epochDay = day.toEpochDay()
        val existing = dao.findByDate(epochDay)
        val record = existing?.copy(
            workHours = workHours,
            overtimeHours = overtimeHours,
            type = type.key,
            note = note,
            updatedAt = System.currentTimeMillis()
        ) ?: OvertimeRecord(
            date = epochDay,
            workHours = workHours,
            overtimeHours = overtimeHours,
            type = type.key,
            note = note
        )
        dao.upsert(record)
    }

    suspend fun delete(day: LocalDate) = dao.deleteByDate(day.toEpochDay())

    suspend fun snapshot(): List<OvertimeRecord> = dao.getAll()

    /** 导入：按日期覆盖同一天的旧记录 */
    suspend fun importAll(records: List<OvertimeRecord>) = dao.upsertAll(records)
}
