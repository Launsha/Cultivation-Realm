package com.example.data

import java.util.UUID

data class CultivationRealm(
    val id: String = UUID.randomUUID().toString(),
    val nama: String,
    val han: String = "",
    val kelompok: String = "",
    val tahap: String = "",
    val alias: List<String> = emptyList(),
    val ciri: String = "",
    val catatan: String = "",
    val isCustom: Boolean = false
)

data class CustomRealmRecord(
    val seriesId: String,
    val insertIndex: Int, // -1 means append to end (highest)
    val realm: CultivationRealm
)

data class ManhuaSeries(
    val id: String,
    val judul: String,
    val judulAsli: String,
    val warna: String,
    val status: String,
    val catatanStatus: String,
    val sumber: List<String>,
    val ranah: List<CultivationRealm>,
    val isCustom: Boolean = false
)

data class SearchMatch(
    val seriesIndex: Int,
    val realmIndex: Int,
    val series: ManhuaSeries,
    val realm: CultivationRealm,
    val snippetLabel: String? = null,
    val snippetText: String? = null
)
