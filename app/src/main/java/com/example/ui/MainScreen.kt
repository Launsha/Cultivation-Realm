package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AccentSource
import com.example.data.CultivationRealm
import com.example.data.DisplaySettings
import com.example.data.LayoutMode
import com.example.data.ManhuaSeries
import com.example.ui.components.AddSeriesSheet
import com.example.ui.components.DesignStudioScreen
import com.example.ui.components.RealmCapsuleChip
import com.example.ui.components.RealmCardItem
import com.example.ui.components.RealmDetailSheet
import com.example.ui.components.SearchScreen
import com.example.ui.theme.LocalRanahPalette
import com.example.ui.theme.contrastTextFor
import com.example.ui.theme.parseHexColor

private sealed interface DisplayListEntry {
    data class GroupHeader(val title: String) : DisplayListEntry
    data class RealmRow(val realmIndex: Int, val realm: CultivationRealm) : DisplayListEntry
    data class CardPair(
        val firstIndex: Int,
        val firstRealm: CultivationRealm,
        val secondIndex: Int?,
        val secondRealm: CultivationRealm?
    ) : DisplayListEntry
    data class CapsuleBlock(val items: List<Pair<Int, CultivationRealm>>) : DisplayListEntry
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = LocalRanahPalette.current
    val settings = state.settings
    val listState = rememberLazyListState()
    val seriesTabListState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val haptics = LocalHapticFeedback.current

    val seriesList = (state.loadState as? SeriesLoadState.Success)?.series.orEmpty()
    val activeIndex = state.activeSeriesIndex.coerceIn(0, (seriesList.size - 1).coerceAtLeast(0))
    val activeSeries = seriesList.getOrNull(activeIndex)
    val activeAccent = remember(activeSeries?.warna, settings.aksen, palette.aksen) {
        if (activeSeries != null && settings.aksen == AccentSource.JUDUL) {
            parseHexColor(activeSeries.warna, palette.aksen)
        } else {
            palette.aksen
        }
    }

    // Show feedback snackbars (with optional Undo for deleted custom comics)
    LaunchedEffect(state.message?.id) {
        val msg = state.message ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = msg.text,
            actionLabel = if (msg.showUndoDelete) "Urungkan" else null,
            duration = if (msg.showUndoDelete || msg.isWarning) SnackbarDuration.Long else SnackbarDuration.Short
        )
        if (result == SnackbarResult.ActionPerformed && msg.showUndoDelete) {
            viewModel.undoDeleteCustomSeries()
        }
        viewModel.consumeMessage()
    }

    // Scroll back to top smoothly when switching series tab (unless jumping from search)
    LaunchedEffect(activeIndex) {
        if (state.scrollToRealmId == null && listState.firstVisibleItemIndex > 0) {
            if (settings.animasiAktif) {
                listState.animateScrollToItem(0)
            } else {
                listState.scrollToItem(0)
            }
        }
    }

    if (state.activeTab != AppTab.JELAJAH) {
        BackHandler {
            viewModel.selectTab(AppTab.JELAJAH)
        }
    }

    // Debounce & run search filtering off the main thread for smooth typing
    var searchMatches by remember { mutableStateOf<List<com.example.data.SearchMatch>>(emptyList()) }
    LaunchedEffect(seriesList, state.searchQuery, state.searchSeriesFilterId, settings.debounceCariMs, settings.batasHasilCari) {
        val raw = state.searchQuery
        if (raw.trim().isEmpty()) {
            searchMatches = emptyList()
        } else {
            if (settings.debounceCariMs > 0) {
                delay(settings.debounceCariMs.toLong())
            }
            searchMatches = viewModel.searchMatchesAsync(
                seriesList = seriesList,
                rawQuery = raw,
                seriesFilterId = state.searchSeriesFilterId,
                maxResults = settings.batasHasilCari
            )
        }
    }

    val displayEntries = remember(activeSeries, settings.terbalik, settings.tampilKelompok, settings.tata) {
        if (activeSeries == null) emptyList() else buildDisplayEntries(activeSeries, settings)
    }

    // Auto-scroll series selector so the active series pill stays visible
    LaunchedEffect(activeIndex, seriesList.size, state.activeTab) {
        if (state.activeTab == AppTab.JELAJAH && seriesList.isNotEmpty() && activeIndex in seriesList.indices) {
            if (settings.animasiAktif) {
                seriesTabListState.animateScrollToItem(activeIndex)
            } else {
                seriesTabListState.scrollToItem(activeIndex)
            }
        }
    }

    // Exact count of LazyColumn items emitted before displayEntries:
    // 0: app_header, 1: series_tabs (when non-empty), 2: hero_banner (when activeSeries != null), 3: toolbar
    val entriesStartIndex = 1 +
        (if (seriesList.isNotEmpty()) 1 else 0) +
        (if (activeSeries != null) 1 else 0) +
        1

    LaunchedEffect(state.scrollToRealmId, displayEntries, state.activeTab, entriesStartIndex) {
        val targetId = state.scrollToRealmId ?: return@LaunchedEffect
        if (state.activeTab != AppTab.JELAJAH) return@LaunchedEffect
        val entryIdx = displayEntries.indexOfFirst { entry ->
            when (entry) {
                is DisplayListEntry.RealmRow -> entry.realm.id == targetId
                is DisplayListEntry.CardPair -> entry.firstRealm.id == targetId || entry.secondRealm?.id == targetId
                is DisplayListEntry.CapsuleBlock -> entry.items.any { it.second.id == targetId }
                else -> false
            }
        }
        if (entryIdx >= 0) {
            val targetIdx = (entriesStartIndex + entryIdx).coerceAtLeast(0)
            if (settings.animasiAktif) {
                listState.animateScrollToItem(index = targetIdx)
            } else {
                listState.scrollToItem(index = targetIdx)
            }
        }
        viewModel.consumeScrollRequest()
    }

    Scaffold(
        containerColor = palette.bg,
        contentColor = palette.ink,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (state.activeTab == AppTab.JELAJAH) {
                ExtendedFloatingActionButton(
                    onClick = {
                        if (settings.haptikAktif) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        viewModel.setAddSeriesOpen(true)
                    },
                    containerColor = activeAccent,
                    contentColor = contrastTextFor(activeAccent),
                    shape = CircleShape,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("add_series_fab")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tambah Komik",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        },
        bottomBar = {
            FloatingBottomNavBar(
                activeTab = state.activeTab,
                accentColor = activeAccent,
                onSelectTab = { tab ->
                    if (settings.haptikAktif) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    viewModel.selectTab(tab)
                }
            )
        }
    ) { innerPadding ->
        Crossfade(
            targetState = state.activeTab,
            animationSpec = tween(durationMillis = if (settings.animasiAktif) 180 else 0),
            label = "tab_crossfade",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(palette.bg)
        ) { currentTab ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            when (currentTab) {
                AppTab.JELAJAH -> {
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val maxContentDp = settings.lebarKonten.maxWidthDp.dp
                        val contentWidth = minOf(maxWidth, maxContentDp)
                        val maxIndentWidth: Dp = minOf(contentWidth * 0.12f, 90.dp)

                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(bottom = 104.dp),
                            modifier = Modifier
                                .widthIn(max = maxContentDp)
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(
                                when (settings.tata) {
                                    LayoutMode.RAPAT -> 4.dp
                                    LayoutMode.KAPSUL -> 8.dp
                                    else -> 7.dp
                                }
                            )
                        ) {
                            // Item 0: Compact single-line app title
                            item(key = "app_header", contentType = "header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp, bottom = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.app_name),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = palette.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            // Item 1: Auto-scrolling series selector
                            if (seriesList.isNotEmpty()) {
                                item(key = "series_tabs", contentType = "tabs") {
                                    LazyRow(
                                        state = seriesTabListState,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        itemsIndexed(
                                            items = seriesList,
                                            key = { _, series -> series.id }
                                        ) { index, series ->
                                            val selected = index == activeIndex
                                            val tabAccent = if (settings.aksen == AccentSource.JUDUL) {
                                                parseHexColor(series.warna, palette.aksen)
                                            } else {
                                                palette.aksen
                                            }
                                            Surface(
                                                onClick = { viewModel.selectSeries(index) },
                                                shape = CircleShape,
                                                color = if (selected) tabAccent else palette.surf,
                                                border = BorderStroke(
                                                    1.5.dp,
                                                    if (selected) Color.Transparent else palette.garis
                                                ),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("series_tab_${series.id}")
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                                ) {
                                                    Text(
                                                        text = series.judul,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = if (selected) contrastTextFor(tabAccent) else palette.ink,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Item 2: Compact Series Hero Banner Card (max 120dp)
                            if (activeSeries != null) {
                                item(key = "hero_banner_${activeSeries.id}", contentType = "hero") {
                                    val markedId = if (settings.tampilProgres) state.progressBySeries[activeSeries.id] else null
                                    val markedIdx = remember(activeSeries, markedId) {
                                        if (markedId != null) {
                                            activeSeries.ranah.indexOfFirst { it.id == markedId }
                                        } else -1
                                    }
                                    SeriesHeroCard(
                                        series = activeSeries,
                                        seriesAccent = activeAccent,
                                        showArtwork = settings.tampilBanner,
                                        cornerRadiusDp = settings.sudut.radiusDp,
                                        markedRealmIndex = markedIdx,
                                        onEditCustomSeries = if (activeSeries.isCustom) {
                                            { viewModel.startEditingSeries(activeSeries) }
                                        } else null,
                                        onDeleteCustomSeries = if (activeSeries.isCustom) {
                                            { viewModel.deleteCustomSeries(activeSeries.id) }
                                        } else null
                                    )
                                }
                            }

                            // Item 3: Single-row toolbar (realm count left, sort toggle right)
                            item(key = "toolbar", contentType = "toolbar") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp, bottom = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (activeSeries != null) {
                                        Text(
                                            text = stringResource(R.string.realm_count_format, activeSeries.ranah.size),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.redup,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        onClick = {
                                            viewModel.updateSettings { it.copy(terbalik = !it.terbalik) }
                                        },
                                        shape = RoundedCornerShape(settings.sudut.radiusDp.dp),
                                        color = palette.surf,
                                        border = BorderStroke(1.5.dp, palette.garis),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("sort_toggle_button")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (settings.terbalik) Icons.Outlined.ArrowDownward else Icons.Outlined.ArrowUpward,
                                                contentDescription = null,
                                                tint = palette.ink,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = if (settings.terbalik) "Tertinggi di atas" else "Terendah di atas",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = palette.ink,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            when (state.loadState) {
                                is SeriesLoadState.Loading -> {
                                    item(key = "loading", contentType = "message") {
                                        MessageCard(stringResource(R.string.loading_data), settings.sudut.radiusDp)
                                    }
                                }

                                is SeriesLoadState.Error -> {
                                    item(key = "error", contentType = "message") {
                                        MessageCard(stringResource(R.string.error_load_data), settings.sudut.radiusDp)
                                    }
                                }

                                is SeriesLoadState.Success -> {
                                    if (activeSeries != null) {
                                        if (activeSeries.ranah.isEmpty()) {
                                            item(key = "empty_series_${activeSeries.id}", contentType = "message") {
                                                Surface(
                                                    shape = RoundedCornerShape(settings.sudut.radiusDp.coerceAtLeast(10).dp),
                                                    color = palette.surf,
                                                    border = BorderStroke(1.dp, palette.garis),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 8.dp)
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(18.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                                    ) {
                                                        Text(
                                                            text = "Daftar ranah untuk komik ini masih kosong.",
                                                            style = MaterialTheme.typography.bodyLarge,
                                                            color = palette.redup
                                                        )
                                                        if (activeSeries.isCustom) {
                                                            Button(
                                                                onClick = { viewModel.startEditingSeries(activeSeries) },
                                                                shape = RoundedCornerShape(settings.sudut.radiusDp.dp),
                                                                colors = ButtonDefaults.buttonColors(
                                                                    containerColor = activeAccent,
                                                                    contentColor = contrastTextFor(activeAccent)
                                                                ),
                                                                modifier = Modifier.heightIn(min = 48.dp)
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Outlined.Edit,
                                                                    contentDescription = null,
                                                                    modifier = Modifier.size(18.dp)
                                                                )
                                                                Spacer(modifier = Modifier.width(6.dp))
                                                                Text("Isi Daftar Ranah")
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        displayEntries.forEachIndexed { entryIdx, entry ->
                                            when (entry) {
                                                is DisplayListEntry.GroupHeader -> {
                                                    item(key = "group_${activeSeries.id}_$entryIdx", contentType = "group") {
                                                        Text(
                                                            text = entry.title,
                                                            style = MaterialTheme.typography.titleMedium,
                                                            color = palette.redup,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(
                                                                    top = if (entryIdx == 0) 2.dp else 14.dp,
                                                                    bottom = 2.dp,
                                                                    start = if (settings.tata == LayoutMode.GARIS) 34.dp else 2.dp
                                                                )
                                                        )
                                                    }
                                                }

                                                is DisplayListEntry.RealmRow -> {
                                                    item(key = "realm_${entry.realm.id}", contentType = "realm") {
                                                        val isExpanded = if (settings.bukaSemua) {
                                                            entry.realm.id !in state.expandedRealms
                                                        } else {
                                                            entry.realm.id in state.expandedRealms
                                                        }
                                                        val isMarked = state.progressBySeries[activeSeries.id] == entry.realm.id
                                                        RealmCardItem(
                                                            realm = entry.realm,
                                                            realmIndex = entry.realmIndex,
                                                            totalCount = activeSeries.ranah.size,
                                                            seriesAccent = activeAccent,
                                                            settings = settings,
                                                            isExpanded = isExpanded,
                                                            isHighlighted = state.highlightedRealmId == entry.realm.id,
                                                            isMarkedProgress = isMarked,
                                                            maxIndentWidth = maxIndentWidth,
                                                            onToggleExpand = {
                                                                viewModel.toggleRealmExpanded(entry.realm.id)
                                                            },
                                                            onToggleProgress = {
                                                                viewModel.toggleProgressRealm(activeSeries.id, entry.realm.id, entry.realm.nama)
                                                            },
                                                            onEditCustom = null,
                                                            onDeleteCustom = if (entry.realm.isCustom) {
                                                                { viewModel.deleteLegacyCustomRealm(entry.realm.id) }
                                                            } else null
                                                        )
                                                    }
                                                }

                                                is DisplayListEntry.CardPair -> {
                                                    item(key = "pair_${entry.firstRealm.id}", contentType = "pair") {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                            verticalAlignment = Alignment.Top
                                                        ) {
                                                            val firstExpanded = if (settings.bukaSemua) {
                                                                entry.firstRealm.id !in state.expandedRealms
                                                            } else {
                                                                entry.firstRealm.id in state.expandedRealms
                                                            }
                                                            Box(modifier = Modifier.weight(1f)) {
                                                                RealmCardItem(
                                                                    realm = entry.firstRealm,
                                                                    realmIndex = entry.firstIndex,
                                                                    totalCount = activeSeries.ranah.size,
                                                                    seriesAccent = activeAccent,
                                                                    settings = settings,
                                                                    isExpanded = firstExpanded,
                                                                    isHighlighted = state.highlightedRealmId == entry.firstRealm.id,
                                                                    isMarkedProgress = state.progressBySeries[activeSeries.id] == entry.firstRealm.id,
                                                                    maxIndentWidth = 0.dp,
                                                                    onToggleExpand = {
                                                                        viewModel.toggleRealmExpanded(entry.firstRealm.id)
                                                                    },
                                                                    onToggleProgress = {
                                                                        viewModel.toggleProgressRealm(activeSeries.id, entry.firstRealm.id, entry.firstRealm.nama)
                                                                    },
                                                                    onEditCustom = null,
                                                                    onDeleteCustom = if (entry.firstRealm.isCustom) {
                                                                        { viewModel.deleteLegacyCustomRealm(entry.firstRealm.id) }
                                                                    } else null
                                                                )
                                                            }
                                                            if (entry.secondIndex != null && entry.secondRealm != null) {
                                                                val secondExpanded = if (settings.bukaSemua) {
                                                                    entry.secondRealm.id !in state.expandedRealms
                                                                } else {
                                                                    entry.secondRealm.id in state.expandedRealms
                                                                }
                                                                Box(modifier = Modifier.weight(1f)) {
                                                                    RealmCardItem(
                                                                        realm = entry.secondRealm,
                                                                        realmIndex = entry.secondIndex,
                                                                        totalCount = activeSeries.ranah.size,
                                                                        seriesAccent = activeAccent,
                                                                        settings = settings,
                                                                        isExpanded = secondExpanded,
                                                                        isHighlighted = state.highlightedRealmId == entry.secondRealm.id,
                                                                        isMarkedProgress = state.progressBySeries[activeSeries.id] == entry.secondRealm.id,
                                                                        maxIndentWidth = 0.dp,
                                                                        onToggleExpand = {
                                                                            viewModel.toggleRealmExpanded(entry.secondRealm.id)
                                                                        },
                                                                        onToggleProgress = {
                                                                            viewModel.toggleProgressRealm(activeSeries.id, entry.secondRealm.id, entry.secondRealm.nama)
                                                                        },
                                                                        onEditCustom = null,
                                                                        onDeleteCustom = if (entry.secondRealm.isCustom) {
                                                                            { viewModel.deleteLegacyCustomRealm(entry.secondRealm.id) }
                                                                        } else null
                                                                    )
                                                                }
                                                            } else {
                                                                Spacer(modifier = Modifier.weight(1f))
                                                            }
                                                        }
                                                    }
                                                }

                                                is DisplayListEntry.CapsuleBlock -> {
                                                    item(key = "capsule_${activeSeries.id}_$entryIdx", contentType = "capsule") {
                                                        FlowRow(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            entry.items.forEach { (idx, realm) ->
                                                                RealmCapsuleChip(
                                                                    realm = realm,
                                                                    realmIndex = idx,
                                                                    totalCount = activeSeries.ranah.size,
                                                                    seriesAccent = activeAccent,
                                                                    settings = settings,
                                                                    isHighlighted = state.highlightedRealmId == realm.id,
                                                                    onClick = {
                                                                        viewModel.openDetailSheet(activeIndex, idx)
                                                                    }
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        if (activeSeries.sumber.isNotEmpty()) {
                                            item(key = "sources_${activeSeries.id}", contentType = "footer") {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(top = 20.dp, bottom = 12.dp)
                                                ) {
                                                    HorizontalDivider(color = palette.garis, thickness = 1.dp)
                                                    Spacer(modifier = Modifier.height(14.dp))
                                                    Text(
                                                        text = stringResource(R.string.source_header),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = palette.redup
                                                    )
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    activeSeries.sumber.forEach { src ->
                                                        Text(
                                                            text = "\u2022 $src",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = palette.redup,
                                                            modifier = Modifier.padding(start = 8.dp, bottom = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            item(key = "bottom_spacer", contentType = "spacer") {
                                                Spacer(modifier = Modifier.height(12.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AppTab.CARI -> {
                    SearchScreen(
                        query = state.searchQuery,
                        seriesList = seriesList,
                        selectedSeriesFilterId = state.searchSeriesFilterId,
                        searchHistory = state.searchHistory,
                        matches = searchMatches,
                        settings = settings,
                        onQueryChange = viewModel::updateSearchQuery,
                        onSubmitQuery = viewModel::recordSearchQuery,
                        onClearHistory = viewModel::clearSearchHistory,
                        onFilterChange = viewModel::setSearchSeriesFilter,
                        onMatchClick = { match ->
                            viewModel.openRealmFromSearch(match.seriesIndex, match.realm)
                        },
                        onRandomRealm = {
                            if (settings.haptikAktif) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            viewModel.openRandomRealm()
                        },
                        modifier = Modifier.widthIn(max = settings.lebarKonten.maxWidthDp.dp)
                    )
                }

                AppTab.STUDIO -> {
                    DesignStudioScreen(
                        settings = settings,
                        previewAccent = activeAccent,
                        appVersion = state.appVersion,
                        updateRepo = state.updateRepo,
                        updateState = state.updateState,
                        customSeriesCount = state.customSeriesCount,
                        indexedRealmCount = state.indexedRealmCount,
                        progressCount = state.progressBySeries.size,
                        searchHistoryCount = state.searchHistory.size,
                        updateCacheBytes = state.updateCacheBytes,
                        onUpdate = viewModel::updateSettings,
                        onReset = viewModel::resetSettings,
                        onRepoChange = viewModel::updateGithubRepo,
                        onCheckUpdate = viewModel::checkForAppUpdate,
                        onDownloadUpdate = viewModel::downloadAndInstallUpdate,
                        onInstallUpdate = viewModel::triggerInstallApk,
                        onExportCustomJson = viewModel::exportCustomSeriesJson,
                        onImportCustomJson = viewModel::importCustomSeriesJson,
                        onClearUpdateCache = viewModel::clearUpdateCache,
                        onClearSearchHistory = viewModel::clearSearchHistory,
                        onResetProgress = viewModel::resetAllProgress,
                        onBuildDiagnostics = viewModel::buildDiagnosticsReport,
                        onShowMessage = viewModel::showMessage,
                        modifier = Modifier.widthIn(max = settings.lebarKonten.maxWidthDp.dp)
                    )
                }
            }
        }
        }
    }

    if (state.isAddSeriesOpen) {
        AddSeriesSheet(
            settings = settings,
            editingSeries = state.editingSeries,
            onDismiss = { viewModel.setAddSeriesOpen(false) },
            onSave = viewModel::saveCustomSeries
        )
    }

    val detailPair = state.detailSheetRealm
    if (detailPair != null) {
        val series = seriesList.getOrNull(detailPair.first)
        val realm = series?.ranah?.getOrNull(detailPair.second)
        if (series != null && realm != null) {
            val accent = if (settings.aksen == AccentSource.JUDUL) {
                parseHexColor(series.warna, palette.aksen)
            } else {
                palette.aksen
            }
            RealmDetailSheet(
                series = series,
                realm = realm,
                realmIndex = detailPair.second,
                seriesAccent = accent,
                isMarkedProgress = state.progressBySeries[series.id] == realm.id,
                onToggleProgress = {
                    viewModel.toggleProgressRealm(series.id, realm.id, realm.nama)
                },
                onEditCustom = if (series.isCustom) {
                    { viewModel.startEditingSeries(series) }
                } else null,
                onCopySuccess = { msg -> viewModel.showMessage(msg) },
                onDeleteCustom = if (realm.isCustom) {
                    { viewModel.deleteLegacyCustomRealm(realm.id) }
                } else null,
                onDismiss = viewModel::closeDetailSheet
            )
        }
    }
}

@Composable
private fun SeriesHeroCard(
    series: ManhuaSeries,
    seriesAccent: Color,
    showArtwork: Boolean,
    cornerRadiusDp: Int,
    markedRealmIndex: Int = -1,
    onEditCustomSeries: (() -> Unit)? = null,
    onDeleteCustomSeries: (() -> Unit)? = null
) {
    val palette = LocalRanahPalette.current
    val shape = RoundedCornerShape(cornerRadiusDp.coerceAtLeast(10).dp)
    val isComplete = series.status == "lengkap"
    val hasProgress = markedRealmIndex >= 0 && series.ranah.isNotEmpty()
    val progressFraction = if (hasProgress) {
        ((markedRealmIndex + 1).toFloat() / series.ranah.size.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val progressPct = (progressFraction * 100f).toInt()
    val markedRealmName = if (hasProgress) series.ranah[markedRealmIndex].nama else ""

    val bannerRes = when (series.id) {
        "btth" -> R.drawable.img_banner_btth_1797436225125
        "perfect-world" -> R.drawable.img_banner_pw_1797436225830
        "martial-peak" -> R.drawable.img_banner_mp_1797436226798
        else -> null
    }

    var menuExpanded by remember(series.id) { mutableStateOf(false) }

    Surface(
        shape = shape,
        color = palette.surf,
        border = BorderStroke(1.dp, palette.garis),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        if (showArtwork && bannerRes != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 96.dp, max = 120.dp)
                    .height(114.dp)
            ) {
                Image(
                    painter = painterResource(id = bannerRes),
                    contentDescription = series.judul,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.18f),
                                    Color.Black.copy(alpha = 0.50f),
                                    Color.Black.copy(alpha = 0.86f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(seriesAccent)
                                .padding(horizontal = 9.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = stringResource(
                                    if (isComplete) R.string.status_complete
                                    else R.string.status_incomplete
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = contrastTextFor(seriesAccent),
                                maxLines = 1
                            )
                        }
                        if (hasProgress) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.24f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "$progressPct% • $markedRealmName",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Text(
                        text = series.judul,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (series.judulAsli.isNotBlank()) {
                        Text(
                            text = series.judulAsli,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.86f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 120.dp)
                    .height(IntrinsicSize.Min)
            ) {
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(seriesAccent)
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp, end = if (series.isCustom) 4.dp else 12.dp, top = 8.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(seriesAccent)
                                    .padding(horizontal = 9.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = stringResource(
                                        if (isComplete) R.string.status_complete
                                        else R.string.status_incomplete
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = contrastTextFor(seriesAccent),
                                    maxLines = 1
                                )
                            }
                            if (series.isCustom) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .border(1.dp, palette.garis, CircleShape)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "Kustom",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.redup,
                                        maxLines = 1
                                    )
                                }
                            }
                            if (hasProgress) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(palette.surfElevated)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "$progressPct% • $markedRealmName",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (series.isCustom && (onEditCustomSeries != null || onDeleteCustomSeries != null)) {
                            Box {
                                IconButton(
                                    onClick = { menuExpanded = true },
                                    modifier = Modifier.testTag("custom_series_menu_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.MoreVert,
                                        contentDescription = "Menu daftar komik",
                                        tint = palette.ink,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false },
                                    containerColor = palette.surf
                                ) {
                                    if (onEditCustomSeries != null) {
                                        DropdownMenuItem(
                                            text = { Text("Edit", color = palette.ink) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Outlined.Edit,
                                                    contentDescription = null,
                                                    tint = palette.ink
                                                )
                                            },
                                            onClick = {
                                                menuExpanded = false
                                                onEditCustomSeries()
                                            },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("custom_series_menu_edit")
                                        )
                                    }
                                    if (onDeleteCustomSeries != null) {
                                        DropdownMenuItem(
                                            text = { Text("Hapus", color = MaterialTheme.colorScheme.error) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Outlined.DeleteOutline,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            },
                                            onClick = {
                                                menuExpanded = false
                                                onDeleteCustomSeries()
                                            },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("custom_series_menu_delete")
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Text(
                        text = series.judul,
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(end = if (series.isCustom) 10.dp else 0.dp)
                    )
                    if (series.judulAsli.isNotBlank()) {
                        Text(
                            text = series.judulAsli,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.redup,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(end = if (series.isCustom) 10.dp else 0.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingBottomNavBar(
    activeTab: AppTab,
    accentColor: Color,
    onSelectTab: (AppTab) -> Unit
) {
    val palette = LocalRanahPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = palette.surf,
            border = BorderStroke(1.dp, palette.garis),
            shadowElevation = 6.dp,
            modifier = Modifier.widthIn(max = 420.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    val pillBg = if (selected) accentColor.copy(alpha = 0.16f) else Color.Transparent
                    val contentColor = if (selected) accentColor else palette.redup
                    val icon = when (tab) {
                        AppTab.JELAJAH -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
                        AppTab.CARI -> if (selected) Icons.Filled.Search else Icons.Outlined.Search
                        AppTab.STUDIO -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
                    }

                    Surface(
                        onClick = { onSelectTab(tab) },
                        shape = CircleShape,
                        color = pillBg,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .weight(1f)
                            .testTag("nav_tab_${tab.name.lowercase()}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = contentColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = contentColor,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageCard(text: String, cornerRadiusDp: Int) {
    val palette = LocalRanahPalette.current
    Surface(
        shape = RoundedCornerShape(cornerRadiusDp.dp),
        color = palette.surf,
        border = BorderStroke(1.5.dp, palette.garis),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = palette.ink,
            modifier = Modifier.padding(14.dp)
        )
    }
}

private fun buildDisplayEntries(
    series: ManhuaSeries,
    settings: DisplaySettings
): List<DisplayListEntry> {
    val indices = series.ranah.indices.toList().let { if (settings.terbalik) it.reversed() else it }
    val result = mutableListOf<DisplayListEntry>()

    when (settings.tata) {
        LayoutMode.KARTU -> {
            var lastGroup: String? = null
            val buffer = mutableListOf<Pair<Int, CultivationRealm>>()

            fun flushBuffer() {
                var i = 0
                while (i < buffer.size) {
                    val first = buffer[i]
                    val second = buffer.getOrNull(i + 1)
                    result.add(
                        DisplayListEntry.CardPair(
                            firstIndex = first.first,
                            firstRealm = first.second,
                            secondIndex = second?.first,
                            secondRealm = second?.second
                        )
                    )
                    i += 2
                }
                buffer.clear()
            }

            for (idx in indices) {
                val realm = series.ranah[idx]
                if (settings.tampilKelompok && realm.kelompok.isNotBlank() && realm.kelompok != lastGroup) {
                    flushBuffer()
                    result.add(DisplayListEntry.GroupHeader(realm.kelompok))
                    lastGroup = realm.kelompok
                }
                buffer.add(idx to realm)
            }
            flushBuffer()
        }

        LayoutMode.KAPSUL -> {
            var lastGroup: String? = null
            val buffer = mutableListOf<Pair<Int, CultivationRealm>>()

            fun flushBuffer() {
                if (buffer.isNotEmpty()) {
                    result.add(DisplayListEntry.CapsuleBlock(buffer.toList()))
                    buffer.clear()
                }
            }

            for (idx in indices) {
                val realm = series.ranah[idx]
                if (settings.tampilKelompok && realm.kelompok.isNotBlank() && realm.kelompok != lastGroup) {
                    flushBuffer()
                    result.add(DisplayListEntry.GroupHeader(realm.kelompok))
                    lastGroup = realm.kelompok
                }
                buffer.add(idx to realm)
            }
            flushBuffer()
        }

        else -> {
            var lastGroup: String? = null
            for (idx in indices) {
                val realm = series.ranah[idx]
                if (settings.tampilKelompok && realm.kelompok.isNotBlank() && realm.kelompok != lastGroup) {
                    result.add(DisplayListEntry.GroupHeader(realm.kelompok))
                    lastGroup = realm.kelompok
                }
                result.add(DisplayListEntry.RealmRow(idx, realm))
            }
        }
    }

    return result
}
