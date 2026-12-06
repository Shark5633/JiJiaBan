package com.jijiaban.overtime.data

import java.time.LocalDate

/**
 * CSV 备份格式（v2）：date,type,workHours,overtimeHours,note
 *
 * - date：ISO yyyy-MM-dd
 * - type：中文班次名 / 枚举名 / 数字 key
 * - workHours：上班工时，默认 8
 * - overtimeHours：加班时长
 * - note：备注，支持逗号与引号
 *
 * 兼容旧格式 date,hours,type,note（hours 视为加班时长，上班工时按班次取默认值），
 * 也兼容更早的「工作日 / 周末 / 节假日」类型。
 */
object CsvCodec {

    private const val HEADER = "date,type,workHours,overtimeHours,note"

    private enum class Format { UNKNOWN, V2, V1 }

    fun encode(records: List<OvertimeRecord>): String = buildString {
        // BOM 让 Windows 上的 Excel 直接用 UTF-8 打开中文备注
        append('\uFEFF')
        append(HEADER).append('\n')
        records.sortedBy { it.date }.forEach { record ->
            append(LocalDate.ofEpochDay(record.date).toString()).append(',')
            append(record.shiftType().label).append(',')
            append(fmt(record.workHours)).append(',')
            append(fmt(record.overtimeHours)).append(',')
            append(quote(record.note)).append('\n')
        }
    }

    /** 解析失败的行会被跳过，返回能识别的记录 */
    fun decode(text: String): List<OvertimeRecord> {
        val result = mutableListOf<OvertimeRecord>()
        var format = Format.UNKNOWN

        text.lineSequence().forEach { rawLine ->
            val line = rawLine.removePrefix("\uFEFF")
            if (line.isBlank()) return@forEach
            val cells = split(line)
            if (cells.isEmpty()) return@forEach

            val first = cells[0].trim()
            if (first.equals("date", ignoreCase = true)) {
                format = when (cells.getOrNull(1)?.trim()?.lowercase()) {
                    "type" -> Format.V2
                    "hours" -> Format.V1
                    else -> Format.UNKNOWN
                }
                return@forEach
            }

            val date = runCatching { LocalDate.parse(first) }.getOrNull() ?: return@forEach
            val rowFormat = if (format == Format.UNKNOWN) guess(cells) else format

            val record = when (rowFormat) {
                Format.V2 -> parseV2(cells, date)
                else -> parseV1(cells, date)
            } ?: return@forEach
            result += record
        }
        return result
    }

    /** date,type,workHours,overtimeHours,note */
    private fun parseV2(cells: List<String>, date: LocalDate): OvertimeRecord? {
        val type = parseType(cells.getOrNull(1)?.trim().orEmpty())
        val work = cells.getOrNull(2)?.trim()?.toFloatOrNull() ?: type.defaultWorkHours
        val overtime = cells.getOrNull(3)?.trim()?.toFloatOrNull() ?: 0f
        if (work < 0f || overtime < 0f) return null
        val note = cells.getOrNull(4)?.trim().orEmpty()
        return OvertimeRecord(
            date = date.toEpochDay(),
            workHours = work,
            overtimeHours = overtime,
            type = type.key,
            note = note
        )
    }

    /** date,hours,type,note，hours 视为加班时长 */
    private fun parseV1(cells: List<String>, date: LocalDate): OvertimeRecord? {
        val overtime = cells.getOrNull(1)?.trim()?.toFloatOrNull() ?: return null
        if (overtime < 0f) return null
        val type = parseType(cells.getOrNull(2)?.trim().orEmpty())
        val note = cells.getOrNull(3)?.trim().orEmpty()
        return OvertimeRecord(
            date = date.toEpochDay(),
            workHours = type.defaultWorkHours,
            overtimeHours = overtime,
            type = type.key,
            note = note
        )
    }

    /** 无表头时猜测：第二列是数字且第三列不是数字 → 旧格式 */
    private fun guess(cells: List<String>): Format {
        val second = cells.getOrNull(1)?.trim().orEmpty()
        val third = cells.getOrNull(2)?.trim().orEmpty()
        return if (second.toFloatOrNull() != null && third.toFloatOrNull() == null) {
            Format.V1
        } else {
            Format.V2
        }
    }

    private fun parseType(value: String): ShiftType {
        ShiftType.entries.firstOrNull {
            value.equals(it.label, ignoreCase = true) || value.equals(it.name, ignoreCase = true)
        }?.let { return it }
        // 旧版本导出用的三种类型
        when (value) {
            "工作日" -> return ShiftType.DAY
            "周末", "节假日" -> return ShiftType.REST
        }
        return when (value.toIntOrNull()) {
            1 -> ShiftType.EARLY
            2 -> ShiftType.MID
            3 -> ShiftType.NIGHT
            4 -> ShiftType.REST
            5 -> ShiftType.LEAVE
            else -> ShiftType.DAY
        }
    }

    private fun fmt(hours: Float): String =
        if (hours % 1f == 0f) hours.toInt().toString() else hours.toString()

    private fun quote(value: String): String {
        if (value.isEmpty()) return ""
        val needsQuote = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuote) "\"" + value.replace("\"", "\"\"") + "\"" else value
    }

    /** 按逗号切分，尊重双引号包裹字段 */
    private fun split(line: String): List<String> {
        val cells = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var index = 0
        while (index < line.length) {
            val ch = line[index]
            when {
                inQuotes && ch == '"' && index + 1 < line.length && line[index + 1] == '"' -> {
                    current.append('"')
                    index++
                }
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    cells += current.toString()
                    current.clear()
                }
                else -> current.append(ch)
            }
            index++
        }
        cells += current.toString()
        return cells
    }
}
