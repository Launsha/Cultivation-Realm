package com.example.data

import android.content.Context
import android.util.AtomicFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class StorageLoadResult<T>(
    val items: List<T>,
    val warningMessage: String? = null
)

class CultivationRepository(private val context: Context) {
    private val customSeriesFile: File
        get() = File(context.filesDir, "custom_series.json")

    private val legacyCustomRealmsFile: File
        get() = File(context.filesDir, "custom_realms.json")

    suspend fun loadBaseSeries(): List<ManhuaSeries> = withContext(Dispatchers.IO) {
        val manifestText = context.assets.open("daftar.json").bufferedReader().use { it.readText() }
        val fileArray = JSONArray(manifestText)
        val result = mutableListOf<ManhuaSeries>()

        for (i in 0 until fileArray.length()) {
            val fileName = fileArray.getString(i)
            val jsonText = context.assets.open(fileName).bufferedReader().use { it.readText() }
            result.add(parseSeries(JSONObject(jsonText), isCustom = false))
        }
        result
    }

    suspend fun loadCustomSeries(): StorageLoadResult<ManhuaSeries> = withContext(Dispatchers.IO) {
        val rawBytes = try {
            readAtomicBytes(customSeriesFile)
        } catch (_: IOException) {
            return@withContext StorageLoadResult(
                items = emptyList(),
                warningMessage = "Gagal membaca custom_series.json. Data tidak ditimpa."
            )
        } ?: return@withContext StorageLoadResult(emptyList())

        try {
            val text = String(rawBytes, Charsets.UTF_8)
            val arr = JSONArray(text)
            val list = mutableListOf<ManhuaSeries>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                list.add(parseSeries(obj, isCustom = true))
            }
            StorageLoadResult(list)
        } catch (_: Exception) {
            val backupName = backupCorruptFile("custom_series", rawBytes)
            val warning = if (backupName != null) {
                "File custom_series.json rusak dan dicadangkan ke $backupName sebelum ditimpa. Daftar komik kustom sementara dikosongkan."
            } else {
                "File custom_series.json rusak dan gagal dicadangkan. Daftar komik kustom sementara dikosongkan."
            }
            StorageLoadResult(items = emptyList(), warningMessage = warning)
        }
    }

    suspend fun saveCustomSeries(seriesList: List<ManhuaSeries>) = withContext(Dispatchers.IO) {
        writeAtomic(customSeriesFile, encodeSeriesToJson(seriesList, pretty = false))
    }

    fun encodeSeriesToJson(seriesList: List<ManhuaSeries>, pretty: Boolean = true): String {
        val arr = JSONArray()
        seriesList.forEach { series ->
            val sumberArr = JSONArray()
            series.sumber.forEach { sumberArr.put(it) }

            val ranahArr = JSONArray()
            series.ranah.forEach { realm ->
                val aliasArr = JSONArray()
                realm.alias.forEach { aliasArr.put(it) }
                val rObj = JSONObject().apply {
                    put("id", realm.id)
                    put("nama", realm.nama)
                    put("han", realm.han)
                    put("kelompok", realm.kelompok)
                    put("tahap", realm.tahap)
                    put("alias", aliasArr)
                    put("ciri", realm.ciri)
                    put("catatan", realm.catatan)
                }
                ranahArr.put(rObj)
            }

            val obj = JSONObject().apply {
                put("id", series.id)
                put("judul", series.judul)
                put("judulAsli", series.judulAsli)
                put("warna", series.warna)
                put("status", series.status)
                put("catatanStatus", series.catatanStatus)
                put("sumber", sumberArr)
                put("ranah", ranahArr)
                put("isCustom", true)
            }
            arr.put(obj)
        }
        return if (pretty) arr.toString(2) else arr.toString()
    }

    fun parseCustomSeriesFromJson(rawJson: String): Result<List<ManhuaSeries>> {
        return try {
            val trimmed = rawJson.trim()
            if (trimmed.isEmpty()) {
                return Result.failure(IllegalArgumentException("Teks JSON masih kosong."))
            }
            val arr = JSONArray(trimmed)
            val parsed = mutableListOf<ManhuaSeries>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                if (!obj.has("judul") && !obj.has("ranah")) continue
                parsed.add(parseSeries(obj, isCustom = true))
            }
            if (parsed.isEmpty()) {
                Result.failure(
                    IllegalArgumentException("Tidak ada daftar komik kustom yang valid di JSON.")
                )
            } else {
                Result.success(parsed)
            }
        } catch (_: Exception) {
            Result.failure(IllegalArgumentException("Format JSON tidak valid. Pastikan hasil ekspor lengkap."))
        }
    }

    suspend fun loadLegacyCustomRecords(): StorageLoadResult<CustomRealmRecord> = withContext(Dispatchers.IO) {
        val rawBytes = try {
            readAtomicBytes(legacyCustomRealmsFile)
        } catch (_: IOException) {
            return@withContext StorageLoadResult(
                items = emptyList(),
                warningMessage = "Gagal membaca custom_realms.json. Data tidak ditimpa."
            )
        } ?: return@withContext StorageLoadResult(emptyList())

        try {
            val text = String(rawBytes, Charsets.UTF_8)
            val arr = JSONArray(text)
            val records = mutableListOf<CustomRealmRecord>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val realmObj = obj.getJSONObject("realm")
                val aliasList = mutableListOf<String>()
                val aliasArr = realmObj.optJSONArray("alias")
                if (aliasArr != null) {
                    for (j in 0 until aliasArr.length()) {
                        aliasList.add(aliasArr.getString(j))
                    }
                }
                records.add(
                    CustomRealmRecord(
                        seriesId = obj.getString("seriesId"),
                        insertIndex = obj.optInt("insertIndex", -1),
                        realm = CultivationRealm(
                            id = realmObj.optString("id", UUID.randomUUID().toString()),
                            nama = realmObj.getString("nama"),
                            han = realmObj.optString("han", ""),
                            kelompok = realmObj.optString("kelompok", ""),
                            tahap = realmObj.optString("tahap", ""),
                            alias = aliasList,
                            ciri = realmObj.optString("ciri", ""),
                            catatan = realmObj.optString("catatan", ""),
                            isCustom = true
                        )
                    )
                )
            }
            StorageLoadResult(records)
        } catch (_: Exception) {
            val backupName = backupCorruptFile("custom_realms", rawBytes)
            val warning = if (backupName != null) {
                "File custom_realms.json rusak dan dicadangkan ke $backupName sebelum ditimpa. Data ranah kustom lama sementara dikosongkan."
            } else {
                "File custom_realms.json rusak dan gagal dicadangkan. Data ranah kustom lama sementara dikosongkan."
            }
            StorageLoadResult(items = emptyList(), warningMessage = warning)
        }
    }

    suspend fun saveLegacyCustomRecords(records: List<CustomRealmRecord>) = withContext(Dispatchers.IO) {
        val arr = JSONArray()
        records.forEach { rec ->
            val aliasArr = JSONArray()
            rec.realm.alias.forEach { aliasArr.put(it) }
            val realmObj = JSONObject().apply {
                put("id", rec.realm.id)
                put("nama", rec.realm.nama)
                put("han", rec.realm.han)
                put("kelompok", rec.realm.kelompok)
                put("tahap", rec.realm.tahap)
                put("alias", aliasArr)
                put("ciri", rec.realm.ciri)
                put("catatan", rec.realm.catatan)
            }
            val obj = JSONObject().apply {
                put("seriesId", rec.seriesId)
                put("insertIndex", rec.insertIndex)
                put("realm", realmObj)
            }
            arr.put(obj)
        }
        writeAtomic(legacyCustomRealmsFile, arr.toString())
    }

    private fun readAtomicBytes(file: File): ByteArray? {
        val atomicFile = AtomicFile(file)
        return try {
            atomicFile.readFully()
        } catch (_: FileNotFoundException) {
            null
        }
    }

    private fun writeAtomic(file: File, content: String) {
        writeAtomicBytes(file, content.toByteArray(Charsets.UTF_8))
    }

    private fun writeAtomicBytes(file: File, bytes: ByteArray) {
        val atomicFile = AtomicFile(file)
        var fos: FileOutputStream? = null
        try {
            fos = atomicFile.startWrite()
            fos.write(bytes)
            fos.flush()
            atomicFile.finishWrite(fos)
        } catch (e: IOException) {
            fos?.let { atomicFile.failWrite(it) }
            throw e
        }
    }

    private fun backupCorruptFile(filePrefix: String, rawBytes: ByteArray): String? {
        return try {
            val timestamp = SimpleDateFormat("yyyyMMdd-HHmmss-SSS", Locale.US).format(Date())
            var backupFile = File(context.filesDir, "$filePrefix.corrupt-$timestamp.json")
            var suffix = 1
            while (backupFile.exists()) {
                backupFile = File(context.filesDir, "$filePrefix.corrupt-$timestamp-$suffix.json")
                suffix++
            }
            writeAtomicBytes(backupFile, rawBytes)
            backupFile.name
        } catch (_: Exception) {
            null
        }
    }

    fun combineSeries(
        baseSeries: List<ManhuaSeries>,
        legacyRecords: List<CustomRealmRecord>,
        customSeries: List<ManhuaSeries>
    ): List<ManhuaSeries> {
        val mergedBase = baseSeries.map { series ->
            val matching = legacyRecords.filter { it.seriesId == series.id }
            if (matching.isEmpty()) {
                series
            } else {
                val merged = series.ranah.toMutableList()
                matching.forEach { rec ->
                    if (rec.insertIndex < 0 || rec.insertIndex >= merged.size) {
                        merged.add(rec.realm)
                    } else {
                        merged.add(rec.insertIndex, rec.realm)
                    }
                }
                series.copy(ranah = merged)
            }
        }
        return mergedBase + customSeries
    }

    private fun parseSeries(obj: JSONObject, isCustom: Boolean): ManhuaSeries {
        val rawId = obj.optString("id", "").trim()
        val seriesId = rawId.ifEmpty {
            if (isCustom) "custom_series_${UUID.randomUUID()}" else UUID.randomUUID().toString()
        }
        val sumberList = mutableListOf<String>()
        val sumberArr = obj.optJSONArray("sumber")
        if (sumberArr != null) {
            for (i in 0 until sumberArr.length()) {
                val src = sumberArr.optString(i, "").trim()
                if (src.isNotEmpty()) sumberList.add(src)
            }
        }

        val ranahList = mutableListOf<CultivationRealm>()
        val ranahArr = obj.optJSONArray("ranah")
        if (ranahArr != null) {
            for (i in 0 until ranahArr.length()) {
                val rObj = ranahArr.optJSONObject(i) ?: continue
                val aliasList = mutableListOf<String>()
                val aliasArr = rObj.optJSONArray("alias")
                if (aliasArr != null) {
                    for (j in 0 until aliasArr.length()) {
                        val a = aliasArr.optString(j, "").trim()
                        if (a.isNotEmpty()) aliasList.add(a)
                    }
                }
                val rawName = rObj.optString("nama", "").trim()
                val rawHan = rObj.optString("han", "").trim()
                val rawGroup = rObj.optString("kelompok", "").trim()
                val safeName = if (isCustom) {
                    rawName.ifEmpty { rawHan.ifEmpty { rawGroup.ifEmpty { "Ranah Tanpa Nama" } } }
                } else {
                    rawName
                }
                val realmId = rObj.optString("id", "").trim().ifEmpty {
                    if (isCustom) "${seriesId}_r_${UUID.randomUUID()}" else "${seriesId}_base_$i"
                }
                ranahList.add(
                    CultivationRealm(
                        id = realmId,
                        nama = safeName,
                        han = rawHan,
                        kelompok = rawGroup,
                        tahap = rObj.optString("tahap", "").trim(),
                        alias = aliasList,
                        ciri = rObj.optString("ciri", "").trim(),
                        catatan = rObj.optString("catatan", "").trim(),
                        isCustom = false
                    )
                )
            }
        }

        val rawTitle = obj.optString("judul", "").trim()
        val rawOriginal = obj.optString("judulAsli", "").trim()
        val safeTitle = if (isCustom) {
            rawTitle.ifEmpty { rawOriginal.ifEmpty { "Komik Tanpa Nama" } }
        } else {
            rawTitle
        }

        return ManhuaSeries(
            id = seriesId,
            judul = safeTitle,
            judulAsli = rawOriginal,
            warna = obj.optString("warna", "#3d4fb8").ifBlank { "#3d4fb8" },
            status = obj.optString("status", if (isCustom) "belum" else ""),
            catatanStatus = obj.optString("catatanStatus", ""),
            sumber = sumberList,
            ranah = ranahList,
            isCustom = isCustom
        )
    }
}
