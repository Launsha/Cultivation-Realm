package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccentSource
import com.example.data.CardStyle
import com.example.data.CornerMode
import com.example.data.CultivationRealm
import com.example.data.DensityMode
import com.example.data.DisplaySettings
import com.example.data.FontChoice
import com.example.data.LayoutMode
import com.example.data.PaletteId
import com.example.data.ThemeMode
import com.example.ui.theme.LocalRanahPalette
import com.example.ui.theme.RanahPalettes
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesignStudioScreen(
    settings: DisplaySettings,
    previewAccent: Color,
    onUpdate: ((DisplaySettings) -> DisplaySettings) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRanahPalette.current
    val cornerShape = RoundedCornerShape(settings.sudut.radiusDp.dp)

    val sampleRealm = CultivationRealm(
        id = "preview",
        nama = "Dou Zong",
        han = "斗宗",
        tahap = "Bintang 1–9",
        ciri = "Mampu terbang tanpa sayap Dou Qi."
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 18.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Studio Gaya & Tampilan",
                style = MaterialTheme.typography.headlineSmall,
                color = palette.ink
            )
            Text(
                text = "Kustomisasi palet, tata letak, gaya kartu, tipografi, dan isi yang ditampilkan.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.redup
            )
        }

        // Live preview card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.surfElevated,
            border = BorderStroke(1.dp, palette.garis),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "PRATINJAU LANGSUNG",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.redup
                )
                RealmCardItem(
                    realm = sampleRealm,
                    realmIndex = 7,
                    totalCount = 11,
                    seriesAccent = if (settings.aksen == AccentSource.JUDUL) previewAccent else palette.aksen,
                    settings = settings.copy(
                        tata = if (settings.tata == LayoutMode.KAPSUL) LayoutMode.TANGGA else settings.tata
                    ),
                    isExpanded = true,
                    isHighlighted = false,
                    maxIndentWidth = 18.dp,
                    onToggleExpand = {}
                )
            }
        }

        // Theme section
        StudioCardSection(title = "Tema & Palet") {
            StudioLabel(stringResource(R.string.settings_mode))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemeMode.entries.forEach { mode ->
                    SegmentChip(
                        label = mode.label,
                        selected = settings.mode == mode,
                        cornerRadiusDp = settings.sudut.radiusDp,
                        onClick = { onUpdate { it.copy(mode = mode) } },
                        testTag = "mode_${mode.key}"
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            StudioLabel("Palet warna (7 pilihan)")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaletteId.entries.forEach { pid ->
                    SegmentChip(
                        label = pid.label,
                        selected = settings.palet == pid,
                        cornerRadiusDp = settings.sudut.radiusDp,
                        swatch = RanahPalettes.swatchColor(pid),
                        onClick = { onUpdate { it.copy(palet = pid) } },
                        testTag = "palette_${pid.key}"
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            StudioLabel(stringResource(R.string.settings_realm_color))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AccentSource.entries.forEach { src ->
                    SegmentChip(
                        label = src.label,
                        selected = settings.aksen == src,
                        cornerRadiusDp = settings.sudut.radiusDp,
                        onClick = { onUpdate { it.copy(aksen = src) } },
                        testTag = "accent_${src.key}"
                    )
                }
            }
        }

        // Card Style & Layout Variety section
        StudioCardSection(title = "Tata Letak & Gaya Kartu") {
            StudioLabel("Tata letak ranah (6 variasi)")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LayoutMode.entries.forEach { layoutMode ->
                    SegmentChip(
                        label = layoutMode.label,
                        selected = settings.tata == layoutMode,
                        cornerRadiusDp = settings.sudut.radiusDp,
                        onClick = { onUpdate { it.copy(tata = layoutMode) } },
                        testTag = "studio_layout_${layoutMode.key}"
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            StudioLabel("Gaya permukaan kartu (4 variasi)")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CardStyle.entries.forEach { style ->
                    SegmentChip(
                        label = style.label,
                        selected = settings.gayaKartu == style,
                        cornerRadiusDp = settings.sudut.radiusDp,
                        onClick = { onUpdate { it.copy(gayaKartu = style) } },
                        testTag = "card_style_${style.key}"
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            StudioLabel(stringResource(R.string.settings_density))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DensityMode.entries.forEach { density ->
                    SegmentChip(
                        label = density.label,
                        selected = settings.rapat == density,
                        cornerRadiusDp = settings.sudut.radiusDp,
                        onClick = { onUpdate { it.copy(rapat = density) } },
                        testTag = "density_${density.key}"
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            StudioLabel(stringResource(R.string.settings_corners))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CornerMode.entries.forEach { corner ->
                    SegmentChip(
                        label = corner.label,
                        selected = settings.sudut == corner,
                        cornerRadiusDp = settings.sudut.radiusDp,
                        onClick = { onUpdate { it.copy(sudut = corner) } },
                        testTag = "corner_${corner.key}"
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            StudioLabel(stringResource(R.string.settings_indent_format, settings.geser))
            Slider(
                value = settings.geser.toFloat(),
                onValueChange = { value ->
                    val snapped = ((value / 10f).roundToInt() * 10).coerceIn(0, 150)
                    if (snapped != settings.geser) {
                        onUpdate { it.copy(geser = snapped) }
                    }
                },
                valueRange = 0f..150f,
                steps = 14,
                colors = SliderDefaults.colors(
                    thumbColor = palette.aksen,
                    activeTrackColor = palette.aksen,
                    inactiveTrackColor = palette.garis
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("indent_slider")
            )
        }

        // Typography section
        StudioCardSection(title = "Tipografi") {
            StudioLabel(stringResource(R.string.settings_size_format, settings.ukuran))
            Slider(
                value = settings.ukuran.toFloat(),
                onValueChange = { value ->
                    val rounded = value.roundToInt().coerceIn(14, 22)
                    if (rounded != settings.ukuran) {
                        onUpdate { it.copy(ukuran = rounded) }
                    }
                },
                valueRange = 14f..22f,
                steps = 7,
                colors = SliderDefaults.colors(
                    thumbColor = palette.aksen,
                    activeTrackColor = palette.aksen,
                    inactiveTrackColor = palette.garis
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("font_size_slider")
            )

            Spacer(modifier = Modifier.height(8.dp))
            StudioLabel(stringResource(R.string.settings_font_family))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FontChoice.entries.forEach { choice ->
                    SegmentChip(
                        label = choice.label,
                        selected = settings.huruf == choice,
                        cornerRadiusDp = settings.sudut.radiusDp,
                        onClick = { onUpdate { it.copy(huruf = choice) } },
                        testTag = "font_${choice.key}"
                    )
                }
            }
        }

        // Content visibility toggles
        StudioCardSection(title = "Isi yang Ditampilkan") {
            SettingToggleRow(
                label = "Gambar banner judul",
                checked = settings.tampilBanner,
                onCheckedChange = { v -> onUpdate { it.copy(tampilBanner = v) } },
                testTag = "toggle_banner"
            )
            HorizontalDivider(color = palette.garis.copy(alpha = 0.5f))
            SettingToggleRow(
                label = stringResource(R.string.toggle_number),
                checked = settings.tampilNomor,
                onCheckedChange = { v -> onUpdate { it.copy(tampilNomor = v) } },
                testTag = "toggle_nomor"
            )
            HorizontalDivider(color = palette.garis.copy(alpha = 0.5f))
            SettingToggleRow(
                label = stringResource(R.string.toggle_han),
                checked = settings.tampilHan,
                onCheckedChange = { v -> onUpdate { it.copy(tampilHan = v) } },
                testTag = "toggle_han"
            )
            HorizontalDivider(color = palette.garis.copy(alpha = 0.5f))
            SettingToggleRow(
                label = stringResource(R.string.toggle_stage),
                checked = settings.tampilTahap,
                onCheckedChange = { v -> onUpdate { it.copy(tampilTahap = v) } },
                testTag = "toggle_tahap"
            )
            HorizontalDivider(color = palette.garis.copy(alpha = 0.5f))
            SettingToggleRow(
                label = stringResource(R.string.toggle_alias),
                checked = settings.tampilAlias,
                onCheckedChange = { v -> onUpdate { it.copy(tampilAlias = v) } },
                testTag = "toggle_alias"
            )
            HorizontalDivider(color = palette.garis.copy(alpha = 0.5f))
            SettingToggleRow(
                label = stringResource(R.string.toggle_traits),
                checked = settings.tampilCiri,
                onCheckedChange = { v -> onUpdate { it.copy(tampilCiri = v) } },
                testTag = "toggle_ciri"
            )
            HorizontalDivider(color = palette.garis.copy(alpha = 0.5f))
            SettingToggleRow(
                label = stringResource(R.string.toggle_group),
                checked = settings.tampilKelompok,
                onCheckedChange = { v -> onUpdate { it.copy(tampilKelompok = v) } },
                testTag = "toggle_kelompok"
            )
            HorizontalDivider(color = palette.garis.copy(alpha = 0.5f))
            SettingToggleRow(
                label = stringResource(R.string.toggle_expand_all),
                checked = settings.bukaSemua,
                onCheckedChange = { v -> onUpdate { it.copy(bukaSemua = v) } },
                testTag = "toggle_buka_semua"
            )
        }

        OutlinedButton(
            onClick = onReset,
            shape = cornerShape,
            border = BorderStroke(1.5.dp, palette.garis),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = palette.surf,
                contentColor = palette.ink
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("settings_reset_button")
        ) {
            Text(
                text = stringResource(R.string.settings_reset),
                style = MaterialTheme.typography.labelLarge
            )
        }

        Text(
            text = stringResource(R.string.settings_saved_note),
            style = MaterialTheme.typography.bodySmall,
            color = palette.redup,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun StudioCardSection(
    title: String,
    content: @Composable () -> Unit
) {
    val palette = LocalRanahPalette.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surf,
        border = BorderStroke(1.dp, palette.garis),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.ink
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun StudioLabel(text: String) {
    val palette = LocalRanahPalette.current
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.SemiBold,
        color = palette.redup,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
fun SegmentChip(
    label: String,
    selected: Boolean,
    cornerRadiusDp: Int,
    onClick: () -> Unit,
    testTag: String,
    swatch: Color? = null
) {
    val palette = LocalRanahPalette.current
    val bgColor = if (selected) palette.ink else palette.surfElevated
    val textColor = if (selected) palette.bg else palette.ink
    val borderColor = if (selected) palette.ink else palette.garis

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(cornerRadiusDp.dp),
        color = bgColor,
        contentColor = textColor,
        border = BorderStroke(1.5.dp, borderColor),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .semantics { this.selected = selected }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (swatch != null) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(swatch)
                        .border(1.dp, Color.Gray.copy(alpha = 0.55f), CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = textColor
            )
        }
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val palette = LocalRanahPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.ink,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.surf,
                checkedTrackColor = palette.aksen,
                uncheckedThumbColor = palette.redup,
                uncheckedTrackColor = palette.bg,
                uncheckedBorderColor = palette.garis
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
