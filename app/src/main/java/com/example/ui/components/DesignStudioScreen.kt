package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkRemove
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccentSource
import com.example.data.CardStyle
import com.example.data.ContentWidthMode
import com.example.data.CornerMode
import com.example.data.CultivationRealm
import com.example.data.DensityMode
import com.example.data.DisplaySettings
import com.example.data.FontChoice
import com.example.data.LayoutMode
import com.example.data.PaletteId
import com.example.data.ReleaseInfo
import com.example.data.StartupTab
import com.example.data.ThemeMode
import com.example.data.UpdateState
import com.example.ui.theme.LocalRanahPalette
import com.example.ui.theme.RanahPalettes
import com.example.ui.theme.contrastTextFor
import java.io.File
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesignStudioScreen(
    settings: DisplaySettings,
    previewAccent: Color,
    appVersion: String,
    updateRepo: String,
    updateState: UpdateState,
    customSeriesCount: Int = 0,
    indexedRealmCount: Int = 0,
    progressCount: Int = 0,
    searchHistoryCount: Int = 0,
    updateCacheBytes: Long = 0L,
    onUpdate: ((DisplaySettings) -> DisplaySettings) -> Unit,
    onReset: () -> Unit,
    onRepoChange: (String) -> Unit,
    onCheckUpdate: () -> Unit,
    onDownloadUpdate: (ReleaseInfo) -> Unit,
    onInstallUpdate: (File) -> Unit,
    onExportCustomJson: () -> String = { "[]" },
    onImportCustomJson: (String) -> Unit = {},
    onClearUpdateCache: () -> Unit = {},
    onClearSearchHistory: () -> Unit = {},
    onResetProgress: () -> Unit = {},
    onBuildDiagnostics: () -> String = { "" },
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalRanahPalette.current
    val clipboard = LocalClipboardManager.current
    val uriHandler = LocalUriHandler.current
    val cornerShape = RoundedCornerShape(settings.sudut.radiusDp.dp)

    var showOtherDisplay by remember { mutableStateOf(false) }
    var showAdvanced by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showResetProgressDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var repoDraft by remember(updateRepo) { mutableStateOf(updateRepo) }

    val cacheLabel = remember(updateCacheBytes) {
        when {
            updateCacheBytes < 1024L -> "$updateCacheBytes B"
            updateCacheBytes < 1024L * 1024L -> "${updateCacheBytes / 1024L} KB"
            else -> String.format(Locale.US, "%.1f MB", updateCacheBytes / (1024.0 * 1024.0))
        }
    }

    val sampleRealm = remember {
        CultivationRealm(
            id = "preview",
            nama = "Dou Zong",
            han = "斗宗",
            tahap = "Bintang 1–9",
            ciri = "Mampu terbang tanpa sayap Dou Qi."
        )
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = palette.ink,
        unfocusedTextColor = palette.ink,
        focusedBorderColor = palette.aksen,
        unfocusedBorderColor = palette.garis,
        focusedLabelColor = palette.aksen,
        unfocusedLabelColor = palette.redup,
        cursorColor = palette.aksen
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Pengaturan",
                style = MaterialTheme.typography.headlineSmall,
                color = palette.ink
            )
            Text(
                text = "Atur warna, tata letak, huruf, dan pembaruan aplikasi.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.redup
            )
        }

        // 1. Tema & Palet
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

        // 2. Tata Letak
        StudioCardSection(title = "Tata Letak") {
            StudioLabel("Susunan daftar ranah (6 pilihan)")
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
        }

        // 3. Huruf & Teks
        StudioCardSection(title = "Huruf & Teks") {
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
                    .heightIn(min = 48.dp)
                    .testTag("font_size_slider")
            )

            Spacer(modifier = Modifier.height(6.dp))
            StudioLabel("Jarak antar baris: ${String.format(Locale.US, "%.1f×", settings.jarakBaris / 100f)}")
            Slider(
                value = settings.jarakBaris.toFloat(),
                onValueChange = { value ->
                    val snapped = ((value / 10f).roundToInt() * 10).coerceIn(120, 180)
                    if (snapped != settings.jarakBaris) {
                        onUpdate { it.copy(jarakBaris = snapped) }
                    }
                },
                valueRange = 120f..180f,
                steps = 5,
                colors = SliderDefaults.colors(
                    thumbColor = palette.aksen,
                    activeTrackColor = palette.aksen,
                    inactiveTrackColor = palette.garis
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("line_height_slider")
            )

            Spacer(modifier = Modifier.height(6.dp))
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
            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = palette.garis.copy(alpha = 0.5f))
            SettingToggleRow(
                label = "Mode kontras tinggi",
                checked = settings.kontrasTinggi,
                onCheckedChange = { v -> onUpdate { it.copy(kontrasTinggi = v) } },
                testTag = "toggle_kontras_tinggi"
            )
        }

        // 4. Pembaruan Aplikasi
        StudioCardSection(title = "Pembaruan Aplikasi") {
            Text(
                text = "Versi terpasang: v$appVersion",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = palette.ink
            )
            Spacer(modifier = Modifier.height(10.dp))

            when (updateState) {
                is UpdateState.Idle -> {
                    Button(
                        onClick = onCheckUpdate,
                        shape = cornerShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.aksen,
                            contentColor = contrastTextFor(palette.aksen)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("check_update_button")
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Periksa Pembaruan")
                    }
                }

                is UpdateState.Checking -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = palette.aksen
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Memeriksa versi terbaru…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.redup
                        )
                    }
                }

                is UpdateState.UpToDate -> {
                    Text(
                        text = "Aplikasi sudah versi terbaru (${updateState.latestTag}).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.ink
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onCheckUpdate,
                        shape = cornerShape,
                        border = BorderStroke(1.5.dp, palette.garis),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Periksa Lagi", color = palette.ink)
                    }
                }

                is UpdateState.Available -> {
                    val rel = updateState.release
                    Text(
                        text = "Versi baru tersedia: ${rel.title} (${rel.tagName})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.aksen
                    )
                    if (rel.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = rel.notes.take(280),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.redup
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    if (rel.apkDownloadUrl != null) {
                        Button(
                            onClick = { onDownloadUpdate(rel) },
                            shape = cornerShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.aksen,
                                contentColor = contrastTextFor(palette.aksen)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("download_update_button")
                        ) {
                            Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Unduh & Pasang (${rel.apkName ?: "APK"})")
                        }
                    } else {
                        Text(
                            text = "Rilis ini belum memiliki file APK.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.redup
                        )
                    }
                }

                is UpdateState.Downloading -> {
                    val pct = (updateState.progress * 100f).roundToInt()
                    Text(
                        text = "Mengunduh pembaruan… $pct%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.ink
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { updateState.progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = palette.aksen,
                        trackColor = palette.garis
                    )
                }

                is UpdateState.ReadyToInstall -> {
                    Text(
                        text = "File APK siap dipasang (${updateState.release.tagName}).",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.ink
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onInstallUpdate(updateState.apkFile) },
                        shape = cornerShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.aksen,
                            contentColor = contrastTextFor(palette.aksen)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("install_update_button")
                    ) {
                        Icon(Icons.Outlined.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pasang Pembaruan Sekarang")
                    }
                }

                is UpdateState.Error -> {
                    Text(
                        text = updateState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.redup
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (!updateState.releaseUrl.isNullOrBlank()) {
                        Button(
                            onClick = { uriHandler.openUri(updateState.releaseUrl) },
                            shape = cornerShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.aksen,
                                contentColor = contrastTextFor(palette.aksen)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("open_release_page_button")
                        ) {
                            Text("Buka Halaman Rilis")
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    OutlinedButton(
                        onClick = onCheckUpdate,
                        shape = cornerShape,
                        border = BorderStroke(1.5.dp, palette.garis),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Coba Lagi", color = palette.ink)
                    }
                }
            }
        }

        // 5. Collapsed section: Tampilan Lainnya
        CollapsibleSectionCard(
            title = "Tampilan Lainnya",
            subtitle = "Gaya kartu, isi ranah, animasi, dan perilaku aplikasi",
            expanded = showOtherDisplay,
            onToggle = { showOtherDisplay = !showOtherDisplay },
            testTag = "toggle_other_display_settings"
        ) {
            // Live preview card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surfElevated,
                border = BorderStroke(1.dp, palette.garis),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "CONTOH TAMPILAN",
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

            HorizontalDivider(color = palette.garis.copy(alpha = 0.6f))
            StudioLabel("Gaya permukaan kartu (4 pilihan)")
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
                    .heightIn(min = 48.dp)
                    .testTag("indent_slider")
            )

            HorizontalDivider(color = palette.garis.copy(alpha = 0.6f))
            StudioLabel("Isi yang Ditampilkan")
            SettingToggleRow(
                label = "Gambar banner judul",
                checked = settings.tampilBanner,
                onCheckedChange = { v -> onUpdate { it.copy(tampilBanner = v) } },
                testTag = "toggle_banner"
            )
            HorizontalDivider(color = palette.garis.copy(alpha = 0.5f))
            SettingToggleRow(
                label = "Persentase progres di banner",
                checked = settings.tampilProgres,
                onCheckedChange = { v -> onUpdate { it.copy(tampilProgres = v) } },
                testTag = "toggle_progres"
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

            HorizontalDivider(color = palette.garis.copy(alpha = 0.6f))
            StudioLabel("Pengalaman & Performa")
            SettingToggleRow(
                label = "Animasi transisi halus",
                checked = settings.animasiAktif,
                onCheckedChange = { v -> onUpdate { it.copy(animasiAktif = v) } },
                testTag = "toggle_animasi"
            )
            HorizontalDivider(color = palette.garis.copy(alpha = 0.5f))
            SettingToggleRow(
                label = "Getar saat mengetuk tombol",
                checked = settings.haptikAktif,
                onCheckedChange = { v -> onUpdate { it.copy(haptikAktif = v) } },
                testTag = "toggle_haptik"
            )
            HorizontalDivider(color = palette.garis.copy(alpha = 0.5f))
            SettingToggleRow(
                label = "Tampilkan layar pembuka",
                checked = settings.tampilSplash,
                onCheckedChange = { v -> onUpdate { it.copy(tampilSplash = v) } },
                testTag = "toggle_splash"
            )
            HorizontalDivider(color = palette.garis.copy(alpha = 0.5f))
            SettingToggleRow(
                label = "Biarkan layar tetap menyala",
                checked = settings.tetapNyala,
                onCheckedChange = { v -> onUpdate { it.copy(tetapNyala = v) } },
                testTag = "toggle_keep_screen_on"
            )
            HorizontalDivider(color = palette.garis.copy(alpha = 0.5f))
            SettingToggleRow(
                label = "Simpan riwayat pencarian",
                checked = settings.simpanRiwayatCari,
                onCheckedChange = { v -> onUpdate { it.copy(simpanRiwayatCari = v) } },
                testTag = "toggle_search_history"
            )

            HorizontalDivider(color = palette.garis.copy(alpha = 0.6f))
            StudioLabel("Tab awal saat aplikasi dibuka")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StartupTab.entries.forEach { st ->
                    SegmentChip(
                        label = st.label,
                        selected = settings.tabAwal == st,
                        cornerRadiusDp = settings.sudut.radiusDp,
                        onClick = { onUpdate { it.copy(tabAwal = st) } },
                        testTag = "startup_tab_${st.key}"
                    )
                }
            }

            SettingToggleRow(
                label = "Ingat komik terakhir yang dibuka",
                checked = settings.ingatJudulTerakhir,
                onCheckedChange = { v -> onUpdate { it.copy(ingatJudulTerakhir = v) } },
                testTag = "toggle_remember_series"
            )
            HorizontalDivider(color = palette.garis.copy(alpha = 0.5f))
            SettingToggleRow(
                label = "Cek pembaruan otomatis saat dibuka",
                checked = settings.autoCekUpdate,
                onCheckedChange = { v -> onUpdate { it.copy(autoCekUpdate = v) } },
                testTag = "toggle_auto_update"
            )

            HorizontalDivider(color = palette.garis.copy(alpha = 0.6f))
            StudioLabel("Lebar area baca (untuk tablet/layar lebar)")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ContentWidthMode.entries.forEach { w ->
                    SegmentChip(
                        label = w.label,
                        selected = settings.lebarKonten == w,
                        cornerRadiusDp = settings.sudut.radiusDp,
                        onClick = { onUpdate { it.copy(lebarKonten = w) } },
                        testTag = "width_mode_${w.key}"
                    )
                }
            }

            StudioLabel("Jeda ketik pencarian")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0 to "Instan", 140 to "Seimbang", 300 to "Hemat daya").forEach { (ms, label) ->
                    SegmentChip(
                        label = label,
                        selected = settings.debounceCariMs == ms,
                        cornerRadiusDp = settings.sudut.radiusDp,
                        onClick = { onUpdate { it.copy(debounceCariMs = ms) } },
                        testTag = "debounce_$ms"
                    )
                }
            }

            StudioLabel("Batas hasil pencarian ($indexedRealmCount ranah terindeks)")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0 to "Semua", 25 to "25 hasil", 50 to "50 hasil").forEach { (limit, label) ->
                    SegmentChip(
                        label = label,
                        selected = settings.batasHasilCari == limit,
                        cornerRadiusDp = settings.sudut.radiusDp,
                        onClick = { onUpdate { it.copy(batasHasilCari = limit) } },
                        testTag = "search_limit_$limit"
                    )
                }
            }
        }

        // 6. Collapsed section: Lanjutan
        CollapsibleSectionCard(
            title = "Lanjutan",
            subtitle = "Cadangan, cache, riwayat, reset progres, diagnostik, dan GitHub",
            expanded = showAdvanced,
            onToggle = { showAdvanced = !showAdvanced },
            testTag = "toggle_advanced_settings"
        ) {
            StudioLabel("Sumber Pembaruan (GitHub)")
            OutlinedTextField(
                value = repoDraft,
                onValueChange = {
                    repoDraft = it
                    onRepoChange(it)
                },
                label = { Text("Repositori GitHub (pemilik/nama)") },
                singleLine = true,
                shape = cornerShape,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_repo_input")
            )

            HorizontalDivider(color = palette.garis.copy(alpha = 0.6f))
            StudioLabel("Cadangan Komik Kustom ($customSeriesCount komik)")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val json = onExportCustomJson()
                        clipboard.setText(AnnotatedString(json))
                        onShowMessage(
                            if (customSeriesCount == 0) {
                                "Belum ada daftar komik kustom untuk diekspor."
                            } else {
                                "JSON daftar komik kustom disalin ke papan klip."
                            }
                        )
                    },
                    shape = cornerShape,
                    border = BorderStroke(1.dp, palette.garis),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("export_custom_json_button")
                ) {
                    Icon(
                        Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = palette.ink
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ekspor", color = palette.ink, style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = {
                        importText = ""
                        showImportDialog = true
                    },
                    shape = cornerShape,
                    border = BorderStroke(1.dp, palette.garis),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("import_custom_json_button")
                ) {
                    Icon(
                        Icons.Outlined.Upload,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = palette.ink
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Impor", color = palette.ink, style = MaterialTheme.typography.labelLarge)
                }
            }

            HorizontalDivider(color = palette.garis.copy(alpha = 0.6f))
            StudioLabel("Pemeliharaan & Diagnostik")
            OutlinedButton(
                onClick = onClearUpdateCache,
                shape = cornerShape,
                border = BorderStroke(1.dp, palette.garis),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("clear_cache_button")
            ) {
                Icon(
                    Icons.Outlined.CleaningServices,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = palette.ink
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Bersihkan Cache APK ($cacheLabel)",
                    color = palette.ink,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            OutlinedButton(
                onClick = { showClearHistoryDialog = true },
                shape = cornerShape,
                border = BorderStroke(1.dp, palette.garis),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("clear_history_button")
            ) {
                Icon(
                    Icons.Outlined.History,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = palette.ink
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Hapus Riwayat Pencarian ($searchHistoryCount)",
                    color = palette.ink,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            OutlinedButton(
                onClick = { showResetProgressDialog = true },
                shape = cornerShape,
                border = BorderStroke(1.dp, palette.garis),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("reset_progress_button")
            ) {
                Icon(
                    Icons.Outlined.BookmarkRemove,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = palette.ink
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Reset Penanda Posisi ($progressCount judul)",
                    color = palette.ink,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            OutlinedButton(
                onClick = {
                    val report = onBuildDiagnostics()
                    if (report.isNotBlank()) {
                        clipboard.setText(AnnotatedString(report))
                        onShowMessage("Laporan diagnostik disalin ke papan klip.")
                    }
                },
                shape = cornerShape,
                border = BorderStroke(1.dp, palette.garis),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("copy_diagnostics_button")
            ) {
                Icon(
                    Icons.Outlined.BugReport,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = palette.ink
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Salin Laporan Diagnostik",
                    color = palette.ink,
                    style = MaterialTheme.typography.labelLarge
                )
            }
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

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = palette.surf,
            titleContentColor = palette.ink,
            textContentColor = palette.redup,
            title = { Text("Impor Daftar Komik Kustom (JSON)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Tempel teks JSON hasil fitur Ekspor untuk memulihkan daftar komik kustommu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.redup
                    )
                    OutlinedTextField(
                        value = importText,
                        onValueChange = { importText = it },
                        label = { Text("Teks JSON") },
                        minLines = 4,
                        maxLines = 8,
                        shape = cornerShape,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("import_json_textfield")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportCustomJson(importText)
                        showImportDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.aksen,
                        contentColor = contrastTextFor(palette.aksen)
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Impor")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showImportDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Batal", color = palette.redup)
                }
            }
        )
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            containerColor = palette.surf,
            titleContentColor = palette.ink,
            textContentColor = palette.redup,
            title = { Text("Hapus riwayat pencarian?") },
            text = {
                Text(
                    text = "Semua kata kunci pencarian yang tersimpan akan dihapus.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.redup
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearHistoryDialog = false
                        onClearSearchHistory()
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_clear_history_button")
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearHistoryDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Batal", color = palette.ink)
                }
            }
        )
    }

    if (showResetProgressDialog) {
        AlertDialog(
            onDismissRequest = { showResetProgressDialog = false },
            containerColor = palette.surf,
            titleContentColor = palette.ink,
            textContentColor = palette.redup,
            title = { Text("Reset penanda posisi?") },
            text = {
                Text(
                    text = "Semua tanda posisi baca di setiap komik akan dihapus.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.redup
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetProgressDialog = false
                        onResetProgress()
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_reset_progress_button")
                ) {
                    Text("Reset", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetProgressDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Batal", color = palette.ink)
                }
            }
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
private fun CollapsibleSectionCard(
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    content: @Composable () -> Unit
) {
    val palette = LocalRanahPalette.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surf,
        border = BorderStroke(1.dp, palette.garis),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Surface(
                onClick = onToggle,
                color = Color.Transparent,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag(testTag)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.ink
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.redup
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (expanded) "Tutup $title" else "Buka $title",
                        tint = palette.redup,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = palette.garis.copy(alpha = 0.6f))
                    content()
                }
            }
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
