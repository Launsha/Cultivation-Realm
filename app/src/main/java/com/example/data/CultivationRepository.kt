package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class CultivationRepository(private val context: Context) {
    private val customFile: File
        get() = File(context.filesDir, "custom_realms.json")

    suspend fun loadBaseSeries(): List<ManhuaSeries> = withContext(Dispatchers.IO) {
        val manifestText = context.assets.open("daftar.json").bufferedReader().use { it.readText() }
        val fileArray = JSONArray(manifestText)
        val result = mutableListOf<ManhuaSeries>()

        for (i in 0 until fileArray.length()) {
            val fileName = fileArray.getString(i)
            val jsonText = context.assets.open(fileName).bufferedReader().use { it.readText() }
            result.add(parseSeries(JSONObject(jsonText)))
        }
        result
    }

    suspend fun loadCustomRecords(): List<CustomRealmRecord> = withContext(Dispatchers.IO) {
        if (!customFile.exists()) return@withContext emptyList()
        try {
            val text = customFile.readText()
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
            records
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun saveCustomRecords(records: List<CustomRealmRecord>) = withContext(Dispatchers.IO) {
        customFile.writeText(encodeRecordsToJson(records, pretty = false))
    }

    fun encodeRecordsToJson(records: List<CustomRealmRecord>, pretty: Boolean = true): String {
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
        return if (pretty) arr.toString(2) else arr.toString()
    }

    fun parseRecordsFromJson(rawJson: String): Result<List<CustomRealmRecord>> {
        return try {
            val trimmed = rawJson.trim()
            if (trimmed.isEmpty()) {
                return Result.failure(IllegalArgumentException("Teks JSON masih kosong."))
            }
            val arr = JSONArray(trimmed)
            val parsed = mutableListOf<CustomRealmRecord>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val seriesId = obj.optString("seriesId", "").trim()
                if (seriesId.isEmpty()) continue
                val realmObj = obj.getJSONObject("realm")
                val aliasList = mutableListOf<String>()
                val aliasArr = realmObj.optJSONArray("alias")
                if (aliasArr != null) {
                    for (j in 0 until aliasArr.length()) {
                        val a = aliasArr.optString(j, "").trim()
                        if (a.isNotEmpty()) aliasList.add(a)
                    }
                }
                val rawName = realmObj.optString("nama", "").trim()
                val rawHan = realmObj.optString("han", "").trim()
                val rawGroup = realmObj.optString("kelompok", "").trim()
                val safeName = rawName.ifEmpty { rawHan.ifEmpty { rawGroup.ifEmpty { "Ranah Tanpa Nama" } } }
                parsed.add(
                    CustomRealmRecord(
                        seriesId = seriesId,
                        insertIndex = obj.optInt("insertIndex", -1),
                        realm = CultivationRealm(
                            id = realmObj.optString("id", "").ifBlank { "custom_${UUID.randomUUID()}" },
                            nama = safeName,
                            han = rawHan,
                            kelompok = rawGroup,
                            tahap = realmObj.optString("tahap", "").trim(),
                            alias = aliasList,
                            ciri = realmObj.optString("ciri", "").trim(),
                            catatan = realmObj.optString("catatan", "").trim(),
                            isCustom = true
                        )
                    )
                )
            }
            if (parsed.isEmpty()) {
                Result.failure(IllegalArgumentException("Tidak ada data ranah kustom yang valid di JSON."))
            } else {
                Result.success(parsed)
            }
        } catch (_: Exception) {
            Result.failure(IllegalArgumentException("Format JSON tidak valid. Pastikan hasil ekspor lengkap."))
        }
    }

    fun mergeSeriesWithCustom(
        baseSeries: List<ManhuaSeries>,
        customRecords: List<CustomRealmRecord>
    ): List<ManhuaSeries> {
        return baseSeries.map { series ->
            val matching = customRecords.filter { it.seriesId == series.id }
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
    }

    private fun parseSeries(obj: JSONObject): ManhuaSeries {
        val seriesId = obj.optString("id", "")
        val sumberList = mutableListOf<String>()
        val sumberArr = obj.optJSONArray("sumber")
        if (sumberArr != null) {
            for (i in 0 until sumberArr.length()) {
                sumberList.add(sumberArr.getString(i))
            }
        }

        val ranahList = mutableListOf<CultivationRealm>()
        val ranahArr = obj.optJSONArray("ranah")
        if (ranahArr != null) {
            for (i in 0 until ranahArr.length()) {
                val rObj = ranahArr.getJSONObject(i)
                val aliasList = mutableListOf<String>()
                val aliasArr = rObj.optJSONArray("alias")
                if (aliasArr != null) {
                    for (j in 0 until aliasArr.length()) {
                        aliasList.add(aliasArr.getString(j))
                    }
                }
                ranahList.add(
                    CultivationRealm(
                        id = "${seriesId}_base_$i",
                        nama = rObj.optString("nama", ""),
                        han = rObj.optString("han", ""),
                        kelompok = rObj.optString("kelompok", ""),
                        tahap = rObj.optString("tahap", ""),
                        alias = aliasList,
                        ciri = rObj.optString("ciri", ""),
                        catatan = rObj.optString("catatan", ""),
                        isCustom = false
                    )
                )
            }
        }

        return ManhuaSeries(
            id = seriesId,
            judul = obj.optString("judul", ""),
            judulAsli = obj.optString("judulAsli", ""),
            warna = obj.optString("warna", "#3d4fb8"),
            status = obj.optString("status", ""),
            catatanStatus = obj.optString("catatanStatus", ""),
            sumber = sumberList,
            ranah = ranahList
        )
    }
}
