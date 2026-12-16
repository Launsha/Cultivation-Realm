package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

@Composable
fun SearchScreen(
    query: String,
    seriesList: List<ManhuaSeries>,
    selectedSeriesFilterId: String?,
    matches: List<SearchMatch>,
    settings: DisplaySettings,
    onQueryChange: (String) -> Unit,
    onFilterChange: (String?) -> Unit,
    onMatchClick: (SearchMatch) -> Unit,
    onRandomRealm: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalRanahPalette.current
    val focusManager = LocalFocusManager.current
    val shape = RoundedCornerShape(settings.sudut.radiusDp.dp)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 18.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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

        // Search input box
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
                        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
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

        // Series filter chips
        if (seriesList.isNotEmpty()) {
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
                    modifier = Modifier.heightIn(min = 48.dp)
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
                        modifier = Modifier.heightIn(min = 48.dp)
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

        if (query.trim().isEmpty()) {
            val totalRealms = seriesList.sumOf { it.ranah.size }
            val customCount = seriesList.sumOf { s -> s.ranah.count { it.isCustom } }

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
                            text = "Manhua tersedia",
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
                            text = if (customCount > 0) "Termasuk $customCount kustom" else "Semua data asli",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.redup
                        )
                    }
                }
            }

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
                                modifier = Modifier.padding(end = 6.dp)
                            )
                            Text("Jelajahi Ranah Acak")
                        }
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.height(2.dp))
            SearchResultsView(
                query = query,
                matches = matches,
                settings = settings,
                onMatchClick = onMatchClick
            )
        }
    }
}
