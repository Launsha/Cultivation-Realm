package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppUpdater
import com.example.data.CultivationRealm
import com.example.data.CultivationRepository
import com.example.data.CustomRealmRecord
import com.example.data.DisplaySettings
import com.example.data.ManhuaSeries
import com.example.data.ProgressStore
import com.example.data.ReleaseInfo
import com.example.data.SearchMatch
import com.example.data.SettingsStore
import com.example.data.StartupTab
import com.example.data.UpdateState
import com.example.ui.components.SeriesRealmDraft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

enum class AppTab(val label: String) {
    JELAJAH("Jelajah"),
    CARI("Cari"),
    STUDIO("Pengaturan");

    companion object {
        fun fromStartup(tab: StartupTab): AppTab = when (tab) {
            StartupTab.JELAJAH -> JELAJAH
            StartupTab.CARI -> CARI
            StartupTab.STUDIO -> STUDIO
        }
    }
}

sealed interface SeriesLoadState {
    data object Loading : SeriesLoadState
    data class Success(val series: List<ManhuaSeries>) : SeriesLoadState
    data object Error : SeriesLoadState
}

data class UiMessage(
    val id: Long = System.nanoTime(),
    val text: String,
    val showUndoDelete: Boolean = false,
    val isWarning: Boolean = false
)

data class MainUiState(
    val loadState: SeriesLoadState = SeriesLoadState.Loading,
    val activeTab: AppTab = AppTab.JELAJAH,
    val activeSeriesIndex: Int = 0,
    val searchQuery: String = "",
    val searchSeriesFilterId: String? = null,
    val searchHistory: List<String> = emptyList(),
    val settings: DisplaySettings = DisplaySettings(),
    val isAddSeriesOpen: Boolean = false,
    val editingSeries: ManhuaSeries? = null,
    val detailSheetRealm: Pair<Int, Int>? = null,
    val expandedRealms: Set<String> = emptySet(),
    val progressBySeries: Map<String, String> = emptyMap(),
    val customSeriesCount: Int = 0,
    val indexedRealmCount: Int = 0,
    val updateCacheBytes: Long = 0L,
    val highlightedRealmId: String? = null,
    val scrollToRealmId: String? = null,
    val appVersion: String = "1.0",
    val updateRepo: String = AppUpdater.DEFAULT_REPO,
    val updateState: UpdateState = UpdateState.Idle,
    val message: UiMessage? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CultivationRepository(application)
    private val settingsStore = SettingsStore(application)
    private val progressStore = ProgressStore(application)
    private val updater = AppUpdater(application)

    private var baseSeries: List<ManhuaSeries> = emptyList()
    private var legacyRecords: List<CustomRealmRecord> = emptyList()
    private var customSeriesList: List<ManhuaSeries> = emptyList()
    private var lastDeletedSeries: Pair<ManhuaSeries, String?>? = null
    @Volatile
    private var searchIndex: Map<String, String> = emptyMap()

    private val initialSettings = settingsStore.load()

    private val _uiState = MutableStateFlow(
        MainUiState(
            activeTab = AppTab.fromStartup(initialSettings.tabAwal),
            searchHistory = settingsStore.loadSearchHistory(),
            settings = initialSettings,
            progressBySeries = progressStore.loadAll(),
            updateCacheBytes = updater.getUpdateCacheSizeBytes(),
            appVersion = updater.getCurrentVersionName(),
            updateRepo = updater.getRepo()
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        loadSeries()
        if (initialSettings.autoCekUpdate) {
            checkForAppUpdate()
        }
    }

    private fun loadSeries() {
        viewModelScope.launch {
            _uiState.update { it.copy(loadState = SeriesLoadState.Loading) }
            try {
                baseSeries = repository.loadBaseSeries()
                val legacyResult = repository.loadLegacyCustomRecords()
                val customResult = repository.loadCustomSeries()
                legacyRecords = legacyResult.items
                customSeriesList = customResult.items
                val warnings = listOfNotNull(customResult.warningMessage, legacyResult.warningMessage)
                val combinedWarning = if (warnings.isNotEmpty()) warnings.joinToString("\n") else null
                val merged = withContext(Dispatchers.Default) {
                    repository.combineSeries(baseSeries, legacyRecords, customSeriesList)
                }
                rebuildSearchIndex(merged)
                val restoredIdx = if (initialSettings.ingatJudulTerakhir && initialSettings.judulTerakhirId.isNotBlank()) {
                    merged.indexOfFirst { it.id == initialSettings.judulTerakhirId }.coerceAtLeast(0)
                } else {
                    0
                }
                _uiState.update {
                    it.copy(
                        loadState = SeriesLoadState.Success(merged),
                        activeSeriesIndex = restoredIdx,
                        customSeriesCount = customSeriesList.size,
                        message = if (combinedWarning != null) {
                            UiMessage(text = combinedWarning, isWarning = true)
                        } else {
                            it.message
                        }
                    )
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(loadState = SeriesLoadState.Error) }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectSeries(index: Int) {
        _uiState.update { state ->
            val seriesList = (state.loadState as? SeriesLoadState.Success)?.series.orEmpty()
            val selectedId = seriesList.getOrNull(index)?.id.orEmpty()
            val updatedSettings = if (state.settings.ingatJudulTerakhir && selectedId.isNotEmpty() && selectedId != state.settings.judulTerakhirId) {
                state.settings.copy(judulTerakhirId = selectedId).also { settingsStore.save(it) }
            } else {
                state.settings
            }
            state.copy(
                activeSeriesIndex = index,
                settings = updatedSettings,
                scrollToRealmId = null
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun recordSearchQuery(rawQuery: String) {
        val state = _uiState.value
        if (!state.settings.simpanRiwayatCari) return
        val clean = rawQuery.trim()
        if (clean.length < 2) return
        val next = (listOf(clean) + state.searchHistory.filterNot { it.equals(clean, ignoreCase = true) })
            .take(SettingsStore.MAX_SEARCH_HISTORY)
        settingsStore.saveSearchHistory(next)
        _uiState.update { it.copy(searchHistory = next) }
    }

    fun clearSearchHistory() {
        settingsStore.saveSearchHistory(emptyList())
        _uiState.update {
            it.copy(
                searchHistory = emptyList(),
                message = UiMessage(text = "Riwayat pencarian telah dihapus.")
            )
        }
    }

    fun buildDiagnosticsReport(): String {
        val s = _uiState.value
        val st = s.settings
        return buildString {
            appendLine("Ranah Kultivasi — Laporan Diagnostik")
            appendLine("Versi: v${s.appVersion}")
            appendLine("Repo Update: ${s.updateRepo}")
            appendLine("Ranah Terindeks: ${s.indexedRealmCount} (${s.customSeriesCount} komik kustom)")
            appendLine("Penanda Progres: ${s.progressBySeries.size} judul")
            appendLine("Riwayat Pencarian: ${s.searchHistory.size} item")
            appendLine("Cache APK: ${formatBytes(s.updateCacheBytes)}")
            appendLine("Tema: ${st.mode.label} / ${st.palet.label} / Kontras=${st.kontrasTinggi}")
            appendLine("Tata Letak: ${st.tata.label} / Kartu=${st.gayaKartu.label} / Lebar=${st.lebarKonten.label}")
            appendLine("Performa: Animasi=${st.animasiAktif}, Haptik=${st.haptikAktif}, Debounce=${st.debounceCariMs}ms, BatasCari=${if (st.batasHasilCari == 0) "Semua" else st.batasHasilCari}")
            appendLine("Layar Tetap Menyala: ${st.tetapNyala}, Splash=${st.tampilSplash}")
        }
    }

    fun setSearchSeriesFilter(seriesId: String?) {
        _uiState.update { it.copy(searchSeriesFilterId = seriesId) }
    }

    fun setAddSeriesOpen(open: Boolean) {
        _uiState.update {
            it.copy(
                isAddSeriesOpen = open,
                editingSeries = if (!open) null else it.editingSeries
            )
        }
    }

    fun startEditingSeries(series: ManhuaSeries) {
        if (!series.isCustom) return
        _uiState.update {
            it.copy(
                detailSheetRealm = null,
                editingSeries = series,
                isAddSeriesOpen = true
            )
        }
    }

    fun toggleProgressRealm(seriesId: String, realmId: String, realmName: String) {
        val current = _uiState.value.progressBySeries[seriesId]
        val nextId = if (current == realmId) null else realmId
        progressStore.setProgress(seriesId, nextId)
        _uiState.update { state ->
            val updated = state.progressBySeries.toMutableMap()
            if (nextId == null) updated.remove(seriesId) else updated[seriesId] = nextId
            state.copy(
                progressBySeries = updated,
                message = UiMessage(
                    text = if (nextId != null) {
                        "Posisi kultivasi ditandai: $realmName"
                    } else {
                        "Penanda posisi dihapus"
                    }
                )
            )
        }
    }

    fun openRandomRealm() {
        val seriesList = (_uiState.value.loadState as? SeriesLoadState.Success)?.series ?: return
        val allPairs = seriesList.flatMapIndexed { sIdx, s ->
            s.ranah.map { r -> sIdx to r }
        }
        if (allPairs.isEmpty()) return
        val (sIdx, realm) = allPairs.random()
        openRealmFromSearch(sIdx, realm)
        _uiState.update {
            it.copy(message = UiMessage(text = "Ranah acak: ${realm.nama}"))
        }
    }

    fun openDetailSheet(seriesIndex: Int, realmIndex: Int) {
        _uiState.update { it.copy(detailSheetRealm = seriesIndex to realmIndex) }
    }

    fun closeDetailSheet() {
        _uiState.update { it.copy(detailSheetRealm = null) }
    }

    fun updateSettings(transform: (DisplaySettings) -> DisplaySettings) {
        _uiState.update { state ->
            val updated = transform(state.settings)
            settingsStore.save(updated)
            val expanded = if (updated.bukaSemua != state.settings.bukaSemua) {
                emptySet()
            } else {
                state.expandedRealms
            }
            state.copy(settings = updated, expandedRealms = expanded)
        }
    }

    fun resetSettings() {
        val defaults = DisplaySettings()
        settingsStore.save(defaults)
        _uiState.update {
            it.copy(settings = defaults, expandedRealms = emptySet())
        }
    }

    fun toggleRealmExpanded(realmId: String) {
        _uiState.update { state ->
            val next = if (realmId in state.expandedRealms) {
                state.expandedRealms - realmId
            } else {
                state.expandedRealms + realmId
            }
            state.copy(expandedRealms = next)
        }
    }

    fun saveCustomSeries(
        existingId: String?,
        judul: String,
        judulAsli: String,
        warna: String,
        status: String,
        catatanStatus: String,
        sumberLines: String,
        realmDrafts: List<SeriesRealmDraft>
    ) {
        val isEditing = existingId != null && customSeriesList.any { it.id == existingId }
        val seriesId = if (isEditing) existingId!! else "custom_series_${UUID.randomUUID()}"
        val cleanTitle = judul.trim().ifEmpty {
            judulAsli.trim().ifEmpty { "Komik Tanpa Nama" }
        }
        val sources = sumberLines.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val realms = realmDrafts.map { it.toRealm(seriesId) }

        val newSeries = ManhuaSeries(
            id = seriesId,
            judul = cleanTitle,
            judulAsli = judulAsli.trim(),
            warna = warna.ifBlank { "#2B7A4B" },
            status = if (status == "lengkap") "lengkap" else "belum",
            catatanStatus = catatanStatus.trim(),
            sumber = sources,
            ranah = realms,
            isCustom = true
        )

        viewModelScope.launch {
            customSeriesList = if (isEditing) {
                customSeriesList.map { if (it.id == seriesId) newSeries else it }
            } else {
                customSeriesList + newSeries
            }
            repository.saveCustomSeries(customSeriesList)
            val merged = withContext(Dispatchers.Default) {
                repository.combineSeries(baseSeries, legacyRecords, customSeriesList)
            }
            rebuildSearchIndex(merged)
            val targetIdx = merged.indexOfFirst { it.id == seriesId }.coerceAtLeast(0)
            _uiState.update { state ->
                val updatedSettings = if (state.settings.ingatJudulTerakhir) {
                    state.settings.copy(judulTerakhirId = seriesId).also { settingsStore.save(it) }
                } else {
                    state.settings
                }
                state.copy(
                    loadState = SeriesLoadState.Success(merged),
                    customSeriesCount = customSeriesList.size,
                    activeSeriesIndex = targetIdx,
                    activeTab = AppTab.JELAJAH,
                    settings = updatedSettings,
                    isAddSeriesOpen = false,
                    editingSeries = null,
                    scrollToRealmId = null,
                    message = UiMessage(
                        text = if (isEditing) {
                            "Daftar komik \"${newSeries.judul}\" diperbarui"
                        } else {
                            "Daftar komik \"${newSeries.judul}\" ditambahkan (${realms.size} ranah)"
                        }
                    )
                )
            }
        }
    }

    fun deleteCustomSeries(seriesId: String) {
        val target = customSeriesList.firstOrNull { it.id == seriesId } ?: return
        val savedProgress = _uiState.value.progressBySeries[seriesId]
        lastDeletedSeries = target to savedProgress

        viewModelScope.launch {
            customSeriesList = customSeriesList.filterNot { it.id == seriesId }
            repository.saveCustomSeries(customSeriesList)
            if (savedProgress != null) {
                progressStore.setProgress(seriesId, null)
            }
            val merged = withContext(Dispatchers.Default) {
                repository.combineSeries(baseSeries, legacyRecords, customSeriesList)
            }
            rebuildSearchIndex(merged)
            _uiState.update { state ->
                val nextProgress = state.progressBySeries.toMutableMap().apply { remove(seriesId) }
                val nextFilter = if (state.searchSeriesFilterId == seriesId) null else state.searchSeriesFilterId
                val nextIdx = state.activeSeriesIndex.coerceIn(0, (merged.size - 1).coerceAtLeast(0))
                state.copy(
                    loadState = SeriesLoadState.Success(merged),
                    customSeriesCount = customSeriesList.size,
                    activeSeriesIndex = nextIdx,
                    searchSeriesFilterId = nextFilter,
                    progressBySeries = nextProgress,
                    detailSheetRealm = null,
                    message = UiMessage(
                        text = "Daftar komik \"${target.judul}\" dihapus",
                        showUndoDelete = true
                    )
                )
            }
        }
    }

    fun undoDeleteCustomSeries() {
        val (series, savedProgress) = lastDeletedSeries ?: return
        lastDeletedSeries = null
        viewModelScope.launch {
            customSeriesList = customSeriesList + series
            repository.saveCustomSeries(customSeriesList)
            if (savedProgress != null) {
                progressStore.setProgress(series.id, savedProgress)
            }
            val merged = withContext(Dispatchers.Default) {
                repository.combineSeries(baseSeries, legacyRecords, customSeriesList)
            }
            rebuildSearchIndex(merged)
            val targetIdx = merged.indexOfFirst { it.id == series.id }.coerceAtLeast(0)
            _uiState.update { state ->
                val nextProgress = state.progressBySeries.toMutableMap().apply {
                    if (savedProgress != null) put(series.id, savedProgress)
                }
                state.copy(
                    loadState = SeriesLoadState.Success(merged),
                    customSeriesCount = customSeriesList.size,
                    activeSeriesIndex = targetIdx,
                    progressBySeries = nextProgress,
                    message = UiMessage(text = "Daftar komik \"${series.judul}\" dipulihkan")
                )
            }
        }
    }

    fun deleteLegacyCustomRealm(realmId: String) {
        val target = legacyRecords.firstOrNull { it.realm.id == realmId } ?: return
        viewModelScope.launch {
            legacyRecords = legacyRecords.filterNot { it.realm.id == realmId }
            repository.saveLegacyCustomRecords(legacyRecords)
            val merged = withContext(Dispatchers.Default) {
                repository.combineSeries(baseSeries, legacyRecords, customSeriesList)
            }
            rebuildSearchIndex(merged)
            _uiState.update { state ->
                state.copy(
                    loadState = SeriesLoadState.Success(merged),
                    detailSheetRealm = null,
                    expandedRealms = state.expandedRealms - realmId,
                    message = UiMessage(text = "Ranah lama \"${target.realm.nama}\" dihapus")
                )
            }
        }
    }

    fun showMessage(text: String) {
        _uiState.update { it.copy(message = UiMessage(text = text)) }
    }

    fun consumeMessage() {
        _uiState.update { it.copy(message = null) }
    }

    fun openRealmFromSearch(seriesIndex: Int, realm: CultivationRealm) {
        _uiState.update { state ->
            state.copy(
                activeTab = AppTab.JELAJAH,
                activeSeriesIndex = seriesIndex,
                expandedRealms = state.expandedRealms + realm.id,
                highlightedRealmId = realm.id,
                scrollToRealmId = realm.id
            )
        }
        viewModelScope.launch {
            delay(2000)
            _uiState.update { state ->
                if (state.highlightedRealmId == realm.id) state.copy(highlightedRealmId = null) else state
            }
        }
    }

    fun consumeScrollRequest() {
        _uiState.update { it.copy(scrollToRealmId = null) }
    }

    fun updateGithubRepo(repo: String) {
        updater.setRepo(repo)
        _uiState.update { it.copy(updateRepo = updater.getRepo()) }
    }

    fun checkForAppUpdate() {
        val repo = _uiState.value.updateRepo
        _uiState.update { it.copy(updateState = UpdateState.Checking) }
        viewModelScope.launch {
            val result = updater.checkForUpdate(repo)
            _uiState.update { it.copy(updateState = result) }
        }
    }

    fun downloadAndInstallUpdate(release: ReleaseInfo) {
        _uiState.update { it.copy(updateState = UpdateState.Downloading(0f, release)) }
        viewModelScope.launch {
            val result = updater.downloadApk(release) { progress ->
                _uiState.update { it.copy(updateState = UpdateState.Downloading(progress, release)) }
            }
            result.fold(
                onSuccess = { apkFile ->
                    val notice = updater.installApk(apkFile)
                    _uiState.update {
                        it.copy(
                            updateCacheBytes = updater.getUpdateCacheSizeBytes(),
                            updateState = UpdateState.ReadyToInstall(apkFile, release, notice),
                            message = notice?.let { msg -> UiMessage(text = msg) } ?: it.message
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            updateCacheBytes = updater.getUpdateCacheSizeBytes(),
                            updateState = UpdateState.Error(
                                message = err.message ?: "Gagal mengunduh file pembaruan.",
                                releaseUrl = release.htmlUrl
                            )
                        )
                    }
                }
            )
        }
    }

    fun triggerInstallApk(file: java.io.File) {
        val notice = updater.installApk(file)
        if (notice != null) {
            _uiState.update { it.copy(message = UiMessage(text = notice)) }
        }
    }

    fun exportCustomSeriesJson(): String {
        return repository.encodeSeriesToJson(customSeriesList, pretty = true)
    }

    fun importCustomSeriesJson(rawJson: String) {
        val parsed = repository.parseCustomSeriesFromJson(rawJson)
        parsed.fold(
            onSuccess = { incoming ->
                viewModelScope.launch {
                    val existingIds = customSeriesList.map { it.id }.toSet()
                    val newOnes = incoming.filterNot { it.id in existingIds }
                    customSeriesList = customSeriesList + newOnes
                    repository.saveCustomSeries(customSeriesList)
                    val mergedSeries = withContext(Dispatchers.Default) {
                        repository.combineSeries(baseSeries, legacyRecords, customSeriesList)
                    }
                    rebuildSearchIndex(mergedSeries)
                    _uiState.update {
                        it.copy(
                            loadState = SeriesLoadState.Success(mergedSeries),
                            customSeriesCount = customSeriesList.size,
                            message = UiMessage(
                                text = if (newOnes.isEmpty()) {
                                    "Semua daftar komik di JSON sudah ada."
                                } else {
                                    "${newOnes.size} daftar komik kustom berhasil diimpor."
                                }
                            )
                        )
                    }
                }
            },
            onFailure = { err ->
                showMessage(err.message ?: "Gagal mengimpor JSON daftar komik.")
            }
        )
    }

    fun clearUpdateCache() {
        val cleared = updater.clearUpdateCache()
        _uiState.update {
            it.copy(
                updateCacheBytes = 0L,
                updateState = if (it.updateState is UpdateState.ReadyToInstall) UpdateState.Idle else it.updateState,
                message = UiMessage(
                    text = if (cleared > 0L) {
                        "Cache APK dibersihkan (${formatBytes(cleared)})."
                    } else {
                        "Cache APK sudah kosong."
                    }
                )
            )
        }
    }

    fun resetAllProgress() {
        progressStore.clearAll()
        _uiState.update {
            it.copy(
                progressBySeries = emptyMap(),
                message = UiMessage(text = "Semua penanda posisi kultivasi telah direset.")
            )
        }
    }

    private fun formatBytes(bytes: Long): String {
        return when {
            bytes < 1024L -> "$bytes B"
            bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
            else -> String.format(java.util.Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
        }
    }

    suspend fun searchMatchesAsync(
        seriesList: List<ManhuaSeries>,
        rawQuery: String,
        seriesFilterId: String?,
        maxResults: Int = 0
    ): List<SearchMatch> = withContext(Dispatchers.Default) {
        searchMatches(seriesList, rawQuery, seriesFilterId, maxResults)
    }

    fun searchMatches(
        seriesList: List<ManhuaSeries>,
        rawQuery: String,
        seriesFilterId: String?,
        maxResults: Int = 0
    ): List<SearchMatch> {
        val tokens = rawQuery.trim().lowercase().split(WHITESPACE_REGEX).filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return emptyList()

        val limit = if (maxResults > 0) maxResults else Int.MAX_VALUE
        val matches = mutableListOf<SearchMatch>()
        outer@ for (ti in seriesList.indices) {
            val series = seriesList[ti]
            if (seriesFilterId != null && series.id != seriesFilterId) continue
            for (ri in series.ranah.indices) {
                val realm = series.ranah[ri]
                if (matchesTokens(series, realm, tokens)) {
                    val snippet = buildSnippet(realm, tokens)
                    matches.add(
                        SearchMatch(
                            seriesIndex = ti,
                            realmIndex = ri,
                            series = series,
                            realm = realm,
                            snippetLabel = snippet?.first,
                            snippetText = snippet?.second
                        )
                    )
                    if (matches.size >= limit) break@outer
                }
            }
        }
        return matches
    }

    private suspend fun rebuildSearchIndex(seriesList: List<ManhuaSeries>) = withContext(Dispatchers.Default) {
        val map = HashMap<String, String>(seriesList.sumOf { it.ranah.size }.coerceAtLeast(16))
        seriesList.forEach { series ->
            series.ranah.forEach { realm ->
                map[realm.id] = buildString {
                    append(series.judul).append(' ')
                    append(realm.nama).append(' ')
                    append(realm.han).append(' ')
                    append(realm.alias.joinToString(" ")).append(' ')
                    append(realm.ciri).append(' ')
                    append(realm.catatan).append(' ')
                    append(realm.tahap).append(' ')
                    append(realm.kelompok)
                }.lowercase()
            }
        }
        searchIndex = map
        _uiState.update { it.copy(indexedRealmCount = map.size) }
    }

    private fun matchesTokens(series: ManhuaSeries, realm: CultivationRealm, tokens: List<String>): Boolean {
        val combined = searchIndex[realm.id] ?: listOf(
            series.judul,
            realm.nama,
            realm.han,
            realm.alias.joinToString(" "),
            realm.ciri,
            realm.catatan,
            realm.tahap,
            realm.kelompok
        ).joinToString(" ").lowercase()
        return tokens.all { combined.contains(it) }
    }

    private fun buildSnippet(realm: CultivationRealm, tokens: List<String>): Pair<String, String>? {
        val fields = listOf(
            "Nama lain" to realm.alias.joinToString(", "),
            "Ciri" to realm.ciri,
            "Catatan" to realm.catatan,
            "Tahap" to realm.tahap,
            "Kelompok" to realm.kelompok
        )
        for ((label, value) in fields) {
            if (value.isEmpty()) continue
            val low = value.lowercase()
            for (token in tokens) {
                val idx = low.indexOf(token)
                if (idx != -1) {
                    val start = maxOf(0, idx - 40)
                    val end = minOf(value.length, start + 140)
                    val prefix = if (start > 0) "…" else ""
                    val suffix = if (end < value.length) "…" else ""
                    return label to "$prefix${value.substring(start, end)}$suffix"
                }
            }
        }
        return null
    }

    companion object {
        private val WHITESPACE_REGEX = Regex("\\s+")
    }
}
