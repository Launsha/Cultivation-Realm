package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CultivationRealm
import com.example.data.ManhuaSeries
import com.example.ui.theme.LocalRanahPalette
import com.example.ui.theme.contrastTextFor
import com.example.ui.theme.mixColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RealmDetailSheet(
    series: ManhuaSeries,
    realm: CultivationRealm,
    realmIndex: Int,
    seriesAccent: Color,
    isMarkedProgress: Boolean = false,
    onToggleProgress: () -> Unit = {},
    onEditCustom: (() -> Unit)? = null,
    onCopySuccess: (String) -> Unit,
    onDeleteCustom: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    val palette = LocalRanahPalette.current
    val clipboard = LocalClipboardManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val p = if (series.ranah.size > 1) realmIndex.toFloat() / (series.ranah.size - 1).toFloat() else 1f
    val tierColor = mixColor(seriesAccent, palette.bg, 0.25f + p * 0.75f)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surf,
        contentColor = palette.ink,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(tierColor)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${series.judul} \u2022 Ranah ke-${realmIndex + 1}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = contrastTextFor(tierColor)
                    )
                }
                if (realm.isCustom) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.surfElevated)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Kustom",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.redup
                        )
                    }
                }
            }

            Text(
                text = realm.nama,
                style = MaterialTheme.typography.headlineSmall,
                color = palette.ink
            )
            if (realm.han.isNotBlank()) {
                Text(
                    text = realm.han,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.redup
                )
            }

            HorizontalDivider(color = palette.garis, thickness = 1.dp)

            if (realm.kelompok.isNotBlank()) {
                DetailField("Wilayah / Kelompok", realm.kelompok)
            }
            if (realm.tahap.isNotBlank()) {
                DetailField("Tahap", realm.tahap)
            }
            if (realm.alias.isNotEmpty()) {
                DetailField("Nama Lain", realm.alias.joinToString(", "))
            }
            if (realm.ciri.isNotBlank()) {
                DetailField("Ciri-ciri", realm.ciri)
            }
            if (realm.catatan.isNotBlank()) {
                DetailField("Catatan", realm.catatan)
            }

            if (realm.kelompok.isBlank() && realm.tahap.isBlank() && realm.alias.isEmpty() && realm.ciri.isBlank() && realm.catatan.isBlank()) {
                Text(
                    text = "Belum ada rincian tambahan untuk ranah ini.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.redup
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = onToggleProgress,
                border = BorderStroke(
                    1.5.dp,
                    if (isMarkedProgress) seriesAccent else palette.garis
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isMarkedProgress) seriesAccent.copy(alpha = 0.14f) else Color.Transparent,
                    contentColor = if (isMarkedProgress) seriesAccent else palette.ink
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("detail_progress_button")
            ) {
                Icon(
                    imageVector = if (isMarkedProgress) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 6.dp)
                )
                Text(if (isMarkedProgress) "Posisi Kultivasimu Saat Ini" else "Tandai Sebagai Posisiku")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val summary = buildString {
                            append(realm.nama)
                            if (realm.han.isNotBlank()) append(" (${realm.han})")
                            append("\n${series.judul} — Ranah ke-${realmIndex + 1}")
                            if (realm.kelompok.isNotBlank()) append("\nWilayah: ${realm.kelompok}")
                            if (realm.tahap.isNotBlank()) append("\nTahap: ${realm.tahap}")
                            if (realm.alias.isNotEmpty()) append("\nNama lain: ${realm.alias.joinToString(", ")}")
                            if (realm.ciri.isNotBlank()) append("\nCiri: ${realm.ciri}")
                            if (realm.catatan.isNotBlank()) append("\nCatatan: ${realm.catatan}")
                        }
                        clipboard.setText(AnnotatedString(summary))
                        onCopySuccess("Info \"${realm.nama}\" disalin")
                    },
                    border = BorderStroke(1.5.dp, palette.garis),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.ink),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("detail_copy_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    Text("Salin")
                }

                if (onEditCustom != null) {
                    OutlinedButton(
                        onClick = onEditCustom,
                        border = BorderStroke(1.5.dp, palette.garis),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.ink),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("detail_edit_custom_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text(if (series.isCustom) "Edit Komik" else "Edit")
                    }
                }

                if (realm.isCustom && onDeleteCustom != null) {
                    OutlinedButton(
                        onClick = onDeleteCustom,
                        border = BorderStroke(1.5.dp, palette.garis),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.ink),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("detail_delete_custom_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text("Hapus")
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailField(label: String, value: String) {
    val palette = LocalRanahPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = palette.redup
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = palette.ink
        )
    }
}
