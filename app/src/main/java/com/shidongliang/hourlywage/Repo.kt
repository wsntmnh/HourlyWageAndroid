package com.shidongliang.hourlywage

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale

/** 数据仓库：SharedPreferences 存 JSON，配合 Compose 的状态列表直接驱动界面 */
object Repo {
    private const val PREF = "hourly_wage"
    private const val KEY_RECORDS = "records"
    private const val KEY_LIST_DAYS = "listDays"
    private const val KEY_RATE = "defaultRate"
    private const val KEY_LOCK = "lockEnabled"

    private lateinit var prefs: android.content.SharedPreferences
    private lateinit var appContext: Context

    val records = mutableStateListOf<WorkRecord>()

    var listDays by mutableStateOf(30)
        private set
    var defaultRate by mutableStateOf(30.0)
        private set
    var lockEnabled by mutableStateOf(false)
        private set

    fun init(context: Context) {
        appContext = context.applicationContext
        prefs = appContext.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        listDays = prefs.getInt(KEY_LIST_DAYS, 30)
        defaultRate = prefs.getFloat(KEY_RATE, 30f).toDouble()
        lockEnabled = prefs.getBoolean(KEY_LOCK, false)
        records.clear()
        records.addAll(decodeRecords(prefs.getString(KEY_RECORDS, null)))
        sortRecords()
    }

    private fun sortRecords() {
        val sorted = records.sortedWith(
            compareByDescending<WorkRecord> { it.dateKey }.thenByDescending { it.startMinutes }
        )
        records.clear()
        records.addAll(sorted)
    }

    fun save() {
        prefs.edit()
            .putString(KEY_RECORDS, encodeRecords(records).toString())
            .putInt(KEY_LIST_DAYS, listDays)
            .putFloat(KEY_RATE, defaultRate.toFloat())
            .putBoolean(KEY_LOCK, lockEnabled)
            .apply()
        runCatching { snapshotFile(appContext).writeText(encodeBackup().toString()) }
    }

    fun applyListDays(days: Int) { listDays = days; save() }
    fun applyDefaultRate(rate: Double) { defaultRate = rate; save() }
    fun applyLockEnabled(enabled: Boolean) { lockEnabled = enabled; save() }

    // MARK: 增删改

    fun add(record: WorkRecord) {
        records.add(record)
        sortRecords()
        save()
    }

    fun update(record: WorkRecord) {
        val index = records.indexOfFirst { it.id == record.id }
        if (index >= 0) records[index] = record else records.add(record)
        sortRecords()
        save()
    }

    fun delete(id: String) {
        records.removeAll { it.id == id }
        save()
    }

    // MARK: 查询

    fun months(): List<String> = records.map { DateKit.monthOf(it.dateKey) }.distinct().sortedDescending()

    fun filtered(month: String?): List<WorkRecord> =
        if (month == null) records else records.filter { DateKit.monthOf(it.dateKey) == month }

    fun groups(month: String?): List<DayGroup> {
        val map = LinkedHashMap<String, MutableList<WorkRecord>>()
        filtered(month).forEach { map.getOrPut(it.dateKey) { mutableListOf() }.add(it) }
        return map.entries
            .sortedByDescending { it.key }
            .map { DayGroup(it.key, it.value.sortedByDescending { r -> r.startMinutes }) }
    }

    fun totalMinutes(month: String?): Int = filtered(month).sumOf { it.workMinutes }
    fun totalWage(month: String?): Double = filtered(month).sumOf { it.wage }
    fun dayCount(month: String?): Int = filtered(month).map { it.dateKey }.distinct().size

    // MARK: 备份

    fun snapshotFile(context: Context): File = File(context.filesDir, "工时工资备份.json")

    private fun encodeRecords(list: List<WorkRecord>): JSONArray {
        val array = JSONArray()
        list.forEach { r ->
            array.put(JSONObject().apply {
                put("id", r.id)
                put("date", r.dateKey)
                put("start", r.startMinutes)
                put("end", r.endMinutes)
                put("break", r.breakMinutes)
                put("rate", r.rate)
                put("note", r.note)
            })
        }
        return array
    }

    private fun decodeRecords(text: String?): List<WorkRecord> {
        if (text.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(text)
            (0 until array.length()).mapNotNull { i ->
                val o = array.optJSONObject(i) ?: return@mapNotNull null
                val date = o.optString("date")
                if (date.length < 10) return@mapNotNull null
                WorkRecord(
                    id = o.optString("id", java.util.UUID.randomUUID().toString()),
                    dateKey = date.substring(0, 10),
                    startMinutes = o.optInt("start", 0),
                    endMinutes = o.optInt("end", 0),
                    breakMinutes = o.optInt("break", 0),
                    rate = o.optDouble("rate", 30.0),
                    note = o.optString("note", "")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun encodeBackup(): JSONObject = JSONObject().apply {
        put("records", encodeRecords(records))
        put("defaultRate", defaultRate)
        put("listDays", listDays)
        put("savedAt", System.currentTimeMillis())
    }

    /** 合并式恢复：只补本地没有的 id，返回新增条数 */
    fun importBackup(text: String): Int {
        val root = runCatching { JSONObject(text) }.getOrNull() ?: return -1
        val array = root.optJSONArray("records") ?: return -1
        val existing = records.map { it.id }.toSet()
        var added = 0
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            val id = o.optString("id", "")
            if (id.isNotEmpty() && existing.contains(id)) continue
            val date = o.optString("date")
            if (date.length < 10) continue
            records.add(
                WorkRecord(
                    id = if (id.isEmpty()) java.util.UUID.randomUUID().toString() else id,
                    dateKey = date.substring(0, 10),
                    startMinutes = o.optInt("start", 0),
                    endMinutes = o.optInt("end", 0),
                    breakMinutes = o.optInt("break", 0),
                    rate = o.optDouble("rate", defaultRate),
                    note = o.optString("note", "")
                )
            )
            added++
        }
        if (root.has("defaultRate")) defaultRate = root.optDouble("defaultRate", defaultRate)
        if (root.has("listDays")) listDays = root.optInt("listDays", listDays)
        sortRecords()
        save()
        return added
    }

    fun csv(): String {
        val builder = StringBuilder("日期,上班,下班,休息(分钟),工时(小时),时薪,金额,备注\n")
        records.sortedByDescending { it.dateKey }.forEach { r ->
            builder.append(r.dateKey).append(',')
                .append(r.startText).append(',')
                .append(r.endText).append(',')
                .append(r.breakMinutes).append(',')
                .append(Fmt.hours(r.workMinutes)).append(',')
                .append(String.format(Locale.US, "%.2f", r.rate)).append(',')
                .append(Fmt.plainMoney(r.wage)).append(',')
                .append(r.note.replace(",", "，")).append('\n')
        }
        return builder.toString()
    }

    fun restoreFromSnapshot(context: Context): Int {
        val file = snapshotFile(context)
        if (!file.exists()) return -1
        return importBackup(file.readText())
    }
}
