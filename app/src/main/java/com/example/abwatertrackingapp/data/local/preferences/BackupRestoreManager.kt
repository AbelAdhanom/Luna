package com.example.abwatertrackingapp.data.local.preferences

import android.content.Context
import android.net.Uri
import com.example.abwatertrackingapp.data.local.dao.WaterLogDao
import com.example.abwatertrackingapp.data.local.entity.WaterLogEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BackupRestoreManager(
    private val context: Context,
    private val waterLogDao: WaterLogDao,
    private val preferencesRepository: UserPreferencesRepository
) {

    private val timeFormat = SimpleDateFormat("hh:mm:ss a", Locale.getDefault())

    suspend fun exportDataToExcelUri(uri: Uri, dailyGoalMl: Int): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val logs = waterLogDao.getAllLogs()

            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                OutputStreamWriter(outputStream, Charsets.UTF_8).use { writer ->
                    // Write UTF-8 Byte Order Mark (BOM) so Excel automatically detects UTF-8
                    writer.write("\uFEFF")

                    // Clean, Professional Excel Spreadsheet Headers
                    writer.write("Date,Time,Intake_Volume_ml,Drink_Type,Notes,Daily_Goal_ml\n")

                    for (log in logs) {
                        val formattedTime = timeFormat.format(Date(log.timestamp))
                        val escapedNote = escapeCsv(log.note ?: "")
                        val escapedDrinkType = escapeCsv(log.drinkType)
                        val line = "${log.dateString},$formattedTime,${log.amountMl},$escapedDrinkType,$escapedNote,$dailyGoalMl\n"
                        writer.write(line)
                    }
                }
            }
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun importDataFromExcelUri(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val lines = mutableListOf<String>()
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
                    var line: String? = reader.readLine()
                    while (line != null) {
                        if (line.isNotEmpty()) {
                            // Strip UTF-8 BOM if on first line
                            val cleanLine = if (lines.isEmpty() && line.startsWith("\uFEFF")) {
                                line.substring(1)
                            } else {
                                line
                            }
                            lines.add(cleanLine)
                        }
                        line = reader.readLine()
                    }
                }
            }

            if (lines.isEmpty()) {
                return@withContext Result.failure(Exception("The selected backup file is empty."))
            }

            // Fallback for JSON backups
            val firstLineTrimmed = lines.first().trim()
            if (firstLineTrimmed.startsWith("{") || firstLineTrimmed.startsWith("[")) {
                return@withContext importJsonFallback(lines.joinToString("\n"))
            }

            // Parse Excel CSV format
            val headerParts = parseCsvRow(lines.first())
            val colMap = headerParts.mapIndexed { index, name -> name.trim().lowercase() to index }.toMap()

            val dateIdx = colMap["date"] ?: 0
            val timeIdx = colMap["time"] ?: 1
            val timestampIdx = colMap["timestamp"] ?: -1
            val amountIdx = colMap["intake_volume_ml"] ?: colMap["amount_ml"] ?: colMap["amountml"] ?: colMap["amount"] ?: 2
            val typeIdx = colMap["drink_type"] ?: colMap["drinktype"] ?: colMap["type"] ?: 3
            val noteIdx = colMap["notes"] ?: colMap["note"] ?: 4
            val goalIdx = colMap["daily_goal_ml"] ?: colMap["goal"] ?: 5

            val logsToInsert = mutableListOf<WaterLogEntity>()
            var restoredGoalMl: Int? = null

            for (i in 1 until lines.size) {
                val row = parseCsvRow(lines[i])
                if (row.isEmpty()) continue

                val dateStr = row.getOrNull(dateIdx)?.trim() ?: continue
                
                val timestamp = if (timestampIdx != -1 && timestampIdx < row.size) {
                    row.getOrNull(timestampIdx)?.toLongOrNull() ?: System.currentTimeMillis()
                } else {
                    val timeStr = row.getOrNull(timeIdx)?.trim() ?: ""
                    parseTimestampFromDateTime(dateStr, timeStr)
                }

                val amountMl = row.getOrNull(amountIdx)?.toIntOrNull() ?: continue
                val drinkType = row.getOrNull(typeIdx)?.trim()?.ifEmpty { "Water" } ?: "Water"
                val noteRaw = row.getOrNull(noteIdx)?.trim()
                val note = if (!noteRaw.isNullOrEmpty()) noteRaw else null

                if (restoredGoalMl == null && goalIdx < row.size) {
                    restoredGoalMl = row.getOrNull(goalIdx)?.toIntOrNull()
                }

                logsToInsert.add(
                    WaterLogEntity(
                        amountMl = amountMl,
                        timestamp = timestamp,
                        dateString = dateStr,
                        drinkType = drinkType,
                        note = note
                    )
                )
            }

            if (logsToInsert.isNotEmpty()) {
                waterLogDao.insertLogs(logsToInsert)
            }

            restoredGoalMl?.let { preferencesRepository.setDailyGoal(it) }

            Result.success(logsToInsert.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseTimestampFromDateTime(dateStr: String, timeStr: String): Long {
        return try {
            val dateTimeStr = "$dateStr $timeStr"
            val format = SimpleDateFormat("yyyy-MM-dd hh:mm:ss a", Locale.getDefault())
            format.parse(dateTimeStr)?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }

    private suspend fun importJsonFallback(jsonContent: String): Result<Int> {
        val jsonObject = JSONObject(jsonContent)
        val dailyGoalMl = jsonObject.optInt("dailyGoalMl", 2000)
        val jsonArray = jsonObject.getJSONArray("logs")

        val logsToInsert = mutableListOf<WaterLogEntity>()
        for (i in 0 until jsonArray.length()) {
            val item = jsonArray.getJSONObject(i)
            logsToInsert.add(
                WaterLogEntity(
                    amountMl = item.getInt("amountMl"),
                    timestamp = item.getLong("timestamp"),
                    dateString = item.getString("dateString"),
                    drinkType = item.optString("drinkType", "Water"),
                    note = if (item.has("note") && item.getString("note").isNotEmpty()) item.getString("note") else null
                )
            )
        }

        if (logsToInsert.isNotEmpty()) {
            waterLogDao.insertLogs(logsToInsert)
        }
        preferencesRepository.setDailyGoal(dailyGoalMl)

        return Result.success(logsToInsert.size)
    }

    private fun escapeCsv(text: String): String {
        if (text.contains(",") || text.contains("\"") || text.contains("\n")) {
            return "\"" + text.replace("\"", "\"\"") + "\""
        }
        return text
    }

    private fun parseCsvRow(rowText: String): List<String> {
        val tokens = mutableListOf<String>()
        var sb = StringBuilder()
        var inQuotes = false
        var i = 0

        while (i < rowText.length) {
            val c = rowText[i]
            if (c == '"') {
                if (inQuotes && i + 1 < rowText.length && rowText[i + 1] == '"') {
                    sb.append('"')
                    i++
                } else {
                    inQuotes = !inQuotes
                }
            } else if (c == ',' && !inQuotes) {
                tokens.add(sb.toString())
                sb = StringBuilder()
            } else {
                sb.append(c)
            }
            i++
        }
        tokens.add(sb.toString())
        return tokens
    }
}
