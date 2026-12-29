package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DisplaySettings
import com.example.data.ManhuaSeries
import com.example.data.SearchMatch
import com.example.ui.theme.LocalRanahPalette
import com.example.ui.theme.contrastTextFor
import com.example.ui.theme.parseHexColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    query: String,
    seriesList: List<ManhuaSeries>,
    selectedSeriesFilterId: String?,
    searchHistory: List<String> = emptyList(),
    matches: List<SearchMatch>,
    settings: DisplaySettings,
    onQueryChange: (String) -> Unit,
    onSubmitQuery: (String) -> Unit = {},
    onClearHistory: () -> Unit = {},
    onFilterChange: (String?) -> Unit,
    onMatchClick: (SearchMatch) -> Unit,
    onRandomRealm: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalRanahPalette.current
    val focusManager = LocalFocusManager.current
    val shape = RoundedCornerShape(settings.sudut.radiusDp.dp)
    val tokens = remember(query) {
        query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
    }
    val totalRealms = remember(seriesList) { seriesList.sumOf { it.ranah.size } }
    val customSeriesCount = remember(seriesList) { seriesList.count { it.isCustom } }
    val customRealmCount = remember(seriesList) {
        seriesList.sumOf { series ->
            if (series.isCustom) series.ranah.size else series.ranah.count { it.isCustom }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "search_header", contentType = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Cari Ranah",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.ink
                )
                Text(
                    text = "Temukan nama ranah, alias, tahap, wilayah, atau tulisan Han di semua judul.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.redup
                )
            }
        }

        // Search input box
        item(key = "search_input_box", contentType = "input") {
            Surface(
                shape = shape,
                color = palette.surf,
                border = BorderStroke(1.5.dp, palette.garis),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 14.dp, end = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = palette.redup,
                        modifier = Modifier
                            .size(22.dp)
                            .padding(end = 2.dp)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp, vertical = 12.dp)
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_placeholder),
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.redup,
                                maxLines = 1
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.ink),
                            cursorBrush = SolidColor(palette.aksen),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    onSubmitQuery(query)
                                    focusManager.clearFocus()
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_input")
                        )
                    }
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.testTag("clear_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = stringResource(R.string.clear_search_desc),
                                tint = palette.redup,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Series filter chips
        if (seriesList.isNotEmpty()) {
            item(key = "search_filters", contentType = "filters") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val allSelected = selectedSeriesFilterId == null
                    Surface(
                        onClick = { onFilterChange(null) },
                        shape = CircleShape,
                        color = if (allSelected) palette.ink else palette.surf,
                        border = BorderStroke(1.5.dp, if (allSelected) palette.ink else palette.garis),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("search_filter_all")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Semua judul",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (allSelected) palette.bg else palette.ink
                            )
                        }
                    }

                    seriesList.forEach { series ->
                        val selected = selectedSeriesFilterId == series.id
                        val accent = parseHexColor(series.warna, palette.aksen)
                        Surface(
                            onClick = { onFilterChange(series.id) },
                            shape = CircleShape,
                            color = if (selected) accent else palette.surf,
                            border = BorderStroke(1.5.dp, if (selected) accent else palette.garis),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("search_filter_${series.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = series.judul,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) contrastTextFor(accent) else palette.ink
                                )
                            }
                        }
                    }
                }
            }
        }

        if (query.trim().isEmpty()) {
            if (settings.simpanRiwayatCari && searchHistory.isNotEmpty()) {
                item(key = "search_history", contentType = "history") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.History,
                                    contentDescription = null,
                                    tint = palette.redup,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Pencarian terakhir",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.redup
                                )
                            }
                            TextButton(
                                onClick = onClearHistory,
                                modifier = Modifier.testTag("clear_search_history_inline")
                            ) {
                                Text("Hapus", color = palette.redup, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            searchHistory.forEach { term ->
                                Surface(
                                    onClick = { onQueryChange(term) },
                                    shape = CircleShape,
                                    color = palette.surf,
                                    border = BorderStroke(1.dp, palette.garis),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = term,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = palette.ink
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "search_stats", contentType = "stats") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = shape,
                        color = palette.surf,
                        border = BorderStroke(1.dp, palette.garis),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "${seriesList.size} Judul",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.ink
                            )
                            Text(
                                text = if (customSeriesCount > 0) "Termasuk $customSeriesCount komik kustom" else "Manhua tersedia",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.redup
                            )
                        }
                    }
                    Surface(
                        shape = shape,
                        color = palette.surf,
                        border = BorderStroke(1.dp, palette.garis),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "$totalRealms Ranah",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.ink
                            )
                            Text(
                                text = if (customRealmCount > 0) "Termasuk $customRealmCount kustom" else "Semua data asli",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.redup
                            )
                        }
                    }
                }
            }

            item(key = "search_idle_card", contentType = "idle") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surfElevated,
                    border = BorderStroke(1.dp, palette.garis),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = palette.redup,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "Mulai mengetik untuk mencari",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.ink
                        )
                        Text(
                            text = "Coba kata seperti \"Dou\", \"Immortal\", \"Saint\", atau tulisan Han seperti \"仙\".",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.redup
                        )
                        if (totalRealms > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = onRandomRealm,
                                shape = shape,
                                border = BorderStroke(1.5.dp, palette.aksen),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.aksen),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("random_realm_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Casino,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Jelajahi Ranah Acak")
                            }
                        }
                    }
                }
            }
        } else {
            item(key = "search_count", contentType = "count") {
                Text(
                    text = if (settings.batasHasilCari > 0 && matches.size >= settings.batasHasilCari) {
                        "${stringResource(R.string.search_count_format, matches.size, query.trim())} (dibatasi ${settings.batasHasilCari})"
                    } else {
                        stringResource(R.string.search_count_format, matches.size, query.trim())
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.redup,
                    modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
                )
            }

            if (matches.isEmpty()) {
                item(key = "search_empty", contentType = "empty") {
                    Surface(
                        shape = shape,
                        color = palette.surf,
                        border = BorderStroke(2.dp, palette.garis),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_empty_message")
                    ) {
                        Text(
                            text = stringResource(R.string.search_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.ink,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else {
                itemsIndexed(
                    items = matches,
                    key = { _, match -> "${match.series.id}_${match.realm.id}" },
                    contentType = { _, _ -> "result" }
                ) { idx, match ->
                    SearchResultCard(
                        match = match,
                        index = idx,
                        tokens = tokens,
                        settings = settings,
                        onClick = {
                            onSubmitQuery(query)
                            onMatchClick(match)
                        }
                    )
                }
            }
        }
    }
}
