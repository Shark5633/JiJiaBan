package com.jijiaban.overtime.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jijiaban.overtime.data.CsvCodec
import com.jijiaban.overtime.data.CsvFile
import com.jijiaban.overtime.data.RecordRepository
import com.jijiaban.overtime.ui.components.AuroraBackground
import com.jijiaban.overtime.ui.components.glass
import com.jijiaban.overtime.ui.theme.Accent
import com.jijiaban.overtime.ui.theme.InkSoft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun JiaBanApp(repository: RecordRepository) {
    val scope = rememberCoroutineScope()
    val records by repository.observeAll()
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val recordsByDate = remember(records) {
        records.associateBy { LocalDate.ofEpochDay(it.date) }
    }
    val context = LocalContext.current

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = runCatching {
                    val snapshot = repository.snapshot()
                    val csv = CsvCodec.encode(snapshot)
                    withContext(Dispatchers.IO) {
                        CsvFile.write(context.contentResolver, uri, csv)
                    }
                    snapshot.size
                }
                val message = result.fold(
                    onSuccess = { "已导出 $it 条记录" },
                    onFailure = { "导出失败：${it.message ?: "未知错误"}" }
                )
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = runCatching {
                    val text = withContext(Dispatchers.IO) {
                        CsvFile.read(context.contentResolver, uri)
                    }
                    val parsed = CsvCodec.decode(text)
                    if (parsed.isNotEmpty()) repository.importAll(parsed)
                    parsed.size
                }
                val message = result.fold(
                    onSuccess = { if (it == 0) "文件里没有识别到记录" else "已导入 $it 条记录" },
                    onFailure = { "导入失败：${it.message ?: "未知错误"}" }
                )
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var monthIso by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
    var editorDay by rememberSaveable { mutableLongStateOf(-1L) }

    val month = remember(monthIso) { YearMonth.parse(monthIso) }
    val editingDate = if (editorDay >= 0L) LocalDate.ofEpochDay(editorDay) else null

    Box(modifier = Modifier.fillMaxSize()) {
        AuroraBackground()

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing.only(
                WindowInsetsSides.Horizontal + WindowInsetsSides.Top
            ),
            bottomBar = {
                GlassTabBar(selected = selectedTab, onSelect = { selectedTab = it })
            }
        ) { padding ->
            if (selectedTab == 0) {
                CalendarScreen(
                    month = month,
                    recordsByDate = recordsByDate,
                    selectedDate = editingDate,
                    onMonthChange = { monthIso = it.toString() },
                    onDateClick = { editorDay = it.toEpochDay() },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            } else {
                StatsScreen(
                    records = records,
                    onExport = { exportLauncher.launch("记加班-${LocalDate.now()}.csv") },
                    onImport = { importLauncher.launch(arrayOf("text/*")) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            }
        }
    }

    editingDate?.let { date ->
        RecordEditorSheet(
            date = date,
            existing = recordsByDate[date],
            onDismiss = { editorDay = -1L },
            onSave = { workHours, overtimeHours, type, note ->
                scope.launch { repository.save(date, type, workHours, overtimeHours, note) }
                editorDay = -1L
            },
            onDelete = {
                scope.launch { repository.delete(date) }
                editorDay = -1L
            }
        )
    }
}

@Composable
private fun GlassTabBar(selected: Int, onSelect: (Int) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0x00F4F7FF), Color(0xB3F4F7FF), Color(0xFFF4F7FF))
                )
            )
            .navigationBarsPadding()
            .padding(start = 56.dp, end = 56.dp, top = 16.dp, bottom = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .glass(corner = 30.dp, fillAlpha = 0.78f)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TabItem(
                selected = selected == 0,
                label = "日历",
                icon = { color ->
                    Icon(
                        imageVector = Icons.Rounded.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = color
                    )
                },
                modifier = Modifier.weight(1f),
                onClick = { onSelect(0) }
            )
            TabItem(
                selected = selected == 1,
                label = "统计",
                icon = { color -> BarsGlyph(color) },
                modifier = Modifier.weight(1f),
                onClick = { onSelect(1) }
            )
        }
    }
}

@Composable
private fun TabItem(
    selected: Boolean,
    label: String,
    icon: @Composable (Color) -> Unit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val background by animateColorAsState(
        targetValue = if (selected) Accent else Color.Transparent,
        label = "tabBackground"
    )
    val foreground by animateColorAsState(
        targetValue = if (selected) Color.White else InkSoft,
        label = "tabForeground"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(background)
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon(foreground)
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = foreground,
            letterSpacing = 0.5.sp
        )
    }
}

/** 统计页签的小图标：三根高低不同的柱 */
@Composable
private fun BarsGlyph(color: Color) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val barWidth = size.width * 0.18f
        val gap = size.width * 0.14f
        val ratios = listOf(0.5f, 0.76f, 1f)
        ratios.forEachIndexed { index, ratio ->
            val left = index * (barWidth + gap)
            val top = size.height * (1f - ratio)
            drawRoundRect(
                color = color,
                topLeft = Offset(left, top),
                size = Size(barWidth, size.height - top),
                cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
            )
        }
    }
}
