package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CardStyle
import com.example.data.CultivationRealm
import com.example.data.DisplaySettings
import com.example.data.LayoutMode
import com.example.ui.theme.LocalDisplayFont
import com.example.ui.theme.LocalRanahPalette
import com.example.ui.theme.contrastTextFor
import com.example.ui.theme.mixColor

data class RealmDetailInfo(
    val hasDetails: Boolean,
    val showStage: Boolean,
    val showTraits: Boolean,
    val showAlias: Boolean,
    val showNote: Boolean
)

fun evaluateRealmDetails(realm: CultivationRealm, settings: DisplaySettings): RealmDetailInfo {
    val showStage = settings.tampilTahap && realm.tahap.isNotBlank()
    val showTraits = settings.tampilCiri && realm.ciri.isNotBlank()
    val showAlias = settings.tampilAlias && realm.alias.isNotEmpty()
    val showNote = settings.tampilCiri && realm.catatan.isNotBlank()
    return RealmDetailInfo(
        hasDetails = true,
        showStage = showStage,
        showTraits = showTraits,
        showAlias = showAlias,
        showNote = showNote
    )
}

@Composable
fun RealmCardItem(
    realm: CultivationRealm,
    realmIndex: Int,
    totalCount: Int,
    seriesAccent: Color,
    settings: DisplaySettings,
    isExpanded: Boolean,
    isHighlighted: Boolean,
    isMarkedProgress: Boolean = false,
    maxIndentWidth: Dp,
    onToggleExpand: () -> Unit,
    onToggleProgress: (() -> Unit)? = null,
    onEditCustom: (() -> Unit)? = null,
    onDeleteCustom: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalRanahPalette.current
    val displayFont = LocalDisplayFont.current

    val p = if (totalCount > 1) realmIndex.toFloat() / (totalCount - 1).toFloat() else 1f
    val mixedColor = remember(seriesAccent, palette.bg, p) {
        mixColor(seriesAccent, palette.bg, 0.16f + p * 0.78f)
    }
    val deepMixed = remember(seriesAccent, palette.bg, p) {
        mixColor(seriesAccent, palette.bg, 0.28f + p * 0.72f)
    }
    val onMixedColor = remember(mixedColor) { contrastTextFor(mixedColor) }

    val details = remember(
        realm.id, realm.tahap, realm.ciri, realm.alias, realm.catatan,
        settings.tampilTahap, settings.tampilCiri, settings.tampilAlias
    ) { evaluateRealmDetails(realm, settings) }
    val shape = RoundedCornerShape(settings.sudut.radiusDp.dp)
    val padV = settings.rapat.padDp.dp

    val usesFullFill = settings.gayaKartu == CardStyle.GRADIEN &&
        (settings.tata == LayoutMode.TANGGA || settings.tata == LayoutMode.PIRAMIDA)

    val cardBg = when {
        usesFullFill -> mixedColor
        settings.gayaKartu == CardStyle.HALUS -> mixColor(seriesAccent, palette.surf, 0.08f + p * 0.12f)
        settings.gayaKartu == CardStyle.ELEVASI -> palette.surfElevated
        else -> palette.surf
    }
    val cardInk = if (usesFullFill) onMixedColor else palette.ink

    val elevation = when (settings.gayaKartu) {
        CardStyle.ELEVASI -> 4.dp
        CardStyle.GRADIEN -> if (usesFullFill) 1.dp else 0.dp
        else -> 0.dp
    }

    val borderBoost = if (settings.kontrasTinggi) 0.5.dp else 0.dp
    val borderStroke = when {
        isHighlighted -> BorderStroke(2.5.dp, palette.ink)
        settings.gayaKartu == CardStyle.GARIS -> BorderStroke(1.5.dp + borderBoost, mixedColor.copy(alpha = if (settings.kontrasTinggi) 0.9f else 0.7f))
        settings.gayaKartu == CardStyle.HALUS -> BorderStroke(1.dp + borderBoost, mixedColor.copy(alpha = if (settings.kontrasTinggi) 0.55f else 0.28f))
        usesFullFill -> BorderStroke(1.dp + borderBoost, if (settings.kontrasTinggi) palette.ink.copy(alpha = 0.45f) else Color.Gray.copy(alpha = 0.2f))
        else -> BorderStroke(1.dp + borderBoost, palette.garis)
    }

    val indentDp = if (settings.tata == LayoutMode.TANGGA) {
        maxIndentWidth * p * (settings.geser / 100f)
    } else {
        0.dp
    }

    val pyramidWidthFraction = if (settings.tata == LayoutMode.PIRAMIDA) {
        // Higher realms sit narrower at the peak; lower realms form a wider base
        val ratio = 1f - (p * 0.36f)
        ratio.coerceIn(0.62f, 1f)
    } else {
        1f
    }

    val gradientBgModifier = if (usesFullFill) {
        Modifier.background(
            Brush.horizontalGradient(
                colors = listOf(mixedColor, deepMixed)
            )
        )
    } else {
        Modifier
    }

    val cardContent: @Composable () -> Unit = {
        Surface(
            shape = shape,
            color = cardBg,
            contentColor = cardInk,
            shadowElevation = elevation,
            border = borderStroke,
            modifier = Modifier
                .fillMaxWidth(pyramidWidthFraction)
                .clip(shape)
                .then(
                    if (details.hasDetails) {
                        Modifier.clickable(onClick = onToggleExpand)
                    } else {
                        Modifier
                    }
                )
                .testTag("realm_card_$realmIndex")
        ) {
            Box(modifier = gradientBgModifier) {
                when (settings.tata) {
                    LayoutMode.RAPAT -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(if (settings.gayaKartu == CardStyle.GARIS) 6.dp else 8.dp)
                                    .fillMaxHeight()
                                    .background(mixedColor)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                RealmSummaryRow(
                                    realm = realm,
                                    realmNumber = realmIndex + 1,
                                    settings = settings,
                                    ink = cardInk,
                                    accentDot = if (!usesFullFill && settings.gayaKartu == CardStyle.HALUS) mixedColor else null,
                                    hasDetails = details.hasDetails,
                                    isExpanded = isExpanded,
                                    isMarkedProgress = isMarkedProgress,
                                    isCardGrid = false,
                                    centerText = false,
                                    padV = padV,
                                    displayFont = displayFont
                                )
                                RealmDetailsSection(
                                    realm = realm,
                                    details = details,
                                    isExpanded = isExpanded,
                                    isMarkedProgress = isMarkedProgress,
                                    animate = settings.animasiAktif,
                                    ink = cardInk,
                                    padV = padV,
                                    onToggleProgress = onToggleProgress,
                                    onEditCustom = onEditCustom,
                                    onDeleteCustom = onDeleteCustom
                                )
                            }
                        }
                    }

                    LayoutMode.KARTU -> {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .background(
                                        Brush.horizontalGradient(listOf(mixedColor, deepMixed))
                                    )
                            )
                            RealmSummaryRow(
                                realm = realm,
                                realmNumber = realmIndex + 1,
                                settings = settings,
                                ink = cardInk,
                                accentDot = null,
                                hasDetails = details.hasDetails,
                                isExpanded = isExpanded,
                                isMarkedProgress = isMarkedProgress,
                                isCardGrid = true,
                                centerText = false,
                                padV = padV,
                                displayFont = displayFont
                            )
                            RealmDetailsSection(
                                realm = realm,
                                details = details,
                                isExpanded = isExpanded,
                                isMarkedProgress = isMarkedProgress,
                                animate = settings.animasiAktif,
                                ink = cardInk,
                                padV = padV,
                                onToggleProgress = onToggleProgress,
                                onEditCustom = onEditCustom,
                                onDeleteCustom = onDeleteCustom
                            )
                        }
                    }

                    LayoutMode.PIRAMIDA -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (!usesFullFill) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .background(mixedColor)
                                )
                            }
                            RealmSummaryRow(
                                realm = realm,
                                realmNumber = realmIndex + 1,
                                settings = settings,
                                ink = cardInk,
                                accentDot = null,
                                hasDetails = details.hasDetails,
                                isExpanded = isExpanded,
                                isMarkedProgress = isMarkedProgress,
                                isCardGrid = false,
                                centerText = true,
                                padV = padV,
                                displayFont = displayFont
                            )
                            RealmDetailsSection(
                                realm = realm,
                                details = details,
                                isExpanded = isExpanded,
                                isMarkedProgress = isMarkedProgress,
                                animate = settings.animasiAktif,
                                ink = cardInk,
                                padV = padV,
                                onToggleProgress = onToggleProgress,
                                onEditCustom = onEditCustom,
                                onDeleteCustom = onDeleteCustom
                            )
                        }
                    }

                    else -> {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            RealmSummaryRow(
                                realm = realm,
                                realmNumber = realmIndex + 1,
                                settings = settings,
                                ink = cardInk,
                                accentDot = if (!usesFullFill && settings.tata != LayoutMode.GARIS) mixedColor else null,
                                hasDetails = details.hasDetails,
                                isExpanded = isExpanded,
                                isMarkedProgress = isMarkedProgress,
                                isCardGrid = false,
                                centerText = false,
                                padV = padV,
                                displayFont = displayFont
                            )
                            RealmDetailsSection(
                                realm = realm,
                                details = details,
                                isExpanded = isExpanded,
                                isMarkedProgress = isMarkedProgress,
                                animate = settings.animasiAktif,
                                ink = cardInk,
                                padV = padV,
                                onToggleProgress = onToggleProgress,
                                onEditCustom = onEditCustom,
                                onDeleteCustom = onDeleteCustom
                            )
                        }
                    }
                }
            }
        }
    }

    when (settings.tata) {
        LayoutMode.GARIS -> {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .fillMaxHeight()
                            .background(palette.garis)
                    )
                    Box(
                        modifier = Modifier
                            .padding(top = 14.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(palette.bg)
                            .border(2.dp, mixedColor.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(mixedColor)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = 8.dp)
                ) {
                    cardContent()
                }
            }
        }

        LayoutMode.PIRAMIDA -> {
            Box(
                modifier = modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                cardContent()
            }
        }

        else -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(start = indentDp)
            ) {
                cardContent()
            }
        }
    }
}

@Composable
fun RealmCapsuleChip(
    realm: CultivationRealm,
    realmIndex: Int,
    totalCount: Int,
    seriesAccent: Color,
    settings: DisplaySettings,
    isHighlighted: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalRanahPalette.current
    val p = if (totalCount > 1) realmIndex.toFloat() / (totalCount - 1).toFloat() else 1f
    val mixedColor = remember(seriesAccent, palette.bg, p) {
        mixColor(seriesAccent, palette.bg, 0.18f + p * 0.76f)
    }
    val onMixedColor = remember(mixedColor) { contrastTextFor(mixedColor) }

    val bg = when (settings.gayaKartu) {
        CardStyle.GRADIEN -> mixedColor
        CardStyle.HALUS -> mixColor(seriesAccent, palette.surf, 0.12f + p * 0.1f)
        CardStyle.ELEVASI -> palette.surfElevated
        CardStyle.GARIS -> palette.surf
    }
    val ink = if (settings.gayaKartu == CardStyle.GRADIEN) onMixedColor else palette.ink
    val border = when {
        isHighlighted -> BorderStroke(2.5.dp, palette.ink)
        settings.gayaKartu == CardStyle.GRADIEN -> BorderStroke(1.dp, Color.Gray.copy(alpha = 0.2f))
        else -> BorderStroke(1.5.dp, mixedColor.copy(alpha = 0.65f))
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(
            if (settings.sudut.radiusDp == 2) 4.dp else 999.dp
        ),
        color = bg,
        contentColor = ink,
        border = border,
        shadowElevation = if (settings.gayaKartu == CardStyle.ELEVASI) 3.dp else 0.dp,
        modifier = Modifier
            .testTag("realm_capsule_$realmIndex")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (settings.tampilNomor) {
                Text(
                    text = "${realmIndex + 1}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ink.copy(alpha = 0.78f)
                )
            }
            Text(
                text = realm.nama,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = ink
            )
            if (settings.tampilHan && realm.han.isNotBlank()) {
                Text(
                    text = realm.han,
                    style = MaterialTheme.typography.bodySmall,
                    color = ink.copy(alpha = 0.8f)
                )
            }
            if (realm.isCustom) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(ink)
                )
            }
        }
    }
}

@Composable
private fun RealmSummaryRow(
    realm: CultivationRealm,
    realmNumber: Int,
    settings: DisplaySettings,
    ink: Color,
    accentDot: Color?,
    hasDetails: Boolean,
    isExpanded: Boolean,
    isMarkedProgress: Boolean,
    isCardGrid: Boolean,
    centerText: Boolean,
    padV: Dp,
    displayFont: FontFamily
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = padV),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (accentDot != null && !centerText) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(accentDot)
            )
            Spacer(modifier = Modifier.width(10.dp))
        }
        if (settings.tampilNomor && !centerText) {
            Text(
                text = realmNumber.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = displayFont),
                color = ink.copy(alpha = 0.9f),
                modifier = Modifier.width(28.dp)
            )
        }
        if (isCardGrid || centerText) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = if (centerText) Alignment.CenterHorizontally else Alignment.Start
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (settings.tampilNomor && centerText) {
                        Text(
                            text = "$realmNumber.",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = displayFont),
                            color = ink.copy(alpha = 0.85f)
                        )
                    }
                    Text(
                        text = realm.nama,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = ink,
                        textAlign = if (centerText) TextAlign.Center else TextAlign.Start
                    )
                    if (realm.isCustom) {
                        CustomBadge(ink = ink)
                    }
                    if (isMarkedProgress) {
                        Icon(
                            imageVector = Icons.Filled.Bookmark,
                            contentDescription = "Posisi kultivasi saat ini",
                            tint = ink,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                if (settings.tampilHan && realm.han.isNotBlank()) {
                    Text(
                        text = realm.han,
                        style = MaterialTheme.typography.bodySmall,
                        color = ink.copy(alpha = 0.82f)
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = realm.nama,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = ink,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (realm.isCustom) {
                    CustomBadge(ink = ink)
                }
                if (isMarkedProgress) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = "Posisi kultivasi saat ini",
                        tint = ink,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            if (settings.tampilHan && realm.han.isNotBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = realm.han,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ink.copy(alpha = 0.82f)
                )
            }
        }
        if (hasDetails) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = null,
                tint = ink.copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun CustomBadge(ink: Color) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .border(1.dp, ink.copy(alpha = 0.55f), CircleShape)
            .padding(horizontal = 6.dp, vertical = 1.dp)
    ) {
        Text(
            text = "Kustom",
            style = MaterialTheme.typography.bodySmall,
            color = ink.copy(alpha = 0.85f)
        )
    }
}

@Composable
private fun RealmDetailsSection(
    realm: CultivationRealm,
    details: RealmDetailInfo,
    isExpanded: Boolean,
    isMarkedProgress: Boolean,
    animate: Boolean,
    ink: Color,
    padV: Dp,
    onToggleProgress: (() -> Unit)?,
    onEditCustom: (() -> Unit)?,
    onDeleteCustom: (() -> Unit)?
) {
    val labelStage = stringResource(R.string.label_stage)
    val labelAlias = stringResource(R.string.label_alias)
    val content: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 14.dp, bottom = padV + 2.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (details.showStage) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                            append(labelStage)
                        }
                        append(realm.tahap)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = ink
                )
            }
            if (details.showTraits) {
                Text(
                    text = realm.ciri,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ink
                )
            }
            if (details.showAlias) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                            append(labelAlias)
                        }
                        append(realm.alias.joinToString(", "))
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = ink
                )
            }
            if (details.showNote) {
                Text(
                    text = realm.catatan,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ink
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onToggleProgress != null) {
                    IconButton(
                        onClick = onToggleProgress,
                        modifier = Modifier.testTag("bookmark_realm_${realm.id}")
                    ) {
                        Icon(
                            imageVector = if (isMarkedProgress) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isMarkedProgress) "Hapus penanda posisi" else "Tandai sebagai posisiku",
                            tint = ink.copy(alpha = 0.9f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (realm.isCustom && onEditCustom != null) {
                    IconButton(
                        onClick = onEditCustom,
                        modifier = Modifier.testTag("edit_custom_realm_${realm.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit ranah kustom",
                            tint = ink.copy(alpha = 0.85f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (realm.isCustom && onDeleteCustom != null) {
                    IconButton(
                        onClick = onDeleteCustom,
                        modifier = Modifier.testTag("delete_custom_realm_${realm.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Hapus ranah kustom",
                            tint = ink.copy(alpha = 0.85f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    if (animate) {
        AnimatedVisibility(
            visible = details.hasDetails && isExpanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            content()
        }
    } else if (details.hasDetails && isExpanded) {
        content()
    }
}
