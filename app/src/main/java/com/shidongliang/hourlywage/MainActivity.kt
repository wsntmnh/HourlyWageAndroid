package com.shidongliang.hourlywage

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.delay
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

// MARK: - 配色

object C {
    val bg = Color(0xFFEEF2EF)
    val ink = Color(0xFF12241F)
    val ink2 = Color(0xFF4B625A)
    val ink3 = Color(0xFF7D918A)
    val brand = Color(0xFF0F766E)
    val brandSoft = Color(0xFFEAF6F0)
    val dark1 = Color(0xFF144438)
    val dark2 = Color(0xFF0B241F)
    val dark3 = Color(0xFF091D19)
}

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Repo.init(this)
        setContent { WageRoot() }
    }
}

// MARK: - 根视图

@Composable
private fun WageRoot() {
    val activity = LocalContext.current as FragmentActivity
    var showSplash by remember { mutableStateOf(true) }
    var locked by remember { mutableStateOf(Repo.lockEnabled) }

    LaunchedEffect(Unit) {
        delay(1300)
        showSplash = false
    }

    DisposableEffect(activity) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && Repo.lockEnabled) locked = true
        }
        activity.lifecycle.addObserver(observer)
        onDispose { activity.lifecycle.removeObserver(observer) }
    }

    Box(Modifier.fillMaxSize().background(C.bg)) {
        HomeScreen()

        AnimatedVisibility(
            visible = showSplash,
            enter = EnterTransition.None,
            exit = fadeOut(tween(420))
        ) { SplashScreen() }

        if (locked) LockScreen(onUnlock = { locked = false })
    }
}

@Composable
private fun SplashScreen() {
    BoxWithConstraints(Modifier.fillMaxSize().background(C.bg)) {
        Image(
            painter = painterResource(R.drawable.launch_art),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = maxHeight * 0.53f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("工时账本", color = C.ink, fontSize = 30.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 3.sp)
            Spacer(Modifier.height(9.dp))
            Text("记录每一小时 · 算清每一分钱", color = C.ink2, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}

// MARK: - 背景

@Composable
private fun GlassBackdrop() {
    Canvas(Modifier.fillMaxSize()) {
        drawRect(C.bg)
        drawCircle(
            Brush.radialGradient(listOf(Color(0x996FD9BE), Color.Transparent), center = Offset(size.width * 0.12f, size.height * 0.12f), radius = size.width * 0.85f),
            radius = size.width * 0.85f,
            center = Offset(size.width * 0.12f, size.height * 0.12f)
        )
        drawCircle(
            Brush.radialGradient(listOf(Color(0x808FC8FF), Color.Transparent), center = Offset(size.width * 0.92f, size.height * 0.24f), radius = size.width * 0.75f),
            radius = size.width * 0.75f,
            center = Offset(size.width * 0.92f, size.height * 0.24f)
        )
        drawCircle(
            Brush.radialGradient(listOf(Color(0x6BFFE0A8), Color.Transparent), center = Offset(size.width * 0.18f, size.height * 0.72f), radius = size.width * 0.7f),
            radius = size.width * 0.7f,
            center = Offset(size.width * 0.18f, size.height * 0.72f)
        )
        drawCircle(
            Brush.radialGradient(listOf(Color(0x4DB9AEFF), Color.Transparent), center = Offset(size.width * 0.86f, size.height * 0.88f), radius = size.width * 0.65f),
            radius = size.width * 0.65f,
            center = Offset(size.width * 0.86f, size.height * 0.88f)
        )
    }
}

private fun Modifier.glassCard(radius: Int = 20, alpha: Float = 0.55f): Modifier = this
    .shadow(10.dp, RoundedCornerShape(radius.dp), clip = false)
    .clip(RoundedCornerShape(radius.dp))
    .background(Color.White.copy(alpha = alpha))
    .border(1.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(radius.dp))

// MARK: - 首页

@Composable
private fun HomeScreen() {
    val context = LocalContext.current
    var month by remember { mutableStateOf(DateKit.currentMonth()) }
    var showAll by remember { mutableStateOf(false) }
    var showNew by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<WorkRecord?>(null) }
    var pendingDelete by remember { mutableStateOf<WorkRecord?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var showMonthPicker by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    val monthArg: String? = if (showAll) null else month
    val totalMinutes = Repo.totalMinutes(monthArg)
    val totalWage = Repo.totalWage(monthArg)
    val dayCount = Repo.dayCount(monthArg)
    val groups = Repo.groups(monthArg)
    val visibleGroups = if (Repo.listDays > 0) groups.take(Repo.listDays) else groups

    Box(Modifier.fillMaxSize()) {
        GlassBackdrop()

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    TopBar(
                        onSettings = { showSettings = true },
                        onAdd = { showNew = true },
                        onExportCsv = {
                            if (Repo.records.isEmpty()) {
                                message = "还没有可导出的记录"
                            } else {
                                CsvExporter.pending = Repo.csv()
                                CsvExporter.launchName = "工时账本-${DateKit.todayKey()}.csv"
                                CsvExporter.request = true
                            }
                        }
                    )
                    Spacer(Modifier.height(14.dp))
                    SummaryCard(
                        monthArg = monthArg,
                        totalWage = totalWage,
                        totalMinutes = totalMinutes,
                        dayCount = dayCount
                    )
                    Spacer(Modifier.height(14.dp))
                    CalendarCard(records = Repo.records.toList())
                    Spacer(Modifier.height(14.dp))
                    AddButton { showNew = true }
                }
            }

            item {
                ListHeader(
                    monthArg = monthArg,
                    listDays = Repo.listDays,
                    onPickMonth = { showMonthPicker = true }
                )
            }

            if (visibleGroups.isEmpty()) {
                item {
                    EmptyState(Modifier.padding(horizontal = 16.dp, vertical = 18.dp))
                }
            } else {
                items(visibleGroups, key = { it.dateKey }) { group ->
                    DayGroupCard(
                        group = group,
                        onEdit = { editing = it },
                        onDelete = { pendingDelete = it }
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }

            item {
                Text(
                    "数据只存在本机。换机请在设置里「导出备份文件」，新机器再「导入备份文件」。",
                    color = C.ink3,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)
                )
            }
        }

        // 导出 CSV 的 SAF 入口
        val csvLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("text/csv")
        ) { uri ->
            if (uri != null) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(CsvExporter.pending.toByteArray()) }
                }
                message = "已导出 CSV"
            }
        }
        LaunchedEffect(CsvExporter.request) {
            if (CsvExporter.request) {
                CsvExporter.request = false
                csvLauncher.launch(CsvExporter.launchName)
            }
        }
    }

    if (showNew || editing != null) {
        EditorDialog(
            record = editing,
            defaultRate = Repo.defaultRate,
            onDismiss = { showNew = false; editing = null },
            onSave = { record ->
                if (editing != null) Repo.update(record) else Repo.add(record)
                showNew = false
                editing = null
                message = "已保存"
            },
            onDelete = { record ->
                Repo.delete(record.id)
                showNew = false
                editing = null
                message = "已删除"
            }
        )
    }

    if (showMonthPicker) {
        MonthPickerDialog(
            currentMonth = monthArg,
            months = Repo.months(),
            onDismiss = { showMonthPicker = false },
            onPick = { picked ->
                if (picked == null) {
                    showAll = true
                } else {
                    showAll = false
                    month = picked
                }
                showMonthPicker = false
            }
        )
    }

    if (showSettings) {
        SettingsDialog(
            onDismiss = { showSettings = false },
            onMessage = { message = it }
        )
    }

    pendingDelete?.let { record ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("删除这条记录？") },
            text = {
                Text("${record.dateKey} ${record.startText}–${record.endText} · ${Fmt.money(record.wage)}\n删除后无法恢复。")
            },
            confirmButton = {
                TextButton(onClick = {
                    Repo.delete(record.id)
                    pendingDelete = null
                    message = "已删除"
                }) { Text("删除", color = Color(0xFFB3261E)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("取消") }
            }
        )
    }

    message?.let { text ->
        AlertDialog(
            onDismissRequest = { message = null },
            title = { Text("提示") },
            text = { Text(text) },
            confirmButton = { TextButton(onClick = { message = null }) { Text("好") } }
        )
    }
}

/** CSV 导出用的小中转，避免把大字符串塞进 lamba 捕获 */
object CsvExporter {
    var pending: String = ""
    var launchName: String = "工时账本.csv"
    var request by mutableStateOf(false)
}

// MARK: - 顶部

@Composable
private fun TopBar(onSettings: () -> Unit, onAdd: () -> Unit, onExportCsv: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("工时账本", color = C.ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("小时工 · 按天结算", color = C.ink3, fontSize = 12.sp)
        }
        var menu by remember { mutableStateOf(false) }
        Box {
            IconButton(
                onClick = { menu = true },
                modifier = Modifier.size(38.dp).glassCard(19, 0.5f)
            ) { Icon(Icons.Filled.MoreVert, contentDescription = "更多", tint = C.ink) }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text("记一笔工时") }, onClick = { menu = false; onAdd() })
                DropdownMenuItem(text = { Text("导出 CSV") }, onClick = { menu = false; onExportCsv() })
            }
        }
        Spacer(Modifier.width(8.dp))
        IconButton(
            onClick = onSettings,
            modifier = Modifier.size(38.dp).glassCard(19, 0.5f)
        ) { Icon(Icons.Filled.Settings, contentDescription = "设置", tint = C.ink) }
    }
}

// MARK: - 汇总卡

@Composable
private fun SummaryCard(monthArg: String?, totalWage: Double, totalMinutes: Int, dayCount: Int) {
    Box(
        Modifier
            .fillMaxWidth()
            .shadow(22.dp, RoundedCornerShape(26.dp), clip = false)
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(C.dark1, C.dark2, C.dark3)))
            .border(
                1.dp,
                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.1f))),
                RoundedCornerShape(26.dp)
            )
            .padding(20.dp)
    ) {
        Column {
            Text(
                "HOURLY LEDGER", color = Color(0xFF8FC4B1), fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold, letterSpacing = 2.4.sp
            )
            Spacer(Modifier.height(6.dp))
            Text("小时工工资计算", color = Color(0xFFF2FAF6), fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (monthArg == null) "合计工资" else DateKit.shortMonth(monthArg) + "工资",
                        color = Color(0xFF93C3B2), fontSize = 12.sp
                    )
                    Spacer(Modifier.height(7.dp))
                    Row {
                        Text("¥", color = Color(0xFFBFE6D7), fontSize = 17.sp)
                        Text(
                            Fmt.plainMoney(totalWage),
                            color = Color(0xFFF4FBF7),
                            fontSize = 38.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    StatLine("工时", Fmt.hours(totalMinutes) + " h")
                    Spacer(Modifier.height(9.dp))
                    StatLine("出勤", "$dayCount 天")
                }
            }
        }
    }
}

@Composable
private fun StatLine(title: String, value: String) {
    Row {
        Text(title, color = Color(0xFF8AB8A7), fontSize = 11.5.sp)
        Spacer(Modifier.width(6.dp))
        Text(value, color = Color(0xFFE4F5EE), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun AddButton(onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .shadow(14.dp, RoundedCornerShape(16.dp), clip = false)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF13867C), Color(0xFF0C655C))))
            .border(
                1.dp,
                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.1f))),
                RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 15.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("记一笔工时", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// MARK: - 月历卡

private data class DayStat(
    val minutes: Int = 0,
    val wage: Double = 0.0,
    val count: Int = 0,
    val breakMinutes: Int = 0,
    val firstStart: Int? = null,
    val lastEnd: Int? = null
)

@Composable
private fun CalendarCard(records: List<WorkRecord>) {
    var anchor by remember { mutableStateOf(DateKit.currentMonth()) }
    var selected by remember { mutableStateOf<String?>(null) }

    val dayMap = remember(records, anchor) {
        val map = HashMap<String, DayStat>()
        records.forEach { r ->
            if (DateKit.monthOf(r.dateKey) != anchor) return@forEach
            val old = map[r.dateKey] ?: DayStat()
            map[r.dateKey] = DayStat(
                minutes = old.minutes + r.workMinutes,
                wage = old.wage + r.wage,
                count = old.count + 1,
                breakMinutes = old.breakMinutes + r.breakMinutes,
                firstStart = minOf(old.firstStart ?: r.startMinutes, r.startMinutes),
                lastEnd = maxOf(old.lastEnd ?: (r.startMinutes + r.spanMinutes), r.startMinutes + r.spanMinutes)
            )
        }
        map
    }

    val monthMinutes = dayMap.values.sumOf { it.minutes }
    val monthWage = dayMap.values.sumOf { it.wage }
    val monthDays = dayMap.size
    val maxMinutes = maxOf(dayMap.values.maxOfOrNull { it.minutes } ?: 0, 1)

    Column(Modifier.fillMaxWidth().glassCard(22).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(DateKit.monthLabel(anchor), color = C.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            if (anchor == DateKit.currentMonth()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    "本月", color = Color(0xFF0C5E56), fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(C.brandSoft)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { anchor = DateKit.addMonths(anchor, -1); selected = null }, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = "上个月", tint = C.ink2)
            }
            IconButton(onClick = { anchor = DateKit.addMonths(anchor, 1); selected = null }, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Filled.KeyboardArrowRight, contentDescription = "下个月", tint = C.ink2)
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(Modifier.fillMaxWidth()) {
            DateKit.weekHeader.forEach { label ->
                Text(
                    label, color = C.ink3, fontSize = 10.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        val totalDays = DateKit.daysInMonth(anchor)
        val leading = DateKit.leadingBlanks(anchor)
        val cells: List<Int?> = buildList {
            repeat(leading) { add(null) }
            for (d in 1..totalDays) add(d)
            while (size % 7 != 0) add(null)
        }
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    if (day == null) {
                        Spacer(Modifier.weight(1f).height(44.dp))
                    } else {
                        val key = DateKit.dateInMonth(anchor, day)
                        val stat = dayMap[key]
                        val isSelected = selected == key
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) C.brandSoft else Color.Transparent)
                                .clickable { selected = if (isSelected) null else key },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "$day",
                                color = if (isSelected) C.brand else C.ink,
                                fontSize = 12.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                            Spacer(Modifier.height(3.dp))
                            val ratio = (stat?.minutes ?: 0).toFloat() / maxMinutes
                            Box(
                                Modifier
                                    .width(14.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        if ((stat?.count ?: 0) > 0)
                                            C.brand.copy(alpha = 0.28f + 0.62f * ratio)
                                        else Color.Transparent
                                    )
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = Color(0xFFE2EAE5))
        Spacer(Modifier.height(8.dp))

        val picked = selected?.let { dayMap[it] }
        if (selected != null && picked != null) {
            val start = WorkRecord.fmtTime(picked.firstStart ?: 0)
            var endAbs = picked.lastEnd ?: 0
            val overnight = endAbs > 1440
            if (overnight) endAbs -= 1440
            val end = WorkRecord.fmtTime(endAbs)
            Column {
                Text(
                    "${DateKit.dayNumber(selected!!)} 日　$start–$end　·　休 ${Fmt.hours(picked.breakMinutes)} 小时".replace("休 0 小时", "无休息"),
                    color = C.ink2, fontSize = 12.sp
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${picked.count} 条 · ${Fmt.hours(picked.minutes)} 小时", color = C.ink3, fontSize = 11.5.sp)
                    Spacer(Modifier.weight(1f))
                    Text(Fmt.money(picked.wage), color = C.brand, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else if (selected != null) {
            Text("${DateKit.dayNumber(selected!!)} 日 · 这天没有记录", color = C.ink3, fontSize = 12.sp)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$monthDays 天 · ${Fmt.hours(monthMinutes)} 小时", color = C.ink3, fontSize = 11.5.sp)
                Spacer(Modifier.weight(1f))
                Text(Fmt.money(monthWage), color = C.brand, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// MARK: - 列表头

@Composable
private fun ListHeader(monthArg: String?, listDays: Int, onPickMonth: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("每日工资", color = C.ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(8.dp))
        Text(
            if (listDays == 0) "全部" else "最近 $listDays 天",
            color = C.ink3, fontSize = 10.5.sp
        )
        Spacer(Modifier.weight(1f))
        Row(
            Modifier
                .glassCard(14, 0.5f)
                .clickable { onPickMonth() }
                .padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                monthArg?.let { DateKit.monthLabel(it) } ?: "全部",
                color = C.ink2, fontSize = 12.5.sp, maxLines = 1
            )
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = C.ink2, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().glassCard(20).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("这个月还没有记录", color = C.ink2, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(6.dp))
        Text("点上面的「记一笔工时」开始记账", color = C.ink3, fontSize = 12.sp)
    }
}

// MARK: - 一天的分组

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun DayGroupCard(group: DayGroup, onEdit: (WorkRecord) -> Unit, onDelete: (WorkRecord) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).glassCard(20)) {
        Row(
            Modifier.fillMaxWidth().background(Color.White.copy(alpha = 0.3f)).padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(DateKit.dayLabel(group.dateKey), color = C.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            if (group.dateKey == DateKit.todayKey()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    "今天", color = Color(0xFF0C5E56), fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clip(RoundedCornerShape(5.dp)).background(C.brandSoft)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            Text("${Fmt.hours(group.totalMinutes)} 小时", color = C.ink3, fontSize = 11.5.sp)
            Spacer(Modifier.width(8.dp))
            Text(Fmt.money(group.totalWage), color = C.brand, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }

        group.records.forEachIndexed { index, record ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = { onEdit(record) },
                        onLongClick = { onDelete(record) }
                    )
                    .padding(horizontal = 14.dp, vertical = 11.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${record.startText}–${record.endText}", color = C.ink, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                    if (record.breakMinutes > 0) {
                        Spacer(Modifier.width(7.dp))
                        Text("休 ${record.breakMinutes} 分", color = C.ink3, fontSize = 10.5.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Text(Fmt.money(record.wage), color = C.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "${Fmt.hours(record.workMinutes)} 小时 × ${Fmt.money(record.rate)}/小时" +
                        if (record.note.isNotEmpty()) " · ${record.note}" else "",
                    color = C.ink3, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            if (index < group.records.size - 1) {
                HorizontalDivider(color = Color(0xFFEFF4F1), modifier = Modifier.padding(start = 14.dp))
            }
        }
    }
}

// MARK: - 编辑器

@Composable
private fun EditorDialog(
    record: WorkRecord?,
    defaultRate: Double,
    onDismiss: () -> Unit,
    onSave: (WorkRecord) -> Unit,
    onDelete: (WorkRecord) -> Unit
) {
    val context = LocalContext.current
    var dateKey by remember { mutableStateOf(record?.dateKey ?: DateKit.todayKey()) }
    var start by remember { mutableStateOf(record?.startMinutes ?: (9 * 60)) }
    var end by remember { mutableStateOf(record?.endMinutes ?: (18 * 60)) }
    var breakText by remember { mutableStateOf((record?.breakMinutes ?: 60).toString()) }
    var rateText by remember { mutableStateOf(Fmt.plainMoney(record?.rate ?: defaultRate)) }
    var note by remember { mutableStateOf(record?.note ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    val breakMinutes = breakText.toIntOrNull() ?: 0
    val rate = rateText.toDoubleOrNull() ?: 0.0
    val draft = WorkRecord(
        id = record?.id ?: java.util.UUID.randomUUID().toString(),
        dateKey = dateKey,
        startMinutes = start,
        endMinutes = end,
        breakMinutes = breakMinutes,
        rate = rate,
        note = note
    )

    fun pickDate() {
        val c = DateKit.calendar(dateKey)
        DatePickerDialog(
            context,
            { _, year, month, day ->
                dateKey = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)
            },
            c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    fun pickTime(isStart: Boolean) {
        val current = if (isStart) start else end
        TimePickerDialog(
            context,
            { _, hour, minute ->
                if (isStart) start = hour * 60 + minute else end = hour * 60 + minute
            },
            (current % 1440) / 60, (current % 1440) % 60, true
        ).show()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(Modifier.fillMaxSize(), color = C.bg) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("取消", color = C.ink2) }
                    Spacer(Modifier.weight(1f))
                    Text(if (record == null) "记一笔工时" else "编辑记录", color = C.ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = {
                        if (start == end) {
                            error = "上班和下班时间不能相同"
                        } else if (draft.workMinutes <= 0) {
                            error = "扣除休息后工时为 0，请检查时间"
                        } else if (rate < 0) {
                            error = "时薪不能为负数"
                        } else {
                            onSave(draft)
                        }
                    }) { Text("保存", color = C.brand, fontWeight = FontWeight.SemiBold) }
                }

                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)
                ) {
                    Column(Modifier.fillMaxWidth().glassCard(20).padding(16.dp)) {
                        FieldLabel("日期")
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.7f))
                                .clickable { pickDate() }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(DateKit.dayLabel(dateKey), color = C.ink, fontSize = 14.sp)
                            Spacer(Modifier.weight(1f))
                            Text("更改", color = C.brand, fontSize = 12.sp)
                        }

                        Spacer(Modifier.height(14.dp))
                        Row {
                            Column(Modifier.weight(1f)) {
                                FieldLabel("上班时间")
                                TimeBox(WorkRecord.fmtTime(start)) { pickTime(true) }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                FieldLabel("下班时间")
                                TimeBox(WorkRecord.fmtTime(end)) { pickTime(false) }
                            }
                        }
                        if (end < start) {
                            Spacer(Modifier.height(6.dp))
                            Text("下班早于上班，按跨夜计算", color = Color(0xFFB26A00), fontSize = 11.sp)
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Column(Modifier.fillMaxWidth().glassCard(20).padding(16.dp)) {
                        FieldLabel("休息分钟")
                        OutlinedTextField(
                            value = breakText,
                            onValueChange = { text -> breakText = text.filter { it.isDigit() }.take(4) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Row {
                            listOf(0, 30, 60, 90).forEach { minutes ->
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (breakMinutes == minutes) C.brandSoft else Color.White.copy(alpha = 0.6f))
                                        .border(1.dp, if (breakMinutes == minutes) C.brand.copy(alpha = 0.4f) else Color(0xFFE1E9E4), RoundedCornerShape(8.dp))
                                        .clickable { breakText = minutes.toString() }
                                        .padding(horizontal = 14.dp, vertical = 7.dp)
                                ) { Text(if (minutes == 0) "不休" else "$minutes 分", color = if (breakMinutes == minutes) C.brand else C.ink2, fontSize = 12.sp) }
                                Spacer(Modifier.width(8.dp))
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        FieldLabel("时薪（元/小时）")
                        OutlinedTextField(
                            value = rateText,
                            onValueChange = { text ->
                                rateText = text.filter { it.isDigit() || it == '.' }.take(8)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )

                        Spacer(Modifier.height(14.dp))
                        FieldLabel("备注")
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it.take(40) },
                            singleLine = true,
                            placeholder = { Text("例如：中班 / A 区", fontSize = 13.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        Modifier.fillMaxWidth().glassCard(18).padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("工时", color = C.ink3, fontSize = 11.sp)
                            Text("${Fmt.hours(draft.workMinutes)} 小时", color = C.ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("金额", color = C.ink3, fontSize = 11.sp)
                            Text(Fmt.money(draft.wage), color = C.brand, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    error?.let {
                        Spacer(Modifier.height(10.dp))
                        Text(it, color = Color(0xFFB3261E), fontSize = 12.sp)
                    }

                    if (record != null) {
                        Spacer(Modifier.height(14.dp))
                        TextButton(
                            onClick = { onDelete(record) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = null, tint = Color(0xFFB3261E), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("删除这条记录", color = Color(0xFFB3261E), fontSize = 14.sp)
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(text, color = C.ink3, fontSize = 11.5.sp)
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun TimeBox(text: String, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.7f))
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = C.ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    }
}

// MARK: - 月份选择

@Composable
private fun MonthPickerDialog(
    currentMonth: String?,
    months: List<String>,
    onDismiss: () -> Unit,
    onPick: (String?) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = Color.White) {
            Column(Modifier.padding(vertical = 14.dp)) {
                Text(
                    "选择月份", color = C.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
                Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                    MonthRow("全部记录", currentMonth == null) { onPick(null) }
                    months.forEach { month ->
                        MonthRow(DateKit.monthLabel(month), currentMonth == month) { onPick(month) }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthRow(text: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 20.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, color = if (selected) C.brand else C.ink, fontSize = 14.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
        Spacer(Modifier.weight(1f))
        if (selected) Icon(Icons.Filled.Check, contentDescription = null, tint = C.brand, modifier = Modifier.size(18.dp))
    }
}

// MARK: - 设置

@Composable
private fun SettingsDialog(onDismiss: () -> Unit, onMessage: (String) -> Unit) {
    val context = LocalContext.current
    val activity = context as FragmentActivity
    var rateText by remember { mutableStateOf(Fmt.plainMoney(Repo.defaultRate)) }
    var confirmRestore by remember { mutableStateOf(false) }

    val exportBackup = androidx.activity.compose.rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val ok = runCatching {
                context.contentResolver.openOutputStream(uri)?.use {
                    it.write(Repo.encodeBackup().toString(2).toByteArray())
                }
            }.isSuccess
            onMessage(if (ok) "备份文件已导出" else "导出失败")
        }
    }

    val importBackup = androidx.activity.compose.rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val text = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (text.isNullOrBlank()) {
                onMessage("读取文件失败")
            } else {
                val added = Repo.importBackup(text)
                onMessage(if (added < 0) "文件格式不对" else "已导入 $added 条记录")
            }
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = C.bg) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("关闭", color = C.ink2) }
                    Spacer(Modifier.weight(1f))
                    Text("设置", color = C.ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Spacer(Modifier.width(48.dp))
                }

                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
                    // 记账偏好
                    Column(Modifier.fillMaxWidth().glassCard(20).padding(16.dp)) {
                        Text("记账偏好", color = C.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(12.dp))
                        FieldLabel("默认时薪（元/小时）")
                        OutlinedTextField(
                            value = rateText,
                            onValueChange = { text ->
                                rateText = text.filter { it.isDigit() || it == '.' }.take(8)
                                rateText.toDoubleOrNull()?.let { Repo.applyDefaultRate(it) }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        FieldLabel("每日工资列表条数")
                        Row {
                            listOf(0 to "全部", 7 to "7 天", 15 to "15 天", 30 to "30 天", 60 to "60 天").forEach { (days, label) ->
                                val on = Repo.listDays == days
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (on) C.brandSoft else Color.White.copy(alpha = 0.6f))
                                        .border(1.dp, if (on) C.brand.copy(alpha = 0.4f) else Color(0xFFE1E9E4), RoundedCornerShape(8.dp))
                                        .clickable { Repo.applyListDays(days) }
                                        .padding(horizontal = 10.dp, vertical = 7.dp)
                                ) { Text(label, color = if (on) C.brand else C.ink2, fontSize = 12.sp) }
                                Spacer(Modifier.width(6.dp))
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // 锁
                    Row(
                        Modifier.fillMaxWidth().glassCard(20).padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = C.ink2, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("指纹 / 密码锁", color = C.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("离开 App 后重新进入需解锁", color = C.ink3, fontSize = 11.sp)
                        }
                        Switch(
                            checked = Repo.lockEnabled,
                            onCheckedChange = { on ->
                                if (on) {
                                    val can = BiometricManager.from(activity)
                                        .canAuthenticate(BIOMETRIC_STRONG or DEVICE_CREDENTIAL)
                                    if (can != BiometricManager.BIOMETRIC_SUCCESS) {
                                        onMessage("这台设备还没有设置指纹或锁屏密码")
                                    } else {
                                        authenticate(activity, onSuccess = {
                                            Repo.applyLockEnabled(true)
                                            onMessage("已开启，下次进入需解锁")
                                        }, onFail = { onMessage("验证未通过，未开启") })
                                    }
                                } else {
                                    Repo.applyLockEnabled(false)
                                }
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = C.brand)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // 备份
                    Column(Modifier.fillMaxWidth().glassCard(20).padding(16.dp)) {
                        Text("备份与导出", color = C.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(10.dp))
                        SettingsRow("立即备份到本机") {
                            val ok = runCatching {
                                Repo.snapshotFile(context).writeText(Repo.encodeBackup().toString(2))
                            }.isSuccess
                            onMessage(if (ok) "已写入本机快照" else "备份失败")
                        }
                        SettingsRow("从本机快照恢复") { confirmRestore = true }
                        SettingsRow("导出备份文件") {
                            exportBackup.launch("工时账本备份-${DateKit.todayKey()}.json")
                        }
                        SettingsRow("导入备份文件") {
                            importBackup.launch(arrayOf("application/json", "text/plain", "*/*"))
                        }
                        SettingsRow("导出 CSV 表格") {
                            CsvExporter.pending = Repo.csv()
                            CsvExporter.launchName = "工时账本-${DateKit.todayKey()}.csv"
                            CsvExporter.request = true
                            onDismiss()
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "备份是 JSON 文件，和 iOS 版格式一致，可以直接互通。",
                            color = C.ink3, fontSize = 11.sp
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        "工时账本 Android 1.0.0　·　本机存储，不上传任何服务器",
                        color = C.ink3, fontSize = 11.sp,
                        modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (confirmRestore) {
        AlertDialog(
            onDismissRequest = { confirmRestore = false },
            title = { Text("从本机快照恢复？") },
            text = { Text("会把快照里本地没有的记录补进来，已有的不会重复。") },
            confirmButton = {
                TextButton(onClick = {
                    confirmRestore = false
                    val added = Repo.restoreFromSnapshot(context)
                    onMessage(
                        when {
                            added < 0 -> "还没有本机快照，先点「立即备份」"
                            added == 0 -> "已是最新，没有新增记录"
                            else -> "已恢复 $added 条记录"
                        }
                    )
                }) { Text("恢复", color = C.brand) }
            },
            dismissButton = { TextButton(onClick = { confirmRestore = false }) { Text("取消") } }
        )
    }
}

@Composable
private fun SettingsRow(title: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = C.ink, fontSize = 13.5.sp)
        Spacer(Modifier.weight(1f))
        Icon(Icons.Filled.KeyboardArrowRight, contentDescription = null, tint = C.ink3, modifier = Modifier.size(18.dp))
    }
}

// MARK: - 锁屏

@Composable
private fun LockScreen(onUnlock: () -> Unit) {
    val activity = LocalContext.current as FragmentActivity
    var showHint by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(C.bg), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                Brush.radialGradient(listOf(Color(0x996FD9BE), Color.Transparent), center = Offset(size.width * 0.5f, size.height * 0.32f), radius = size.width * 0.9f),
                radius = size.width * 0.9f,
                center = Offset(size.width * 0.5f, size.height * 0.32f)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(86.dp).glassCard(43, 0.6f),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = C.brand, modifier = Modifier.size(34.dp))
            }
            Spacer(Modifier.height(18.dp))
            Text("工时账本已上锁", color = C.ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text("用指纹或锁屏密码解锁", color = C.ink3, fontSize = 12.5.sp)
            Spacer(Modifier.height(26.dp))
            Box(
                Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF13867C), Color(0xFF0C655C))))
                    .clickable {
                        authenticate(activity, onSuccess = { onUnlock() }, onFail = { showHint = true })
                    }
                    .padding(horizontal = 34.dp, vertical = 13.dp)
            ) {
                Text("解锁", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            if (showHint) {
                Spacer(Modifier.height(12.dp))
                Text("验证没有通过，再试一次", color = Color(0xFFB3261E), fontSize = 12.sp)
            }
        }
    }

    LaunchedEffect(Unit) {
        delay(360)
        authenticate(activity, onSuccess = { onUnlock() }, onFail = { showHint = true })
    }
}

private fun authenticate(activity: FragmentActivity, onSuccess: () -> Unit, onFail: () -> Unit) {
    val manager = BiometricManager.from(activity)
    if (manager.canAuthenticate(BIOMETRIC_STRONG or DEVICE_CREDENTIAL) != BiometricManager.BIOMETRIC_SUCCESS) {
        onFail()
        return
    }
    val executor = ContextCompat.getMainExecutor(activity)
    val prompt = BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
            onSuccess()
        }

        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
            if (errorCode != BiometricPrompt.ERROR_USER_CANCELED && errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                onFail()
            }
        }
    })
    prompt.authenticate(
        BiometricPrompt.PromptInfo.Builder()
            .setTitle("解锁工时账本")
            .setSubtitle("验证指纹或锁屏密码")
            .setAllowedAuthenticators(BIOMETRIC_STRONG or DEVICE_CREDENTIAL)
            .build()
    )
}
