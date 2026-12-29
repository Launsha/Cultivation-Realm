package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CultivationRealm
import com.example.data.DisplaySettings
import com.example.data.ManhuaSeries
import com.example.ui.theme.LocalRanahPalette
import com.example.ui.theme.contrastTextFor
import com.example.ui.theme.parseHexColor
import java.util.UUID

data class SeriesRealmDraft(
    val id: String = "r_${UUID.randomUUID()}",
    val nama: String = "",
    val han: String = "",
    val tahap: String = "",
    val kelompok: String = "",
    val aliasCsv: String = "",
    val ciri: String = "",
    val catatan: String = ""
) {
    fun toRealm(seriesId: String): CultivationRealm {
        val cleanName = nama.trim().ifEmpty {
            han.trim().ifEmpty {
                kelompok.trim().ifEmpty { "Ranah Tanpa Nama" }
            }
        }
        val aliases = aliasCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val finalId = if (id.startsWith("r_")) "${seriesId}_$id" else id
        return CultivationRealm(
            id = finalId,
            nama = cleanName,
            han = han.trim(),
            kelompok = kelompok.trim(),
            tahap = tahap.trim(),
            alias = aliases,
            ciri = ciri.trim(),
            catatan = catatan.trim(),
            isCustom = false
        )
    }

    fun hasAnyContent(): Boolean =
        nama.isNotBlank() || han.isNotBlank() || tahap.isNotBlank() ||
            kelompok.isNotBlank() || aliasCsv.isNotBlank() ||
            ciri.isNotBlank() || catatan.isNotBlank()
}

private val SERIES_ACCENT_SWATCHES = listOf(
    "#2B7A4B" to "Hijau Giok",
    "#3D4FB8" to "Biru Kabut",
    "#833CA0" to "Ungu Anggur",
    "#B5821A" to "Emas",
    "#0E7C86" to "Lazuardi",
    "#C04B2D" to "Merah Senja",
    "#474A52" to "Abu Batu"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddSeriesSheet(
    settings: DisplaySettings,
    editingSeries: ManhuaSeries? = null,
    onDismiss: () -> Unit,
    onSave: (
        existingId: String?,
        judul: String,
        judulAsli: String,
        warna: String,
        status: String,
        catatanStatus: String,
        sumberLines: String,
        realms: List<SeriesRealmDraft>
    ) -> Unit
) {
    val isEditing = editingSeries != null
    val palette = LocalRanahPalette.current
    val shape = RoundedCornerShape(settings.sudut.radiusDp.dp)

    val initialJudul = remember(editingSeries?.id) { editingSeries?.judul.orEmpty() }
    val initialJudulAsli = remember(editingSeries?.id) { editingSeries?.judulAsli.orEmpty() }
    val initialWarna = remember(editingSeries?.id) {
        editingSeries?.warna?.ifBlank { SERIES_ACCENT_SWATCHES.first().first } ?: SERIES_ACCENT_SWATCHES.first().first
    }
    val initialStatus = remember(editingSeries?.id) {
        editingSeries?.status?.ifBlank { "belum" } ?: "belum"
    }
    val initialCatatanStatus = remember(editingSeries?.id) { editingSeries?.catatanStatus.orEmpty() }
    val initialSumberLines = remember(editingSeries?.id) {
        editingSeries?.sumber?.joinToString("\n").orEmpty()
    }

    var judul by remember(editingSeries?.id) { mutableStateOf(initialJudul) }
    var judulAsli by remember(editingSeries?.id) { mutableStateOf(initialJudulAsli) }
    var warna by remember(editingSeries?.id) { mutableStateOf(initialWarna) }
    var status by remember(editingSeries?.id) { mutableStateOf(initialStatus) }
    var catatanStatus by remember(editingSeries?.id) { mutableStateOf(initialCatatanStatus) }
    var sumberLines by remember(editingSeries?.id) { mutableStateOf(initialSumberLines) }

    val initialRealms = remember(editingSeries?.id) {
        if (editingSeries != null && editingSeries.ranah.isNotEmpty()) {
            editingSeries.ranah.map { r ->
                SeriesRealmDraft(
                    id = r.id,
                    nama = r.nama,
                    han = r.han,
                    tahap = r.tahap,
                    kelompok = r.kelompok,
                    aliasCsv = r.alias.joinToString(", "),
                    ciri = r.ciri,
                    catatan = r.catatan
                )
            }
        } else {
            listOf(SeriesRealmDraft())
        }
    }

    val realmDrafts = remember(editingSeries?.id) {
        mutableStateListOf<SeriesRealmDraft>().apply { addAll(initialRealms) }
    }

    var expandedDraftId by remember(editingSeries?.id) {
        mutableStateOf(if (editingSeries == null) realmDrafts.firstOrNull()?.id else null)
    }
    var showBulkPaste by remember { mutableStateOf(false) }
    var bulkPasteText by remember { mutableStateOf("") }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var allowDismiss by remember { mutableStateOf(false) }

    val hasUnsavedChanges by remember(editingSeries?.id) {
        derivedStateOf {
            judul != initialJudul ||
                judulAsli != initialJudulAsli ||
                warna != initialWarna ||
                status != initialStatus ||
                catatanStatus != initialCatatanStatus ||
                sumberLines != initialSumberLines ||
                bulkPasteText.isNotEmpty() ||
                realmDrafts.toList() != initialRealms
        }
    }

    val currentHasUnsavedChanges by rememberUpdatedState(hasUnsavedChanges)
    val currentAllowDismiss by rememberUpdatedState(allowDismiss)

    val attemptDismiss = {
        if (currentHasUnsavedChanges && !currentAllowDismiss) {
            showDiscardDialog = true
        } else {
            onDismiss()
        }
    }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { targetValue ->
            if (targetValue == SheetValue.Hidden && currentHasUnsavedChanges && !currentAllowDismiss) {
                showDiscardDialog = true
                false
            } else {
                true
            }
        }
    )

    val accentColor = remember(warna, palette.aksen) { parseHexColor(warna, palette.aksen) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = palette.ink,
        unfocusedTextColor = palette.ink,
        focusedBorderColor = accentColor,
        unfocusedBorderColor = palette.garis,
        focusedLabelColor = accentColor,
        unfocusedLabelColor = palette.redup,
        cursorColor = accentColor,
        focusedContainerColor = palette.surfElevated,
        unfocusedContainerColor = palette.surfElevated
    )

    ModalBottomSheet(
        onDismissRequest = attemptDismiss,
        sheetState = sheetState,
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = true),
        containerColor = palette.surf,
        contentColor = palette.ink,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEditing) "Edit Daftar Komik" else "Tambah Daftar Komik Baru",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.ink
                    )
                    Text(
                        text = "Buat daftar tingkatan ranah untuk komik/novel baru. Semua kolom opsional.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.redup
                    )
                }
                TextButton(
                    onClick = attemptDismiss,
                    modifier = Modifier.testTag("add_series_cancel")
                ) {
                    Text("Batal", color = palette.redup)
                }
            }

            // Comic info section
            OutlinedTextField(
                value = judul,
                onValueChange = { judul = it },
                label = { Text("Judul Komik / Novel") },
                placeholder = { Text("Contoh: Renegade Immortal") },
                singleLine = true,
                shape = shape,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_series_title_input")
            )

            OutlinedTextField(
                value = judulAsli,
                onValueChange = { judulAsli = it },
                label = { Text("Judul Asli / Han (opsional)") },
                placeholder = { Text("Contoh: 仙逆 (Xian Ni)") },
                singleLine = true,
                shape = shape,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_series_original_title_input")
            )

            // Accent color picker
            Text(
                text = "Warna Aksen Komik",
                style = MaterialTheme.typography.labelLarge,
                color = palette.redup
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SERIES_ACCENT_SWATCHES.forEach { (hex, label) ->
                    val swatchColor = parseHexColor(hex, palette.aksen)
                    val isSelected = warna.equals(hex, ignoreCase = true)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) swatchColor.copy(alpha = 0.2f) else Color.Transparent)
                            .clickable { warna = hex }
                            .semantics { contentDescription = "Warna $label" }
                            .testTag("series_color_${hex.removePrefix("#").lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) palette.ink else Color.Gray.copy(alpha = 0.35f),
                                    shape = CircleShape
                                )
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = contrastTextFor(swatchColor),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Status
            Text(
                text = "Status Daftar Ranah",
                style = MaterialTheme.typography.labelLarge,
                color = palette.redup
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SegmentChip(
                    label = "Belum lengkap",
                    selected = status != "lengkap",
                    cornerRadiusDp = settings.sudut.radiusDp,
                    onClick = { status = "belum" },
                    testTag = "series_status_incomplete"
                )
                SegmentChip(
                    label = "Lengkap",
                    selected = status == "lengkap",
                    cornerRadiusDp = settings.sudut.radiusDp,
                    onClick = { status = "lengkap" },
                    testTag = "series_status_complete"
                )
            }

            OutlinedTextField(
                value = catatanStatus,
                onValueChange = { catatanStatus = it },
                label = { Text("Catatan / Ringkasan (opsional)") },
                placeholder = { Text("Contoh: Berdasarkan versi manhua bab 1–300") },
                singleLine = true,
                shape = shape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = sumberLines,
                onValueChange = { sumberLines = it },
                label = { Text("Sumber (opsional, satu per baris)") },
                placeholder = { Text("Wiki komik\nCatatan terjemahan") },
                minLines = 1,
                maxLines = 4,
                shape = shape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider(color = palette.garis, thickness = 1.dp)

            // Realms list header + quick paste toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Daftar Ranah (${realmDrafts.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.ink
                    )
                    Text(
                        text = "Urutkan dari paling rendah ke paling tinggi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.redup
                    )
                }
                TextButton(
                    onClick = { showBulkPaste = !showBulkPaste },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("toggle_bulk_paste_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentPaste,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tempel Cepat", color = accentColor)
                }
            }

            AnimatedVisibility(visible = showBulkPaste) {
                Surface(
                    shape = shape,
                    color = palette.surfElevated,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Tulis atau tempel nama ranah (satu per baris). Akan ditambahkan ke urutan paling bawah.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.redup
                        )
                        OutlinedTextField(
                            value = bulkPasteText,
                            onValueChange = { bulkPasteText = it },
                            label = { Text("Daftar ranah per baris") },
                            placeholder = { Text("Qi Condensation\nFoundation Establishment\nCore Formation") },
                            minLines = 3,
                            maxLines = 8,
                            shape = shape,
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bulk_paste_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = {
                                    val lines = bulkPasteText
                                        .lines()
                                        .map { it.trim().replace(Regex("^\\d+[.)\\-\\s]+"), "") }
                                        .filter { it.isNotEmpty() }
                                    if (lines.isNotEmpty()) {
                                        if (realmDrafts.size == 1 && !realmDrafts[0].hasAnyContent()) {
                                            realmDrafts.clear()
                                        }
                                        lines.forEach { line ->
                                            realmDrafts.add(SeriesRealmDraft(nama = line))
                                        }
                                        bulkPasteText = ""
                                        showBulkPaste = false
                                    }
                                },
                                shape = shape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentColor,
                                    contentColor = contrastTextFor(accentColor)
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("apply_bulk_paste_button")
                            ) {
                                Text("Tambahkan Semua")
                            }
                        }
                    }
                }
            }

            // Realm draft cards
            realmDrafts.forEachIndexed { idx, draft ->
                val isExpanded = expandedDraftId == draft.id
                val previewTitle = draft.nama.ifBlank {
                    draft.han.ifBlank {
                        draft.kelompok.ifBlank { "Ranah ${idx + 1} (kosong)" }
                    }
                }
                Surface(
                    shape = shape,
                    color = palette.surfElevated,
                    border = BorderStroke(
                        width = if (isExpanded) 1.5.dp else 1.dp,
                        color = if (isExpanded) accentColor.copy(alpha = 0.7f) else palette.garis
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedDraftId = if (isExpanded) null else draft.id
                                }
                                .padding(start = 12.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${idx + 1}.",
                                style = MaterialTheme.typography.titleMedium,
                                color = accentColor,
                                modifier = Modifier.width(26.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = previewTitle,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (draft.hasAnyContent()) palette.ink else palette.redup,
                                    maxLines = 1
                                )
                                val meta = listOfNotNull(
                                    draft.han.takeIf { it.isNotBlank() },
                                    draft.tahap.takeIf { it.isNotBlank() },
                                    draft.kelompok.takeIf { it.isNotBlank() }
                                ).joinToString(" • ")
                                if (meta.isNotEmpty()) {
                                    Text(
                                        text = meta,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.redup,
                                        maxLines = 1
                                    )
                                }
                            }
                            if (idx > 0) {
                                IconButton(
                                    onClick = {
                                        val item = realmDrafts.removeAt(idx)
                                        realmDrafts.add(idx - 1, item)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ArrowUpward,
                                        contentDescription = "Naikkan urutan",
                                        tint = palette.redup,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            if (idx < realmDrafts.lastIndex) {
                                IconButton(
                                    onClick = {
                                        val item = realmDrafts.removeAt(idx)
                                        realmDrafts.add(idx + 1, item)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ArrowDownward,
                                        contentDescription = "Turunkan urutan",
                                        tint = palette.redup,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    if (expandedDraftId == draft.id) expandedDraftId = null
                                    realmDrafts.removeAt(idx)
                                },
                                modifier = Modifier.testTag("remove_realm_draft_$idx")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Hapus ranah",
                                    tint = palette.redup,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = null,
                                tint = palette.redup,
                                modifier = Modifier.padding(end = 10.dp).size(20.dp)
                            )
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp, top = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = draft.nama,
                                    onValueChange = { realmDrafts[idx] = draft.copy(nama = it) },
                                    label = { Text("Nama Ranah") },
                                    placeholder = { Text("Contoh: Qi Condensation") },
                                    singleLine = true,
                                    shape = shape,
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("realm_draft_name_$idx")
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = draft.han,
                                        onValueChange = { realmDrafts[idx] = draft.copy(han = it) },
                                        label = { Text("Han") },
                                        placeholder = { Text("凝气") },
                                        singleLine = true,
                                        shape = shape,
                                        colors = fieldColors,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = draft.tahap,
                                        onValueChange = { realmDrafts[idx] = draft.copy(tahap = it) },
                                        label = { Text("Tahap") },
                                        placeholder = { Text("Lapisan 1–9") },
                                        singleLine = true,
                                        shape = shape,
                                        colors = fieldColors,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                OutlinedTextField(
                                    value = draft.kelompok,
                                    onValueChange = { realmDrafts[idx] = draft.copy(kelompok = it) },
                                    label = { Text("Kelompok / Wilayah") },
                                    placeholder = { Text("Contoh: Dunia Fana") },
                                    singleLine = true,
                                    shape = shape,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = draft.aliasCsv,
                                    onValueChange = { realmDrafts[idx] = draft.copy(aliasCsv = it) },
                                    label = { Text("Nama Lain (pisahkan koma)") },
                                    singleLine = true,
                                    shape = shape,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = draft.ciri,
                                    onValueChange = { realmDrafts[idx] = draft.copy(ciri = it) },
                                    label = { Text("Ciri-ciri") },
                                    minLines = 2,
                                    shape = shape,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = draft.catatan,
                                    onValueChange = { realmDrafts[idx] = draft.copy(catatan = it) },
                                    label = { Text("Catatan") },
                                    minLines = 2,
                                    shape = shape,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    val next = SeriesRealmDraft()
                    realmDrafts.add(next)
                    expandedDraftId = next.id
                },
                shape = shape,
                border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = accentColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("add_realm_row_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tambah Ranah ke Daftar Ini")
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = {
                    val nonEmptyRealms = realmDrafts.filter { it.hasAnyContent() }
                    onSave(
                        editingSeries?.id,
                        judul,
                        judulAsli,
                        warna,
                        status,
                        catatanStatus,
                        sumberLines,
                        nonEmptyRealms
                    )
                },
                shape = shape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = contrastTextFor(accentColor)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("save_series_button")
            ) {
                Text(
                    text = if (isEditing) "Simpan Perubahan Komik" else "Simpan Daftar Komik Baru",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            containerColor = palette.surf,
            titleContentColor = palette.ink,
            textContentColor = palette.redup,
            title = {
                Text(
                    text = "Buang perubahan?",
                    color = palette.ink
                )
            },
            text = {
                Text(
                    text = "Perubahan yang belum disimpan akan hilang.",
                    color = palette.redup
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        allowDismiss = true
                        showDiscardDialog = false
                        onDismiss()
                    },
                    modifier = Modifier.testTag("discard_changes_confirm")
                ) {
                    Text("Buang", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDiscardDialog = false },
                    modifier = Modifier.testTag("discard_changes_keep_editing")
                ) {
                    Text("Lanjut mengedit", color = palette.ink)
                }
            }
        )
    }
}
