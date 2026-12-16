package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccentSource
import com.example.data.DisplaySettings
import com.example.data.SearchMatch
import com.example.ui.theme.HighlightMarkBg
import com.example.ui.theme.HighlightMarkInk
import com.example.ui.theme.LocalRanahPalette
import com.example.ui.theme.mixColor
import com.example.ui.theme.parseHexColor

@Composable
fun SearchResultCard(
    match: SearchMatch,
    index: Int,
    tokens: List<String>,
    settings: DisplaySettings,
    onClick: () -> Unit
) {
    val palette = LocalRanahPalette.current
    val shape = RoundedCornerShape(settings.sudut.radiusDp.dp)
    val baseColor = remember(match.series.warna, settings.aksen, palette.aksen) {
        if (settings.aksen == AccentSource.JUDUL) {
            parseHexColor(match.series.warna, palette.aksen)
        } else {
            palette.aksen
        }
    }
    val stripeColor = remember(baseColor, palette.bg, match.series.ranah.size, match.realmIndex) {
        val n = match.series.ranah.size
        val p = if (n > 1) match.realmIndex.toFloat() / (n - 1).toFloat() else 1f
        mixColor(baseColor, palette.bg, 0.14f + p * 0.78f)
    }
    val highlightedTitle = remember(match.realm.nama, match.realm.han, tokens) {
        val titleText = if (match.realm.han.isNotEmpty()) {
            "${match.realm.nama}  ${match.realm.han}"
        } else {
            match.realm.nama
        }
        highlightTokens(titleText, tokens)
    }
    val highlightedSnippet = remember(match.snippetLabel, match.snippetText, tokens) {
        if (match.snippetLabel != null && match.snippetText != null) {
            highlightTokens("${match.snippetLabel}: ${match.snippetText}", tokens)
        } else null
    }

    Surface(
        onClick = onClick,
        shape = shape,
        color = palette.surf,
        border = BorderStroke(if (settings.kontrasTinggi) 1.5.dp else 1.dp, palette.garis),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("search_result_$index")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .fillMaxHeight()
                    .background(stripeColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        horizontal = 14.dp,
                        vertical = settings.rapat.padDp.dp
                    )
            ) {
                Text(
                    text = stringResource(
                        R.string.search_item_subtitle,
                        match.series.judul,
                        match.realmIndex + 1
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.redup
                )
                Text(
                    text = highlightedTitle,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.ink
                )
                if (highlightedSnippet != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = highlightedSnippet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.redup
                    )
                }
            }
        }
    }
}

private fun highlightTokens(text: String, tokens: List<String>): AnnotatedString {
    if (tokens.isEmpty()) return AnnotatedString(text)
    val low = text.lowercase()
    return buildAnnotatedString {
        append(text)
        var pos = 0
        while (pos < text.length) {
            var nearest = -1
            var matchLen = 0
            for (token in tokens) {
                val idx = low.indexOf(token, startIndex = pos)
                if (idx != -1 && (nearest == -1 || idx < nearest || (idx == nearest && token.length > matchLen))) {
                    nearest = idx
                    matchLen = token.length
                }
            }
            if (nearest == -1) break
            addStyle(
                style = SpanStyle(
                    background = HighlightMarkBg,
                    color = HighlightMarkInk
                ),
                start = nearest,
                end = nearest + matchLen
            )
            pos = nearest + matchLen
        }
    }
}
