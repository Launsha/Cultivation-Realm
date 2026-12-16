package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DisplaySettings
import com.example.data.ManhuaSeries
import com.example.ui.theme.LocalRanahPalette
import com.example.ui.theme.contrastTextFor
import com.example.ui.theme.parseHexColor

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddRealmSheet(
    seriesList: List<ManhuaSeries>,
    initialSeriesIndex: Int,
    settings: DisplaySettings,
    editingRealm: com.example.data.CultivationRealm? = null,
    onDismiss: () -> Unit,
    onAdd: (
        seriesId: String,
        insertIndex: Int,
        nama: String,
        han: String,
        kelompok: String,
        tahap: String,
        aliasCsv: String,
        ciri: String,
        catatan: String
    ) -> Unit,
    onUpdate: (
        realmId: String,
        nama: String,
        han: String,
        kelompok: String,
        tahap: String,
        aliasCsv: String,
        ciri: String,
        catatan: String
    ) -> Unit = { _, _, _, _, _, _, _, _ -> }
) {
    val isEditing = editingRealm != null
    val palette = LocalRanahPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val shape = RoundedCornerShape(settings.sudut.radiusDp.dp)

    var selectedSeriesIdx by remember { mutableIntStateOf(initialSeriesIndex.coerceIn(0, (seriesList.size - 1).coerceAtLeast(0))) }
    val selectedSeries = seriesList.getOrNull(selectedSeriesIdx)

    // positionMode: 0 = Paling tinggi (akhir), 1 = Paling rendah (awal), 2 = Di atas ranah tertentu
    var positionMode by remember { mutableIntStateOf(0) }
    var afterRealmIndex by remember { mutableIntStateOf(0) }

    var nama by remember(editingRealm?.id) { mutableStateOf(editingRealm?.nama.orEmpty()) }
    var han by remember(editingRealm?.id) { mutableStateOf(editingRealm?.han.orEmpty()) }
    var kelompok by remember(editingRealm?.id) { mutableStateOf(editingRealm?.kelompok.orEmpty()) }
    var tahap by remember(editingRealm?.id) { mutableStateOf(editingRealm?.tahap.orEmpty()) }
    var aliasCsv by remember(editingRealm?.id) { mutableStateOf(editingRealm?.alias?.joinToString(", ").orEmpty()) }
    var ciri by remember(editingRealm?.id) { mutableStateOf(editingRealm?.ciri.orEmpty()) }
    var catatan by remember(editingRealm?.id) { mutableStateOf(editingRealm?.catatan.orEmpty()) }

    val existingGroups = remember(selectedSeries) {
        selectedSeries?.ranah?.map { it.kelompok }?.filter { it.isNotBlank() }?.distinct().orEmpty()
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = palette.ink,
        unfocusedTextColor = palette.ink,
        focusedBorderColor = palette.aksen,
        unfocusedBorderColor = palette.garis,
        focusedLabelColor = palette.aksen,
        unfocusedLabelColor = palette.redup,
        cursorColor = palette.aksen,
        focusedContainerColor = palette.surfElevated,
        unfocusedContainerColor = palette.surfElevated
    )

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEditing) "Edit Ranah Kustom" else "Tambah Ranah Baru",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.ink
                    )
                    Text(
                        text = "Semua kolom bersifat opsional — isi seperlunya saja.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.redup
                    )
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("add_realm_cancel")
                ) {
                    Text("Batal", color = palette.redup)
                }
            }

            // Series selector
            Text(
                text = "Pilih Judul",
                style = MaterialTheme.typography.labelLarge,
                color = palette.redup
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                seriesList.forEachIndexed { idx, s ->
                    val active = idx == selectedSeriesIdx
                    val accent = parseHexColor(s.warna, palette.aksen)
                    Surface(
                        onClick = {
                            selectedSeriesIdx = idx
                            afterRealmIndex = 0
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = if (active) accent else palette.surfElevated,
                        border = BorderStroke(1.5.dp, if (active) accent else palette.garis),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = s.judul,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) contrastTextFor(accent) else palette.ink
                            )
                        }
                    }
                }
            }

            // Position selector
            Text(
                text = "Posisi Urutan",
                style = MaterialTheme.typography.labelLarge,
                color = palette.redup
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SegmentChip(
                    label = "Paling tinggi",
                    selected = positionMode == 0,
                    cornerRadiusDp = settings.sudut.radiusDp,
                    onClick = { positionMode = 0 },
                    testTag = "pos_highest"
                )
                SegmentChip(
                    label = "Paling rendah",
                    selected = positionMode == 1,
                    cornerRadiusDp = settings.sudut.radiusDp,
                    onClick = { positionMode = 1 },
                    testTag = "pos_lowest"
                )
                if (selectedSeries != null && selectedSeries.ranah.isNotEmpty()) {
                    SegmentChip(
                        label = "Setelah ranah…",
                        selected = positionMode == 2,
                        cornerRadiusDp = settings.sudut.radiusDp,
                        onClick = { positionMode = 2 },
                        testTag = "pos_after"
                    )
                }
            }

            if (positionMode == 2 && selectedSeries != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    selectedSeries.ranah.forEachIndexed { rIdx, r ->
                        val picked = rIdx == afterRealmIndex
                        Surface(
                            onClick = { afterRealmIndex = rIdx },
                            shape = shape,
                            color = if (picked) palette.ink else palette.surfElevated,
                            border = BorderStroke(1.dp, if (picked) palette.ink else palette.garis),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${rIdx + 1}. ${r.nama}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (picked) palette.bg else palette.ink
                                )
                            }
                        }
                    }
                }
            }

            // Inputs (all optional)
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama Ranah (opsional)") },
                placeholder = { Text("Contoh: World Creation") },
                singleLine = true,
                shape = shape,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_realm_name_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = han,
                    onValueChange = { han = it },
                    label = { Text("Tulisan Han") },
                    placeholder = { Text("创世境") },
                    singleLine = true,
                    shape = shape,
                    colors = fieldColors,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_realm_han_input")
                )
                OutlinedTextField(
                    value = tahap,
                    onValueChange = { tahap = it },
                    label = { Text("Tahap") },
                    placeholder = { Text("Bintang 1–9") },
                    singleLine = true,
                    shape = shape,
                    colors = fieldColors,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_realm_stage_input")
                )
            }

            OutlinedTextField(
                value = kelompok,
                onValueChange = { kelompok = it },
                label = { Text("Kelompok / Wilayah") },
                placeholder = { Text("Contoh: Alam abadi") },
                singleLine = true,
                shape = shape,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_realm_group_input")
            )

            if (existingGroups.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    existingGroups.forEach { groupName ->
                        Surface(
                            onClick = { kelompok = groupName },
                            shape = RoundedCornerShape(999.dp),
                            color = palette.surfElevated,
                            border = BorderStroke(1.dp, palette.garis),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = groupName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.redup
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = aliasCsv,
                onValueChange = { aliasCsv = it },
                label = { Text("Nama Lain (pisahkan koma)") },
                placeholder = { Text("Creator, Genesis Realm") },
                singleLine = true,
                shape = shape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = ciri,
                onValueChange = { ciri = it },
                label = { Text("Ciri-ciri") },
                placeholder = { Text("Kekuatan utama atau pencapaian ranah ini") },
                minLines = 2,
                shape = shape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = catatan,
                onValueChange = { catatan = it },
                label = { Text("Catatan") },
                placeholder = { Text("Sumber, perbedaan terjemahan, dsb.") },
                minLines = 2,
                shape = shape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))

            val canSubmit = selectedSeries != null
            val accentColor = selectedSeries?.let { parseHexColor(it.warna, palette.aksen) } ?: palette.aksen
            Button(
                onClick = {
                    val series = selectedSeries ?: return@Button
                    if (isEditing && editingRealm != null) {
                        onUpdate(
                            editingRealm.id,
                            nama,
                            han,
                            kelompok,
                            tahap,
                            aliasCsv,
                            ciri,
                            catatan
                        )
                    } else {
                        val insertIdx = when (positionMode) {
                            0 -> -1
                            1 -> 0
                            else -> (afterRealmIndex + 1).coerceIn(0, series.ranah.size)
                        }
                        onAdd(
                            series.id,
                            insertIdx,
                            nama,
                            han,
                            kelompok,
                            tahap,
                            aliasCsv,
                            ciri,
                            catatan
                        )
                    }
                },
                enabled = canSubmit,
                shape = shape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = contrastTextFor(accentColor)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("add_realm_save_button")
            ) {
                Text(
                    text = if (isEditing) "Simpan Perubahan" else "Simpan Ranah Baru",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
